package com.athar.recurring

import com.athar.core.common.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.util.Locale

/** Notification money copy follows the app-wide convention: code first, then the isolated figure. */
class BillReminderMoneyTest {

    @Test
    fun `arabic tag puts the code before an isolated latin figure with latin separators`() {
        val expected = "ر.س\u00A0\u20661,234.5\u2069"
        assertThat(notificationMoney(Money.of("1234.50", "SAR"), Locale.forLanguageTag("ar-SA"))).isEqualTo(expected)
        assertThat(notificationMoney(Money.of("1234.50", "SAR"), Locale.forLanguageTag("ar-SA-u-nu-latn"))).isEqualTo(expected)
    }

    @Test
    fun `negative amounts keep their sign inside the isolate`() {
        assertThat(notificationMoney(Money.of("-200.00", "SAR"), Locale.US)).isEqualTo("ر.س\u00A0\u2066-200\u2069")
    }

    @Test
    fun `amounts keep the two-decimal half-up display rounding of the previous copy`() {
        assertThat(notificationMoney(Money.of("0.125", "KWD"), Locale.US)).isEqualTo("د.ك\u00A0\u20660.13\u2069")
        assertThat(notificationMoney(Money.of("100000001.01", "USD"), Locale.US)).isEqualTo("$\u00A0\u2066100,000,001.01\u2069")
        assertThat(notificationMoney(Money.of("200.00", "SAR"), Locale.US)).isEqualTo("ر.س\u00A0\u2066200\u2069")
    }
}
