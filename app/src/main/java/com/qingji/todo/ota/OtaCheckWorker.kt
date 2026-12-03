package com.qingji.todo.ota

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.qingji.todo.data.AppPreferences
import java.util.concurrent.TimeUnit

/**
 * 定时后台检查 OTA 更新并在发现新版本时推送系统通知
 * （女朋友专属版默认关闭自动检查，避免误接收 vivo 主线推送）
 */
class OtaCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!AppPreferences.isOtaAutoPushEnabled(applicationContext)) {
            return Result.success()
        }
        val feedUrl = AppPreferences.getOtaFeedUrl(applicationContext)
        if (feedUrl.isBlank()) {
            return Result.success()
        }

        val check = OtaUpdateManager.checkForUpdate(feedUrl)
        val release = check.getOrNull()
        if (release != null) {
            OtaUpdateManager.pushUpdateNotification(applicationContext, release)
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "qingji_love_ota_periodic_check"

        fun schedulePeriodicCheck(context: Context) {
            if (!AppPreferences.isOtaAutoPushEnabled(context) ||
                AppPreferences.getOtaFeedUrl(context).isBlank()
            ) {
                cancelPeriodicCheck(context)
                return
            }

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<OtaCheckWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancelPeriodicCheck(context: Context) {
            try {
                WorkManager.getInstance(context.applicationContext)
                    .cancelUniqueWork(UNIQUE_WORK_NAME)
            } catch (_: Exception) {
            }
        }
    }
}
