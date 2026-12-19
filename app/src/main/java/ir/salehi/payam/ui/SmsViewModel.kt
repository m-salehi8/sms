package ir.salehi.payam.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ir.salehi.payam.data.banking.BankingAnalytics
import ir.salehi.payam.data.banking.BankingTxFilter
import ir.salehi.payam.data.banking.BankAccountSnapshot
import ir.salehi.payam.data.banking.JalaliYearMonth
import ir.salehi.payam.data.discount.DiscountExpiryHelper
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.local.SpamBlocklistEntity
import ir.salehi.payam.data.local.SpamBlocklistType
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.data.model.TransactionType
import ir.salehi.payam.data.prefs.AppLockMode
import ir.salehi.payam.data.prefs.OtpCleanupMode
import ir.salehi.payam.data.prefs.PayamSecurityPrefs
import ir.salehi.payam.data.repository.SmsRepository
import ir.salehi.payam.work.PayamWorkScheduler
import ir.salehi.payam.data.repository.ThreadMetadataSnapshot
import ir.salehi.payam.sms.DeviceContact
import ir.salehi.payam.sms.SimLine
import ir.salehi.payam.sms.SmsAddressUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "SmsViewModel"

enum class AppTab(val labelFa: String) {
    INBOX("Messages"),
    DISCOUNTS("Coupons"),
    BANKING("Banking"),
    OTP_ORDERS("OTP & Orders"),
    SPAM("Spam")
}

enum class OtpOrderSegment(val labelFa: String) {
    OTP("OTP Codes"),
    ORDER("Orders & Delivery")
}

data class ConversationThread(
    val senderAddress: String,
    val senderName: String,
    val latestMessage: ClassifiedSmsEntity,
    val messageCount: Int,
    val unreadCount: Int,
    val messages: List<ClassifiedSmsEntity>
)

data class BankingTotals(
    val totalDeposits: Long,
    val totalWithdrawals: Long,
    val currencyLabel: String,
    val banks: List<String>
)

data class PayamYarUiState(
    val allMessages: List<ClassifiedSmsEntity> = emptyList(),
    val inboxThreads: List<ConversationThread> = emptyList(),
    val allThreadsBySender: Map<String, ConversationThread> = emptyMap(),
    val latestFreshOtp: ClassifiedSmsEntity? = null,
    val discounts: List<ClassifiedSmsEntity> = emptyList(),
    val banking: List<ClassifiedSmsEntity> = emptyList(),
    val otps: List<ClassifiedSmsEntity> = emptyList(),
    val orders: List<ClassifiedSmsEntity> = emptyList(),
    val spams: List<ClassifiedSmsEntity> = emptyList(),
    val totalUnreadCount: Int = 0,
    val bankingTotals: BankingTotals = BankingTotals(0L, 0L, "Toman", emptyList()),
    val selectedTab: AppTab = AppTab.INBOX,
    val otpOrderSegment: OtpOrderSegment = OtpOrderSegment.OTP,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val debouncedSearchQuery: String = "",
    val searchCategoryFilter: SmsCategory? = null,
    val searchResults: List<ClassifiedSmsEntity> = emptyList(),
    val threadMetadata: ThreadMetadataSnapshot = ThreadMetadataSnapshot(),
    val availableSimLines: List<SimLine> = emptyList(),
    val selectedThreadSubscriptionId: Int? = null,
    val selectedBankFilter: String? = null,
    val showUsedCoupons: Boolean = false,
    val hasSmsPermission: Boolean = false,
    val hasSendSmsPermission: Boolean = false,
    val hasContactsPermission: Boolean = false,
    val isDefaultSmsApp: Boolean = false,
    val dismissedDefaultBanner: Boolean = false,
    val isSyncing: Boolean = false,
    val isSending: Boolean = false,
    val statusToast: String? = null,
    val selectedSmsForDetail: ClassifiedSmsEntity? = null,
    val selectedThreadSender: String? = null,
    val selectedThreadDraftText: String = "",
    val showNewMessageScreen: Boolean = false,
    val newMessageRecipient: String = "",
    val newMessageBody: String = "",
    val contacts: List<DeviceContact> = emptyList(),
    val showTestSmsDialog: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val bankingTxFilter: BankingTxFilter = BankingTxFilter.ALL,
    val bankingJalaliMonth: JalaliYearMonth = JalaliYearMonth.current(),
    val bankAccounts: List<BankAccountSnapshot> = emptyList(),
    val hideExpiredDiscounts: Boolean = false,
    val spamBlocklist: List<SpamBlocklistEntity> = emptyList(),
    val appLockMode: AppLockMode = AppLockMode.OFF,
    val hideNotificationBodyOnLockScreen: Boolean = false,
    val otpCleanupMode: OtpCleanupMode = OtpCleanupMode.OFF
)

private data class NavAndFilterState(
    val selectedTab: AppTab = AppTab.INBOX,
    val otpOrderSegment: OtpOrderSegment = OtpOrderSegment.OTP,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val debouncedSearchQuery: String = "",
    val searchCategoryFilter: SmsCategory? = null,
    val selectedBankFilter: String? = null,
    val showUsedCoupons: Boolean = false,
    val selectedSmsId: Long? = null,
    val selectedThreadSender: String? = null,
    val selectedThreadDraftText: String = "",
    val showNewMessageScreen: Boolean = false,
    val newMessageRecipient: String = "",
    val newMessageBody: String = "",
    val dismissedDefaultBanner: Boolean = false,
    val showTestSmsDialog: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val bankingTxFilter: BankingTxFilter = BankingTxFilter.ALL,
    val bankingJalaliYear: Int = JalaliYearMonth.current().year,
    val bankingJalaliMonthNum: Int = JalaliYearMonth.current().month
)

private data class SecurityPrefsState(
    val hideExpiredDiscounts: Boolean = false,
    val appLockMode: AppLockMode = AppLockMode.OFF,
    val hideNotificationBodyOnLockScreen: Boolean = false,
    val otpCleanupMode: OtpCleanupMode = OtpCleanupMode.OFF
)

private data class SystemStatusState(
    val hasSmsPermission: Boolean = false,
    val hasSendSmsPermission: Boolean = false,
    val hasContactsPermission: Boolean = false,
    val isDefaultSmsApp: Boolean = false,
    val isSyncing: Boolean = false,
    val isSending: Boolean = false,
    val statusToast: String? = null,
    val contacts: List<DeviceContact> = emptyList(),
    val availableSimLines: List<SimLine> = emptyList()
)

class SmsViewModel(
    private val repository: SmsRepository,
    private val securityPrefs: PayamSecurityPrefs
) : ViewModel() {

    private var syncJob: Job? = null
    private var searchDebounceJob: Job? = null
    private var draftSaveJob: Job? = null
    private val navState = MutableStateFlow(NavAndFilterState())
    private val systemState = MutableStateFlow(
        SystemStatusState(
            hasSmsPermission = repository.hasSmsPermission(),
            hasSendSmsPermission = repository.hasSendSmsPermission(),
            hasContactsPermission = repository.hasContactsPermission(),
            isDefaultSmsApp = repository.isDefaultSmsApp()
        )
    )

    private val securityState = MutableStateFlow(
        SecurityPrefsState(
            hideExpiredDiscounts = securityPrefs.hideExpiredDiscounts,
            appLockMode = securityPrefs.appLockMode,
            hideNotificationBodyOnLockScreen = securityPrefs.hideNotificationBodyOnLockScreen,
            otpCleanupMode = securityPrefs.otpCleanupMode
        )
    )

    private data class CoreSmsSnapshot(
        val allMessages: List<ClassifiedSmsEntity>,
        val threadMeta: ThreadMetadataSnapshot,
        val blocklist: List<SpamBlocklistEntity>,
        val nav: NavAndFilterState,
        val sys: SystemStatusState
    )

    val uiState: StateFlow<PayamYarUiState> = combine(
        repository.allMessages,
        repository.threadMetadata,
        repository.spamBlocklistEntries,
        navState,
        systemState
    ) { allMessages, threadMeta, blocklist, nav, sys ->
        CoreSmsSnapshot(allMessages, threadMeta, blocklist, nav, sys)
    }.combine(securityState) { core, security ->
        val allMessages = core.allMessages
        val threadMeta = core.threadMeta
        val blocklist = core.blocklist
        val nav = core.nav
        val sys = core.sys
        val activeSearchQuery = if (nav.isSearchActive) nav.debouncedSearchQuery else ""
        val filteredMessages = if (activeSearchQuery.isBlank() && nav.searchCategoryFilter == null) {
            allMessages
        } else {
            repository.filterMessagesForSearch(
                messages = allMessages,
                query = activeSearchQuery,
                category = nav.searchCategoryFilter
            )
        }
        val searchOnlyResults = if (nav.isSearchActive && activeSearchQuery.isNotBlank()) {
            filteredMessages.sortedByDescending { it.timestamp }
        } else {
            emptyList()
        }

        var discounts = filteredMessages
            .filter { it.categoryEnum == SmsCategory.DISCOUNT && !it.isOutgoing }
            .sortedWith(compareBy<ClassifiedSmsEntity> { it.isCouponUsed }.thenByDescending { it.timestamp })
        if (security.hideExpiredDiscounts && !nav.showUsedCoupons) {
            discounts = discounts.filter { !DiscountExpiryHelper.isExpired(it) }
        }

        val allBanking = filteredMessages.filter { it.categoryEnum == SmsCategory.BANKING && !it.isOutgoing }
        val jalaliMonth = JalaliYearMonth(nav.bankingJalaliYear, nav.bankingJalaliMonthNum)
        var monthBanking = BankingAnalytics.filterByMonth(allBanking, jalaliMonth)
        monthBanking = BankingAnalytics.filterByTxType(monthBanking, nav.bankingTxFilter)
        val filteredBanking = if (nav.selectedBankFilter == null) {
            monthBanking
        } else {
            monthBanking.filter { it.bankName == nav.selectedBankFilter }
        }
        val bankAccounts = BankingAnalytics.detectAccounts(monthBanking)
        val bankingTotals = BankingAnalytics.computeTotals(filteredBanking, ::normalizeToToman)

        val otps = filteredMessages.filter { it.categoryEnum == SmsCategory.OTP && !it.isOutgoing }
        val orders = filteredMessages.filter { it.categoryEnum == SmsCategory.ORDER && !it.isOutgoing }
        val spams = filteredMessages.filter { it.categoryEnum == SmsCategory.SPAM && !it.isOutgoing }

        // Main SMS Inbox: clean non-promotional, non-discount, non-bank conversations (Personal + Outgoing + Orders + OTPs)
        val cleanInboxMessages = filteredMessages.filter { msg ->
            msg.isOutgoing ||
                msg.categoryEnum == SmsCategory.PERSONAL ||
                msg.categoryEnum == SmsCategory.ORDER ||
                msg.categoryEnum == SmsCategory.OTP
        }

        val allThreads = buildThreads(
            messages = allMessages,
            metadata = threadMeta,
            contacts = sys.contacts
        )
        val allThreadsMap = allThreads.associateBy { it.senderAddress }
        val inboxThreads = if (nav.isSearchActive && activeSearchQuery.isNotBlank()) {
            buildThreads(
                messages = cleanInboxMessages,
                metadata = threadMeta,
                contacts = sys.contacts
            )
        } else {
            allThreads.filter { thread ->
                val latest = thread.latestMessage
                latest.isOutgoing ||
                    latest.categoryEnum == SmsCategory.PERSONAL ||
                    latest.categoryEnum == SmsCategory.ORDER ||
                    latest.categoryEnum == SmsCategory.OTP
            }
        }

        val selectedDetail = nav.selectedSmsId?.let { id -> allMessages.firstOrNull { it.id == id } }

        val latestOtp = allMessages
            .filter { it.categoryEnum == SmsCategory.OTP && !it.otpCode.isNullOrBlank() && !it.isOutgoing }
            .maxByOrNull { it.timestamp }

        val totalUnread = allMessages.count { !it.isRead && !it.isOutgoing }

        val preferredSubId = nav.selectedThreadSender?.let { sender ->
            threadMeta.preferredSimBySender[sender]
                ?: threadMeta.preferredSimBySender[SmsAddressUtils.canonical(sender)]
        }

        PayamYarUiState(
            allMessages = if (nav.isSearchActive && activeSearchQuery.isNotBlank()) {
                searchOnlyResults
            } else {
                filteredMessages
            },
            inboxThreads = inboxThreads,
            allThreadsBySender = allThreadsMap,
            latestFreshOtp = latestOtp,
            discounts = discounts,
            banking = filteredBanking,
            otps = otps,
            orders = orders,
            spams = spams,
            totalUnreadCount = totalUnread,
            bankingTotals = bankingTotals,
            bankingTxFilter = nav.bankingTxFilter,
            bankingJalaliMonth = jalaliMonth,
            bankAccounts = bankAccounts,
            hideExpiredDiscounts = security.hideExpiredDiscounts,
            spamBlocklist = blocklist,
            appLockMode = security.appLockMode,
            hideNotificationBodyOnLockScreen = security.hideNotificationBodyOnLockScreen,
            otpCleanupMode = security.otpCleanupMode,
            selectedTab = nav.selectedTab,
            otpOrderSegment = nav.otpOrderSegment,
            isSearchActive = nav.isSearchActive,
            searchQuery = nav.searchQuery,
            debouncedSearchQuery = nav.debouncedSearchQuery,
            searchCategoryFilter = nav.searchCategoryFilter,
            searchResults = searchOnlyResults,
            threadMetadata = threadMeta,
            availableSimLines = sys.availableSimLines,
            selectedThreadSubscriptionId = preferredSubId,
            selectedBankFilter = nav.selectedBankFilter,
            showUsedCoupons = nav.showUsedCoupons,
            hasSmsPermission = sys.hasSmsPermission,
            hasSendSmsPermission = sys.hasSendSmsPermission,
            hasContactsPermission = sys.hasContactsPermission,
            isDefaultSmsApp = sys.isDefaultSmsApp,
            dismissedDefaultBanner = nav.dismissedDefaultBanner,
            isSyncing = sys.isSyncing,
            isSending = sys.isSending,
            statusToast = sys.statusToast,
            selectedSmsForDetail = selectedDetail,
            selectedThreadSender = nav.selectedThreadSender,
            selectedThreadDraftText = nav.selectedThreadDraftText,
            showNewMessageScreen = nav.showNewMessageScreen,
            newMessageRecipient = nav.newMessageRecipient,
            newMessageBody = nav.newMessageBody,
            contacts = sys.contacts,
            showTestSmsDialog = nav.showTestSmsDialog,
            showSettingsSheet = nav.showSettingsSheet
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PayamYarUiState(
            hasSmsPermission = repository.hasSmsPermission(),
            hasSendSmsPermission = repository.hasSendSmsPermission(),
            hasContactsPermission = repository.hasContactsPermission(),
            isDefaultSmsApp = repository.isDefaultSmsApp()
        )
    )

    init {
        refreshSimLines()
        if (repository.hasSmsPermission()) {
            syncInbox()
        }
        if (repository.hasContactsPermission()) {
            loadContacts()
        }
    }

    private fun resolveDisplayName(
        address: String,
        messages: List<ClassifiedSmsEntity>,
        contacts: List<DeviceContact>
    ): String {
        val fromMessage = messages.firstOrNull { it.senderName.isNotBlank() && it.senderName != address }?.senderName
        if (fromMessage != null && !SmsAddressUtils.looksLikePhoneNumber(fromMessage)) return fromMessage
        val normalized = address.replace(Regex("[\\s\\-()]"), "")
        val fromContacts = contacts.firstOrNull { contact ->
            val key = contact.phoneNumber.replace(Regex("[\\s\\-()]"), "")
            key == normalized || key.endsWith(normalized.takeLast(10)) || normalized.endsWith(key.takeLast(10))
        }?.name
        return fromContacts ?: fromMessage ?: messages.first().senderName.ifBlank { address }
    }

    private fun buildThreads(
        messages: List<ClassifiedSmsEntity>,
        metadata: ThreadMetadataSnapshot,
        contacts: List<DeviceContact>
    ): List<ConversationThread> {
        return messages
            .groupBy { it.senderAddress.ifBlank { it.senderName } }
            .map { (addr, msgs) ->
                val sortedDesc = msgs.sortedByDescending { it.timestamp }
                val bestName = resolveDisplayName(addr, sortedDesc, contacts)
                val rawUnread = sortedDesc.count { !it.isRead && !it.isOutgoing }
                val forceUnread = addr in metadata.markedUnreadSenders ||
                    SmsAddressUtils.canonical(addr) in metadata.markedUnreadSenders
                val unreadCount = if (forceUnread && rawUnread == 0) 1 else rawUnread
                ConversationThread(
                    senderAddress = addr,
                    senderName = bestName,
                    latestMessage = sortedDesc.first(),
                    messageCount = sortedDesc.size,
                    unreadCount = unreadCount,
                    messages = sortedDesc.reversed()
                )
            }
            .sortedWith(
                compareByDescending<ConversationThread> { thread ->
                    thread.senderAddress in metadata.pinnedSenders ||
                        thread.latestMessage.isPinned
                }.thenByDescending { it.latestMessage.timestamp }
            )
    }

    private fun normalizeToToman(amount: Long, currencyLabel: String?): Long {
        if (amount <= 0L) return 0L
        return if (currencyLabel == "ریال" && amount >= 10L) amount / 10L else amount
    }

    fun refreshSystemStatus() {
        val smsGranted = repository.hasSmsPermission()
        val sendGranted = repository.hasSendSmsPermission()
        val contactsGranted = repository.hasContactsPermission()
        val isDefault = repository.isDefaultSmsApp()
        refreshSimLines()
        systemState.value = systemState.value.copy(
            hasSmsPermission = smsGranted,
            hasSendSmsPermission = sendGranted,
            hasContactsPermission = contactsGranted,
            isDefaultSmsApp = isDefault
        )
        if (smsGranted) {
            syncInbox()
        }
        if (contactsGranted && systemState.value.contacts.isEmpty()) {
            loadContacts()
        }
    }

    fun refreshSimLines() {
        systemState.value = systemState.value.copy(
            availableSimLines = repository.getAvailableSimLines()
        )
    }

    fun onPermissionsResult() {
        refreshSystemStatus()
    }

    fun loadContacts() {
        viewModelScope.launch {
            val loaded = repository.loadContacts()
            systemState.value = systemState.value.copy(contacts = loaded)
            repository.refreshContactDisplayNames()
        }
    }

    fun syncInbox() {
        if (syncJob?.isActive == true) return
        syncJob = viewModelScope.launch {
            systemState.value = systemState.value.copy(isSyncing = true)
            try {
                val summary = repository.syncDeviceInbox()
                if (summary.newlyAdded > 0) {
                    systemState.value = systemState.value.copy(
                        statusToast = "${summary.newlyAdded} new messages synced"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Inbox sync failed", e)
                systemState.value = systemState.value.copy(
                    statusToast = "Could not read SMS inbox"
                )
            } finally {
                systemState.value = systemState.value.copy(isSyncing = false)
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                val updated = repository.markAllRead()
                systemState.value = systemState.value.copy(
                    statusToast = if (updated > 0) {
                        "Marked $updated messages as read"
                    } else {
                        "All messages are already read"
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mark all read failed", e)
            }
        }
    }

    fun sendInActiveThread(recipientAddress: String, recipientName: String, body: String) {
        val trimmed = body.trim()
        if (trimmed.isEmpty() || systemState.value.isSending) return
        viewModelScope.launch {
            systemState.value = systemState.value.copy(isSending = true)
            try {
                val subId = uiState.value.selectedThreadSubscriptionId
                repository.sendSms(
                    recipientAddress = recipientAddress,
                    recipientName = recipientName,
                    body = trimmed,
                    subscriptionId = subId
                )
                navState.value = navState.value.copy(selectedThreadDraftText = "")
            } catch (e: SecurityException) {
                Log.e(TAG, "Missing SEND_SMS permission", e)
                systemState.value = systemState.value.copy(
                    statusToast = "Please grant Send SMS permission to send messages"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "SMS send failed", e)
                systemState.value = systemState.value.copy(
                    statusToast = e.localizedMessage ?: "Failed to send SMS"
                )
            } finally {
                systemState.value = systemState.value.copy(isSending = false)
            }
        }
    }

    fun sendNewMessage(recipientAddress: String, recipientName: String, body: String) {
        val cleanAddr = recipientAddress.trim()
        val cleanBody = body.trim()
        if (cleanAddr.isEmpty() || cleanBody.isEmpty() || systemState.value.isSending) return
        viewModelScope.launch {
            systemState.value = systemState.value.copy(isSending = true)
            try {
                val sent = repository.sendSms(cleanAddr, recipientName, cleanBody)
                navState.value = navState.value.copy(
                    showNewMessageScreen = false,
                    newMessageRecipient = "",
                    newMessageBody = "",
                    selectedTab = AppTab.INBOX,
                    selectedThreadSender = sent.senderAddress,
                    selectedThreadDraftText = ""
                )
            } catch (e: SecurityException) {
                Log.e(TAG, "Missing SEND_SMS permission", e)
                systemState.value = systemState.value.copy(
                    statusToast = "Please grant Send SMS permission to send messages"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "New SMS send failed", e)
                systemState.value = systemState.value.copy(
                    statusToast = e.localizedMessage ?: "Failed to send SMS"
                )
            } finally {
                systemState.value = systemState.value.copy(isSending = false)
            }
        }
    }

    fun handleIncomingComposeIntent(recipient: String?, initialBody: String?) {
        val cleanAddr = recipient?.trim().orEmpty()
        val cleanBody = initialBody?.trim().orEmpty()
        if (cleanAddr.isNotEmpty()) {
            val existing = uiState.value.allThreadsBySender[cleanAddr]
            if (existing != null) {
                openThread(cleanAddr)
                if (cleanBody.isNotEmpty()) {
                    navState.value = navState.value.copy(selectedThreadDraftText = cleanBody)
                }
            } else {
                navState.value = navState.value.copy(
                    showNewMessageScreen = true,
                    newMessageRecipient = cleanAddr,
                    newMessageBody = cleanBody
                )
            }
        } else if (cleanBody.isNotEmpty()) {
            navState.value = navState.value.copy(
                showNewMessageScreen = true,
                newMessageBody = cleanBody
            )
        }
    }

    fun reclassifyAllMessages() {
        viewModelScope.launch {
            systemState.value = systemState.value.copy(isSyncing = true)
            try {
                val count = repository.reclassifyAllLocal()
                systemState.value = systemState.value.copy(
                    statusToast = "Reclassified $count messages"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Reclassification failed", e)
            } finally {
                systemState.value = systemState.value.copy(isSyncing = false)
            }
        }
    }

    fun submitManualTestSms(sender: String, body: String) {
        if (body.isBlank()) return
        navState.value = navState.value.copy(showTestSmsDialog = false)
        viewModelScope.launch {
            try {
                val result = repository.addAndClassifyManualTestSms(sender, body)
                systemState.value = systemState.value.copy(
                    statusToast = "Saved to ${result.categoryEnum.labelFa}"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Manual SMS insert error", e)
            }
        }
    }

    fun consumeStatusToast() {
        systemState.value = systemState.value.copy(statusToast = null)
    }

    fun selectTab(tab: AppTab) {
        searchDebounceJob?.cancel()
        navState.value = navState.value.copy(
            selectedTab = tab,
            selectedThreadSender = null,
            showNewMessageScreen = false,
            isSearchActive = false,
            searchQuery = "",
            debouncedSearchQuery = "",
            searchCategoryFilter = null
        )
    }

    fun selectOtpOrderSegment(segment: OtpOrderSegment) {
        navState.value = navState.value.copy(otpOrderSegment = segment)
    }

    fun toggleSearch(active: Boolean) {
        searchDebounceJob?.cancel()
        navState.value = navState.value.copy(
            isSearchActive = active,
            searchQuery = if (active) navState.value.searchQuery else "",
            debouncedSearchQuery = if (active) navState.value.debouncedSearchQuery else "",
            searchCategoryFilter = if (active) navState.value.searchCategoryFilter else null
        )
    }

    fun updateSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(300)
            navState.value = navState.value.copy(debouncedSearchQuery = query.trim())
        }
    }

    fun setSearchCategoryFilter(category: SmsCategory?) {
        navState.value = navState.value.copy(searchCategoryFilter = category)
    }

    fun selectBankFilter(bank: String?) {
        navState.value = navState.value.copy(selectedBankFilter = bank)
    }

    fun selectBankingTxFilter(filter: BankingTxFilter) {
        navState.value = navState.value.copy(bankingTxFilter = filter)
    }

    fun selectBankingJalaliMonth(month: JalaliYearMonth) {
        navState.value = navState.value.copy(
            bankingJalaliYear = month.year,
            bankingJalaliMonthNum = month.month,
            selectedBankFilter = null
        )
    }

    fun shiftBankingJalaliMonth(delta: Int) {
        var cursor = JalaliYearMonth(navState.value.bankingJalaliYear, navState.value.bankingJalaliMonthNum)
        repeat(kotlin.math.abs(delta)) {
            cursor = if (delta < 0) cursor.previous() else cursor.next()
        }
        selectBankingJalaliMonth(cursor)
    }

    fun toggleShowUsedCoupons() {
        navState.value = navState.value.copy(showUsedCoupons = !navState.value.showUsedCoupons)
    }

    fun toggleHideExpiredDiscounts() {
        val next = !securityState.value.hideExpiredDiscounts
        securityPrefs.hideExpiredDiscounts = next
        securityState.value = securityState.value.copy(hideExpiredDiscounts = next)
    }

    fun setAppLockMode(mode: AppLockMode) {
        securityPrefs.appLockMode = mode
        securityState.value = securityState.value.copy(appLockMode = mode)
    }

    fun setHideNotificationBodyOnLockScreen(enabled: Boolean) {
        securityPrefs.hideNotificationBodyOnLockScreen = enabled
        securityState.value = securityState.value.copy(hideNotificationBodyOnLockScreen = enabled)
    }

    fun setOtpCleanupMode(mode: OtpCleanupMode) {
        securityPrefs.otpCleanupMode = mode
        securityState.value = securityState.value.copy(otpCleanupMode = mode)
        PayamWorkScheduler.refreshOtpCleanup(securityPrefs.appContext)
    }

    fun addSpamBlocklistEntry(type: SpamBlocklistType, value: String) {
        viewModelScope.launch {
            repository.addSpamBlocklistEntry(type, value)
            systemState.value = systemState.value.copy(statusToast = "Added to blocklist")
        }
    }

    fun removeSpamBlocklistEntry(id: Long) {
        viewModelScope.launch { repository.removeSpamBlocklistEntry(id) }
    }

    fun sendPromoOptOut11(senderAddress: String, senderName: String) {
        viewModelScope.launch {
            try {
                repository.sendPromoOptOut11(senderAddress, senderName)
                systemState.value = systemState.value.copy(statusToast = "Sent لغو11 and muted thread")
            } catch (e: Exception) {
                systemState.value = systemState.value.copy(
                    statusToast = e.localizedMessage ?: "Could not send opt-out SMS"
                )
            }
        }
    }

    fun scheduleSms(
        recipientAddress: String,
        recipientName: String,
        body: String,
        scheduledAtMillis: Long,
        subscriptionId: Int?
    ) {
        viewModelScope.launch {
            repository.scheduleSms(
                recipientAddress = recipientAddress,
                recipientName = recipientName,
                body = body,
                scheduledAtMillis = scheduledAtMillis,
                subscriptionId = subscriptionId
            )
            systemState.value = systemState.value.copy(statusToast = "SMS scheduled")
        }
    }

    fun openSmsDetail(id: Long) {
        navState.value = navState.value.copy(selectedSmsId = id)
    }

    fun closeSmsDetail() {
        navState.value = navState.value.copy(selectedSmsId = null)
    }

    fun openThread(senderAddress: String) {
        viewModelScope.launch {
            val draft = repository.loadDraft(senderAddress)
            navState.value = navState.value.copy(
                selectedThreadSender = senderAddress,
                showNewMessageScreen = false,
                selectedThreadDraftText = draft
            )
            repository.markThreadRead(senderAddress)
        }
    }

    fun closeThread() {
        val sender = navState.value.selectedThreadSender
        val draft = navState.value.selectedThreadDraftText
        draftSaveJob?.cancel()
        if (!sender.isNullOrBlank()) {
            viewModelScope.launch {
                repository.saveDraft(sender, draft)
            }
        }
        navState.value = navState.value.copy(
            selectedThreadSender = null,
            selectedThreadDraftText = ""
        )
    }

    fun updateThreadDraft(text: String) {
        navState.value = navState.value.copy(selectedThreadDraftText = text)
        val sender = navState.value.selectedThreadSender ?: return
        draftSaveJob?.cancel()
        draftSaveJob = viewModelScope.launch {
            delay(400)
            repository.saveDraft(sender, text)
        }
    }

    fun setThreadSubscriptionId(senderAddress: String, subscriptionId: Int?) {
        viewModelScope.launch {
            val resolved = subscriptionId ?: android.telephony.SubscriptionManager.INVALID_SUBSCRIPTION_ID
            repository.setPreferredSubscription(senderAddress, resolved)
        }
    }

    fun migrateLegacyUiPrefs(pinned: Set<String>, archived: Set<String>, muted: Set<String>) {
        viewModelScope.launch {
            repository.migrateLegacyThreadPrefs(pinned, archived, muted)
        }
    }

    fun togglePinSender(senderAddress: String) {
        viewModelScope.launch {
            val currentlyPinned = senderAddress in uiState.value.threadMetadata.pinnedSenders
            repository.setThreadPinned(senderAddress, pinned = !currentlyPinned)
        }
    }

    fun toggleArchiveSender(senderAddress: String) {
        viewModelScope.launch {
            val archived = uiState.value.threadMetadata.archivedSenders
            repository.setThreadArchived(senderAddress, archived = senderAddress !in archived)
        }
    }

    fun toggleMuteSender(senderAddress: String) {
        viewModelScope.launch {
            val muted = uiState.value.threadMetadata.mutedSenders
            repository.setThreadMuted(senderAddress, muted = senderAddress !in muted)
        }
    }

    fun markThreadUnread(senderAddress: String) {
        viewModelScope.launch {
            repository.markThreadUnread(senderAddress)
        }
    }

    fun markSelectedThreadsRead(senderAddresses: Collection<String>) {
        viewModelScope.launch {
            repository.markThreadsRead(senderAddresses)
            systemState.value = systemState.value.copy(
                statusToast = "Marked selected conversations as read"
            )
        }
    }

    suspend fun deleteThreadSnapshot(senderAddress: String): List<ClassifiedSmsEntity> {
        return repository.deleteThread(senderAddress)
    }

    fun restoreDeletedThread(messages: List<ClassifiedSmsEntity>) {
        viewModelScope.launch {
            repository.restoreMessages(messages)
        }
    }

    fun bulkSetThreadPinned(senderAddresses: Collection<String>, pinned: Boolean) {
        viewModelScope.launch {
            senderAddresses.forEach { repository.setThreadPinned(it, pinned) }
        }
    }

    fun bulkSetThreadArchived(senderAddresses: Collection<String>, archived: Boolean) {
        viewModelScope.launch {
            senderAddresses.forEach { repository.setThreadArchived(it, archived) }
        }
    }

    fun bulkSetThreadMuted(senderAddresses: Collection<String>, muted: Boolean) {
        viewModelScope.launch {
            senderAddresses.forEach { repository.setThreadMuted(it, muted) }
        }
    }

    fun openNewMessageScreen() {
        navState.value = navState.value.copy(
            showNewMessageScreen = true,
            newMessageRecipient = "",
            newMessageBody = ""
        )
        if (repository.hasContactsPermission() && systemState.value.contacts.isEmpty()) {
            loadContacts()
        }
    }

    fun closeNewMessageScreen() {
        navState.value = navState.value.copy(
            showNewMessageScreen = false,
            newMessageRecipient = "",
            newMessageBody = ""
        )
    }

    fun updateNewMessageRecipient(recipient: String) {
        navState.value = navState.value.copy(newMessageRecipient = recipient)
    }

    fun updateNewMessageBody(body: String) {
        navState.value = navState.value.copy(newMessageBody = body)
    }

    fun dismissDefaultSmsBanner() {
        navState.value = navState.value.copy(dismissedDefaultBanner = true)
    }

    fun setTestSmsDialogVisible(visible: Boolean) {
        navState.value = navState.value.copy(showTestSmsDialog = visible)
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        navState.value = navState.value.copy(showSettingsSheet = visible)
    }

    fun toggleCouponUsed(id: Long, used: Boolean) {
        viewModelScope.launch { repository.setCouponUsed(id, used) }
    }

    fun changeCategoryManual(id: Long, category: SmsCategory) {
        viewModelScope.launch {
            repository.updateCategoryManual(id, category)
            systemState.value = systemState.value.copy(
                statusToast = "Moved to ${category.labelFa}"
            )
        }
    }

    fun changeSenderCategoryManual(senderAddress: String, category: SmsCategory) {
        viewModelScope.launch {
            repository.updateSenderCategoryManual(senderAddress, category)
            navState.value = navState.value.copy(selectedThreadSender = null)
            systemState.value = systemState.value.copy(
                statusToast = "Moved all messages from this sender to ${category.labelFa}"
            )
        }
    }

    fun deleteMessage(id: Long) {
        viewModelScope.launch {
            repository.deleteMessage(id)
            if (navState.value.selectedSmsId == id) {
                navState.value = navState.value.copy(selectedSmsId = null)
            }
        }
    }

    class Factory(
        private val repository: SmsRepository,
        private val securityPrefs: PayamSecurityPrefs
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SmsViewModel(repository, securityPrefs) as T
        }
    }
}
