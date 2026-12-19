package ir.salehi.payam.ui.navigation

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.sms.DefaultSmsRoleHelper
import ir.salehi.payam.sms.SmsAddressUtils
import ir.salehi.payam.sms.SmsContentReader
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.JalaliSchedulePickerSheet
import ir.salehi.payam.ui.components.SettingsBottomSheet
import ir.salehi.payam.data.prefs.AppLockMode
import ir.salehi.payam.ui.components.SmsDetailBottomSheet
import ir.salehi.payam.ui.components.TestSmsDialog
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.screens.BankingScreen
import ir.salehi.payam.ui.screens.DiscountsScreen
import ir.salehi.payam.ui.screens.FullScreenConversationView
import ir.salehi.payam.ui.screens.InboxScreen
import ir.salehi.payam.ui.screens.InboxSmartFilter
import ir.salehi.payam.ui.screens.NewMessageScreen
import ir.salehi.payam.ui.screens.OtpAndOrdersScreen
import ir.salehi.payam.ui.screens.SpamScreen
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.DiscountAmber
import ir.salehi.payam.ui.theme.DisplaySettings
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.MidnightGradientBackdrop
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.PayamYarTheme
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.PersonalSky
import ir.salehi.payam.ui.theme.SpamSlate
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.launch

import ir.salehi.payam.ui.AppTab
import ir.salehi.payam.ui.ConversationThread
import ir.salehi.payam.ui.SmsViewModel
import ir.salehi.payam.ui.screens.inbox.SelectionActionBottomBar

internal sealed interface ActiveScreen {
    data object Workspace : ActiveScreen
    data object NewMessage : ActiveScreen
    data class Thread(val senderAddress: String) : ActiveScreen
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
internal fun PayamWorkspaceNavigation(
    viewModel: SmsViewModel,
    displaySettings: DisplaySettings,
    onUpdateDisplaySettings: (DisplaySettings) -> Unit,
    selectedSenders: Set<String>,
    activeSmartFilter: InboxSmartFilter,
    lastFailedDraftBySender: Map<String, String>,
    onUpdateSelectedSenders: (Set<String>) -> Unit,
    onSelectSmartFilter: (InboxSmartFilter) -> Unit,
    onUpdateFailedDraft: (String, String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pinnedSenders = uiState.threadMetadata.pinnedSenders
    val archivedSenders = uiState.threadMetadata.archivedSenders
    val mutedSenders = uiState.threadMetadata.mutedSenders
    val effectiveDisplay = LocalDisplaySettings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isRtl = effectiveDisplay.isRtl

    var pendingSendAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var bankingUnlocked by remember { mutableStateOf(false) }
    var showSchedulePicker by remember { mutableStateOf(false) }
    var pendingSchedule by remember {
        mutableStateOf<Triple<String, String, String>?>(null)
    }

    androidx.compose.runtime.LaunchedEffect(uiState.selectedTab, uiState.appLockMode) {
        if (uiState.appLockMode == AppLockMode.BANKING_ONLY && uiState.selectedTab == AppTab.BANKING) {
            bankingUnlocked = false
        }
    }

    val showToast: (String) -> Unit = remember {
        { message ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    val showUndoSnackbar: (String, () -> Unit) -> Unit = remember {
        { message, undo ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = if (isRtl) "بازگردانی" else "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    undo()
                }
            }
        }
    }

    // Refresh permissions, default SMS role & inbox whenever returning to the app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.statusToast) {
        val msg = uiState.statusToast
        if (!msg.isNullOrBlank()) {
            // Track failed sends for the in-chat retry bubble
            val activeAddr = uiState.selectedThreadSender
            if (activeAddr != null && msg.contains("Failed", ignoreCase = true) && uiState.selectedThreadDraftText.isNotBlank()) {
                onUpdateFailedDraft(activeAddr, uiState.selectedThreadDraftText)
            }
            showToast(msg)
            viewModel.consumeStatusToast()
        }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.onPermissionsResult()
    }

    val sendSmsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionsResult()
        if (granted) {
            pendingSendAction?.invoke()
        } else {
            showToast("Send SMS permission is required to send messages directly")
        }
        pendingSendAction = null
    }

    val defaultSmsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatus()
    }

    val requestAllPermissions: () -> Unit = {
        val perms = buildList {
            add(Manifest.permission.READ_SMS)
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.SEND_SMS)
            add(Manifest.permission.READ_CONTACTS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionsLauncher.launch(perms.toTypedArray())
    }

    val requestDefaultSmsApp: () -> Unit = {
        val intent = DefaultSmsRoleHelper.createSetDefaultSmsIntent(context)
        if (intent != null) {
            runCatching { defaultSmsLauncher.launch(intent) }
                .onFailure {
                    showToast("Open Phone Settings > Default Apps and select PayamYar")
                }
        } else {
            showToast("Open Phone Settings > Default Apps and select PayamYar")
        }
    }

    val ensureSendPermissionThen: (() -> Unit) -> Unit = { action ->
        if (uiState.hasSendSmsPermission) {
            action()
        } else {
            pendingSendAction = action
            sendSmsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    val togglePinSingle: (String) -> Unit = { sender ->
        val willPin = sender !in pinnedSenders
        viewModel.togglePinSender(sender)
        showToast(
            if (willPin) {
                if (isRtl) "گفتگو سنجاق شد" else "Conversation pinned"
            } else {
                if (isRtl) "سنجاق برداشته شد" else "Conversation unpinned"
            }
        )
    }

    val toggleArchiveSingle: (String) -> Unit = { sender ->
        val willArchive = sender !in archivedSenders
        viewModel.toggleArchiveSender(sender)
        showUndoSnackbar(
            if (willArchive) {
                if (isRtl) "بایگانی شد" else "Conversation archived"
            } else {
                if (isRtl) "از بایگانی خارج شد" else "Moved back to Inbox"
            }
        ) {
            viewModel.toggleArchiveSender(sender)
        }
    }

    val toggleMuteSingle: (String) -> Unit = { sender ->
        val willMute = sender !in mutedSenders
        viewModel.toggleMuteSender(sender)
        showToast(
            if (willMute) {
                if (isRtl) "اعلان‌ها بی‌صدا شد" else "Conversation muted"
            } else {
                if (isRtl) "اعلان‌ها فعال شد" else "Conversation unmuted"
            }
        )
    }

    val deleteThreadMessages: (ConversationThread) -> Unit = { thread ->
        scope.launch {
            val snapshot = viewModel.deleteThreadSnapshot(thread.senderAddress)
            showUndoSnackbar(if (isRtl) "گفتگو حذف شد" else "Conversation deleted") {
                viewModel.restoreDeletedThread(snapshot)
            }
        }
    }

    val unreadInboxCount = remember(uiState.inboxThreads) {
        uiState.inboxThreads.sumOf { it.unreadCount }
    }

    val activeThread = uiState.selectedThreadSender?.let { addr ->
        uiState.allThreadsBySender[addr]
    }
    val activeScreen: ActiveScreen = when {
        uiState.showNewMessageScreen -> ActiveScreen.NewMessage
        activeThread != null -> ActiveScreen.Thread(activeThread.senderAddress)
        else -> ActiveScreen.Workspace
    }

    val isSelectionMode = selectedSenders.isNotEmpty() && activeScreen == ActiveScreen.Workspace

    // Clear selection when switching away from Inbox
    LaunchedEffect(uiState.selectedTab) {
        if (uiState.selectedTab != AppTab.INBOX && selectedSenders.isNotEmpty()) {
            onUpdateSelectedSenders(emptySet())
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SharedTransitionLayout {
            AnimatedContent(
                targetState = activeScreen,
                transitionSpec = {
                    val isOpeningSubscreen = targetState != ActiveScreen.Workspace && initialState == ActiveScreen.Workspace
                    val dirMultiplier = if (isRtl) -1 else 1
                    if (effectiveDisplay.reduceMotion) {
                        fadeIn(MotionTokens.microTween(true)) togetherWith fadeOut(MotionTokens.microTween(true))
                    } else if (isOpeningSubscreen) {
                        // Chat slides in with subtle parallax while list scales back slightly
                        (slideInHorizontally(
                            animationSpec = MotionTokens.transitionTween(false),
                            initialOffsetX = { (it * 0.28f * dirMultiplier).toInt() }
                        ) + fadeIn(MotionTokens.transitionTween(false)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = MotionTokens.transitionTween(false),
                                    targetOffsetX = { (-it * 0.12f * dirMultiplier).toInt() }
                                ) + scaleOut(
                                    targetScale = 0.96f,
                                    animationSpec = MotionTokens.transitionTween(false)
                                ) + fadeOut(MotionTokens.transitionTween(false))
                            )
                    } else {
                        (slideInHorizontally(
                            animationSpec = MotionTokens.transitionTween(false),
                            initialOffsetX = { (-it * 0.12f * dirMultiplier).toInt() }
                        ) + scaleIn(
                            initialScale = 0.96f,
                            animationSpec = MotionTokens.transitionTween(false)
                        ) + fadeIn(MotionTokens.transitionTween(false)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = MotionTokens.transitionTween(false),
                                    targetOffsetX = { (it * 0.28f * dirMultiplier).toInt() }
                                ) + fadeOut(MotionTokens.transitionTween(false))
                            )
                    }
                },
                label = "rootScreenTransition"
            ) { screen ->
                when (screen) {
                    is ActiveScreen.NewMessage -> {
                        NewMessageScreen(
                            recipientInput = uiState.newMessageRecipient,
                            bodyText = uiState.newMessageBody,
                            contacts = uiState.contacts,
                            hasContactsPermission = uiState.hasContactsPermission,
                            isSending = uiState.isSending,
                            onRecipientChange = viewModel::updateNewMessageRecipient,
                            onBodyChange = viewModel::updateNewMessageBody,
                            onRequestContactsPermission = requestAllPermissions,
                            onSendClick = { number, name, body ->
                                ensureSendPermissionThen {
                                    viewModel.sendNewMessage(number, name, body)
                                }
                            },
                            onBack = viewModel::closeNewMessageScreen,
                            onScheduleClick = {
                                val body = uiState.newMessageBody.trim()
                                if (body.isNotBlank()) {
                                    val thread = uiState.allThreadsBySender[uiState.newMessageRecipient]
                                    val name = thread?.senderName ?: uiState.newMessageRecipient
                                    pendingSchedule = Triple(uiState.newMessageRecipient, name, body)
                                    showSchedulePicker = true
                                }
                            }
                        )
                    }

                    is ActiveScreen.Thread -> {
                        val thread = uiState.allThreadsBySender[screen.senderAddress]
                        if (thread != null) {
                            FullScreenConversationView(
                                thread = thread,
                                draftText = uiState.selectedThreadDraftText,
                                isSending = uiState.isSending,
                                onDraftChange = viewModel::updateThreadDraft,
                                onSendClick = {
                                    val body = uiState.selectedThreadDraftText
                                    onUpdateFailedDraft(thread.senderAddress, null)
                                    ensureSendPermissionThen {
                                        viewModel.sendInActiveThread(
                                            recipientAddress = thread.senderAddress,
                                            recipientName = thread.senderName,
                                            body = body
                                        )
                                    }
                                },
                                onBack = viewModel::closeThread,
                                onOpenMessageDetail = viewModel::openSmsDetail,
                                onMoveSenderToCategory = { cat ->
                                    viewModel.changeSenderCategoryManual(thread.senderAddress, cat)
                                },
                                onCopiedFeedback = showToast,
                                isPinned = thread.senderAddress in pinnedSenders || thread.latestMessage.isPinned,
                                isMuted = thread.senderAddress in mutedSenders,
                                failedDraftBody = lastFailedDraftBySender[thread.senderAddress],
                                onRetrySend = { retryBody ->
                                    onUpdateFailedDraft(thread.senderAddress, null)
                                    ensureSendPermissionThen {
                                        viewModel.sendInActiveThread(
                                            recipientAddress = thread.senderAddress,
                                            recipientName = thread.senderName,
                                            body = retryBody
                                        )
                                    }
                                },
                                onTogglePin = { togglePinSingle(thread.senderAddress) },
                                onToggleMute = { toggleMuteSingle(thread.senderAddress) },
                                availableSimLines = uiState.availableSimLines,
                                selectedSubscriptionId = uiState.selectedThreadSubscriptionId,
                                onSelectSim = { subId ->
                                    viewModel.setThreadSubscriptionId(thread.senderAddress, subId)
                                },
                                onMarkUnread = {
                                    viewModel.markThreadUnread(thread.senderAddress)
                                    viewModel.closeThread()
                                    showToast(if (isRtl) "به‌عنوان خوانده‌نشده علامت شد" else "Marked as unread")
                                },
                                showAddToContacts = uiState.hasContactsPermission &&
                                    (
                                        thread.senderName == thread.senderAddress ||
                                            SmsAddressUtils.looksLikePhoneNumber(thread.senderName)
                                        ),
                                onScheduleClick = {
                                    val body = uiState.selectedThreadDraftText.trim()
                                    if (body.isNotBlank()) {
                                        pendingSchedule = Triple(thread.senderAddress, thread.senderName, body)
                                        showSchedulePicker = true
                                    }
                                },
                                onAddToContacts = {
                                    runCatching {
                                        context.startActivity(
                                            SmsContentReader(context).createAddContactIntent(thread.senderAddress)
                                        )
                                    }.onFailure {
                                        showToast("Could not open Contacts")
                                    }
                                },
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent
                            )
                        }
                    }

                    is ActiveScreen.Workspace -> {
                        BackHandler(
                            enabled = isSelectionMode || uiState.isSearchActive || uiState.selectedTab != AppTab.INBOX
                        ) {
                            when {
                                isSelectionMode -> onUpdateSelectedSenders(emptySet())
                                uiState.isSearchActive -> viewModel.toggleSearch(false)
                                else -> viewModel.selectTab(AppTab.INBOX)
                            }
                        }

                        MidnightGradientBackdrop(
                            ambientAccent = tabAccent(uiState.selectedTab),
                            showTopGlow = true
                        ) {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val isExpanded = maxWidth >= 600.dp

                                Row(modifier = Modifier.fillMaxSize()) {
                                    if (isExpanded) {
                                        PayamYarNavigationRail(
                                            selectedTab = uiState.selectedTab,
                                            unreadInboxCount = unreadInboxCount,
                                            onSelectTab = viewModel::selectTab
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .widthIn(max = 720.dp)
                                                .statusBarsPadding()
                                        ) {
                                            // Showcase Large Header / Selection Mode Header / Search Bar
                                            ShowcaseTopHeader(
                                                selectedTab = uiState.selectedTab,
                                                isSelectionMode = isSelectionMode,
                                                selectedCount = selectedSenders.size,
                                                isSearchActive = uiState.isSearchActive,
                                                searchQuery = uiState.searchQuery,
                                                isSyncing = uiState.isSyncing,
                                                onCancelSelection = { onUpdateSelectedSenders(emptySet()) },
                                                onSearchQueryChange = viewModel::updateSearchQuery,
                                                onCloseSearch = { viewModel.toggleSearch(false) },
                                                onSyncClick = {
                                                    if (uiState.hasSmsPermission) {
                                                        viewModel.syncInbox()
                                                    } else {
                                                        requestAllPermissions()
                                                    }
                                                },
                                                onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                                                onOpenSearch = { viewModel.toggleSearch(true) }
                                            )

                                            // Active Tab Content
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                            ) {
                                                AnimatedContent(
                                                    targetState = uiState.selectedTab,
                                                    transitionSpec = {
                                                        fadeIn(MotionTokens.microTween(effectiveDisplay.reduceMotion)) togetherWith
                                                            fadeOut(MotionTokens.microTween(effectiveDisplay.reduceMotion))
                                                    },
                                                    label = "tabContent"
                                                ) { tab ->
                                                    when (tab) {
                                                        AppTab.INBOX -> InboxScreen(
                                                            uiState = uiState,
                                                            onRequestSmsPermission = requestAllPermissions,
                                                            onRequestDefaultSmsApp = requestDefaultSmsApp,
                                                            onDismissDefaultBanner = viewModel::dismissDefaultSmsBanner,
                                                            onMarkAllRead = viewModel::markAllAsRead,
                                                            onOpenThread = viewModel::openThread,
                                                            onOpenDetail = viewModel::openSmsDetail,
                                                            onCopiedFeedback = showToast,
                                                            activeSmartFilter = activeSmartFilter,
                                                            onSelectSmartFilter = onSelectSmartFilter,
                                                            pinnedSenders = pinnedSenders,
                                                            archivedSenders = archivedSenders,
                                                            mutedSenders = mutedSenders,
                                                            selectedSenders = selectedSenders,
                                                            onToggleSelectSender = { addr ->
                                                                onUpdateSelectedSenders(
                                                                    if (addr in selectedSenders) {
                                                                        selectedSenders - addr
                                                                    } else {
                                                                        selectedSenders + addr
                                                                    }
                                                                )
                                                            },
                                                            onTogglePinSender = togglePinSingle,
                                                            onToggleArchiveSender = toggleArchiveSingle,
                                                            onDeleteSenderThread = deleteThreadMessages,
                                                            onNewMessageClick = viewModel::openNewMessageScreen,
                                                            onSearchClick = { viewModel.toggleSearch(true) },
                                                            onSelectAllVisible = { visible ->
                                                                val allSelected = visible.isNotEmpty() && visible.all { it in selectedSenders }
                                                                onUpdateSelectedSenders(if (allSelected) emptySet() else visible.toSet())
                                                            },
                                                            onSelectSearchCategory = viewModel::setSearchCategoryFilter,
                                                            sharedTransitionScope = this@SharedTransitionLayout,
                                                            animatedVisibilityScope = this@AnimatedContent
                                                        )

                                                        AppTab.DISCOUNTS -> DiscountsScreen(
                                                            discounts = uiState.discounts,
                                                            showUsedCoupons = uiState.showUsedCoupons,
                                                            hideExpiredOffers = uiState.hideExpiredDiscounts,
                                                            onToggleHideExpired = viewModel::toggleHideExpiredDiscounts,
                                                            onToggleShowUsed = viewModel::toggleShowUsedCoupons,
                                                            onToggleUsed = viewModel::toggleCouponUsed,
                                                            onOpenDetail = viewModel::openSmsDetail,
                                                            onCopiedFeedback = showToast
                                                        )

                                                        AppTab.BANKING -> {
                                                            if (uiState.appLockMode == AppLockMode.BANKING_ONLY && !bankingUnlocked) {
                                                                ir.salehi.payam.ui.security.BankingLockPlaceholder(
                                                                    onUnlockRequest = {
                                                                        val activity = context as? androidx.fragment.app.FragmentActivity
                                                                        if (activity != null) {
                                                                            ir.salehi.payam.security.BiometricLockController.showUnlockPrompt(
                                                                                activity = activity,
                                                                                mode = AppLockMode.BANKING_ONLY,
                                                                                onUnlocked = { bankingUnlocked = true }
                                                                            )
                                                                        }
                                                                    }
                                                                )
                                                            } else {
                                                                BankingScreen(
                                                                    transactions = uiState.banking,
                                                                    totals = uiState.bankingTotals,
                                                                    selectedBank = uiState.selectedBankFilter,
                                                                    onSelectBank = viewModel::selectBankFilter,
                                                                    onOpenDetail = viewModel::openSmsDetail,
                                                                    jalaliMonth = uiState.bankingJalaliMonth,
                                                                    onPreviousMonth = { viewModel.shiftBankingJalaliMonth(-1) },
                                                                    onNextMonth = { viewModel.shiftBankingJalaliMonth(1) },
                                                                    txFilter = uiState.bankingTxFilter,
                                                                    onSelectTxFilter = viewModel::selectBankingTxFilter,
                                                                    bankAccounts = uiState.bankAccounts
                                                                )
                                                            }
                                                        }

                                                        AppTab.OTP_ORDERS -> OtpAndOrdersScreen(
                                                            otps = uiState.otps,
                                                            orders = uiState.orders,
                                                            selectedSegment = uiState.otpOrderSegment,
                                                            onSelectSegment = viewModel::selectOtpOrderSegment,
                                                            onOpenDetail = viewModel::openSmsDetail,
                                                            onCopiedFeedback = showToast
                                                        )

                                                        AppTab.SPAM -> SpamScreen(
                                                            spams = uiState.spams,
                                                            blocklist = uiState.spamBlocklist,
                                                            onAddBlocklistEntry = viewModel::addSpamBlocklistEntry,
                                                            onRemoveBlocklistEntry = viewModel::removeSpamBlocklistEntry,
                                                            onOptOut11 = viewModel::sendPromoOptOut11,
                                                            onOpenDetail = viewModel::openSmsDetail
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Bottom Floating Tab Bar OR Selection Action Bar
                                        if (!isExpanded) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .widthIn(max = 520.dp)
                                                    .navigationBarsPadding()
                                            ) {
                                                if (isSelectionMode) {
                                                    val allPinned = selectedSenders.all { it in pinnedSenders }
                                                    val allMuted = selectedSenders.all { it in mutedSenders }
                                                    val allArchived = selectedSenders.all { it in archivedSenders }
                                                    SelectionActionBottomBar(
                                                        visible = true,
                                                        allPinned = allPinned,
                                                        allMuted = allMuted,
                                                        allArchived = allArchived,
                                                        onPin = {
                                                            viewModel.bulkSetThreadPinned(selectedSenders, pinned = !allPinned)
                                                            onUpdateSelectedSenders(emptySet())
                                                            showToast(if (allPinned) "Unpinned selected" else "Pinned selected")
                                                        },
                                                        onMute = {
                                                            viewModel.bulkSetThreadMuted(selectedSenders, muted = !allMuted)
                                                            onUpdateSelectedSenders(emptySet())
                                                            showToast(if (allMuted) "Unmuted selected" else "Muted selected")
                                                        },
                                                        onArchive = {
                                                            val addrs = selectedSenders
                                                            val restoreArchived = allArchived
                                                            viewModel.bulkSetThreadArchived(addrs, archived = !allArchived)
                                                            onUpdateSelectedSenders(emptySet())
                                                            showUndoSnackbar(
                                                                if (allArchived) "Restored selected" else "Archived selected"
                                                            ) {
                                                                viewModel.bulkSetThreadArchived(addrs, archived = restoreArchived)
                                                            }
                                                        },
                                                        onMarkRead = {
                                                            viewModel.markSelectedThreadsRead(selectedSenders)
                                                            onUpdateSelectedSenders(emptySet())
                                                        },
                                                        onDelete = {
                                                            val addrs = selectedSenders.toList()
                                                            onUpdateSelectedSenders(emptySet())
                                                            scope.launch {
                                                                val snapshots = addrs.associateWith { addr ->
                                                                    viewModel.deleteThreadSnapshot(addr)
                                                                }
                                                                showUndoSnackbar("Deleted ${addrs.size} conversations") {
                                                                    snapshots.values.forEach { rows ->
                                                                        viewModel.restoreDeletedThread(rows)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    )
                                                } else {
                                                    FloatingShowcaseBottomBar(
                                                        selectedTab = uiState.selectedTab,
                                                        unreadInboxCount = unreadInboxCount,
                                                        onSelectTab = viewModel::selectTab
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Global Floating Toast / Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 92.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = PayamYarTokens.Colors.SurfaceElevated,
                contentColor = TextPrimary,
                shape = RoundedCornerShape(PayamYarTokens.Radii.Pill)
            )
        }
    }

    // Detail & Re-categorize Bottom Sheet
    uiState.selectedSmsForDetail?.let { detailSms ->
        SmsDetailBottomSheet(
            sms = detailSms,
            onDismiss = viewModel::closeSmsDetail,
            onChangeCategory = { newCat ->
                viewModel.changeCategoryManual(detailSms.id, newCat)
                viewModel.closeSmsDetail()
            },
            onChangeSenderCategory = { newCat ->
                viewModel.changeSenderCategoryManual(detailSms.senderAddress, newCat)
                viewModel.closeSmsDetail()
            },
            onDelete = { viewModel.deleteMessage(detailSms.id) },
            onCopiedFeedback = showToast
        )
    }

    // Settings Sheet
    if (uiState.showSettingsSheet) {
        val counts = mapOf(
            SmsCategory.PERSONAL to uiState.allMessages.count { it.categoryEnum == SmsCategory.PERSONAL },
            SmsCategory.DISCOUNT to uiState.discounts.size,
            SmsCategory.BANKING to uiState.banking.size,
            SmsCategory.OTP to uiState.otps.size,
            SmsCategory.ORDER to uiState.orders.size,
            SmsCategory.SPAM to uiState.spams.size
        )
        SettingsBottomSheet(
            categoryCounts = counts,
            totalUnreadCount = uiState.totalUnreadCount,
            hasSmsPermission = uiState.hasSmsPermission,
            hasSendSmsPermission = uiState.hasSendSmsPermission,
            hasContactsPermission = uiState.hasContactsPermission,
            isDefaultSmsApp = uiState.isDefaultSmsApp,
            displaySettings = displaySettings,
            onUpdateDisplaySettings = onUpdateDisplaySettings,
            onDismiss = { viewModel.setSettingsSheetVisible(false) },
            onRequestDefaultSmsApp = requestDefaultSmsApp,
            onMarkAllRead = viewModel::markAllAsRead,
            onReclassifyAll = viewModel::reclassifyAllMessages,
            onOpenTestSms = { viewModel.setTestSmsDialogVisible(true) },
            onRequestPermissions = requestAllPermissions,
            appLockMode = uiState.appLockMode,
            onAppLockModeChange = viewModel::setAppLockMode,
            hideNotificationBodyOnLockScreen = uiState.hideNotificationBodyOnLockScreen,
            onHideNotificationBodyChange = viewModel::setHideNotificationBodyOnLockScreen,
            otpCleanupMode = uiState.otpCleanupMode,
            onOtpCleanupModeChange = viewModel::setOtpCleanupMode
        )
    }

    JalaliSchedulePickerSheet(
        visible = showSchedulePicker,
        onDismiss = {
            showSchedulePicker = false
            pendingSchedule = null
        },
        onConfirm = { scheduledAtMillis ->
            val pending = pendingSchedule
            if (pending != null) {
                ensureSendPermissionThen {
                    viewModel.scheduleSms(
                        recipientAddress = pending.first,
                        recipientName = pending.second,
                        body = pending.third,
                        scheduledAtMillis = scheduledAtMillis,
                        subscriptionId = uiState.selectedThreadSubscriptionId
                    )
                    if (uiState.selectedThreadSender != null) {
                        viewModel.updateThreadDraft("")
                    } else {
                        viewModel.updateNewMessageBody("")
                        viewModel.closeNewMessageScreen()
                    }
                }
            }
            pendingSchedule = null
            showSchedulePicker = false
        }
    )

    // Manual / Test SMS Dialog (accessible from Settings)
    if (uiState.showTestSmsDialog) {
        TestSmsDialog(
            onDismiss = { viewModel.setTestSmsDialogVisible(false) },
            onSubmit = viewModel::submitManualTestSms
        )
    }
}
