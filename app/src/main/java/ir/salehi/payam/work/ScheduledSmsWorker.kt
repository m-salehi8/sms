package ir.salehi.payam.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ir.salehi.payam.data.local.PayamYarDatabase
import ir.salehi.payam.data.local.ScheduledSmsStatus
import ir.salehi.payam.data.repository.SmsRepository
import ir.salehi.payam.sms.SmsContentReader
import ir.salehi.payam.sms.SmsSender

class ScheduledSmsWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = PayamYarDatabase.getInstance(applicationContext)
        val now = System.currentTimeMillis()
        val due = db.scheduledSmsDao().getDuePending(now)
        if (due.isEmpty()) return Result.success()

        val repository = SmsRepository(
            context = applicationContext,
            smsDao = db.smsDao(),
            threadDao = db.threadDao(),
            smsContentReader = SmsContentReader(applicationContext),
            smsSender = SmsSender(applicationContext)
        )
        val scheduledDao = db.scheduledSmsDao()
        due.forEach { item ->
            try {
                repository.sendSms(
                    recipientAddress = item.recipientAddress,
                    recipientName = item.recipientName,
                    body = item.body,
                    subscriptionId = item.subscriptionId
                )
                scheduledDao.setStatus(item.id, ScheduledSmsStatus.SENT.name)
            } catch (_: Exception) {
                scheduledDao.setStatus(item.id, ScheduledSmsStatus.FAILED.name)
            }
        }
        PayamWorkScheduler.enqueueNextScheduledSms(applicationContext)
        return Result.success()
    }

    companion object {
        const val UNIQUE_ONE_TIME_PREFIX = "payamyar_scheduled_sms_"
    }
}