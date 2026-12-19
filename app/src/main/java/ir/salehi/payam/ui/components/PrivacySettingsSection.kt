package ir.salehi.payam.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.prefs.AppLockMode
import ir.salehi.payam.data.prefs.OtpCleanupMode
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary

@Composable
fun PrivacySettingsSection(
    appLockMode: AppLockMode,
    onAppLockModeChange: (AppLockMode) -> Unit,
    hideNotificationBody: Boolean,
    onHideNotificationBodyChange: (Boolean) -> Unit,
    otpCleanupMode: OtpCleanupMode,
    onOtpCleanupModeChange: (OtpCleanupMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl

    SectionLabelHeader(title = if (isRtl) "حریم خصوصی" else "Privacy & Security")
    HairlineCard(containerColor = PayamYarTokens.Colors.SurfaceCardAlt, modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            DisplayToggleRow(
                icon = Icons.Rounded.NotificationsOff,
                accent = OtpCyan,
                title = if (isRtl) "مخفی کردن متن روی قفل" else "Hide SMS on lock screen",
                subtitle = if (isRtl) "فقط نام فرستنده در اعلان" else "Show sender name only on lock screen",
                checked = hideNotificationBody,
                onCheckedChange = onHideNotificationBodyChange,
                testTagName = "settings_hide_notification_body"
            )
            HorizontalDivider(color = PayamYarTokens.Colors.HairlineDivider, thickness = 0.7.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isRtl) "قفل بیومتریک" else "Biometric lock",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        AppLockMode.OFF to (if (isRtl) "خاموش" else "Off"),
                        AppLockMode.FULL_APP to (if (isRtl) "کل برنامه" else "Full app"),
                        AppLockMode.BANKING_ONLY to (if (isRtl) "بانکداری" else "Banking")
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = appLockMode == mode,
                            onClick = { onAppLockModeChange(mode) },
                            label = { Text(label) }
                        )
                    }
                }
            }
            HorizontalDivider(color = PayamYarTokens.Colors.HairlineDivider, thickness = 0.7.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isRtl) "پاک‌سازی خودکار OTP" else "Auto-delete OTPs",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        OtpCleanupMode.OFF to (if (isRtl) "خاموش" else "Off"),
                        OtpCleanupMode.HOURS_24 to "24h",
                        OtpCleanupMode.DAYS_7 to "7d"
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = otpCleanupMode == mode,
                            onClick = { onOtpCleanupModeChange(mode) },
                            label = { Text(label) }
                        )
                    }
                }
                Text(
                    text = if (isRtl) "پیام‌های OTP قدیمی به‌صورت دوره‌ای حذف می‌شوند." else "Old OTP messages are removed on a daily worker.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}