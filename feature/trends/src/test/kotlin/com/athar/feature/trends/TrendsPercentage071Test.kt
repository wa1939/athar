package com.athar.feature.trends

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.util.Locale
import java.util.Locale.US

class TrendsPercentage071Test {

    @Test
    fun `english number keeps one decimal and no percent sign`() {
        assertThat(TrendsPercentage071.number(44.3, US)).isEqualTo("44.3")
        assertThat(TrendsPercentage071.number(55.7, US)).isEqualTo("55.7")
    }

    @Test
    fun `values are already percentages and are never re-scaled`() {
        // 44.3 must never become 4,430% — the input is divided only because the
        // JDK percent instance multiplies by 100.
        assertThat(TrendsPercentage071.token(44.3, US, fractionDigits = 1)).isEqualTo("44.3%")
        assertThat(TrendsPercentage071.number(0.0, US)).isEqualTo("0")
    }

    @Test
    fun `large tokens group thousands in the locale`() {
        assertThat(TrendsPercentage071.magnitudeToken(215240017.0, US)).isEqualTo("215,240,017%")
        assertThat(TrendsPercentage071.token(-9999855.8, US, fractionDigits = 1)).isEqualTo("-9,999,855.8%")
    }

    @Test
    fun `signed token keeps an explicit plus for positive deltas`() {
        assertThat(TrendsPercentage071.token(25.0, US, alwaysSigned = true)).isEqualTo("+25%")
        assertThat(TrendsPercentage071.token(-25.0, US, alwaysSigned = true)).isEqualTo("-25%")
    }

    @Test
    fun `arabic locale uses latin digits and keeps the arabic percent sign`() {
        for (arabic in listOf(Locale.forLanguageTag("ar-u-nu-latn"), Locale.forLanguageTag("ar-SA-u-nu-latn"))) {
            val number = TrendsPercentage071.number(44.3, arabic)
            val token = TrendsPercentage071.token(1099.0, arabic)
            assertThat(number).isNotNull()
            assertThat(token).isNotNull()
            // Numeral policy: Latin digits everywhere — no Arabic-Indic digit may appear.
            val arabicIndic = "٠١٢٣٤٥٦٧٨٩"
            assertThat(number!!.none { it in arabicIndic }).isTrue()
            assertThat(token!!.none { it in arabicIndic }).isTrue()
            assertThat(number).isEqualTo("44.3")
            // The sign is chosen by language (Arabic ٪): the JDK gives `ar-u-nu-latn` a Latin `%`
            // but `ar-SA-u-nu-latn` the Arabic ٪ — the tag's region must never decide this.
            assertThat(token).isEqualTo("1,099٪")
        }
    }

    @Test
    fun `signed arabic token keeps its plus and the arabic percent sign`() {
        assertThat(TrendsPercentage071.token(25.0, Locale.forLanguageTag("ar-SA-u-nu-latn"), alwaysSigned = true))
            .isEqualTo("+25٪")
        assertThat(TrendsPercentage071.magnitudeToken(215240017.0, Locale.forLanguageTag("ar-u-nu-latn")))
            .isEqualTo("215,240,017٪")
    }

    @Test
    fun `nonfinite inputs return null so callers withhold meaningless ratios`() {
        assertThat(TrendsPercentage071.number(Double.NaN, US)).isNull()
        assertThat(TrendsPercentage071.number(Double.POSITIVE_INFINITY, US)).isNull()
        assertThat(TrendsPercentage071.token(Double.NEGATIVE_INFINITY, US)).isNull()
        assertThat(TrendsPercentage071.magnitudeToken(Double.NaN, US)).isNull()
    }
}
