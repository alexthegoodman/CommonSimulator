package com.madebycommon.commonsimulator.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioDao {
    @Query("SELECT * FROM portfolio ORDER BY symbol")
    fun getPortfolio(): Flow<List<PortfolioEntity>>
    
    @Query("SELECT * FROM portfolio WHERE symbol = :symbol")
    suspend fun getPosition(symbol: String): PortfolioEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosition(position: PortfolioEntity)
    
    @Update
    suspend fun updatePosition(position: PortfolioEntity)
    
    @Delete
    suspend fun deletePosition(position: PortfolioEntity)
    
    @Query("DELETE FROM portfolio WHERE symbol = :symbol")
    suspend fun deletePosition(symbol: String)
    
    @Query("SELECT SUM(currentValue) FROM portfolio")
    suspend fun getTotalValue(): Double?
}