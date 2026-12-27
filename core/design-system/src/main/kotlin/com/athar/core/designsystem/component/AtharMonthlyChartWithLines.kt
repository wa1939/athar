package com.athar.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.athar.core.common.money.Money
import com.athar.core.designsystem.R
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import java.math.BigDecimal
import java.time.YearMonth
import kotlin.math.roundToInt

/**
 * Monthly bars with optional horizontal overlays: a budget-target line (solid) and a
 * computed average line (dashed). Mirrors TMOAP's "Income / Expenses / Savings by Month"
 * dashboard charts where each panel shows monthly bars + budget target + average.
 *
 * Bar color is configurable so the same component renders the olive income chart, the
 * ember expense chart, and the ink savings chart with a single API.
 */
@Composable
fun AtharMonthlyChartWithLines(
    bars: List<AtharMonthlyBar>,
    modifier: Modifier = Modifier,
    barColor: Color,
    targetLine: Money? = null,
    averageLine: Money? = null,
    maxHeight: Dp = 160.dp,
    /** Selection only: dragging must not open a sheet. */
    onBarClick: ((YearMonth) -> Unit)? = null,
    /** Optional externally-owned selection; without it selection is internal + saveable. */
    selectedMonth: YearMonth? = null,
) {
    val theme = AtharTheme
    if (bars.isEmpty()) return
    // Money stays BigDecimal until the final 0f..1f projection inside the geometry helper.
    val values = bars.map { it.amount.amount } +
        listOfNotNull(targetLine, averageLine).map { it.amount }
    val range = AtharMonthlyChartGeometry.rangeOf(values)
    val locale = currentUiLocale()
    var internalSelected by rememberSaveable { mutableStateOf<Long?>(null) }
    val effectiveSelected: YearMonth? = selectedMonth
        ?: internalSelected?.let(AtharMonthlyChartGeometry::decodeEpochMonth)
        ?: bars.last().month

    val mutedColor = theme.colors.muted
    val inkColor = theme.colors.ink
    val dividerColor = theme.colors.divider
    // Series-level description for TalkBack: span, count, optional target/average
    // lines, and the selected point's real recorded identity (exact month + exact
    // amount — never an interpolation or an invented value).
    val join = stringResource(R.string.chart_series_join)
    val selectedBar = effectiveSelected?.let { selected ->
        bars.firstOrNull { it.month == selected }
    }
    val seriesDescription = buildString {
        append(
            stringResource(
                R.string.chart_series_a11y,
                AtharMonthlyChartGeometry.monthLabel(bars.first().month, locale),
                AtharMonthlyChartGeometry.monthLabel(bars.last().month, locale),
                bars.size,
            ),
        )
        targetLine?.let {
            append(join)
            append(
                stringResource(
                    R.string.chart_series_target_a11y,
                    AtharMonthlyChartGeometry.amountLabel(it.amount, it.currency, locale),
                ),
            )
        }
        averageLine?.let {
            append(join)
            append(
                stringResource(
                    R.string.chart_series_average_a11y,
                    AtharMonthlyChartGeometry.amountLabel(it.amount, it.currency, locale),
                ),
            )
        }
        selectedBar?.let {
            append(join)
            append(
                stringResource(
                    R.string.chart_series_selected_a11y,
                    AtharMonthlyChartGeometry.monthLabel(it.month, locale),
                    AtharMonthlyChartGeometry.amountLabel(
                        it.amount.amount,
                        it.amount.currency,
                        locale,
                    ),
                ),
            )
        }
    }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val index = bars.indexOf(selectedBar).coerceAtLeast(0)
    // Keep the gesture alive when the selected month recomposes its parent.
    val select by rememberUpdatedState<(Int) -> Unit> { i ->
        val month = bars[i].month
        internalSelected = AtharMonthlyChartGeometry.encodeEpochMonth(month)
        onBarClick?.invoke(month)
    }
    Column(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth()
                .semantics {
                    contentDescription = seriesDescription
                    if (bars.size > 1) {
                        progressBarRangeInfo = ProgressBarRangeInfo(
                            index.toFloat(), 0f..bars.lastIndex.toFloat(), bars.size - 2,
                        )
                        setProgress { requested ->
                            val next = requested.roundToInt().coerceIn(bars.indices)
                            if (next != index) select(next)
                            next != index
                        }
                    }
                }
                .pointerInput(bars.size, rtl) {
                    detectTapGestures { point ->
                        AtharMonthlyChartGeometry.slotAt(point.x, size.width, bars.size, rtl)?.let(select)
                    }
                }
                .pointerInput(bars.size, rtl) {
                    fun scrub(x: Float) {
                        AtharMonthlyChartGeometry.slotAt(x, size.width, bars.size, rtl)?.let(select)
                    }
                    detectHorizontalDragGestures(onDragStart = { scrub(it.x) }) { change, _ ->
                        change.consume()
                        scrub(change.position.x)
                    }
                },
        ) {
            Canvas(Modifier.fillMaxWidth().height(maxHeight)) {
                val slot = size.width / bars.size
                val inset = 6.dp.toPx()
                val plot = (size.height - 2 * inset).coerceAtLeast(0f)
                fun y(value: BigDecimal) = inset + plot * range.fractionOf(value)
                fun rule(value: BigDecimal, color: Color, effect: PathEffect? = null) {
                    drawLine(color, Offset(0f, y(value)), Offset(size.width, y(value)),
                        strokeWidth = 1.dp.toPx(), pathEffect = effect)
                }
                val zero = y(BigDecimal.ZERO)
                rule(BigDecimal.ZERO, dividerColor)
                bars.forEachIndexed { i, bar ->
                    val x = slot * ((if (rtl) bars.lastIndex - i else i) + 0.5f)
                    val active = index == i
                    if (active) {
                        drawRoundRect(barColor.copy(alpha = 0.12f), Offset(x - slot * 0.48f, 0f),
                            Size(slot * 0.96f, size.height), CornerRadius(slot * 0.4f))
                    }
                    val amount = bar.amount.amount
                    val valueY = y(amount)
                    val height = kotlin.math.abs(valueY - zero)
                    val color = if (active) barColor else barColor.copy(alpha = 0.52f)
                    val width = minOf(slot * 0.62f, 24.dp.toPx())
                    when {
                        amount.signum() == 0 -> Unit
                        // Preserve a linear scale. Mark subpixel activity without inventing a bar.
                        height < 2.dp.toPx() -> drawCircle(color, 2.dp.toPx(),
                            Offset(x, zero - amount.signum() * 2.dp.toPx()))
                        else -> drawRoundRect(color, Offset(x - width / 2, minOf(valueY, zero)),
                            Size(width, height), CornerRadius(width * 0.32f))
                    }
                    if (active) drawCircle(inkColor, 3.dp.toPx(), Offset(x, valueY))
                }
                targetLine?.let { rule(it.amount, mutedColor) }
                averageLine?.let {
                    rule(it.amount, inkColor, PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
                }
            }
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
                bars.forEachIndexed { i, bar ->
                    AtharText(
                        text = bar.month.monthValue.toString().padStart(2, '0'),
                        modifier = Modifier.weight(1f),
                        style = theme.typography.overline,
                        textAlign = TextAlign.Center,
                        color = if (i == index) theme.colors.ink else theme.colors.muted,
                    )
                }
            }
        }
        // Legend: dashed line = average, solid hairline = budget target.
        if (averageLine != null || targetLine != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = theme.spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                if (averageLine != null) {
                    AtharText(
                        text = stringResource(R.string.chart_legend_average),
                        style = theme.typography.caption,
                        color = theme.colors.ink,
                    )
                }
                if (targetLine != null) {
                    AtharText(
                        text = stringResource(R.string.chart_legend_target),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                }
            }
        }
    }
}

