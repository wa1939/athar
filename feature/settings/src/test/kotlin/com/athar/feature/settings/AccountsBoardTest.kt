package com.athar.feature.settings

import com.athar.core.common.money.Money
import com.athar.core.domain.model.Account
import com.athar.core.domain.model.AccountBalance
import com.athar.core.domain.model.AccountType
import com.google.common.truth.Truth.assertThat
import kotlinx.datetime.Instant
import org.junit.jupiter.api.Test

class AccountsBoardTest {
    private fun row(name: String, value: String, currency: String, archived: Boolean = false): AccountBalance {
        val now = Instant.fromEpochMilliseconds(0)
        val money = Money.of(value.toBigDecimal(), currency)
        val type = if (name == "Cash") AccountType.CASH else AccountType.CREDIT_CARD
        return AccountBalance(
            Account(name, name, type, currency, money, listOf("0123"), null, 0, archived, now, now), money,
        )
    }

    private val rows = listOf(
        row("Cash", "100", "SAR"), row("Travel", "-20", "SAR"), row("Blue", "5", "USD"),
        row("Old", "-10", "USD", archived = true),
    )

    @Test fun `active totals never project into another currency`() {
        assertThat(rows.currencyTotals()).containsExactly(
            "SAR", Money.of(80.toBigDecimal(), "SAR"), "USD", Money.of(5.toBigDecimal(), "USD"),
        )
    }

    @Test fun `card credit never offsets another debt even within one currency`() {
        val more = rows + row("Refund", "15", "SAR")
        assertThat(more.cardDebtTotals()).containsExactly(
            "SAR", Money.of(20L, "SAR"), "USD", Money.zero("USD"),
        )
    }

    @Test fun `card filter supports name currency and routing suffix without archives`() {
        assertThat(rows.filteredAccounts(AccountFilter.Cards, " trAV ")).containsExactly(rows[1])
        assertThat(rows.filteredAccounts(AccountFilter.Cards, "usd")).containsExactly(rows[2])
        assertThat(rows.filteredAccounts(AccountFilter.Cards, "0123")).containsExactly(rows[1], rows[2])
        assertThat(rows.filteredAccounts(AccountFilter.Archived, "")).containsExactly(rows[3])
    }

    @Test fun `debt entry negates once and rejects ambiguous or overflowing amounts`() {
        assertThat(accountAmount("٢٠٫٥", "SAR", negative = true)).isEqualTo(Money.of("-20.5".toBigDecimal(), "SAR"))
        for (input in listOf("-1", "1,2", "5.993", "2e5", "9999999999999999999999")) {
            assertThat(accountAmount(input, "SAR", negative = true)).isNull()
        }
    }
}
