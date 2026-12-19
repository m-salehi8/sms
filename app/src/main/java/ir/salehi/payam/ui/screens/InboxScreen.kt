package ir.salehi.payam.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.ui.ConversationThread
import ir.salehi.payam.ui.PayamYarUiState
import ir.salehi.payam.ui.components.EmptyCategoryCard
import ir.salehi.payam.ui.components.LtrMonoCodeText
import ir.salehi.payam.ui.components.QuickCopyButton
import ir.salehi.payam.ui.components.SkeletonConversationList
import ir.salehi.payam.ui.navigation.DefaultSmsPromptBanner
import ir.salehi.payam.ui.navigation.PermissionOnboardingCard
import ir.salehi.payam.ui.screens.inbox.ConversationSectionCard
import ir.salehi.payam.ui.screens.inbox.InboxSearchOverlay
import ir.salehi.payam.ui.screens.inbox.InboxTopBar
import ir.salehi.payam.ui.screens.inbox.SmartCategoryChip
import ir.salehi.payam.ui.theme.DiscountAmber
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.OrderViolet
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.PersonalSky
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.util.PersianFormatters

enum class InboxSmartFilter(
    val labelEn: String,
    val labelFa: String,
    val accent: Color
) {
    ALL("All", "همه", PayamYarTokens.Colors.AccentBlue),
    PERSONAL("Personal", "شخصی", PersonalSky),
    BANKS("Banks", "بانک‌ها", BankDepositEmerald),
    OTP("OTP", "کد تایید", OtpCyan),
    PROMOTIONS("Promotions", "تخفیف و تبلیغ", DiscountAmber),
    ARCHIVED("Archived", "بایگانی", OrderViolet)
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun InboxScreen(
    uiState: PayamYarUiState,
    onRequestSmsPermission: () -> Unit,
    onRequestDefaultSmsApp: () -> Unit,
    onDismissDefaultBanner: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onCopiedFeedback: (String) -> Unit,
    modifier: Modifier = Modifier,
    // Presentation-layer redesign actions (optional defaults preserve full backwards compatibility)
    activeSmartFilter: InboxSmartFilter = InboxSmartFilter.ALL,
    onSelectSmartFilter: (InboxSmartFilter) -> Unit = {},
    pinnedSenders: Set<String> = emptySet(),
    archivedSenders: Set<String> = emptySet(),
    mutedSenders: Set<String> = emptySet(),
    selectedSenders: Set<String> = emptySet(),
    onToggleSelectSender: (String) -> Unit = {},
    onTogglePinSender: (String) -> Unit = {},
    onToggleArchiveSender: (String) -> Unit = {},
    onDeleteSenderThread: (ConversationThread) -> Unit = {},
    onNewMessageClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSelectAllVisible: (List<String>) -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl
    val isSelectionMode = selectedSenders.isNotEmpty()

    if (uiState.searchQuery.isNotBlank()) {
        InboxSearchOverlay(
            uiState = uiState,
            onOpenDetail = onOpenDetail,
            modifier = modifier
        )
        return
    }
    // Resolve thread pool based on smart category chip while keeping Inbox default identical to ViewModel
    val allThreadsSorted = remember(uiState.allThreadsBySender) {
        uiState.allThreadsBySender.values.sortedByDescending { it.latestMessage.timestamp }
    }

    val filteredThreads = remember(
        uiState.inboxThreads,
        allThreadsSorted,
        activeSmartFilter,
        archivedSenders
    ) {
        when (activeSmartFilter) {
            InboxSmartFilter.ALL -> uiState.inboxThreads.filterNot { it.senderAddress in archivedSenders }
            InboxSmartFilter.PERSONAL -> uiState.inboxThreads.filter {
                it.senderAddress !in archivedSenders &&
                    (it.latestMessage.categoryEnum == SmsCategory.PERSONAL || it.latestMessage.isOutgoing)
            }
            InboxSmartFilter.BANKS -> allThreadsSorted.filter {
                it.senderAddress !in archivedSenders &&
                    it.messages.any { m -> m.categoryEnum == SmsCategory.BANKING }
            }
            InboxSmartFilter.OTP -> allThreadsSorted.filter {
                it.senderAddress !in archivedSenders &&
                    it.messages.any { m -> m.categoryEnum == SmsCategory.OTP || !m.otpCode.isNullOrBlank() }
            }
            InboxSmartFilter.PROMOTIONS -> allThreadsSorted.filter {
                it.senderAddress !in archivedSenders &&
                    it.messages.any { m -> m.categoryEnum == SmsCategory.DISCOUNT || m.categoryEnum == SmsCategory.SPAM }
            }
            InboxSmartFilter.ARCHIVED -> allThreadsSorted.filter { it.senderAddress in archivedSenders }
        }
    }

    // Group conversations into PINNED, RECENT (last 24h), and ALL — matching the reference showcase
    val nowMs = remember(filteredThreads) { System.currentTimeMillis() }
    val recentCutoffMs = nowMs - 24L * 60L * 60L * 1000L

    val pinnedList = remember(filteredThreads, pinnedSenders) {
        filteredThreads.filter { it.senderAddress in pinnedSenders || it.latestMessage.isPinned }
    }
    val pinnedKeys = remember(pinnedList) { pinnedList.map { it.senderAddress }.toHashSet() }
    val recentList = remember(filteredThreads, pinnedKeys, recentCutoffMs) {
        filteredThreads.filter {
            it.senderAddress !in pinnedKeys && it.latestMessage.timestamp >= recentCutoffMs
        }
    }
    val recentKeys = remember(recentList) { recentList.map { it.senderAddress }.toHashSet() }
    val allOtherList = remember(filteredThreads, pinnedKeys, recentKeys) {
        filteredThreads.filter {
            it.senderAddress !in pinnedKeys && it.senderAddress !in recentKeys
        }
    }
    val visibleSenderIds = remember(filteredThreads) { filteredThreads.map { it.senderAddress } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "inbox_action_bar") {
            InboxTopBar(
                isSelectionMode = isSelectionMode,
                isRtl = isRtl,
                display = display,
                visibleSenderIds = visibleSenderIds,
                selectedSenders = selectedSenders,
                totalUnreadCount = uiState.totalUnreadCount,
                onSelectAllVisible = onSelectAllVisible,
                onSearchClick = onSearchClick,
                onNewMessageClick = onNewMessageClick,
                onMarkAllRead = onMarkAllRead
            )
        }

        // Horizontally scrollable Smart Category Chips
        if (!isSelectionMode) {
            item(key = "smart_category_chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = if (archivedSenders.isNotEmpty()) {
                        InboxSmartFilter.entries
                    } else {
                        InboxSmartFilter.entries.filter { it != InboxSmartFilter.ARCHIVED }
                    }
                    items(chips, key = { "chip_${it.name}" }) { chip ->
                        SmartCategoryChip(
                            filter = chip,
                            selected = activeSmartFilter == chip,
                            onClick = { onSelectSmartFilter(chip) }
                        )
                    }
                }
            }
        }

        // Permission banner when SMS permission is not yet granted
        if (!uiState.hasSmsPermission) {
            item(key = "sms_permission_card") {
                PermissionOnboardingCard(
                    onGrantClick = onRequestSmsPermission,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Sleek dismissible Default SMS App prompt when permissions are granted
        if (uiState.hasSmsPermission && !uiState.isDefaultSmsApp && !uiState.dismissedDefaultBanner) {
            item(key = "default_sms_banner") {
                DefaultSmsPromptBanner(
                    onSetDefaultClick = onRequestDefaultSmsApp,
                    onDismiss = onDismissDefaultBanner,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Fresh OTP Quick-Copy Strip (shown when a real OTP arrived within the last 10 minutes)
        val freshOtp = uiState.latestFreshOtp?.takeIf { PersianFormatters.isOtpFresh(it.timestamp) }
        if (freshOtp != null && !isSelectionMode) {
            item(key = "fresh_otp_strip") {
                FreshOtpQuickStrip(
                    sms = freshOtp,
                    onCopiedFeedback = onCopiedFeedback,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Skeleton Shimmer Loader when syncing with empty data
        if (uiState.isSyncing && filteredThreads.isEmpty()) {
            item(key = "inbox_skeleton") {
                SkeletonConversationList()
            }
        } else if (filteredThreads.isEmpty()) {
            item(key = "inbox_empty") {
                EmptyCategoryCard(
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    accent = PayamYarTokens.Colors.AccentBlue,
                    title = when {
                        activeSmartFilter == InboxSmartFilter.ARCHIVED ->
                            if (isRtl) "بایگانی خالی است" else "No archived chats"
                        activeSmartFilter != InboxSmartFilter.ALL ->
                            if (isRtl) "پیامی در این دسته نیست" else "Nothing in ${activeSmartFilter.labelEn}"
                        else ->
                            if (isRtl) "صندوق پیام شما مرتب است" else "Your inbox is spotless"
                    },
                    subtitle = if (isRtl) {
                        "گفتگوهای شخصی، کدهای تایید و پیام‌های مهم اینجا بدون شلوغی نمایش داده می‌شوند."
                    } else {
                        "Personal chats, deliveries, and verification codes appear here—calm, quiet, and clutter-free."
                    },
                    actionLabel = if (activeSmartFilter != InboxSmartFilter.ALL) {
                        if (isRtl) "نمایش همه پیام‌ها" else "Show all messages"
                    } else {
                        null
                    },
                    onAction = if (activeSmartFilter != InboxSmartFilter.ALL) {
                        { onSelectSmartFilter(InboxSmartFilter.ALL) }
                    } else {
                        null
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        } else {
            // Grouped Card 1: PINNED
            if (pinnedList.isNotEmpty()) {
                item(key = "section_pinned") {
                    ConversationSectionCard(
                        sectionTitle = if (isRtl) "سنجاق‌شده" else "PINNED",
                        threads = pinnedList,
                        staggerOffset = 0,
                        isSelectionMode = isSelectionMode,
                        selectedSenders = selectedSenders,
                        pinnedSenders = pinnedSenders,
                        mutedSenders = mutedSenders,
                        onOpenThread = onOpenThread,
                        onToggleSelect = onToggleSelectSender,
                        onTogglePin = onTogglePinSender,
                        onToggleArchive = onToggleArchiveSender,
                        onDeleteThread = onDeleteSenderThread,
                        onCopiedFeedback = onCopiedFeedback,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }

            // Grouped Card 2: RECENT (Last 24 hours)
            if (recentList.isNotEmpty()) {
                item(key = "section_recent") {
                    ConversationSectionCard(
                        sectionTitle = if (isRtl) "اخیر" else "RECENT",
                        threads = recentList,
                        staggerOffset = pinnedList.size,
                        isSelectionMode = isSelectionMode,
                        selectedSenders = selectedSenders,
                        pinnedSenders = pinnedSenders,
                        mutedSenders = mutedSenders,
                        onOpenThread = onOpenThread,
                        onToggleSelect = onToggleSelectSender,
                        onTogglePin = onTogglePinSender,
                        onToggleArchive = onToggleArchiveSender,
                        onDeleteThread = onDeleteSenderThread,
                        onCopiedFeedback = onCopiedFeedback,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }

            // Grouped Card 3: ALL
            if (allOtherList.isNotEmpty()) {
                item(key = "section_all") {
                    ConversationSectionCard(
                        sectionTitle = if (isRtl) "همه پیام‌ها" else "ALL",
                        threads = allOtherList,
                        staggerOffset = pinnedList.size + recentList.size,
                        isSelectionMode = isSelectionMode,
                        selectedSenders = selectedSenders,
                        pinnedSenders = pinnedSenders,
                        mutedSenders = mutedSenders,
                        onOpenThread = onOpenThread,
                        onToggleSelect = onToggleSelectSender,
                        onTogglePin = onTogglePinSender,
                        onToggleArchive = onToggleArchiveSender,
                        onDeleteThread = onDeleteSenderThread,
                        onCopiedFeedback = onCopiedFeedback,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }
        }
    }
}

@Composable
private fun FreshOtpQuickStrip(
    sms: ClassifiedSmsEntity,
    onCopiedFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    Surface(
        shape = RoundedCornerShape(PayamYarTokens.Radii.Card),
        color = PayamYarTokens.Colors.SurfaceCard,
        border = BorderStroke(1.dp, OtpCyan.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("inbox_fresh_otp_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = (if (display.isRtl) "کد تایید جدید • " else "New OTP • ") + (sms.serviceName ?: sms.senderName),
                    style = MaterialTheme.typography.labelMedium,
                    color = OtpCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LtrMonoCodeText(
                    code = PersianFormatters.formatOtpSpaced(sms.otpCode.orEmpty()),
                    color = TextPrimary,
                    fontSizeSp = 21,
                    letterSpacingSp = 2.5f
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            QuickCopyButton(
                textToCopy = sms.otpCode.orEmpty(),
                copyLabel = "OTP Code",
                accentColor = OtpCyan,
                onCopiedFeedback = onCopiedFeedback,
                buttonText = "Copy",
                testTagName = "inbox_fresh_otp_copy"
            )
        }
    }
}
