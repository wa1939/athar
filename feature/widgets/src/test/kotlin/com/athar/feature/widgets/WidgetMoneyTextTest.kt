package com.athar.feature.widgets

import com.athar.core.common.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

/**
 * Widget money copy follows the app-wide convention: ISO code first, then the LTR-isolated
 * figure with Latin digits — for the Arabic locale tag the widgets receive, negative amounts too.
 */
class WidgetMoneyTextTest {

    @Test
    fun `arabic locale tag puts the code before an isolated negative latin figure`() {
        assertThat(widgetMoneyText(Money.ofMinor(-12_345, "SAR"), "ar-SA"))
            .isEqualTo("SAR\u00A0\u2066-123.45\u2069")
        assertThat(widgetMoneyText(Money.ofMinor(-12_345, "SAR"), "ar-u-nu-latn"))
            .isEqualTo("SAR\u00A0\u2066-123.45\u2069")
    }

    @Test
    fun `english keeps the same order with exact grouping and no float quantization`() {
        assertThat(widgetMoneyText(Money.of("100000001.01", "SAR"), "en-US"))
            .isEqualTo("SAR\u00A0\u2066100,000,001.01\u2069")
    }

    @Test
    fun `three decimal money keeps its precision and unknown codes stay literal`() {
        assertThat(widgetMoneyText(Money.of("12.500", "KWD"), "ar")).isEqualTo("KWD\u00A0\u206612.5\u2069")
        assertThat(widgetMoneyText(Money.of("7", "XYZ"), "en")).isEqualTo("XYZ\u00A0\u20667\u2069")
    }
}
