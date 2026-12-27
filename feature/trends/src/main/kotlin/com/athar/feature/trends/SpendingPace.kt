package com.athar.feature.trends

import com.athar.core.common.money.Money
import com.athar.core.common.time.Period
import com.athar.core.domain.model.Transaction
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.math.roundToInt

internal fun paceDay(fraction: Float, days: Int, rtl: Boolean): Int =
    ((if (rtl) 1f - fraction else fraction) * days).roundToInt().coerceIn(1, days)

// Store only days with activity, even for very long custom ranges. Day zero is the origin.
data class PaceLine(val start: LocalDate, val balances: java.util.NavigableMap<Int, Money>) {
    fun at(day: Int): Money = balances.floorEntry(day).value
    fun through(day: Int) = Period.Custom(start, start.plus(DatePeriod(days = day)))
}

data class SpendingPace(val days: Int, val current: PaceLine, val previous: PaceLine)

internal fun spendingPace(data: TrendsAggregates): SpendingPace? {
    val windows = data.windows
    val current = windows.comparisonCurrent ?: windows.current
    val previous = windows.previous ?: return null
    fun elapsed(period: Period) = period.start.daysUntil(
        minOf(period.endExclusive, windows.asOfExclusive ?: period.endExclusive),
    )
    val days = minOf(elapsed(current), elapsed(previous))
    if (days <= 0) return null
    fun line(period: Period, rows: List<Transaction>): PaceLine {
        var sum = Money.zero(data.reportingCurrency)
        val points = java.util.TreeMap<Int, Money>().apply { put(0, sum) }
        rows.sortedBy { it.date }.forEach { row ->
            val day = period.start.daysUntil(row.date) + 1
            if (day in 1..days) {
                sum += row.amount
                points[day] = sum
            }
        }
        points[days] = sum
        return PaceLine(period.start, java.util.Collections.unmodifiableNavigableMap(points))
    }
    return SpendingPace(days, line(current, data.comparisonOperating.expenses), line(previous, data.priorOperating.expenses))
}
