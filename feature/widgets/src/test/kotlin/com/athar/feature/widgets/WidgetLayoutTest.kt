package com.athar.feature.widgets

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class WidgetLayoutTest {
    @Test fun `minimal style keeps one figure and hides secondary information`() {
        val layout = WidgetLayout(360, 400, 1f, hidden = false, minimal = true)
        assertThat(layout.showCount || layout.showBreakdown || layout.showPosition).isFalse()
        assertThat(layout.money { "42" }).isEqualTo("42")
        assertThat(layout.pendingRows).isEqualTo(0)
    }
    @Test fun `privacy suppresses even derived values and transaction controls`() {
        val layout = WidgetLayout(360, 400, 1f, hidden = true)
        assertThat(layout.pendingRows).isEqualTo(0)
        assertThat(layout.showPosition).isFalse()
        assertThat(layout.showBreakdown).isFalse()
        assertThat(layout.showCount).isFalse()
        assertThat(layout.money { error("private figure should not be formatted") }).isEqualTo("••••")
    }

    @Test fun `only whole pending rows fit and large fonts reserve more space`() {
        fun rows(height: Int, scale: Float = 1f) = WidgetLayout(300, height, scale, false).pendingRows
        assertThat(rows(130)).isEqualTo(1)
        assertThat(rows(220)).isEqualTo(2)
        assertThat(rows(400)).isEqualTo(3)
        assertThat(rows(220, 2f)).isLessThan(2)
    }

    @Test fun `compact cards keep net while tall cards add dated context`() {
        val compact = WidgetLayout(120, 80, 1f, false)
        assertThat(compact.money { "SAR 100" }).isEqualTo("SAR 100")
        assertThat(compact.showPosition).isFalse()
        assertThat(compact.showBreakdown).isFalse()
        // Two 48dp controls must not squeeze the net out of a short host.
        assertThat(WidgetLayout(220, 108, 1f, false).showCount).isFalse()
        assertThat(WidgetLayout(220, 130, 1f, false).showBreakdown).isFalse()
        val tall = WidgetLayout(280, 220, 1f, false)
        assertThat(tall.showPosition).isTrue()
        assertThat(tall.showBreakdown).isTrue()
        assertThat(tall.showCount).isTrue()
    }
}