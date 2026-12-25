package com.athar.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.R
import com.athar.core.designsystem.theme.AtharTheme

/**
 * Bottom sheet — Aurum redesign: 30 dp top radius, surface colour, a grabber, optional
 * title + close. Pickers (language, currency, backup passphrase, own accounts) and every
 * ⓘ explanation open in one of these instead of expanding inside the list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtharSheet(
    onDismiss: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = AtharTheme
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        shape = theme.shapes.sheet,
        containerColor = theme.colors.surface,
        dragHandle = null,
        scrimColor = theme.colors.ink.copy(alpha = 0.45f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 6.dp, bottom = 12.dp)
                    .size(width = 42.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(theme.colors.surface3),
            )
            if (title != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = title, style = theme.typography.title, color = theme.colors.ink, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(
                            AtharIcon.Close.image,
                            contentDescription = stringResource(R.string.ds_close),
                            tint = theme.colors.muted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            content()
        }
    }
}
