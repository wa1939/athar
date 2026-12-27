package com.athar.feature.trends

import com.athar.core.common.money.Money
import com.athar.core.common.time.Period
import com.athar.core.domain.model.Transaction
import kotlinx.datetime.LocalDate

data class MerchantDay(val date: LocalDate, val count: Int, val total: Money)

data class MerchantProfile(
    val key: String,
    val title: String,
    val current: List<MerchantDay>,
    val previous: List<MerchantDay>,
    val total: Money,
    val priorTotal: Money,
) {
    val change = total - priorTotal
    val count = current.sumOf { it.count }
    val priorCount = previous.sumOf { it.count }
}

internal fun merchantProfiles(data: TrendsAggregates, pace: SpendingPace): List<MerchantProfile> {
    fun grouped(rows: List<Transaction>, window: Period) = rows.filter { window.contains(it.date) }.groupBy { it.shopKey() }
    val now = grouped(data.comparisonOperating.expenses, pace.current.through(pace.days))
    val before = grouped(data.priorOperating.expenses, pace.previous.through(pace.days))
    fun total(rows: List<Transaction>) = Money.sumAmounts(rows.map { it.amount }, data.reportingCurrency)
    fun timeline(rows: List<Transaction>) = rows.groupBy { it.date }.map { (day, purchases) ->
        MerchantDay(day, purchases.size, total(purchases))
    }.sortedByDescending { it.date }
    return (now.keys + before.keys).map { key ->
        val current = now[key].orEmpty()
        val previous = before[key].orEmpty()
        val title = (current.firstOrNull() ?: previous.first()).merchant.trim().ifBlank { key }
        MerchantProfile(key, title, timeline(current), timeline(previous), total(current), total(previous))
    }.sortedWith(compareByDescending<MerchantProfile> { it.total.amount }.thenBy { it.key })
}
