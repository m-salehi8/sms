package ir.salehi.payam.data.spam

import ir.salehi.payam.data.local.SpamBlocklistEntity
import ir.salehi.payam.data.local.SpamBlocklistType
import ir.salehi.payam.sms.SmsAddressUtils

object SpamBlocklistMatcher {

    fun matchesSender(entries: List<SpamBlocklistEntity>, senderAddress: String): Boolean {
        if (entries.isEmpty() || senderAddress.isBlank()) return false
        val canonical = SmsAddressUtils.canonical(senderAddress)
        val digits = canonical.filter { it.isDigit() }
        return entries.any { entry ->
            when (entry.typeEnum) {
                SpamBlocklistType.EXACT_NUMBER -> {
                    val target = SmsAddressUtils.canonical(entry.value)
                    target == canonical || target == digits
                }
                SpamBlocklistType.NUMBER_PREFIX -> {
                    val prefix = entry.value.filter { it.isDigit() }
                    prefix.isNotEmpty() && (digits.startsWith(prefix) || canonical.startsWith(prefix))
                }
                SpamBlocklistType.KEYWORD -> false
            }
        }
    }

    fun matchesBody(entries: List<SpamBlocklistEntity>, body: String): Boolean {
        if (entries.isEmpty() || body.isBlank()) return false
        val normalized = body.lowercase()
        return entries.any { entry ->
            entry.typeEnum == SpamBlocklistType.KEYWORD &&
                entry.value.isNotBlank() &&
                normalized.contains(entry.value.lowercase())
        }
    }

    fun shouldClassifyAsSpam(entries: List<SpamBlocklistEntity>, senderAddress: String, body: String): Boolean {
        return matchesSender(entries, senderAddress) || matchesBody(entries, body)
    }
}