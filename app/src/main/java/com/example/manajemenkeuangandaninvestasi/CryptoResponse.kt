package com.example.manajemenkeuangandaninvestasi

import com.google.gson.annotations.SerializedName


class CryptoResponse {
    @SerializedName("bitcoin")
    var bitcoin: Currency? = null

    @SerializedName("ethereum")
    var ethereum: Currency? = null

    class Currency {
        @SerializedName("usd")
        var usdPrice = 0.0
    }
}