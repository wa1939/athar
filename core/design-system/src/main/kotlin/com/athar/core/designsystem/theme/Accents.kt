package com.athar.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Icon-tile tints — the seven soft/ink pairs of the Aurum redesign (DESIGN.md · Colors).
 *
 * One tint per *setting group*, not per row: gold = preferences & data, olive = messages
 * & catalog, terra = recording & recurring, plum = AI & activity, teal = currency &
 * import, slate = accounts & templates & updates, rose = categories & diagnostics.
 * Tile ink is always ≥ 4.5:1 on its container so the glyph reads as a small label.
 */
@Immutable
enum class AtharTint { Gold, Olive, Terra, Plum, Teal, Slate, Rose }

/** Soft container colour of an icon tile. */
fun AtharTint.container(colors: AtharColors): Color = when (this) {
    AtharTint.Gold -> if (colors.isDark) Color(0xFF3A2E1B) else Color(0xFFF6EBD7)
    AtharTint.Olive -> if (colors.isDark) Color(0xFF26301A) else Color(0xFFE6EBD6)
    AtharTint.Terra -> if (colors.isDark) Color(0xFF3A241C) else Color(0xFFF8E3DB)
    AtharTint.Plum -> if (colors.isDark) Color(0xFF302436) else Color(0xFFEEE3F0)
    AtharTint.Teal -> if (colors.isDark) Color(0xFF1D2E2C) else Color(0xFFDCEDEB)
    AtharTint.Slate -> if (colors.isDark) Color(0xFF1F2833) else Color(0xFFE1E8F0)
    AtharTint.Rose -> if (colors.isDark) Color(0xFF3A1F24) else Color(0xFFF8E1E4)
}

/** Glyph colour of an icon tile. */
fun AtharTint.content(colors: AtharColors): Color = when (this) {
    AtharTint.Gold -> if (colors.isDark) Color(0xFFE2B463) else Color(0xFF8C6224)
    AtharTint.Olive -> if (colors.isDark) Color(0xFF9AAA6A) else Color(0xFF56663A)
    AtharTint.Terra -> if (colors.isDark) Color(0xFFE08A6A) else Color(0xFFB85A3C)
    AtharTint.Plum -> if (colors.isDark) Color(0xFFC99AD1) else Color(0xFF7E4F86)
    AtharTint.Teal -> if (colors.isDark) Color(0xFF7FBDB6) else Color(0xFF3F7F7A)
    AtharTint.Slate -> if (colors.isDark) Color(0xFF8AAAC8) else Color(0xFF4F6C8A)
    AtharTint.Rose -> if (colors.isDark) Color(0xFFE08A96) else Color(0xFFA33A4B)
}

/** Saturated fill for merchant tiles (white monogram on top) — the calendar / subscription tiles. */
fun AtharTint.solid(colors: AtharColors): Color = when (this) {
    AtharTint.Gold -> if (colors.isDark) Color(0xFFD0A055) else Color(0xFFB8893C)
    AtharTint.Olive -> if (colors.isDark) Color(0xFF8E9A62) else Color(0xFF5C6B3A)
    AtharTint.Terra -> if (colors.isDark) Color(0xFFD08468) else Color(0xFFB5563A)
    AtharTint.Plum -> if (colors.isDark) Color(0xFFA983B3) else Color(0xFF6E4A78)
    AtharTint.Teal -> if (colors.isDark) Color(0xFF5E9E98) else Color(0xFF2F6F6A)
    AtharTint.Slate -> if (colors.isDark) Color(0xFF8A9AAC) else Color(0xFF4A5A6A)
    AtharTint.Rose -> if (colors.isDark) Color(0xFFD07A8C) else Color(0xFFA8455A)
}
