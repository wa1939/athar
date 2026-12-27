package com.athar.feature.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.designsystem.component.AtharCategoryPicker
import com.athar.core.designsystem.component.AtharCard
import com.athar.core.designsystem.component.AtharPickerItem
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.MinTouchTarget
import com.athar.core.domain.model.IngestSource
import com.athar.core.domain.model.Transaction
import com.athar.core.domain.model.TxStatus
import com.athar.core.domain.model.TxType

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialCategoryFilter: HistoryCategoryFilter? = null,
    initialSelectionMode: Boolean = false,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val items by viewModel.items.collectAsStateWithLifecycle()
    val period by viewModel.period.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val type by viewModel.type.collectAsStateWithLifecycle()
    val source by viewModel.source.collectAsStateWithLifecycle()
    val category by viewModel.category.collectAsStateWithLifecycle()
    val categoryLabels by viewModel.categoryLabels.collectAsStateWithLifecycle()
    val repeatedBacklogCounts by viewModel.repeatedBacklogCounts.collectAsStateWithLifecycle()
    val backfill by viewModel.lastBackfill.collectAsStateWithLifecycle()
    val bulkCategory by viewModel.bulkCategoryState.collectAsStateWithLifecycle()
    val bulkCategoryResult by viewModel.lastBulkCategory.collectAsStateWithLifecycle()
    val lastDelete by viewModel.lastDelete.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Transaction?>(null) }
    var choosingBulkCategory by remember { mutableStateOf(false) }
    var showingAdvancedFilters by remember { mutableStateOf(false) }
    var confirmingBulkDelete by remember { mutableStateOf(false) }
    var deletingSingle by remember { mutableStateOf<Transaction?>(null) }
    val advancedFilterActive = period != HistoryPeriod.ALL || status != HistoryStatusFilter.ALL ||
        type != HistoryTypeFilter.ALL ||
        source != HistorySourceFilter.ALL

    val focus = LocalFocusManager.current
    val hasFilters = advancedFilterActive || query.isNotEmpty() || category != HistoryCategoryFilter.ALL
    val listState = rememberLazyListState()
    LaunchedEffect(query, category, status, source, type, period) {
        listState.scrollToItem(0)
    }

    LaunchedEffect(backfill) {
        if (backfill != null) {
            kotlinx.coroutines.delay(4_000)
            viewModel.clearBackfill()
        }
    }
    LaunchedEffect(bulkCategoryResult) {
        if (bulkCategoryResult != null) {
            kotlinx.coroutines.delay(4_000)
            viewModel.clearBulkCategory()
        }
    }
    LaunchedEffect(lastDelete) {
        if (lastDelete != null) {
            kotlinx.coroutines.delay(4_000)
            viewModel.clearDelete()
        }
    }
    LaunchedEffect(initialCategoryFilter, initialSelectionMode) {
        initialCategoryFilter?.let(viewModel::setCategory)
        if (initialSelectionMode) {
            viewModel.enterSelectionMode()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.colors.parchment),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.s),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                BackChip(onBack)
                AtharText(
                    text = stringResource(R.string.history_overline),
                    modifier = Modifier.weight(1f),
                    style = theme.typography.overline,
                    color = theme.colors.muted,
                )
                if (hasFilters) {
                    TextButton(onClick = { focus.clearFocus(); viewModel.clearFilters() }) {
                        AtharText(stringResource(R.string.history_clear_all), color = theme.colors.ink)
                    }
                }
            }

            backfill?.let {
                CategoryBackfillToast(
                    pattern = it.pattern,
                    count = it.count,
                    onDismiss = viewModel::clearBackfill,
                )
            }
            bulkCategoryResult?.let {
                BulkCategoryToast(
                    applied = it.applied,
                    skipped = it.skipped,
                    exactRuleLearned = it.exactRuleLearned,
                    onDismiss = viewModel::clearBulkCategory,
                )
            }
            lastDelete?.let {
                DeleteToast(count = it.count, onDismiss = viewModel::clearDelete)
            }

            AtharTextField(
                value = query,
                onValueChange = viewModel::setQuery,
                label = stringResource(R.string.history_search_label),
                placeholder = stringResource(R.string.history_lookup),
                modifier = Modifier.fillMaxWidth(),
                keyboardType = KeyboardType.Text,
            )

            // WM082: the classification axis leads; status/type/source moved behind
            // «تصفية» so the primary triage path is one row, not four.
            FilterChipRow(
                labels = listOf(
                    HistoryCategoryFilter.ALL to stringResource(R.string.history_category_all),
                    HistoryCategoryFilter.UNCATEGORIZED to stringResource(
                        R.string.history_category_uncategorized,
                    ),
                    HistoryCategoryFilter.REPEATED_UNCATEGORIZED to stringResource(
                        R.string.history_category_repeated_uncategorized,
                    ),
                    HistoryCategoryFilter.CATEGORIZED to stringResource(R.string.history_category_categorized),
                ),
                selected = category,
                onSelect = viewModel::setCategory,
                wrap = false,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                AtharText(
                    text = stringResource(R.string.history_count, items.size),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                    modifier = Modifier.weight(1f),
                )
                HistoryActionChip(
                    text = stringResource(
                        if (advancedFilterActive) {
                            R.string.history_filter_advanced_active
                        } else {
                            R.string.history_filter_advanced
                        },
                    ),
                    onClick = { focus.clearFocus(); showingAdvancedFilters = true },
                    selected = advancedFilterActive,
                )
                HistoryActionChip(
                    text = stringResource(
                        if (bulkCategory.selectionMode) {
                            R.string.history_bulk_done
                        } else {
                            R.string.history_bulk_select
                        },
                    ),
                    onClick = viewModel::toggleSelectionMode,
                    selected = bulkCategory.selectionMode,
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(theme.spacing.xs),
            ) {
                if (bulkCategory.selectionMode) {
                    item {
                        BulkSelectionCard(
                            state = bulkCategory,
                            onSelectTopRepeatedGroup = viewModel::selectTopRepeatedBacklogGroup,
                            onSelectVisible = viewModel::selectVisibleRows,
                            onSelectMatchingMerchant = viewModel::selectMatchingSelectedMerchants,
                            onApplyTopRepeatedSuggestion = viewModel::applyTopRepeatedBacklogSuggestedCategory,
                            onApplySafeRepeatedSuggestions = viewModel::applySafeRepeatedBacklogSuggestedCategories,
                            onApplySuggestedCategory = viewModel::applyBulkCategory,
                            onApplyCategory = { choosingBulkCategory = true },
                            onDeleteSelected = { confirmingBulkDelete = true },
                            onClear = viewModel::clearSelection,
                        )
                    }
                }
                if (items.isEmpty()) {
                    item {
                        AtharCard {
                            AtharText(
                                text = stringResource(R.string.history_empty),
                                style = theme.typography.body,
                                color = theme.colors.muted,
                            )
                        }
                    }
                }
                itemsIndexed(items, key = { _, tx -> tx.id }) { index, tx ->
                    if (items.getOrNull(index - 1)?.date != tx.date) LedgerDay(tx.date)
                    TxRow(
                        tx = tx,
                        categoryLabel = transactionCategoryLabel(tx, categoryLabels),
                        repeatedBacklogCount = repeatedBacklogCounts[tx.id] ?: 0,
                        selected = tx.id in bulkCategory.selectedIds,
                        selectionMode = bulkCategory.selectionMode,
                        onClick = {
                            if (bulkCategory.selectionMode) {
                                viewModel.toggleSelected(tx.id)
                            } else {
                                editing = tx
                            }
                        },
                        onLongClick = {
                            if (!bulkCategory.selectionMode) {
                                deletingSingle = tx
                            }
                        },
                    )
                }
            }
        }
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

    if (choosingBulkCategory && bulkCategory.canApply) {
        BulkCategorySheet(
            state = bulkCategory,
            onDismiss = { choosingBulkCategory = false },
            onApply = { categoryId ->
                viewModel.applyBulkCategory(categoryId)
                choosingBulkCategory = false
            },
        )
    }

    if (showingAdvancedFilters) {
        AdvancedFilterSheet(
            status = status,
            type = type,
            source = source,
            period = period,
            count = items.size,
            onSetPeriod = viewModel::setPeriod,
            onSetStatus = viewModel::setStatus,
            onSetType = viewModel::setType,
            onSetSource = viewModel::setSource,
            onReset = viewModel::resetAdvanced,
            onDismiss = { showingAdvancedFilters = false },
        )
    }

    if (confirmingBulkDelete && bulkCategory.selectedCount > 0) {
        AlertDialog(
            onDismissRequest = { confirmingBulkDelete = false },
            containerColor = AtharTheme.colors.parchment,
            title = {
                Text(
                    text = stringResource(R.string.history_delete_bulk_title, bulkCategory.selectedCount),
                    color = AtharTheme.colors.ink,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.history_delete_body),
                    color = AtharTheme.colors.muted,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSelected()
                    confirmingBulkDelete = false
                }) {
                    Text(
                        text = stringResource(R.string.history_delete_confirm),
                        color = AtharTheme.colors.crimson,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmingBulkDelete = false }) {
                    Text(
                        text = stringResource(R.string.history_delete_cancel),
                        color = AtharTheme.colors.ink,
                    )
                }
            },
        )
    }

    deletingSingle?.let { tx ->
        AlertDialog(
            onDismissRequest = { deletingSingle = null },
            containerColor = AtharTheme.colors.parchment,
            title = {
                Text(
                    text = stringResource(R.string.history_delete_single_title),
                    color = AtharTheme.colors.ink,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.history_delete_body),
                    color = AtharTheme.colors.muted,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTransaction(tx.id)
                    deletingSingle = null
                }) {
                    Text(
                        text = stringResource(R.string.history_delete_confirm),
                        color = AtharTheme.colors.crimson,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSingle = null }) {
                    Text(
                        text = stringResource(R.string.history_delete_cancel),
                        color = AtharTheme.colors.ink,
                    )
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TxRow(
    tx: Transaction,
    categoryLabel: String,
    repeatedBacklogCount: Int,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val theme = AtharTheme
    val typeLabel = when (tx.type) {
        TxType.INCOME -> stringResource(R.string.history_row_type_income)
        TxType.EXPENSE -> stringResource(R.string.history_row_type_expense)
        TxType.TRANSFER -> stringResource(R.string.history_row_type_transfer)
    }
    val title = tx.merchant.ifBlank { typeLabel }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = MinTouchTarget)
            .clip(RoundedCornerShape(theme.spacing.s))
            .background(theme.colors.surface)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = theme.spacing.m, vertical = theme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
    ) {
        if (selectionMode) {
            Checkbox(checked = selected, onCheckedChange = { onClick() })
        } else if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 380) {
            LedgerMark(tx)
        }
        Column(modifier = Modifier.weight(1f)) {
            AtharText(text = title, style = theme.typography.headline)
            AtharText(
                text = historyRowSubtitle(
                    tx = tx,
                    typeLabel = typeLabel,
                    categoryLabel = categoryLabel,
                    repeatedBacklogCount = repeatedBacklogCount,
                ),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
        }
        androidx.compose.foundation.layout.Box(Modifier.weight(0.85f), contentAlignment = Alignment.CenterEnd) {
            TodayMoneyText(tx.amount, color = if (tx.type == TxType.INCOME && tx.status == TxStatus.CONFIRMED)
                theme.colors.olive else theme.colors.ink)
        }
    }
}

@Composable
private fun historyRowSubtitle(
    tx: Transaction,
    typeLabel: String,
    categoryLabel: String,
    repeatedBacklogCount: Int,
): String {
    val base = listOf(
        typeLabel,
        statusLabel(tx.status),
        sourceLabel(tx.source),
        categoryLabel,
    ).filter { it.isNotBlank() }.joinToString(" · ")
    return if (repeatedBacklogCount > 1) {
        stringResource(
            R.string.history_row_subtitle_with_repeated_count,
            base,
            repeatedBacklogCount,
        )
    } else {
        base
    }
}

@Composable
private fun BulkCategoryToast(
    applied: Int,
    skipped: Int,
    exactRuleLearned: Boolean,
    onDismiss: () -> Unit,
) {
    AtharCard(modifier = Modifier.clickable(onClick = onDismiss)) {
        AtharText(
            text = when {
                exactRuleLearned && skipped > 0 -> stringResource(
                    R.string.history_bulk_applied_with_skips_and_rule,
                    applied,
                    skipped,
                )
                exactRuleLearned -> stringResource(R.string.history_bulk_applied_with_rule, applied)
                skipped > 0 -> stringResource(R.string.history_bulk_applied_with_skips, applied, skipped)
                else -> stringResource(R.string.history_bulk_applied, applied)
            },
            style = AtharTheme.typography.body,
            color = AtharTheme.colors.ink,
        )
    }
}

@Composable
private fun BulkSelectionCard(
    state: HistoryBulkCategoryState,
    onSelectTopRepeatedGroup: () -> Unit,
    onSelectVisible: () -> Unit,
    onSelectMatchingMerchant: () -> Unit,
    onApplyTopRepeatedSuggestion: () -> Unit,
    onApplySafeRepeatedSuggestions: () -> Unit,
    onApplySuggestedCategory: (String) -> Unit,
    onApplyCategory: () -> Unit,
    onDeleteSelected: () -> Unit,
    onClear: () -> Unit,
) {
    val theme = AtharTheme
    val suggestedCategory = state.suggestedCategoryId
        ?.let { id -> state.categories.firstOrNull { it.id == id } }
    val topRepeatedSuggestedCategory = state.topRepeatedSuggestedCategory
    val safeRepeatedSuggestedCategory = state.safeRepeatedSuggestedCategory
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            AtharText(
                text = stringResource(R.string.history_bulk_selected, state.selectedCount),
                style = theme.typography.body,
                color = theme.colors.ink,
            )
            state.selectedMerchantName?.let { merchantName ->
                AtharText(
                    text = stringResource(
                        R.string.history_bulk_selected_merchant,
                        merchantName,
                        state.selectedCount,
                    ),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
            }
            AtharText(
                text = when {
                    state.selectedCount == 0 -> stringResource(R.string.history_bulk_select_rows)
                    state.hasMixedCategoryKinds -> stringResource(R.string.history_bulk_mixed_types)
                    state.eligibleCount == 0 -> stringResource(R.string.history_bulk_no_eligible)
                    state.skippedCount > 0 -> stringResource(
                        R.string.history_bulk_ready_with_skips,
                        state.eligibleCount,
                        state.skippedCount,
                    )
                    else -> stringResource(R.string.history_bulk_ready, state.eligibleCount)
                },
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            if (state.canShowSafeRepeatedSuggestionsSummary) {
                AtharText(
                    text = stringResource(
                        R.string.history_bulk_safe_repeated_suggestions_summary,
                        state.safeRepeatedSuggestedGroupCount,
                        state.safeRepeatedSuggestedTransactionCount,
                    ),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                if (state.topRepeatedGroupCount > 0) {
                    HistoryActionChip(
                        text = stringResource(
                            R.string.history_bulk_select_top_repeated_group,
                            state.topRepeatedGroupCount,
                        ),
                        onClick = onSelectTopRepeatedGroup,
                        enabled = state.canSelectTopRepeatedGroup,
                    )
                    if (state.canApplyTopRepeatedSuggestedCategory && topRepeatedSuggestedCategory != null) {
                        HistoryActionChip(
                            text = stringResource(
                                R.string.history_bulk_apply_top_suggestion,
                                topRepeatedSuggestedCategory.localizedName(),
                                state.topRepeatedGroupCount,
                            ),
                            onClick = onApplyTopRepeatedSuggestion,
                            selected = true,
                        )
                    }
                    if (state.canApplySingleSafeRepeatedSuggestedCategory && safeRepeatedSuggestedCategory != null) {
                        HistoryActionChip(
                            text = stringResource(
                                R.string.history_bulk_apply_single_safe_repeated_suggestion,
                                safeRepeatedSuggestedCategory.localizedName(),
                                state.safeRepeatedSuggestedCategoryTransactionCount,
                            ),
                            onClick = onApplySafeRepeatedSuggestions,
                            selected = true,
                        )
                    }
                    if (state.canApplySafeRepeatedSuggestedCategories) {
                        HistoryActionChip(
                            text = stringResource(
                                R.string.history_bulk_apply_safe_repeated_suggestions,
                                state.safeRepeatedSuggestedGroupCount,
                            ),
                            onClick = onApplySafeRepeatedSuggestions,
                            selected = true,
                        )
                    }
                }
                HistoryActionChip(
                    text = stringResource(R.string.history_bulk_select_visible),
                    onClick = onSelectVisible,
                    enabled = state.visibleCount > 0 && state.selectedCount < state.visibleCount,
                )
                HistoryActionChip(
                    text = stringResource(R.string.history_bulk_select_same_merchant),
                    onClick = onSelectMatchingMerchant,
                    enabled = state.matchingMerchantCount > state.selectedCount,
                )
                if (state.canApplySuggestedCategory && suggestedCategory != null) {
                    HistoryActionChip(
                        text = stringResource(
                            R.string.history_bulk_apply_suggestion,
                            suggestedCategory.localizedName(),
                        ),
                        onClick = { onApplySuggestedCategory(suggestedCategory.id) },
                        selected = true,
                    )
                }
            }
            // WM082: primary actions as buttons — classify, delete, cancel.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                HistoryActionChip(
                    text = stringResource(R.string.history_bulk_category),
                    onClick = onApplyCategory,
                    selected = true,
                    enabled = state.canApply,
                    modifier = Modifier.weight(1f),
                )
                HistoryActionChip(
                    text = stringResource(R.string.history_delete_selected, state.selectedCount),
                    onClick = onDeleteSelected,
                    enabled = state.selectedCount > 0,
                    destructive = true,
                    modifier = Modifier.weight(1f),
                )
                HistoryActionChip(
                    text = stringResource(R.string.history_bulk_clear),
                    onClick = onClear,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BulkCategorySheet(
    state: HistoryBulkCategoryState,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit,
) {
    val theme = AtharTheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val suggestedCategory = state.suggestedCategoryId
        ?.let { id -> state.categories.firstOrNull { it.id == id } }
    val initialCategoryId = suggestedCategory?.id ?: state.categories.firstOrNull()?.id
    var selectedCategoryId by remember(state.categories, state.suggestedCategoryId) {
        mutableStateOf(initialCategoryId)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        // WM085: same pattern as EditTransactionSheet — scrollable body,
        // actions pinned (and above the keyboard) so Apply is always visible.
        // heightIn bounds the column so weight() is honored by the sheet.
        val sheetMaxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.92f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = sheetMaxHeight)
                .imePadding()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(theme.spacing.m),
                verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
            ) {
            AtharText(
                text = stringResource(R.string.history_bulk_category_title),
                style = theme.typography.headline,
                color = theme.colors.ink,
            )
            state.selectedMerchantName?.let { merchantName ->
                AtharText(
                    text = stringResource(
                        R.string.history_bulk_category_context,
                        merchantName,
                        state.selectedCount,
                    ),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
            }
            suggestedCategory?.let { category ->
                AtharText(
                    text = stringResource(
                        R.string.history_bulk_category_suggestion,
                        category.localizedName(),
                        state.suggestedCategoryUseCount,
                    ),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
            }
            AtharCategoryPicker(
                items = state.categories.map {
                    AtharPickerItem(key = it.id, labelEn = it.name, labelAr = it.nameAr)
                },
                selectedKey = selectedCategoryId,
                onSelect = { selectedCategoryId = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp, max = 360.dp),
            )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = theme.spacing.m, vertical = theme.spacing.s),
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                HistoryActionChip(
                    text = stringResource(R.string.history_bulk_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                HistoryActionChip(
                    text = stringResource(R.string.history_bulk_apply),
                    onClick = { selectedCategoryId?.let(onApply) },
                    selected = true,
                    enabled = selectedCategoryId != null,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdvancedFilterSheet(
    period: HistoryPeriod,
    count: Int,
    onSetPeriod: (HistoryPeriod) -> Unit,
    status: HistoryStatusFilter,
    type: HistoryTypeFilter,
    source: HistorySourceFilter,
    onSetStatus: (HistoryStatusFilter) -> Unit,
    onSetType: (HistoryTypeFilter) -> Unit,
    onSetSource: (HistorySourceFilter) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = AtharTheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.9f)
                .navigationBarsPadding()
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            AtharText(
                text = stringResource(R.string.history_filter_advanced_title),
                style = theme.typography.headline,
                color = theme.colors.ink,
            )
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                AtharText(stringResource(R.string.history_period), style = theme.typography.body)
                FilterChipRow(
                    labels = listOf(
                        HistoryPeriod.ALL to stringResource(R.string.history_filter_all),
                        HistoryPeriod.TODAY to stringResource(R.string.history_day),
                        HistoryPeriod.WEEK to stringResource(R.string.history_week),
                        HistoryPeriod.MONTH to stringResource(R.string.history_month),
                    ),
                    selected = period,
                    onSelect = onSetPeriod,
                )
                AtharText(stringResource(R.string.history_status_title), style = theme.typography.body)
                FilterChipRow(
                    labels = listOf(
                        HistoryStatusFilter.ALL to stringResource(R.string.history_filter_all),
                        HistoryStatusFilter.CONFIRMED to stringResource(R.string.history_filter_confirmed),
                        HistoryStatusFilter.PENDING to stringResource(R.string.history_filter_pending),
                        HistoryStatusFilter.DISMISSED to stringResource(R.string.history_filter_dismissed),
                    ),
                    selected = status,
                    onSelect = onSetStatus,
                )
                AtharText(stringResource(R.string.history_type_title), style = theme.typography.body)
                FilterChipRow(
                    labels = listOf(
                        HistoryTypeFilter.ALL to stringResource(R.string.history_type_all),
                        HistoryTypeFilter.EXPENSE to stringResource(R.string.history_type_expense),
                        HistoryTypeFilter.INCOME to stringResource(R.string.history_type_income),
                        HistoryTypeFilter.TRANSFER to stringResource(R.string.history_type_transfer),
                    ),
                    selected = type,
                    onSelect = onSetType,
                )
                AtharText(stringResource(R.string.history_source_title), style = theme.typography.body)
                FilterChipRow(
                    labels = listOf(
                        HistorySourceFilter.ALL to stringResource(R.string.history_source_all),
                        HistorySourceFilter.SMS to stringResource(R.string.history_source_sms),
                        HistorySourceFilter.NOTIFICATION to stringResource(R.string.history_source_notification),
                        HistorySourceFilter.MANUAL to stringResource(R.string.history_source_manual),
                        HistorySourceFilter.IMPORT to stringResource(R.string.history_source_import),
                        HistorySourceFilter.RECURRING to stringResource(R.string.history_source_recurring),
                        HistorySourceFilter.SHARE to stringResource(R.string.history_source_share),
                    ),
                    selected = source,
                    onSelect = onSetSource,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                HistoryActionChip(
                    text = stringResource(R.string.history_filter_advanced_reset),
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                )
                HistoryActionChip(
                    text = stringResource(R.string.history_results, count.toString()),
                    onClick = onDismiss,
                    selected = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DeleteToast(count: Int, onDismiss: () -> Unit) {
    AtharCard(modifier = Modifier.clickable(onClick = onDismiss)) {
        AtharText(
            text = stringResource(R.string.history_deleted, count),
            style = AtharTheme.typography.body,
            color = AtharTheme.colors.ink,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FilterChipRow(
    labels: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    wrap: Boolean = true,
) {
    val theme = AtharTheme
    val choices: @Composable () -> Unit = {
        labels.forEach { (key, label) ->
            HistoryActionChip(
                text = label,
                selected = key == selected,
                modifier = Modifier.semantics { this.selected = key == selected },
                onClick = { onSelect(key) },
            )
        }
    }
    if (wrap) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(theme.spacing.xs),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.xs),
        ) { choices() }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(theme.spacing.xs),
        ) { choices() }
    }
}

@Composable
private fun HistoryActionChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val theme = AtharTheme
    val target = when {
        !enabled -> theme.colors.divider
        selected -> theme.colors.ink
        else -> theme.colors.surface
    }
    val background by animateColorAsState(target, tween(160), label = "filter choice")
    val textColor = when {
        !enabled -> theme.colors.muted
        selected -> theme.colors.parchment
        destructive -> theme.colors.crimson
        else -> theme.colors.ink
    }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .clip(RoundedCornerShape(theme.spacing.s))
            .background(background)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = theme.spacing.s, vertical = theme.spacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(
            text = text,
            style = theme.typography.caption,
            color = textColor,
        )
    }
}

@Composable
private fun statusLabel(status: TxStatus): String = when (status) {
    TxStatus.CONFIRMED -> stringResource(R.string.history_filter_confirmed)
    TxStatus.PENDING -> stringResource(R.string.history_filter_pending)
    TxStatus.DISMISSED -> stringResource(R.string.history_filter_dismissed)
}

@Composable
private fun sourceLabel(source: IngestSource): String = when (source) {
    IngestSource.SMS -> stringResource(R.string.history_source_sms)
    IngestSource.NOTIFICATION -> stringResource(R.string.history_source_notification)
    IngestSource.MANUAL -> stringResource(R.string.history_source_manual)
    IngestSource.IMPORT -> stringResource(R.string.history_source_import)
    IngestSource.RECURRING -> stringResource(R.string.history_source_recurring)
    IngestSource.SHARE -> stringResource(R.string.history_source_share)
}

@Composable
private fun BackChip(onBack: () -> Unit) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .clip(RoundedCornerShape(theme.spacing.s))
            .background(theme.colors.surface)
            .clickable(onClick = onBack)
            .padding(horizontal = theme.spacing.s, vertical = theme.spacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(
            text = stringResource(R.string.history_back),
            style = theme.typography.caption,
            color = theme.colors.muted,
        )
    }
}