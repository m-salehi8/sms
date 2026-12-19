package ir.salehi.payam.ui.screens.conversation

import android.telephony.SubscriptionManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.salehi.payam.sms.SimLine
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary

@Composable
internal fun SimSelectorSheet(
    availableSimLines: List<SimLine>,
    selectedSubscriptionId: Int?,
    onSelectSim: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    if (availableSimLines.size > 1) {
        var simMenuExpanded by remember { mutableStateOf(false) }
        val activeSubId = selectedSubscriptionId
            ?: SubscriptionManager.INVALID_SUBSCRIPTION_ID
        val activeLabel = availableSimLines.firstOrNull { it.subscriptionId == activeSubId }?.displayLabel
            ?: if (display.isRtl) "سیم پیش‌فرض" else "Default SIM"
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Box {
                val simInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { simMenuExpanded = true },
                    interactionSource = simInteraction,
                    shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
                    color = PayamYarTokens.Colors.SurfaceElevated,
                    border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .pressScale(simInteraction)
                        .testTag("composer_sim_selector")
                ) {
                    Text(
                        text = activeLabel,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                DropdownMenu(
                    expanded = simMenuExpanded,
                    onDismissRequest = { simMenuExpanded = false },
                    containerColor = PayamYarTokens.Colors.SurfaceElevated
                ) {
                    availableSimLines.forEach { line ->
                        DropdownMenuItem(
                            text = { Text(line.displayLabel, color = TextPrimary) },
                            onClick = {
                                simMenuExpanded = false
                                onSelectSim(line.subscriptionId)
                            }
                        )
                    }
                }
            }
        }
    }
}
