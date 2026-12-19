package ir.salehi.payam.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.salehi.payam.ui.AppTab
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.screens.inbox.CircularIconButton
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters

internal enum class HeaderState { NORMAL, SELECTION, SEARCH }

@Composable
internal fun ShowcaseTopHeader(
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
    onOpenSearch: () -> Unit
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
                        shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PayamYarTokens.Colors.SurfaceCard,
                            unfocusedContainerColor = PayamYarTokens.Colors.SurfaceCard,
                            focusedBorderColor = PayamYarTokens.Colors.AccentBlue.copy(alpha = 0.55f),
                            unfocusedBorderColor = PayamYarTokens.Colors.HairlineBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = PayamYarTokens.Colors.AccentBlueBright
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedTab != AppTab.INBOX) {
                            CircularIconButton(
                                icon = Icons.Rounded.Search,
                                contentDescription = "Search messages",
                                onClick = onOpenSearch,
                                testTagName = "topbar_search_button"
                            )
                        }

                        val syncInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onSyncClick,
                            interactionSource = syncInteraction,
                            shape = CircleShape,
                            color = PayamYarTokens.Colors.SurfaceCard,
                            border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .pressScale(syncInteraction)
                                .testTag("topbar_sync_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = PayamYarTokens.Colors.AccentBlueBright,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Sync messages",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        val avatarInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onOpenSettings,
                            interactionSource = avatarInteraction,
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.5.dp, PayamYarTokens.Colors.AccentBlue.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .size(48.dp)
                                .pressScale(avatarInteraction)
                                .testTag("topbar_settings_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                PayamYarTokens.Colors.AccentBlue.copy(alpha = 0.36f),
                                                PayamYarTokens.Colors.AccentPurple.copy(alpha = 0.36f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = if (isRtl) "تنظیمات" else "Profile & Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}