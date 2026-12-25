package com.athar.feature.widgets

import com.athar.core.common.money.Money
import com.athar.core.designsystem.display.MoneyTextFormat
import java.util.Locale

/** Exact shared number formatting; ISO suffix is readable with the launcher system font. */
internal fun widgetMoneyText(money: Money, localeTag: String): String {
    val locale = if (localeTag.isBlank()) Locale.getDefault() else Locale.forLanguageTag(localeTag)
    // Widgets show the ISO code, not the symbol: isolated figure + code. Never slice the symbol off
    // `format()` — that silently dropped the number when the code moved in front of the figure.
    return MoneyTextFormat.number(money.amount, locale) + "\u00A0" + money.currency
}
