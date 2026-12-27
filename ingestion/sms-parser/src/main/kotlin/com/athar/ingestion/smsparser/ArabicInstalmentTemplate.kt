package com.athar.ingestion.smsparser

import com.athar.core.domain.model.TxType
import kotlinx.datetime.Instant

/** A contract, reference or instalment number must not fall through as a bare amount. */
internal class ArabicInstalmentTemplate : BankTemplate {
    override val id = "arabic-instalment"
    override val senderMatcher = SenderMatcher.AnyOf(KnownBankSenders.builtIn)
    private val instalment = Regex(
        """(?:^\s*(?:ال)?قسط|(?:خصم|سداد|تسديد|دفع|مبلغ|قيمة)\s+(?:ال)?قسط)(?:ك|كم)?\b""",
        RegexOption.MULTILINE,
    )
    private val label = Regex(
        """(?:ب?(?:ال)?(?:مبلغ|قيمة|مقدار)(?:\s+(?:ال)?قسط)?|(?:ال)?قسط\s*(?=[:：])|Amount)\s*[:：]?\s*""",
        RegexOption.IGNORE_CASE,
    )

    override fun tryParse(body: String, receivedAt: Instant): ParseResult {
        if (!instalment.containsMatchIn(body)) return ParseResult.Failed("not an instalment", listOf(id))
        val normalized = Normalize.digits(body)
        val money = label.findAll(normalized).mapNotNull { SmsMoney.literalAt(normalized, it.range.last + 1) }
            .singleOrNull() ?: return ParseResult.Ignored
        return ParseResult.Success(
            type = TxType.EXPENSE, amount = money, merchant = "Loan Instalment", counterparty = null,
            balanceAfter = null, occurredAt = receivedAt, confidence = 0.55f, templateId = id,
        )
    }
}