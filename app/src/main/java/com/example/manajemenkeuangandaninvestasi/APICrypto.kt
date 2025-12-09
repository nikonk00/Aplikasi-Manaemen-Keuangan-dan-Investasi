package com.example.manajemenkeuangandaninvestasi

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface CoinGeckoApiService {
    @GET("simple/price")
    fun getCryptoPrices(
        @Query("ids") ids: String,   // ID aset crypto, misalnya "bitcoin,ethereum"
        @Query("vs_currencies") currency: String // Mata uang, misalnya "usd"
    ): Call<Map<String, Map<String, Double>>>
}

