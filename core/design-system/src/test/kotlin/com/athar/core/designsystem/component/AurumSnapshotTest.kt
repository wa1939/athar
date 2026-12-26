package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.athar.core.designsystem.theme.solid
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.athar.core.designsystem.display.MoneyTextFormat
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

    @Test
    fun calendar_rtl_light() = renderCalendar(dark = false, name = "calendar_light")

    @Test
    fun calendar_rtl_dark() = renderCalendar(dark = true, name = "calendar_dark")

    @Test
    fun canopyPieces_rtl_light() = renderCanopyPieces(dark = false, name = "canopyPieces_light")

    @Test
    fun canopyPieces_rtl_dark() = renderCanopyPieces(dark = true, name = "canopyPieces_dark")

    @Test
    fun canopyOverlap_rtl_light() = renderCanopyOverlap(dark = false, name = "canopyOverlap_light")

    @Test
    fun canopyOverlap_rtl_dark() = renderCanopyOverlap(dark = true, name = "canopyOverlap_dark")

    private fun renderCalendar(dark: Boolean, name: String) = paparazzi.snapshot(name = name) {
        AtharTheme(darkTheme = dark) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(AtharTheme.colors.parchment)
                    .padding(horizontal = 16.dp)
                    .padding(top = 36.dp),
            ) {
                AtharSubscriptionCalendar(
                    year = 2026, month = 12, today = java.time.LocalDate.of(2026, 12, 25),
                    marks = listOf(
                        AtharSubscriptionMark(10, "NE", AtharTint.Olive.solid(AtharTheme.colors), paid = true),
                        AtharSubscriptionMark(15, "SH", AtharTint.Terra.solid(AtharTheme.colors), paid = false),
                        AtharSubscriptionMark(28, "ST", AtharTint.Teal.solid(AtharTheme.colors), paid = false, count = 2),
                    ),
                    monthTitle = "ديسمبر 2026",
                    weekdayLabels = listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت"),
                    onPreviousMonth = {}, onNextMonth = {},
                    previousLabel = "الشهر السابق", nextLabel = "الشهر التالي",
                )
            }
        }
    }

    private fun renderCanopyPieces(dark: Boolean, name: String) = paparazzi.snapshot(name = name) {
        AtharTheme(darkTheme = dark) {
            Column(Modifier.fillMaxSize().background(AtharTheme.colors.parchment)) {
                AtharCanopy {
                    AtharText("الجمعة · 25 ديسمبر 2026", style = AtharTheme.typography.overline, color = AtharTheme.colors.heroSub)
                    Spacer(Modifier.height(6.dp))
                    AtharNumber(money = com.athar.core.common.money.Money.of(4280.toBigDecimal(), "SAR"), landmark = true, color = AtharTheme.colors.heroInk)
                    Spacer(Modifier.height(10.dp))
                    val (income, expense) = splitBarLabels()
                    val locale = java.util.Locale.forLanguageTag("ar")
                    AtharSplitBar(
                        incomeFraction = 0.586f,
                        incomeLabel = "$income · ${MoneyTextFormat.format(14500.toBigDecimal(), "SAR", locale)}",
                        expenseLabel = "$expense · ${MoneyTextFormat.format(10220.toBigDecimal(), "SAR", locale)}",
                    )
                }
                // The canopy reports its overlap-reduced height: the first row rides over the gold by
                // CanopyOverlap with no offset of its own.
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
                    AtharQuickTile(icon = AtharIcon.Plus, title = "إضافة", subtitle = "حركة يدوية", tint = AtharTint.Gold, onClick = {}, modifier = Modifier.weight(1f))
                    AtharQuickTile(icon = AtharIcon.Inbox, title = "مراجعة", subtitle = "الحركات المعلّقة", tint = AtharTint.Terra, badge = 3, onClick = {}, modifier = Modifier.weight(1f))
                    AtharQuickTile(icon = AtharIcon.Refresh, title = "الاشتراكات", subtitle = "الحركات المتكررة", tint = AtharTint.Teal, onClick = {}, modifier = Modifier.weight(1f))
                }
                Row(Modifier.padding(16.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)) {
                    AtharRingGauge(progress = 0.45f, label = "45٪")
                    AtharRingGauge(progress = 1f, label = "100٪", color = AtharTheme.colors.ember, size = 64.dp, stroke = 7.dp)
                }
            }
        }
    }

    /**
     * The real-app geometry: the NavHost content starts below the status bar, the canopy draws up
     * behind it (non-zero [LocalStatusBarInset]) and must still report only the height it occupies
     * there — so the first list card overlaps the gradient edge by exactly [CanopyOverlap].
     */
    private fun renderCanopyOverlap(dark: Boolean, name: String) = paparazzi.snapshot(name = name) {
        AtharTheme(darkTheme = dark) {
            val inset = 24.dp
            CompositionLocalProvider(LocalStatusBarInset provides inset) {
                Column(Modifier.fillMaxSize().background(AtharTheme.colors.parchment)) {
                    Spacer(Modifier.height(inset))
                    AtharCanopy {
                        AtharText("الجمعة · 25 ديسمبر 2026", style = AtharTheme.typography.overline, color = AtharTheme.colors.heroSub)
                        Spacer(Modifier.height(6.dp))
                        AtharNumber(money = com.athar.core.common.money.Money.of(4280.toBigDecimal(), "SAR"), landmark = true, color = AtharTheme.colors.heroInk)
                    }
                    // List header: the quick tiles sit exactly CanopyOverlap inside the gradient's bottom edge.
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                    ) {
                        AtharQuickTile(icon = AtharIcon.Plus, title = "إضافة", subtitle = "حركة يدوية", tint = AtharTint.Gold, onClick = {}, modifier = Modifier.weight(1f))
                        AtharQuickTile(icon = AtharIcon.Inbox, title = "مراجعة", subtitle = "الحركات المعلّقة", tint = AtharTint.Terra, badge = 3, onClick = {}, modifier = Modifier.weight(1f))
                        AtharQuickTile(icon = AtharIcon.Refresh, title = "الاشتراكات", subtitle = "الحركات المتكررة", tint = AtharTint.Teal, onClick = {}, modifier = Modifier.weight(1f))
                    }
                    AtharGroupCard(title = "قيد المراجعة", rowCount = 1, row = { AtharSettingRow(AtharIcon.Inbox, AtharTint.Terra, "البنك الأهلي", value = "ر.س 120.00", onClick = {}) })
                }
            }
        }
    }
}
