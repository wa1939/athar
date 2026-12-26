package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.R
import com.athar.core.designsystem.theme.AtharTheme

/**
 * Income vs spending as one proportional bar with a legend — the canopy's second read
 * after the landmark figure. Cream = income, dark = spending; both legends in [AtharColors.heroSub].
 * Amounts are pre-formatted strings so the caller owns money policy (Latin digits, LTR isolation).
 *
 * Legends sit at the row's two ends as wrap-content items once the fit check says the pair goes
 * side by side; equal weights would halve the row and ellipsize a label wider than half of it even
 * though the pair fits. When the pair no longer fits (narrow width, large font scale) they stack.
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
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val legendStyle = theme.typography.caption
    val legendChrome = with(density) { (LEGEND_DOT + LEGEND_DOT_GAP + LEGEND_ROW_GAP).toPx() }
    val needed = remember(incomeLabel, expenseLabel, legendStyle, density) {
        legendChrome + measurer.measure(AnnotatedString(incomeLabel), legendStyle, maxLines = 1, softWrap = false).size.width +
            measurer.measure(AnnotatedString(expenseLabel), legendStyle, maxLines = 1, softWrap = false).size.width
    }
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
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            if (needed > constraints.maxWidth) {
                Column(verticalArrangement = Arrangement.spacedBy(LEGEND_STACK_GAP)) {
                    LegendItem(color = barIncome, label = incomeLabel, text = text, style = legendStyle)
                    LegendItem(color = barExpense, label = expenseLabel, text = text, style = legendStyle, modifier = Modifier.align(Alignment.End))
                }
            } else {
                // The fit check above guarantees both items fit: wrap-content at the row's ends, no weights
                // (a weight(1f) half ellipsized an asymmetric label wider than W/2 − its dot and gap).
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LegendItem(color = barIncome, label = incomeLabel, text = text, style = legendStyle)
                    LegendItem(color = barExpense, label = expenseLabel, text = text, style = legendStyle)
                }
            }
        }
    }
}

private val LEGEND_DOT = 8.dp
private val LEGEND_DOT_GAP = 7.dp
private val LEGEND_ROW_GAP = 16.dp
private val LEGEND_STACK_GAP = 4.dp

@Composable
private fun LegendItem(color: Color, label: String, text: Color, style: TextStyle, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LEGEND_DOT_GAP)) {
        Box(Modifier.size(LEGEND_DOT).clip(CircleShape).background(color))
        Text(text = label, style = style, color = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Design-system strings for the split bar (reuses the chart legend copy). */
@Composable
fun splitBarLabels(): Pair<String, String> =
    stringResource(R.string.chart_pair_income) to stringResource(R.string.chart_pair_expense)
