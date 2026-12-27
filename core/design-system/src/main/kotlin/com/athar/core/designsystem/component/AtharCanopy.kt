package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.theme.AtharTheme
import kotlin.math.roundToInt

/**
 * The ember canopy — Aurum's hero surface (DESIGN.md · Components). A warm gradient block
 * that carries the landmark figure and its context in cream/dark-on-gold text.
 *
 * Draws up behind the status bar when [LocalStatusBarInset] is provided (AtharApp does) and
 * reports exactly the height it occupies below the parent's top edge, less [CanopyOverlap]:
 * the next sibling starts [CanopyOverlap] inside the gradient, so its first card rides over
 * the bottom edge with no offset of its own.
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
        end = Offset.Infinite,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .canopyFrame(topInset = top, overlap = CanopyOverlap)
            .background(brush)
            .drawBehind {
                val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
                val center = Offset(if (rtl) -size.width * .08f else size.width * 1.08f, size.height * .45f)
                for (i in 0..4) drawCircle(androidx.compose.ui.graphics.Color.White.copy(alpha = .09f),
                    radius = size.width * (.20f + i * .058f), center = center, style = Stroke(1.dp.toPx()))
            }
            .padding(top = top)
            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = CanopyOverlap + 16.dp),
        content = content,
    )
}

/**
 * Places the canopy [topInset] above its layout position (behind the status bar) and reports
 * `measuredHeight − topInset − overlap`, so the measured status-bar padding never pushes the
 * following content below the gradient edge it is meant to overlap.
 */
private fun Modifier.canopyFrame(topInset: Dp, overlap: Dp): Modifier = layout { measurable, constraints ->
    val topPx = topInset.roundToPx()
    val overlapPx = overlap.roundToPx()
    val placeable = measurable.measure(constraints)
    val height = (placeable.height - topPx - overlapPx).coerceAtLeast(0)
    layout(placeable.width, height) {
        placeable.placeRelative(0, -topPx)
    }
}

/** How far the first card under an [AtharCanopy] rides up over the gradient. */
val CanopyOverlap = 22.dp
