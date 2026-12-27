package com.athar.feature.plan

import com.athar.core.common.money.Money
import com.athar.core.common.time.Period
import com.athar.core.domain.model.Category
import com.athar.core.domain.model.CategoryKind
import com.google.common.truth.Truth.assertThat
import java.time.YearMonth
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class BudgetPaceTest {
    private val month = Period.Month(YearMonth.of(2024, 2))
    private val today = LocalDate(2024, 2, 27)
    private fun row(spent: String, limit: String?, currency: String = "SAR"): BudgetRow {
        val target = limit?.let { Money.of(it, currency) }
        return BudgetRow(Category(spent, spent, "طعام", CategoryKind.EXPENSE, null, target, false, 0),
            Money.of(spent, currency), target)
    }

    @Test fun `category pace includes today and leap day and rounds down in minor units`() {
        val food = row("2", "10")
        assertThat(food.dailyLimit(month, today)).isEqualTo(Money.of("2.66"))
        assertThat(food.dailyLimit(month, LocalDate(2024, 2, 29))).isEqualTo(Money.of("8.00"))
        assertThat(row("2", "10", "JPY").dailyLimit(month, today)).isEqualTo(Money.of("2", "JPY"))
    }

    @Test fun `no pace outside current monthly limit or when exhausted`() {
        for (food in listOf(row("2", null), row("2", "1"), row("2", "2"), row("2", "2.01"), row("-1", "3"))) {
            assertThat(food.dailyLimit(month, today)).isNull()
        }
        assertThat(row("1", "2").dailyLimit(month, LocalDate(2024, 3, 1))).isNull()
        assertThat(row("1", "2").dailyLimit(Period.Year(2024), today)).isNull()
    }

    @Test fun `search keeps original ordering and handles Arabic and Latin labels`() {
        val items = listOf("Riyadh", "الرياض", "RIYADH 2")
        assertThat(items.planMatches(" riy ") { it }).containsExactly(items.first(), items.last()).inOrder()
        assertThat(items.planMatches("رياض") { it }).containsExactly(items[1])
        assertThat(items.planMatches(" ") { it }).containsExactlyElementsIn(items).inOrder()
    }

    @Test fun `spending slices reconcile including unassigned and skip zero rows`() {
        val food = row("3", "5")
        val rows = listOf(row("0", "1"), food, row("1", null))
        val slices = spendingSlices(rows, Money.of("2"), Money.of("6"))
        assertThat(slices.map { it.amount }).containsExactly(Money.of("3"), Money.of("2"), Money.of("1")).inOrder()
        assertThat(slices.sliceAt(0f)).isEqualTo(0)
        assertThat(slices.sliceAt(180f)).isEqualTo(1)
        assertThat(slices.sliceAt(350f)).isEqualTo(2)
        assertThat(slices[1].row).isNull()
        assertThat(slices[0].row).isEqualTo(food)
        assertThat(spendingSlices(rows, Money.zero(), Money.of("5"))).isEmpty()
        assertThat(spendingSlices(rows, Money.of("-1"), Money.of("3"))).isEmpty()
    }
}
