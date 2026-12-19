package ir.salehi.payam.sms

import android.content.Context
import android.util.Log
import ir.salehi.payam.data.local.PayamYarDatabase
import ir.salehi.payam.data.local.SmsDao
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.data.parser.LocalPersianSmsParser
import ir.salehi.payam.data.spam.SpamBlocklistMatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "IncomingSmsProcessor"
private const val DEDUP_WINDOW_MS = 15_000L

/**
 * Single processing path for incoming SMS so SMS_DELIVER and SMS_RECEIVED
 * cannot persist or notify the same message twice.
 */
object IncomingSmsProcessor {

    private val mutex = Mutex()
    private val recentKeys = ConcurrentHashMap<String, Long>()

    suspend fun processIncoming(
        context: Context,
        sender: String,
        body: String,
        timestamp: Long,
        persistToTelephony: Boolean,
        notifyUser: Boolean,
        subscriptionId: Int? = null
    ) {
        if (sender.isBlank() && body.isBlank()) return
        if (body.isBlank()) return

        mutex.withLock {
            pruneRecentKeys()
            val key = dedupKey(sender, body, timestamp)
            if (recentKeys.containsKey(key)) {
                Log.d(TAG, "Skipping duplicate in-memory SMS from $sender")
                return
            }

            val dao = PayamYarDatabase.getInstance(context).smsDao()
            val existing = dao.findRecentDuplicate(
                senderAddress = sender,
                body = body,
                fromTimestamp = timestamp - DEDUP_WINDOW_MS,
                toTimestamp = timestamp + DEDUP_WINDOW_MS
            ) ?: findDuplicateByCanonicalAddress(dao, sender, body, timestamp)

            if (existing != null) {
                recentKeys[key] = System.currentTimeMillis()
                Log.d(TAG, "Skipping duplicate Room SMS id=${existing.id} from $sender")
                return
            }

            val reader = SmsContentReader(context)
            val systemId = if (persistToTelephony) {
                SmsTelephonyStore.insertInbox(
                    context = context,
                    address = sender,
                    body = body,
                    timestamp = timestamp,
                    subscriptionId = subscriptionId
                )
            } else {
                resolveSystemInboxId(context, sender, body, timestamp)
            }

            val resolvedName = reader.resolveContactName(sender) ?: sender
            val entityId = systemId ?: syntheticId(sender, timestamp)
            val blocklist = PayamYarDatabase.getInstance(context).spamBlocklistDao().getAllOnce()
            var parsed = LocalPersianSmsParser.parse(
                id = entityId,
                senderAddress = sender,
                senderName = resolvedName,
                body = body,
                timestamp = timestamp
            ).copy(isOutgoing = false, isRead = false)
            if (SpamBlocklistMatcher.shouldClassifyAsSpam(blocklist, sender, body)) {
                parsed = parsed.copy(category = SmsCategory.SPAM.name, confidence = 1.0f)
            }

            dao.upsert(parsed)
            recentKeys[key] = System.currentTimeMillis()

            if (notifyUser) {
                val threadDao = PayamYarDatabase.getInstance(context).threadDao()
                val muted = threadDao.getBySender(sender)?.isMuted == true ||
                    threadDao.getBySender(SmsAddressUtils.canonical(sender))?.isMuted == true
                if (!muted) {
                    SmsNotificationHelper.showIncomingSmsNotification(context, parsed)
                }
            }
        }
    }

    fun syntheticId(sender: String, timestamp: Long): Long {
        return (timestamp shl 4) xor sender.hashCode().toLong()
    }

    private suspend fun findDuplicateByCanonicalAddress(
        dao: SmsDao,
        sender: String,
        body: String,
        timestamp: Long
    ) = dao.getRecentIncoming(timestamp - DEDUP_WINDOW_MS, timestamp + DEDUP_WINDOW_MS)
        .firstOrNull { row ->
            !row.isOutgoing && row.body == body && SmsAddressUtils.matches(row.senderAddress, sender)
        }

    private suspend fun resolveSystemInboxId(
        context: Context,
        sender: String,
        body: String,
        timestamp: Long
    ): Long? {
        repeat(4) { attempt ->
            val found = SmsTelephonyStore.findRecentInboxId(context, sender, body, timestamp)
            if (found != null) return found
            if (attempt < 3) delay(150L)
        }
        return null
    }

    private fun dedupKey(sender: String, body: String, timestamp: Long): String {
        val bucket = timestamp / 2_000L
        return "${SmsAddressUtils.canonical(sender)}|$bucket|${body.hashCode()}"
    }

    private fun pruneRecentKeys() {
        val cutoff = System.currentTimeMillis() - 60_000L
        val iterator = recentKeys.entries.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().value < cutoff) iterator.remove()
        }
    }
}
