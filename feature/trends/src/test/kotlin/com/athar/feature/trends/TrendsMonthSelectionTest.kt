package com.athar.feature.trends

import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.AtharMonthlyBar
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.time.YearMonth

class TrendsMonthSelectionTest {
    @Test
    fun `latest activity includes deficits but explicit zero months stay selected`() {
        val start = YearMonth.of(2025, 12)
        val bars = listOf("1000000000000", "-0.01", "0").mapIndexed { index, value ->
            AtharMonthlyBar(start.plusMonths(index.toLong()), Money.of(value.toBigDecimal(), Money.SAR))
        }
        assertThat(selectedMonthIndex(bars, null)).isEqualTo(1)
        assertThat(selectedMonthIndex(bars, "2026-02")).isEqualTo(2)
        assertThat(selectedMonthIndex(bars, "2023-03")).isEqualTo(1)
        assertThat(selectedMonthIndex(bars.takeLast(1), null)).isEqualTo(0)
        assertThat(selectedMonthIndex(emptyList(), null)).isEqualTo(-1)
    }
}
