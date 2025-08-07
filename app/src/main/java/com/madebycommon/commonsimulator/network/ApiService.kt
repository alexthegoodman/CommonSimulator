package com.madebycommon.commonsimulator.network

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    @GET("api/v1/stocks/quote/{symbol}")
    suspend fun getStockQuote(@Path("symbol") symbol: String): Response<StockQuoteResponse>
    
    @GET("api/v1/stocks/search/{query}")
    suspend fun searchStocks(@Path("query") query: String): Response<SearchResponse>
    
    @GET("api/v1/stocks/watchlist")
    suspend fun getWatchlist(): Response<WatchlistResponse>
    
    @GET("api/v1/stocks/movers/{direction}")
    suspend fun getMarketMovers(@Path("direction") direction: String): Response<MoversResponse>
    
    @GET("api/v1/portfolio")
    suspend fun getPortfolio(): Response<PortfolioResponse>
    
    @POST("api/v1/portfolio/trade")
    suspend fun executeTrade(@Body trade: TradeRequest): Response<TradeResponse>
    
    @GET("api/v1/portfolio/transactions")
    suspend fun getTransactionHistory(): Response<TransactionHistoryResponse>
    
    @GET("api/v1/portfolio/balance")
    suspend fun getBalance(): Response<BalanceResponse>
}

data class StockQuoteResponse(
    val id: Int,
    val symbol: String,
    val name: String,
    val current_price: Double,
    val previous_close: Double,
    val change: Double,
    val change_percent: Double,
    val volume: Int,
    val market_cap: Double?,
    val last_updated: String
)

data class SearchResponse(
    val results: List<StockSearchResult>
)

data class StockSearchResult(
    val symbol: String,
    val name: String,
    val market: String,
    val active: Boolean
)

data class WatchlistResponse(
    val watchlist: List<StockQuoteResponse>
)

data class MoversResponse(
    val direction: String,
    val stocks: List<StockQuoteResponse>
)

data class PortfolioResponse(
    val portfolio: List<PortfolioItemResponse>,
    val total_value: Double
)

data class PortfolioItemResponse(
    val id: Int,
    val symbol: String,
    val quantity: Int,
    val purchase_price: Double,
    val purchase_date: String,
    val current_value: Double
)

data class TradeRequest(
    val symbol: String,
    val transaction_type: String, // "buy" or "sell"
    val quantity: Int,
    val price: Double
)

data class TradeResponse(
    val id: Int,
    val symbol: String,
    val transaction_type: String,
    val quantity: Int,
    val price: Double,
    val total_amount: Double,
    val timestamp: String
)

data class TransactionHistoryResponse(
    val transactions: List<TradeResponse>
)

data class BalanceResponse(
    val cash_balance: Double,
    val currency: String
)