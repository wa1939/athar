package com.athar.feature.widgets

/** Host sizes are dp. Reserve fixed touch targets first, then budget for scaled text. */
internal class WidgetLayout(val width: Int, val height: Int, fontScale: Float, val hidden: Boolean, val minimal: Boolean = false) {
    private val scale = fontScale.coerceAtLeast(1f)
    val usableWidth = (width / scale).toInt()
    val usableHeight = (height / scale).toInt()
    val pendingRows = if (hidden || minimal) 0 else ((height - 56) / (48 + 26 * scale)).toInt().coerceIn(0, 3)
    val showPosition = !hidden && !minimal && usableHeight >= 148 && usableWidth >= 168
    val showBreakdown = !hidden && !minimal && usableHeight >= 144 && usableWidth >= 168
    val showCount = !hidden && !minimal && usableHeight >= 140
    inline fun money(value: () -> String) = if (hidden) "••••" else value()
}