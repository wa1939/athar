package com.athar.feature.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.clickable
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider

@Composable
internal fun widgetLayout(context: Context, hidden: Boolean, family: String): WidgetLayout {
    val size = LocalSize.current
    return WidgetLayout(size.width.value.toInt(), size.height.value.toInt(),
        context.resources.configuration.fontScale, hidden, context.minimalWidget(family))
}

@Composable
internal fun Label(
    text: String,
    color: ColorProvider = WidgetColors.Ink,
    size: Int = 13,
    modifier: GlanceModifier = GlanceModifier,
    lines: Int = 1,
    landmark: Boolean = false,
) {
    Text(text, modifier, maxLines = lines, style = TextStyle(
        color = color, fontSize = size.sp, textAlign = TextAlign.Center,
        fontFamily = if (landmark) FontFamily.Serif else FontFamily.SansSerif,
        fontWeight = if (landmark) FontWeight.Normal else FontWeight.Medium,
    ))
}

@Composable
internal fun WidgetStatus(context: Context, loading: Boolean) {
    Box(GlanceModifier.fillMaxSize().background(ImageProvider(R.drawable.widget_card))
        .clickable(context.widgetOpen("today")).padding(8.dp), contentAlignment = Alignment.Center) {
        Label(context.getString(if (loading) R.string.widget_loading else R.string.widget_unavailable),
            WidgetColors.Gold, 12, lines = 3)
    }
}

/** Launchers inflate rows in the phone direction, not necessarily the app language. */
@Composable
internal fun OrderedPair(
    strings: Context,
    first: @Composable () -> Unit,
    last: @Composable () -> Unit,
) {
    if (strings.resources.configuration.layoutDirection == LocalContext.current.resources.configuration.layoutDirection) {
        first()
        last()
    } else {
        last()
        first()
    }
}

@Composable
internal fun WidgetControls(strings: Context, layout: WidgetLayout, family: String) {
    if (!layout.hidden && layout.usableWidth >= 260) {
        Box(GlanceModifier.size(48.dp).clickable(densityAction(strings, family, !layout.minimal)),
            contentAlignment = Alignment.Center) {
            Box(GlanceModifier.size(32.dp).background(ImageProvider(R.drawable.widget_eye_tile)), contentAlignment = Alignment.Center) {
                Image(ImageProvider(if (layout.minimal) R.drawable.widget_expand else R.drawable.widget_reduce),
                    strings.getString(if (layout.minimal) R.string.widget_expand else R.string.widget_reduce),
                    GlanceModifier.size(22.dp))
            }
        }
    }
    PrivacyButton(strings, layout.hidden)
}

@Composable
internal fun PrivacyButton(strings: Context, hidden: Boolean) {
    Box(GlanceModifier.size(48.dp).clickable(privacyAction(strings, !hidden)),
        contentAlignment = Alignment.Center) {
        Box(GlanceModifier.size(32.dp).background(ImageProvider(R.drawable.widget_eye_tile)),
            contentAlignment = Alignment.Center) {
            Image(ImageProvider(if (hidden) R.drawable.widget_show else R.drawable.widget_hide),
                strings.getString(if (hidden) R.string.widget_show else R.string.widget_hide),
                GlanceModifier.size(20.dp))
        }
    }
}