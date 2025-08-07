# Stock Trading Simulator API

A FastAPI backend for the Stock Trading Simulator mobile app that integrates with Polygon.io for real-time stock data.

## Setup

1. **Install uv** (if not already installed):
   ```bash
   curl -LsSf https://astral.sh/uv/install.sh | sh
   ```

2. **Install dependencies**:
   ```bash
   cd api
   uv sync
   ```

3. **Environment Configuration**:
   ```bash
   cp .env.example .env
   ```
   
   Edit `.env` and add your Polygon.io API key:
   ```
   POLYGON_API_KEY=your_actual_polygon_api_key_here
   DATABASE_URL=sqlite+aiosqlite:///./stocks.db
   DEBUG=true
   ```

4. **Get Polygon.io API Key**:
   - Sign up at [polygon.io](https://polygon.io/)
   - Get your free API key (2 calls per minute limit)
   - Add it to your `.env` file

## Running the Server

```bash
cd api
uv run python main.py
```

The API will be available at `http://localhost:8000`

## API Documentation

Once running, visit:
- Interactive docs: `http://localhost:8000/docs`
- ReDoc: `http://localhost:8000/redoc`

## Endpoints

### Stocks
- `GET /api/v1/stocks/quote/{symbol}` - Get stock quote
- `GET /api/v1/stocks/search/{query}` - Search stocks
- `GET /api/v1/stocks/watchlist` - Get popular stocks
- `GET /api/v1/stocks/movers/{direction}` - Get market movers

### Portfolio
- `GET /api/v1/portfolio` - Get portfolio
- `POST /api/v1/portfolio/trade` - Execute trade
- `GET /api/v1/portfolio/transactions` - Get transaction history
- `GET /api/v1/portfolio/balance` - Get account balance

## Database

The API uses SQLite for local data caching to minimize API calls to Polygon.io. The database is automatically created on first run.

## Development

Run with auto-reload:
```bash
cd api
uv run uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

## Testing

```bash
cd api
uv run pytest
```