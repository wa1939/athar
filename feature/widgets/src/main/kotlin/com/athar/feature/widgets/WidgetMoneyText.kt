package com.athar.feature.widgets

import com.athar.core.common.money.Money
import com.athar.core.designsystem.display.MoneyTextFormat
import java.util.Locale

/**
 * Widget money copy — the app-wide convention: ISO code first, then the LTR-isolated figure
 * ([MoneyTextFormat.number]: Latin digits, locale grouping). Widgets show the ISO code rather
 * than the symbol because it is readable with the launcher system font; never slice the symbol
 * off `format()` — that silently dropped the number when the code moved in front of the figure.
 */
internal fun widgetMoneyText(money: Money, localeTag: String): String {
    val locale = if (localeTag.isBlank()) Locale.getDefault() else Locale.forLanguageTag(localeTag)
    return money.currency + "\u00A0" + MoneyTextFormat.number(money.amount, locale)
}
