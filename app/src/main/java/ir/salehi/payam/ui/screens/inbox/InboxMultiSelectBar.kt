package ir.salehi.payam.ui.screens.inbox

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.SelectionGreen
import ir.salehi.payam.ui.theme.TextPrimary

/**
 * Floating bottom action bar that slides up smoothly during Selection Mode
 * (Pin, Mute, Archive, Delete).
 */
@Composable
fun SelectionActionBottomBar(
    visible: Boolean,
    allPinned: Boolean,
    allMuted: Boolean,
    allArchived: Boolean,
    onPin: () -> Unit,
    onMute: () -> Unit,
    onArchive: () -> Unit,
    onMarkRead: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = MotionTokens.standardSpring(display.reduceMotion),
            initialOffsetY = { it }
        ) + fadeIn(MotionTokens.microTween(display.reduceMotion)),
        exit = slideOutVertically(
            animationSpec = MotionTokens.standardSpring(display.reduceMotion),
            targetOffsetY = { it }
        ) + fadeOut(MotionTokens.microTween(display.reduceMotion)),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(PayamYarTokens.Radii.FloatingBar),
            color = PayamYarTokens.Colors.SurfaceFloatingBar,
            border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorderStrong),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SelectionBarAction(
                    icon = Icons.Rounded.PushPin,
                    label = if (isRtl) (if (allPinned) "برداشتن" else "سنجاق") else (if (allPinned) "Unpin" else "Pin"),
                    tint = PayamYarTokens.Colors.AccentBlueBright,
                    onClick = onPin,
                    testTagName = "selection_action_pin"
                )
                SelectionBarAction(
                    icon = Icons.Rounded.NotificationsOff,
                    label = if (isRtl) (if (allMuted) "باصدا" else "بی‌صدا") else (if (allMuted) "Unmute" else "Mute"),
                    tint = PayamYarTokens.Colors.AccentViolet,
                    onClick = onMute,
                    testTagName = "selection_action_mute"
                )
                SelectionBarAction(
                    icon = if (allArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                    label = if (isRtl) (if (allArchived) "بازیابی" else "بایگانی") else (if (allArchived) "Unarchive" else "Archive"),
                    tint = PayamYarTokens.Colors.AccentAmber,
                    onClick = onArchive,
                    testTagName = "selection_action_archive"
                )
                SelectionBarAction(
                    icon = Icons.Rounded.DoneAll,
                    label = if (isRtl) "خوانده‌شده" else "Read",
                    tint = SelectionGreen,
                    onClick = onMarkRead,
                    testTagName = "selection_action_mark_read"
                )
                SelectionBarAction(
                    icon = Icons.Rounded.DeleteOutline,
                    label = if (isRtl) "حذف" else "Delete",
                    tint = PayamYarTokens.Colors.AccentRose,
                    onClick = onDelete,
                    testTagName = "selection_action_delete"
                )
            }
        }
    }
}

@Composable
private fun SelectionBarAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTagName: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        color = Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource)
            .testTag(testTagName)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
        }
    }
}
