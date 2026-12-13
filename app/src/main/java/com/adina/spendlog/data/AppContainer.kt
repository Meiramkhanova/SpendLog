package com.adina.spendlog.data

import android.content.Context
import com.adina.spendlog.data.local.SpendLogDatabase
import com.adina.spendlog.data.repository.FinanceRepository
import com.adina.spendlog.data.repository.OfflineFinanceRepository
import com.adina.spendlog.data.remote.RatesApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.adina.spendlog.data.repository.RatesRepository
import com.adina.spendlog.data.auth.AuthRepository

class AppContainer(context: Context) {

    private val database = SpendLogDatabase.getInstance(context)

    val financeRepository: FinanceRepository = OfflineFinanceRepository(
        accountDao = database.accountDao(),
        transactionDao = database.transactionDao(),
        budgetDao = database.budgetDao()
    )

    val ratesApi: RatesApi = Retrofit.Builder()
        .baseUrl("https://open.er-api.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RatesApi::class.java)

    val ratesRepository = RatesRepository(
        api = ratesApi,
        rateDao = database.rateDao()
    )

    val authRepository = AuthRepository()
}
