package ir.salehi.payam.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.salehi.payam.ui.AppTab
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.DiscountAmber
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.SpamSlate
import ir.salehi.payam.ui.theme.TextMuted

internal fun tabIcons(tab: AppTab): Pair<ImageVector, ImageVector> = when (tab) {
    AppTab.INBOX -> Icons.AutoMirrored.Rounded.Chat to Icons.AutoMirrored.Outlined.Chat
    AppTab.DISCOUNTS -> Icons.Rounded.LocalOffer to Icons.Outlined.LocalOffer
    AppTab.BANKING -> Icons.Rounded.AccountBalance to Icons.Outlined.AccountBalance
    AppTab.OTP_ORDERS -> Icons.Rounded.Password to Icons.Outlined.Password
    AppTab.SPAM -> Icons.Rounded.Report to Icons.Outlined.Report
}

internal fun tabAccent(tab: AppTab) = when (tab) {
    AppTab.INBOX -> PayamYarTokens.Colors.AccentBlue
    AppTab.DISCOUNTS -> DiscountAmber
    AppTab.BANKING -> BankDepositEmerald
    AppTab.OTP_ORDERS -> OtpCyan
    AppTab.SPAM -> SpamSlate
}

@Composable
internal fun FloatingShowcaseBottomBar(
    selectedTab: AppTab,
    unreadInboxCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    val display = LocalDisplaySettings.current
    val haptic = LocalHapticFeedback.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(PayamYarTokens.Radii.FloatingBar),
        color = PayamYarTokens.Colors.SurfaceFloatingBar,
        border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorderStrong),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = MotionTokens.standardSpring(display.reduceMotion),
                label = "floatingTabPillOffset"
            )
            val activeAccent by animateColorAsState(
                targetValue = tabAccent(selectedTab),
                animationSpec = MotionTokens.microTween(display.reduceMotion),
                label = "floatingTabAccent"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .height(50.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(activeAccent.copy(alpha = 0.16f))
                    .border(1.dp, activeAccent.copy(alpha = 0.34f), RoundedCornerShape(20.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val (filledIcon, outlinedIcon) = tabIcons(tab)
                    val accent = tabAccent(tab)
                    val interactionSource = remember { MutableInteractionSource() }
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && !display.reduceMotion) 1.12f else 1f,
                        animationSpec = MotionTokens.bouncySpring(display.reduceMotion),
                        label = "tabIconScale"
                    )
                    val iconColor by animateColorAsState(
                        targetValue = if (selected) accent else TextMuted,
                        animationSpec = MotionTokens.microTween(display.reduceMotion),
                        label = "tabIconTint"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .minimumInteractiveComponentSize()
                            .pressScale(interactionSource)
                            .clip(RoundedCornerShape(20.dp))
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
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                            ) {
                                if (tab == AppTab.INBOX && unreadInboxCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = PayamYarTokens.Colors.AccentBlue,
                                                modifier = Modifier.size(8.dp)
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) filledIcon else outlinedIcon,
                                            contentDescription = tab.labelFa,
                                            tint = iconColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) filledIcon else outlinedIcon,
                                        contentDescription = tab.labelFa,
                                        tint = iconColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = if (selected) 14.dp else 0.dp, height = 2.5.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) accent else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PayamYarNavigationRail(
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