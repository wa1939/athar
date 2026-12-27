package com.athar.ingestion.smsparser

/** Administrative numbers must not enter the generic amount fallback as money. */
internal object PaymentServiceNotices {
    private val future = Regex("""\bwill\s+be\s+(?:debited|charged|credited|transferred)\b""", RegexOption.IGNORE_CASE)
    private val options = setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE)
    private val statementHeader = Regex("""^\s*Credit\s+Card\s*:[^\r\n]*\bStatement\b[^\r\n]*""", RegexOption.IGNORE_CASE)
    private val totalDue = Regex("""^\s*Total\s+amount\s+due\s*:""", options)
    private val minimumDue = Regex("""^\s*Minimum\s+amount\s+due\s*:""", options)
    private val dueDate = Regex("""^\s*Due\s+date\s*:""", options)
    private val receipt = Regex("""^\s*(?:Online\s+Purchases?|PoS(?:\s+International)?\s+purchase|Payment\s+(?:of|received)|Credit\s+Card\s+Payment)\b""", options)
    private val codeHeader = Regex("""^\s*(?:Please\b[^\r\n]{0,80}\bcode|One[\s-]+time[\s-]+password\s+code)\s*:\s*\d{3,8}\b""", RegexOption.IGNORE_CASE)
    private val oneTimePassword = Regex("""\bone[\s-]+time[\s-]+password\b""", RegexOption.IGNORE_CASE)

    private val administration = Regex(
        """\b(?:request\s*(?:id|no\.?|number|#)|card\s+activation|activate\s+your\s+card)\b|""" +
            """\bcard\b[^\r\n]{0,48}\b(?:activated|now\s+active)\b|""" +
            """(?:تفعيل|تنشيط)\s+(?:ال)?بطاق(?:ة|تك)|رقم\s+(?:ال)?طلب|طلبك(?:م)?\s+(?:رقم|برقم)|تم\s+(?:استلام|تسجيل)\s+طلبك""",
        options,
    )
    private val reminder = Regex(
        """\b(?:reminder|upcoming\s+payment|due\s+date|(?:amount|payment|bill|install?ments?)\s+(?:is\s+)?(?:over)?due)\b(?!\s+to\b)|""" +
            """\b(?:install?ment|payment|bill)\b[^\r\n]{0,48}\b(?:over)?due\b(?!\s+to\b)|تذكير|نذكرك|موعد\s+(?:السداد|استحقاق)|تاريخ\s+الاستحقاق|""" +
            """(?:الدفعة|القسط|المبلغ)\s+(?:ال)?مستحق|سيتم\s+(?:خصم|سداد)\s+(?:مبلغ\s+)?(?:ال)?قسط""",
        options,
    )
    // A receipt may include the request ID or a reminder in its footer.
    private val movement = Regex(
        """^\s*(?:credit\s+card\s+purchase|paid|refund|transfer|حوالة|استرداد)|""" +
            """\b(?:debited|credited|purchased|transferred|refunded)\b|(?<!\p{L})تمت?\s+(?:خصم|دفع|شراء|سداد|تحويل|إيداع)""",
        options,
    )

    fun matches(body: String): Boolean {
        val normalized = Normalize.digits(body)
        if ((administration.containsMatchIn(normalized) || reminder.containsMatchIn(normalized)) &&
            !movement.containsMatchIn(future.replace(normalized, " ")) &&
            BankPostedLanguage.evidence(normalized).support != com.athar.core.domain.model.financial.PostingSupport.EXPLICIT_POSTED
        ) return true
        if (codeHeader.containsMatchIn(body) && oneTimePassword.containsMatchIn(body)) return true
        return statementHeader.containsMatchIn(body) && totalDue.containsMatchIn(body) &&
            minimumDue.containsMatchIn(body) && dueDate.containsMatchIn(body) &&
            !receipt.containsMatchIn(body)
    }
}
