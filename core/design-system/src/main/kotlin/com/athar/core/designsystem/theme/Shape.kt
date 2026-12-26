package com.athar.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Athar shape scale — Aurum redesign (DESIGN.md · Shapes).
 *
 *   tile 14 · card 22 · group 26 · sheet 30 (top only) · pill
 *
 * [AtharCard] keeps its legacy 20 dp radius until the money screens move to [card].
 */
@Immutable
data class AtharShapes(
    val tile: Shape,
    val card: Shape,
    val group: Shape,
    val sheet: Shape,
    val pill: Shape,
)

internal val AtharShapesDefault = AtharShapes(
    tile = RoundedCornerShape(14.dp),
    card = RoundedCornerShape(22.dp),
    group = RoundedCornerShape(26.dp),
    sheet = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    pill = CircleShape,
)

internal val LocalAtharShapes = staticCompositionLocalOf { AtharShapesDefault }
