package com.madebycommon.commonsimulator.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface StockDao {
    @Query("SELECT * FROM stocks WHERE isActive = 1 ORDER BY symbol")
    fun getAllStocks(): Flow<List<StockEntity>>
    
    @Query("SELECT * FROM stocks WHERE symbol = :symbol")
    suspend fun getStock(symbol: String): StockEntity?
    
    @Query("SELECT * FROM stocks WHERE symbol LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%'")
    suspend fun searchStocks(query: String): List<StockEntity>
    
    @Query("SELECT * FROM stocks WHERE symbol IN (:symbols)")
    suspend fun getStocks(symbols: List<String>): List<StockEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: StockEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStocks(stocks: List<StockEntity>)
    
    @Update
    suspend fun updateStock(stock: StockEntity)
    
    @Delete
    suspend fun deleteStock(stock: StockEntity)
    
    @Query("DELETE FROM stocks WHERE lastUpdated < :cutoffDate")
    suspend fun deleteOldStocks(cutoffDate: Date)
}