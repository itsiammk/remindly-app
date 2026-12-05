package com.example.alarm

import android.content.Context
import androidx.work.Configuration
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.RemindlyApplication
import java.util.concurrent.TimeUnit

class AlarmReconcileWorker(
  appContext: Context,
  workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result {
    val app = applicationContext as? RemindlyApplication ?: return Result.success()
    return runCatching {
      val prefs = app.container.preferencesRepository.currentPreferences()
      NotificationChannels.ensureChannels(applicationContext, prefs.alarmBypassDnd)
      app.container.reconcileAlarmsUseCase()
      Result.success()
    }.getOrElse {
      Result.retry()
    }
  }

  companion object {
    const val WORK_NAME = "remindly_daily_reconcile"

    fun enqueuePeriodicReconcile(context: Context) {
      runCatching {
        val appCtx = context.applicationContext
        if (!WorkManager.isInitialized()) {
          WorkManager.initialize(appCtx, Configuration.Builder().build())
        }
        val request =
          PeriodicWorkRequestBuilder<AlarmReconcileWorker>(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(appCtx)
          .enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
          )
      }
    }
  }
}
