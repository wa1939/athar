package com.athar.core.designsystem.display

import java.util.Locale

/**
 * Numeral policy — **Latin digits everywhere (0-9), in every language** (product decision,
 * 2026-12-25). Earlier builds transliterated captions to Arabic-Indic (WM077); that is
 * reversed. Arabic keeps its own percent sign (٪) and currency symbols; only digit shapes
 * and the decimal/grouping separators are pinned to Latin so a number reads the same on a
 * JVM (CLDR gives `ar` the `arab` numbering system) and on device (ICU ignores it).
 */
object AtharNumerals {

    private const val ARABIC_INDIC = "\u0660\u0661\u0662\u0663\u0664\u0665\u0666\u0667\u0668\u0669"
    private const val EASTERN_ARABIC = "\u06F0\u06F1\u06F2\u06F3\u06F4\u06F5\u06F6\u06F7\u06F8\u06F9"

    /** Kept for its 12 call sites: the label already carries Latin digits, so it is returned as-is. */
    fun localize(label: String, locale: Locale): String = label

    /**
     * Deterministic Latin shaping of formatter *output*: Arabic-Indic / Eastern-Arabic digits → 0-9,
     * `٫`/`٬` → `.`/`,`, and bidi control marks removed. Every other glyph — the Arabic percent
     * sign ٪, currency symbols, words — is kept, so a locale keeps its voice while numbers stay Latin.
     */
    fun toLatinDigits(label: String): String = buildString {
        for (c in label) {
            when {
                c in ARABIC_INDIC -> append('0' + ARABIC_INDIC.indexOf(c))
                c in EASTERN_ARABIC -> append('0' + EASTERN_ARABIC.indexOf(c))
                c == '\u066B' -> append('.')   // ٫ Arabic decimal separator
                c == '\u066C' -> append(',')   // ٬ Arabic thousands separator
                c == '\u200E' || c == '\u200F' || c == '\u061C' || // LRM · RLM · Arabic letter mark
                    c == '\u2066' || c == '\u2067' || c == '\u2068' || c == '\u2069' -> Unit // LRI · RLI · FSI · PDI
                else -> append(c)
            }
        }
    }

    /**
     * The locale to hand to `NumberFormat` so Arabic output uses Latin digits and `.`/`,`
     * separators deterministically on every platform: `ar[-region]-u-nu-latn`.
     * Non-Arabic locales are returned untouched.
     */
    fun latinDigitsLocale(locale: Locale): Locale {
        if (locale.language != "ar") return locale
        val region = locale.country.takeIf { it.isNotEmpty() }?.let { "-$it" } ?: ""
        return Locale.forLanguageTag("ar$region-u-nu-latn")
    }

    /**
     * The percent sign, chosen by language only: Arabic renders ٪, every other language %.
     * Never read it back from `DecimalFormatSymbols` — under the `latn` pin the JDK hands
     * `ar-u-nu-latn` a Latin `%` but `ar-SA-u-nu-latn` the Arabic ٪, so the tag's region would
     * silently decide the glyph.
     */
    fun percentSign(locale: Locale): String = if (locale.language == "ar") "\u066A" else "%"
}
