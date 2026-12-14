package com.adina.spendlog.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.adina.spendlog.SpendLogApplication

class RatesSyncWorker(
    applicationContext: Context,
    params: WorkerParameters
) : CoroutineWorker(applicationContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as SpendLogApplication
        val result = app.container.ratesRepository.refresh()

        return if (result.isSuccess) {
            showNotification()
            Result.success()
        } else {
            Result.retry()
        }
    }

    private fun showNotification() {
        val channelId = "rates_sync"
        val manager = NotificationManagerCompat.from(applicationContext)

        val channel = NotificationChannel(
            channelId,
            "Rates sync",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("SpendLog")
            .setContentText("Exchange rates updated")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        if (NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            try {
                manager.notify(1001, notification)
            } catch (_: SecurityException) {
                // permission не выдан
            }
        }
    }
}