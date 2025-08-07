package com.madebycommon.commonsimulator.repository

import android.util.Log
import com.madebycommon.commonsimulator.data.database.StockDao
import com.madebycommon.commonsimulator.data.database.StockEntity
import com.madebycommon.commonsimulator.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Date
import java.util.concurrent.TimeUnit

class StockRepository(
    private val stockDao: StockDao,
    private val apiService: ApiService
) {
    companion object {
        private const val TAG = "StockRepository"
        private const val CACHE_TIMEOUT_MINUTES = 60L // 1 hour as requested
    }
    
    fun getAllStocks(): Flow<List<StockEntity>> = stockDao.getAllStocks()
    
    suspend fun getStock(symbol: String, forceRefresh: Boolean = false): StockEntity? {
        Log.d(TAG, "getStock() called for symbol: $symbol, forceRefresh: $forceRefresh")
        
        val cachedStock = stockDao.getStock(symbol)
        Log.d(TAG, "Cache check for $symbol: ${if (cachedStock != null) "FOUND (updated: ${cachedStock.lastUpdated})" else "NOT FOUND"}")
        
        val shouldFetch = forceRefresh || cachedStock == null || isStale(cachedStock.lastUpdated)
        Log.d(TAG, "Should fetch from API for $symbol: $shouldFetch")
        
        return if (shouldFetch) {
            Log.i(TAG, "🌐 Fetching fresh data from API for $symbol")
            try {
                val response = apiService.getStockQuote(symbol)
                if (response.isSuccessful) {
                    val quote = response.body()!!
                    Log.i(TAG, "✅ API success for $symbol: ${quote.name} @ $${quote.current_price}")
                    val stockEntity = StockEntity(
                        symbol = quote.symbol,
                        name = quote.name,
                        currentPrice = quote.current_price,
                        previousClose = quote.previous_close,
                        change = quote.change,
                        changePercent = quote.change_percent,
                        volume = quote.volume.toLong(),
                        marketCap = quote.market_cap,
                        lastUpdated = Date(),
                        isActive = true
                    )
                    stockDao.insertStock(stockEntity)
                    Log.d(TAG, "💾 Cached fresh data for $symbol")
                    stockEntity
                } else {
                    Log.w(TAG, "⚠️ API error for $symbol: ${response.code()} - falling back to cache")
                    cachedStock
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ API exception for $symbol: ${e.message} - falling back to cache", e)
                cachedStock
            }
        } else {
            Log.d(TAG, "📦 Using cached data for $symbol")
            cachedStock
        }
    }
    
    suspend fun getWatchlist(): List<StockEntity> {
        Log.d(TAG, "getWatchlist() called")
        
        // First try to get from cache
        val cachedStocks = stockDao.getAllStocks().first()
        Log.d(TAG, "Cache check: Found ${cachedStocks.size} cached stocks")
        
        // Check if we have recent data
        val hasRecentData = cachedStocks.isNotEmpty() && 
            cachedStocks.all { !isStale(it.lastUpdated) }
        Log.d(TAG, "Has recent data: $hasRecentData")
        
        return if (hasRecentData) {
            Log.i(TAG, "📦 Using ${cachedStocks.size} cached watchlist stocks")
            cachedStocks
        } else {
            Log.i(TAG, "🌐 Fetching fresh watchlist from API")
            try {
                val response = apiService.getWatchlist()
                if (response.isSuccessful) {
                    val watchlist = response.body()?.watchlist ?: emptyList()
                    Log.i(TAG, "✅ API success: Received ${watchlist.size} watchlist stocks")
                    val stockEntities = watchlist.map { quote ->
                        StockEntity(
                            symbol = quote.symbol,
                            name = quote.name,
                            currentPrice = quote.current_price,
                            previousClose = quote.previous_close,
                            change = quote.change,
                            changePercent = quote.change_percent,
                            volume = quote.volume.toLong(),
                            marketCap = quote.market_cap,
                            lastUpdated = Date(),
                            isActive = true
                        )
                    }
                    stockDao.insertStocks(stockEntities)
                    Log.d(TAG, "💾 Cached ${stockEntities.size} fresh watchlist stocks")
                    stockEntities
                } else {
                    Log.w(TAG, "⚠️ API error: ${response.code()} - falling back to ${cachedStocks.size} cached stocks")
                    cachedStocks
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ API exception: ${e.message} - falling back to ${cachedStocks.size} cached stocks", e)
                cachedStocks
            }
        }
    }
    
    suspend fun refreshStocks(symbols: List<String>) {
        symbols.forEach { symbol ->
            getStock(symbol, forceRefresh = true)
        }
    }
    
    suspend fun searchStocks(query: String): List<StockEntity> {
        return try {
            val response = apiService.searchStocks(query)
            if (response.isSuccessful) {
                val searchResults = response.body()?.results ?: emptyList()
                searchResults.map { result ->
                    StockEntity(
                        symbol = result.symbol,
                        name = result.name,
                        currentPrice = 0.0,
                        previousClose = 0.0,
                        change = 0.0,
                        changePercent = 0.0,
                        volume = 0L,
                        marketCap = null,
                        lastUpdated = Date(),
                        isActive = result.active
                    )
                }
            } else {
                stockDao.searchStocks(query)
            }
        } catch (e: Exception) {
            stockDao.searchStocks(query)
        }
    }
    
    suspend fun cleanupOldData() {
        val cutoffDate = Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7))
        stockDao.deleteOldStocks(cutoffDate)
    }
    
    private fun isStale(lastUpdated: Date): Boolean {
        val now = System.currentTimeMillis()
        val lastUpdateTime = lastUpdated.time
        val diffMinutes = (now - lastUpdateTime) / (1000 * 60)
        return diffMinutes > CACHE_TIMEOUT_MINUTES
    }
}