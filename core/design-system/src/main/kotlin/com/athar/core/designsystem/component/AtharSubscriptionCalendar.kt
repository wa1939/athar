package com.athar.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.athar.core.designsystem.theme.AtharTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/**
 * One subscription on a calendar day. [label] is the tile monogram (initials), [count] > 1 draws a count badge,
 * and [description] is the spoken name of the whole 52 dp day cell (rule name + date, or “N subscriptions on …”).
 */
data class AtharSubscriptionMark(
    val day: Int,
    val label: String,
    val color: Color,
    val paid: Boolean,
    val count: Int = 1,
    val key: Any? = null,
    val description: String = "",
)

/**
 * Weekday header labels in calendar order for [weekStart]. [labels] are Sunday-first
 * (`settings_subs_weekdays`); DayOfWeek is ISO (Monday = 1 … Sunday = 7).
 */
internal fun calendarWeekdayLabels(labels: List<String>, weekStart: DayOfWeek): List<String> =
    List(7) { i -> labels[(weekStart.value % 7 + i) % 7] }

/**
 * The ring-bound calendar — Aurum's subscriptions view (DESIGN.md · Components).
 *
 * A paper card with seven metal rings along the top; each due day carries a tilted monogram
 * tile (✓ badge once paid, a count badge when two or more land on the day); today is an ink
 * circle. Week start follows [weekStart] (Sunday in the Gulf by default). The caller owns
 * month state and supplies [monthTitle] / [weekdayLabels] with Latin digits already assured.
 *
 * Accessibility: the whole 52 dp day cell is one `Role.Button` named by [AtharSubscriptionMark.description];
 * the monogram is decoration and is not announced.
 */
@Composable
fun AtharSubscriptionCalendar(
    year: Int,
    month: Int,
    today: LocalDate?,
    marks: List<AtharSubscriptionMark>,
    monthTitle: String,
    weekdayLabels: List<String>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    previousLabel: String,
    nextLabel: String,
    modifier: Modifier = Modifier,
    onMarkClick: (AtharSubscriptionMark) -> Unit = {},
    weekStart: DayOfWeek = DayOfWeek.SUNDAY,
    previousEnabled: Boolean = true,
    nextEnabled: Boolean = true,
) {
    val theme = AtharTheme
    val ym = YearMonth.of(year, month)
    val first = ym.atDay(1)
    val leading = (first.dayOfWeek.value - weekStart.value + 7) % 7
    val rows = (leading + ym.lengthOfMonth() + 6) / 7
    val byDay = marks.groupBy { it.day }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = theme.shapes.group,
        color = theme.colors.surface,
        border = if (theme.colors.isDark) BorderStroke(1.dp, theme.colors.divider) else null,
        shadowElevation = if (theme.colors.isDark) 0.dp else 6.dp,
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            // Rings ride above the paper edge; the header clears them.
            Box(Modifier.fillMaxWidth().height(30.dp)) {
                Row(
                    Modifier.fillMaxWidth().offset(y = (-16).dp).padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    repeat(7) { Ring(theme.colors.parchment) }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 8.dp, end = 2.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = monthTitle,
                    style = theme.typography.title,
                    color = theme.colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                MonthArrow(enabled = previousEnabled, label = previousLabel, previous = true, onClick = onPreviousMonth)
                MonthArrow(enabled = nextEnabled, label = nextLabel, previous = false, onClick = onNextMonth)
            }
            // Weekdays in calendar order starting at weekStart.
            Row(Modifier.fillMaxWidth()) {
                calendarWeekdayLabels(weekdayLabels, weekStart).forEach { label ->
                    Box(Modifier.weight(1f).padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                        Text(text = label, style = theme.typography.caption.copy(fontSize = 12.sp), color = theme.colors.muted, maxLines = 1)
                    }
                }
            }
            var cursor = 1 - leading
            repeat(rows) {
                Row(Modifier.fillMaxWidth()) {
                    repeat(7) {
                        val dayNum = cursor
                        cursor++
                        val inMonth = dayNum in 1..ym.lengthOfMonth()
                        val isToday = inMonth && today != null && today.year == year && today.monthValue == month && today.dayOfMonth == dayNum
                        val dayMarks = if (inMonth) byDay[dayNum].orEmpty() else emptyList()
                        val cellModifier = if (dayMarks.isEmpty()) {
                            Modifier.weight(1f).height(52.dp)
                        } else {
                            Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clickable(role = Role.Button) { onMarkClick(dayMarks.first()) }
                                .semantics { contentDescription = dayMarks.first().description.ifBlank { dayMarks.first().label } }
                        }
                        Box(cellModifier, contentAlignment = Alignment.Center) {
                            when {
                                isToday -> Box(
                                    Modifier.size(34.dp).clip(CircleShape).background(theme.colors.ink),
                                    contentAlignment = Alignment.Center,
                                ) { Text(text = dayNum.toString(), style = theme.typography.body.copy(fontWeight = FontWeight.Medium), color = theme.colors.parchment) }
                                dayMarks.isNotEmpty() -> DayTile(marks = dayMarks)
                                inMonth -> Text(text = dayNum.toString(), style = theme.typography.body, color = theme.colors.ink)
                                dayNum <= 0 -> Text(text = (ym.minusMonths(1).lengthOfMonth() + dayNum).toString(), style = theme.typography.body, color = theme.colors.muted.copy(alpha = 0.45f))
                                else -> Text(text = (dayNum - ym.lengthOfMonth()).toString(), style = theme.typography.body, color = theme.colors.muted.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Ring(holeColor: Color) {
    Box(Modifier.size(width = 13.dp, height = 40.dp)) {
        Box(
            Modifier
                .size(width = 13.dp, height = 32.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF8F8B83), Color(0xFFE2DED5), Color(0xFFB4B0A7), Color(0xFF7E7A73)),
                    ),
                ),
        )
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = 28.dp)
                .size(9.dp)
                .clip(CircleShape)
                .background(holeColor),
        )
    }
}

@Composable
private fun MonthArrow(enabled: Boolean, label: String, previous: Boolean, onClick: () -> Unit) {
    val theme = AtharTheme
    // Both icons are AutoMirrored, so they already point along the reading direction in RTL:
    // «previous» is the back arrow, «next» the forward chevron — no manual flipping.
    val icon = if (previous) AtharIcon.Back else AtharIcon.ChevronForward
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon.image,
            contentDescription = null,
            tint = if (enabled) theme.colors.ink else theme.colors.muted.copy(alpha = 0.3f),
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * The tilted monogram tile for a day; the first mark's colour/label represents the day. The tile is
 * decoration only — the surrounding day cell owns the click and the spoken name.
 */
@Composable
private fun DayTile(marks: List<AtharSubscriptionMark>) {
    val theme = AtharTheme
    val first = marks.first()
    val paid = marks.all { it.paid }
    Box(Modifier.size(34.dp).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(30.dp)
                .graphicsLayer { rotationZ = -5f }
                .shadow(elevation = 3.dp, shape = RoundedCornerShape(9.dp), clip = false)
                .clip(RoundedCornerShape(9.dp))
                .background(first.color),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = first.label,
                style = theme.typography.body.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = 1,
            )
        }
        if (paid || marks.size > 1) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp),
                shape = CircleShape,
                color = theme.colors.surface,
                shadowElevation = 2.dp,
            ) {
                Row(
                    Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    if (paid) {
                        Icon(AtharIcon.Check.image, contentDescription = null, tint = Color(0xFF2E8B57), modifier = Modifier.size(11.dp))
                    }
                    if (marks.size > 1) {
                        Text(text = marks.size.toString(), style = theme.typography.caption.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium), color = theme.colors.ink)
                    }
                }
            }
        }
    }
}
