package com.athar.feature.plan

import com.athar.core.common.money.Money
import com.athar.core.domain.model.Category
import com.athar.core.domain.model.CategoryKind
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class BudgetOverviewTest {
    private fun row(name: String, actual: String, limit: String? = null): BudgetRow {
        val target = limit?.let { Money.of(it) }
        return BudgetRow(Category(name, name, "طعام", CategoryKind.EXPENSE, null, target, false, 0),
            Money.of(actual), target)
    }

    @Test fun `remaining excludes unplanned and uncategorized spending`() {
        val overview = BudgetOverview(listOf(row("food", "95.30", "100"), row("gas", "50")), Money.of("160.30"))
        assertThat(overview.remaining).isEqualTo(Money.of("4.70"))
        assertThat(overview.outside).isEqualTo(Money.of("65.00"))
    }

    @Test fun `empty plan offers untouched categories and bilingual search`() {
        val rows = listOf(row("food", "0"), row("gas", "0"))
        val overview = BudgetOverview(rows, Money.zero())
        assertThat(overview.visible(BudgetFilter.ACTIVE, "")).containsExactlyElementsIn(rows)
        assertThat(overview.visible(BudgetFilter.ACTIVE, " FoO ")).containsExactly(rows.first())
        assertThat(overview.visible(BudgetFilter.ALL, "طعا")).hasSize(2)
    }

    @Test fun `attention orders over then tight and excludes unplanned spending`() {
        val rows = listOf(row("food", "9", "10"), row("gas", "11", "10"), row("other", "25"))
        assertThat(BudgetOverview(rows, Money.of("45")).visible(BudgetFilter.ATTENTION, ""))
            .containsExactly(rows[1], rows[0]).inOrder()
    }
}
