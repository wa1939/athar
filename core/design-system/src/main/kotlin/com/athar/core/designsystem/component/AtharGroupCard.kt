package com.athar.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.theme.AtharTheme

/**
 * A grouped list — the settings container of the Aurum redesign: one 26 dp surface, an
 * overline title, [rowCount] rows separated by inset dividers, and an optional one-line
 * note (privacy promises live here once, not in every row).
 *
 * ```
 * AtharGroupCard(title = "التفضيلات", rowCount = items.size) { i -> AtharSettingRow(items[i]…) }
 * ```
 */
@Composable
fun AtharGroupCard(
    rowCount: Int,
    title: String? = null,
    note: String? = null,
    modifier: Modifier = Modifier,
    row: @Composable (index: Int) -> Unit,
) {
    val theme = AtharTheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = theme.shapes.group,
        color = theme.colors.surface,
        border = if (theme.colors.isDark) BorderStroke(1.dp, theme.colors.divider) else null,
        shadowElevation = if (theme.colors.isDark) 0.dp else 6.dp,
    ) {
        Column {
            if (title != null) {
                AtharText(
                    text = title,
                    style = theme.typography.overline,
                    color = theme.colors.muted,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 2.dp),
                )
            }
            for (i in 0 until rowCount) {
                if (i > 0) AtharRowDivider()
                row(i)
            }
            if (note != null) {
                AtharText(
                    text = note,
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 14.dp),
                )
            }
        }
    }
}
