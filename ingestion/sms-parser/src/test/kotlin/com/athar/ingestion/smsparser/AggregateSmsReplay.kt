package com.athar.ingestion.smsparser

import com.athar.core.domain.model.IngestSource
import com.athar.core.domain.model.RawIngestEvent
import com.athar.core.domain.model.financial.PostingState
import com.athar.ingestion.smsparser.user.HybridSmsParser
import java.util.Base64
import kotlinx.datetime.Instant

/** Local JVM only. Stdin: epochMillis TAB base64(sender UTF-8) TAB base64(body UTF-8).
 * Never emit source fields, exception details, amounts, merchant names or identifiers.
 */
object AggregateSmsReplay {
    @JvmStatic fun main(args: Array<String>) {
        val parser = HybridSmsParser(BuiltInSmsTemplateRegistry.templates())
        val counts = sortedMapOf<String, Int>()
        fun decode(field: String) = Base64.getDecoder().decode(field).toString(Charsets.UTF_8)
        System.`in`.bufferedReader().forEachLine { line ->
            val key = try {
                val (millis, sender, text) = line.split('\t', limit = 3)
                val body = decode(text)
                val event = RawIngestEvent("local", IngestSource.SMS, decode(sender), body,
                    Instant.fromEpochMilliseconds(millis.toLong()), "local")
                when (val row = parser.parse(event)) {
                    ParseResult.Ignored -> "ignored"
                    is ParseResult.Failed -> "failed"
                    is ParseResult.Success -> if (row.posting.state == PostingState.DECLINED &&
                        DeclinedAttemptNotice055.matches(body)
                    ) "ignored-decline" else "${row.type} ${row.posting.state}"
                }
            } catch (_: Exception) {
                "error"
            }
            counts[key] = (counts[key] ?: 0) + 1
        }
        counts.forEach { (key, count) -> println("$key: $count") }
    }
}
