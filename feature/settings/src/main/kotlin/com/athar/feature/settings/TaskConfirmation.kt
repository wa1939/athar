package com.athar.feature.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.theme.AtharTheme

@Composable
internal fun TaskConfirmation(title: String, body: String, action: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val theme = AtharTheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { AtharText(title, style = theme.typography.headline) },
        text = { AtharText(body, style = theme.typography.body) },
        confirmButton = { TextButton(onClick = onConfirm) { AtharText(action, color = theme.colors.crimson) } },
        dismissButton = { TextButton(onClick = onDismiss) { AtharText(stringResource(R.string.settings_action_cancel)) } },
        containerColor = theme.colors.parchment,
    )
}
