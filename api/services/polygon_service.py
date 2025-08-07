import httpx
import os
from typing import List, Dict, Optional
from datetime import datetime, timedelta
import asyncio

class PolygonService:
    def __init__(self):
        self.api_key = os.getenv("POLYGON_API_KEY")
        self.base_url = "https://api.polygon.io"
        
        if not self.api_key:
            raise ValueError("POLYGON_API_KEY environment variable is required")
    
    async def get_stock_quote(self, symbol: str) -> Optional[Dict]:
        """Get real-time quote for a stock symbol"""
        async with httpx.AsyncClient() as client:
            try:
                response = await client.get(
                    f"{self.base_url}/v2/aggs/ticker/{symbol}/prev",
                    params={"adjusted": "true", "apikey": self.api_key}
                )
                response.raise_for_status()
                data = response.json()
                
                if data.get("status") == "OK" and data.get("results"):
                    result = data["results"][0]
                    return {
                        "symbol": symbol,
                        "current_price": result.get("c", 0),
                        "previous_close": result.get("c", 0),
                        "open": result.get("o", 0),
                        "high": result.get("h", 0),
                        "low": result.get("l", 0),
                        "volume": result.get("v", 0),
                        "timestamp": result.get("t", 0)
                    }
                return None
            except Exception as e:
                print(f"Error fetching quote for {symbol}: {e}")
                return None
    
    async def get_stock_details(self, symbol: str) -> Optional[Dict]:
        """Get detailed information about a stock"""
        async with httpx.AsyncClient() as client:
            try:
                response = await client.get(
                    f"{self.base_url}/v3/reference/tickers/{symbol}",
                    params={"apikey": self.api_key}
                )
                response.raise_for_status()
                data = response.json()
                
                if data.get("status") == "OK" and data.get("results"):
                    result = data["results"]
                    return {
                        "symbol": result.get("ticker", symbol),
                        "name": result.get("name", ""),
                        "description": result.get("description", ""),
                        "market_cap": result.get("market_cap", 0),
                        "currency": result.get("currency_name", "USD"),
                        "exchange": result.get("primary_exchange", ""),
                        "active": result.get("active", True)
                    }
                return None
            except Exception as e:
                print(f"Error fetching details for {symbol}: {e}")
                return None
    
    async def search_stocks(self, query: str, limit: int = 20) -> List[Dict]:
        """Search for stocks by name or symbol"""
        async with httpx.AsyncClient() as client:
            try:
                response = await client.get(
                    f"{self.base_url}/v3/reference/tickers",
                    params={
                        "search": query,
                        "active": "true",
                        "limit": limit,
                        "apikey": self.api_key
                    }
                )
                response.raise_for_status()
                data = response.json()
                
                if data.get("status") == "OK" and data.get("results"):
                    return [
                        {
                            "symbol": result.get("ticker", ""),
                            "name": result.get("name", ""),
                            "market": result.get("market", ""),
                            "active": result.get("active", True)
                        }
                        for result in data["results"]
                    ]
                return []
            except Exception as e:
                print(f"Error searching stocks with query '{query}': {e}")
                return []
    
    async def get_market_movers(self, direction: str = "gainers") -> List[Dict]:
        """Get market movers (gainers/losers)"""
        # This is a simplified implementation
        # In a real app, you'd use Polygon's market snapshot API
        popular_symbols = ["AAPL", "GOOGL", "MSFT", "AMZN", "TSLA", "NVDA", "META", "NFLX"]
        
        quotes = []
        for symbol in popular_symbols:
            quote = await self.get_stock_quote(symbol)
            if quote:
                quotes.append(quote)
        
        return quotes[:10]  # Return top 10