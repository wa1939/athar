package com.athar.feature.trends

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.*
import com.athar.core.designsystem.display.MoneyTextFormat
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import java.math.RoundingMode
import kotlin.math.roundToInt
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus

@Composable
internal fun changeText(delta: Money): String {
    if (delta.isZero()) return stringResource(R.string.pace_same)
    return stringResource(if (delta.isPositive()) R.string.pace_more else R.string.pace_less,
        MoneyTextFormat.format(delta.amount.abs(), delta.currency, currentUiLocale()))
}

@Composable
internal fun PaceChart(pace: SpendingPace, onEvent: (TrendsEvent) -> Unit) {
    val c = AtharTheme.colors
    val type = AtharTheme.typography
    var selected by rememberSaveable(pace.current.start, pace.previous.start, pace.days) { mutableIntStateOf(pace.days) }
    val day = selected.coerceIn(1, pace.days)
    val current = pace.current.at(day)
    val prior = pace.previous.at(day)
    val title = stringResource(R.string.pace_title)
    val step = stringResource(R.string.pace_step, day.toString(), pace.days.toString())
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val max = maxOf(pace.current.at(pace.days).amount, pace.previous.at(pace.days).amount)
    val open = stringResource(R.string.pace_compare)
    val locale = currentUiLocale()
    val spoken = listOf(step, stringResource(R.string.pace_current),
        MoneyTextFormat.format(current.amount, current.currency, locale), stringResource(R.string.pace_previous),
        MoneyTextFormat.format(prior.amount, prior.currency, locale)).joinToString(", ")
    fun trace() = onEvent(TrendsEvent.OpenEvidence(TrendsEvidenceRequest.Pace(day)))
    fun range(line: PaceLine): String {
        val end = line.through(day).endExclusive.minus(DatePeriod(days = 1))
        return if (end == line.start) end.toString() else "\u2066${line.start} – $end\u2069"
    }
    AtharText(title, Modifier.semantics { heading() }, type.headline)
    if (max.signum() <= 0) {
        AtharText(range(pace.current), style = type.caption)
        AtharNumber(current, landmark = true, animate = false)
        AtharText(stringResource(R.string.pace_empty), color = c.muted)
        return
    }
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = open) { trace() }) {
        AtharText("━  " + stringResource(R.string.pace_current) + " · " + range(pace.current), style = type.caption, color = c.goldInk)
        AtharNumber(current, landmark = true, animate = false)
        AtharText(changeText(current - prior), style = type.body, color = if (current.amount < prior.amount) c.olive else c.goldInk)
    }
    Canvas(Modifier.fillMaxWidth().height(160.dp).padding(8.dp)
        .semantics {
            contentDescription = title
            stateDescription = spoken
            if (pace.days > 1) {
                progressBarRangeInfo = ProgressBarRangeInfo(day.toFloat(), 1f..pace.days.toFloat(), pace.days - 2)
                setProgress { selected = it.roundToInt().coerceIn(1, pace.days); true }
            }
        }
        .pointerInput(pace.current.start, pace.previous.start, pace.days, rtl) {
            detectTapGestures { selected = paceDay(it.x / size.width, pace.days, rtl) }
        }
        .pointerInput(pace.current.start, pace.previous.start, pace.days, rtl) {
            detectHorizontalDragGestures { change, _ ->
                change.consume()
                selected = paceDay(change.position.x / size.width, pace.days, rtl)
            }
        }) {
        fun x(index: Int) = size.width * (if (rtl) pace.days - index else index) / pace.days
        fun y(money: Money) = size.height * (1 - money.amount.divide(max, 6, RoundingMode.HALF_UP).toFloat())
        repeat(5) { i ->
            val level = size.height * i / 4
            drawLine(c.ink.copy(alpha = .09f), Offset(0f, level), Offset(size.width, level), 1.dp.toPx())
        }
        fun curve(line: PaceLine) = Path().apply {
            moveTo(x(0), size.height)
            line.balances.forEach { (index, money) ->
                if (index > 0) {
                    // Stay flat on inactive days. A rise spans only the day of the posting.
                    lineTo(x(index - 1), y(line.at(index - 1)))
                    lineTo(x(index), y(money))
                }
            }
        }
        val gold = curve(pace.current)
        drawPath(Path().apply { addPath(gold); lineTo(x(pace.days), size.height); close() },
            Brush.verticalGradient(listOf(c.ember.copy(alpha = .30f), c.ember.copy(alpha = .02f))))
        drawPath(curve(pace.previous), c.ink, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))))
        drawPath(gold, c.ember, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(c.goldInk.copy(alpha = .55f), Offset(x(day), 0f), Offset(x(day), size.height), 1.dp.toPx())
        drawCircle(c.ink, 5.dp.toPx(), Offset(x(day), y(prior)))
        drawCircle(c.surface, 7.dp.toPx(), Offset(x(day), y(current)))
        drawCircle(c.goldInk, 4.5.dp.toPx(), Offset(x(day), y(current)))
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { selected = day - 1 }, enabled = day > 1) {
            Icon(AtharIcon.ChevronForward.image, stringResource(R.string.pace_prev), Modifier.rotate(180f))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            AtharText(step, style = type.body)
            if (pace.days > 1) AtharText(stringResource(R.string.pace_hint), style = type.caption,
                color = c.muted, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        IconButton(onClick = { selected = day + 1 }, enabled = day < pace.days) {
            Icon(AtharIcon.ChevronForward.image, stringResource(R.string.pace_next))
        }
    }
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { trace() }
        .semantics { liveRegion = LiveRegionMode.Polite }.padding(vertical = 4.dp)) {
        AtharText("╍  " + stringResource(R.string.pace_previous) + " · " + range(pace.previous), style = type.caption)
        AtharNumber(prior)
        AtharText(open, style = type.body, color = c.goldInk)
    }
}
