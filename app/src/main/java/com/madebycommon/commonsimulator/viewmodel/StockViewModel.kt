package com.madebycommon.commonsimulator.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.madebycommon.commonsimulator.data.database.StockEntity
import com.madebycommon.commonsimulator.repository.StockRepository
import com.madebycommon.commonsimulator.ui.screens.StockItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StockViewModel(private val repository: StockRepository) : ViewModel() {
    
    companion object {
        private const val TAG = "StockViewModel"
    }
    
    private val _stocks = MutableStateFlow<List<StockItem>>(emptyList())
    val stocks: StateFlow<List<StockItem>> = _stocks.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        Log.d(TAG, "StockViewModel initialized - loading stocks")
        loadStocks()
    }
    
    fun loadStocks() {
        Log.d(TAG, "loadStocks() called")
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            Log.i(TAG, "🔄 Starting to load stocks...")
            
            try {
                val stockEntities = repository.getWatchlist()
                val stockItems = stockEntities.map { entity ->
                    StockItem(
                        symbol = entity.symbol,
                        name = entity.name,
                        price = entity.currentPrice,
                        change = entity.change,
                        changePercent = entity.changePercent,
                        volume = entity.volume
                    )
                }
                _stocks.value = stockItems
                Log.i(TAG, "✅ Successfully loaded ${stockItems.size} stocks for UI")
            } catch (e: Exception) {
                val errorMsg = "Failed to load stocks: ${e.message}"
                _error.value = errorMsg
                Log.e(TAG, "❌ $errorMsg", e)
            } finally {
                _isLoading.value = false
                Log.d(TAG, "Loading finished")
            }
        }
    }
    
    fun refreshStocks() {
        loadStocks()
    }
    
    fun searchStocks(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val searchResults = repository.searchStocks(query)
                _stocks.value = searchResults.map { entity ->
                    StockItem(
                        symbol = entity.symbol,
                        name = entity.name,
                        price = entity.currentPrice,
                        change = entity.change,
                        changePercent = entity.changePercent,
                        volume = entity.volume
                    )
                }
            } catch (e: Exception) {
                _error.value = "Search failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    class Factory(private val repository: StockRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StockViewModel::class.java)) {
                return StockViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}