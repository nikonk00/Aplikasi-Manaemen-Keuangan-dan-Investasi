package com.example.manajemenkeuangandaninvestasi

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header

interface GoldAPIService {
    @GET("XAU/USD")
    fun getGoldPrice(
        @Header("x-access-token") accessToken: String
    ): Call<GoldResponse>
}
