package com.athar.feature.widgets.today

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.athar.feature.widgets.*

class TodayWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { GlanceTheme { TodayLiveContent(context) } }
    }

    /** Session-composed path: reloads the encrypted snapshot, keyed on the refresh signal. */
    @Composable
    internal fun TodayLiveContent(context: Context) {
        val refreshToken by WidgetRefreshSignal.revision.collectAsState()
        var state by remember { mutableStateOf<WidgetLoad<WidgetDataLoader.TodaySnapshot>>(WidgetLoad.Loading) }
        LaunchedEffect(refreshToken) {
            state = loadWidgetState { WidgetDataLoader.loadTodaySnapshot(context) }
        }
        TodayWidgetContent(context, state, context.widgetsHidden())
    }

    /**
     * Shared three-state frame. The one-shot strong publisher (WM059) renders this
     * same tree with a [WidgetLoad.Ready] value only, so both publication paths use
     * one visual definition.
     */
    @Composable
    internal fun TodayWidgetContent(
        context: Context,
        state: WidgetLoad<WidgetDataLoader.TodaySnapshot>,
        hidden: Boolean = context.widgetsHidden(),
    ) {
        when (state) {
            WidgetLoad.Loading -> WidgetStatus(context, loading = true)
            WidgetLoad.Unavailable -> WidgetStatus(context, loading = false)
            is WidgetLoad.Ready -> {
                val s = state.value
                SummaryCard(context, s.localeTag, hidden, s.todayNet, s.declaredPosition, pending = s.pendingCount)
            }
        }
    }
}

class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()
}