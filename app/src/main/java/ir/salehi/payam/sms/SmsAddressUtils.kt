package ir.salehi.payam.sms

/**
 * Normalizes Iranian and international SMS addresses so thread matching,
 * mark-as-read, and duplicate detection work across +98 / 0098 / 0 formats.
 */
object SmsAddressUtils {

    fun digitsOnly(address: String): String {
        val builder = StringBuilder(address.length)
        for (c in address) {
            when (c) {
                in '0'..'9' -> builder.append(c)
                in '۰'..'۹' -> builder.append(('0'.code + (c - '۰')).toChar())
                in '٠'..'٩' -> builder.append(('0'.code + (c - '٠')).toChar())
            }
        }
        return builder.toString()
    }

    fun canonical(address: String): String {
        val trimmed = address.trim()
        if (trimmed.isEmpty()) return ""
        val hasLetter = trimmed.any { it.isLetter() }
        if (hasLetter) return trimmed.lowercase()

        var digits = digitsOnly(trimmed)
        if (digits.startsWith("0098")) {
            digits = digits.removePrefix("0098")
        } else if (digits.startsWith("98") && digits.length >= 12) {
            digits = digits.removePrefix("98")
        }
        if (digits.startsWith("0") && digits.length == 11) {
            digits = digits.removePrefix("0")
        }
        return digits.ifBlank { trimmed }
    }

    fun matches(left: String, right: String): Boolean {
        if (left == right) return true
        val a = canonical(left)
        val b = canonical(right)
        return a.isNotEmpty() && a == b
    }

    fun looksLikePhoneNumber(value: String): Boolean {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return false
        val digits = digitsOnly(trimmed)
        return digits.length >= 4 && trimmed.any { it.isDigit() || it in '۰'..'۹' || it in '٠'..'٩' } &&
            trimmed.all { it.isDigit() || it in '۰'..'۹' || it in '٠'..'٩' || it in "+-() " }
    }
}
