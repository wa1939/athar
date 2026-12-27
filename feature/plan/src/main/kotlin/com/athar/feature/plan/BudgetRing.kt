package com.athar.feature.plan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.display.AtharNumerals
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.content
import java.math.RoundingMode
import kotlin.math.atan2

@Composable
internal fun BudgetRing(state: PlanState, onRecords: (BudgetRow?) -> Unit) {
    val slices = remember(state.rows, state.remainder, state.totalActual) {
        spendingSlices(state.rows, state.remainder, state.totalActual)
    }
    if (slices.isEmpty()) return
    val ends = remember(slices) { slices.endAngles() }
    var index by rememberSaveable(state.period, slices) { mutableIntStateOf(0) }
    val selected = index.coerceIn(slices.indices)
    val item = slices[selected]
    val theme = AtharTheme
    val palette = AtharTint.entries.map { it.content(theme.colors) }
    val tint = palette[selected % palette.size]
    val share = item.amount.amount.multiply(100.toBigDecimal())
        .divide(state.totalActual.amount, 1, RoundingMode.DOWN)
    val percent = (if (share.signum() == 0) "<0.1" else share.stripTrailingZeros().toPlainString()) +
        AtharNumerals.percentSign(currentUiLocale())
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(106.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(106.dp).pointerInput(slices) {
                detectTapGestures { point ->
                    val delta = point - androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                    val angle = (Math.toDegrees(atan2(delta.y, delta.x).toDouble()) + 450.0) % 360.0
                    if (delta.getDistance() >= size.width * 0.28f) index = slices.sliceAt(angle.toFloat())
                }
            }) {
                inset(9.dp.toPx()) {
                    ends.forEachIndexed { i, end ->
                        val start = ends.getOrNull(i - 1) ?: 0f
                        val gap = if (ends.size == 1) 0f else minOf(2f, (end - start) / 5f)
                        val active = selected == i
                        drawArc(palette[i % palette.size], start - 90f + gap / 2, end - start - gap,
                            useCenter = false, alpha = if (active) 1f else 0.55f,
                            style = Stroke(if (active) 16.dp.toPx() else 9.dp.toPx()))
                    }
                }
            }
            AtharText(percent, style = theme.typography.caption, color = tint)
        }
        Column(Modifier.weight(1f)) {
            Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button,
                onClickLabel = stringResource(R.string.plan_budget_show_records), onClick = { onRecords(item.row) })) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AtharText(item.row?.label() ?: stringResource(R.string.plan_compare_remainder),
                        Modifier.weight(1f), theme.typography.headline, tint)
                    Icon(AtharIcon.ChevronForward.image, null, Modifier.size(18.dp), tint = tint)
                }
                AtharNumber(item.amount)
            }
            if (slices.size > 1) Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { index = (selected + slices.lastIndex) % slices.size }) {
                    Icon(AtharIcon.ChevronForward.image, stringResource(R.string.plan_prev_category),
                        Modifier.rotate(180f), tint = theme.colors.goldInk)
                }
                AtharText("${selected + 1} / ${slices.size}", style = theme.typography.caption)
                IconButton(onClick = { index = (selected + 1) % slices.size }) {
                    Icon(AtharIcon.ChevronForward.image, stringResource(R.string.plan_next_category), tint = theme.colors.goldInk)
                }
            }
        }
    }
}
