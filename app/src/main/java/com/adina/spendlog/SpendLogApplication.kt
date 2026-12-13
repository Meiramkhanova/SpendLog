package com.adina.spendlog

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.adina.spendlog.data.AppContainer
import com.adina.spendlog.work.RatesSyncWorker
import java.util.concurrent.TimeUnit

class SpendLogApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        scheduleRatesSync()
    }

    private fun scheduleRatesSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<RatesSyncWorker>(
            1, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "rates_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}