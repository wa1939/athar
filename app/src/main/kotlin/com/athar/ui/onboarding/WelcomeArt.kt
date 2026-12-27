package com.athar.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.LayoutDirection
import com.athar.core.designsystem.theme.AtharTheme

/** A folded ledger in the dunes. Decorative, never a chart of user data. */
@Composable
internal fun WelcomeArt() {
    val theme = AtharTheme
    val c = theme.colors
    Canvas(Modifier.fillMaxWidth().aspectRatio(1.55f).clip(theme.shapes.group)) {
        val w = size.width
        val h = size.height
        val paper = c.surface
        drawRect(Brush.verticalGradient(listOf(c.heroGradientStart, c.heroGradientMid, c.heroGradientEnd)))
        scale(if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, 1f) {
            val sun = Offset(.76f*w, .26f*h)
            drawCircle(c.heroInk.copy(alpha = .8f), .087f*w, sun)
            for (i in 1..5) drawCircle(c.heroInk.copy(alpha = .16f), (.1f + .039f*i)*w, sun, style = Stroke(w*.002f))
            for (i in 0..2) {
                val y = (.63f + i*.11f)*h
                drawPath(Path().apply {
                    moveTo(0f, y)
                    cubicTo(.37f*w, y-h*.46f, .52f*w, y+h*.34f, w, y-h*.09f)
                    lineTo(w,h); lineTo(0f,h); close()
                }, c.heroInk.copy(alpha = .09f + i*.06f))
            }
            rotate(-10f, Offset(.38f*w,.53f*h)) {
                drawRoundRect(c.heroInk.copy(alpha = .23f), Offset(.18f*w,.25f*h), Size(.4f*w,.59f*h), androidx.compose.ui.geometry.CornerRadius(.035f*w))
                drawRoundRect(paper, Offset(.16f*w,.21f*h), Size(.4f*w,.59f*h), androidx.compose.ui.geometry.CornerRadius(.035f*w))
                repeat(5) { i ->
                    val x = (.21f+i*.074f)*w
                    drawLine(c.ink, Offset(x,.177f*h), Offset(x,.256f*h), .011f*w, androidx.compose.ui.graphics.StrokeCap.Round)
                }
                repeat(3) { i ->
                    val y = (.38f+i*.146f)*h
                    drawCircle(if (i == 1) c.olive else c.ember, .021f*w, Offset(.235f*w,y))
                    drawLine(c.ink, Offset(.29f*w,y), Offset((.48f-.027f*i)*w,y), .011f*w, androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
            val coin = Offset(.57f*w,.69f*h)
            drawCircle(c.ink,.1f*w,coin)
            drawCircle(c.ember,.082f*w,coin,style = Stroke(.004f*w))
            for (i in -1..1) drawCircle(c.ember,.012f*w,Offset(coin.x + i*.04f*w,coin.y))
        }
    }
}
