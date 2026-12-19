package ir.salehi.payam.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ir.salehi.payam.data.local.PayamYarDatabase
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.data.prefs.OtpCleanupMode
import ir.salehi.payam.data.prefs.PayamSecurityPrefs

class OtpCleanupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = PayamSecurityPrefs(applicationContext)
        val retention = prefs.otpCleanupMode.retentionMillis ?: return Result.success()
        val cutoff = System.currentTimeMillis() - retention
        val dao = PayamYarDatabase.getInstance(applicationContext).smsDao()
        dao.deleteOtpsOlderThan(cutoff, SmsCategory.OTP.name)
        return Result.success()
    }

    companion object {
        const val UNIQUE_PERIODIC_NAME = "payamyar_otp_cleanup_periodic"
    }
}