package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.R
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.content

/**
 * One settings row — Aurum redesign (DESIGN.md · Components).
 *
 * `tile · title · subtitle|value · ⓘ · switch|chevron`
 *
 * - A row with a [switchState] is a toggleable Switch (whole row ≥ 48 dp); state is read in
 *   the subtitle, never as a value.
 * - A row with an [onClick] shows an auto-mirrored chevron.
 * - [onInfo] opens the long explanation in a sheet so the row itself stays one line.
 * - [danger] renders a crimson tile + title for destructive actions (rescan, delete).
 * - [trailing] is an optional slot before the chevron/switch — e.g. the “OK” that clears a finished
 *   result, so the row itself stays the action (the legacy cards' behaviour).
 */
@Composable
fun AtharSettingRow(
    icon: AtharIcon,
    tint: AtharTint,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    statusDot: Boolean? = null,
    onClick: (() -> Unit)? = null,
    switchState: Boolean? = null,
    onSwitch: ((Boolean) -> Unit)? = null,
    onInfo: (() -> Unit)? = null,
    danger: Boolean = false,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val theme = AtharTheme
    val isSwitch = switchState != null
    val clickable = onClick != null && !isSwitch
    val container = if (danger) {
        if (theme.colors.isDark) Color(0xFF3A211E) else Color(0xFFF8E3E1)
    } else {
        tint.container(theme.colors)
    }
    val glyph = if (danger) theme.colors.crimson else tint.content(theme.colors)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                when {
                    isSwitch -> Modifier.toggleable(
                        value = switchState,
                        enabled = enabled,
                        role = Role.Switch,
                        onValueChange = { onSwitch?.invoke(it) },
                    )
                    clickable -> Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                    else -> Modifier
                },
            )
            .heightIn(min = 60.dp)
            .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(theme.shapes.tile).background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon.image, contentDescription = null, tint = glyph, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            AtharText(
                text = title,
                style = theme.typography.headline,
                color = if (danger) theme.colors.crimson else theme.colors.ink,
                maxLines = 2,
            )
            if (subtitle != null) {
                AtharText(text = subtitle, style = theme.typography.caption, color = theme.colors.muted, maxLines = 2)
            }
        }
        if (onInfo != null) {
            IconButton(onClick = onInfo, enabled = enabled, modifier = Modifier.size(40.dp)) {
                Icon(
                    AtharIcon.Info.image,
                    contentDescription = stringResource(R.string.ds_about_this_setting),
                    tint = theme.colors.muted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (value != null && !isSwitch) {
            Row(
                modifier = Modifier.widthIn(max = 150.dp).padding(start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (statusDot != null) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (statusDot) theme.colors.olive else theme.colors.muted),
                    )
                }
                Text(
                    text = value,
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing?.invoke()
        if (isSwitch) {
            Switch(
                checked = switchState,
                onCheckedChange = null, // the row owns the toggle
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = theme.colors.ember,
                    checkedThumbColor = theme.colors.onEmber,
                    uncheckedTrackColor = theme.colors.surface3,
                    uncheckedThumbColor = if (theme.colors.isDark) theme.colors.ink else Color.White,
                    uncheckedBorderColor = theme.colors.muted.copy(alpha = 0.35f),
                ),
            )
        } else if (clickable) {
            Spacer(Modifier.width(4.dp))
            Icon(AtharIcon.ChevronForward.image, contentDescription = null, tint = theme.colors.muted, modifier = Modifier.size(20.dp))
        }
    }
}

/** Inset divider between rows inside an [AtharGroupCard] — starts after the 38 dp tile + 14 dp gap. */
@Composable
fun AtharRowDivider(modifier: Modifier = Modifier) {
    val theme = AtharTheme
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = 66.dp)
            .height(1.dp)
            .background(theme.colors.divider),
    )
}
