package com.athar.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharSubscriptionCalendar
import com.athar.core.designsystem.component.AtharSubscriptionMark
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.display.AtharNumerals
import com.athar.core.designsystem.display.LocalDisplayCurrency
import com.athar.core.designsystem.display.MoneyTextFormat
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.solid
import com.athar.core.domain.model.Cadence
import com.athar.core.domain.model.RecurringRule
import com.athar.core.domain.model.TxType
import java.math.BigDecimal
import kotlinx.datetime.toJavaLocalDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/** One subscription landing on a day of the displayed month. */
internal data class SubscriptionOccurrence(
    val rule: RecurringRule,
    val date: LocalDate,
    val paid: Boolean,
)

/** Marks for the calendar: one per day, carrying the rules that land there (expenses only). */
internal fun subscriptionOccurrences(rules: List<RecurringRule>, month: YearMonth, today: LocalDate): List<SubscriptionOccurrence> {
    val todayInMonth = YearMonth.from(today) == month
    return rules.filter { it.isActive && it.type == TxType.EXPENSE }.flatMap { rule ->
        val dates: List<LocalDate> = when (rule.cadence) {
            Cadence.WEEKLY -> {
                val dow = rule.dayOfWeek?.let { DayOfWeek.of(it) } ?: return@flatMap emptyList()
                (1..month.lengthOfMonth()).mapNotNull { d -> month.atDay(d).takeIf { it.dayOfWeek == dow } }
            }
            Cadence.MONTHLY -> listOfNotNull(rule.dayOfMonth?.let { month.atDay(it.coerceIn(1, month.lengthOfMonth())) })
            Cadence.QUARTERLY -> {
                val startMonth = YearMonth.from(rule.nextRunDate.toJavaLocalDate())
                val offset = ((month.monthValue - startMonth.monthValue) % 3 + 3) % 3
                if (offset == 0 && rule.dayOfMonth != null) listOf(month.atDay(rule.dayOfMonth!!.coerceIn(1, month.lengthOfMonth()))) else emptyList()
            }
            Cadence.YEARLY -> {
                val m = rule.monthOfYear ?: return@flatMap emptyList()
                if (m == month.monthValue && rule.dayOfMonth != null) listOf(month.atDay(rule.dayOfMonth!!.coerceIn(1, month.lengthOfMonth()))) else emptyList()
            }
        }
        dates.map { date ->
            val last = rule.lastRunDate
            val lastJava = last?.toJavaLocalDate()
            val paid = lastJava != null && YearMonth.from(lastJava) == month && !lastJava.isBefore(date) && (!todayInMonth || !lastJava.isAfter(today))
            SubscriptionOccurrence(rule, date, paid)
        }
    }
}

/** Aurum subscriptions board: hero (left this month, progress), ring calendar, next up. */
@Composable
internal fun SubscriptionsBoard(rules: List<RecurringRule>, onOpenRule: (RecurringRule) -> Unit) {
    val theme = AtharTheme
    val locale = currentUiLocale()
    val displayCurrency = LocalDisplayCurrency.current
    val today = remember { LocalDate.now() }
    var shown by remember { mutableStateOf(YearMonth.from(today)) }
    val occurrences = remember(rules, shown, today) { subscriptionOccurrences(rules, shown, today) }
    if (occurrences.isEmpty()) return

    val tints = AtharTint.entries
    val tintOf: (RecurringRule) -> AtharTint = { rule -> tints[(rule.id.hashCode().let { if (it < 0) -it else it }) % tints.size] }
    val marks = occurrences.groupBy { it.date.dayOfMonth }.map { (day, list) ->
        val first = list.first()
        AtharSubscriptionMark(
            day = day,
            label = initials(first.rule.displayName),
            color = tintOf(first.rule).solid(theme.colors),
            paid = list.all { it.paid },
            count = list.size,
            key = day,
        )
    }
    val paidCount = occurrences.count { it.paid }
    val unpaid = occurrences.filter { !it.paid }
    val inDisplay = unpaid.filter { it.rule.amount.currency == displayCurrency }
    val remaining = inDisplay.fold(BigDecimal.ZERO) { acc, o -> acc.add(o.rule.amount.amount) }
    val otherCount = unpaid.size - inDisplay.size
    val monthTitle = AtharNumerals.toLatinDigits(shown.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)))
    val weekdays = stringArrayResource(R.array.settings_subs_weekdays)
    val isCurrent = shown == YearMonth.from(today)

    Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
        // Hero
        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)) {
            AtharText(text = stringResource(R.string.settings_subs_remaining), style = theme.typography.overline, color = theme.colors.muted)
            AtharNumber(money = com.athar.core.common.money.Money.of(remaining, displayCurrency), landmark = true)
            val progress = stringResource(R.string.settings_subs_progress, paidCount, occurrences.size)
            val other = if (otherCount > 0) " · +$otherCount" else ""
            AtharText(text = progress + other, style = theme.typography.caption, color = theme.colors.muted)
        }
        AtharSubscriptionCalendar(
            year = shown.year, month = shown.monthValue, today = if (isCurrent) today else null,
            marks = marks, monthTitle = monthTitle, weekdayLabels = weekdays.toList(),
            onPreviousMonth = { shown = shown.minusMonths(1) }, onNextMonth = { shown = shown.plusMonths(1) },
            previousLabel = stringResource(R.string.settings_subs_prev_month), nextLabel = stringResource(R.string.settings_subs_next_month),
            nextEnabled = !isCurrent,
            onMarkClick = { mark -> occurrences.firstOrNull { it.date.dayOfMonth == mark.day }?.let { onOpenRule(it.rule) } },
        )
        // Next up
        val upcoming = unpaid.filter { isCurrent && !it.date.isBefore(today) }.sortedBy { it.date }.take(3)
        if (upcoming.isNotEmpty()) {
            AtharText(text = stringResource(R.string.settings_subs_upcoming), style = theme.typography.overline, color = theme.colors.muted, modifier = Modifier.padding(top = 4.dp))
            upcoming.forEach { o ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(tintOf(o.rule).solid(theme.colors)))
                    AtharText(
                        text = o.rule.displayName, style = theme.typography.body.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1, modifier = Modifier.weight(1f),
                    )
                    AtharText(
                        text = AtharNumerals.toLatinDigits(o.date.format(DateTimeFormatter.ofPattern("d MMM", locale))),
                        style = theme.typography.caption, color = theme.colors.muted,
                    )
                    AtharText(text = MoneyTextFormat.format(o.rule.amount.amount, o.rule.amount.currency, locale), style = theme.typography.body)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
    }
}

/** Two-letter monogram: first letters of the first two words, or the first two letters. */
internal fun initials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val base = if (words.size >= 2) words[0].take(1) + words[1].take(1) else name.trim().take(2)
    return base.uppercase().ifBlank { "•" }
}
