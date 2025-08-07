package com.madebycommon.commonsimulator.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val symbol: String,
    val transactionType: String, // "buy" or "sell"
    val quantity: Int,
    val price: Double,
    val totalAmount: Double,
    val timestamp: Date = Date()
)