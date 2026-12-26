package com.athar.core.designsystem.display

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.util.Locale

/** Numeral policy: Latin digits (0-9) in every language, including Arabic. */
class AtharNumeralsTest {

    @Test
    fun `arabic locale keeps latin digits and separators untouched`() {
        assertThat(AtharNumerals.localize("2026/10", Locale.forLanguageTag("ar-SA")))
            .isEqualTo("2026/10")
        assertThat(AtharNumerals.localize("1448/04", Locale.forLanguageTag("ar")))
            .isEqualTo("1448/04")
        assertThat(AtharNumerals.localize("44.3", Locale.forLanguageTag("ar-SA")))
            .isEqualTo("44.3")
        assertThat(AtharNumerals.localize("1,239,788", Locale.forLanguageTag("ar-SA")))
            .isEqualTo("1,239,788")
        assertThat(AtharNumerals.localize("-18", Locale.forLanguageTag("ar-SA")))
            .isEqualTo("-18")
    }

    @Test
    fun `non-arabic locales are untouched`() {
        assertThat(AtharNumerals.localize("2026/10", Locale.US)).isEqualTo("2026/10")
        assertThat(AtharNumerals.localize("44.3", Locale.ENGLISH)).isEqualTo("44.3")
    }

    @Test
    fun `arabic locales are pinned to the latn numbering system for NumberFormat`() {
        val pinned = AtharNumerals.latinDigitsLocale(Locale.forLanguageTag("ar-SA"))
        assertThat(pinned.toLanguageTag()).isEqualTo("ar-SA-u-nu-latn")
        assertThat(AtharNumerals.latinDigitsLocale(Locale.forLanguageTag("ar")).toLanguageTag()).isEqualTo("ar-u-nu-latn")
        assertThat(AtharNumerals.latinDigitsLocale(Locale.US)).isSameInstanceAs(Locale.US)
    }
}
