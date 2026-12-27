package com.athar.feature.widgets.pending

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.background
import androidx.glance.layout.*
import com.athar.core.domain.model.Transaction
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.athar.feature.widgets.*

class PendingWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                PendingContent(context)
            }
        }
    }

    @Composable
    private fun PendingContent(context: Context) {
        val refreshToken by WidgetRefreshSignal.revision.collectAsState()
        var snapshot by remember { mutableStateOf<WidgetLoad<WidgetDataLoader.PendingSnapshot>>(WidgetLoad.Loading) }
        LaunchedEffect(refreshToken) {
            snapshot = loadWidgetState { WidgetDataLoader.loadPendingHead(context, max = 3) }
        }
        val s = (snapshot as? WidgetLoad.Ready)?.value
        if (s == null) {
            WidgetStatus(context, snapshot == WidgetLoad.Loading)
            return
        }
        val strings = context.widgetLocaleContext(s.localeTag)
        val layout = widgetLayout(context, context.widgetsHidden(), "pending")
        val title = if (layout.hidden) strings.getString(R.string.widget_pending_label)
            else strings.getString(R.string.widget_pending_count, "\u2066${s.totalCount}\u2069")
        Column(GlanceModifier.fillMaxSize().background(ImageProvider(R.drawable.widget_card))
            .clickable(context.widgetOpen("pending")).padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(GlanceModifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                OrderedPair(strings, first = {
                    Label(title, WidgetColors.Gold, 13, GlanceModifier.defaultWeight(), lines = 2)
                }, last = { WidgetControls(strings, layout, "pending") })
            }
            if (layout.hidden || s.head.isEmpty() || layout.pendingRows == 0) {
                val message = when {
                    layout.hidden -> R.string.widget_hidden
                    s.head.isEmpty() -> R.string.widget_pending_empty
                    else -> R.string.widget_open
                }
                Box(GlanceModifier.fillMaxWidth().defaultWeight().background(ImageProvider(R.drawable.widget_surface)),
                    contentAlignment = Alignment.Center) {
                    Label(strings.getString(message), WidgetColors.Secondary, lines = 2)
                }
            } else {
                val visible = s.head.take(layout.pendingRows)
                visible.forEach { tx ->
                    PendingRow(strings, tx, s.localeTag, layout, GlanceModifier.fillMaxWidth().defaultWeight())
                }
                if (s.totalCount > visible.size && layout.usableHeight >= 88 + visible.size * 74) {
                    Label(strings.getString(R.string.widget_pending_more, "\u2066${s.totalCount - visible.size}\u2069"),
                        WidgetColors.Secondary, 12, GlanceModifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun PendingRow(strings: Context, tx: Transaction, locale: String, layout: WidgetLayout, modifier: GlanceModifier) {
    val params = actionParametersOf(PendingWidgetActionParams.TransactionId to tx.id)
    val compact = layout.usableWidth < 260
    Column(modifier.padding(vertical = 2.dp).background(ImageProvider(R.drawable.widget_surface))) {
        Row(GlanceModifier.fillMaxWidth().defaultWeight().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            OrderedPair(strings, first = {
                Label(tx.merchant.ifBlank { "—" }, WidgetColors.Ink, if (compact) 12 else 14,
                    GlanceModifier.defaultWeight())
            }, last = {
                Label(widgetMoneyText(tx.amount, locale), WidgetColors.Gold, if (compact) 11 else 14)
            })
        }
        Row(GlanceModifier.fillMaxWidth().height(48.dp)) {
            val button = GlanceModifier.defaultWeight().height(48.dp)
            OrderedPair(strings, first = {
                Pill(button, strings.getString(R.string.widget_pending_confirm), R.drawable.widget_check,
                    compact, actionRunCallback<ConfirmPendingAction>(params))
            }, last = {
                OrderedPair(strings, first = {
                    Pill(button, strings.getString(R.string.widget_pending_categorize), R.drawable.widget_tag,
                        compact, strings.widgetOpen("pending:${tx.id}"))
                }, last = {
                    Pill(button, strings.getString(R.string.widget_pending_dismiss), R.drawable.widget_close,
                        compact, actionRunCallback<DismissPendingAction>(params))
                })
            })
        }
    }
}

@Composable
private fun Pill(modifier: GlanceModifier, label: String, icon: Int, compact: Boolean, action: Action) {
    val confirm = icon == R.drawable.widget_check
    Box(modifier.clickable(action), contentAlignment = Alignment.Center) {
        Box(GlanceModifier.fillMaxWidth().padding(horizontal = 3.dp).height(34.dp)
            .background(ImageProvider(if (confirm) R.drawable.widget_confirm else R.drawable.widget_secondary)),
            contentAlignment = Alignment.Center) {
            if (compact) Image(ImageProvider(icon), label, GlanceModifier.size(20.dp))
            else Label(label, if (confirm) WidgetColors.Olive else WidgetColors.Ink, 12)
        }
    }
}

class PendingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PendingWidget()
}