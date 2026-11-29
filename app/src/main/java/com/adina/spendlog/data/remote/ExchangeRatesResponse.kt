package com.adina.spendlog.data.remote

data class ExchangeRatesResponse(
    val result: String,
    val base_code: String,
    val rates: Map<String, Double>
)