package com.adina.spendlog.data.remote

import retrofit2.http.GET

interface RatesApi {
    @GET("v6/latest/KZT")
    suspend fun getRates(): ExchangeRatesResponse
}