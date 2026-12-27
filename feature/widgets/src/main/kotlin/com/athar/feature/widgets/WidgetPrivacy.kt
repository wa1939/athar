package com.athar.feature.widgets

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.action.actionSendBroadcast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// One preference for the whole home screen. Never persist a snapshot or a merchant here.
private const val HIDDEN = "hidden"
private fun Context.privacy() = getSharedPreferences("widget_privacy", Context.MODE_PRIVATE)
internal fun Context.minimalWidget(key: String) = privacy().getBoolean(key, false)

internal fun densityAction(context: Context, key: String, minimal: Boolean) = actionSendBroadcast(
    Intent(context, WidgetPrivacyReceiver::class.java).setAction("com.athar.density.$key")
        .putExtra("family", key).putExtra("minimal", minimal),
)

internal fun Context.widgetsHidden() = privacy().getBoolean(HIDDEN, false)

internal fun privacyAction(context: Context, hide: Boolean) = actionSendBroadcast(
    Intent(context, WidgetPrivacyReceiver::class.java).putExtra(HIDDEN, hide),
)

/** Explicit broadcast also works on synchronous frames, which have no Glance callback session. */
class WidgetPrivacyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val family = intent.getStringExtra("family")
        when {
            intent.hasExtra(HIDDEN) -> app.privacy().edit().putBoolean(HIDDEN, intent.getBooleanExtra(HIDDEN, true)).apply()
            family == "today" || family == "month" || family == "pending" ->
                app.privacy().edit().putBoolean(family, intent.getBooleanExtra("minimal", false)).apply()
            else -> return
        }
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateAtharWidgets(app)
            } finally {
                result.finish()
            }
        }
    }
}
