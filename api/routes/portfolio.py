from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, delete, update
from typing import List
from datetime import datetime

from database import get_db, Portfolio, Transaction
from pydantic import BaseModel

router = APIRouter(prefix="/portfolio", tags=["portfolio"])

class PortfolioItem(BaseModel):
    id: int
    symbol: str
    quantity: int
    purchase_price: float
    purchase_date: datetime
    current_value: float

class TransactionCreate(BaseModel):
    symbol: str
    transaction_type: str  # 'buy' or 'sell'
    quantity: int
    price: float

class TransactionResponse(BaseModel):
    id: int
    symbol: str
    transaction_type: str
    quantity: int
    price: float
    total_amount: float
    timestamp: datetime

@router.get("/")
async def get_portfolio(db: AsyncSession = Depends(get_db)):
    """Get user's current portfolio"""
    result = await db.execute(select(Portfolio))
    portfolio_items = result.scalars().all()
    
    return {
        "portfolio": [PortfolioItem.model_validate(item) for item in portfolio_items],
        "total_value": sum(item.current_value for item in portfolio_items)
    }

@router.post("/trade")
async def execute_trade(trade: TransactionCreate, db: AsyncSession = Depends(get_db)):
    """Execute a buy or sell trade"""
    if trade.transaction_type not in ["buy", "sell"]:
        raise HTTPException(status_code=400, detail="Transaction type must be 'buy' or 'sell'")
    
    if trade.quantity <= 0:
        raise HTTPException(status_code=400, detail="Quantity must be positive")
    
    if trade.price <= 0:
        raise HTTPException(status_code=400, detail="Price must be positive")
    
    total_amount = trade.quantity * trade.price
    
    # Record the transaction
    transaction = Transaction(
        symbol=trade.symbol.upper(),
        transaction_type=trade.transaction_type,
        quantity=trade.quantity,
        price=trade.price,
        total_amount=total_amount,
        timestamp=datetime.utcnow()
    )
    db.add(transaction)
    
    # Update portfolio
    result = await db.execute(select(Portfolio).where(Portfolio.symbol == trade.symbol.upper()))
    portfolio_item = result.scalar_one_or_none()
    
    if trade.transaction_type == "buy":
        if portfolio_item:
            # Update existing position
            new_quantity = portfolio_item.quantity + trade.quantity
            weighted_price = ((portfolio_item.quantity * portfolio_item.purchase_price) + 
                            (trade.quantity * trade.price)) / new_quantity
            
            await db.execute(
                update(Portfolio)
                .where(Portfolio.symbol == trade.symbol.upper())
                .values(
                    quantity=new_quantity,
                    purchase_price=weighted_price,
                    current_value=new_quantity * trade.price
                )
            )
        else:
            # Create new position
            new_position = Portfolio(
                symbol=trade.symbol.upper(),
                quantity=trade.quantity,
                purchase_price=trade.price,
                purchase_date=datetime.utcnow(),
                current_value=total_amount
            )
            db.add(new_position)
    
    elif trade.transaction_type == "sell":
        if not portfolio_item:
            raise HTTPException(status_code=400, detail="Cannot sell stock you don't own")
        
        if portfolio_item.quantity < trade.quantity:
            raise HTTPException(status_code=400, detail="Insufficient shares to sell")
        
        new_quantity = portfolio_item.quantity - trade.quantity
        
        if new_quantity == 0:
            # Remove position entirely
            await db.execute(delete(Portfolio).where(Portfolio.symbol == trade.symbol.upper()))
        else:
            # Update position
            await db.execute(
                update(Portfolio)
                .where(Portfolio.symbol == trade.symbol.upper())
                .values(
                    quantity=new_quantity,
                    current_value=new_quantity * trade.price
                )
            )
    
    await db.commit()
    
    return TransactionResponse.model_validate(transaction)

@router.get("/transactions")
async def get_transaction_history(db: AsyncSession = Depends(get_db)):
    """Get transaction history"""
    result = await db.execute(
        select(Transaction).order_by(Transaction.timestamp.desc()).limit(50)
    )
    transactions = result.scalars().all()
    
    return {
        "transactions": [TransactionResponse.model_validate(t) for t in transactions]
    }

@router.get("/balance")
async def get_portfolio_balance():
    """Get simulated account balance"""
    # For simulation purposes, start with $100,000
    return {
        "cash_balance": 100000.0,
        "currency": "USD"
    }