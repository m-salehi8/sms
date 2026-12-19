package ir.salehi.payam.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val TAG = "SmsBroadcastReceiver"

class SmsBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        // When PayamYar IS the default SMS app, SmsDeliverReceiver handles everything cleanly
        if (DefaultSmsRoleHelper.isDefaultSmsApp(context)) return

        val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (smsMessages.isNullOrEmpty()) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val subscriptionId = intent.subscriptionIdOrNull()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                // Re-check inside the async window in case the default role changed
                // after onReceive started, or RoleManager briefly failed earlier.
                if (DefaultSmsRoleHelper.isDefaultSmsApp(appContext)) return@launch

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
                        persistToTelephony = false,
                        notifyUser = true,
                        subscriptionId = subscriptionId
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process incoming SMS", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
