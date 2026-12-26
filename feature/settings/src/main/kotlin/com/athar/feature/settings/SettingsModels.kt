package com.athar.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.theme.AtharTint

// Shared shape of the Aurum settings IA: rows, groups, sheets, small helpers.
/** Bottom sheets the settings root can open. */
internal enum class SettingsSheet { Language, Currency, Backup, OwnAccounts, Updates, MerchantCatalog, Diagnostics, ShareRules, About }

internal data class SettingsRow(
    val icon: AtharIcon,
    val tint: AtharTint,
    val title: String,
    val subtitle: String? = null,
    val value: String? = null,
    val statusDot: Boolean? = null,
    val onClick: (() -> Unit)? = null,
    val switchState: Boolean? = null,
    val onSwitch: ((Boolean) -> Unit)? = null,
    val onInfo: (() -> Unit)? = null,
    val danger: Boolean = false,
    val enabled: Boolean = true,
)

internal data class SettingsGroup(val title: String, val note: String? = null, val rows: List<SettingsRow>)

/** Title + body for an ⓘ sheet, resolved in composition (click lambdas are not composable). */
@Composable
internal fun infoPair(titleRes: Int, bodyRes: Int): Pair<String, String> =
    stringResource(titleRes) to stringResource(bodyRes)

/** Tracks the SMS permission while the screen is alive (re-read on every ON_RESUME). */
@Composable
internal fun rememberSmsPermission(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember { mutableStateOf(hasSmsPermissions(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) granted = hasSmsPermissions(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return granted
}
