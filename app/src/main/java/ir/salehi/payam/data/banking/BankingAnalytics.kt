package ir.salehi.payam.data.banking

import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.TransactionType
import ir.salehi.payam.ui.BankingTotals

enum class BankingTxFilter {
    ALL,
    INCOME,
    EXPENSE;

    fun labelFa(isRtl: Boolean): String = when (this) {
        ALL -> if (isRtl) "همه" else "All"
        INCOME -> if (isRtl) "واریز" else "Income"
        EXPENSE -> if (isRtl) "برداشت" else "Expense"
    }
}

data class BankAccountSnapshot(
    val bankName: String,
    val cardLast4: String?,
    val balanceText: String?,
    val lastUpdatedMillis: Long
)

object BankingAnalytics {

    fun filterByMonth(
        transactions: List<ClassifiedSmsEntity>,
        month: JalaliYearMonth
    ): List<ClassifiedSmsEntity> = transactions.filter {
        JalaliMonthBounds.containsTimestamp(month, it.timestamp)
    }

    fun filterByTxType(
        transactions: List<ClassifiedSmsEntity>,
        filter: BankingTxFilter
    ): List<ClassifiedSmsEntity> = when (filter) {
        BankingTxFilter.ALL -> transactions
        BankingTxFilter.INCOME -> transactions.filter { it.transactionTypeEnum == TransactionType.DEPOSIT }
        BankingTxFilter.EXPENSE -> transactions.filter { it.transactionTypeEnum == TransactionType.WITHDRAWAL }
    }

    fun computeTotals(
        transactions: List<ClassifiedSmsEntity>,
        normalizeToToman: (Long, String?) -> Long
    ): BankingTotals {
        val banks = transactions.mapNotNull { it.bankName?.takeIf { b -> b.isNotBlank() } }.distinct().sorted()
        val deposits = transactions
            .filter { it.transactionTypeEnum == TransactionType.DEPOSIT }
            .sumOf { normalizeToToman(it.amount ?: 0L, it.currencyLabel) }
        val withdrawals = transactions
            .filter { it.transactionTypeEnum == TransactionType.WITHDRAWAL }
            .sumOf { normalizeToToman(it.amount ?: 0L, it.currencyLabel) }
        return BankingTotals(
            totalDeposits = deposits,
            totalWithdrawals = withdrawals,
            currencyLabel = "Toman",
            banks = banks
        )
    }

    fun detectAccounts(transactions: List<ClassifiedSmsEntity>): List<BankAccountSnapshot> {
        return transactions
            .sortedByDescending { it.timestamp }
            .groupBy { msg ->
                val bank = msg.bankName.orEmpty()
                val card = msg.cardLast4.orEmpty()
                "$bank|$card"
            }
            .mapNotNull { (_, msgs) ->
                val latest = msgs.maxByOrNull { it.timestamp } ?: return@mapNotNull null
                val bank = latest.bankName?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                BankAccountSnapshot(
                    bankName = bank,
                    cardLast4 = latest.cardLast4?.takeIf { it.isNotBlank() },
                    balanceText = latest.balanceText?.takeIf { it.isNotBlank() }
                        ?: msgs.firstNotNullOfOrNull { it.balanceText?.takeIf { b -> b.isNotBlank() } },
                    lastUpdatedMillis = latest.timestamp
                )
            }
            .sortedByDescending { it.lastUpdatedMillis }
    }
}