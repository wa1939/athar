package com.athar.ingestion.smsparser

import com.athar.core.common.money.Money
import com.athar.core.domain.model.IngestSource
import com.athar.core.domain.model.RawIngestEvent
import com.athar.core.domain.model.TxType
import com.athar.core.domain.model.UserTemplate
import com.athar.core.domain.model.financial.PostingState
import com.athar.ingestion.smsparser.user.HybridSmsParser
import com.google.common.truth.Truth.assertThat
import kotlinx.datetime.Instant
import org.junit.jupiter.api.Test

class SmsSafetyTest {
    private val now = Instant.parse("2026-10-25T12:00:00Z")
    private val templates = BuiltInSmsTemplateRegistry.templates()
    private val builtIn = TemplateBasedSmsParser(templates)
    private val hybrid = HybridSmsParser(templates).apply {
        updateUserTemplates(listOf(UserTemplate(
            id = "qa", displayName = "QA", sender = "SNB", txType = TxType.EXPENSE,
            amountAnchorBefore = "Amount:", amountAnchorAfter = null,
            merchantAnchorBefore = "At:", merchantAnchorAfter = null,
            counterpartyAnchorBefore = null, counterpartyAnchorAfter = null,
            sampleBody = "", createdAt = now,
        )))
    }

    private fun event(body: String, sender: String = "SNB") =
        RawIngestEvent("qa", IngestSource.SMS, sender, body, now, "qa")

    @Test fun administrativeNoticesDoNotReachAmountTemplates() {
        for (header in listOf(
            "Payment reminder: your installment is due tomorrow", "Minimum payment due: SAR 25",
            "تذكير بسداد مبلغ القسط", "نذكركم بموعد استحقاق الدفعة", "سيتم خصم القسط غدا",
            "Your card ending 4444 has been activated", "تم تفعيل بطاقتك المنتهية بـ ٤٤٤٤",
            "Request ID: 77777 has been approved", "تم استلام طلبك رقم ٧٧٧٧٧", "رقم الطلب: ٧٧٧٧٧",
            "Status: Declined\nTransaction: Purchase",
        )) {
            for (parser in listOf(builtIn, hybrid)) {
                assertThat(parser.parse(event("$header\nAmount: 25 SAR"))).isEqualTo(ParseResult.Ignored)
            }
        }
        assertThat(builtIn.parse(event("Request ID: 77777", "BSF"))).isEqualTo(ParseResult.Ignored)
    }

    @Test fun refusalIsIgnoredEitherDirectlyOrByTheIngestionGate() {
        for (header in listOf(
            "تم رفض عملية الشراء", "تعذر تنفيذ عملية الشراء", "لم يتم خصم المبلغ", "رفض الشراء لعدم كفاية الرصيد",
            "Purchase declined", "Transaction rejected", "Declined transaction", "Card payment denied",
            "Payment could not be processed", "Notification: Declined due to insufficient funds\nTransaction: Purchase",
        )) {
            val sms = event("$header\nAmount: 25 SAR")
            for (parser in listOf(builtIn, hybrid)) {
                val result = parser.parse(sms)
                if (result == ParseResult.Ignored) continue
                assertThat((result as ParseResult.Success).posting.state).isEqualTo(PostingState.DECLINED)
                assertThat(DeclinedAttemptNotice055.matches(sms.body)).isTrue()
            }
        }
        assertThat(DeclinedAttemptNotice055.matches("Purchase declined; fee of SAR 1 debited")).isFalse()
    }

    @Test fun genuinePurchaseSurvivesRequestReferenceAndRetainsCurrency() {
        val sms = event("Credit card purchase\nAmount: 25.40 USD\nAt: QA Shop\nRequest ID: 7777")
        for (parser in listOf(builtIn, hybrid)) {
            val result = parser.parse(sms) as ParseResult.Success
            assertThat(result.amount).isEqualTo(Money.of("25.40", "USD"))
            assertThat(result.type).isEqualTo(TxType.EXPENSE)
            assertThat(result.posting.state).isEqualTo(PostingState.POSTED)
            if (parser === hybrid) assertThat(result.templateId).isEqualTo("user:qa")
        }
    }

    @Test fun returnedPurchasesAreNotFreshExpenses() {
        for (header in listOf("Purchase reversal", "Reverse Transaction", "Purchase refunded", "تم استرجاع مبلغ الشراء", "عكس عملية شراء", "إلغاء عملية شراء")) {
            val sms = event("$header\nAmount: 25.40 EUR\nAt: QA Shop")
            for (parser in listOf(builtIn, hybrid)) {
                val result = parser.parse(sms) as ParseResult.Success
                assertThat(result.type).isEqualTo(TxType.INCOME)
                assertThat(result.posting.state).isEqualTo(PostingState.RELEASED)
                assertThat(result.amount).isEqualTo(Money.of("25.40", "EUR"))
            }
        }
    }

    @Test fun installmentUsesItsValueNeverItsContractNumberOrBalance() {
        for (sender in listOf("BSF", "AlRajhiBank", "SNB")) {
            val sms = event("تم خصم قسط التمويل رقم ٩٨٧٦٥٤\nمبلغ القسط: ١٬٢٣٤٫٥٠ ريال\nالرصيد: ٩٠٠٠ ريال", sender)
            val result = builtIn.parse(sms) as ParseResult.Success
            assertThat(result.amount).isEqualTo(Money.of("1234.50"))
            assertThat(result.type).isEqualTo(TxType.EXPENSE)
            assertThat(builtIn.parse(event("تم سداد القسط رقم ٩٨٧٦٥٤", sender))).isNotInstanceOf(ParseResult.Success::class.java)
        }
    }

    @Test fun foreignRefundAndReversalKeepTheirOwnCurrency() {
        for (header in listOf("Reverse Transaction", "Refund")) {
            val result = builtIn.parse(event("$header\nAmount: 18.20 USD\nAt: QA Shop", "AlRajhiBank")) as ParseResult.Success
            assertThat(result.amount).isEqualTo(Money.of("18.20", "USD"))
            assertThat(result.type).isEqualTo(TxType.INCOME)
        }
    }

    @Test fun inlineInstalmentAndMerchantNamedInstalmentStayDistinct() {
        val debit = builtIn.parse(event("تم سداد قسط رقم ٤٤٤٤ بقيمة ٣٢٫٥٠ ر.س", "BSF")) as ParseResult.Success
        assertThat(debit.amount).isEqualTo(Money.of("32.50"))
        val purchase = builtIn.parse(event("Purchase USD 25.40 at قسط", "BSF")) as ParseResult.Success
        assertThat(purchase.amount).isEqualTo(Money.of("25.40", "USD"))
        val instalment = builtIn.parse(event("خصم قسط\nالمرجع: ٧٧٧٧\nالقسط: ٣٢٫٥٠ ر.س", "BSF")) as ParseResult.Success
        assertThat(instalment.amount).isEqualTo(Money.of("32.50"))
    }

    @Test fun customSenderAnchorsDoNotBypassSafetyChecks() {
        val custom = HybridSmsParser(templates)
        custom.updateUserTemplates(listOf(hybrid.userTemplates.value.single().copy(sender = "QA")))
        assertThat(custom.parse(event("Card activation\nAmount: 22 SAR", "QA"))).isEqualTo(ParseResult.Ignored)
        assertThat(custom.parse(event("Payment reminder\nAmount: 22 SAR", "QA"))).isEqualTo(ParseResult.Ignored)
        assertThat(custom.parse(event("Purchase\nAmount: 22 SAR", "QA"))).isInstanceOf(ParseResult.Success::class.java)
    }

    @Test fun reminderAndDeclineHeadersAreNotFinancial() {
        for (header in listOf("Payment of SAR 22 is due today", "نود تذكيرك بسداد الدفعة", "Your payment is overdue", "تم تنشيط البطاقة")) {
            assertThat(hybrid.parse(event("$header\nAmount: 22 SAR"))).isEqualTo(ParseResult.Ignored)
        }
        for (body in listOf("تم رفض العملية\nشراء\nالمبلغ: 25 SAR", "Payment declined\nOnline Purchase\nAmount: 25 SAR")) {
            assertThat(DeclinedAttemptNotice055.matches(body)).isTrue()
        }
    }

    @Test fun reminderWithFutureDebitIsNotAPostedReceipt() {
        assertThat(builtIn.parse(event("Reminder: SAR 50 will be debited tomorrow"))).isEqualTo(ParseResult.Ignored)
        assertThat(builtIn.parse(event("تذكير: سيتم خصم ٥٠ ريال من الحساب"))).isEqualTo(ParseResult.Ignored)
        assertThat(builtIn.parse(event("Purchase of USD 25.40 at QA Shop. Reminder: check your statement")))
            .isInstanceOf(ParseResult.Success::class.java)
    }

    @Test fun cardAndRequestNumbersDoNotReplaceAnInlinePurchaseAmount() {
        val result = builtIn.parse(event("Card 7777: Purchase of USD 25.40 at QA Shop", "BSF")) as ParseResult.Success
        assertThat(result.amount).isEqualTo(Money.of("25.40", "USD"))
    }

    @Test fun standaloneRefusalHeadersExcludeSeparatelyDebitedFees() {
        for (header in listOf("Declined due to insufficient funds", "Insufficient balance", "الرصيد غير كاف", "عملية غير ناجحة", "رصيد غير كافي")) {
            val body = "$header\nAmount: 25 SAR"
            assertThat(hybrid.parse(event(body))).isEqualTo(ParseResult.Ignored)
            assertThat(hybrid.parse(event("$body\nFee of SAR 1 debited"))).isInstanceOf(ParseResult.Success::class.java)
        }
    }

    @Test fun unlabelledInstallmentRequiresDenominationAndNeverUsesBalance() {
        val result = builtIn.parse(event("تم سداد القسط رقم ٧٧٧٧ بمقدار ٥٥٫٢٥ ريال", "BSF")) as ParseResult.Success
        assertThat(result.amount).isEqualTo(Money.of("55.25"))
        assertThat(builtIn.parse(event("تم سداد القسط رقم ٧٧٧٧\nالرصيد: ٥٥٫٢٥ ريال", "BSF")))
            .isNotInstanceOf(ParseResult.Success::class.java)
    }
}
