package com.athar.feature.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.AtharGroupCard
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharSegment
import com.athar.core.designsystem.component.AtharSettingRow
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.content
import java.math.RoundingMode

@Composable
internal fun <T> PlanChoices(
    segments: List<AtharSegment<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AtharTheme
    Row(modifier.horizontalScroll(rememberScrollState()).selectableGroup()
        .clip(theme.shapes.pill).background(theme.colors.surface3).padding(3.dp)) {
        segments.forEach { segment ->
            val active = selected == segment.value
            Box(Modifier.clip(theme.shapes.pill)
                .then(if (active) Modifier.background(theme.colors.surface) else Modifier)
                .selectable(active, role = Role.Tab, onClick = { onSelect(segment.value) })
                .heightIn(min = 48.dp).padding(horizontal = 11.dp), contentAlignment = Alignment.Center) {
                AtharText(segment.labelAr, style = theme.typography.body,
                    color = if (active) theme.colors.goldInk else theme.colors.ink)
            }
        }
    }
}

@Composable
internal fun BudgetRow.label(): String = if (currentUiLocale().language == "ar") {
    category.nameAr.ifBlank { category.name }
} else category.name.ifBlank { category.nameAr }

@Composable
internal fun BudgetHero(state: PlanState, overview: BudgetOverview, period: String, onChoose: () -> Unit,
    onSlice: (BudgetRow?) -> Unit, onOpen: () -> Unit) {
    val theme = AtharTheme
    val c = theme.colors
    Column(Modifier.fillMaxWidth().clip(theme.shapes.group)
        .background(Brush.verticalGradient(listOf(AtharTint.Gold.container(c), c.surface, c.surface)))
        .padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AtharText(stringResource(R.string.plan_budget_actual), Modifier.weight(1f), theme.typography.headline)
            AtharText(period, style = theme.typography.caption, color = c.goldInk)
        }
        Box(Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(R.string.plan_budget_show_records), onClick = onOpen)) {
            AtharNumber(state.totalActual, landmark = true)
        }
        BudgetRing(state, onSlice)
        if (overview.hasLimits) {
            PlanMeter(overview.covered, state.totalTarget)
            BudgetMetric(R.string.plan_overview_covered, overview.covered)
            BudgetMetric(R.string.plan_budget_target_total, state.totalTarget)
            val left = overview.remaining
            BudgetMetric(if (left.isNegative()) R.string.plan_overview_over else R.string.plan_overview_remaining,
                if (left.isNegative()) -left else left, highlight = true)
            if (!overview.outside.isZero()) BudgetMetric(R.string.plan_overview_outside, overview.outside)
        } else if (state.rows.isNotEmpty()) {
            AtharText(stringResource(R.string.plan_overview_start), style = theme.typography.body)
        }
        if (!overview.hasLimits && state.rows.isNotEmpty()) {
            Box(Modifier.fillMaxWidth().clip(theme.shapes.pill).background(c.ink)
                .clickable(role = Role.Button, onClick = onChoose).heightIn(min = 50.dp), contentAlignment = Alignment.Center) {
                AtharText(stringResource(R.string.plan_overview_add), style = theme.typography.headline, color = c.parchment)
            }
        }
        Row(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onOpen),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AtharText(stringResource(R.string.plan_budget_currency_scope, state.totalActual.currency),
                Modifier.weight(1f), theme.typography.caption, c.muted)
            AtharText(stringResource(R.string.plan_budget_show_records), style = theme.typography.caption, color = c.goldInk)
            Icon(AtharIcon.ChevronForward.image, null, tint = c.goldInk, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun BudgetMetric(label: Int, amount: Money, highlight: Boolean = false) {
    val theme = AtharTheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AtharText(stringResource(label), Modifier.weight(1f), theme.typography.caption, theme.colors.muted)
        AtharNumber(amount, color = if (highlight) theme.colors.goldInk else theme.colors.ink)
    }
}

@Composable
internal fun PlanMeter(value: Money, total: Money) {
    val theme = AtharTheme
    val fraction = if (total.isPositive()) value.amount.divide(total.amount, 5, RoundingMode.DOWN)
        .toFloat().coerceIn(0f, 1f) else 0f
    Box(Modifier.fillMaxWidth().height(7.dp).clip(theme.shapes.pill).background(theme.colors.surface3)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).clip(theme.shapes.pill).background(theme.colors.ember))
    }
}

@Composable
internal fun BudgetCategories(
    state: PlanState,
    overview: BudgetOverview,
    filter: BudgetFilter,
    onFilter: (BudgetFilter) -> Unit,
    onChoose: () -> Unit,
    onRecords: (BudgetRow) -> Unit,
    onEdit: (BudgetRow) -> Unit,
) {
    val theme = AtharTheme
    var search by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val rows = remember(overview, filter, query) { overview.visible(filter, query) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AtharText(stringResource(R.string.plan_overview_categories), Modifier.weight(1f), theme.typography.title)
            if (overview.hasLimits) IconButton(onClick = onChoose) {
                Icon(AtharIcon.Target.image, stringResource(R.string.plan_overview_manage), tint = theme.colors.goldInk)
            }
            IconButton(onClick = { search = !search; query = "" }) {
                Icon(if (search) AtharIcon.Close.image else AtharIcon.Search.image,
                    stringResource(if (search) R.string.plan_overview_clear else R.string.plan_overview_search),
                    tint = theme.colors.ink)
            }
        }
        if (search) AtharTextField(query, { query = it }, stringResource(R.string.plan_overview_search), Modifier.fillMaxWidth())
        if (overview.hasActivity) {
            PlanChoices(buildList {
                add(AtharSegment(BudgetFilter.ACTIVE, stringResource(R.string.plan_overview_active)))
                add(AtharSegment(BudgetFilter.ALL, stringResource(R.string.plan_overview_all)))
                if (overview.attentionCount > 0) add(AtharSegment(BudgetFilter.ATTENTION,
                    stringResource(R.string.plan_overview_attention) + " · ${overview.attentionCount}"))
            }, filter, onFilter)
        }
        if (rows.isEmpty()) AtharText(stringResource(R.string.plan_overview_nothing))
        else AtharGroupCard(rowCount = rows.size) { i ->
            val row = rows[i]
            key(row.category.id) { CategoryLine(state, row, { onRecords(row) }, { onEdit(row) }) }
        }
    }
}

@Composable
private fun CategoryLine(state: PlanState, row: BudgetRow, onRecords: () -> Unit, onEdit: () -> Unit) {
    val theme = AtharTheme
    val c = theme.colors
    val name = row.label()
    val tint = when (row.limit) {
        LimitState.Healthy -> AtharTint.Olive
        LimitState.None -> AtharTint.Slate
        else -> AtharTint.Gold
    }
    val action = stringResource(if (row.category.monthlyTarget == null) R.string.plan_overview_set else R.string.plan_budget_edit_target)
    Row(Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(R.string.plan_budget_show_records), onClick = onRecords)
        .padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(38.dp).clip(theme.shapes.tile).background(tint.container(c)), contentAlignment = Alignment.Center) {
            AtharText(name.take(1), style = theme.typography.headline, color = tint.content(c))
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AtharText(name, Modifier.weight(1f), theme.typography.headline)
                AtharNumber(row.actual)
            }
            if (row.target != null) {
                Spacer(Modifier.height(8.dp))
                PlanMeter(row.actual, row.target)
                Spacer(Modifier.height(6.dp))
                BudgetMetric(R.string.plan_budget_target_label, row.target)
                val today = state.today
                val month = state.period as? com.athar.core.common.time.Period.Month
                if (today != null && month != null && state.periodKey == PlanPeriodKey.MONTH) {
                    row.dailyLimit(month, today)?.let { amount ->
                        val days = month.endExclusive.toEpochDays() - today.toEpochDays()
                        Spacer(Modifier.height(6.dp))
                        AtharText(if (days == 1) stringResource(R.string.plan_last_day)
                            else stringResource(R.string.plan_daily, days.toString()),
                            style = theme.typography.caption, color = c.muted)
                        AtharNumber(amount, color = c.goldInk)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Column(Modifier.weight(1f)) {
                    val variance = row.variance
                    if (variance != null) {
                        AtharText(stringResource(when {
                            row.isOver -> R.string.plan_limit_over
                            row.limit == LimitState.Tight -> R.string.plan_limit_tight
                            else -> R.string.plan_overview_remaining_short
                        }), style = theme.typography.caption, color = tint.content(c))
                        AtharNumber(if (variance.isNegative()) -variance else variance, color = tint.content(c))
                    } else {
                        val foreign = row.category.monthlyTarget
                        AtharText(if (foreign == null) stringResource(R.string.plan_budget_limit_none)
                            else stringResource(R.string.plan_overview_foreign, foreign.currency),
                            style = theme.typography.caption, color = c.muted)
                    }
                }
                Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClickLabel = "$action · $name", onClick = onEdit),
                    contentAlignment = Alignment.Center) {
                    AtharText(action, Modifier.clip(theme.shapes.pill).background(AtharTint.Gold.container(c))
                        .padding(horizontal = 12.dp, vertical = 6.dp), theme.typography.caption, c.goldInk)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LimitPicker(overview: BudgetOverview, onDismiss: () -> Unit, onEdit: (BudgetRow) -> Unit) {
    val theme = AtharTheme
    var query by rememberSaveable { mutableStateOf("") }
    val rows = remember(overview, query) { overview.visible(BudgetFilter.ALL, query) }
    ModalBottomSheet(onDismissRequest = onDismiss, shape = theme.shapes.sheet,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = theme.colors.parchment) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).imePadding().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AtharText(stringResource(R.string.plan_overview_choose), style = theme.typography.title)
            AtharTextField(query, { query = it }, stringResource(R.string.plan_overview_search), Modifier.fillMaxWidth())
            if (rows.isEmpty()) AtharText(stringResource(R.string.plan_overview_nothing))
            LazyColumn(Modifier.weight(1f).clip(theme.shapes.group).background(theme.colors.surface)) {
                items(rows, key = { it.category.id }) { row ->
                    AtharSettingRow(AtharIcon.Tag, AtharTint.Gold, row.label(),
                        subtitle = stringResource(if (row.category.monthlyTarget == null) R.string.plan_overview_set
                            else R.string.plan_budget_edit_target), onClick = { onEdit(row) })
                }
            }
        }
    }
}
