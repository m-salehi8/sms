package ir.salehi.payam.ui.screens.inbox

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.ui.ConversationThread
import ir.salehi.payam.ui.components.AnimatedSelectionCheck
import ir.salehi.payam.ui.components.HairlineCard
import ir.salehi.payam.ui.components.LtrMonoCodeText
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.QuickCopyButton
import ir.salehi.payam.ui.components.SectionLabelHeader
import ir.salehi.payam.ui.components.StaggeredEntrance
import ir.salehi.payam.ui.components.SwipeableConversationRow
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.screens.InboxSmartFilter
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.DiscountAmber
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.OrderViolet
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters
import kotlin.math.abs

private val AVATAR_ACCENTS = listOf(
    PayamYarTokens.Colors.AccentBlueBright,
    PayamYarTokens.Colors.AccentPurple,
    PayamYarTokens.Colors.AccentTeal,
    PayamYarTokens.Colors.AccentAmber,
    PayamYarTokens.Colors.AccentEmerald,
    PayamYarTokens.Colors.AccentRose
)

internal fun senderAvatarColor(key: String): Color {
    val idx = abs(key.hashCode()) % AVATAR_ACCENTS.size
    return AVATAR_ACCENTS[idx]
}

internal fun smsPartSummaryEn(text: String): String? {
    if (text.length < 45) return null
    val isAsciiOnly = text.all { it.code in 0..127 }
    val singleLimit = if (isAsciiOnly) 160 else 70
    val multiLimit = if (isAsciiOnly) 153 else 67
    val parts = if (text.length <= singleLimit) 1 else ((text.length - 1) / multiLimit) + 1
    val remaining = if (parts == 1) singleLimit - text.length else (parts * multiLimit) - text.length
    return "$remaining left • $parts SMS"
}
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun ConversationSectionCard(
    sectionTitle: String,
    threads: List<ConversationThread>,
    staggerOffset: Int,
    isSelectionMode: Boolean,
    selectedSenders: Set<String>,
    pinnedSenders: Set<String>,
    mutedSenders: Set<String>,
    onOpenThread: (String) -> Unit,
    onToggleSelect: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleArchive: (String) -> Unit,
    onDeleteThread: (ConversationThread) -> Unit,
    onCopiedFeedback: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionLabelHeader(title = sectionTitle)
        HairlineCard {
            threads.forEachIndexed { idx, thread ->
                val isSelected = thread.senderAddress in selectedSenders
                val isPinned = thread.senderAddress in pinnedSenders || thread.latestMessage.isPinned
                val isMuted = thread.senderAddress in mutedSenders

                StaggeredEntrance(index = staggerOffset + idx) {
                    SwipeableConversationRow(
                        enabled = !isSelectionMode,
                        isPinned = isPinned,
                        onSwipePin = { onTogglePin(thread.senderAddress) },
                        onSwipeArchive = { onToggleArchive(thread.senderAddress) },
                        onSwipeDelete = { onDeleteThread(thread) }
                    ) {
                        NativeConversationRow(
                            thread = thread,
                            isSelectionMode = isSelectionMode,
                            isSelected = isSelected,
                            isPinned = isPinned,
                            isMuted = isMuted,
                            onClick = {
                                if (isSelectionMode) {
                                    onToggleSelect(thread.senderAddress)
                                } else {
                                    onOpenThread(thread.senderAddress)
                                }
                            },
                            onLongClick = { onToggleSelect(thread.senderAddress) },
                            onCopiedFeedback = onCopiedFeedback,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                    }
                }
                if (idx < threads.lastIndex) {
                    HorizontalDivider(
                        color = PayamYarTokens.Colors.HairlineDivider,
                        thickness = 0.7.dp,
                        modifier = Modifier.padding(start = 70.dp, end = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SmartCategoryChip(
    filter: InboxSmartFilter,
    selected: Boolean,
    onClick: () -> Unit
) {
    val display = LocalDisplaySettings.current
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            filter.accent.copy(alpha = 0.20f)
        } else {
            PayamYarTokens.Colors.SurfaceCard
        },
        animationSpec = MotionTokens.microTween(display.reduceMotion),
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            filter.accent.copy(alpha = 0.55f)
        } else {
            PayamYarTokens.Colors.HairlineBorder
        },
        animationSpec = MotionTokens.microTween(display.reduceMotion),
        label = "chipBorder"
    )
    val chipIcon: ImageVector? = when (filter) {
        InboxSmartFilter.ALL -> null
        InboxSmartFilter.PERSONAL -> Icons.Rounded.Person
        InboxSmartFilter.BANKS -> Icons.Rounded.AccountBalance
        InboxSmartFilter.OTP -> Icons.Rounded.Password
        InboxSmartFilter.PROMOTIONS -> Icons.Rounded.LocalOffer
        InboxSmartFilter.ARCHIVED -> Icons.Rounded.Archive
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .pressScale(interactionSource)
            .testTag("smart_filter_${filter.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (chipIcon != null) {
                Icon(
                    imageVector = chipIcon,
                    contentDescription = null,
                    tint = if (selected) filter.accent else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (display.isRtl) filter.labelFa else filter.labelEn,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextPrimary else TextSecondary
            )
        }
    }
}

@Composable
internal fun CircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTagName: String,
    tint: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = PayamYarTokens.Colors.SurfaceCard,
        border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
        modifier = modifier
            .size(48.dp)
            .pressScale(interactionSource)
            .testTag(testTagName)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun NativeConversationRow(
    thread: ConversationThread,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    isPinned: Boolean,
    isMuted: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCopiedFeedback: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?
) {
    val display = LocalDisplaySettings.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    val latest = thread.latestMessage
    val latestCat = latest.categoryEnum
    val hasUnread = thread.unreadCount > 0
    val avatarAccent = when (latestCat) {
        SmsCategory.OTP -> OtpCyan
        SmsCategory.ORDER -> OrderViolet
        SmsCategory.BANKING -> BankDepositEmerald
        SmsCategory.DISCOUNT -> DiscountAmber
        else -> senderAvatarColor(thread.senderAddress)
    }
    val initial = thread.senderName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val inlineCode = if (!latest.isOutgoing && !isSelectionMode) {
        latest.otpCode ?: latest.trackingCode
    } else {
        null
    }
    val previewPrefix = if (latest.isOutgoing) {
        if (display.isRtl) "شما: " else "You: "
    } else {
        ""
    }
    val rowBg by animateColorAsState(
        targetValue = if (isSelected) {
            PayamYarTokens.Colors.AccentBlue.copy(alpha = 0.12f)
        } else {
            PayamYarTokens.Colors.SurfaceCard
        },
        animationSpec = MotionTokens.microTween(display.reduceMotion),
        label = "rowSelectBg"
    )

    val avatarSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "avatar_${thread.senderAddress}"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }

    val titleSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "title_${thread.senderAddress}"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.985f)
            .background(rowBg)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag("inbox_thread_${thread.senderAddress}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Animated selection check circle pops in on selection mode
        AnimatedVisibility(
            visible = isSelectionMode,
            enter = fadeIn(MotionTokens.microTween(display.reduceMotion)),
            exit = fadeOut(MotionTokens.microTween(display.reduceMotion))
        ) {
            AnimatedSelectionCheck(selected = isSelected)
        }

        // Round contact avatar or category icon
        Box(
            modifier = avatarSharedModifier
                .size(44.dp)
                .clip(CircleShape)
                .background(avatarAccent.copy(alpha = if (hasUnread) 0.22f else 0.14f))
                .border(
                    width = if (hasUnread) 1.5.dp else 1.dp,
                    color = avatarAccent.copy(alpha = if (hasUnread) 0.60f else 0.26f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            when (latestCat) {
                SmsCategory.OTP -> Icon(
                    imageVector = Icons.Rounded.Password,
                    contentDescription = "OTP",
                    tint = OtpCyan,
                    modifier = Modifier.size(20.dp)
                )
                SmsCategory.ORDER -> Icon(
                    imageVector = Icons.Rounded.LocalShipping,
                    contentDescription = "Order",
                    tint = OrderViolet,
                    modifier = Modifier.size(20.dp)
                )
                SmsCategory.BANKING -> Icon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = "Bank",
                    tint = BankDepositEmerald,
                    modifier = Modifier.size(20.dp)
                )
                SmsCategory.DISCOUNT -> Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = "Promo",
                    tint = DiscountAmber,
                    modifier = Modifier.size(20.dp)
                )
                else -> Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = avatarAccent
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Top Line: Contact Name + status icons + time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = thread.senderName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (hasUnread) FontWeight.Bold else FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = titleSharedModifier.weight(1f, fill = false)
                    )
                    if (isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = PayamYarTokens.Colors.AccentBlueBright,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (isMuted) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsOff,
                            contentDescription = "Muted",
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = PersianFormatters.formatRowTime(
                        timestamp = latest.timestamp,
                        isRtl = display.isRtl,
                        useJalali = display.useJalaliCalendar,
                        usePersianDigits = display.usePersianDigits
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (hasUnread) PayamYarTokens.Colors.AccentBlueBright else TextMuted
                )
            }

            // Bottom Line: One-line muted preview + unread badge/dot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = previewPrefix + latest.body.replace("\n", " "),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (hasUnread) FontWeight.Medium else FontWeight.Normal,
                    color = if (hasUnread) TextPrimary.copy(alpha = 0.88f) else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (hasUnread) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PayamYarTokens.Colors.AccentBlue)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PersianFormatters.formatIntFa(
                                thread.unreadCount,
                                display.usePersianDigits
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Inline Smart Quick-Copy Chip when latest message has an OTP or Order delivery code
            if (!inlineCode.isNullOrBlank()) {
                val chipAccent = if (latest.otpCode != null) OtpCyan else OrderViolet
                val chipLabel = if (latest.otpCode != null) {
                    if (display.isRtl) "کد تایید" else "OTP"
                } else {
                    if (display.isRtl) "کد رهگیری" else "Code"
                }
                Row(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipAccent.copy(alpha = 0.10f))
                        .border(1.dp, chipAccent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = chipLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = chipAccent
                    )
                    LtrMonoCodeText(
                        code = if (latest.otpCode != null) {
                            PersianFormatters.formatOtpSpaced(inlineCode)
                        } else {
                            inlineCode
                        },
                        color = TextPrimary,
                        fontSizeSp = 13,
                        letterSpacingSp = 1f
                    )
                    QuickCopyButton(
                        textToCopy = inlineCode,
                        copyLabel = chipLabel,
                        accentColor = chipAccent,
                        onCopiedFeedback = onCopiedFeedback,
                        buttonText = "Copy",
                        testTagName = "inline_copy_${latest.id}"
                    )
                }
            }
        }
    }
}
