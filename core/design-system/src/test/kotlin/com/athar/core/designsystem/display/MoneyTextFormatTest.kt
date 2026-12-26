package com.athar.core.designsystem.display

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

/**
 * Numeral policy at the money-formatter boundary, for the pinned tags the app actually hands
 * out ([AtharNumerals.latinDigitsLocale]): Latin digits, `.`/`,` separators, and a percent sign
 * chosen by language — identical whether or not the tag carries a region.
 */
class MoneyTextFormatTest {
    private val arLatn = Locale.forLanguageTag("ar-u-nu-latn")
    private val arSaLatn = Locale.forLanguageTag("ar-SA-u-nu-latn")

    @Test
    fun `pinned arabic tags render the symbol first then an isolated latin figure with dot and comma`() {
        val expected = "ر.س\u00A0\u2066-1,234.5\u2069"
        assertThat(MoneyTextFormat.format(BigDecimal("-1234.50"), "SAR", arLatn)).isEqualTo(expected)
        assertThat(MoneyTextFormat.format(BigDecimal("-1234.50"), "SAR", arSaLatn)).isEqualTo(expected)
        assertThat(MoneyTextFormat.number(BigDecimal("-1234.50"), arLatn)).isEqualTo("\u2066-1,234.5\u2069")
        assertThat(MoneyTextFormat.number(BigDecimal("-1234.50"), arSaLatn)).isEqualTo("\u2066-1,234.5\u2069")
    }

    @Test
    fun `pinned arabic tags keep large cented money exact with latin grouping`() {
        assertThat(MoneyTextFormat.format(BigDecimal("100000001.01"), "USD", arSaLatn))
            .isEqualTo("$\u00A0\u2066100,000,001.01\u2069")
        assertThat(MoneyTextFormat.format(BigDecimal("100000001.01"), "USD", arLatn))
            .isEqualTo("$\u00A0\u2066100,000,001.01\u2069")
    }

    @Test
    fun `pinned tags are independent of the process default locale`() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG"))
            assertThat(MoneyTextFormat.number(BigDecimal("1234.50"), arLatn)).isEqualTo("\u20661,234.5\u2069")
            assertThat(MoneyTextFormat.number(BigDecimal("1234.50"), arSaLatn)).isEqualTo("\u20661,234.5\u2069")
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun `latinDigitsLocale gives NumberFormat latin digits and dot and comma separators for both pinned tags`() {
        for (locale in listOf(arLatn, arSaLatn)) {
            val pinned = AtharNumerals.latinDigitsLocale(locale)
            val symbols = DecimalFormatSymbols.getInstance(pinned)
            assertThat(symbols.zeroDigit).isEqualTo('0')
            assertThat(symbols.decimalSeparator).isEqualTo('.')
            assertThat(symbols.groupingSeparator).isEqualTo(',')
            assertThat(NumberFormat.getNumberInstance(pinned).format(BigDecimal("1234567.5")))
                .isEqualTo("1,234,567.5")
        }
    }

    @Test
    fun `percent sign follows the language for pinned and unpinned tags alike`() {
        for (tag in listOf("ar", "ar-u-nu-latn", "ar-SA-u-nu-latn", "ar-EG-u-nu-latn")) {
            assertThat(AtharNumerals.percentSign(Locale.forLanguageTag(tag))).isEqualTo("٪")
        }
        assertThat(AtharNumerals.percentSign(Locale.US)).isEqualTo("%")
        assertThat(AtharNumerals.percentSign(Locale.UK)).isEqualTo("%")
    }
}
