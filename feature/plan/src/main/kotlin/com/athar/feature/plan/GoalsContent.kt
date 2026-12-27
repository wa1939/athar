package com.athar.feature.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import com.athar.core.designsystem.component.AtharSegment
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharRingGauge
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.display.AtharNumerals
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.MinTouchTarget
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.solid
import com.athar.feature.plan.goals.GoalScenarioCard
import com.athar.feature.plan.goals.SavedGoalCompareCard
import com.athar.feature.plan.goals.SavedGoalsCard
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

@Composable
fun GoalsContent(viewModel: GoalsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<GoalTarget?>(null) }
    val theme = AtharTheme

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        var scenarios by rememberSaveable { mutableStateOf(false) }
        PlanChoices(listOf(
            AtharSegment(false, stringResource(R.string.plan_goal_targets)),
            AtharSegment(true, stringResource(R.string.plan_goal_models)),
        ), scenarios, onSelect = { scenarios = it })
        if (!scenarios) {
            SavingsRateCard(
                state = state,
                onClick = { editing = GoalTarget.SAVINGS_RATE },
            )
            EmergencyFundCard(
                state = state,
                onClick = { editing = GoalTarget.EMERGENCY_FUND },
            )
            // Scope disclosure: the card totals above are literal in the loaded display
            // currency only; foreign-currency amounts are excluded, never converted.
            if (!state.isLoading) {
                CurrencyScopeNote(currency = state.currency, excluded = state.excludedCurrencies)
            }
        } else {
            GoalScenarioCard(state = state, onEvent = viewModel::onEvent)
            SavedGoalsCard(state = state, onEvent = viewModel::onEvent)
            // Conditional side-by-side: only while a saved-vs-current comparison snapshot
            // is open; any edit/reset/load/currency change discards it in the ViewModel.
            state.savedGoalCompare?.let { compare ->
                SavedGoalCompareCard(compare = compare, onEvent = viewModel::onEvent)
            }
        }
    }

    editing?.let { target ->
        GoalTargetSheet(
            target = target,
            state = state,
            onDismiss = { editing = null },
            onSave = { value ->
                when (target) {
                    GoalTarget.SAVINGS_RATE -> viewModel.onEvent(GoalsEvent.SetSavingsRateTarget(value))
                    GoalTarget.EMERGENCY_FUND -> viewModel.onEvent(GoalsEvent.SetEmergencyFundTarget(value))
                }
                editing = null
            },
        )
    }
}

@Composable
private fun SavingsRateCard(
    state: GoalsState,
    onClick: () -> Unit,
) {
    val theme = AtharTheme
    val percent = state.savingsRatePercent
    GoalCard(
        title = stringResource(R.string.plan_goals_savings_title),
        headline = if (state.isLoading || percent == null) {
            stringResource(R.string.plan_goals_not_available)
        } else {
            stringResource(R.string.plan_goals_percent_value, percent.formatOne())
        },
        target = stringResource(R.string.plan_goals_savings_target, state.savingsRateTargetPercent),
        progress = state.savingsRateProgress,
        progressColor = if (state.savingsRateProgress >= 1f) theme.colors.olive else theme.colors.ember,
        icon = AtharIcon.Trends,
        tint = AtharTint.Olive,
        showProgress = !state.isLoading,
        onClick = onClick,
    ) {
        if (state.isLoading) {
            // While loading, the zero-initialized amounts are not settled facts.
            LoadingFiguresNote()
        } else {
            MoneyMetricRow(label = stringResource(R.string.plan_goals_monthly_income), money = state.monthlyIncome)
            MoneyMetricRow(label = stringResource(R.string.plan_goals_monthly_expense), money = state.monthlyExpense)
            MoneyMetricRow(
                label = stringResource(R.string.plan_goals_monthly_savings),
                money = state.monthlySavings,
                color = if (state.monthlySavings.isNegative()) theme.colors.goldInk else theme.colors.olive,
            )
        }
    }
}

@Composable
private fun EmergencyFundCard(
    state: GoalsState,
    onClick: () -> Unit,
) {
    val theme = AtharTheme
    GoalCard(
        title = stringResource(R.string.plan_goals_emergency_title),
        headline = when {
            state.isLoading -> stringResource(R.string.plan_goals_not_available)
            // No dated certified balance: coverage is withheld, never a "0 months" claim.
            !state.liquidityCertified -> stringResource(R.string.plan_goals_emergency_covered_withheld)
            state.emergencyMonthsCovered != null ->
                stringResource(R.string.plan_goals_months_value, state.emergencyMonthsCovered.formatOne())
            else -> stringResource(R.string.plan_goals_no_monthly_burn)
        },
        target = stringResource(R.string.plan_goals_emergency_target, state.emergencyFundTargetMonths),
        progress = state.emergencyFundProgress,
        progressColor = if (state.emergencyFundProgress >= 1f) theme.colors.olive else theme.colors.ember,
        icon = AtharIcon.Bank,
        tint = AtharTint.Terra,
        showProgress = !state.isLoading && state.liquidityCertified,
        onClick = onClick,
    ) {
        if (state.isLoading) {
            LoadingFiguresNote()
        } else if (!state.liquidityCertified) {
            AtharText(
                text = stringResource(R.string.plan_goals_liquidity_withheld),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            MoneyMetricRow(label = stringResource(R.string.plan_goals_monthly_expense), money = state.monthlyExpense)
            MoneyMetricRow(label = stringResource(R.string.plan_goals_emergency_target_amount), money = state.emergencyTargetAmount)
        } else {
            MoneyMetricRow(label = stringResource(R.string.plan_goals_liquid_balance), money = state.liquidBalance)
            MoneyMetricRow(label = stringResource(R.string.plan_goals_monthly_expense), money = state.monthlyExpense)
            MoneyMetricRow(label = stringResource(R.string.plan_goals_emergency_target_amount), money = state.emergencyTargetAmount)
        }
    }
}

/**
 * Aurum goal card: a tinted, illustrated header (watermark icon + progress ring) over the
 * target line, rail and metrics. Header reads title · headline · ring; the body keeps the
 * exact money metrics untouched.
 */
@Composable
private fun GoalCard(
    title: String,
    headline: String,
    target: String,
    progress: Float,
    progressColor: androidx.compose.ui.graphics.Color,
    icon: AtharIcon,
    tint: AtharTint,
    showProgress: Boolean = true,
    onClick: () -> Unit,
    metrics: @Composable ColumnScope.() -> Unit,
) {
    val theme = AtharTheme
    // Percent sign by language (Arabic ٪, otherwise %) — never what DecimalFormatSymbols infers from the tag.
    val percent = AtharNumerals.percentSign(currentUiLocale())
    val ringLabel = if (showProgress) "${(progress.coerceIn(0f, 1f) * 100f).roundToInt()}$percent" else ""
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(theme.shapes.card)
            .background(theme.colors.surface)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(tint.container(theme.colors), theme.colors.surface),
                        start = Offset.Zero,
                        end = Offset(640f, 300f),
                    ),
                ),
        ) {
            Icon(
                icon.image,
                contentDescription = null,
                tint = tint.solid(theme.colors).copy(alpha = 0.16f),
                modifier = Modifier
                    .size(104.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-22).dp, y = 14.dp),
            )
            Row(
                modifier = Modifier.padding(horizontal = theme.spacing.l, vertical = theme.spacing.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.m),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
                    AtharText(text = title, style = theme.typography.caption, color = theme.colors.muted)
                    val headlineStyle = if (icon == AtharIcon.Trends && showProgress && headline.any { it.isDigit() }) {
                        theme.typography.moneyLandmark.copy(fontSize = 42.sp, lineHeight = 50.sp)
                    } else theme.typography.headline
                    AtharText(text = headline, style = headlineStyle, color = theme.colors.ink)
                }
                // Withheld progress (no certified balance) shows an empty ring, never a full one.
                AtharRingGauge(progress = if (showProgress) progress else 0f, label = ringLabel, color = progressColor, size = 64.dp, stroke = 7.dp)
            }
        }
        Column(
            modifier = Modifier.padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.s),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AtharText(target, Modifier.weight(1f), theme.typography.caption, theme.colors.muted)
                AtharText(stringResource(R.string.plan_overview_edit), style = theme.typography.caption, color = theme.colors.goldInk)
            }
            if (showProgress) {
                ProgressRail(progress = progress, color = progressColor)
            }
            metrics()
        }
    }
}

@Composable
private fun ProgressRail(progress: Float, color: androidx.compose.ui.graphics.Color) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(theme.colors.divider),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color),
        )
    }
}

@Composable
private fun MoneyMetricRow(
    label: String,
    money: Money,
    color: androidx.compose.ui.graphics.Color = AtharTheme.colors.ink,
) {
    val theme = AtharTheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        AtharText(label, Modifier.weight(1f), theme.typography.caption, theme.colors.muted)
        AtharNumber(money = money, color = color)
    }
}

private enum class GoalTarget {
    SAVINGS_RATE,
    EMERGENCY_FUND,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalTargetSheet(
    target: GoalTarget,
    state: GoalsState,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    val theme = AtharTheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val config = when (target) {
        GoalTarget.SAVINGS_RATE -> TargetConfig(
            title = stringResource(R.string.plan_goals_edit_savings_title),
            label = stringResource(R.string.plan_goals_edit_savings_label),
            initialValue = state.savingsRateTargetPercent,
            range = 0..100,
            error = stringResource(R.string.plan_goals_edit_savings_error),
        )
        GoalTarget.EMERGENCY_FUND -> TargetConfig(
            title = stringResource(R.string.plan_goals_edit_emergency_title),
            label = stringResource(R.string.plan_goals_edit_emergency_label),
            initialValue = state.emergencyFundTargetMonths,
            range = 1..120,
            error = stringResource(R.string.plan_goals_edit_emergency_error),
        )
    }
    var value by remember(target) { mutableStateOf(config.initialValue.toString()) }
    var error by remember(target) { mutableStateOf(false) }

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
            AtharText(text = config.title, style = theme.typography.headline)
            AtharTextField(
                value = value,
                onValueChange = { value = it; error = false },
                label = config.label,
                modifier = Modifier.fillMaxWidth(),
                keyboardType = KeyboardType.Number,
                isError = error,
                supportingText = if (error) config.error else null,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget)
                    .clip(theme.shapes.pill)
                    .background(theme.colors.ink)
                    .clickable {
                        val parsed = value.trim().toIntOrNull()
                        if (parsed == null || parsed !in config.range) {
                            error = true
                        } else {
                            onSave(parsed)
                        }
                    }
                    .padding(theme.spacing.m),
                contentAlignment = Alignment.Center,
            ) {
                AtharText(text = stringResource(R.string.plan_action_save), style = theme.typography.headline, color = theme.colors.parchment)
            }
        }
    }
}

private data class TargetConfig(
    val title: String,
    val label: String,
    val initialValue: Int,
    val range: IntRange,
    val error: String,
)

private fun BigDecimal.formatOne(): String =
    setScale(1, RoundingMode.HALF_EVEN).stripTrailingZeros().toPlainString()
