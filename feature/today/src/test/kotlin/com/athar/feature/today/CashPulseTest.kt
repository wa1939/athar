package com.athar.feature.today

import com.athar.core.common.money.Money
import com.athar.core.domain.model.*
import com.athar.core.testing.Fixtures
import com.google.common.truth.Truth.assertThat
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class CashPulseTest {
    private val today = LocalDate(2026, 3, 2)
    private fun row(i: Int) = Fixtures.transaction(id = "$i", amount = Money.of("12.55"), merchant = "Bakery",
        status = TxStatus.CONFIRMED).copy(date = today, type = TxType.EXPENSE,
        occurredAt = Instant.fromEpochSeconds(1000L + i))

    @Test fun `seven days cross month without including future pending transfers or foreign amounts`() {
        val rows = listOf(row(1), row(2).copy(date = LocalDate(2026, 2, 24)),
            row(3).copy(date = LocalDate(2026, 3, 3)), row(4).copy(status = TxStatus.PENDING),
            row(5).copy(type = TxType.TRANSFER), row(6).copy(amount = Money.of("9", "USD")),
            row(7).copy(date = LocalDate(2026, 2, 23)))
        val week = cashPulse(rows, today, "SAR")
        assertThat(week.days).hasSize(7)
        assertThat(week.spent.amount.toPlainString()).isEqualTo("25.10")
        assertThat(week.previous.amount.toPlainString()).isEqualTo("12.55")
        assertThat(week.days.first().rows.single().id).isEqualTo("2")
    }
    @Test fun `duplicate review requires matching account merchant amount type and near timestamps`() {
        val rows = listOf(row(1), row(2), row(3).copy(accountId = "other"), row(4).copy(type = TxType.INCOME),
            row(5).copy(occurredAt = null), row(800), row(7).copy(merchantNormalized = "other", merchant = "Other"),
            row(8).copy(amount = Money.of("12.55", "USD")))
        assertThat(possibleDuplicates(rows)).containsExactly("1", "2")
    }
}
