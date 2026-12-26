package com.athar.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.content

/** One destination in the [AtharDock]. */
data class AtharDockItem(val key: String, val icon: AtharIcon, val label: String)

/**
 * The floating dock — Aurum redesign (approved: icons + centre “+” replace the brief's
 * icon-less bar). `Home · Trends · + · Plan | ⚙`. The active destination gets a gold
 * tint and gold-ink glyph (≥ 4.5:1); the “+” is the primary action and stays ≥ 48 dp.
 *
 * Accessibility: the row is one selectable tab group — the destinations *and* the gear are
 * `Role.Tab` items with a selected state, every target is ≥ 48 dp, and the gear/add buttons
 * carry their action as `contentDescription` (no duplicate `onClickLabel`).
 *
 * Place in a Scaffold `bottomBar`; the surface around it is transparent so parchment shows.
 */
@Composable
fun AtharDock(
    items: List<AtharDockItem>,
    selectedKey: String?,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    addLabel: String,
    onSettings: () -> Unit,
    settingsLabel: String,
    settingsSelected: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val theme = AtharTheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = theme.shapes.pill,
            color = theme.colors.surface.copy(alpha = 0.97f),
            border = if (theme.colors.isDark) BorderStroke(1.dp, theme.colors.divider) else null,
            shadowElevation = 12.dp,
        ) {
            Row(
                modifier = Modifier
                    .selectableGroup()
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val addAt = items.size / 2 + items.size % 2
                items.forEachIndexed { index, item ->
                    if (index == addAt) {
                        DockAddButton(onClick = onAdd, label = addLabel)
                    }
                    DockItem(item = item, selected = item.key == selectedKey, onClick = { onSelect(item.key) })
                }
                Spacer(
                    Modifier
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .width(1.dp)
                        .height(24.dp)
                        .background(theme.colors.divider),
                )
                DockGlyph(icon = AtharIcon.Settings, selected = settingsSelected, label = settingsLabel, onClick = onSettings)
            }
        }
    }
}

@Composable
private fun DockItem(item: AtharDockItem, selected: Boolean, onClick: () -> Unit) {
    val theme = AtharTheme
    val tint = if (selected) AtharTint.Gold.content(theme.colors) else theme.colors.muted
    Column(
        modifier = Modifier
            // 60 dp slots keep the whole dock within a 360 dp screen: 3 × 60 + add 58 + divider 9 + gear 48
            // + 5 × 2 dp spacing + 2 × 6 dp padding = 317 dp ≤ 320 dp after the 20 dp outer padding.
            .widthIn(min = 60.dp)
            .clip(theme.shapes.pill)
            .background(if (selected) AtharTint.Gold.container(theme.colors) else theme.colors.surface.copy(alpha = 0f))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(item.icon.image, contentDescription = null, tint = tint, modifier = Modifier.size(23.dp))
        Text(
            text = item.label,
            style = theme.typography.caption.copy(fontSize = theme.typography.caption.fontSize * 0.85f, lineHeight = theme.typography.caption.fontSize),
            color = tint,
            maxLines = 1,
        )
    }
}

@Composable
private fun DockGlyph(icon: AtharIcon, selected: Boolean, label: String, onClick: () -> Unit) {
    val theme = AtharTheme
    val tint = if (selected) AtharTint.Gold.content(theme.colors) else theme.colors.muted
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (selected) AtharTint.Gold.container(theme.colors) else theme.colors.surface.copy(alpha = 0f))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val image: ImageVector = icon.image
        Icon(image, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
    }
}

@Composable
private fun DockAddButton(onClick: () -> Unit, label: String) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .size(50.dp)
            .clip(CircleShape)
            .background(theme.colors.ember)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(AtharIcon.Plus.image, contentDescription = label, tint = theme.colors.onEmber, modifier = Modifier.size(26.dp))
    }
}

