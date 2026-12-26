package com.athar.ui

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.util.Locale

/** Pure locale resolution behind LocaleHelper.wrap (the Android plumbing is not JVM-testable). */
class LocaleHelperTest {

    @Test
    fun `system arabic is pinned to latin digits keeping its region and still drives rtl layout`() {
        val resolved = resolveAppLocale("", Locale.forLanguageTag("ar-SA"))
        assertThat(resolved).isNotNull()
        assertThat(resolved!!.locale.toLanguageTag()).isEqualTo("ar-SA-u-nu-latn")
        // setLayoutDirection(resolved) reads the language: Arabic → RTL.
        assertThat(resolved.layoutLocale).isEqualTo(Locale.forLanguageTag("ar-SA"))
    }

    @Test
    fun `explicit english resolves to latin en and drives ltr layout`() {
        val resolved = resolveAppLocale("en", Locale.forLanguageTag("ar-SA"))
        assertThat(resolved).isNotNull()
        assertThat(resolved!!.locale).isEqualTo(Locale.ENGLISH)
        assertThat(resolved.layoutLocale).isEqualTo(Locale.ENGLISH)
    }

    @Test
    fun `explicit arabic is pinned regardless of the system locale`() {
        assertThat(resolveAppLocale("ar", Locale.US)!!.locale.toLanguageTag()).isEqualTo("ar-u-nu-latn")
        assertThat(resolveAppLocale("ar-EG", Locale.US)!!.locale.toLanguageTag()).isEqualTo("ar-EG-u-nu-latn")
    }

    @Test
    fun `a non-arabic system locale with no choice leaves the base context alone`() {
        assertThat(resolveAppLocale("", Locale.US)).isNull()
    }
}
