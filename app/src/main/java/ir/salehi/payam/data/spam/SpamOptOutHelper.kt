package ir.salehi.payam.data.spam

private val OPT_OUT_REGEX = Regex("""لغو\s*11""")

object SpamOptOutHelper {
    fun containsOptOut11(body: String): Boolean = OPT_OUT_REGEX.containsMatchIn(body)

    fun optOutReplyText(): String = "لغو11"
}