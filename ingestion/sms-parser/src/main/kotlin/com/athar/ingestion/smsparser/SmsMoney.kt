package com.athar.ingestion.smsparser

import com.athar.core.common.money.Money

/** A literal denomination belongs to its own number, never a later balance. */
internal object SmsMoney {
    private const val currency = """CA\$|C\$|AU\$|A\$|[$€£﷼₹¥₺]|SAR|SR|AED|USD|EUR|GBP|CAD|AUD|CHF|INR|PKR|TRY|EGP|KWD|QAR|BHD|OMR|JOD|JPY|CNY|HKD|SGD|SEK|NOK|DKK|ZAR|BRL|MXN|THB|IDR|MYR|PHP|VND|KRW|ر\.?\s*س|ريال|د\.?\s*إ|د\.?\s*ك"""
    private val threeDecimals = Regex("""\d+\.\d{3}""")
    val labelledAmountWithCurrency = Regex(
        """(?:(?<lead>$currency)[ \t]*)?(?<num>${Normalize.LOCALIZED_AMOUNT_PATTERN.replace("\\d{1,2}", "\\d+")})(?:[ \t]*(?<trail>$currency)(?!\p{L}))?""",
        RegexOption.IGNORE_CASE,
    )

    fun literalAt(body: String, start: Int): Money? {
        val match = labelledAmountWithCurrency.matchAt(body, start) ?: return null
        val next = body.getOrNull(match.range.last + 1)
        val after = body.getOrNull(match.range.last + 2)
        if (next != null && continuesAmount(next, after, hasCurrencyToken = match.groups["lead"] != null || match.groups["trail"] != null)) return null
        val lead = match.groups["lead"]?.value?.let(Normalize::currencyCode)
        val trail = match.groups["trail"]?.value?.let(Normalize::currencyCode)
        // Match the existing fallback policy: a prefix takes precedence. A
        // contradictory suffix must never certify a card repayment.
        val code = lead ?: trail ?: Money.SAR
        val raw = match.groups["num"]!!.value
        val value = if (threeDecimals.matches(raw)) {
            if (java.util.Currency.getInstance(code).defaultFractionDigits != 3) return null
            raw.toBigDecimalOrNull()
        } else Normalize.amount(raw)
        return value?.let { Money.of(it, code) }
    }

    /**
     * A letter, digit or underscore right after the match is a continuation of the token
     * (`100.00X`), never a boundary. A dot or comma is a malformed numeric continuation when
     * it opens more digits (`100.00.5`, `SAR.50`). Once the amount carries an explicit currency
     * token, sentence punctuation (`Paid 100.00 SAR.` / `SAR, thank you` / `USD5.25.`) closes
     * the amount and must not fail the parse; a bare number keeps the strict rule.
     */
    private fun continuesAmount(next: Char, after: Char?, hasCurrencyToken: Boolean): Boolean {
        if (next.isLetterOrDigit() || next == '_') return true
        if (next !in ".,") return false
        return if (hasCurrencyToken) after?.isDigit() == true else true
    }
}