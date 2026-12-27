package com.athar.feature.today

import com.athar.core.domain.model.Category
import com.athar.core.domain.model.TxType

private val groupedAmount = Regex("""[0-9]{1,3}(?:,[0-9]{3})+(?:\.[0-9]*)?""")

internal fun normalizeAmount(input: String): String {
    val latin = buildString {
        input.trim().forEach { char ->
            val normalized = when (char) {
                '٫' -> '.'
                '٬' -> ','
                else -> char.digitToIntOrNull()?.digitToChar() ?: char
            }
            append(normalized)
        }
    }
    return if (',' in latin && groupedAmount.matches(latin)) latin.replace(",", "") else latin
}

internal fun incrementAmount(input: String, step: Int): String? {
    val amount = normalizeAmount(input).ifBlank { "0" }
    if (!amount.all { it in '0'..'9' || it == '.' }) return null
    return amount.toBigDecimalOrNull()?.plus(step.toBigDecimal())?.toPlainString()
}

internal fun categoryShortcuts(
    categories: List<Category>,
    merchant: String,
    type: TxType,
    history: List<ManualEntrySuggestion>,
): List<Category> {
    val available = categories.filterNot { it.archived }.associateBy { it.id }
    val query = merchant.trim()
    return history.filter { it.type == type }
        .sortedByDescending {
            when {
                query.isEmpty() -> 0
                it.merchant.equals(query, ignoreCase = true) -> 2
                it.merchant.contains(query, ignoreCase = true) -> 1
                else -> 0
            }
        }
        .mapNotNull { available[it.categoryId] }
        .distinctBy { it.id }
        .take(4)
}