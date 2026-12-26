package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.athar.core.common.money.Money
import com.athar.core.designsystem.display.MoneyTextFormat
import com.athar.core.designsystem.theme.AtharTheme
import org.junit.Rule
import org.junit.Test
import java.util.Locale

/**
 * Aurum pieces at the most common Android width — 360 dp (1080 × 2400 px @ xxhdpi; light theme
 * only, the geometry is theme-independent). A 411 dp PIXEL_5 golden cannot see the dock's 320 dp
 * content budget (360 − 2 × 20 dp outer padding) or a split bar whose two labels fit but not in
 * equal halves, so those cases live here. Paparazzi 1.3.5 has no per-snapshot device override
 * (the Compose `snapshot` takes only a name), hence a second rule in its own class.
 */
class AurumNarrowWidthSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(
            softButtons = false,
            screenWidth = 1080, screenHeight = 2400,
            density = Density.XXHIGH, xdpi = 480, ydpi = 480, // 1080 px / 3 = 360 dp wide, 800 dp tall
        ),
    )

    @Test
    fun dock_rtl_light_360dp() = paparazzi.snapshot(name = "dock_light_360dp") {
        AtharTheme(darkTheme = false) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(AtharTheme.colors.parchment)
                    .padding(top = 40.dp),
            ) {
                AtharDock(
                    items = listOf(
                        AtharDockItem("today", AtharIcon.Home, "اليوم"),
                        AtharDockItem("trends", AtharIcon.Trends, "النمط"),
                        AtharDockItem("plan", AtharIcon.Target, "الخطة"),
                    ),
                    selectedKey = "today",
                    onSelect = {},
                    onAdd = {},
                    addLabel = "إضافة حركة",
                    onSettings = {},
                    settingsLabel = "الإعدادات",
                )
            }
        }
    }

    /**
     * Asymmetric legend pair in a 320 dp-wide canopy (360 − 2 × 20 dp padding): both labels fit side
     * by side (texts ≈ 95 + 160 dp + 31 dp chrome), but the expense item is wider than a 160 dp
     * half, so an equal-weight row ellipsized it. The amounts are chosen for width, not for the
     * arithmetic. The golden must show both labels whole.
     */
    @Test
    fun splitBarAsymmetric_rtl_light_360dp() = paparazzi.snapshot(name = "splitBarAsymmetric_light_360dp") {
        AtharTheme(darkTheme = false) {
            Column(Modifier.fillMaxSize().background(AtharTheme.colors.parchment)) {
                AtharCanopy {
                    AtharText("الجمعة · 25 ديسمبر 2026", style = AtharTheme.typography.overline, color = AtharTheme.colors.heroSub)
                    Spacer(Modifier.height(6.dp))
                    AtharNumber(money = Money.of(4280.toBigDecimal(), "SAR"), landmark = true, color = AtharTheme.colors.heroInk)
                    Spacer(Modifier.height(10.dp))
                    val (income, expense) = splitBarLabels()
                    val locale = Locale.forLanguageTag("ar")
                    AtharSplitBar(
                        incomeFraction = 0.586f,
                        incomeLabel = "$income · ${MoneyTextFormat.format(14500.toBigDecimal(), "SAR", locale)}",
                        expenseLabel = "$expense · ${MoneyTextFormat.format(1022000000.toBigDecimal(), "SAR", locale)}",
                    )
                }
            }
        }
    }
}
