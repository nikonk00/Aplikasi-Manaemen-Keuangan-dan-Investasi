package com.example.manajemenkeuangandaninvestasi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object APICientCrypto {
    private var retrofit: Retrofit? = null

    private const val BASE_URL = "https://api.coingecko.com/api/v3/" // Base URL CoinGecko

    // Singleton Retrofit instance
    val retrofitInstance: Retrofit
        get() {
            if (retrofit == null) {
                retrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            return retrofit!!
        }

    // Fungsi untuk membuat instance CoinGeckoApiService
    fun createService(): CoinGeckoApiService {
        return retrofitInstance.create(CoinGeckoApiService::class.java)
    }
}

