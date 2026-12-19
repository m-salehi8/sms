package ir.salehi.payam.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import ir.salehi.payam.data.local.PayamYarDatabase
import ir.salehi.payam.data.repository.SmsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import androidx.core.app.RemoteInput

private const val TAG = "NotificationReplyReceiver"

class NotificationReplyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != SmsNotificationHelper.ACTION_DIRECT_REPLY) return
        val sender = intent.getStringExtra(SmsNotificationHelper.EXTRA_REPLY_SENDER) ?: return
        val remoteInput = RemoteInput.getResultsFromIntent(intent) ?: return
        val body = remoteInput.getCharSequence(SmsNotificationHelper.KEY_REPLY_TEXT)?.toString()?.trim().orEmpty()
        if (body.isEmpty()) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val db = PayamYarDatabase.getInstance(appContext)
                val repository = SmsRepository(
                    context = appContext,
                    smsDao = db.smsDao(),
                    threadDao = db.threadDao(),
                    smsContentReader = SmsContentReader(appContext),
                    smsSender = SmsSender(appContext)
                )
                val thread = db.threadDao().getBySender(sender)
                val subId = thread?.preferredSubscriptionId?.takeIf { it >= 0 }
                val name = SmsContentReader(appContext).resolveContactName(sender) ?: sender
                repository.sendSms(sender, name, body, subscriptionId = subId)
                repository.markThreadRead(sender)
            } catch (e: Exception) {
                Log.e(TAG, "Direct reply failed", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}