package ir.salehi.payam

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import ir.salehi.payam.work.PayamWorkScheduler

class PayamYarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ensureWorkManagerInitialized()
        PayamWorkScheduler.refreshAll(this)
    }

    private fun ensureWorkManagerInitialized() {
        if (WorkManager.isInitialized()) return
        runCatching {
            WorkManager.initialize(
                this,
                Configuration.Builder()
                    .setMinimumLoggingLevel(Log.INFO)
                    .build()
            )
        }
    }
}