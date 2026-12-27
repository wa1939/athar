package com.athar.feature.plan

import com.athar.core.common.money.Money

internal enum class BudgetFilter { ACTIVE, ATTENTION, ALL }

/** Only compare like with like: the unassigned remainder has no budget to draw from. */
internal class BudgetOverview(rows: List<BudgetRow>, total: Money) {
    private val planned = rows.filter { it.target != null }
    val covered = Money.sumAmounts(planned.map { it.actual }, total.currency)
    val remaining = Money.sumAmounts(planned.mapNotNull { it.target }, total.currency) - covered
    val outside = total - covered
    val hasLimits = planned.isNotEmpty()
    private val sorted = rows.sortedWith(compareByDescending<BudgetRow> { it.limit }
        .thenByDescending { it.actual.amount })
    private val active = sorted.filter { !it.actual.isZero() || it.category.monthlyTarget != null }
    private val attention = sorted.filter { it.limit == LimitState.Tight || it.limit == LimitState.Over }
    val attentionCount = attention.size
    val hasActivity = active.isNotEmpty()

    fun visible(filter: BudgetFilter, query: String): List<BudgetRow> {
        val term = query.trim()
        val candidates = when (filter) {
            BudgetFilter.ACTIVE -> if (term.isEmpty() && hasActivity) active else sorted
            BudgetFilter.ATTENTION -> attention
            BudgetFilter.ALL -> sorted
        }
        return if (term.isEmpty()) candidates else candidates.filter {
            it.category.name.contains(term, ignoreCase = true) || it.category.nameAr.contains(term)
        }
    }
}
