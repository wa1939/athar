package com.athar.feature.widgets

import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider

/** Resource colours follow launcher night mode, independent of the app Compose theme. */
internal object WidgetColors {
    val Ink = androidx.glance.color.ColorProvider(day = Color(0xFF17130D), night = Color(0xFFF6EEDF))
    val Secondary = androidx.glance.color.ColorProvider(day = Color(0xFF4F4638), night = Color(0xFFCFC3AE))
    val Gold = androidx.glance.color.ColorProvider(day = Color(0xFF8C6224), night = Color(0xFFE2B463))
    val Olive = androidx.glance.color.ColorProvider(day = Color(0xFF56663A), night = Color(0xFFB8CC88))
    val Caption = androidx.glance.color.ColorProvider(day = Color(0xFF211506), night = Color(0xFFFFF8EC))
    val Cream = ColorProvider(Color(0xFFFFF8EC))
    val Track = ColorProvider(Color(0x47000000))
}