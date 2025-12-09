package com.example.manajemenkeuangandaninvestasi

// StockViewModel.kt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class StockViewModel : ViewModel() {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://finnhub.io/api/v1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(FinnhubService::class.java)

    val stockPriceLiveData = MutableLiveData<StockPrice>()

    fun fetchStockPrice(symbol: String, apiKey: String) {
        viewModelScope.launch {
            try {
                val stockPrice = service.getStockPrice(symbol, apiKey)
                stockPriceLiveData.value = stockPrice
            } catch (e: Exception) {
                // Tangani error
                e.printStackTrace()
            }
        }
    }
}
