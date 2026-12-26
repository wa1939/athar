package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.athar.core.common.money.Money
import com.athar.core.designsystem.display.MoneyTextFormat
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.solid
import java.util.Locale

/**
 * IDE previews for the Aurum components (CONTRIBUTING: every reusable composable has one).
 * Headless goldens live in `AurumSnapshotTest`; these are for Android Studio's preview pane.
 */

private val SampleMoney = Money.of(4280.toBigDecimal(), "SAR")

private val SampleWeekdays = listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")

@Composable
private fun sampleMarks() = listOf(
    AtharSubscriptionMark(10, "NE", AtharTint.Olive.solid(AtharTheme.colors), paid = true),
    AtharSubscriptionMark(15, "SH", AtharTint.Terra.solid(AtharTheme.colors), paid = false),
    AtharSubscriptionMark(28, "ST", AtharTint.Teal.solid(AtharTheme.colors), paid = false, count = 2),
)

@Preview(name = "Canopy + quick tiles · light", showBackground = true, locale = "ar")
@Composable
private fun CanopyPreview() = CanopySample(dark = false)

@Preview(name = "Canopy + quick tiles · dark", showBackground = true, locale = "ar")
@Composable
private fun CanopyDarkPreview() = CanopySample(dark = true)

@Composable
private fun CanopySample(dark: Boolean) {
    AtharTheme(darkTheme = dark) {
        Column(Modifier.fillMaxSize().background(AtharTheme.colors.parchment)) {
            AtharCanopy {
                AtharText("الجمعة · 25 ديسمبر 2026", style = AtharTheme.typography.overline, color = AtharTheme.colors.heroSub)
                Spacer(Modifier.height(6.dp))
                AtharNumber(money = SampleMoney, landmark = true, color = AtharTheme.colors.heroInk)
                Spacer(Modifier.height(10.dp))
                val (income, expense) = splitBarLabels()
                val locale = Locale.forLanguageTag("ar")
                AtharSplitBar(
                    incomeFraction = 0.586f,
                    incomeLabel = "$income · ${MoneyTextFormat.format(14500.toBigDecimal(), "SAR", locale)}",
                    expenseLabel = "$expense · ${MoneyTextFormat.format(10220.toBigDecimal(), "SAR", locale)}",
                )
            }
            // The canopy reports its overlap-reduced height, so the first row rides over the gold by
            // CanopyOverlap with no offset of its own (same as AurumSnapshotTest.renderCanopyPieces).
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AtharQuickTile(icon = AtharIcon.Plus, title = "إضافة", subtitle = "حركة يدوية", tint = AtharTint.Gold, onClick = {}, modifier = Modifier.weight(1f))
                AtharQuickTile(icon = AtharIcon.Inbox, title = "مراجعة", subtitle = "الحركات المعلّقة", tint = AtharTint.Terra, badge = 3, onClick = {}, modifier = Modifier.weight(1f))
                AtharQuickTile(icon = AtharIcon.Refresh, title = "الاشتراكات", subtitle = "الحركات المتكررة", tint = AtharTint.Teal, onClick = {}, modifier = Modifier.weight(1f))
            }
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AtharRingGauge(progress = 0.45f, label = "45٪")
                AtharRingGauge(progress = 1f, label = "100٪", color = AtharTheme.colors.ember, size = 64.dp, stroke = 7.dp)
            }
        }
    }
}

@Preview(name = "Subscription calendar · light", showBackground = true, locale = "ar")
@Composable
private fun CalendarPreview() = CalendarSample(dark = false)

@Preview(name = "Subscription calendar · dark", showBackground = true, locale = "ar")
@Composable
private fun CalendarDarkPreview() = CalendarSample(dark = true)

@Composable
private fun CalendarSample(dark: Boolean) {
    AtharTheme(darkTheme = dark) {
        Box(Modifier.fillMaxSize().background(AtharTheme.colors.parchment).padding(horizontal = 16.dp).padding(top = 36.dp)) {
            AtharSubscriptionCalendar(
                year = 2026, month = 12, today = java.time.LocalDate.of(2026, 12, 25),
                marks = sampleMarks(), monthTitle = "ديسمبر 2026", weekdayLabels = SampleWeekdays,
                onPreviousMonth = {}, onNextMonth = {}, previousLabel = "الشهر السابق", nextLabel = "الشهر التالي",
            )
        }
    }
}

@Preview(name = "Settings group · light", showBackground = true, locale = "ar")
@Composable
private fun SettingsGroupPreview() = SettingsGroupSample(dark = false)

@Preview(name = "Settings group · dark", showBackground = true, locale = "ar")
@Composable
private fun SettingsGroupDarkPreview() = SettingsGroupSample(dark = true)

@Composable
private fun SettingsGroupSample(dark: Boolean) {
    val theme = AtharTheme
    AtharTheme(darkTheme = dark) {
        Column(Modifier.fillMaxSize().background(AtharTheme.colors.parchment).padding(20.dp)) {
            AtharPageHeader(title = "الإعدادات", onBack = {})
            Spacer(Modifier.height(14.dp))
            AtharGroupCard(title = "التفضيلات", rowCount = 4) { i ->
                when (i) {
                    0 -> AtharSettingRow(icon = AtharIcon.Globe, tint = AtharTint.Slate, title = "اللغة", value = "العربية", onClick = {}, onInfo = {})
                    1 -> AtharSettingRow(icon = AtharIcon.Coins, tint = AtharTint.Gold, title = "العملة المعروضة", value = "ريال سعودي · SAR", onClick = {})
                    2 -> AtharSettingRow(icon = AtharIcon.Calendar, tint = AtharTint.Teal, title = "عرض التاريخ الهجري", subtitle = "افتراضيًا، الميلادي فقط", switchState = true, onSwitch = {})
                    else -> AtharSettingRow(icon = AtharIcon.Zap, tint = AtharTint.Rose, title = "إعادة فحص الرسائل", subtitle = "المعلّقة الآن: 12", danger = true, onClick = {}, onInfo = {})
                }
            }
        }
    }
}

@Preview(name = "Dock · light", showBackground = true, locale = "ar")
@Composable
private fun DockPreview() = DockSample(dark = false)

@Preview(name = "Dock · dark", showBackground = true, locale = "ar")
@Composable
private fun DockDarkPreview() = DockSample(dark = true)

@Composable
private fun DockSample(dark: Boolean) {
    AtharTheme(darkTheme = dark) {
        Box(Modifier.fillMaxSize().background(AtharTheme.colors.parchment), contentAlignment = Alignment.BottomCenter) {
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
                settingsSelected = false,
            )
        }
    }
}

@Preview(name = "Sheet", showBackground = true, locale = "ar")
@Composable
private fun SheetPreview() {
    AtharTheme(darkTheme = false) {
        Box(Modifier.fillMaxSize().background(AtharTheme.colors.parchment), contentAlignment = Alignment.BottomCenter) {
            AtharSheet(onDismiss = {}, title = "معلومات عن هذا الإعداد") {
                AtharText(
                    "يظهر التاريخ الهجري بجانب الميلادي في العناوين والفواتير.",
                    style = AtharTheme.typography.body,
                    color = AtharTheme.colors.muted,
                )
            }
        }
    }
}
