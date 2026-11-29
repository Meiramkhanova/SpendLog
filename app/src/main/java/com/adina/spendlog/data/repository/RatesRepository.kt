package com.adina.spendlog.data.repository

import com.adina.spendlog.data.remote.RatesApi

data class Rate(val code: String, val value: Double)

class RatesRepository(private val api: RatesApi) {

    suspend fun getRates(): Result<List<Rate>> = try {
        val shown = listOf("USD", "EUR", "RUB", "CNY", "GBP", "KGS", "UZS")
        val rates = api.getRates().rates
            .filterKeys { it in shown }
            .map { (code, value) -> Rate(code, value) }
        Result.success(rates)
    } catch (e: Exception) {
        Result.failure(e)
    }
}