package ir.salehi.payam.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.banking.JalaliMonthBounds
import ir.salehi.payam.data.banking.JalaliYearMonth
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JalaliSchedulePickerSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (scheduledAtMillis: Long) -> Unit
) {
    if (!visible) return
    val display = LocalDisplaySettings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dayOfMonth by remember { mutableIntStateOf(1) }
    var hour by remember { mutableIntStateOf(12) }
    var minute by remember { mutableIntStateOf(0) }
    val month = remember { JalaliYearMonth.current() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PayamYarTokens.Colors.SurfaceCard,
        shape = RoundedCornerShape(topStart = PayamYarTokens.Radii.Sheet, topEnd = PayamYarTokens.Radii.Sheet)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (display.isRtl) "زمان‌بندی ارسال (جلالی)" else "Schedule send (Jalali)",
                color = TextPrimary
            )
            Text(
                text = "${month.label(display.isRtl)} — ${if (display.isRtl) "روز" else "Day"} $dayOfMonth",
                color = TextSecondary
            )
            Slider(
                value = dayOfMonth.toFloat(),
                onValueChange = { dayOfMonth = it.toInt().coerceIn(1, 29) },
                valueRange = 1f..29f,
                steps = 27
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = if (display.isRtl) "ساعت" else "Hour", color = TextSecondary)
                    Slider(
                        value = hour.toFloat(),
                        onValueChange = { hour = it.toInt().coerceIn(0, 23) },
                        valueRange = 0f..23f,
                        steps = 22
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = if (display.isRtl) "دقیقه" else "Minute", color = TextSecondary)
                    Slider(
                        value = minute.toFloat(),
                        onValueChange = { minute = (it.toInt() / 5) * 5 },
                        valueRange = 0f..55f,
                        steps = 10
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(if (display.isRtl) "انصراف" else "Cancel")
                }
                Button(
                    onClick = {
                        val start = JalaliMonthBounds.monthStartMillis(month)
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = start
                            add(Calendar.DAY_OF_MONTH, (dayOfMonth - 1).coerceAtLeast(0))
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        var at = cal.timeInMillis
                        if (at <= System.currentTimeMillis()) {
                            cal.add(Calendar.DAY_OF_MONTH, 1)
                            at = cal.timeInMillis
                        }
                        onConfirm(at)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        PersianFormatters.formatClockTime(
                            Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, hour)
                                set(Calendar.MINUTE, minute)
                            }.timeInMillis,
                            display.usePersianDigits
                        )
                    )
                }
            }
        }
    }
}