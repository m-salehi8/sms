package ir.salehi.payam.data.repository

import android.content.Context
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.local.ConversationThreadEntity
import ir.salehi.payam.data.local.PayamYarDatabase
import ir.salehi.payam.data.local.ScheduledSmsEntity
import ir.salehi.payam.data.local.ScheduledSmsStatus
import ir.salehi.payam.data.local.SpamBlocklistEntity
import ir.salehi.payam.data.local.SpamBlocklistType
import ir.salehi.payam.data.local.SmsDao
import ir.salehi.payam.data.local.ThreadDao
import ir.salehi.payam.data.spam.SpamOptOutHelper
import ir.salehi.payam.work.PayamWorkScheduler
import ir.salehi.payam.data.search.SmsSearchHelper
import ir.salehi.payam.data.model.ClassificationSource
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.data.parser.LocalPersianSmsParser
import ir.salehi.payam.sms.DefaultSmsRoleHelper
import ir.salehi.payam.sms.DeviceContact
import ir.salehi.payam.sms.SmsAddressUtils
import ir.salehi.payam.sms.SmsContentReader
import ir.salehi.payam.sms.SmsNotificationHelper
import ir.salehi.payam.sms.DualSimHelper
import ir.salehi.payam.sms.SimLine
import ir.salehi.payam.sms.SmsSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.abs

data class SyncSummary(
    val totalRead: Int,
    val newlyAdded: Int
)

data class ThreadMetadataSnapshot(
    val pinnedSenders: Set<String> = emptySet(),
    val archivedSenders: Set<String> = emptySet(),
    val mutedSenders: Set<String> = emptySet(),
    val markedUnreadSenders: Set<String> = emptySet(),
    val draftsBySender: Map<String, String> = emptyMap(),
    val preferredSimBySender: Map<String, Int> = emptyMap()
)

class SmsRepository(
    private val context: Context,
    private val smsDao: SmsDao,
    private val threadDao: ThreadDao,
    private val smsContentReader: SmsContentReader,
    private val smsSender: SmsSender
) {
    private val syncMutex = Mutex()

    private val spamBlocklistDao get() = PayamYarDatabase.getInstance(context).spamBlocklistDao()
    private val scheduledSmsDao get() = PayamYarDatabase.getInstance(context).scheduledSmsDao()

    val allMessages: Flow<List<ClassifiedSmsEntity>> = smsDao.observeAll()

    val spamBlocklistEntries: Flow<List<SpamBlocklistEntity>> =
        PayamYarDatabase.getInstance(context).spamBlocklistDao().observeAll()

    val threadMetadata: Flow<ThreadMetadataSnapshot> = threadDao.observeAll().map { rows ->
        ThreadMetadataSnapshot(
            pinnedSenders = rows.filter { it.isPinned }.map { it.senderAddress }.toSet(),
            archivedSenders = rows.filter { it.isArchived }.map { it.senderAddress }.toSet(),
            mutedSenders = rows.filter { it.isMuted }.map { it.senderAddress }.toSet(),
            markedUnreadSenders = rows.filter { it.markedUnread }.map { it.senderAddress }.toSet(),
            draftsBySender = rows.mapNotNull { row ->
                row.draftText.takeIf { it.isNotBlank() }?.let { row.senderAddress to it }
            }.toMap(),
            preferredSimBySender = rows.mapNotNull { row ->
                row.preferredSubscriptionId.takeIf { it >= 0 }?.let { row.senderAddress to it }
            }.toMap()
        )
    }

    fun hasSmsPermission(): Boolean = smsContentReader.hasReadSmsPermission()

    fun hasSendSmsPermission(): Boolean = smsContentReader.hasSendSmsPermission()

    fun hasContactsPermission(): Boolean = smsContentReader.hasContactsPermission()

    fun isDefaultSmsApp(): Boolean = DefaultSmsRoleHelper.isDefaultSmsApp(context)

    fun getAvailableSimLines(): List<SimLine> = DualSimHelper.listActiveSimLines(context)

    suspend fun loadContacts(): List<DeviceContact> = smsContentReader.readDeviceContacts()

    suspend fun syncDeviceInbox(): SyncSummary = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val rawList = smsContentReader.readAllMessages(limit = 500)
            if (rawList.isEmpty()) return@withLock SyncSummary(0, 0)

            val existing = smsDao.getAllOnce().toMutableList()
            val existingIds = existing.map { it.id }.toHashSet()
            val newItems = mutableListOf<ClassifiedSmsEntity>()

            rawList.forEach { raw ->
                if (raw.id in existingIds) return@forEach

                val duplicate = existing.firstOrNull { row ->
                    row.body == raw.body &&
                        row.isOutgoing == raw.isOutgoing &&
                        abs(row.timestamp - raw.timestamp) <= 15_000L &&
                        SmsAddressUtils.matches(row.senderAddress, raw.senderAddress)
                }
                if (duplicate != null) {
                    if (duplicate.id != raw.id) {
                        smsDao.deleteById(duplicate.id)
                        val replaced = duplicate.copy(id = raw.id, isRead = raw.isRead || duplicate.isRead)
                        smsDao.upsert(replaced)
                        existing.removeAll { it.id == duplicate.id }
                        existing.add(replaced)
                        existingIds.remove(duplicate.id)
                        existingIds.add(raw.id)
                    }
                    return@forEach
                }

                val entity = if (raw.isOutgoing) {
                    ClassifiedSmsEntity(
                        id = raw.id,
                        senderAddress = raw.senderAddress,
                        senderName = raw.senderName,
                        body = raw.body,
                        timestamp = raw.timestamp,
                        category = SmsCategory.PERSONAL.name,
                        classificationSource = ClassificationSource.LOCAL.name,
                        confidence = 1.0f,
                        isOutgoing = true,
                        isRead = true
                    )
                } else {
                    LocalPersianSmsParser.parse(
                        id = raw.id,
                        senderAddress = raw.senderAddress,
                        senderName = raw.senderName,
                        body = raw.body,
                        timestamp = raw.timestamp
                    ).copy(
                        isOutgoing = false,
                        isRead = raw.isRead
                    )
                }
                newItems.add(entity)
                existing.add(entity)
                existingIds.add(raw.id)
            }
            if (newItems.isNotEmpty()) {
                smsDao.insertAllIgnore(newItems)
            }
            refreshContactDisplayNames()
            SyncSummary(totalRead = rawList.size, newlyAdded = newItems.size)
        }
    }

    suspend fun sendSms(
        recipientAddress: String,
        recipientName: String,
        body: String,
        subscriptionId: Int? = null
    ): ClassifiedSmsEntity = withContext(Dispatchers.IO) {
        val resolvedName = recipientName.ifBlank {
            smsContentReader.resolveContactName(recipientAddress) ?: recipientAddress
        }
        val sentEntity = smsSender.sendSms(
            recipientAddress = recipientAddress,
            recipientName = resolvedName,
            body = body,
            subscriptionId = subscriptionId
        )
        smsDao.upsert(sentEntity)
        clearDraft(recipientAddress)
        sentEntity
    }

    suspend fun markThreadRead(senderAddress: String) = withContext(Dispatchers.IO) {
        smsDao.markThreadAsRead(senderAddress)
        smsDao.getDistinctSenders()
            .filter { SmsAddressUtils.matches(it, senderAddress) && it != senderAddress }
            .forEach { smsDao.markThreadAsRead(it) }
        ensureThread(senderAddress)
        threadDao.setMarkedUnread(senderAddress, marked = false)
        smsContentReader.markThreadReadInSystem(senderAddress)
        SmsNotificationHelper.cancelThreadNotifications(context, senderAddress)
    }

    suspend fun markThreadsRead(senderAddresses: Collection<String>) = withContext(Dispatchers.IO) {
        senderAddresses.forEach { markThreadRead(it) }
    }

    suspend fun markThreadUnread(senderAddress: String) = withContext(Dispatchers.IO) {
        val latest = smsDao.getLatestIncomingForSender(senderAddress)
            ?: smsDao.getDistinctSenders()
                .firstOrNull { SmsAddressUtils.matches(it, senderAddress) }
                ?.let { smsDao.getLatestIncomingForSender(it) }
        if (latest != null) {
            smsDao.setRead(latest.id, isRead = false)
        }
        ensureThread(senderAddress)
        threadDao.setMarkedUnread(senderAddress, marked = true)
    }

    suspend fun markAllRead(): Int = withContext(Dispatchers.IO) {
        val count = smsDao.markAllAsRead()
        smsContentReader.markAllReadInSystem()
        SmsNotificationHelper.cancelAllNotifications(context)
        count
    }

    suspend fun reclassifyAllLocal(): Int = withContext(Dispatchers.IO) {
        val all = smsDao.getAllOnce()
        val updated = all.mapNotNull { existing ->
            if (existing.sourceEnum == ClassificationSource.MANUAL || existing.isOutgoing) return@mapNotNull null
            val reparsed = LocalPersianSmsParser.parse(
                id = existing.id,
                senderAddress = existing.senderAddress,
                senderName = existing.senderName,
                body = existing.body,
                timestamp = existing.timestamp
            )
            reparsed.copy(
                isCouponUsed = existing.isCouponUsed,
                isPinned = existing.isPinned,
                isOutgoing = false,
                isRead = existing.isRead
            )
        }
        if (updated.isNotEmpty()) {
            smsDao.upsertAll(updated)
        }
        updated.size
    }

    suspend fun addAndClassifyManualTestSms(
        sender: String,
        body: String
    ): ClassifiedSmsEntity = withContext(Dispatchers.IO) {
        val id = -System.currentTimeMillis()
        val cleanSender = sender.trim().ifBlank { "Test Sender" }
        val localParsed = LocalPersianSmsParser.parse(
            id = id,
            senderAddress = cleanSender,
            senderName = cleanSender,
            body = body.trim(),
            timestamp = System.currentTimeMillis()
        )
        smsDao.upsert(localParsed)
        localParsed
    }

    suspend fun setCouponUsed(id: Long, used: Boolean) = smsDao.setCouponUsed(id, used)

    suspend fun updateCategoryManual(id: Long, category: SmsCategory) =
        smsDao.updateCategoryManual(id, category.name)

    suspend fun updateSenderCategoryManual(senderAddress: String, category: SmsCategory) =
        smsDao.updateSenderCategoryManual(senderAddress, category.name)

    suspend fun deleteMessage(id: Long) = smsDao.deleteById(id)

    suspend fun deleteThread(senderAddress: String): List<ClassifiedSmsEntity> = withContext(Dispatchers.IO) {
        val snapshot = smsDao.getAllOnce().filter {
            SmsAddressUtils.matches(it.senderAddress, senderAddress)
        }
        snapshot.forEach { smsDao.deleteById(it.id) }
        threadDao.deleteBySender(senderAddress)
        snapshot
    }

    suspend fun restoreMessages(messages: List<ClassifiedSmsEntity>) = withContext(Dispatchers.IO) {
        if (messages.isNotEmpty()) {
            smsDao.upsertAll(messages)
        }
    }

    suspend fun refreshContactDisplayNames(): Int = withContext(Dispatchers.IO) {
        if (!hasContactsPermission()) return@withContext 0
        var updated = 0
        smsDao.getDistinctSenders().forEach { address ->
            val resolved = smsContentReader.resolveContactName(address) ?: return@forEach
            if (resolved != address) {
                smsDao.updateSenderNameForAddress(address, resolved)
                updated++
            }
        }
        updated
    }

    suspend fun isThreadMuted(senderAddress: String): Boolean = withContext(Dispatchers.IO) {
        if (threadDao.getBySender(senderAddress)?.isMuted == true) return@withContext true
        val canonical = SmsAddressUtils.canonical(senderAddress)
        if (canonical.isNotBlank() && canonical != senderAddress) {
            return@withContext threadDao.getBySender(canonical)?.isMuted == true
        }
        false
    }

    suspend fun ensureThread(senderAddress: String): ConversationThreadEntity = withContext(Dispatchers.IO) {
        val existing = threadDao.getBySender(senderAddress)
        if (existing != null) return@withContext existing
        val created = ConversationThreadEntity(senderAddress = senderAddress)
        threadDao.insertIgnore(created)
        created
    }

    suspend fun migrateLegacyThreadPrefs(
        pinned: Set<String>,
        archived: Set<String>,
        muted: Set<String>
    ) = withContext(Dispatchers.IO) {
        val all = (pinned + archived + muted).filter { it.isNotBlank() }
        all.forEach { sender ->
            val existing = threadDao.getBySender(sender)
                ?: ConversationThreadEntity(senderAddress = sender)
            threadDao.upsert(
                existing.copy(
                    isPinned = existing.isPinned || sender in pinned,
                    isArchived = existing.isArchived || sender in archived,
                    isMuted = existing.isMuted || sender in muted
                )
            )
        }
    }

    suspend fun setThreadPinned(senderAddress: String, pinned: Boolean) = withContext(Dispatchers.IO) {
        ensureThread(senderAddress)
        threadDao.setPinned(senderAddress, pinned)
    }

    suspend fun setThreadArchived(senderAddress: String, archived: Boolean) = withContext(Dispatchers.IO) {
        ensureThread(senderAddress)
        threadDao.setArchived(senderAddress, archived)
    }

    suspend fun setThreadMuted(senderAddress: String, muted: Boolean) = withContext(Dispatchers.IO) {
        ensureThread(senderAddress)
        threadDao.setMuted(senderAddress, muted)
    }

    suspend fun saveDraft(senderAddress: String, draft: String) = withContext(Dispatchers.IO) {
        ensureThread(senderAddress)
        threadDao.setDraft(senderAddress, draft)
    }

    suspend fun clearDraft(senderAddress: String) = withContext(Dispatchers.IO) {
        threadDao.setDraft(senderAddress, "")
    }

    suspend fun loadDraft(senderAddress: String): String = withContext(Dispatchers.IO) {
        threadDao.getBySender(senderAddress)?.draftText.orEmpty()
    }

    suspend fun setPreferredSubscription(senderAddress: String, subscriptionId: Int) = withContext(Dispatchers.IO) {
        ensureThread(senderAddress)
        threadDao.setPreferredSubscription(senderAddress, subscriptionId)
    }

    fun filterMessagesForSearch(
        messages: List<ClassifiedSmsEntity>,
        query: String,
        category: SmsCategory?
    ): List<ClassifiedSmsEntity> {
        val normalized = SmsSearchHelper.normalizeQuery(query)
        val byCategory = SmsSearchHelper.filterByCategory(messages, category)
        if (normalized.isEmpty()) return byCategory
        return byCategory.filter { SmsSearchHelper.matchesMessage(it, normalized) }
    }

    suspend fun addSpamBlocklistEntry(type: SpamBlocklistType, rawValue: String) = withContext(Dispatchers.IO) {
        val value = rawValue.trim()
        if (value.isEmpty()) return@withContext
        runCatching {
            spamBlocklistDao.insert(
                SpamBlocklistEntity(entryType = type.name, value = value)
            )
        }
    }

    suspend fun removeSpamBlocklistEntry(id: Long) = withContext(Dispatchers.IO) {
        spamBlocklistDao.deleteById(id)
    }

    suspend fun scheduleSms(
        recipientAddress: String,
        recipientName: String,
        body: String,
        scheduledAtMillis: Long,
        subscriptionId: Int?
    ): Long = withContext(Dispatchers.IO) {
        val id = scheduledSmsDao.insert(
            ScheduledSmsEntity(
                recipientAddress = recipientAddress.trim(),
                recipientName = recipientName.trim().ifBlank { recipientAddress.trim() },
                body = body.trim(),
                scheduledAtMillis = scheduledAtMillis,
                subscriptionId = subscriptionId,
                status = ScheduledSmsStatus.PENDING.name
            )
        )
        PayamWorkScheduler.enqueueNextScheduledSms(context)
        id
    }

    suspend fun sendPromoOptOut11(senderAddress: String, senderName: String) = withContext(Dispatchers.IO) {
        sendSms(
            recipientAddress = senderAddress,
            recipientName = senderName,
            body = SpamOptOutHelper.optOutReplyText()
        )
        setThreadMuted(senderAddress, muted = true)
        setThreadArchived(senderAddress, archived = true)
    }
}
