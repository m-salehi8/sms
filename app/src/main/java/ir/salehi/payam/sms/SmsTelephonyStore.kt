package ir.salehi.payam.sms

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.Telephony
import android.util.Log

private const val TAG = "SmsTelephonyStore"

/**
 * Writes Inbox / Outbox / Sent rows into Telephony.Sms with the columns a
 * default SMS app is expected to persist: thread_id, date, read, and type.
 */
object SmsTelephonyStore {

    fun threadIdFor(context: Context, address: String): Long? {
        if (address.isBlank()) return null
        return runCatching {
            Telephony.Threads.getOrCreateThreadId(context, address)
        }.onFailure { e ->
            Log.w(TAG, "Could not resolve thread_id for $address", e)
        }.getOrNull()
    }

    fun insertInbox(
        context: Context,
        address: String,
        body: String,
        timestamp: Long,
        subscriptionId: Int? = null
    ): Long? {
        val values = baseValues(context, address, body, timestamp, subscriptionId).apply {
            put(Telephony.Sms.READ, 0)
            put(Telephony.Sms.SEEN, 0)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
        }
        return insert(context, Telephony.Sms.Inbox.CONTENT_URI, values)
    }

    fun insertOutbox(
        context: Context,
        address: String,
        body: String,
        timestamp: Long,
        subscriptionId: Int? = null
    ): Long? {
        val values = baseValues(context, address, body, timestamp, subscriptionId).apply {
            put(Telephony.Sms.READ, 1)
            put(Telephony.Sms.SEEN, 1)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_OUTBOX)
        }
        return insert(context, Telephony.Sms.Outbox.CONTENT_URI, values)
            ?: insert(context, Telephony.Sms.CONTENT_URI, values)
    }

    fun insertSent(
        context: Context,
        address: String,
        body: String,
        timestamp: Long,
        subscriptionId: Int? = null
    ): Long? {
        val values = baseValues(context, address, body, timestamp, subscriptionId).apply {
            put(Telephony.Sms.READ, 1)
            put(Telephony.Sms.SEEN, 1)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
            put(Telephony.Sms.DATE_SENT, timestamp)
        }
        return insert(context, Telephony.Sms.Sent.CONTENT_URI, values)
    }

    fun markSent(context: Context, messageId: Long) {
        updateType(context, messageId, Telephony.Sms.MESSAGE_TYPE_SENT)
    }

    fun markFailed(context: Context, messageId: Long) {
        updateType(context, messageId, Telephony.Sms.MESSAGE_TYPE_FAILED)
    }

    fun findRecentInboxId(
        context: Context,
        address: String,
        body: String,
        timestamp: Long,
        windowMs: Long = 15_000L
    ): Long? {
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )
        val from = (timestamp - windowMs).coerceAtLeast(0L)
        val to = timestamp + windowMs
        return runCatching {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                "${Telephony.Sms.DATE} BETWEEN ? AND ?",
                arrayOf(from.toString(), to.toString()),
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(Telephony.Sms._ID)
                val addrIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
                while (cursor.moveToNext()) {
                    val rowAddress = if (addrIdx >= 0) cursor.getString(addrIdx).orEmpty() else ""
                    val rowBody = if (bodyIdx >= 0) cursor.getString(bodyIdx).orEmpty() else ""
                    if (rowBody == body && SmsAddressUtils.matches(rowAddress, address) && idIdx >= 0) {
                        return@use cursor.getLong(idIdx)
                    }
                }
                null
            }
        }.onFailure { e ->
            Log.w(TAG, "Inbox lookup failed", e)
        }.getOrNull()
    }

    private fun baseValues(
        context: Context,
        address: String,
        body: String,
        timestamp: Long,
        subscriptionId: Int?
    ): ContentValues {
        return ContentValues().apply {
            put(Telephony.Sms.ADDRESS, address)
            put(Telephony.Sms.BODY, body)
            put(Telephony.Sms.DATE, timestamp)
            put(Telephony.Sms.DATE_SENT, timestamp)
            threadIdFor(context, address)?.let { put(Telephony.Sms.THREAD_ID, it) }
            if (subscriptionId != null && subscriptionId >= 0) {
                put(Telephony.Sms.SUBSCRIPTION_ID, subscriptionId)
            }
        }
    }

    private fun insert(context: Context, uri: Uri, values: ContentValues): Long? {
        return runCatching {
            val inserted = context.contentResolver.insert(uri, values)
            inserted?.lastPathSegment?.toLongOrNull()
        }.onFailure { e ->
            Log.e(TAG, "Failed inserting SMS into $uri", e)
        }.getOrNull()
    }

    private fun updateType(context: Context, messageId: Long, type: Int) {
        if (messageId <= 0L) return
        runCatching {
            val values = ContentValues().apply {
                put(Telephony.Sms.TYPE, type)
                if (type == Telephony.Sms.MESSAGE_TYPE_SENT) {
                    put(Telephony.Sms.DATE_SENT, System.currentTimeMillis())
                    put(Telephony.Sms.READ, 1)
                    put(Telephony.Sms.SEEN, 1)
                }
            }
            context.contentResolver.update(
                Uri.parse("content://sms/$messageId"),
                values,
                null,
                null
            )
        }.onFailure { e ->
            Log.w(TAG, "Failed updating SMS $messageId to type $type", e)
        }
    }
}
