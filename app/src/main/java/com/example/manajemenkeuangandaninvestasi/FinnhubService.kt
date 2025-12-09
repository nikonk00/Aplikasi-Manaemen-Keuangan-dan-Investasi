package com.example.manajemenkeuangandaninvestasi

import retrofit2.http.GET
import retrofit2.http.Query

interface FinnhubService {
    @GET("quote")
    suspend fun getStockPrice(
        @Query("symbol") symbol: String,
        @Query("token") apiKey: String
    ): StockPrice
}