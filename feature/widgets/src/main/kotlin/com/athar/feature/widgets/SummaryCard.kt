package com.athar.feature.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.background
import androidx.glance.layout.*
import com.athar.core.common.money.Money
import java.math.RoundingMode

@Composable
internal fun SummaryCard(
    context: Context,
    locale: String,
    hidden: Boolean,
    net: Money,
    position: WidgetDataLoader.DeclaredPositionView?,
    month: WidgetDataLoader.MonthlySnapshot? = null,
    pending: Int = 0,
) {
    val strings = context.widgetLocaleContext(locale)
    val family = if (month == null) "today" else "month"
    val layout = widgetLayout(context, hidden, family)
    val wide = layout.usableWidth >= 224
    val breakdown = month != null && layout.showBreakdown
    val showPosition = position != null && layout.showPosition && (!breakdown || layout.usableHeight >= 204)
    val count = month == null && layout.showCount && (!showPosition || layout.usableHeight >= 204)
    val title = when {
        month != null && wide -> strings.getString(R.string.widget_monthly_title, "\u2066${month.yearMonth}\u2069")
        month != null -> strings.getString(R.string.widget_net_month)
        wide -> strings.getString(R.string.widget_today_title)
        else -> strings.getString(R.string.widget_net_today)
    }
    val figure = layout.money { widgetMoneyText(net, locale) }
    val maxSize = when {
        layout.usableHeight < 72 -> 14
        layout.usableHeight < 88 -> 19
        layout.usableHeight < 152 -> 25
        else -> 34
    }
    val size = ((layout.usableWidth - 20) * 1.65 / (figure.length - 1)).toInt().coerceIn(12, maxSize)
    val bar = breakdown && wide && layout.usableHeight >= 176 && (!showPosition || layout.usableHeight >= 232)
    Column(GlanceModifier.fillMaxSize().background(ImageProvider(R.drawable.widget_hero))
        .clickable(context.widgetOpen(if (month == null) "today" else "trends"))
        .padding(horizontal = 6.dp, vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OrderedPair(strings, first = {
                Label(title, WidgetColors.Caption, if (wide) 14 else 11, GlanceModifier.defaultWeight())
            }, last = { WidgetControls(strings, layout, family) })
        }
        Box(GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.Center) {
            Label(figure, WidgetColors.Caption, size, landmark = true)
        }
        if (breakdown && month != null) {
            if (bar) FlowBar(month)
            Row(GlanceModifier.fillMaxWidth().background(ImageProvider(R.drawable.widget_surface))
                .padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                OrderedPair(strings, first = {
                    FlowCell(strings.getString(R.string.widget_monthly_income), month.income, locale, true,
                        GlanceModifier.defaultWeight(), layout.usableWidth)
                }, last = {
                    FlowCell(strings.getString(R.string.widget_monthly_expense), month.expense, locale, false,
                        GlanceModifier.defaultWeight(), layout.usableWidth)
                })
            }
            Spacer(GlanceModifier.height(4.dp))
        }
        if (count) {
            Box(GlanceModifier.fillMaxWidth().height(48.dp).clickable(context.widgetOpen("pending")),
                contentAlignment = Alignment.Center) {
                Label(strings.getString(R.string.widget_today_pending_count, "\u2066$pending\u2069"),
                    if (pending == 0) WidgetColors.Olive else WidgetColors.Gold, 12,
                    GlanceModifier.background(ImageProvider(R.drawable.widget_surface)).padding(8.dp))
            }
        }
        if (showPosition && position != null) {
            Column(GlanceModifier.fillMaxWidth().background(ImageProvider(R.drawable.widget_surface))
                .padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Label(strings.getString(R.string.widget_declared_position, "\u2066${position.asOfDate}\u2069"),
                    WidgetColors.Secondary, 11)
                Label(widgetMoneyText(position.net, locale), size = 14)
            }
            Spacer(GlanceModifier.height(4.dp))
        }
    }
}

@Composable
private fun FlowCell(title: String, amount: Money, locale: String, income: Boolean, modifier: GlanceModifier, width: Int) {
    val value = widgetMoneyText(amount, locale)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Label(title, if (income) WidgetColors.Olive else WidgetColors.Gold, 11)
        Label(value, size = ((width - 24) * 0.8 / (value.length - 1)).toInt().coerceIn(10, 15))
    }
}

@Composable
private fun FlowBar(month: WidgetDataLoader.MonthlySnapshot) {
    val income = month.income.amount.abs()
    val total = income + month.expense.amount.abs()
    if (total.signum() == 0) return
    LinearProgressIndicator(progress = income.divide(total, 4, RoundingMode.HALF_UP).toFloat(),
        modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 12.dp).height(8.dp),
        color = WidgetColors.Cream, backgroundColor = WidgetColors.Track)
    Spacer(GlanceModifier.height(8.dp))
}