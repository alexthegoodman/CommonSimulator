package com.madebycommon.commonsimulator.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int = 50): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE symbol = :symbol ORDER BY timestamp DESC")
    fun getTransactionsBySymbol(symbol: String): Flow<List<TransactionEntity>>
    
    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)
    
    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)
    
    @Query("SELECT SUM(CASE WHEN transactionType = 'buy' THEN -totalAmount ELSE totalAmount END) FROM transactions")
    suspend fun getTotalProfitLoss(): Double?
}