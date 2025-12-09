package com.example.manajemenkeuangandaninvestasi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object GoldClient {
    private const val BASE_URL = "https://www.goldapi.io/api/"

    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
