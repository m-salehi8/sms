package ir.salehi.payam.ui.screens.inbox

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.QuickCopyButton
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.SelectionGreen
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.components.LtrMonoCodeText
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.OrderViolet
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.util.PersianFormatters
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.border
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape as RoundedCornerShape2

@Composable
internal fun InboxTopBar(
    isSelectionMode: Boolean,
    isRtl: Boolean,
    display: ir.salehi.payam.ui.theme.DisplaySettings,
    visibleSenderIds: List<String>,
    selectedSenders: Set<String>,
    totalUnreadCount: Int,
    onSelectAllVisible: (List<String>) -> Unit,
    onSearchClick: () -> Unit,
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
        modifier = Modifier.padding(horizontal = 16.dp)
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
        } else if (totalUnreadCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isRtl) "خواندن همه" else "Read all",
                    style = MaterialTheme.typography.labelLarge,
                    color = PayamYarTokens.Colors.AccentBlue,
                    modifier = Modifier
                        .clickable(onClick = onMarkAllRead)
                        .padding(vertical = 8.dp)
                        .testTag("inbox_read_all_button")
                )
            }
        }
    }
}

@Composable
internal fun FreshOtpQuickStrip(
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
