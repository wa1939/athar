package com.athar.feature.widgets

import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider

/** Resource colours follow launcher night mode, independent of the app Compose theme. */
internal object WidgetColors {
    val Ink = ColorProvider(R.color.widget_ink)
    val Secondary = ColorProvider(R.color.widget_secondary)
    val Gold = ColorProvider(R.color.widget_gold)
    val Olive = ColorProvider(R.color.widget_olive)
    val Caption = ColorProvider(R.color.widget_caption)
    val Cream = ColorProvider(Color(0xFFFFF8EC))
    val Track = ColorProvider(Color(0x47000000))
}
