package com.athar.feature.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.component.*
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import java.math.MathContext
import java.time.format.TextStyle

@Composable
internal fun PulsePanel(state: TodayState, onEdit: (String) -> Unit) {
    val week = state.pulse ?: return
    val theme = AtharTheme
    val c = theme.colors
    val locale = currentUiLocale()
    var date by rememberSaveable { mutableStateOf<String?>(null) }
    val peak = week.days.maxOfOrNull { it.spent.amount }
    val delta = week.spent - week.previous
    AtharCard {
        AtharText(stringResource(R.string.pulse_week), style = theme.typography.headline)
        TodayMoneyText(week.spent, color = c.goldInk)
        val change = if (delta.isZero()) "" else formatStableMoney(if (delta.isNegative()) -delta else delta, locale) + " "
        AtharText(change + stringResource(when {
            delta.isZero() -> R.string.pulse_same
            delta.isNegative() -> R.string.pulse_lower
            else -> R.string.pulse_higher
        }), style = theme.typography.caption, color = c.muted)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cellWidth = maxOf(maxWidth / 7, 48.dp)
            Row(Modifier.horizontalScroll(rememberScrollState(), reverseScrolling = true)) {
                week.days.forEach { day ->
                    val name = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
                    val amount = formatStableMoney(day.spent, locale)
                    val part = if (peak == null || peak.signum() == 0) 0f else
                        day.spent.amount.divide(peak, MathContext.DECIMAL32).toFloat().coerceIn(0f, 1f)
                    Column(Modifier.width(cellWidth).clip(theme.shapes.tile)
                        .clickable(role = Role.Button) { date = day.date.toString() }
                        .semantics { contentDescription = "$name ${day.date}, $amount" }
                        .padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.height(48.dp).width(22.dp).clip(theme.shapes.pill).background(c.surface3), contentAlignment = Alignment.BottomCenter) {
                            if (part > 0f) Box(Modifier.fillMaxWidth().height(maxOf(3.dp, 48.dp * part))
                                .clip(theme.shapes.pill).background(if (part == 1f) c.goldInk else c.ember))
                        }
                        Spacer(Modifier.height(4.dp))
                        AtharText(day.date.dayOfMonth.toString(), style = theme.typography.body)
                    }
                }
            }
        }
        AtharText(stringResource(R.string.pulse_basis), style = theme.typography.caption, color = c.muted)
    }
    week.days.find { it.date.toString() == date }?.let { day ->
        AtharSheet(onDismiss = { date = null }, title = "${day.date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)} · ${day.date}") {
            TodayMoneyText(day.spent, color = c.goldInk)
            if (day.rows.isEmpty()) AtharText(stringResource(R.string.pulse_none))
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(day.rows, key = { it.id }) { tx ->
                    AtharListRow(tx.merchant.ifBlank { stringResource(R.string.pulse_unnamed) },
                        transactionCategoryLabel(tx, state.categoryLabels), tx.amount, onClick = { onEdit(tx.id) })
                }
            }
        }
    }
}

@Composable
internal fun PositionDisclosure(content: @Composable () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val theme = AtharTheme
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { expanded = !expanded }.heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(AtharIcon.Wallet.image, null, tint = theme.colors.goldInk)
        AtharText(stringResource(R.string.pulse_position), Modifier.weight(1f).padding(horizontal = 12.dp), theme.typography.headline)
        Icon(AtharIcon.ChevronForward.image, null, Modifier.rotate(if (expanded) 90f else 0f), tint = theme.colors.muted)
    }
    AnimatedVisibility(expanded) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { content() } }
}
