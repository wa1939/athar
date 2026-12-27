package com.athar.ingestion.smsparser

import com.athar.ingestion.smsparser.universal.UniversalAmountTemplate
import com.google.common.truth.Truth.assertThat
import java.math.BigDecimal
import kotlinx.datetime.Instant
import org.junit.jupiter.api.Test

/**
 * Sentence punctuation after a complete currency token must not fail the parse
 * (#194 review): `Purchase 100.00 SAR.` used to be rejected like a malformed number.
 */
class SmsMoneyPunctuationTest {
    private val received = Instant.parse("2026-12-27T12:00:00Z")
    private val universal = UniversalAmountTemplate()

    @Test fun unlabelledSentenceDotAfterCurrencySuffixStillParses() {
        money(parse("Purchase 100.00 SAR."), "100.00", "SAR")
    }

    @Test fun unlabelledCommaAfterCurrencySuffixStillParses() {
        money(parse("Purchase 100.00 SAR, thank you."), "100.00", "SAR")
    }

    @Test fun labelledSentenceDotAfterCurrencySuffixStillParses() {
        money(parse("Card:9999\nAmount:100.00 SAR."), "100.00", "SAR")
    }

    @Test fun labelledSentenceDotAfterLeadingCurrencyStillParses() {
        money(parse("Card:9999\nAmount:USD5.25."), "5.25", "USD")
    }

    @Test fun arabicRiyalSuffixBeforeSentenceDotStillParses() {
        money(parse("بطاقة:9999\nشراء بمبلغ 100.00 ر.س."), "100.00", "SAR")
    }

    @Test fun digitsAfterPunctuationStayMalformed() {
        fails("Card:9999\nAmount:SAR100.00.50")
        fails("Purchase 100.00 SAR.50")
    }

    @Test fun bareNumberKeepsTheStrictRule() {
        fails("Card:9999\nAmount:100.00.50")
    }

    @Test fun letterGluedToNumberStillFails() {
        fails("Purchase 100.00X SAR")
    }

    private fun parse(body: String) = success(universal.tryParse(body, received))
    private fun success(result: ParseResult): ParseResult.Success {
        assertThat(result).isInstanceOf(ParseResult.Success::class.java)
        return result as ParseResult.Success
    }
    private fun fails(body: String) {
        assertThat(universal.tryParse(body, received)).isInstanceOf(ParseResult.Failed::class.java)
    }
    private fun money(result: ParseResult.Success, amount: String, currency: String) {
        assertThat(result.amount.amount.compareTo(BigDecimal(amount))).isEqualTo(0)
        assertThat(result.amount.currency).isEqualTo(currency)
    }
}
