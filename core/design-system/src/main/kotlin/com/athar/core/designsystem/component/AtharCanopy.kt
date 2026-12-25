package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.theme.AtharTheme
import kotlin.math.roundToInt

/**
 * The ember canopy — Aurum's hero surface (DESIGN.md · Components). A warm gradient block
 * that carries the landmark figure and its context in cream/dark-on-gold text. The first
 * card after it should overlap the bottom edge by [Overlap] (draw the scrolling list with
 * `offset(y = -Overlap)` and add the same amount to its bottom content padding).
 *
 * Draws up behind the status bar when [LocalStatusBarInset] is provided (AtharApp does).
 */
@Composable
fun AtharCanopy(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = AtharTheme
    val top = LocalStatusBarInset.current
    val brush = Brush.linearGradient(
        colors = listOf(theme.colors.heroGradientStart, theme.colors.heroGradientMid, theme.colors.heroGradientEnd),
        start = Offset.Zero,
        end = Offset(720f, 1100f),
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(0, -top.roundToPx()) }
            .background(brush)
            .padding(top = top)
            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = CanopyOverlap + 26.dp),
        content = content,
    )
}

/** How far the first card under an [AtharCanopy] rides up over the gradient. */
val CanopyOverlap = 22.dp
