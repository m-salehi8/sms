package ir.salehi.payam.data.search

import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.SmsCategory

object SmsSearchHelper {

    fun normalizeQuery(raw: String): String = raw.trim()

    fun tokenize(query: String): List<String> =
        query.split(Regex("\\s+")).map { it.trim() }.filter { it.isNotEmpty() }

    fun matchesMessage(msg: ClassifiedSmsEntity, query: String): Boolean {
        val q = normalizeQuery(query)
        if (q.isEmpty()) return true
        val haystacks = listOfNotNull(
            msg.senderName,
            msg.senderAddress,
            msg.body,
            msg.promoCode,
            msg.brandName,
            msg.bankName,
            msg.otpCode,
            msg.trackingCode,
            msg.serviceName
        )
        return tokenize(q).all { token ->
            haystacks.any { it.contains(token, ignoreCase = true) }
        }
    }

    fun filterByCategory(
        messages: List<ClassifiedSmsEntity>,
        category: SmsCategory?
    ): List<ClassifiedSmsEntity> {
        if (category == null) return messages
        return messages.filter { it.categoryEnum == category && !it.isOutgoing }
    }

    /**
     * Highlights every case-insensitive occurrence of [query] tokens inside [text].
     * Returns plain [text] when the query is blank.
     */
    fun highlightRanges(text: String, query: String): List<Pair<Int, Int>> {
        val tokens = tokenize(query)
        if (tokens.isEmpty() || text.isEmpty()) return emptyList()
        val ranges = mutableListOf<Pair<Int, Int>>()
        tokens.forEach { token ->
            var start = 0
            while (start < text.length) {
                val idx = text.indexOf(token, start, ignoreCase = true)
                if (idx < 0) break
                ranges.add(idx to (idx + token.length))
                start = idx + token.length.coerceAtLeast(1)
            }
        }
        return mergeRanges(ranges)
    }

    private fun mergeRanges(ranges: List<Pair<Int, Int>>): List<Pair<Int, Int>> {
        if (ranges.isEmpty()) return emptyList()
        val sorted = ranges.sortedBy { it.first }
        val merged = mutableListOf<Pair<Int, Int>>()
        var (curStart, curEnd) = sorted.first()
        for (i in 1 until sorted.size) {
            val (s, e) = sorted[i]
            if (s <= curEnd) {
                curEnd = maxOf(curEnd, e)
            } else {
                merged.add(curStart to curEnd)
                curStart = s
                curEnd = e
            }
        }
        merged.add(curStart to curEnd)
        return merged
    }
}