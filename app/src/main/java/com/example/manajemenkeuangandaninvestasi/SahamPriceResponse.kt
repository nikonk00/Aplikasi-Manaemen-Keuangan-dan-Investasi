package com.example.manajemenkeuangandaninvestasi

data class SahamPriceResponse(
    val status: String,
    val message: String,
    val data: StockData
)

data class StockData(
    val results: List<StockResult>
)

data class StockResult(
    val symbol: String,
    val company: Company,
    val date: String,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long,
    val change: Double,
    val change_pct: Double
)

data class Company(
    val symbol: String,
    val name: String,
    val logo: String
)

