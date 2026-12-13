package com.adina.spendlog.data.repository

import com.adina.spendlog.data.local.RateDao
import com.adina.spendlog.data.local.RateEntity
import com.adina.spendlog.data.remote.RatesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Rate(
    val code: String,
    val value: Double,
    val updatedAtMillis: Long = 0L
)

class RatesRepository(
    private val api: RatesApi,
    private val rateDao: RateDao
) {
    private val shown = listOf("USD", "EUR", "RUB", "CNY", "GBP", "KGS", "UZS")

    /** UI всегда читает из Room */
    val rates: Flow<List<Rate>> = rateDao.observeAll().map { list ->
        list.map { Rate(it.code, it.value, it.updatedAtMillis) }
    }

    /** Сеть → сохранить в Room */
    suspend fun refresh(): Result<Unit> = try {
        val response = api.getRates()
        val now = System.currentTimeMillis()
        val entities = response.rates
            .filterKeys { it in shown }
            .map { (code, value) ->
                RateEntity(
                    code = code,
                    value = value,
                    baseCode = response.base_code,
                    updatedAtMillis = now
                )
            }
        rateDao.upsertAll(entities)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}