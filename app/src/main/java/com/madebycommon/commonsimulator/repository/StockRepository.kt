package com.madebycommon.commonsimulator.repository

import com.madebycommon.commonsimulator.data.database.StockDao
import com.madebycommon.commonsimulator.data.database.StockEntity
import com.madebycommon.commonsimulator.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepository @Inject constructor(
    private val stockDao: StockDao,
    private val apiService: ApiService
) {
    companion object {
        private const val CACHE_TIMEOUT_MINUTES = 5L
    }
    
    fun getAllStocks(): Flow<List<StockEntity>> = stockDao.getAllStocks()
    
    suspend fun getStock(symbol: String, forceRefresh: Boolean = false): StockEntity? {
        val cachedStock = stockDao.getStock(symbol)
        
        val shouldFetch = forceRefresh || cachedStock == null || isStale(cachedStock.lastUpdated)
        
        return if (shouldFetch) {
            try {
                val response = apiService.getStockQuote(symbol)
                if (response.isSuccessful) {
                    val quote = response.body()!!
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
                    stockEntity
                } else {
                    cachedStock
                }
            } catch (e: Exception) {
                cachedStock
            }
        } else {
            cachedStock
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
    
    suspend fun getWatchlist(): List<StockEntity> {
        return try {
            val response = apiService.getWatchlist()
            if (response.isSuccessful) {
                val watchlist = response.body()?.watchlist ?: emptyList()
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
                stockEntities
            } else {
                stockDao.getAllStocks().first()
            }
        } catch (e: Exception) {
            stockDao.getAllStocks().first()
        }
    }
    
    suspend fun refreshStocks(symbols: List<String>) {
        symbols.forEach { symbol ->
            getStock(symbol, forceRefresh = true)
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