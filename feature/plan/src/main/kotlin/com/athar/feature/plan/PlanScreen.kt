package com.athar.feature.plan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.AtharAmountField
import com.athar.core.designsystem.component.AtharEmptyState
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharSegment
import com.athar.core.designsystem.component.AtharSettingRow
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.display.AtharNumerals
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.MinTouchTarget
import com.athar.core.domain.model.Transaction
import com.athar.feature.plan.budget.BudgetBucket
import com.athar.feature.plan.budget.BudgetEvidence
import com.athar.feature.plan.budget.BudgetEvidenceRequest
import com.athar.feature.plan.budget.BudgetTargetInput
import com.athar.feature.plan.budget.ComparePanel
import com.athar.feature.plan.budget.TargetInput
import com.athar.feature.plan.scenarios.CashScenarioContent
import com.athar.feature.plan.scenarios.DebtScenarioContent
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

enum class PlanTab { BUDGET, BILLS, WISHLIST, GOALS, INVESTMENTS }
private enum class PlanScenario { DEBT, CASH }

@Composable
fun PlanScreen(
    modifier: Modifier = Modifier,
    viewModel: PlanViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<BudgetRow?>(null) }
    var tab by rememberSaveable { mutableStateOf(PlanTab.BUDGET) }
    var scenario by rememberSaveable { mutableStateOf<PlanScenario?>(null) }
    BackHandler(enabled = scenario != null) { scenario = null }
    // WM032: system back closes the evidence sheet and preserves both periods.
    BackHandler(enabled = state.evidence != null) { viewModel.onEvent(PlanEvent.DismissEvidence) }
    val theme = AtharTheme
    LaunchedEffect(state.targetSaveStatus) {
        if (state.targetSaveStatus == TargetSaveStatus.SAVED) {
            editing = null
            viewModel.onEvent(PlanEvent.DismissTargetEditor)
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
                .padding(horizontal = 20.dp).padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AtharText(text = stringResource(R.string.plan_header_title), style = theme.typography.display)
            PlanChoices(
                segments = listOf(
                    AtharSegment(PlanTab.BUDGET, stringResource(R.string.plan_tab_budget)),
                    AtharSegment(PlanTab.BILLS, stringResource(R.string.plan_tab_bills)),
                    AtharSegment(PlanTab.WISHLIST, stringResource(R.string.plan_tab_wishlist)),
                    AtharSegment(PlanTab.GOALS, stringResource(R.string.plan_tab_goals)),
                    AtharSegment(PlanTab.INVESTMENTS, stringResource(R.string.plan_tab_investments)),
                ),
                selected = tab,
                onSelect = { tab = it; scenario = null },
            )
            // Navigation stays reachable while long budget/goal/investment bodies scroll.
            key(tab, scenario) {
                val bodyScroll = rememberScrollState()
                val scope = rememberCoroutineScope()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .imePadding()
                        .verticalScroll(bodyScroll)
                        .padding(bottom = 128.dp),
                ) {
                    when (tab) {
                        PlanTab.BUDGET -> BudgetContent(
                            state = state,
                            onClickRow = { viewModel.onEvent(PlanEvent.OpenTargetEditor(it.category.id)); editing = it },
                            onEvent = viewModel::onEvent,
                        )
                        PlanTab.BILLS -> when (scenario) {
                            PlanScenario.DEBT -> DebtScenarioContent(onClose = { scenario = null },
                                onPositionChanged = { scope.launch { bodyScroll.scrollTo(0) } })
                            PlanScenario.CASH -> CashScenarioContent(onClose = { scenario = null },
                                onPositionChanged = { scope.launch { bodyScroll.scrollTo(0) } })
                            null -> BillsContent(onOpenDebtScenario = { scenario = PlanScenario.DEBT },
                                onOpenCashScenario = { scenario = PlanScenario.CASH })
                        }
                        PlanTab.WISHLIST -> WishlistContent()
                        PlanTab.GOALS -> GoalsContent()
                        PlanTab.INVESTMENTS -> InvestmentsContent(onPositionChanged = { scope.launch { bodyScroll.scrollTo(0) } })
                    }
                }
            }
        }
    }

    editing?.let { row ->
        TargetEditor(
            row = row,
            saveStatus = state.targetSaveStatus,
            onDismiss = {
                if (state.targetSaveStatus != TargetSaveStatus.SAVING) {
                    editing = null
                    viewModel.onEvent(PlanEvent.DismissTargetEditor)
                }
            },
            onSave = { newTargetMinor ->
                viewModel.onEvent(PlanEvent.SaveTarget(row.category.id, newTargetMinor,
                    row.category.monthlyTarget?.currency ?: row.actual.currency))
            },
        )
    }

    state.evidence?.let { evidence ->
        val categoryId = (evidence.request.bucket as? BudgetBucket.Category)?.id
        val category = state.rows.firstOrNull { it.category.id == categoryId }
        EvidenceSheet(evidence = evidence, label = category?.label(), onDismiss = { viewModel.onEvent(PlanEvent.DismissEvidence) })
    }
}

@Composable
private fun BudgetContent(
    state: PlanState,
    onClickRow: (BudgetRow) -> Unit,
    onEvent: (PlanEvent) -> Unit,
) {
    val theme = AtharTheme
    var choose by rememberSaveable { mutableStateOf(false) }
    var showCustomRange by remember { mutableStateOf(false) }
    var showCompareRange by remember { mutableStateOf(false) }
    val overview = remember(state.rows, state.totalActual) { BudgetOverview(state.rows, state.totalActual) }
    var filter by rememberSaveable { mutableStateOf(BudgetFilter.ACTIVE) }
    if (filter == BudgetFilter.ATTENTION && overview.attentionCount == 0 && !state.isLoading) {
        LaunchedEffect(Unit) { filter = BudgetFilter.ACTIVE }
    }
    if (state.isLoading) {
        AtharText(stringResource(R.string.plan_budget_loading), color = theme.colors.muted)
        return
    }

    if (choose) LimitPicker(overview, onDismiss = { choose = false }) {
        choose = false
        onClickRow(it)
    }
    fun records(bucket: BudgetBucket) = onEvent(PlanEvent.OpenEvidence(BudgetEvidenceRequest(ComparePanel.A, bucket)))
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PlanChoices(
            segments = listOf(
                AtharSegment(PlanPeriodKey.MONTH, stringResource(R.string.plan_period_month)),
                AtharSegment(PlanPeriodKey.MONTHS_3, stringResource(R.string.plan_period_months_3)),
                AtharSegment(PlanPeriodKey.YEAR, stringResource(R.string.plan_period_year)),
                AtharSegment(PlanPeriodKey.CUSTOM, stringResource(R.string.plan_period_custom)),
            ),
            selected = state.periodKey,
            onSelect = {
                if (it == PlanPeriodKey.CUSTOM) showCustomRange = true
                else onEvent(PlanEvent.SelectPeriod(it))
            },
        )
        if (state.periodKey == PlanPeriodKey.CUSTOM && state.customStart != null && state.customEnd != null) {
            CustomRangeBanner(
                start = state.customStart,
                end = state.customEnd,
                onEdit = { showCustomRange = true },
            )
        }
        BudgetHero(state, overview, periodLabel(state), onChoose = { choose = true },
            onSlice = { row -> records(row?.let { BudgetBucket.Category(it.category.id) } ?: BudgetBucket.Remainder) },
        ) { records(BudgetBucket.Total) }
        if (state.periodKey != PlanPeriodKey.MONTH) {
            AtharText(
                text = stringResource(
                    R.string.plan_target_caption_scaled,
                    "%.1f".format(java.util.Locale.ROOT, state.targetMultiplier),
                ),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
        }
        ComparisonSection(state, onEvent) { showCompareRange = true }
        if (state.rows.isEmpty()) {
            AtharEmptyState(stringResource(R.string.plan_empty_text), subtle = stringResource(R.string.plan_overview_empty))
        } else {
            BudgetCategories(state, overview, filter, { filter = it }, onChoose = { choose = true },
                onRecords = { records(BudgetBucket.Category(it.category.id)) }, onEdit = onClickRow)
        }
        if (!state.remainder.isZero() || state.remainderCount > 0) {
            RemainderRow(state.remainder, state.remainderCount) { records(BudgetBucket.Remainder) }
        }
    }

    if (showCustomRange) {
        CustomRangePickerSheet(
            initialStart = state.customStart,
            initialEnd = state.customEnd,
            onDismiss = { showCustomRange = false },
            onConfirm = { s, e ->
                onEvent(PlanEvent.SelectCustomRange(s, e))
                showCustomRange = false
            },
        )
    }

    if (showCompareRange) {
        CustomRangePickerSheet(
            initialStart = state.compareBStart,
            initialEnd = state.compareBEnd,
            onDismiss = { showCompareRange = false },
            onConfirm = { s, e ->
                onEvent(PlanEvent.SetCompareRange(s, e))
                showCompareRange = false
            },
        )
    }
}

@Composable
private fun CustomRangeBanner(start: LocalDate, end: LocalDate, onEdit: () -> Unit) {
    val theme = AtharTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(theme.shapes.card)
            .background(theme.colors.surface)
            .clickable(onClick = onEdit).heightIn(min = 56.dp)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtharText(
            text = stringResource(
                R.string.plan_custom_range_banner,
                start.toString(),
                end.toString(),
            ),
            style = theme.typography.caption,
            color = theme.colors.muted,
            modifier = Modifier.weight(1f),
        )
        AtharText(text = stringResource(R.string.plan_custom_range_banner_edit), style = theme.typography.caption, color = theme.colors.goldInk)
    }
}

private enum class CustomRangeError { INVALID, ORDER }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomRangePickerSheet(
    initialStart: LocalDate?,
    initialEnd: LocalDate?,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit,
) {
    val theme = AtharTheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var startText by remember { mutableStateOf(initialStart?.toString().orEmpty()) }
    var endText by remember { mutableStateOf(initialEnd?.toString().orEmpty()) }
    var error by remember { mutableStateOf<CustomRangeError?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = theme.shapes.sheet,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            AtharText(text = stringResource(R.string.plan_custom_range_title), style = theme.typography.headline)
            AtharText(
                text = stringResource(R.string.plan_custom_range_hint),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            AtharTextField(
                value = startText,
                onValueChange = { startText = it; error = null },
                label = stringResource(R.string.plan_custom_range_from),
                modifier = Modifier.fillMaxWidth(),
            )
            AtharTextField(
                value = endText,
                onValueChange = { endText = it; error = null },
                label = stringResource(R.string.plan_custom_range_to),
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let {
                val message = when (it) {
                    CustomRangeError.INVALID -> stringResource(R.string.plan_custom_range_error_invalid)
                    CustomRangeError.ORDER -> stringResource(R.string.plan_custom_range_error_order)
                }
                AtharText(text = message, style = theme.typography.caption, color = theme.colors.crimson)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(theme.shapes.pill)
                    .background(theme.colors.ink)
                    .clickable {
                        val s = runCatching { LocalDate.parse(AtharNumerals.toLatinDigits(startText.trim())) }.getOrNull()
                        val e = runCatching { LocalDate.parse(AtharNumerals.toLatinDigits(endText.trim())) }.getOrNull()
                        when {
                            s == null || e == null -> error = CustomRangeError.INVALID
                            !(s <= e) -> error = CustomRangeError.ORDER
                            else -> onConfirm(s, e)
                        }
                    }
                    .padding(theme.spacing.m),
                contentAlignment = Alignment.Center,
            ) {
                AtharText(text = stringResource(R.string.plan_custom_range_apply), style = theme.typography.headline, color = theme.colors.parchment)
            }
        }
    }
}

@Composable
private fun periodLabel(state: PlanState): String {
    val locale = currentUiLocale()
    return when (state.periodKey) {
        PlanPeriodKey.MONTH -> "${state.month.month.getDisplayName(java.time.format.TextStyle.FULL, locale)} ${state.month.year}"
        PlanPeriodKey.MONTHS_3 -> stringResource(R.string.plan_period_label_last_3_months)
        PlanPeriodKey.YEAR -> state.month.year.toString()
        PlanPeriodKey.CUSTOM -> stringResource(R.string.plan_period_custom)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetEditor(
    row: BudgetRow,
    saveStatus: TargetSaveStatus,
    onDismiss: () -> Unit,
    onSave: (Long?) -> Unit,
) {
    val theme = AtharTheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // WM032: editing always starts from the category's ORIGINAL monthly target (literal
    // currency), never from the scaled period projection shown on the row.
    val targetCurrency = row.category.monthlyTarget?.currency ?: row.actual.currency
    var amount by remember(row.category.id) {
        mutableStateOf(row.category.monthlyTarget?.amount?.toPlainString() ?: "")
    }
    var error by remember(row.category.id) { mutableStateOf<TargetInput.Reason?>(null) }
    val busy = saveStatus == TargetSaveStatus.SAVING
    var confirm by remember { mutableStateOf(false) }
    if (confirm) PlanConfirm(stringResource(R.string.plan_overview_confirm, row.label()),
        stringResource(R.string.plan_action_clear_target), { confirm = false }) {
        confirm = false
        if (!busy) onSave(null)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = theme.shapes.sheet,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            AtharText(
                text = "${row.label()}${stringResource(R.string.plan_target_editor_title_suffix)}",
                style = theme.typography.headline,
            )
            AtharAmountField(
                value = amount,
                onValueChange = { amount = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(R.string.plan_target_editor_amount_label),
            )
            AtharText(
                text = stringResource(R.string.plan_target_editor_currency_label, targetCurrency),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            if (saveStatus == TargetSaveStatus.FAILED || saveStatus == TargetSaveStatus.UNSUPPORTED_PRECISION) {
                AtharText(stringResource(if (saveStatus == TargetSaveStatus.UNSUPPORTED_PRECISION)
                    R.string.plan_budget_target_save_precision else R.string.plan_budget_target_save_error),
                    style = theme.typography.caption, color = theme.colors.crimson)
            }
            if (busy) AtharText(stringResource(R.string.plan_budget_saving), style = theme.typography.caption)
            error?.let { reason ->
                AtharText(
                    text = when (reason) {
                        TargetInput.Reason.FRACTIONAL -> stringResource(R.string.plan_target_error_fractional)
                        TargetInput.Reason.OVERFLOW -> stringResource(R.string.plan_target_error_overflow)
                        else -> stringResource(R.string.plan_target_error_invalid)
                    },
                    style = theme.typography.caption,
                    color = theme.colors.crimson,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SheetButton(
                    text = stringResource(R.string.plan_action_save),
                    background = theme.colors.ink,
                    textColor = theme.colors.parchment,
                    onClick = {
                        // WM032: malformed/overflow/fractional input shows an error and
                        // leaves the stored target untouched — a failed Save never
                        // degrades into a clear; Clear is the separate explicit action.
                        when (val parsed = BudgetTargetInput.parse(amount, targetCurrency)) {
                            is TargetInput.Valid -> if (!busy) onSave(parsed.minor)
                            is TargetInput.Invalid -> error = parsed.reason
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (row.category.monthlyTarget != null) SheetButton(
                    stringResource(R.string.plan_action_clear_target), theme.colors.surface3, theme.colors.crimson,
                    onClick = { if (!busy) confirm = true }, modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun PlanConfirm(title: String, action: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val theme = AtharTheme
    AlertDialog(onDismissRequest = onDismiss, containerColor = theme.colors.surface,
        title = { AtharText(title, style = theme.typography.title) },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SheetButton(stringResource(R.string.plan_overview_cancel), theme.colors.ink,
                    theme.colors.parchment, onDismiss, Modifier.fillMaxWidth())
                SheetButton(action, theme.colors.surface3, theme.colors.crimson, onConfirm, Modifier.fillMaxWidth())
            }
        })
}

@Composable
private fun ComparisonSection(state: PlanState, onEvent: (PlanEvent) -> Unit, onEditB: () -> Unit) {
    val theme = AtharTheme
    val comparison = state.comparison
    Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
        CompareToggleRow(
            enabled = state.compareEnabled,
            onToggle = { onEvent(PlanEvent.SetCompareEnabled(!state.compareEnabled)) },
        )
        if (!state.compareEnabled || comparison == null) return@Column
        AtharText(
            text = stringResource(
                R.string.plan_compare_panel_a,
                comparison.panelA.start.toString(),
                comparison.panelA.endInclusive.toString(),
            ),
            style = theme.typography.caption,
            color = theme.colors.muted,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            AtharText(
                text = stringResource(
                    R.string.plan_compare_panel_b,
                    comparison.panelB.start.toString(),
                    comparison.panelB.endInclusive.toString(),
                ),
                style = theme.typography.caption,
                color = theme.colors.muted,
                modifier = Modifier.weight(1f),
            )
            AtharText(
                text = stringResource(R.string.plan_compare_edit_b),
                style = theme.typography.caption,
                color = theme.colors.goldInk,
                modifier = Modifier.clickable(onClick = onEditB).heightIn(min = 48.dp).padding(vertical = 12.dp),
            )
        }
        fun open(panel: ComparePanel, bucket: BudgetBucket) =
            onEvent(PlanEvent.OpenEvidence(BudgetEvidenceRequest(panel, bucket)))
        CompareLine(
            label = stringResource(R.string.plan_compare_total),
            amountA = comparison.panelA.totalActual,
            amountB = comparison.panelB.totalActual,
            targetA = comparison.panelA.totalTarget,
            targetB = comparison.panelB.totalTarget,
            onOpenA = { open(ComparePanel.A, BudgetBucket.Total) },
            onOpenB = { open(ComparePanel.B, BudgetBucket.Total) },
        )
        val rowsA = comparison.panelA.rows.associateBy { it.category.id }
        val rowsB = comparison.panelB.rows.associateBy { it.category.id }
        val ids = rowsA.keys + rowsB.keys
        var showAllCategories by rememberSaveable { mutableStateOf(false) }
        val inactive = ids.count { id ->
            listOfNotNull(rowsA[id], rowsB[id]).all { it.actual.isZero() && it.target == null }
        }
        if (inactive > 0) TextButton(onClick = { showAllCategories = !showAllCategories }) {
            AtharText(stringResource(if (showAllCategories) R.string.plan_budget_hide_other_categories
                else R.string.plan_budget_show_other_categories, inactive), color = theme.colors.goldInk)
        }
        ids.forEach { id ->
            val rowA = rowsA[id]
            val rowB = rowsB[id]
            if (!showAllCategories && rowA?.actual?.isZero() != false && rowB?.actual?.isZero() != false &&
                rowA?.target == null && rowB?.target == null) return@forEach
            val label = (rowA ?: rowB)?.label() ?: return@forEach
            CompareLine(
                label = label,
                amountA = rowA?.actual ?: Money.zero(comparison.panelA.currency),
                amountB = rowB?.actual ?: Money.zero(comparison.panelB.currency),
                targetA = rowA?.target,
                targetB = rowB?.target,
                onOpenA = { open(ComparePanel.A, BudgetBucket.Category(id)) },
                onOpenB = { open(ComparePanel.B, BudgetBucket.Category(id)) },
            )
        }
        CompareLine(
            label = stringResource(R.string.plan_compare_remainder),
            amountA = comparison.panelA.remainder,
            amountB = comparison.panelB.remainder,
            onOpenA = { open(ComparePanel.A, BudgetBucket.Remainder) },
            onOpenB = { open(ComparePanel.B, BudgetBucket.Remainder) },
        )
    }
}

@Composable
private fun CompareToggleRow(enabled: Boolean, onToggle: () -> Unit) {
    val theme = AtharTheme
    AtharSettingRow(AtharIcon.Swap, AtharTint.Teal,
        title = stringResource(if (enabled) R.string.plan_compare_toggle_on else R.string.plan_compare_toggle_off),
        modifier = Modifier.clip(theme.shapes.group).background(theme.colors.surface),
        switchState = enabled, onSwitch = { onToggle() })
}

@Composable
private fun CompareLine(
    label: String,
    amountA: Money,
    amountB: Money,
    targetA: Money? = null,
    targetB: Money? = null,
    onOpenA: () -> Unit,
    onOpenB: () -> Unit,
) {
    val theme = AtharTheme
    Column(Modifier.fillMaxWidth().clip(theme.shapes.card).background(theme.colors.surface).padding(14.dp)) {
        AtharText(label, style = theme.typography.headline)
        CompareAmount(stringResource(R.string.plan_compare_label_a), amountA, targetA, onOpenA)
        CompareAmount(stringResource(R.string.plan_compare_label_b), amountB, targetB, onOpenB)
    }
}

@Composable
private fun CompareAmount(label: String, actual: Money, target: Money?, onOpen: () -> Unit) {
    val theme = AtharTheme
    Row(Modifier.fillMaxWidth().heightIn(min = MinTouchTarget).clickable(onClick = onOpen),
        verticalAlignment = Alignment.CenterVertically) {
        AtharText(label, Modifier.weight(1f), theme.typography.caption, theme.colors.muted)
        Column(horizontalAlignment = Alignment.End) {
            AtharNumber(actual)
            if (target != null) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AtharText(stringResource(R.string.plan_budget_target_label), style = theme.typography.caption, color = theme.colors.muted)
                AtharNumber(target, color = theme.colors.muted)
            }
        }
    }
}

@Composable
private fun RemainderRow(remainder: Money, count: Int, onClick: () -> Unit) {
    val theme = AtharTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(theme.shapes.card)
            .background(theme.colors.surface)
            .clickable(onClick = onClick).heightIn(min = 60.dp)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtharText(
            text = stringResource(R.string.plan_compare_uncategorized_count, count),
            style = theme.typography.caption,
            color = theme.colors.muted,
            modifier = Modifier.weight(1f),
        )
        AtharNumber(money = remainder)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvidenceSheet(evidence: BudgetEvidence, label: String?, onDismiss: () -> Unit) {
    val theme = AtharTheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = theme.shapes.sheet,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.s),
        ) {
            AtharText(text = label ?: stringResource(R.string.plan_evidence_title), style = theme.typography.title)
            AtharText(
                text = stringResource(
                    R.string.plan_evidence_scope,
                    evidence.start.toString(),
                    evidence.endInclusive.toString(),
                    evidence.currency,
                ),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            AtharNumber(money = evidence.total, landmark = true)
            if (evidence.records.isEmpty()) {
                AtharEmptyState(
                    text = stringResource(R.string.plan_evidence_empty),
                    subtle = "",
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                    items(evidence.records, key = { it.id }) { tx -> EvidenceRecordRow(tx = tx) }
                }
            }
            SheetButton(
                text = stringResource(R.string.plan_evidence_close),
                background = theme.colors.divider,
                textColor = theme.colors.ink,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun EvidenceRecordRow(tx: Transaction) {
    val theme = AtharTheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(theme.shapes.tile).background(theme.colors.surface).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AtharText(text = tx.merchant.ifBlank { stringResource(R.string.plan_budget_transaction) }, style = theme.typography.body)
            AtharText(text = tx.date.toString(), style = theme.typography.caption, color = theme.colors.muted)
        }
        AtharNumber(money = tx.amount)
    }
}

@Composable
private fun SheetButton(
    text: String,
    background: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AtharTheme
    Box(
        modifier = modifier
            .clip(theme.shapes.pill)
            .background(background)
            .clickable(onClick = onClick)
            .padding(theme.spacing.m),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(text = text, style = theme.typography.headline, color = textColor)
    }
}
