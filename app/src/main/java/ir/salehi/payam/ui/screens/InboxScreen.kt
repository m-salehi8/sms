package ir.salehi.payam.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.sms.SmsAddressUtils
import ir.salehi.payam.ui.ConversationThread
import ir.salehi.payam.ui.PayamYarUiState
import ir.salehi.payam.ui.components.AnimatedSelectionCheck
import ir.salehi.payam.ui.components.EmptyCategoryCard
import ir.salehi.payam.ui.components.HairlineCard
import ir.salehi.payam.ui.components.LtrMonoCodeText
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.HighlightedSearchText
import ir.salehi.payam.ui.components.QuickCopyButton
import ir.salehi.payam.ui.components.SectionLabelHeader
import ir.salehi.payam.ui.components.SkeletonConversationList
import ir.salehi.payam.ui.components.StaggeredEntrance
import ir.salehi.payam.ui.components.SwipeableConversationRow
import ir.salehi.payam.ui.components.categoryAccentColor
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.BrandPrimary
import ir.salehi.payam.ui.theme.DiscountAmber
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.ObsidianSurface
import ir.salehi.payam.ui.theme.OrderViolet
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.PersonalSky
import ir.salehi.payam.ui.theme.SelectionGreen
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters

import androidx.compose.runtime.remember
import ir.salehi.payam.ui.navigation.DefaultSmsPromptBanner
import ir.salehi.payam.ui.navigation.PermissionOnboardingCard
import ir.salehi.payam.ui.screens.inbox.CircularIconButton
import ir.salehi.payam.ui.screens.inbox.FreshOtpQuickStrip
import ir.salehi.payam.ui.screens.inbox.InboxSearchOverlay
import ir.salehi.payam.ui.screens.inbox.InboxThreadRow
import ir.salehi.payam.ui.screens.inbox.InboxTopBar
import ir.salehi.payam.ui.screens.inbox.SmartCategoryChip
import ir.salehi.payam.ui.screens.inbox.TelegramSearchBar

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
    onSelectSearchCategory: (SmsCategory?) -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl
    val isSelectionMode = selectedSenders.isNotEmpty()

    val showSearchResults = uiState.isSearchActive &&
        (uiState.debouncedSearchQuery.isNotBlank() || uiState.searchCategoryFilter != null)

    if (showSearchResults) {
        InboxSearchOverlay(
            uiState = uiState,
            isRtl = isRtl,
            onOpenDetail = onOpenDetail,
            onSelectSearchCategory = onSelectSearchCategory,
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
        contentPadding = PaddingValues(top = 0.dp, bottom = 88.dp)
    ) {
        if (!isSelectionMode) {
            item(key = "inbox_search_bar") {
                TelegramSearchBar(
                    placeholder = if (isRtl) "جستجو" else "Search",
                    onClick = onSearchClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Showcase Primary Action Row: "+ New message" pill + Search icon button (or "Select all" chip in selection mode)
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
            if (pinnedList.isNotEmpty()) {
                item(key = "section_pinned") {
                    SectionLabelHeader(
                        title = if (isRtl) "سنجاق‌شده" else "PINNED",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                itemsIndexed(
                    items = pinnedList,
                    key = { _, thread -> "inbox_pinned_${thread.senderAddress}" }
                ) { idx, thread ->
                    InboxThreadRow(
                        thread = thread,
                        indexInSection = idx,
                        sectionSize = pinnedList.size,
                        staggerIndex = idx,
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

            if (recentList.isNotEmpty()) {
                item(key = "section_recent") {
                    SectionLabelHeader(
                        title = if (isRtl) "اخیر" else "RECENT",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                itemsIndexed(
                    items = recentList,
                    key = { _, thread -> "inbox_recent_${thread.senderAddress}" }
                ) { idx, thread ->
                    InboxThreadRow(
                        thread = thread,
                        indexInSection = idx,
                        sectionSize = recentList.size,
                        staggerIndex = pinnedList.size + idx,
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

            if (allOtherList.isNotEmpty()) {
                item(key = "section_all") {
                    SectionLabelHeader(
                        title = if (isRtl) "همه پیام‌ها" else "ALL",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                itemsIndexed(
                    items = allOtherList,
                    key = { _, thread -> "inbox_all_${thread.senderAddress}" }
                ) { idx, thread ->
                    InboxThreadRow(
                        thread = thread,
                        indexInSection = idx,
                        sectionSize = allOtherList.size,
                        staggerIndex = pinnedList.size + recentList.size + idx,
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
