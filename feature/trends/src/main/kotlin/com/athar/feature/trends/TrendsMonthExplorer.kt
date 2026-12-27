package com.athar.feature.trends

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharMonthlyBar
import com.athar.core.designsystem.component.AtharMonthlyChartWithLines
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import java.time.YearMonth
import java.time.format.TextStyle

internal fun selectedMonthIndex(bars: List<AtharMonthlyBar>, selected: String?): Int {
    val explicit = bars.indexOfFirst { it.month.toString() == selected }
    if (explicit >= 0) return explicit
    return bars.indexOfLast { !it.amount.isZero() }.takeIf { it >= 0 } ?: bars.lastIndex
}

@Composable
internal fun TrendsMonthExplorer(
    bars: List<AtharMonthlyBar>,
    barColor: Color,
    targetLine: Money?,
    averageLine: Money?,
    onOpen: ((YearMonth) -> Unit)?,
) {
    val theme = AtharTheme
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val index = selectedMonthIndex(bars, selected)
    val point = bars.getOrNull(index)
    val empty = bars.all { it.amount.isZero() }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (empty) {
            AtharText(stringResource(R.string.trends_chart_empty), style = theme.typography.caption)
        }
        if (point == null) return@Column
        Row(
            Modifier.fillMaxWidth().background(theme.colors.surface3, RoundedCornerShape(18.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            @Composable
            fun Step(offset: Int) {
                val enabled = index + offset in bars.indices
                IconButton(
                    enabled = enabled,
                    onClick = { selected = bars[index + offset].month.toString() },
                ) {
                    Icon(
                        AtharIcon.ChevronForward.image,
                        stringResource(if (offset < 0) R.string.trends_chart_previous else R.string.trends_chart_next),
                        modifier = Modifier.rotate(if (offset < 0) 180f else 0f),
                        tint = theme.colors.ink.copy(alpha = if (enabled) 1f else 0.3f),
                    )
                }
            }
            Step(-1)
            Column(
                Modifier.weight(1f).padding(vertical = 8.dp)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val name = point.month.month.getDisplayName(TextStyle.FULL, currentUiLocale())
                AtharText("$name ${point.month.year}", style = theme.typography.caption)
                AtharNumber(point.amount)
            }
            Step(1)
        }
        AtharMonthlyChartWithLines(
            bars = bars, barColor = barColor, targetLine = targetLine, averageLine = averageLine,
            selectedMonth = point.month, onBarClick = { selected = it.toString() }, maxHeight = 136.dp,
        )
        AtharText(stringResource(R.string.trends_chart_hint), style = theme.typography.caption, color = theme.colors.muted)
        if (onOpen != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                    .background(theme.colors.ink)
                    .clickable(role = Role.Button) { onOpen(point.month) }
                    .heightIn(min = 50.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                AtharText(stringResource(R.string.trends_chart_open), color = theme.colors.parchment,
                    modifier = Modifier.weight(1f, fill = false))
                Icon(AtharIcon.ChevronForward.image, null, tint = theme.colors.parchment)
            }
        }
    }
}
