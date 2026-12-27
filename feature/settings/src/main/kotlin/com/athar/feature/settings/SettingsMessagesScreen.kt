package com.athar.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.athar.core.designsystem.component.AtharGroupCard
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharPageHeader
import com.athar.core.designsystem.component.AtharSettingRow
import com.athar.core.designsystem.component.AtharSheet
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.content
import com.athar.core.domain.repo.BackfillProgress

// ─────────────────────────────────────────────────────────────────────────────
// Messages · pushed page
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SettingsMessagesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSmsAudit: () -> Unit = {},
    onOpenUserTemplates: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val context = LocalContext.current
    var smsGranted by remember { mutableStateOf(hasSmsPermissions(context)) }
    // Re-read on resume: the system permission dialog is an Activity on top of us.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) smsGranted = hasSmsPermissions(context) }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var permissionDenied by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val smsLauncher = rememberLauncherForActivityResult(RequestMultiplePermissions()) {
        smsGranted = hasSmsPermissions(context)
        permissionDenied = !smsGranted
    }
    val backfill by viewModel.backfillProgress.collectAsStateWithLifecycle()
    val pendingCount by viewModel.pendingCount.collectAsStateWithLifecycle()
    val rescanStatus by viewModel.rescanStatus.collectAsStateWithLifecycle()
    val recoverStatus by viewModel.recoverStatus.collectAsStateWithLifecycle()
    val recordingEnabled by viewModel.recordingEnabled.collectAsStateWithLifecycle()
    val recordingWriteFailed by viewModel.recordingWriteFailed.collectAsStateWithLifecycle()
    var showRecovery by remember { mutableStateOf(false) }
    var showRescanConfirm by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<Pair<String, String>?>(null) }

    val backfillRunning = backfill is BackfillProgress.Running
    val backfillSubtitle = when (val p = backfill) {
        BackfillProgress.Idle -> stringResource(R.string.settings_backfill_body)
        is BackfillProgress.Running -> stringResource(R.string.settings_backfill_running, p.scanned)
        is BackfillProgress.Done -> stringResource(R.string.settings_backfill_done, p.scanned, p.sentToPipeline)
        is BackfillProgress.Failed -> stringResource(R.string.settings_maintenance_error)
    }
    val rescanWorking = rescanStatus is RescanStatus.Working
    val rescanDone = rescanStatus as? RescanStatus.Done
    val failure = rescanStatus as? RescanStatus.Failed
    val rescanSubtitle = when {
        failure != null -> failure.cleared?.let { stringResource(R.string.settings_rescan_partial, it) }
            ?: stringResource(R.string.settings_maintenance_error)
        pendingCount < 0 -> stringResource(R.string.settings_status_working)
        rescanWorking -> stringResource(R.string.settings_rescan_working)
        rescanDone != null -> stringResource(R.string.settings_rescan_done, rescanDone.clearedPending)
        else -> stringResource(R.string.settings_rescan_pending_count, pendingCount)
    }
    val recoverWorking = recoverStatus is RecoverStatus.Working
    val recoverDone = recoverStatus as? RecoverStatus.Done
    val busy = backfillRunning || rescanWorking || recoverWorking
    val recoverSubtitle = when {
        recoverStatus == RecoverStatus.Failed -> stringResource(R.string.settings_maintenance_error)
        recoverWorking -> stringResource(R.string.settings_status_working)
        recoverDone != null -> stringResource(R.string.settings_recover_done, recoverDone.recovered)
        else -> null
    }
    val backfillInfo = infoPair(R.string.settings_backfill_title, R.string.settings_backfill_body)
    val rescanInfo = infoPair(R.string.settings_rescan_title, R.string.settings_rescan_body)
    val recoverInfo = infoPair(R.string.settings_recover_title, R.string.settings_recover_body)
    val recordingInfo = infoPair(R.string.settings_recording_title, if (recordingEnabled) R.string.settings_recording_body_on else R.string.settings_recording_body_off)

    Column(modifier.fillMaxSize().background(theme.colors.parchment)) {
        AtharPageHeader(title = stringResource(R.string.settings_messages_title), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SmsStatusCard(granted = smsGranted, onGrant = { smsLauncher.launch(SMS_PERMISSIONS) })
            if (permissionDenied && !smsGranted) {
                val settings = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.fromParts("package", context.packageName, null))
                if (settings.resolveActivity(context.packageManager) != null) {
                    SecondaryButton(stringResource(R.string.settings_permissions_open), onClick = { context.startActivity(settings) })
                }
            }
            AtharGroupCard(title = stringResource(R.string.settings_scanning_section), rowCount = 3) { i ->
                when (i) {
                    0 -> AtharSettingRow(
                        icon = AtharIcon.Inbox, tint = AtharTint.Gold, title = stringResource(R.string.settings_backfill_title),
                        subtitle = backfillSubtitle, enabled = smsGranted && !busy,
                        onClick = { if (hasSmsPermissions(context) && !busy) viewModel.runBackfill() },
                        onInfo = { info = backfillInfo },
                    )
                    1 -> AtharSettingRow(
                        icon = AtharIcon.Refresh, tint = AtharTint.Rose, title = stringResource(R.string.settings_rescan_action),
                        subtitle = rescanSubtitle, danger = true, enabled = smsGranted && !busy && pendingCount >= 0,
                        // The row is always the action; a finished result clears through its own OK.
                        onClick = { showRescanConfirm = true },
                        trailing = if (rescanDone != null || failure != null) ({ StatusOkButton(onClick = viewModel::clearRescanStatus) }) else null,
                        onInfo = { info = rescanInfo },
                    )
                    else -> AtharSettingRow(
                        icon = AtharIcon.History, tint = AtharTint.Teal, title = stringResource(R.string.settings_recover_title),
                        subtitle = recoverSubtitle ?: stringResource(R.string.settings_recover_body), enabled = !busy,
                        onClick = { showRecovery = true },
                        trailing = if (recoverDone != null || recoverStatus == RecoverStatus.Failed) ({ StatusOkButton(onClick = viewModel::clearRecoverStatus) }) else null,
                        onInfo = { info = recoverInfo },
                    )
                }
            }
            AtharGroupCard(title = stringResource(R.string.settings_recording_section), rowCount = 1) {
                AtharSettingRow(
                    icon = AtharIcon.Zap, tint = AtharTint.Terra, title = stringResource(R.string.settings_recording_title),
                    subtitle = stringResource(if (recordingEnabled) R.string.settings_recording_body_on else R.string.settings_recording_body_off) +
                        if (recordingWriteFailed) "\n" + stringResource(R.string.settings_recording_write_failed) else "",
                    switchState = recordingEnabled, onSwitch = viewModel::setRecordingEnabled,
                    onInfo = { info = recordingInfo },
                )
            }
            AtharGroupCard(title = stringResource(R.string.settings_logs_section), rowCount = 2) { i ->
                if (i == 0) {
                    AtharSettingRow(icon = AtharIcon.History, tint = AtharTint.Olive, title = stringResource(R.string.settings_entry_sms_audit_title), onClick = onOpenSmsAudit)
                } else {
                    AtharSettingRow(icon = AtharIcon.Bank, tint = AtharTint.Slate, title = stringResource(R.string.settings_entry_user_templates_title), onClick = onOpenUserTemplates)
                }
            }
        }
    }

    if (showRecovery) {
        TaskConfirmation(
            stringResource(R.string.settings_recover_title), stringResource(R.string.settings_recover_body),
            stringResource(R.string.settings_recover_action), onDismiss = { showRecovery = false },
        ) {
            showRecovery = false
            viewModel.recoverDismissed()
        }
    }
    if (showRescanConfirm && smsGranted && !busy) {
        RescanConfirmDialog(
            pendingCount = pendingCount,
            onConfirm = {
                showRescanConfirm = false
                smsGranted = hasSmsPermissions(context)
                if (smsGranted) viewModel.rescanAndClean()
            },
            onDismiss = { showRescanConfirm = false },
        )
    }
    info?.let { (title, body) ->
        AtharSheet(onDismiss = { info = null }, title = title) {
            AtharText(text = body, style = theme.typography.body, color = theme.colors.muted)
        }
    }
}

/** The “OK” that clears a finished Rescan/Recover result, placed in the row's trailing slot. */
@Composable
private fun StatusOkButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) { AtharText(stringResource(R.string.settings_action_ok), color = AtharTheme.colors.muted) }
}

@Composable
private fun SmsStatusCard(granted: Boolean, onGrant: () -> Unit) {
    val theme = AtharTheme
    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = theme.shapes.card,
        color = theme.colors.surface,
        shadowElevation = if (theme.colors.isDark) 0.dp else 6.dp,
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier.size(52.dp).clip(theme.shapes.tile).background(if (granted) AtharTint.Olive.container(theme.colors) else AtharTint.Rose.container(theme.colors)),
                    contentAlignment = Alignment.Center,
                ) {
                    val glyph = if (granted) AtharTint.Olive.content(theme.colors) else theme.colors.crimson
                    Icon(AtharIcon.Message.image, contentDescription = null, tint = glyph, modifier = Modifier.size(26.dp))
                }
                Column(Modifier.weight(1f)) {
                    AtharText(
                        text = stringResource(if (granted) R.string.settings_sms_card_title_granted else R.string.settings_sms_card_title_denied),
                        style = theme.typography.title,
                        color = if (granted) theme.colors.ink else theme.colors.crimson,
                    )
                    AtharText(text = stringResource(if (granted) R.string.settings_sms_card_body_granted else R.string.settings_sms_card_body_denied), style = theme.typography.caption, color = theme.colors.muted)
                }
            }
            if (!granted) PrimaryButton(text = stringResource(R.string.settings_sms_card_grant_action), onClick = onGrant)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Import & export · pushed page (existing import/export cards, unchanged)
// ─────────────────────────────────────────────────────────────────────────────