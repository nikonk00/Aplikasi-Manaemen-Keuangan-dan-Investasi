package com.example.manajemenkeuangandaninvestasi

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface SahamApiService {
    @GET("stock/idx/prices")
    fun getStockPrice(
        @Query("api_key") apiKey: String,
        @Query("symbols") symbols: String
    ): Call<SahamPriceResponse>
}
