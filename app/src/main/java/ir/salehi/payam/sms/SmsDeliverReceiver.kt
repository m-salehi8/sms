package ir.salehi.payam.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SubscriptionManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val TAG = "SmsDeliverReceiver"

/**
 * Receives incoming SMS when PayamYar is the system Default SMS App.
 * Persists the SMS into Android's Telephony Inbox provider, classifies it into Room,
 * and posts a smart notification (muting spam automatically).
 */
class SmsDeliverReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return
        val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (smsMessages.isNullOrEmpty()) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val subscriptionId = intent.subscriptionIdOrNull()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val grouped = smsMessages.groupBy { it.originatingAddress.orEmpty() }
                grouped.forEach { (sender, parts) ->
                    val fullBody = parts.joinToString(separator = "") { it.messageBody.orEmpty() }
                    val timestamp = parts.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
                    if (fullBody.isBlank()) return@forEach

                    IncomingSmsProcessor.processIncoming(
                        context = appContext,
                        sender = sender,
                        body = fullBody,
                        timestamp = timestamp,
                        persistToTelephony = true,
                        notifyUser = true,
                        subscriptionId = subscriptionId
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error processing delivered SMS", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

internal fun Intent.subscriptionIdOrNull(): Int? {
    val extras = extras ?: return null
    val keys = listOf(
        "subscription",
        SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX,
        "android.telephony.extra.SUBSCRIPTION_INDEX"
    )
    for (key in keys) {
        if (extras.containsKey(key)) {
            val value = extras.getInt(key, SubscriptionManager.INVALID_SUBSCRIPTION_ID)
            if (value != SubscriptionManager.INVALID_SUBSCRIPTION_ID) return value
        }
    }
    return null
}
