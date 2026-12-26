package com.athar.core.designsystem.display

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/** Exact presentation only: no FX, fixed two-decimal rounding, or floating-point amounts. */
object MoneyTextFormat {
    /**
     * Currency code first, then the LTR-isolated figure — the Aurum convention
     * (`ر.س 4,280` in Arabic, `SAR 4,280` in English). Digits are Latin in every language.
     */
    fun format(amount: BigDecimal, currency: String, locale: Locale): String =
        CurrencyCatalog.symbolOf(currency) + "\u00A0" + number(amount, locale)

    /** Just the LTR-isolated figure (sign inside the isolate, Latin digits) — for callers that append their own code. */
    fun number(amount: BigDecimal, locale: Locale): String {
        // Latin digits in every language (AtharNumerals policy); Arabic percent/currency glyphs stay.
        val formatter = NumberFormat.getNumberInstance(AtharNumerals.latinDigitsLocale(locale)).apply {
            maximumFractionDigits = amount.stripTrailingZeros().scale().coerceAtLeast(0)
            minimumFractionDigits = 0
            isGroupingUsed = true
        }
        val sign = if (amount.signum() < 0) "-" else ""
        return "\u2066$sign${formatter.format(amount.abs())}\u2069"
    }
}
