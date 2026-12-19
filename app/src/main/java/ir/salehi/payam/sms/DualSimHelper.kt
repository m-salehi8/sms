package ir.salehi.payam.sms

import android.content.Context
import android.os.Build
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat

data class SimLine(
    val subscriptionId: Int,
    val displayLabel: String,
    val carrierName: String?
)

object DualSimHelper {

    const val DEFAULT_SUBSCRIPTION_ID = SubscriptionManager.INVALID_SUBSCRIPTION_ID

    fun listActiveSimLines(context: Context): List<SimLine> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP_MR1) return emptyList()
        return runCatching {
            val subManager = context.getSystemService(SubscriptionManager::class.java) ?: return emptyList()
            subManager.activeSubscriptionInfoList.orEmpty().mapIndexed { index, info ->
                info.toSimLine(index)
            }
        }.getOrDefault(emptyList())
    }

    private fun SubscriptionInfo.toSimLine(index: Int): SimLine {
        val slot = simSlotIndex.takeIf { it >= 0 } ?: index
        val carrier = carrierName?.toString()?.takeIf { it.isNotBlank() }
        val number = number?.toString()?.takeIf { it.isNotBlank() }
        val label = buildString {
            append("SIM ")
            append(slot + 1)
            if (!carrier.isNullOrBlank()) {
                append(" • ")
                append(carrier)
            } else if (!number.isNullOrBlank()) {
                append(" • ")
                append(number.takeLast(4))
            }
        }
        return SimLine(
            subscriptionId = subscriptionId,
            displayLabel = label,
            carrierName = carrier
        )
    }
}