package com.athar.feature.trends

import com.athar.core.common.money.Money
import com.athar.core.domain.model.Transaction
import kotlinx.datetime.LocalDate

data class ShopTotal(val key: String, val title: String, val count: Int, val total: Money)
data class SpendingLens(
    val days: Map<LocalDate, Money> = emptyMap(),
    val shops: List<ShopTotal> = emptyList(),
    val categories: Map<String, Money> = emptyMap(),
)
internal fun Transaction.shopKey() = merchantNormalized.trim().ifBlank { merchant.trim() }.lowercase()

// Only consume the operating rows behind the period headline, never raw imports.
internal fun spendingLens(expenses: List<Transaction>, currency: String): SpendingLens {
    fun total(rows: List<Transaction>) = Money.sumAmounts(rows.map { it.amount }, currency)
    return SpendingLens(
        categories = expenses.groupBy { it.categoryId ?: UNCATEGORIZED_KEY }
            .mapValues { total(it.value) }.entries.sortedByDescending { it.value.amount }
            .associate { it.key to it.value },
        days = expenses.groupBy { it.date }.mapValues { total(it.value) },
        shops = expenses.groupBy { it.shopKey() }.map { (key, rows) ->
            ShopTotal(key, rows.first().merchant.trim(), rows.size, total(rows))
        }.sortedWith(compareByDescending<ShopTotal> { it.total.amount }.thenBy { it.key }),
    )
}
