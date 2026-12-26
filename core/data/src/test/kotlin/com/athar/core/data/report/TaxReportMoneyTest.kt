package com.athar.core.data.report

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal

/** Tax-PDF money copy: ISO code first, then the isolated figure; Arabic pinned to Latin digits. */
class TaxReportMoneyTest {

    @Test
    fun `arabic report renders latin digits with dot and comma separators and the code first`() {
        val expected = "SAR\u00A0\u20661,234.50\u2069"
        assertThat(taxReportMoney(BigDecimal("1234.5"), "SAR", "ar")).isEqualTo(expected)
        assertThat(taxReportMoney(BigDecimal("1234.5"), "SAR", "ar-SA")).isEqualTo(expected)
    }

    @Test
    fun `english report keeps two decimals and the sign inside the isolate`() {
        assertThat(taxReportMoney(BigDecimal("-1234.567"), "SAR", "en")).isEqualTo("SAR\u00A0\u2066-1,234.57\u2069")
        assertThat(taxReportMoney(BigDecimal("100000001.01"), "USD", "en-US")).isEqualTo("USD\u00A0\u2066100,000,001.01\u2069")
    }
}
