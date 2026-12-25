package com.athar.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.athar.core.designsystem.theme.AtharTheme
import kotlin.math.min

/**
 * A ring gauge with a centred label — savings rate, allocation, coverage. Value text is
 * passed in so the caller owns digits; [progress] is clamped to 0..1.
 */
@Composable
fun AtharRingGauge(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    stroke: Dp = 6.dp,
    color: Color = AtharTheme.colors.olive,
    track: Color = AtharTheme.colors.surface3,
) {
    val theme = AtharTheme
    val p = progress.coerceIn(0f, 1f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val strokePx = stroke.toPx()
            val inset = strokePx / 2
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (p > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * p,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = label,
            style = theme.typography.caption.copy(fontWeight = FontWeight.Medium, fontSize = min(size.value * 0.23f, 14f).sp),
            color = theme.colors.ink,
            maxLines = 1,
        )
    }
}
