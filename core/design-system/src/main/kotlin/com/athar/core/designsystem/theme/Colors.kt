package com.athar.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Athar palette tokens — Master Brief §2.4 (revised 2026-05-24) + the Aurum redesign (DESIGN.md).
 *
 * The accent (`ember`) is brand gold matching the Athar wordmark dots motif. The token
 * name predates the finalized brand; the rendered color is `#B8893C`.
 *
 * Rules: one accent per screen. Olive/dust/crimson are STATE colors, not decorative.
 * Dark mode flips ink ↔ parchment but preserves ember.
 *
 * Aurum adds surface tiers, a text-safe gold ([goldInk]), the canopy colours, and the
 * ember foreground. All new tokens have defaults so existing call sites are unaffected.
 */
@Immutable
data class AtharColors(
    val ink: Color,
    val parchment: Color,
    val surface: Color,
    val muted: Color,
    val divider: Color,
    val ember: Color,
    val olive: Color,
    val dust: Color,
    val crimson: Color,
    val isDark: Boolean,
    /** Raised surface inside a card: pressed rows, wells. */
    val surface2: Color = surface,
    /** Container surface: search fields, segmented tracks, secondary buttons, chips. */
    val surface3: Color = divider,
    /** Ember dark enough for *text* on parchment / gold tint (≥ 4.5:1). Use instead of [ember] for labels. */
    val goldInk: Color = ember,
    /** Cream text for the landmark figure on the ember canopy. */
    val heroInk: Color = parchment,
    /** Near-black brown for captions and legends on the canopy (≥ 4.5:1 on the gradient). */
    val heroSub: Color = ink,
    val heroGradientStart: Color = ember,
    val heroGradientMid: Color = ember,
    val heroGradientEnd: Color = dust,
    /** Foreground for ember fills — the dock “+”, the FAB. */
    val onEmber: Color = parchment,
)

internal val AtharLightColors = AtharColors(
    ink = Color(0xFF0E0F12),
    parchment = Color(0xFFF4F1EB),
    surface = Color(0xFFFFFFFF),
    muted = Color(0xFF605D56),
    divider = Color(0xFFE5E2DB),
    ember = Color(0xFFB8893C), // brand gold from the Athar logo
    olive = Color(0xFF5C6B3A),
    dust = Color(0xFF865C16),
    crimson = Color(0xFF8E1F1F),
    isDark = false,
    surface2 = Color(0xFFFBF7F0),
    surface3 = Color(0xFFEFE8DB),
    goldInk = Color(0xFF8C6224),
    heroInk = Color(0xFF211506),
    heroSub = Color(0xFF211506),
    heroGradientStart = Color(0xFFE8C47B),
    heroGradientMid = Color(0xFFD8A856),
    heroGradientEnd = Color(0xFFB8893C),
    onEmber = Color(0xFF211506),
)

internal val AtharDarkColors = AtharColors(
    ink = Color(0xFFF4F1EB),       // flipped — text on dark
    parchment = Color(0xFF0E0F12), // flipped — background
    surface = Color(0xFF161719),
    muted = Color(0xFFACA89F),
    divider = Color(0xFF24252A),
    ember = Color(0xFFD0A055),     // brand gold lifted for dark surfaces
    olive = Color(0xFFAABD7E),
    dust = Color(0xFFC9A046),
    crimson = Color(0xFFFF9890),
    isDark = true,
    surface2 = Color(0xFF1C1D20),
    surface3 = Color(0xFF232428),
    goldInk = Color(0xFFE2B463),
    heroInk = Color(0xFFFFF8EC),
    heroSub = Color(0xFFFFF8EC),
    heroGradientStart = Color(0xFF926524),
    heroGradientMid = Color(0xFF704715),
    heroGradientEnd = Color(0xFF422C17),
    onEmber = Color(0xFF1A1408),
)