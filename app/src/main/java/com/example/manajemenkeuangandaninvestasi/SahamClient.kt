package com.example.manajemenkeuangandaninvestasi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SahamClient {
    private const val BASE_URL = "https://api.goapi.io/"

    val instance: SahamApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(SahamApiService::class.java)
    }
}
