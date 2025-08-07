from fastapi import FastAPI, HTTPException, Depends, Request
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager
import os
import logging
import time
from dotenv import load_dotenv

from database import init_db
from routes import stocks, portfolio
from services.polygon_service import PolygonService

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

load_dotenv()

@asynccontextmanager
async def lifespan(app: FastAPI):
    logger.info("🚀 Starting Stock Trading Simulator API")
    await init_db()
    logger.info("✅ Database initialized")
    yield
    logger.info("🛑 Shutting down API")

app = FastAPI(
    title="Stock Trading Simulator API",
    description="Backend API for the Stock Trading Simulator mobile app",
    version="0.1.0",
    lifespan=lifespan
)

@app.middleware("http")
async def log_requests(request: Request, call_next):
    start_time = time.time()
    client_ip = request.client.host if request.client else "unknown"
    
    logger.info(f"📱 {request.method} {request.url.path} - Client: {client_ip}")
    
    response = await call_next(request)
    process_time = time.time() - start_time
    
    status_emoji = "✅" if response.status_code < 400 else "❌"
    logger.info(f"{status_emoji} {request.method} {request.url.path} - {response.status_code} - {process_time:.3f}s")
    
    return response

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # In production, specify your Android app's domain
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(stocks.router, prefix="/api/v1")
app.include_router(portfolio.router, prefix="/api/v1")

@app.get("/")
async def root():
    return {"message": "Stock Trading Simulator API", "status": "running"}

@app.get("/health")
async def health_check():
    return {"status": "healthy"}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)