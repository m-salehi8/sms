package ir.salehi.payam.sms

import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import android.util.Log
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.ClassificationSource
import ir.salehi.payam.data.model.SmsCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "SmsSender"
internal const val ACTION_SMS_SENT = "ir.salehi.payam.sms.SMS_SENT"
internal const val ACTION_SMS_DELIVERED = "ir.salehi.payam.sms.SMS_DELIVERED"
internal const val EXTRA_SMS_MESSAGE_ID = "extra_sms_message_id"

object DefaultSmsRoleHelper {

    fun isDefaultSmsApp(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                roleManager?.isRoleHeld(RoleManager.ROLE_SMS) == true
            } else {
                Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
            }
        } catch (_: Exception) {
            Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
        }
    }

    fun createSetDefaultSmsIntent(context: Context): Intent? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_SMS)) {
                    roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
                } else {
                    null
                }
            } else {
                Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
                    putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}

class SmsSender(private val context: Context) {

    @Suppress("DEPRECATION")
    private fun getSmsManager(subscriptionId: Int? = null): SmsManager {
        val resolvedSubId = subscriptionId
            ?: runCatching { SubscriptionManager.getDefaultSmsSubscriptionId() }.getOrNull()

        if (resolvedSubId != null && resolvedSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            runCatching {
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val base = context.getSystemService(SmsManager::class.java) ?: SmsManager.getDefault()
                    base.createForSubscriptionId(resolvedSubId)
                } else {
                    SmsManager.getSmsManagerForSubscriptionId(resolvedSubId)
                }
            }.onFailure { e ->
                Log.w(TAG, "Subscription SmsManager unavailable for subId=$resolvedSubId, falling back", e)
            }
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java) ?: SmsManager.getDefault()
        } else {
            SmsManager.getDefault()
        }
    }

    suspend fun sendSms(
        recipientAddress: String,
        recipientName: String,
        body: String,
        subscriptionId: Int? = null
    ): ClassifiedSmsEntity = withContext(Dispatchers.IO) {
        val cleanAddress = recipientAddress.trim()
        val cleanBody = body.trim()
        require(cleanAddress.isNotEmpty()) { "Invalid recipient number." }
        require(cleanBody.isNotEmpty()) { "Message cannot be empty." }

        val now = System.currentTimeMillis()
        val isDefault = DefaultSmsRoleHelper.isDefaultSmsApp(context)
        val resolvedSubId = subscriptionId
            ?: runCatching { SubscriptionManager.getDefaultSmsSubscriptionId() }.getOrNull()

        var outboxId: Long? = null
        if (isDefault) {
            outboxId = SmsTelephonyStore.insertOutbox(
                context = context,
                address = cleanAddress,
                body = cleanBody,
                timestamp = now,
                subscriptionId = resolvedSubId
            )
        }

        val smsManager = getSmsManager(resolvedSubId)
        val parts = smsManager.divideMessage(cleanBody)
        val trackingId = outboxId ?: now
        try {
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(
                    cleanAddress,
                    null,
                    parts,
                    sentIntents(trackingId, parts.size),
                    deliveredIntents(trackingId, parts.size)
                )
            } else {
                smsManager.sendTextMessage(
                    cleanAddress,
                    null,
                    cleanBody,
                    sentIntent(trackingId, 0),
                    deliveredIntent(trackingId, 0)
                )
            }
        } catch (e: Exception) {
            if (outboxId != null) {
                SmsTelephonyStore.markFailed(context, outboxId)
            }
            throw e
        }

        var insertedSystemId = outboxId
        if (isDefault) {
            if (outboxId != null) {
                SmsTelephonyStore.markSent(context, outboxId)
            } else {
                insertedSystemId = SmsTelephonyStore.insertSent(
                    context = context,
                    address = cleanAddress,
                    body = cleanBody,
                    timestamp = now,
                    subscriptionId = resolvedSubId
                )
            }
        }

        val entityId = insertedSystemId ?: -now
        ClassifiedSmsEntity(
            id = entityId,
            senderAddress = cleanAddress,
            senderName = recipientName.ifBlank { cleanAddress },
            body = cleanBody,
            timestamp = now,
            category = SmsCategory.PERSONAL.name,
            classificationSource = ClassificationSource.LOCAL.name,
            confidence = 1.0f,
            isOutgoing = true,
            isRead = true
        )
    }

    private fun pendingFlags(): Int {
        return PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    }

    private fun sentIntent(messageId: Long, partIndex: Int): PendingIntent {
        val intent = Intent(context, SmsStatusReceiver::class.java).apply {
            action = ACTION_SMS_SENT
            putExtra(EXTRA_SMS_MESSAGE_ID, messageId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(messageId, partIndex, delivered = false),
            intent,
            pendingFlags()
        )
    }

    private fun deliveredIntent(messageId: Long, partIndex: Int): PendingIntent {
        val intent = Intent(context, SmsStatusReceiver::class.java).apply {
            action = ACTION_SMS_DELIVERED
            putExtra(EXTRA_SMS_MESSAGE_ID, messageId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(messageId, partIndex, delivered = true),
            intent,
            pendingFlags()
        )
    }

    private fun sentIntents(messageId: Long, partCount: Int): ArrayList<PendingIntent> {
        return ArrayList<PendingIntent>(partCount).apply {
            repeat(partCount) { index -> add(sentIntent(messageId, index)) }
        }
    }

    private fun deliveredIntents(messageId: Long, partCount: Int): ArrayList<PendingIntent> {
        return ArrayList<PendingIntent>(partCount).apply {
            repeat(partCount) { index -> add(deliveredIntent(messageId, index)) }
        }
    }

    private fun requestCode(messageId: Long, partIndex: Int, delivered: Boolean): Int {
        val base = (messageId xor (messageId ushr 32)).toInt()
        val mixed = (base * 31) + partIndex
        return if (delivered) mixed xor 0x5f3759df.toInt() else mixed
    }
}

class SmsStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val messageId = intent.getLongExtra(EXTRA_SMS_MESSAGE_ID, -1L)
        if (messageId <= 0L) return
        if (!DefaultSmsRoleHelper.isDefaultSmsApp(context)) return

        when (intent.action) {
            ACTION_SMS_SENT -> {
                if (resultCode == android.app.Activity.RESULT_OK) {
                    SmsTelephonyStore.markSent(context, messageId)
                } else {
                    Log.w(TAG, "SMS send failed for id=$messageId result=$resultCode")
                    SmsTelephonyStore.markFailed(context, messageId)
                }
            }
            ACTION_SMS_DELIVERED -> {
                Log.d(TAG, "SMS delivery report for id=$messageId result=$resultCode")
            }
        }
    }
}
