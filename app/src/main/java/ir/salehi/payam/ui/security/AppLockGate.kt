package ir.salehi.payam.ui.security

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.salehi.payam.data.prefs.AppLockMode
import ir.salehi.payam.security.BiometricLockController
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary

@Composable
fun AppLockGate(
    lockMode: AppLockMode,
    bankingOnlyLocked: Boolean,
    onBankingUnlock: () -> Unit,
    onRequestUnlock: () -> Unit,
    content: @Composable () -> Unit
) {
    if (lockMode == AppLockMode.OFF) {
        content()
        return
    }

    var appUnlocked by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val lifecycleOwner = LocalLifecycleOwner.current
    val display = LocalDisplaySettings.current

    DisposableEffect(lifecycleOwner, lockMode) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && lockMode == AppLockMode.FULL_APP) {
                appUnlocked = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val needsFullLock = lockMode == AppLockMode.FULL_APP && !appUnlocked
    if (needsFullLock) {
        LockOverlay(
            title = if (display.isRtl) "پیام قفل است" else "Payam is locked",
            subtitle = if (display.isRtl) "اثر انگشت یا رمز دستگاه" else "Fingerprint or device credential",
            onUnlock = {
                if (activity != null && BiometricLockController.canAuthenticate(activity)) {
                    BiometricLockController.showUnlockPrompt(
                        activity = activity,
                        mode = lockMode,
                        onUnlocked = {
                            appUnlocked = true
                            onRequestUnlock()
                        }
                    )
                }
            }
        )
        return
    }

    if (lockMode == AppLockMode.BANKING_ONLY && bankingOnlyLocked) {
        LockOverlay(
            title = if (display.isRtl) "بانکداری قفل است" else "Banking is locked",
            subtitle = if (display.isRtl) "برای مشاهده تراکنش‌ها باز کنید" else "Unlock to view banking",
            onUnlock = {
                if (activity != null && BiometricLockController.canAuthenticate(activity)) {
                    BiometricLockController.showUnlockPrompt(
                        activity = activity,
                        mode = lockMode,
                        onUnlocked = onBankingUnlock
                    )
                }
            }
        )
        return
    }

    content()
}

@Composable
fun BankingLockPlaceholder(
    onUnlockRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    LockOverlay(
        title = "Banking locked",
        subtitle = "Unlock with fingerprint or device PIN",
        onUnlock = onUnlockRequest
    )
}

@Composable
private fun LockOverlay(
    title: String,
    subtitle: String,
    onUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PayamYarTokens.Colors.BgMid)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = TextPrimary)
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Button(onClick = onUnlock, modifier = Modifier.padding(top = 20.dp)) {
            Text("Unlock")
        }
    }
}