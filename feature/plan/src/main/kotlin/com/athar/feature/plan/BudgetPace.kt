package com.athar.feature.plan

import com.athar.core.common.money.Money
import com.athar.core.common.time.Period
import com.athar.feature.plan.budget.BudgetTargetInput
import java.math.RoundingMode
import kotlinx.datetime.LocalDate

/** An even split of this category's unused limit, not an account balance or a forecast. */
internal fun BudgetRow.dailyLimit(period: Period?, today: LocalDate): Money? {
    if (period !is Period.Month || !period.contains(today) || actual.isNegative()) return null
    val left = (target ?: return null) - actual
    if (!left.isPositive()) return null
    val days = period.endExclusive.toEpochDays() - today.toEpochDays()
    val daily = left.amount.divide(days.toBigDecimal(), BudgetTargetInput.fractionDigits(left.currency), RoundingMode.DOWN)
    return Money.of(daily, left.currency).takeIf { it.isPositive() }
}

internal data class SpendingSlice(val row: BudgetRow?, val amount: Money)

internal fun spendingSlices(rows: List<BudgetRow>, remainder: Money, total: Money): List<SpendingSlice> {
    if (!total.isPositive()) return emptyList()
    val slices = rows.map { SpendingSlice(it, it.actual) } + SpendingSlice(null, remainder)
    if (slices.any { it.amount.currency != total.currency || it.amount.isNegative() } ||
        slices.sumOf { it.amount.amount }.compareTo(total.amount) != 0) return emptyList()
    return slices.filter { it.amount.isPositive() }.sortedByDescending { it.amount.amount }
}

// Angles are drawing coordinates only. Evidence and labels keep the original Money.
internal fun List<SpendingSlice>.endAngles(): List<Float> {
    val total = sumOf { it.amount.amount }
    var cumulative = java.math.BigDecimal.ZERO
    return map {
        cumulative += it.amount.amount
        cumulative.multiply(360.toBigDecimal()).divide(total, 8, RoundingMode.HALF_UP).toFloat()
    }
}

internal fun List<SpendingSlice>.sliceAt(angle: Float): Int =
    endAngles().indexOfFirst { angle < it }.let { if (it < 0) lastIndex else it }
