package com.athar.feature.settings

import com.athar.core.common.money.Money
import com.athar.core.domain.model.AccountBalance
import com.athar.core.domain.model.AccountType

internal enum class AccountFilter { Active, Cards, Archived }

internal fun List<AccountBalance>.filteredAccounts(filter: AccountFilter, query: String): List<AccountBalance> {
    val term = query.trim()
    return filter { (account) ->
        account.archived == (filter == AccountFilter.Archived) &&
            (filter != AccountFilter.Cards || account.type == AccountType.CREDIT_CARD) &&
            (account.name.contains(term, ignoreCase = true) || account.currency.contains(term, ignoreCase = true) ||
                account.smsSenders.any { it.contains(term, ignoreCase = true) })
    }.sortedWith(compareBy({ it.account.sortOrder }, { it.account.name }))
}

/** Never use the ledger's 1:1 projection for a displayed amount. */
internal fun List<AccountBalance>.currencyTotals(): Map<String, Money> =
    filterNot { it.account.archived }.groupBy { it.current.currency }
        .mapValues { (_, group) -> group.map { it.current }.reduce(Money::plus) }

/** A credit on one card never pays down another card, even in the same currency. */
internal fun List<AccountBalance>.cardDebtTotals(): Map<String, Money> =
    filter { it.account.type == AccountType.CREDIT_CARD }
        .map { row -> row.copy(current = if (row.current.isNegative()) -row.current else Money.zero(row.current.currency)) }
        .currencyTotals()

private val magnitude = Regex("[0-9]+(?:[.][0-9]{0,2})?")

/** The sign belongs to the selected balance mode, not the decimal keyboard. */
internal fun accountAmount(input: String, currency: String, negative: Boolean): Money? {
    val text = input.trim().replace('٫', '.').map { it.digitToIntOrNull()?.digitToChar() ?: it }.joinToString("")
    if (!magnitude.matches(text)) return null
    val amount = text.toBigDecimal().let { if (negative) -it else it }
    if (runCatching { amount.movePointRight(2).longValueExact() }.isFailure) return null
    return Money.of(amount, currency)
}
