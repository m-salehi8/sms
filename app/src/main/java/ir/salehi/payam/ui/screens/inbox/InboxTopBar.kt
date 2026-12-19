package ir.salehi.payam.ui.screens.inbox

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.DisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.SelectionGreen
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters

@Composable
internal fun InboxTopBar(
    isSelectionMode: Boolean,
    isRtl: Boolean,
    display: DisplaySettings,
    visibleSenderIds: List<String>,
    selectedSenders: Set<String>,
    totalUnreadCount: Int,
    onSelectAllVisible: (List<String>) -> Unit,
    onSearchClick: () -> Unit,
    onNewMessageClick: () -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = isSelectionMode,
        transitionSpec = {
            (fadeIn(MotionTokens.microTween(display.reduceMotion)))
                .togetherWith(fadeOut(MotionTokens.microTween(display.reduceMotion)))
        },
        label = "inboxActionRow",
        modifier = modifier.padding(horizontal = 16.dp)
    ) { selecting ->
        if (selecting) {
            val allSelected = visibleSenderIds.isNotEmpty() &&
                visibleSenderIds.all { it in selectedSenders }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val selectAllInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onSelectAllVisible(visibleSenderIds) },
                    interactionSource = selectAllInteraction,
                    shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
                    color = if (allSelected) SelectionGreen.copy(alpha = 0.16f) else PayamYarTokens.Colors.SurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (allSelected) SelectionGreen.copy(alpha = 0.50f) else PayamYarTokens.Colors.HairlineBorderStrong
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .pressScale(selectAllInteraction)
                        .testTag("selection_select_all_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (allSelected) SelectionGreen else PayamYarTokens.Colors.SurfacePill
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (allSelected) Color(0xFF041309) else TextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = if (isRtl) "انتخاب همه" else "Select all",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }

                CircularIconButton(
                    icon = Icons.Rounded.Search,
                    contentDescription = if (isRtl) "جستجو" else "Search",
                    onClick = onSearchClick,
                    testTagName = "selection_search_button"
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val newMsgInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onNewMessageClick,
                    interactionSource = newMsgInteraction,
                    shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
                    color = PayamYarTokens.Colors.AccentBlue,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .pressScale(newMsgInteraction)
                        .testTag("compose_sms_pill_button")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 18.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = if (isRtl) "پیام جدید" else "New message",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (totalUnreadCount > 0) {
                        val readAllInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onMarkAllRead,
                            interactionSource = readAllInteraction,
                            shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
                            color = PayamYarTokens.Colors.SurfaceCard,
                            border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .pressScale(readAllInteraction)
                                .testTag("inbox_read_all_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DoneAll,
                                    contentDescription = "Mark all as read",
                                    tint = PayamYarTokens.Colors.AccentBlueBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = PersianFormatters.formatIntFa(
                                        totalUnreadCount,
                                        display.usePersianDigits
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PayamYarTokens.Colors.AccentBlueBright
                                )
                            }
                        }
                    }
                    CircularIconButton(
                        icon = Icons.Rounded.Search,
                        contentDescription = if (isRtl) "جستجوی پیام‌ها" else "Search messages",
                        onClick = onSearchClick,
                        testTagName = "inbox_search_circle_button"
                    )
                }
            }
        }
    }
}