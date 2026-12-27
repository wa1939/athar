package com.athar.feature.today

import com.athar.core.common.money.Money
import com.athar.core.domain.calc.selectOperatingTransactions
import com.athar.core.domain.model.Transaction
import com.athar.core.domain.model.specificMerchantKey
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus

data class SpendDay(val date: LocalDate, val spent: Money, val rows: List<Transaction>)
data class CashPulse(val days: List<SpendDay>, val spent: Money, val previous: Money)

internal fun cashPulse(rows: List<Transaction>, today: LocalDate, currency: String): CashPulse {
    val start = today.minus(DatePeriod(days = 6))
    val prior = today.minus(DatePeriod(days = 13))
    val expenses = selectOperatingTransactions(rows.filter {
        it.date in prior..today && it.amount.currency == currency
    }).expenses
    val byDay = expenses.groupBy { it.date }
    val days = (6 downTo 0).map { offset ->
        val date = today.minus(DatePeriod(days = offset))
        val items = byDay[date].orEmpty().sortedByDescending { it.amount.amount }
        SpendDay(date, Money.sumAmounts(items.map { it.amount }, currency), items)
    }
    return CashPulse(days, Money.sumAmounts(days.map { it.spent }, currency),
        Money.sumAmounts(expenses.filter { it.date < start }.map { it.amount }, currency))
}

// A nearby repeat is evidence to inspect, never permission to delete or merge.
private data class RepeatKey(val account: String, val merchant: String, val currency: String,
    val amount: java.math.BigDecimal, val type: com.athar.core.domain.model.TxType)

internal fun possibleDuplicates(rows: List<Transaction>): Set<String> {
    val seen = mutableMapOf<RepeatKey, Transaction>()
    return buildSet {
        for (tx in rows.filter { it.occurredAt != null }.sortedBy { it.occurredAt }) {
            val merchant = specificMerchantKey(merchantNormalized = tx.merchantNormalized, merchant = tx.merchant) ?: continue
            val key = RepeatKey(tx.accountId, merchant, tx.amount.currency, tx.amount.amount.stripTrailingZeros(), tx.type)
            val before = seen.put(key, tx) ?: continue
            if (tx.occurredAt!!.toEpochMilliseconds() - before.occurredAt!!.toEpochMilliseconds() <= 90_000L) {
                add(before.id)
                add(tx.id)
            }
        }
    }
}
