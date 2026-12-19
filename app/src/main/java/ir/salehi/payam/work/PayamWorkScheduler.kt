package ir.salehi.payam.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import ir.salehi.payam.data.local.PayamYarDatabase
import ir.salehi.payam.data.prefs.OtpCleanupMode
import ir.salehi.payam.data.prefs.PayamSecurityPrefs
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object PayamWorkScheduler {

    fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        refreshOtpCleanup(appContext)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            enqueueNextScheduledSms(appContext)
        }
    }

    fun refreshOtpCleanup(context: Context) {
        val mode = PayamSecurityPrefs(context).otpCleanupMode
        val workManager = WorkManager.getInstance(context)
        if (mode == OtpCleanupMode.OFF) {
            workManager.cancelUniqueWork(OtpCleanupWorker.UNIQUE_PERIODIC_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<OtpCleanupWorker>(24, TimeUnit.HOURS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            OtpCleanupWorker.UNIQUE_PERIODIC_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    suspend fun enqueueNextScheduledSms(context: Context) {
        val db = PayamYarDatabase.getInstance(context)
        val next = db.scheduledSmsDao().getNextPending()
        val workManager = WorkManager.getInstance(context)
        if (next == null) {
            workManager.cancelUniqueWork(ScheduledSmsWorker.UNIQUE_ONE_TIME_PREFIX + "next")
            return
        }
        val delayMs = (next.scheduledAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<ScheduledSmsWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(
            ScheduledSmsWorker.UNIQUE_ONE_TIME_PREFIX + "next",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}