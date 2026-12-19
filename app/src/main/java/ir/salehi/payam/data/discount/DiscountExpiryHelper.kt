package ir.salehi.payam.data.discount

import ir.salehi.payam.data.local.ClassifiedSmsEntity

object DiscountExpiryHelper {
    private val EXPIRED_KEYWORDS = listOf(
        "منقضی", "expire", "expired", "پایان یافت", "تمام شد"
    )

    fun isExpired(sms: ClassifiedSmsEntity, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val expiry = sms.expiryText?.trim().orEmpty()
        if (expiry.isNotEmpty()) {
            val lower = expiry.lowercase()
            if (EXPIRED_KEYWORDS.any { lower.contains(it) }) return true
        }
        val ageDays = (nowMillis - sms.timestamp).coerceAtLeast(0L) / (24L * 60L * 60L * 1000L)
        return ageDays > 30L
    }
}