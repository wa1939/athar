package com.athar.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.content

/**
 * A quick-action tile — the row of three under the Today canopy: icon tile, title, one-line
 * subtitle, optional crimson count badge. ≥ 48 dp touch target; 14 dp radius like a card.
 */
@Composable
fun AtharQuickTile(
    icon: AtharIcon,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badge: Int? = null,
    tint: AtharTint = AtharTint.Gold,
    enabled: Boolean = true,
) {
    val theme = AtharTheme
    Surface(
        modifier = modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = theme.shapes.card,
        color = theme.colors.surface,
        border = if (theme.colors.isDark) BorderStroke(1.dp, theme.colors.divider) else null,
        shadowElevation = if (theme.colors.isDark) 0.dp else 6.dp,
    ) {
        Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 12.dp)) {
            Box(Modifier.size(36.dp)) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(theme.shapes.tile)
                        .background(tint.container(theme.colors)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon.image, contentDescription = null, tint = tint.content(theme.colors), modifier = Modifier.size(20.dp))
                }
                if (badge != null && badge > 0) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-6).dp)
                            .clip(CircleShape)
                            .background(theme.colors.crimson)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = badge.toString(),
                            style = theme.typography.caption.copy(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium),
                            color = Color.White,
                        )
                    }
                }
            }
            Text(
                text = title,
                style = theme.typography.headline.copy(fontSize = 14.sp, lineHeight = 19.sp),
                color = if (enabled) theme.colors.ink else theme.colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 10.dp),
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

