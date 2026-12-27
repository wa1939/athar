package com.athar.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import com.athar.core.designsystem.component.AtharEmptyState
import com.athar.core.designsystem.component.AtharListRow
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharSwipeRow
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.domain.model.Transaction

@Composable
fun TodayScreen(
    onOpenHistory: () -> Unit = {},
    onOpenRepeatedBacklog: () -> Unit = {},
    modifier: Modifier = Modifier,
    addRequest: Int = 0,
    widgetTransaction: String? = null,
    widgetReview: Boolean? = null,
    onWidgetHandled: () -> Unit = {},
    onOpenRecurring: () -> Unit = {},
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val reviewAudit by viewModel.reviewAudit.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle, viewModel) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(viewModel.refreshReportingDate())
            }
        }
    }
    val backfill by viewModel.lastBackfill.collectAsStateWithLifecycle()
    val pendingSuggestionApply by viewModel.lastPendingSuggestionApply.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Transaction?>(null) }
    // The dock “+” (Aurum) requests the add sheet from outside the screen. Each new request opens it
    // once: the gate survives Today's re-creation (tab switch, History → back), so a request that was
    // already handled never re-opens the sheet on return.
    val addGate = rememberSaveable(saver = AddRequestGate.Saver) { AddRequestGate() }
    LaunchedEffect(addRequest) {
        if (addGate.accept(addRequest)) showAddSheet = true
    }

    LaunchedEffect(backfill) {
        if (backfill != null) {
            kotlinx.coroutines.delay(4_000)
            viewModel.clearBackfill()
        }
    }

    LaunchedEffect(pendingSuggestionApply) {
        if (pendingSuggestionApply != null) {
            kotlinx.coroutines.delay(4_000)
            viewModel.clearPendingSuggestionApply()
        }
    }

    TodayContent(
        audit = reviewAudit,
        state = state,
        widgetReview = if (widgetTransaction != null && state.isLoading) null else widgetReview,
        onWidgetHandled = {
            if (widgetReview != null) {
                showAddSheet = false
                // Only a still-pending row can be opened. Never post or dismiss on an intent.
                editing = state.pending.firstOrNull { it.id == widgetTransaction }
            }
            onWidgetHandled()
        },
        onOpenRecurring = onOpenRecurring,
        backfill = backfill,
        pendingSuggestionApply = pendingSuggestionApply,
        onClearBackfill = viewModel::clearBackfill,
        onClearPendingSuggestionApply = viewModel::clearPendingSuggestionApply,
        onEvent = { event ->
            when (event) {
                is TodayEvent.AddManual -> showAddSheet = true
                is TodayEvent.OpenHistory -> onOpenHistory()
                is TodayEvent.OpenRepeatedBacklog -> onOpenRepeatedBacklog()
                is TodayEvent.OpenTransaction -> {
                    editing = state.today.firstOrNull { it.id == event.id }
                        ?: state.recent.firstOrNull { it.id == event.id }
                        ?: state.pending.firstOrNull { it.id == event.id }
                        ?: state.pulse?.days?.firstNotNullOfOrNull { day -> day.rows.find { it.id == event.id } }
                }
                else -> viewModel.onEvent(event)
            }
        },
        modifier = modifier,
    )

    if (showAddSheet) {
        AddTransactionSheet(
            onDismiss = { showAddSheet = false },
            onSaved = { showAddSheet = false },
        )
    }

    editing?.let { tx ->
        key(tx.id) {
            EditTransactionSheet(
                transaction = tx,
                onDismiss = { editing = null },
                onSave = { updated, learnRule ->
                    viewModel.updateTransaction(updated, learnRule)
                    editing = null
                },
                onDelete = { id ->
                    viewModel.deleteTransaction(id)
                    editing = null
                },
            )
        }
    }
}

/**
 * One coherent LazyColumn: the header money, the pending tray (real financial
 * work), the quiet review entries, then today's confirmed rows and the month's
 * recent history — all stable-keyed, nothing nested-lazy, nothing blocked behind
 * a non-scrolling column. See [buildTodayRows] for the tested ordering rules.
 */
@Composable
internal fun TodayContent(
    state: TodayState,
    onEvent: (TodayEvent) -> Unit,
    audit: ReviewAudit? = null,
    modifier: Modifier = Modifier,
    backfill: TodayViewModel.BackfillEvent? = null,
    pendingSuggestionApply: TodayViewModel.PendingSuggestionApplyEvent? = null,
    onClearBackfill: () -> Unit = {},
    onClearPendingSuggestionApply: () -> Unit = {},
    widgetReview: Boolean? = null,
    onWidgetHandled: () -> Unit = {},
    onOpenRecurring: () -> Unit = {},
) {
    val theme = AtharTheme
    var reviewing by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(widgetReview) {
        if (widgetReview != null) {
            reviewing = widgetReview
            onWidgetHandled()
        }
    }
    val homeScroll = androidx.compose.foundation.lazy.rememberLazyListState()
    if (reviewing) {
        PendingReview(state, onEvent, onBack = { reviewing = false }, modifier = modifier, audit = audit)
        return
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.colors.parchment),
    ) {
        val rows = remember(state) { buildTodayRows(state) }
        // Aurum: the canopy is fixed and reports the height it occupies less the card overlap, so
        // the first row simply starts there and rides up over the gradient's bottom edge.
        val config = androidx.compose.ui.platform.LocalConfiguration.current
        val compact = config.screenHeightDp < 600 || config.fontScale > 1.2f
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                AtharText(stringResource(R.string.pulse_loading), color = theme.colors.muted)
            }
        } else if (!compact) TodayCanopy(state)
        LazyColumn(
            state = homeScroll,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(
                start = theme.spacing.m, end = theme.spacing.m, top = theme.spacing.m,
                bottom = theme.spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.xs),
        ) {
            if (compact && !state.isLoading) item(key = "scrolling-canopy") {
                TodayCanopy(state, Modifier.clip(theme.shapes.group))
            }
            backfill?.let {
                item(key = "toast-backfill") {
                    CategoryBackfillToast(
                        pattern = it.pattern,
                        count = it.count,
                        onDismiss = onClearBackfill,
                    )
                }
            }
            pendingSuggestionApply?.let {
                item(key = "toast-suggestion-apply") {
                    PendingSuggestionApplyToast(
                        count = it.count,
                        onDismiss = onClearPendingSuggestionApply,
                    )
                }
            }
            items(rows, key = { it.key }) { row ->
                TodayRowItem(
                    row = row,
                    onReview = { reviewing = true },
                    state = state,
                    onEvent = onEvent,
                    onOpenRecurring = onOpenRecurring,
                    modifier = Modifier.animateItem(),
                )
            }
        }

    }
}

@Composable
private fun TodayRowItem(
    row: TodayRow,
    onReview: () -> Unit,
    state: TodayState,
    onEvent: (TodayEvent) -> Unit,
    modifier: Modifier = Modifier,
    onOpenRecurring: () -> Unit = {},
) {
    val theme = AtharTheme
    when (row) {
        TodayRow.Header -> Header(
            state = state,
            onOpenHistory = { onEvent(TodayEvent.OpenHistory) },
            onEdit = { onEvent(TodayEvent.OpenTransaction(it)) },
            onOpenRecurring = onOpenRecurring,
            onReview = onReview,
        )

        is TodayRow.PendingHeader -> PendingTrayHeader(
            pendingCount = row.pendingCount,
        )
        is TodayRow.PendingSuggestionsBulk -> PendingSuggestionsBulkAction(
            count = row.suggestionCount,
            summary = state.pendingCategorySuggestionSummary,
            categoryLabels = state.categoryLabels,
            onClick = { onEvent(TodayEvent.BulkApplyPendingCategorySuggestions) },
        )
        TodayRow.PendingBulkActions -> BulkActionsBar(onEvent = onEvent)
        is TodayRow.PendingTransaction -> AtharSwipeRow(
            onConfirm = { onEvent(TodayEvent.ConfirmPending(row.tx.id)) },
            onDismiss = { onEvent(TodayEvent.DismissPending(row.tx.id)) },
        ) {
            PendingTransactionRow(
                tx = row.tx,
                suggestion = state.pendingCategorySuggestions[row.tx.id],
                categoryLabels = state.categoryLabels,
                onOpen = { onEvent(TodayEvent.OpenTransaction(row.tx.id)) },
                onApplySuggestion = { onEvent(TodayEvent.ApplyPendingCategorySuggestion(row.tx.id)) },
            )
        }
        is TodayRow.PendingOverflow -> AtharText(
            text = stringResource(R.string.today_pending_more, row.hiddenCount),
            style = theme.typography.caption,
            color = theme.colors.muted,
            modifier = Modifier.padding(vertical = theme.spacing.s),
        )

        is TodayRow.ReviewHistory -> ReviewHistoryEntryRow(
            pendingCount = row.pendingCount,
            dismissedCount = row.dismissedCount,
            onClick = { onEvent(TodayEvent.OpenHistory) },
        )
        is TodayRow.ReviewCleanup -> ReviewCleanupEntryRow(
            nudge = row.nudge,
            onClick = { onEvent(TodayEvent.OpenRepeatedBacklog) },
        )

        TodayRow.EmptyState -> AtharEmptyState(
            text = stringResource(R.string.today_empty_text),
            subtle = stringResource(R.string.today_empty_subtle),
        )

        TodayRow.TodayHeader -> TodaySectionHeader(
            net = state.todayNet,
            showNet = state.today.isNotEmpty(),
        )
        TodayRow.TodayEmpty -> AtharText(
            text = stringResource(R.string.today_no_today_transactions),
            style = theme.typography.body,
            color = theme.colors.muted,
            modifier = Modifier.padding(vertical = theme.spacing.s),
        )
        is TodayRow.TodayTransaction -> AtharListRow(
            modifier = modifier,
            title = row.tx.merchant,
            subtitle = transactionCategoryLabel(row.tx, state.categoryLabels),
            trailing = row.tx.amount,
            onClick = { onEvent(TodayEvent.OpenTransaction(row.tx.id)) },
        )

        TodayRow.RecentHeader -> AtharText(
            text = stringResource(R.string.today_section_recent),
            style = theme.typography.overline,
            color = theme.colors.muted,
            modifier = Modifier.padding(top = theme.spacing.m),
        )
        is TodayRow.RecentTransaction -> AtharListRow(
            modifier = modifier,
            title = row.tx.merchant,
            subtitle = transactionCategoryLabel(row.tx, state.categoryLabels),
            trailing = row.tx.amount,
            onClick = { onEvent(TodayEvent.OpenTransaction(row.tx.id)) },
        )
    }
}
