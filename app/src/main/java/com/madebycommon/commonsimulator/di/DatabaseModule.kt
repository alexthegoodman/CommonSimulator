package com.madebycommon.commonsimulator.di

import android.content.Context
import com.madebycommon.commonsimulator.data.database.StockDatabase
import com.madebycommon.commonsimulator.data.database.StockDao
import com.madebycommon.commonsimulator.data.database.PortfolioDao
import com.madebycommon.commonsimulator.data.database.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideStockDatabase(@ApplicationContext context: Context): StockDatabase {
        return StockDatabase.getDatabase(context)
    }

    @Provides
    fun provideStockDao(database: StockDatabase): StockDao {
        return database.stockDao()
    }

    @Provides
    fun providePortfolioDao(database: StockDatabase): PortfolioDao {
        return database.portfolioDao()
    }

    @Provides
    fun provideTransactionDao(database: StockDatabase): TransactionDao {
        return database.transactionDao()
    }
}