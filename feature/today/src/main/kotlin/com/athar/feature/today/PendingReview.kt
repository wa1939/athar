package com.athar.feature.today

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.athar.core.designsystem.component.*
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.domain.model.IngestSource
import com.athar.core.domain.model.Transaction
import com.athar.core.domain.model.TxType
import com.athar.core.domain.repo.SmsAuditRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal enum class ReviewHint(val filter: Int) {
    DECLINE(R.string.queue_declines), REFUND(R.string.queue_refunds),
    NOTICE(R.string.queue_notices), INSTALLMENT(R.string.queue_amounts)
}

// Advisory only. Do not reclassify or save the message in UI state.
internal fun reviewHint(body: String?): ReviewHint? {
    val text = body?.lowercase() ?: return null
    return when {
        "تم رفض" in text || "declined" in text -> ReviewHint.DECLINE
        "استرداد" in text || "refund" in text || "reverse transaction" in text -> ReviewHint.REFUND
        "تذكير سداد" in text || "تم تفعيل بطاق" in text || "طلبكم رقم" in text ||
            "payment reminder" in text -> ReviewHint.NOTICE
        "قسط تمويل" in text && "القسط:" in text -> ReviewHint.INSTALLMENT
        else -> null
    }
}

internal data class ReviewAudit(
    val hints: Map<String, ReviewHint> = emptyMap(),
    val verified: Set<String> = emptySet(),
) {
    fun allows(tx: Transaction, duplicates: Set<String>) = tx.id !in duplicates && isClean(tx)

    fun isClean(tx: Transaction): Boolean = tx.id !in hints &&
        (tx.source == IngestSource.MANUAL || tx.id in verified)
}

internal fun SmsAuditRepository.reviewAudit() = observeAll().map { entries ->
    val hints = mutableMapOf<String, ReviewHint>()
    val verified = mutableSetOf<String>()
    for (entry in entries) {
        val id = entry.parsedTransactionId ?: continue
        if (!entry.body.isNullOrBlank()) verified += id
        reviewHint(entry.body)?.let { hints[id] = it }
    }
    ReviewAudit(hints, verified)
}.flowOn(Dispatchers.Default)

@Composable
internal fun PendingReview(
    state: TodayState,
    onEvent: (TodayEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    audit: ReviewAudit?,
) {
    BackHandler(onBack = onBack)
    val theme = AtharTheme
    val hints = audit?.hints.orEmpty()
    var query by remember { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(R.string.queue_all) }
    val duplicates = remember(state.pending) { possibleDuplicates(state.pending) }
    val suggestions = remember(state.pending, state.pendingCategorySuggestions, audit) {
        state.pending.mapNotNull { tx ->
            if (audit?.allows(tx, duplicates) != true) return@mapNotNull null
            state.pendingCategorySuggestions[tx.id]?.let { tx.id to it }
        }.toMap()
    }
    var reason by rememberSaveable { mutableStateOf<ReviewHint?>(null) }
    val counts = remember(state.pending, hints) {
        state.pending.mapNotNull { hints[it.id] }.groupingBy { it }.eachCount()
    }
    val results = remember(state.pending, hints, query, filter, reason, suggestions) {
        val term = query.trim()
        val amountTerm = term.replace(",", "")
        state.pending.filter { tx ->
            val matches = when (filter) {
                R.string.queue_flagged -> tx.id in hints && (reason == null || reason == hints[tx.id])
                R.string.queue_duplicates -> tx.id in duplicates
                R.string.queue_suggested -> tx.id in suggestions
                R.string.history_type_income -> tx.type == TxType.INCOME
                R.string.history_type_expense -> tx.type == TxType.EXPENSE
                else -> true
            }
            matches && (tx.merchant.contains(term, ignoreCase = true) ||
                tx.date.toString().contains(term) ||
                (amountTerm.isNotEmpty() && tx.amount.amount.toPlainString().contains(amountTerm)))
        }.sortedByDescending { it.date }
    }
    Column(modifier.fillMaxSize().background(theme.colors.parchment)) {
        AtharPageHeader(stringResource(R.string.today_pending_title, state.pending.size), onBack)
        Column(Modifier.padding(horizontal = theme.spacing.m)) {
            AtharTextField(query, { query = it }, label = stringResource(R.string.queue_search), modifier = Modifier.fillMaxWidth())
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                for (label in listOf(R.string.queue_all, R.string.queue_flagged, R.string.queue_duplicates, R.string.history_type_expense,
                    R.string.history_type_income, R.string.queue_suggested)) {
                    FilterChip(
                        selected = filter == label,
                        onClick = { filter = label; reason = null },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            containerColor = theme.colors.surface,
                            selectedContainerColor = theme.colors.ink,
                        ),
                        label = {
                            AtharText(
                                stringResource(label), style = theme.typography.caption,
                                color = if (filter == label) theme.colors.parchment else theme.colors.ink,
                            )
                        },
                    )
                }
            }
            androidx.compose.animation.AnimatedVisibility(filter == R.string.queue_flagged) {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    for (hint in ReviewHint.entries) {
                        val count = counts[hint] ?: 0
                        if (count == 0 && reason != hint) continue
                        TextButton(onClick = { reason = if (reason == hint) null else hint }) {
                            val prefix = if (reason == hint) "✓ " else ""
                            AtharText(prefix + stringResource(hint.filter) + " · $count",
                                style = theme.typography.caption,
                                color = if (reason == hint) theme.colors.goldInk else theme.colors.ink)
                        }
                    }
                }
            }
            if (query.isNotBlank() || filter != R.string.queue_all) {
                AtharText(stringResource(R.string.queue_count, results.size.toString(), state.pending.size.toString()), style = theme.typography.caption)
            }
        }
        key(query, filter, reason) {
            LazyColumn(contentPadding = PaddingValues(theme.spacing.m), verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                if (results.isEmpty() && !state.isLoading) item {
                    AtharText(stringResource(if (state.pending.isEmpty()) R.string.queue_done else R.string.queue_none))
                    if (state.pending.isNotEmpty()) TextButton(onClick = {
                        query = ""; filter = R.string.queue_all; reason = null
                    }) { AtharText(stringResource(R.string.queue_reset), color = theme.colors.goldInk) }
                }
                items(results, key = { it.id }) { tx ->
                    ReviewItem(tx, hints[tx.id], state, onEvent, tx.id in duplicates, suggestions[tx.id])
                }
            }
        }
    }
}

@Composable
private fun ReviewItem(tx: Transaction, hint: ReviewHint?, state: TodayState, onEvent: (TodayEvent) -> Unit, repeated: Boolean, suggestion: PendingCategorySuggestion?) {
    val theme = AtharTheme
    var decision by remember { mutableStateOf<Boolean?>(null) }
    val kind = stringResource(when (tx.type) {
        TxType.EXPENSE -> R.string.history_type_expense
        TxType.INCOME -> R.string.history_type_income
        TxType.TRANSFER -> R.string.history_type_transfer
    })
    val message = hint?.let { stringResource(when (it) {
        ReviewHint.DECLINE -> R.string.queue_decline
        ReviewHint.REFUND -> R.string.queue_refund
        ReviewHint.NOTICE -> R.string.queue_notice
        ReviewHint.INSTALLMENT -> R.string.queue_installment
    }) }
    val alert = listOfNotNull(message, if (repeated) stringResource(R.string.queue_repeat_warning) else null)
        .joinToString("\n").takeIf { it.isNotEmpty() }
    AtharCard {
        AtharText("${tx.date}  ·  $kind", style = theme.typography.caption, color = theme.colors.muted)
        PendingTransactionRow(tx, suggestion, state.categoryLabels,
            onOpen = { onEvent(TodayEvent.OpenTransaction(tx.id)) },
            onApplySuggestion = { onEvent(TodayEvent.ApplyPendingCategorySuggestion(tx.id)) })
        if (alert != null) AtharText(alert, style = theme.typography.body, color = theme.colors.crimson)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { onEvent(TodayEvent.OpenTransaction(tx.id)) }) { AtharText(stringResource(R.string.queue_edit)) }
            TextButton(onClick = { decision = false }) { AtharText(stringResource(R.string.queue_dismiss), color = theme.colors.muted) }
            TextButton(onClick = { decision = true }) { AtharText(stringResource(R.string.queue_confirm), color = theme.colors.olive) }
        }
    }
    decision?.let { confirm ->
        val action = stringResource(if (confirm) R.string.queue_confirm else R.string.queue_dismiss)
        AlertDialog(onDismissRequest = { decision = null }, containerColor = theme.colors.surface,
            title = { AtharText(if (confirm) stringResource(R.string.queue_question) else action, style = theme.typography.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                    AtharText("${tx.merchant} · $kind")
                    TodayMoneyText(tx.amount)
                    if (alert != null) AtharText(alert, color = theme.colors.crimson)
                    if (confirm) AtharText(stringResource(R.string.queue_warning))
                }
            },
            confirmButton = { TextButton(onClick = {
                decision = null
                onEvent(if (confirm) TodayEvent.ConfirmPending(tx.id) else TodayEvent.DismissPending(tx.id))
            }) { AtharText(action) } },
            dismissButton = { TextButton(onClick = { decision = null }) { AtharText(stringResource(R.string.queue_back)) } },
        )
    }
}
