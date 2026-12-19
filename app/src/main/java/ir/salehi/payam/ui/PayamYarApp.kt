package ir.salehi.payam.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.salehi.payam.data.prefs.AppLockMode
import ir.salehi.payam.ui.navigation.PayamWorkspaceNavigation
import ir.salehi.payam.ui.security.AppLockGate
import ir.salehi.payam.ui.screens.InboxSmartFilter
import ir.salehi.payam.ui.theme.DisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTheme

private const val UI_PREFS_NAME = "payamyar_ui_prefs"
private const val KEY_RTL = "ui_rtl"
private const val KEY_PERSIAN_DIGITS = "ui_persian_digits"
private const val KEY_JALALI = "ui_jalali"
private const val KEY_REDUCE_MOTION = "ui_reduce_motion"
private const val KEY_PINNED_SENDERS = "ui_pinned_senders"
private const val KEY_ARCHIVED_SENDERS = "ui_archived_senders"
private const val KEY_MUTED_SENDERS = "ui_muted_senders"

@Composable
fun PayamYarApp(viewModel: SmsViewModel) {
    val context = LocalContext.current
    val uiPrefs = remember(context) {
        context.getSharedPreferences(UI_PREFS_NAME, Context.MODE_PRIVATE)
    }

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

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PayamYarTheme(displaySettings = displaySettings) {
        AppLockGate(
            lockMode = uiState.appLockMode,
            bankingOnlyLocked = false,
            onBankingUnlock = {},
            onRequestUnlock = {}
        ) {
        PayamWorkspaceNavigation(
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
}