package com.athar.feature.plan

import com.athar.core.common.money.Money
import com.athar.core.domain.model.TxType
import com.google.common.truth.Truth.assertThat
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class BillCalendarTest {
    @Test fun `date selection narrows bills and stale selection restores the full list`() {
        val day = LocalDate(2026, 4, 1)
        val a = BillItem("a", "a", "", "", Money.zero(), TxType.EXPENSE, day, null, BillStatus.PAID)
        val b = a.copy(id = "b", dueDate = LocalDate(2026, 4, 2))
        assertThat(listOf(a, b).billsForDate(day)).containsExactly(a)
        assertThat(listOf(b).billsForDate(day)).containsExactly(b)
        assertThat(listOf(a, b).billsForDate(null)).containsExactly(a, b).inOrder()
    }
}
