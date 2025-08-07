from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, update
from typing import List
from datetime import datetime
import logging

from database import get_db, Stock
from services.polygon_service import PolygonService
from pydantic import BaseModel

logger = logging.getLogger(__name__)
router = APIRouter(prefix="/stocks", tags=["stocks"])

class StockResponse(BaseModel):
    id: int
    symbol: str
    name: str
    current_price: float
    previous_close: float
    change: float
    change_percent: float
    volume: int
    market_cap: float | None
    last_updated: datetime

@router.get("/search/{query}")
async def search_stocks(query: str):
    """Search for stocks by symbol or company name"""
    polygon = PolygonService()
    results = await polygon.search_stocks(query)
    return {"results": results}

@router.get("/quote/{symbol}")
async def get_stock_quote(symbol: str, db: AsyncSession = Depends(get_db)):
    """Get current quote for a stock symbol"""
    logger.info(f"📈 Getting quote for {symbol.upper()}")
    
    # First check if we have recent data in cache
    result = await db.execute(select(Stock).where(Stock.symbol == symbol.upper()))
    cached_stock = result.scalar_one_or_none()
    
    cache_status = "FOUND" if cached_stock else "NOT_FOUND"
    if cached_stock:
        age_minutes = (datetime.utcnow() - cached_stock.last_updated).seconds / 60
        cache_status += f" (age: {age_minutes:.1f}min)"
    logger.debug(f"💾 Cache status for {symbol}: {cache_status}")
    
    # If no cache or data is older than 5 minutes, fetch from API
    should_fetch = (
        not cached_stock or 
        (datetime.utcnow() - cached_stock.last_updated).seconds > 300
    )
    logger.debug(f"🔄 Should fetch fresh data for {symbol}: {should_fetch}")
    
    if should_fetch:
        polygon = PolygonService()
        quote = await polygon.get_stock_quote(symbol.upper())
        details = await polygon.get_stock_details(symbol.upper())
        
        if not quote or not details:
            raise HTTPException(status_code=404, detail="Stock not found")
        
        change = quote["current_price"] - quote["previous_close"]
        change_percent = (change / quote["previous_close"]) * 100 if quote["previous_close"] > 0 else 0
        
        stock_data = {
            "symbol": symbol.upper(),
            "name": details["name"],
            "current_price": quote["current_price"],
            "previous_close": quote["previous_close"],
            "change": change,
            "change_percent": change_percent,
            "volume": quote["volume"],
            "market_cap": details.get("market_cap"),
            "last_updated": datetime.utcnow(),
            "is_active": details["active"]
        }
        
        if cached_stock:
            # Update existing record
            await db.execute(
                update(Stock).where(Stock.symbol == symbol.upper()).values(**stock_data)
            )
        else:
            # Create new record
            new_stock = Stock(**stock_data)
            db.add(new_stock)
        
        await db.commit()
        
        # Fetch the updated record
        result = await db.execute(select(Stock).where(Stock.symbol == symbol.upper()))
        cached_stock = result.scalar_one()
    
    return StockResponse(
        id=cached_stock.id,
        symbol=cached_stock.symbol,
        name=cached_stock.name,
        current_price=cached_stock.current_price,
        previous_close=cached_stock.previous_close,
        change=cached_stock.change,
        change_percent=cached_stock.change_percent,
        volume=cached_stock.volume,
        market_cap=cached_stock.market_cap,
        last_updated=cached_stock.last_updated
    )

@router.get("/movers/{direction}")
async def get_market_movers(direction: str = "gainers"):
    """Get market movers (gainers or losers)"""
    if direction not in ["gainers", "losers"]:
        raise HTTPException(status_code=400, detail="Direction must be 'gainers' or 'losers'")
    
    polygon = PolygonService()
    movers = await polygon.get_market_movers(direction)
    return {"direction": direction, "stocks": movers}

@router.get("/watchlist")
async def get_watchlist(db: AsyncSession = Depends(get_db)):
    """Get popular stocks for watchlist"""
    popular_symbols = ["AAPL", "GOOGL", "MSFT", "AMZN", "TSLA", "NVDA", "META", "NFLX", "AMD"]
    logger.info(f"📊 Fetching watchlist for {len(popular_symbols)} symbols")
    
    stocks = []
    for symbol in popular_symbols:
        try:
            stock = await get_stock_quote(symbol, db)
            stocks.append(stock)
            logger.debug(f"✅ Added {symbol} to watchlist")
        except Exception as e:
            logger.warning(f"⚠️ Failed to load {symbol}: {str(e)}")
            continue  # Skip stocks that fail to load
    
    logger.info(f"🎯 Returning watchlist with {len(stocks)} stocks")
    return {"watchlist": stocks}