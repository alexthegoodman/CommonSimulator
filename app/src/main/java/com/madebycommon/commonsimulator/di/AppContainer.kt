package com.madebycommon.commonsimulator.di

import android.content.Context
import com.madebycommon.commonsimulator.data.database.StockDatabase
import com.madebycommon.commonsimulator.network.ApiService
import com.madebycommon.commonsimulator.repository.StockRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/") // For Android emulator
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val apiService: ApiService = retrofit.create(ApiService::class.java)
    
    private val database = StockDatabase.getDatabase(context)
    val stockDao = database.stockDao()
    val portfolioDao = database.portfolioDao()
    val transactionDao = database.transactionDao()
    
    val stockRepository = StockRepository(stockDao, apiService)
}