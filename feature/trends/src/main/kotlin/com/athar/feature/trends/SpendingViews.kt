package com.athar.feature.trends

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.component.*
import com.athar.core.designsystem.display.MoneyTextFormat
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import kotlinx.datetime.LocalDate
import java.math.RoundingMode
import java.time.YearMonth
import java.time.format.TextStyle

internal enum class SpendingView(val label: Int) {
    Merchants(R.string.lens_shop), Categories(R.string.lens_categories), Daily(R.string.lens_day), Monthly(R.string.lens_month)
}

@Composable
internal fun DailySpending(state: TrendsState, onEvent: (TrendsEvent) -> Unit) {
    val period = state.period ?: return
    val days = state.spending.days
    val c = AtharTheme.colors
    val type = AtharTheme.typography
    val locale = currentUiLocale()
    val first = YearMonth.of(period.start.year, period.start.monthNumber)
    val end = java.time.LocalDate.parse(period.endExclusive.toString()).minusDays(1)
    val last = YearMonth.from(minOf(end, state.today?.let { java.time.LocalDate.parse(it.toString()) } ?: end)).coerceAtLeast(first)
    var offset by rememberSaveable(first, last) { mutableIntStateOf(0) }
    val month = last.minusMonths(offset.toLong()).coerceAtLeast(first)
    val peak = remember(month, days) {
        days.filterKeys { it.year == month.year && it.monthNumber == month.monthValue }.maxByOrNull { it.value.amount }
    }
    val weekdays = stringResource(R.string.lens_week).split(" ")
    fun open(day: LocalDate) = onEvent(TrendsEvent.OpenEvidence(TrendsEvidenceRequest.Day(day)))
    AtharCard {
        AtharText(stringResource(R.string.lens_day_title), style = type.headline)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(enabled = month > first, onClick = { offset++ }) {
                Icon(AtharIcon.ChevronForward.image, stringResource(R.string.trends_chart_previous), Modifier.rotate(180f))
            }
            AtharText("${month.month.getDisplayName(TextStyle.FULL, locale)} ${month.year}")
            IconButton(enabled = month < last, onClick = { offset-- }) {
                Icon(AtharIcon.ChevronForward.image, stringResource(R.string.trends_chart_next))
            }
        }
        Row {
            weekdays.forEach { name -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                AtharText(name, style = type.caption, color = c.muted)
            } }
        }
        val leading = month.atDay(1).dayOfWeek.value % 7
        repeat((leading + month.lengthOfMonth() + 6) / 7) { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) cell@{ col ->
                    val n = week * 7 + col - leading + 1
                    if (n !in 1..month.lengthOfMonth()) {
                        Spacer(Modifier.weight(1f))
                        return@cell
                    }
                    val day = LocalDate(month.year, month.monthValue, n)
                    val active = day >= period.start && day < period.endExclusive && (state.today == null || day <= state.today)
                    val amount = days[day]
                    val max = peak?.value?.amount
                    val level = if (amount != null && max != null && max.signum() > 0) {
                        amount.amount.divide(max, 5, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
                    } else 0f
                    val fill = when {
                        !active -> c.surface
                        amount == null -> c.surface3
                        else -> lerp(c.surface3, c.ember, 0.28f + 0.72f * kotlin.math.sqrt(level))
                    }
                    val description = if (amount == null) day.toString() else
                        "$day · ${MoneyTextFormat.format(amount.amount, amount.currency, locale)}"
                    Box(Modifier.weight(1f).heightIn(min = 48.dp).semantics { contentDescription = description }
                        .clickable(enabled = amount != null, role = Role.Button) { open(day) }
                        .padding(2.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.fillMaxWidth().heightIn(min = 40.dp).background(fill, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center) {
                            AtharText(n.toString(), style = type.body, color = when {
                                !active -> c.muted.copy(alpha = 0.55f)
                                c.isDark && fill.luminance() > 0.18f -> c.parchment
                                else -> c.ink
                            })
                        }
                    }
                }
            }
        }
        AtharText(stringResource(if (peak == null) R.string.lens_empty else R.string.lens_hint), style = type.caption, color = c.muted)
        if (peak != null) Column(Modifier.fillMaxWidth().clickable { open(peak.key) }.padding(top = 12.dp)) {
            AtharText(stringResource(R.string.lens_peak) + " · ${peak.key}", style = type.caption, color = c.goldInk)
            AtharNumber(peak.value)
        }
    }
}

private enum class MerchantOrder(val label: Int) {
    Amount(R.string.lens_amount), Frequency(R.string.lens_frequency), Change(R.string.pace_change),
}

@Composable
internal fun MerchantSpending(state: TrendsState, onEvent: (TrendsEvent) -> Unit) {
    val pace = state.pace
    val theme = AtharTheme
    var order by rememberSaveable { mutableStateOf(MerchantOrder.Amount) }
    var query by rememberSaveable { mutableStateOf("") }
    var limit by rememberSaveable(query, order, state.period) { mutableIntStateOf(5) }
    var expanded by rememberSaveable(query, order, state.period) { mutableStateOf<String?>(null) }
    val shops = remember(state.profiles, query, order) {
        val matches = state.profiles.filter {
            (order == MerchantOrder.Change || it.current.isNotEmpty()) &&
                (it.title.contains(query.trim(), true) || it.key.contains(query.trim(), true))
        }
        when (order) {
            MerchantOrder.Amount -> matches
            MerchantOrder.Frequency -> matches.sortedByDescending { it.count }
            MerchantOrder.Change -> matches.sortedByDescending { it.change.amount.abs() }
        }
    }
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AtharText(stringResource(R.string.lens_shop_title), style = theme.typography.headline)
            if (pace == null) {
                if (!state.isLoading) FullMerchantList(state, onEvent)
                return@Column
            }
            AtharText(stringResource(R.string.pace_windows, pace.days.toString()), style = theme.typography.caption,
                color = theme.colors.muted)
            TrendsChoices(MerchantOrder.entries.map { AtharSegment(it, stringResource(it.label)) }, order) { order = it }
            AtharTextField(query, { query = it }, label = stringResource(R.string.lens_search), modifier = Modifier.fillMaxWidth())
            if (shops.isEmpty()) AtharText(stringResource(if (query.isBlank()) R.string.lens_empty else R.string.lens_none))
            shops.take(limit).forEach { shop ->
                key(shop.key) {
                    val active = expanded == shop.key
                    val details = stringResource(R.string.pace_details)
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClickLabel = details) { expanded = if (active) null else shop.key }
                        .padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            AtharText(shop.title.ifBlank { stringResource(R.string.lens_unknown) }, style = theme.typography.headline)
                            AtharText(stringResource(R.string.pace_frequency, shop.count.toString(), shop.current.size.toString()),
                                style = theme.typography.caption, color = theme.colors.muted)
                            AtharNumber(shop.total)
                            AtharText(changeText(shop.change), style = theme.typography.body,
                                color = if (shop.change.isNegative()) theme.colors.olive else theme.colors.goldInk)
                        }
                        Icon(AtharIcon.ChevronForward.image, null, Modifier.size(22.dp).rotate(if (active) 180f else 0f),
                            tint = theme.colors.goldInk)
                    }
                    if (active) MerchantTimeline(shop) {
                        onEvent(TrendsEvent.OpenEvidence(TrendsEvidenceRequest.Pace(pace.days, shop.key)))
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(theme.colors.surface3))
                }
            }
            if (limit < shops.size) TextButton(onClick = { limit += 10 }) { AtharText(stringResource(R.string.lens_more)) }
            if (state.totalExpense != pace.current.at(pace.days)) {
                var full by rememberSaveable { mutableStateOf(false) }
                TextButton(onClick = { full = !full }) { AtharText(stringResource(R.string.pace_full), color = theme.colors.goldInk) }
                if (full) FullMerchantList(state, onEvent)
            }
        }
    }
}

@Composable
private fun FullMerchantList(state: TrendsState, onEvent: (TrendsEvent) -> Unit) {
    var limit by rememberSaveable(state.period) { mutableIntStateOf(5) }
    if (state.spending.shops.isEmpty()) AtharText(stringResource(R.string.lens_empty))
    state.spending.shops.take(limit).forEach { shop ->
        Column(Modifier.fillMaxWidth().clickable(role = Role.Button) {
            onEvent(TrendsEvent.OpenEvidence(TrendsEvidenceRequest.Shop(shop.key)))
        }.heightIn(min = 48.dp)) {
            AtharText(shop.title.ifBlank { stringResource(R.string.lens_unknown) })
            AtharNumber(shop.total)
        }
    }
    if (limit < state.spending.shops.size) TextButton(onClick = { limit += 10 }) { AtharText(stringResource(R.string.lens_more)) }
}

@Composable
private fun MerchantTimeline(shop: MerchantProfile, open: () -> Unit) {
    val c = AtharTheme.colors
    val type = AtharTheme.typography
    var prior by rememberSaveable { mutableStateOf(shop.current.isEmpty()) }
    val timeline = if (prior) shop.previous else shop.current
    val peak = timeline.maxOfOrNull { it.total.amount }
    Column(Modifier.fillMaxWidth().background(c.surface3, RoundedCornerShape(16.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AtharText(stringResource(R.string.pace_previous), style = type.caption)
        AtharNumber(shop.priorTotal)
        AtharText(stringResource(R.string.pace_frequency, shop.priorCount.toString(), shop.previous.size.toString()),
            style = type.caption)
        TextButton(onClick = open, modifier = Modifier.fillMaxWidth().background(c.ink, AtharTheme.shapes.pill)) {
            AtharText(stringResource(R.string.pace_compare), color = c.surface)
        }
        AtharText(stringResource(R.string.pace_recent), style = type.headline)
        TrendsChoices(listOf(AtharSegment(false, stringResource(R.string.pace_current)),
            AtharSegment(true, stringResource(R.string.pace_previous))), prior) { prior = it }
        if (timeline.isEmpty()) AtharText(stringResource(R.string.lens_empty), style = type.caption)
        timeline.take(5).forEach { day ->
            Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
                AtharText("${day.date} · " + stringResource(R.string.lens_count, day.count.toString()), style = type.caption)
                AtharNumber(day.total)
                val fraction = if (peak != null && peak.signum() > 0)
                    day.total.amount.divide(peak, 5, RoundingMode.HALF_UP).toFloat() else 0f
                Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(4.dp)
                    .background(if (prior) c.ink else c.ember, AtharTheme.shapes.pill))
            }
        }
    }
}
