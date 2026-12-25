package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.R
import com.athar.core.designsystem.theme.AtharTheme

/**
 * Income vs spending as one proportional bar with a legend — the canopy's second read
 * after the landmark figure. Cream = income, dark = spending; both legends in [AtharColors.heroSub].
 * Amounts are pre-formatted strings so the caller owns money policy (Latin digits, LTR isolation).
 */
@Composable
fun AtharSplitBar(
    incomeFraction: Float,
    incomeLabel: String,
    expenseLabel: String,
    modifier: Modifier = Modifier,
    onCanopy: Boolean = true,
    empty: Boolean = false,
) {
    val theme = AtharTheme
    val fraction = incomeFraction.coerceIn(0f, 1f)
    val text = if (onCanopy) theme.colors.heroSub else theme.colors.ink
    val barIncome = if (onCanopy) theme.colors.heroInk else theme.colors.olive
    val barExpense = if (onCanopy) Color.Black.copy(alpha = 0.28f) else theme.colors.ember
    val track = if (onCanopy) Color.Black.copy(alpha = 0.12f) else theme.colors.surface3
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(track),
        ) {
            Row(Modifier.fillMaxWidth().fillMaxHeight()) {
                if (empty) Unit else if (fraction > 0f) Box(Modifier.weight(fraction).fillMaxHeight().background(barIncome))
                if (fraction < 1f) Box(Modifier.weight(1f - fraction).fillMaxHeight().background(barExpense))
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendItem(color = barIncome, label = incomeLabel, text = text, alignEnd = false)
            LegendItem(color = barExpense, label = expenseLabel, text = text, alignEnd = true)
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, text: Color, alignEnd: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, style = AtharTheme.typography.caption, color = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Design-system strings for the split bar (reuses the chart legend copy). */
@Composable
fun splitBarLabels(): Pair<String, String> =
    stringResource(R.string.chart_pair_income) to stringResource(R.string.chart_pair_expense)
