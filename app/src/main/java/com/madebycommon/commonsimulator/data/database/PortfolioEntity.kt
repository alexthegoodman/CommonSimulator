package com.madebycommon.commonsimulator.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "portfolio")
data class PortfolioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val symbol: String,
    val quantity: Int,
    val purchasePrice: Double,
    val purchaseDate: Date = Date(),
    val currentValue: Double
)