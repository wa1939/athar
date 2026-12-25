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
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import org.junit.Rule
import org.junit.Test

/**
 * Headless snapshots of the Aurum design-system pieces (DESIGN.md · Components).
 *
 * `./gradlew :core:design-system:recordPaparazziDebug` writes PNGs under
 * `build/reports/paparazzi` — the fastest way to *look* at a component change without an
 * emulator. Arabic-first: AtharTheme forces RTL. Both themes, 1080×1920 @ 420 dpi (≈ 411 dp).
 */
class AurumSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(softButtons = false),
    )

    @Test
    fun settingsGroup_rtl_light() = render(dark = false, name = "settingsGroup_light")

    @Test
    fun settingsGroup_rtl_dark() = render(dark = true, name = "settingsGroup_dark")

    @Test
    fun dock_rtl_light() = renderDock(dark = false, name = "dock_light")

    @Test
    fun dock_rtl_dark() = renderDock(dark = true, name = "dock_dark")

    private fun render(dark: Boolean, name: String) = paparazzi.snapshot(name = name) {
        AtharTheme(darkTheme = dark) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(AtharTheme.colors.parchment)
                    .padding(20.dp),
            ) {
                Spacer(Modifier.height(24.dp))
                AtharText("الإعدادات", style = AtharTheme.typography.display)
                Spacer(Modifier.height(14.dp))
                AtharGroupCard(
                    title = "التفضيلات",
                    rowCount = 4,
                    row = { i ->
                        when (i) {
                            0 -> AtharSettingRow(AtharIcon.Globe, AtharTint.Slate, "اللغة · Language", value = "العربية", onClick = {})
                            1 -> AtharSettingRow(AtharIcon.Coins, AtharTint.Gold, "العملة المعروضة", value = "ريال سعودي · SAR", onClick = {}, onInfo = {})
                            2 -> AtharSettingRow(AtharIcon.Calendar, AtharTint.Teal, "التاريخ الهجري", subtitle = "يظهر بجانب الميلادي في «اليوم»", switchState = true, onSwitch = {})
                            else -> AtharSettingRow(AtharIcon.Zap, AtharTint.Terra, "التسجيل التلقائي للمشتريات", subtitle = "متوقف للرسائل الجديدة", switchState = false, onSwitch = {}, onInfo = {})
                        }
                    },
                )
                Spacer(Modifier.height(14.dp))
                AtharGroupCard(
                    title = "الرسائل",
                    note = "تُقرأ رسائل البنوك محليًا على جهازك ولا تغادره أبدًا.",
                    rowCount = 2,
                    row = { i ->
                        if (i == 0) {
                            AtharSettingRow(AtharIcon.Message, AtharTint.Olive, "قراءة الرسائل", value = "مفعّلة · 5,458 رسالة", statusDot = true, onClick = {})
                        } else {
                            AtharSettingRow(AtharIcon.Refresh, AtharTint.Rose, "إعادة فحص الرسائل", subtitle = "المعلّقة الآن: 12", danger = true, onClick = {}, onInfo = {})
                        }
                    },
                )
            }
        }
    }

    private fun renderDock(dark: Boolean, name: String) = paparazzi.snapshot(name = name) {
        AtharTheme(darkTheme = dark) {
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
}
