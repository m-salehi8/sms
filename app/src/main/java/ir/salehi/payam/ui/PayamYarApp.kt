package ir.salehi.payam.ui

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
import ir.salehi.payam.ui.components.SettingsBottomSheet
import ir.salehi.payam.ui.components.SmsDetailBottomSheet
import ir.salehi.payam.ui.components.TestSmsDialog
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.screens.BankingScreen
import ir.salehi.payam.ui.screens.CircularIconButton
import ir.salehi.payam.ui.screens.DiscountsScreen
import ir.salehi.payam.ui.screens.FullScreenConversationView
import ir.salehi.payam.ui.screens.InboxScreen
import ir.salehi.payam.ui.screens.InboxSmartFilter
import ir.salehi.payam.ui.screens.NewMessageScreen
import ir.salehi.payam.ui.screens.OtpAndOrdersScreen
import ir.salehi.payam.ui.screens.SelectionActionBottomBar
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

private const val UI_PREFS_NAME = "payamyar_ui_prefs"
private const val KEY_RTL = "ui_rtl"
private const val KEY_PERSIAN_DIGITS = "ui_persian_digits"
private const val KEY_JALALI = "ui_jalali"
private const val KEY_REDUCE_MOTION = "ui_reduce_motion"
private const val KEY_PINNED_SENDERS = "ui_pinned_senders"
private const val KEY_ARCHIVED_SENDERS = "ui_archived_senders"
private const val KEY_MUTED_SENDERS = "ui_muted_senders"

private sealed interface ActiveScreen {
    data object Workspace : ActiveScreen
    data object NewMessage : ActiveScreen
    data class Thread(val senderAddress: String) : ActiveScreen
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun PayamYarApp(viewModel: SmsViewModel) {
    val context = LocalContext.current
    val uiPrefs = remember(context) {
        context.getSharedPreferences(UI_PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Presentation-layer display & thread organization preferences (does not alter domain data flow)
    var displaySettings by remember {
        mutableStateOf(
            DisplaySettings(
                isRtl = uiPrefs.getBoolean(KEY_RTL, true),
                usePersianDigits = uiPrefs.getBoolean(KEY_PERSIAN_DIGITS, true),
                useJalaliCalendar = uiPrefs.getBoolean(KEY_JALALI, true),
                reduceMotion = uiPrefs.getBoolean(KEY_REDUCE_MOTION, false)
            )
        )
    }
    var selectedSenders by remember { mutableStateOf<Set<String>>(emptySet()) }
    var activeSmartFilter by remember { mutableStateOf(InboxSmartFilter.ALL) }
    var lastFailedDraftBySender by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val updateDisplaySettings: (DisplaySettings) -> Unit = { updated ->
        displaySettings = updated
        uiPrefs.edit()
            .putBoolean(KEY_RTL, updated.isRtl)
            .putBoolean(KEY_PERSIAN_DIGITS, updated.usePersianDigits)
            .putBoolean(KEY_JALALI, updated.useJalaliCalendar)
            .putBoolean(KEY_REDUCE_MOTION, updated.reduceMotion)
            .apply()
    }

    val legacyPinned = remember(uiPrefs) {
        uiPrefs.getStringSet(KEY_PINNED_SENDERS, emptySet())?.toSet() ?: emptySet()
    }
    val legacyArchived = remember(uiPrefs) {
        uiPrefs.getStringSet(KEY_ARCHIVED_SENDERS, emptySet())?.toSet() ?: emptySet()
    }
    val legacyMuted = remember(uiPrefs) {
        uiPrefs.getStringSet(KEY_MUTED_SENDERS, emptySet())?.toSet() ?: emptySet()
    }
    LaunchedEffect(legacyPinned, legacyArchived, legacyMuted) {
        if (legacyPinned.isNotEmpty() || legacyArchived.isNotEmpty() || legacyMuted.isNotEmpty()) {
            viewModel.migrateLegacyUiPrefs(legacyPinned, legacyArchived, legacyMuted)
            uiPrefs.edit()
                .remove(KEY_PINNED_SENDERS)
                .remove(KEY_ARCHIVED_SENDERS)
                .remove(KEY_MUTED_SENDERS)
                .apply()
        }
    }

    PayamYarTheme(displaySettings = displaySettings) {
        PayamYarAppContent(
            viewModel = viewModel,
            displaySettings = displaySettings,
            onUpdateDisplaySettings = updateDisplaySettings,
            selectedSenders = selectedSenders,
            activeSmartFilter = activeSmartFilter,
            lastFailedDraftBySender = lastFailedDraftBySender,
            onUpdateSelectedSenders = { selectedSenders = it },
            onSelectSmartFilter = { activeSmartFilter = it },
            onUpdateFailedDraft = { sender, body ->
                lastFailedDraftBySender = if (body == null) {
                    lastFailedDraftBySender - sender
                } else {
                    lastFailedDraftBySender + (sender to body)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun PayamYarAppContent(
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
                            onBack = viewModel::closeNewMessageScreen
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
                                                onOpenSearch = { viewModel.toggleSearch(true) },
                                                onNewMessageClick = viewModel::openNewMessageScreen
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
                                                            onToggleShowUsed = viewModel::toggleShowUsedCoupons,
                                                            onToggleUsed = viewModel::toggleCouponUsed,
                                                            onOpenDetail = viewModel::openSmsDetail,
                                                            onCopiedFeedback = showToast
                                                        )

                                                        AppTab.BANKING -> BankingScreen(
                                                            transactions = uiState.banking,
                                                            totals = uiState.bankingTotals,
                                                            selectedBank = uiState.selectedBankFilter,
                                                            onSelectBank = viewModel::selectBankFilter,
                                                            onOpenDetail = viewModel::openSmsDetail
                                                        )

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
            onRequestPermissions = requestAllPermissions
        )
    }

    // Manual / Test SMS Dialog (accessible from Settings)
    if (uiState.showTestSmsDialog) {
        TestSmsDialog(
            onDismiss = { viewModel.setTestSmsDialogVisible(false) },
            onSubmit = viewModel::submitManualTestSms
        )
    }
}

private enum class HeaderState { NORMAL, SELECTION, SEARCH }

@Composable
private fun ShowcaseTopHeader(
    selectedTab: AppTab,
    isSelectionMode: Boolean,
    selectedCount: Int,
    isSearchActive: Boolean,
    searchQuery: String,
    isSyncing: Boolean,
    onCancelSelection: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onSyncClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onNewMessageClick: () -> Unit
) {
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl
    val state = when {
        isSearchActive -> HeaderState.SEARCH
        isSelectionMode -> HeaderState.SELECTION
        else -> HeaderState.NORMAL
    }

    val titleText = when (selectedTab) {
        AppTab.INBOX -> if (isRtl) "پیام‌ها" else "Messages"
        AppTab.DISCOUNTS -> if (isRtl) "کدهای تخفیف" else "Coupons"
        AppTab.BANKING -> if (isRtl) "بانکی" else "Banking"
        AppTab.OTP_ORDERS -> if (isRtl) "کد و سفارش" else "OTP & Orders"
        AppTab.SPAM -> if (isRtl) "هرزنامه" else "Spam"
    }

    AnimatedContent(
        targetState = state,
        transitionSpec = {
            fadeIn(MotionTokens.microTween(display.reduceMotion)) togetherWith
                fadeOut(MotionTokens.microTween(display.reduceMotion))
        },
        label = "topHeaderTransition",
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) { mode ->
        when (mode) {
            HeaderState.SEARCH -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = if (isRtl) "جستجو در پیام‌ها..." else "Search messages...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(PayamYarTokens.Radii.Search),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PayamYarTokens.Colors.SearchField,
                            unfocusedContainerColor = PayamYarTokens.Colors.SearchField,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = PayamYarTokens.Colors.AccentBlue
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("topbar_search_input")
                    )
                    CircularIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = if (isRtl) "بستن جستجو" else "Close search",
                        onClick = onCloseSearch,
                        testTagName = "topbar_close_search_button"
                    )
                }
            }

            HeaderState.SELECTION -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRtl) {
                            "${PersianFormatters.formatIntFa(selectedCount, display.usePersianDigits)} انتخاب‌شده"
                        } else {
                            "${PersianFormatters.formatIntFa(selectedCount, display.usePersianDigits)} Selected"
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary
                    )
                    TextButton(
                        onClick = onCancelSelection,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("selection_cancel_button")
                    ) {
                        Text(
                            text = if (isRtl) "لغو" else "Cancel",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            HeaderState.NORMAL -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("topbar_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = if (isRtl) "تنظیمات" else "Settings",
                                tint = PayamYarTokens.Colors.AccentBlue
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onSyncClick,
                                modifier = Modifier.testTag("topbar_sync_button")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = PayamYarTokens.Colors.AccentBlue,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Sync messages",
                                        tint = PayamYarTokens.Colors.AccentBlue
                                    )
                                }
                            }
                            if (selectedTab != AppTab.INBOX) {
                                IconButton(
                                    onClick = onOpenSearch,
                                    modifier = Modifier.testTag("topbar_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search messages",
                                        tint = PayamYarTokens.Colors.AccentBlue
                                    )
                                }
                            }
                            if (selectedTab == AppTab.INBOX) {
                                IconButton(
                                    onClick = onNewMessageClick,
                                    modifier = Modifier.testTag("compose_sms_pill_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = if (isRtl) "پیام جدید" else "New message",
                                        tint = PayamYarTokens.Colors.AccentBlue
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                    )
                }
            }
        }
    }
}

private fun tabIcons(tab: AppTab): Pair<ImageVector, ImageVector> = when (tab) {
    AppTab.INBOX -> Icons.AutoMirrored.Rounded.Chat to Icons.AutoMirrored.Outlined.Chat
    AppTab.DISCOUNTS -> Icons.Rounded.LocalOffer to Icons.Outlined.LocalOffer
    AppTab.BANKING -> Icons.Rounded.AccountBalance to Icons.Outlined.AccountBalance
    AppTab.OTP_ORDERS -> Icons.Rounded.Password to Icons.Outlined.Password
    AppTab.SPAM -> Icons.Rounded.Report to Icons.Outlined.Report
}

private fun tabAccent(tab: AppTab) = when (tab) {
    AppTab.INBOX -> PayamYarTokens.Colors.AccentBlue
    AppTab.DISCOUNTS -> DiscountAmber
    AppTab.BANKING -> BankDepositEmerald
    AppTab.OTP_ORDERS -> OtpCyan
    AppTab.SPAM -> SpamSlate
}

/**
 * Floating translucent dark tab bar with an animated sliding active indicator pill
 * and icon spring-scale feedback on selection.
 */
@Composable
private fun FloatingShowcaseBottomBar(
    selectedTab: AppTab,
    unreadInboxCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    val display = LocalDisplaySettings.current
    val haptic = LocalHapticFeedback.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Surface(
        color = PayamYarTokens.Colors.TabBar,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = PayamYarTokens.Colors.HairlineDivider, thickness = 0.4.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val (filledIcon, outlinedIcon) = tabIcons(tab)
                    val interactionSource = remember { MutableInteractionSource() }
                    val iconColor = if (selected) PayamYarTokens.Colors.AccentBlue else TextMuted
                    val label = when (tab) {
                        AppTab.INBOX -> if (display.isRtl) "پیام‌ها" else "Chats"
                        AppTab.DISCOUNTS -> if (display.isRtl) "تخفیف" else "Coupons"
                        AppTab.BANKING -> if (display.isRtl) "بانکی" else "Banking"
                        AppTab.OTP_ORDERS -> if (display.isRtl) "کدها" else "Codes"
                        AppTab.SPAM -> if (display.isRtl) "هرزنامه" else "Spam"
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = {
                                    if (!selected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSelectTab(tab)
                                }
                            )
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (tab == AppTab.INBOX && unreadInboxCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = PayamYarTokens.Colors.AccentBlue) {
                                        Text(
                                            text = PersianFormatters.formatIntFa(
                                                unreadInboxCount,
                                                display.usePersianDigits
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) filledIcon else outlinedIcon,
                                    contentDescription = label,
                                    tint = iconColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (selected) filledIcon else outlinedIcon,
                                contentDescription = label,
                                tint = iconColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = iconColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PayamYarNavigationRail(
    selectedTab: AppTab,
    unreadInboxCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = PayamYarTokens.Colors.SurfaceCard,
        modifier = Modifier.fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                val (filledIcon, outlinedIcon) = tabIcons(tab)
                val accent = tabAccent(tab)
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        if (tab == AppTab.INBOX && unreadInboxCount > 0) {
                            BadgedBox(
                                badge = { Badge(containerColor = PayamYarTokens.Colors.AccentBlue) }
                            ) {
                                Icon(
                                    imageVector = if (selected) filledIcon else outlinedIcon,
                                    contentDescription = tab.labelFa
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (selected) filledIcon else outlinedIcon,
                                contentDescription = tab.labelFa
                            )
                        }
                    },
                    label = {
                        Text(
                            text = tab.labelFa,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = accent,
                        selectedTextColor = accent,
                        indicatorColor = accent.copy(alpha = 0.16f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                )
            }
        }
    }
}
