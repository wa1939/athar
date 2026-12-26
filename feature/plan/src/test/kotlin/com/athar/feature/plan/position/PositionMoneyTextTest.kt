package com.athar.feature.plan.position

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.util.Locale

/** The position fallback (amount Money.of rejects) keeps the app-wide code-first convention. */
class PositionMoneyTextTest {

    @Test
    fun `fallback puts the code before the isolated latin figure`() {
        assertThat(positionMoneyFallback(BigDecimal("1234.5000"), "SAR", Locale.forLanguageTag("ar-SA")))
            .isEqualTo("SAR\u00A0\u20661,234.5\u2069")
        assertThat(positionMoneyFallback(BigDecimal("-7.125"), "KWD", Locale.US))
            .isEqualTo("KWD\u00A0\u2066-7.125\u2069")
    }
}
