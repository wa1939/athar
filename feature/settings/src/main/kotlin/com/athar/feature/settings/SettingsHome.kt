package com.athar.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.display.CurrencyCatalog
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.content
import com.athar.core.domain.repo.BackfillProgress
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
// Settings root — Aurum redesign, wave 1 (DESIGN.md · IA)
//
// Six grouped lists of 60 dp rows: Preferences · Messages · Your data ·
// Categorization · Manage · Support. Long explanations live behind ⓘ sheets;
// heavy flows are pushed pages (SettingsMessagesScreen, SettingsImportExportScreen,
// SettingsCategorizationScreen). The card composibles in SettingsScreen.kt keep
// their behaviour unchanged — only their home moved.
// ─────────────────────────────────────────────────────────────────────────────

private enum class SettingsSheet { Language, Currency, Backup, OwnAccounts, Updates, Diagnostics, ShareRules, About }

/** One row of the root list. */
private data class SettingsRow(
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

private data class SettingsGroup(val title: String, val note: String? = null, val rows: List<SettingsRow>)

/** Title + body for an ⓘ sheet, resolved in composition (click lambdas are not composable). */
@Composable
private fun infoPair(titleRes: Int, bodyRes: Int): Pair<String, String> =
    stringResource(titleRes) to stringResource(bodyRes)

/** Tracks the SMS permission while the screen is alive (re-read on every ON_RESUME). */
@Composable
private fun rememberSmsPermission(): Boolean {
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

@Composable
fun SettingsScreen(
    onOpenCategories: () -> Unit = {},
    onOpenSmsAudit: () -> Unit = {},
    onOpenActivityLog: () -> Unit = {},
    onOpenUserTemplates: () -> Unit = {},
    onOpenRecurringRules: () -> Unit = {},
    onOpenAccounts: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onOpenMessages: () -> Unit = {},
    onOpenImportExport: () -> Unit = {},
    onOpenCategorization: () -> Unit = {},
    onApplyLocale: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val context = LocalContext.current
    val isAr = currentUiLocale().language.equals("ar", ignoreCase = true)
    val smsGranted = rememberSmsPermission()

    val backupStatus by viewModel.status.collectAsStateWithLifecycle()
    val hijriEnabled by viewModel.hijriEnabled.collectAsStateWithLifecycle()
    val merchantCatalog by viewModel.merchantCatalog.collectAsStateWithLifecycle()
    val ownAccounts by viewModel.ownAccountNumbers.collectAsStateWithLifecycle()
    val displayCurrency by viewModel.displayCurrency.collectAsStateWithLifecycle()
    val appLocale by viewModel.appLocale.collectAsStateWithLifecycle()
    val recordingEnabled by viewModel.recordingEnabled.collectAsStateWithLifecycle()
    val recordingWriteFailed by viewModel.recordingWriteFailed.collectAsStateWithLifecycle()
    val diagnosticsStatus by viewModel.supportDiagnosticsStatus.collectAsStateWithLifecycle()
    val communityStatus by viewModel.communityShareStatus.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var sheet by remember { mutableStateOf<SettingsSheet?>(null) }
    var info by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingExportUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var pendingImportUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) pendingExportUri = uri
    }
    val importLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) pendingImportUri = uri
    }
    val diagnosticsLauncher = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportSupportDiagnostics(context.contentResolver, uri)
    }
    val communityLauncher = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportLearnedRules(context.contentResolver, uri)
    }
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }

    val currency = remember(displayCurrency) { CurrencyCatalog.entryOf(displayCurrency) }
    val currencyLabel = (if (isAr) currency?.labelAr else currency?.labelEn) ?: displayCurrency
    val languageValue = when (appLocale) {
        "ar" -> stringResource(if (isAr) R.string.settings_language_option_arabic_ar else R.string.settings_language_option_arabic_en)
        "en" -> stringResource(R.string.settings_language_option_english_en)
        else -> stringResource(if (isAr) R.string.settings_language_option_system_ar else R.string.settings_language_option_system_en)
    }
    val catalogSubtitle = if (merchantCatalog.updatesEnabled) {
        val v = merchantCatalog.version
        val n = merchantCatalog.entryCount
        if (v != null && n != null) stringResource(R.string.settings_merchant_catalog_version, v, n)
        else stringResource(R.string.settings_merchant_catalog_toggle_on)
    } else {
        stringResource(R.string.settings_merchant_catalog_toggle_off)
    }
    val recordingSubtitle = stringResource(if (recordingEnabled) R.string.settings_recording_body_on else R.string.settings_recording_body_off) +
        if (recordingWriteFailed) "\n" + stringResource(R.string.settings_recording_write_failed) else ""
    val currencyInfo = infoPair(R.string.settings_currency_title, R.string.settings_currency_body)
    val recordingInfo = infoPair(R.string.settings_recording_title, if (recordingEnabled) R.string.settings_recording_body_on else R.string.settings_recording_body_off)
    val backupInfo = infoPair(R.string.settings_backup_title, R.string.settings_backup_body)
    val ownAccountsInfo = infoPair(R.string.settings_own_accounts_title, R.string.settings_own_accounts_body)
    val catalogInfo = stringResource(R.string.settings_merchant_catalog_title) to
        stringResource(if (merchantCatalog.updatesEnabled) R.string.settings_merchant_catalog_body_on else R.string.settings_merchant_catalog_body_off)
    val updatesInfo = infoPair(R.string.settings_updates_title, R.string.settings_updates_body)
    val diagnosticsInfo = infoPair(R.string.settings_support_diagnostics_title, R.string.settings_support_diagnostics_body)
    val communityInfo = infoPair(R.string.settings_community_title, R.string.settings_community_body)

    val groups = listOf(
        SettingsGroup(
            title = stringResource(R.string.settings_section_preferences),
            rows = listOf(
                SettingsRow(AtharIcon.Globe, AtharTint.Slate, stringResource(R.string.settings_language_title), value = languageValue, onClick = { sheet = SettingsSheet.Language }),
                SettingsRow(
                    AtharIcon.Coins, AtharTint.Gold, stringResource(R.string.settings_currency_title),
                    value = "$currencyLabel · $displayCurrency",
                    onClick = { sheet = SettingsSheet.Currency },
                    onInfo = { info = currencyInfo },
                ),
                SettingsRow(
                    AtharIcon.Calendar, AtharTint.Teal, stringResource(R.string.settings_hijri_title),
                    subtitle = stringResource(if (hijriEnabled) R.string.settings_hijri_body_on else R.string.settings_hijri_body_off),
                    switchState = hijriEnabled, onSwitch = viewModel::setHijriEnabled,
                ),
            ),
        ),
        SettingsGroup(
            title = stringResource(R.string.settings_section_messages),
            note = stringResource(R.string.settings_note_messages),
            rows = listOf(
                SettingsRow(
                    AtharIcon.Message, AtharTint.Olive, stringResource(R.string.settings_sms_title),
                    value = stringResource(if (smsGranted) R.string.settings_sms_value_enabled else R.string.settings_sms_value_disabled),
                    statusDot = smsGranted, onClick = onOpenMessages,
                ),
                SettingsRow(
                    AtharIcon.Zap, AtharTint.Terra, stringResource(R.string.settings_recording_title),
                    subtitle = recordingSubtitle, switchState = recordingEnabled, onSwitch = viewModel::setRecordingEnabled,
                    onInfo = { info = recordingInfo },
                ),
            ),
        ),
        SettingsGroup(
            title = stringResource(R.string.settings_section_data),
            note = stringResource(R.string.settings_note_data),
            rows = listOf(
                SettingsRow(
                    AtharIcon.Archive, AtharTint.Gold, stringResource(R.string.settings_backup_title),
                    onClick = { sheet = SettingsSheet.Backup },
                    onInfo = { info = backupInfo },
                ),
                SettingsRow(AtharIcon.Swap, AtharTint.Teal, stringResource(R.string.settings_import_export_title), value = stringResource(R.string.settings_import_export_value), onClick = onOpenImportExport),
                SettingsRow(
                    AtharIcon.Hash, AtharTint.Slate, stringResource(R.string.settings_own_accounts_title),
                    value = stringResource(R.string.settings_own_accounts_count, ownAccounts.size),
                    onClick = { sheet = SettingsSheet.OwnAccounts },
                    onInfo = { info = ownAccountsInfo },
                ),
            ),
        ),
        SettingsGroup(
            title = stringResource(R.string.settings_section_categorization),
            rows = listOf(
                SettingsRow(AtharIcon.Tag, AtharTint.Rose, stringResource(R.string.settings_entry_categories_title), onClick = onOpenCategories),
                SettingsRow(
                    AtharIcon.Store, AtharTint.Olive, stringResource(R.string.settings_merchant_catalog_title),
                    subtitle = catalogSubtitle, switchState = merchantCatalog.updatesEnabled, onSwitch = viewModel::setMerchantCatalogUpdates,
                    onInfo = { info = catalogInfo },
                ),
                SettingsRow(AtharIcon.Sparkles, AtharTint.Plum, stringResource(R.string.settings_bulk_cat_title), onClick = onOpenCategorization),
            ),
        ),
        SettingsGroup(
            title = stringResource(R.string.settings_section_manage),
            rows = listOf(
                SettingsRow(AtharIcon.Wallet, AtharTint.Gold, stringResource(R.string.settings_entry_accounts_title), onClick = onOpenAccounts),
                SettingsRow(AtharIcon.Refresh, AtharTint.Terra, stringResource(R.string.settings_entry_recurring_title), onClick = onOpenRecurringRules),
                SettingsRow(AtharIcon.Bank, AtharTint.Slate, stringResource(R.string.settings_entry_user_templates_title), onClick = onOpenUserTemplates),
                SettingsRow(AtharIcon.File, AtharTint.Teal, stringResource(R.string.settings_entry_history_title), onClick = onOpenHistory),
                SettingsRow(AtharIcon.Inbox, AtharTint.Olive, stringResource(R.string.settings_entry_sms_audit_title), onClick = onOpenSmsAudit),
                SettingsRow(AtharIcon.Activity, AtharTint.Plum, stringResource(R.string.settings_entry_activity_log_title), onClick = onOpenActivityLog),
            ),
        ),
        SettingsGroup(
            title = stringResource(R.string.settings_section_support),
            rows = listOf(
                SettingsRow(
                    AtharIcon.Download, AtharTint.Slate, stringResource(R.string.settings_updates_title),
                    value = stringResource(R.string.settings_updates_value), onClick = { sheet = SettingsSheet.Updates },
                    onInfo = { info = updatesInfo },
                ),
                SettingsRow(
                    AtharIcon.Bug, AtharTint.Teal, stringResource(R.string.settings_support_diagnostics_title),
                    onClick = { sheet = SettingsSheet.Diagnostics },
                    onInfo = { info = diagnosticsInfo },
                ),
                SettingsRow(
                    AtharIcon.Heart, AtharTint.Rose, stringResource(R.string.settings_community_title),
                    onClick = { sheet = SettingsSheet.ShareRules },
                    onInfo = { info = communityInfo },
                ),
                SettingsRow(
                    AtharIcon.Info, AtharTint.Gold, stringResource(R.string.settings_about_title),
                    value = versionName?.let { stringResource(R.string.settings_about_version, it) },
                    onClick = { sheet = SettingsSheet.About },
                ),
            ),
        ),
    )

    val q = query.trim()
    val visible = groups
        .map { g ->
            g.copy(rows = g.rows.filter { r -> q.isEmpty() || r.title.contains(q, true) || (r.value?.contains(q, true) == true) || g.title.contains(q, true) })
        }
        .filter { it.rows.isNotEmpty() }

    Box(modifier.fillMaxSize().background(theme.colors.parchment)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            AtharText(
                text = stringResource(R.string.settings_screen_overline),
                style = theme.typography.display,
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
            )
            SettingsSearchField(query = query, onQueryChange = { query = it })
            Spacer(Modifier.height(14.dp))
            if (visible.isEmpty()) {
                AtharText(
                    text = stringResource(R.string.settings_search_empty, q),
                    style = theme.typography.body,
                    color = theme.colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                )
            }
            visible.forEach { g ->
                AtharGroupCard(
                    title = g.title,
                    note = g.note,
                    rowCount = g.rows.size,
                    row = { i ->
                        val r = g.rows[i]
                        AtharSettingRow(
                            icon = r.icon, tint = r.tint, title = r.title, subtitle = r.subtitle, value = r.value,
                            statusDot = r.statusDot, onClick = r.onClick, switchState = r.switchState, onSwitch = r.onSwitch,
                            onInfo = r.onInfo, danger = r.danger, enabled = r.enabled,
                        )
                    },
                )
                Spacer(Modifier.height(14.dp))
            }
            AtharText(
                text = stringResource(R.string.settings_footer_local),
                style = theme.typography.caption,
                color = theme.colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 24.dp),
            )
        }
    }

    when (sheet) {
        SettingsSheet.Language -> LanguageSheet(
            currentTag = appLocale,
            isAr = isAr,
            onSelect = { tag ->
                viewModel.setAppLocale(tag)
                onApplyLocale(tag)
                sheet = null
            },
            onDismiss = { sheet = null },
        )
        SettingsSheet.Currency -> CurrencySheet(currentCode = displayCurrency, isAr = isAr, onSelect = { viewModel.setDisplayCurrency(it); sheet = null }, onDismiss = { sheet = null })
        SettingsSheet.Backup -> BackupSheet(
            status = backupStatus,
            onExport = { exportLauncher.launch(DEFAULT_BACKUP_NAME) },
            onImport = { importLauncher.launch(arrayOf("application/octet-stream", "*/*")) },
            onClearStatus = viewModel::clearStatus,
            onDismiss = { sheet = null },
        )
        SettingsSheet.OwnAccounts -> OwnAccountsSheet(accounts = ownAccounts, onSave = viewModel::setOwnAccountNumbers, onDismiss = { sheet = null })
        SettingsSheet.Updates -> AtharSheet(onDismiss = { sheet = null }, title = stringResource(R.string.settings_updates_title)) { UpdatesCard() }
        SettingsSheet.Diagnostics -> AtharSheet(onDismiss = { sheet = null }, title = stringResource(R.string.settings_support_diagnostics_title)) {
            SupportDiagnosticsCard(status = diagnosticsStatus, onExport = { diagnosticsLauncher.launch("athar-support-diagnostics.json") }, onClear = viewModel::clearSupportDiagnosticsStatus)
        }
        SettingsSheet.ShareRules -> AtharSheet(onDismiss = { sheet = null }, title = stringResource(R.string.settings_community_title)) {
            CommunityRulesShareCard(
                status = communityStatus,
                onExport = { communityLauncher.launch("athar-shared-rules.json") },
                onOpenIssue = {
                    val rows = (communityStatus as? CommunityShareStatus.Exported)?.rows ?: 0
                    val url = buildGitHubIssueUrl(rows)
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        val clip = context.getSystemService(android.content.ClipboardManager::class.java)
                        clip?.setPrimaryClip(android.content.ClipData.newPlainText("Athar GitHub URL", url))
                    }
                },
                onClear = viewModel::clearCommunityShareStatus,
            )
        }
        SettingsSheet.About -> AboutSheet(versionName = versionName, onDismiss = { sheet = null })
        null -> Unit
    }

    info?.let { (title, body) ->
        AtharSheet(onDismiss = { info = null }, title = title) {
            AtharText(text = body, style = AtharTheme.typography.body, color = AtharTheme.colors.muted)
        }
    }

    pendingExportUri?.let { uri ->
        PassphrasePrompt(
            title = stringResource(R.string.settings_backup_passphrase_export_title),
            description = stringResource(R.string.settings_backup_passphrase_export_body),
            confirmLabel = stringResource(R.string.settings_backup_passphrase_export_confirm),
            onConfirm = { pass ->
                viewModel.export(context.contentResolver, uri, pass)
                pendingExportUri = null
            },
            onDismiss = { pendingExportUri = null },
        )
    }
    pendingImportUri?.let { uri ->
        PassphrasePrompt(
            title = stringResource(R.string.settings_backup_passphrase_import_title),
            description = stringResource(R.string.settings_backup_passphrase_import_body),
            confirmLabel = stringResource(R.string.settings_backup_passphrase_import_confirm),
            onConfirm = { pass ->
                viewModel.import(context.contentResolver, uri, pass)
                pendingImportUri = null
            },
            onDismiss = { pendingImportUri = null },
        )
    }
}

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
    val smsLauncher = rememberLauncherForActivityResult(RequestMultiplePermissions()) { results -> smsGranted = results.values.all { it } }
    val backfill by viewModel.backfillProgress.collectAsStateWithLifecycle()
    val pendingCount by viewModel.pendingCount.collectAsStateWithLifecycle()
    val rescanStatus by viewModel.rescanStatus.collectAsStateWithLifecycle()
    val recoverStatus by viewModel.recoverStatus.collectAsStateWithLifecycle()
    val recordingEnabled by viewModel.recordingEnabled.collectAsStateWithLifecycle()
    val recordingWriteFailed by viewModel.recordingWriteFailed.collectAsStateWithLifecycle()
    var showRescanConfirm by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<Pair<String, String>?>(null) }

    val backfillRunning = backfill is BackfillProgress.Running
    val backfillSubtitle = when (val p = backfill) {
        BackfillProgress.Idle -> stringResource(R.string.settings_backfill_body)
        is BackfillProgress.Running -> stringResource(R.string.settings_backfill_running, p.scanned)
        is BackfillProgress.Done -> stringResource(R.string.settings_backfill_done, p.scanned, p.sentToPipeline)
        is BackfillProgress.Failed -> stringResource(R.string.settings_backfill_failed, p.reason)
    }
    val rescanWorking = rescanStatus is RescanStatus.Working
    val rescanDone = rescanStatus as? RescanStatus.Done
    val rescanSubtitle = when {
        rescanWorking -> stringResource(R.string.settings_rescan_working)
        rescanDone != null -> stringResource(R.string.settings_rescan_done, rescanDone.clearedPending)
        else -> stringResource(R.string.settings_rescan_pending_count, pendingCount)
    }
    val recoverWorking = recoverStatus is RecoverStatus.Working
    val recoverDone = recoverStatus as? RecoverStatus.Done
    val recoverSubtitle = when {
        recoverWorking -> stringResource(R.string.settings_rescan_working)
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
            AtharGroupCard(title = stringResource(R.string.settings_scanning_section), rowCount = 3) { i ->
                when (i) {
                    0 -> AtharSettingRow(
                        icon = AtharIcon.Inbox, tint = AtharTint.Gold, title = stringResource(R.string.settings_backfill_title),
                        subtitle = backfillSubtitle, enabled = !backfillRunning,
                        onClick = { if (!backfillRunning) viewModel.runBackfill() },
                        onInfo = { info = backfillInfo },
                    )
                    1 -> AtharSettingRow(
                        icon = AtharIcon.Refresh, tint = AtharTint.Rose, title = stringResource(R.string.settings_rescan_title),
                        subtitle = rescanSubtitle, danger = true, enabled = !rescanWorking,
                        onClick = { if (rescanDone != null) viewModel.clearRescanStatus() else showRescanConfirm = true },
                        onInfo = { info = rescanInfo },
                    )
                    else -> AtharSettingRow(
                        icon = AtharIcon.History, tint = AtharTint.Teal, title = stringResource(R.string.settings_recover_title),
                        subtitle = recoverSubtitle ?: stringResource(R.string.settings_recover_body), enabled = !recoverWorking,
                        onClick = { if (recoverDone != null) viewModel.clearRecoverStatus() else viewModel.recoverDismissed() },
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

    if (showRescanConfirm) {
        RescanConfirmDialog(
            pendingCount = pendingCount,
            onConfirm = {
                showRescanConfirm = false
                viewModel.rescanAndClean()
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

@Composable
fun SettingsImportExportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val context = LocalContext.current
    val csvStatus by viewModel.csvStatus.collectAsStateWithLifecycle()
    val accounts by viewModel.statementImportAccounts.collectAsStateWithLifecycle()
    val selectedAccountId by viewModel.selectedStatementImportAccountId.collectAsStateWithLifecycle()
    val budgetStatus by viewModel.budgetTargetStatus.collectAsStateWithLifecycle()
    val wishlistStatus by viewModel.wishlistImportStatus.collectAsStateWithLifecycle()
    val investmentStatus by viewModel.investmentImportStatus.collectAsStateWithLifecycle()
    val taxStatus by viewModel.taxExportStatus.collectAsStateWithLifecycle()
    var taxYear by remember { mutableStateOf(java.time.Year.now().value) }

    val csvLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewCsvImport(context.contentResolver, uri) }
    val budgetTargetLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewBudgetTargetsImport(context.contentResolver, uri) }
    val wishlistImportLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewWishlistImport(context.contentResolver, uri) }
    val investmentImportLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewInvestmentImport(context.contentResolver, uri) }
    val csvExportLauncher = rememberLauncherForActivityResult(CreateDocument("text/csv")) { uri -> if (uri != null) viewModel.exportCsv(context.contentResolver, uri) }
    val taxExportLauncher = rememberLauncherForActivityResult(CreateDocument("application/pdf")) { uri -> if (uri != null) viewModel.exportTaxReport(context.contentResolver, uri, taxYear) }
    val tmoapTypes = arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "application/octet-stream", "*/*")

    Column(modifier.fillMaxSize().background(theme.colors.parchment)) {
        AtharPageHeader(title = stringResource(R.string.settings_import_export_title), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionLabel(stringResource(R.string.settings_import_section))
            CsvImportCard(
                status = csvStatus,
                accounts = accounts,
                selectedAccountId = selectedAccountId,
                onSelectAccount = viewModel::setStatementImportAccount,
                onImport = {
                    csvLauncher.launch(
                        arrayOf(
                            "text/csv", "text/comma-separated-values", "text/tab-separated-values", "text/plain",
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel",
                            "application/x-ofx", "application/vnd.intu.qfx", "application/x-mt940", "application/octet-stream", "*/*",
                        ),
                    )
                },
                onColumnMappingChange = viewModel::setCsvColumnMapping,
                onPreviewMappedImport = viewModel::previewCsvImportWithMapping,
                onRowIncludedChange = viewModel::setCsvImportRowIncluded,
                onRowEditChange = viewModel::setCsvImportRowEdit,
                onConfirmImport = viewModel::confirmCsvImport,
                onCancelPreview = viewModel::cancelCsvImportPreview,
                onExport = { csvExportLauncher.launch("athar-transactions.csv") },
                onClear = viewModel::clearCsvStatus,
            )
            BudgetTargetImportCard(
                status = budgetStatus,
                onImport = { budgetTargetLauncher.launch(tmoapTypes) },
                onConfirmImport = viewModel::confirmBudgetTargetsImport,
                onCancelPreview = viewModel::cancelBudgetTargetsImportPreview,
                onClear = viewModel::clearBudgetTargetStatus,
            )
            WishlistImportCard(
                status = wishlistStatus,
                onImport = { wishlistImportLauncher.launch(tmoapTypes) },
                onConfirmImport = viewModel::confirmWishlistImport,
                onCancelPreview = viewModel::cancelWishlistImportPreview,
                onClear = viewModel::clearWishlistImportStatus,
            )
            InvestmentImportCard(
                status = investmentStatus,
                onImport = { investmentImportLauncher.launch(tmoapTypes) },
                onConfirmImport = viewModel::confirmInvestmentImport,
                onCancelPreview = viewModel::cancelInvestmentImportPreview,
                onClear = viewModel::clearInvestmentImportStatus,
            )
            SectionLabel(stringResource(R.string.settings_export_section))
            TaxExportCard(
                year = taxYear,
                status = taxStatus,
                onYearChange = { year -> taxYear = year.coerceIn(2000, 2100) },
                onExport = { taxExportLauncher.launch("athar-tax-$taxYear.pdf") },
                onClear = viewModel::clearTaxExportStatus,
            )
            AtharText(text = stringResource(R.string.settings_note_import), style = theme.typography.caption, color = theme.colors.muted)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Categorization · pushed page (existing cards, unchanged)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SettingsCategorizationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val context = LocalContext.current
    val bulkStatus by viewModel.bulkCategorizeStatus.collectAsStateWithLifecycle()
    val communityStatus by viewModel.communityShareStatus.collectAsStateWithLifecycle()
    val merchantCatalog by viewModel.merchantCatalog.collectAsStateWithLifecycle()
    val diagnosticsStatus by viewModel.supportDiagnosticsStatus.collectAsStateWithLifecycle()
    var bulkPromptCopied by remember { mutableStateOf(false) }
    val bulkPromptClipboardLabel = stringResource(R.string.settings_bulk_cat_prompt_clip_label)

    val bulkExportLauncher = rememberLauncherForActivityResult(CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportUncategorized(context.contentResolver, uri, com.athar.core.domain.repo.MerchantBulkExportMode.FULL_CONTEXT)
    }
    val bulkPrivateExportLauncher = rememberLauncherForActivityResult(CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportUncategorized(context.contentResolver, uri, com.athar.core.domain.repo.MerchantBulkExportMode.NO_RAW_BODY)
    }
    val bulkImportLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewCategorizations(context.contentResolver, uri) }
    val communityLauncher = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportLearnedRules(context.contentResolver, uri)
    }
    val diagnosticsLauncher = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportSupportDiagnostics(context.contentResolver, uri)
    }

    Column(modifier.fillMaxSize().background(theme.colors.parchment)) {
        AtharPageHeader(title = stringResource(R.string.settings_section_categorization), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BulkCategorizeCard(
                status = bulkStatus,
                promptCopied = bulkPromptCopied,
                onCopyPrompt = {
                    val clip = context.getSystemService(android.content.ClipboardManager::class.java)
                    if (clip != null) {
                        clip.setPrimaryClip(android.content.ClipData.newPlainText(bulkPromptClipboardLabel, com.athar.core.domain.repo.merchantBulkAiPrompt))
                        bulkPromptCopied = true
                    }
                },
                onExport = { bulkExportLauncher.launch("athar-uncategorized.csv") },
                onExportPrivate = { bulkPrivateExportLauncher.launch("athar-uncategorized-private.csv") },
                onImport = { bulkImportLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "*/*")) },
                onConfirmImport = viewModel::confirmBulkCategorizeImport,
                onCancelPreview = viewModel::cancelBulkCategorizePreview,
                onClear = viewModel::clearBulkCategorizeStatus,
            )
            MerchantCatalogCard(
                state = merchantCatalog,
                onToggleUpdates = viewModel::setMerchantCatalogUpdates,
                onRefresh = viewModel::refreshMerchantCatalog,
                onReset = viewModel::resetMerchantCatalog,
            )
            CommunityRulesShareCard(
                status = communityStatus,
                onExport = { communityLauncher.launch("athar-shared-rules.json") },
                onOpenIssue = {
                    val rows = (communityStatus as? CommunityShareStatus.Exported)?.rows ?: 0
                    val url = buildGitHubIssueUrl(rows)
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        val clip = context.getSystemService(android.content.ClipboardManager::class.java)
                        clip?.setPrimaryClip(android.content.ClipData.newPlainText("Athar GitHub URL", url))
                    }
                },
                onClear = viewModel::clearCommunityShareStatus,
            )
            SupportDiagnosticsCard(
                status = diagnosticsStatus,
                onExport = { diagnosticsLauncher.launch("athar-support-diagnostics.json") },
                onClear = viewModel::clearSupportDiagnosticsStatus,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sheets
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    AtharText(text = text, style = AtharTheme.typography.overline, color = AtharTheme.colors.muted, modifier = Modifier.padding(top = 4.dp, start = 4.dp))
}

@Composable
private fun SettingsSearchField(query: String, onQueryChange: (String) -> Unit) {
    val theme = AtharTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.surface3)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AtharIcon.Search.image, contentDescription = null, tint = theme.colors.muted, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                AtharText(text = stringResource(R.string.settings_search_hint), style = theme.typography.body, color = theme.colors.muted)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = theme.typography.body.copy(color = theme.colors.ink),
                cursorBrush = SolidColor(theme.colors.ember),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Radio row used by the language and currency sheets. */
@Composable
private fun SheetOption(
    selected: Boolean,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
    label: String,
    detail: String? = null,
) {
    val theme = AtharTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) theme.colors.surface3 else Color.Transparent)
            .clickable(onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            AtharText(text = label, style = theme.typography.body, color = theme.colors.ink)
            if (detail != null) AtharText(text = detail, style = theme.typography.caption, color = theme.colors.muted)
        }
        if (selected) Icon(AtharIcon.Check.image, contentDescription = null, tint = theme.colors.goldInk, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun OptionBadge(text: String) {
    val theme = AtharTheme
    Box(
        Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(theme.colors.surface3),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(text = text, style = theme.typography.caption, color = theme.colors.ink)
    }
}

@Composable
private fun LanguageSheet(currentTag: String, isAr: Boolean, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val theme = AtharTheme
    AtharSheet(onDismiss = onDismiss, title = stringResource(R.string.settings_language_title)) {
        AtharText(text = stringResource(R.string.settings_language_body), style = theme.typography.caption, color = theme.colors.muted)
        Spacer(Modifier.height(8.dp))
        SheetOption(
            selected = currentTag.isEmpty(), onClick = { onSelect("") },
            leading = { Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) { Icon(AtharIcon.Globe.image, null, tint = theme.colors.ink, modifier = Modifier.size(20.dp)) } },
            label = stringResource(if (isAr) R.string.settings_language_option_system_ar else R.string.settings_language_option_system_en),
        )
        SheetOption(
            selected = currentTag == "ar", onClick = { onSelect("ar") },
            leading = { OptionBadge("ع") },
            label = stringResource(R.string.settings_language_option_arabic_ar),
            detail = stringResource(R.string.settings_language_option_arabic_en),
        )
        SheetOption(
            selected = currentTag == "en", onClick = { onSelect("en") },
            leading = { OptionBadge("En") },
            label = stringResource(R.string.settings_language_option_english_en),
        )
    }
}

@Composable
private fun CurrencySheet(currentCode: String, isAr: Boolean, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val theme = AtharTheme
    var q by rememberSaveable { mutableStateOf("") }
    val list = remember(q) {
        CurrencyCatalog.supported.filter { q.isBlank() || it.code.contains(q, true) || it.labelAr.contains(q, true) || it.labelEn.contains(q, true) }
    }
    AtharSheet(onDismiss = onDismiss, title = stringResource(R.string.settings_currency_title)) {
        SettingsSearchField(query = q, onQueryChange = { q = it })
        Spacer(Modifier.height(8.dp))
        list.forEach { entry ->
            SheetOption(
                selected = entry.code == currentCode,
                onClick = { onSelect(entry.code) },
                leading = { OptionBadge(entry.code.take(3)) },
                label = if (isAr) entry.labelAr else entry.labelEn,
                detail = "${entry.symbol} · ${entry.code}",
            )
        }
        Spacer(Modifier.height(6.dp))
        AtharText(text = stringResource(R.string.settings_currency_body), style = theme.typography.caption, color = theme.colors.muted)
    }
}

@Composable
private fun BackupSheet(status: BackupStatus, onExport: () -> Unit, onImport: () -> Unit, onClearStatus: () -> Unit, onDismiss: () -> Unit) {
    val theme = AtharTheme
    AtharSheet(onDismiss = onDismiss, title = stringResource(R.string.settings_backup_title)) {
        AtharText(text = stringResource(R.string.settings_backup_body), style = theme.typography.caption, color = theme.colors.muted)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(text = stringResource(R.string.settings_backup_export), onClick = onExport, modifier = Modifier.weight(1f))
            SecondaryButton(text = stringResource(R.string.settings_backup_import), onClick = onImport, modifier = Modifier.weight(1f))
        }
        BackupStatusText(status = status, onClearStatus = onClearStatus)
        Spacer(Modifier.height(6.dp))
        AtharText(text = stringResource(R.string.settings_backup_encryption_note), style = theme.typography.caption, color = theme.colors.muted)
    }
}

@Composable
private fun BackupStatusText(status: BackupStatus, onClearStatus: () -> Unit) {
    val theme = AtharTheme
    val text = when (status) {
        BackupStatus.Idle -> null
        BackupStatus.Working -> stringResource(R.string.settings_status_working)
        BackupStatus.ExportSuccess -> stringResource(R.string.settings_backup_export_success)
        BackupStatus.ImportSuccess -> stringResource(R.string.settings_backup_import_success)
        is BackupStatus.ExportFailure -> stringResource(R.string.settings_backup_export_failure)
        is BackupStatus.ImportFailure -> stringResource(R.string.settings_backup_import_failure)
    }
    if (text != null) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            AtharText(text = text, style = theme.typography.caption, color = theme.colors.muted, modifier = Modifier.weight(1f))
            if (status !is BackupStatus.Working) {
                TextButton(onClick = onClearStatus) { AtharText(stringResource(R.string.settings_action_ok), color = theme.colors.muted) }
            }
        }
    }
}

@Composable
private fun OwnAccountsSheet(accounts: List<String>, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val theme = AtharTheme
    var value by rememberSaveable { mutableStateOf(accounts.joinToString(", ")) }
    var saved by remember { mutableStateOf(false) }
    LaunchedEffect(saved) {
        if (saved) {
            delay(1200)
            onDismiss()
        }
    }
    AtharSheet(onDismiss = onDismiss, title = stringResource(R.string.settings_own_accounts_title)) {
        AtharText(text = stringResource(R.string.settings_own_accounts_body), style = theme.typography.caption, color = theme.colors.muted)
        Spacer(Modifier.height(12.dp))
        AtharTextField(
            value = value,
            onValueChange = { value = it },
            label = stringResource(R.string.settings_own_accounts_field_label),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            text = stringResource(R.string.settings_own_accounts_save),
            onClick = {
                onSave(value)
                saved = true
            },
        )
        if (saved) {
            Spacer(Modifier.height(8.dp))
            AtharText(text = stringResource(R.string.settings_own_accounts_saved, accounts.size), style = theme.typography.caption, color = theme.colors.olive, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AboutSheet(versionName: String?, onDismiss: () -> Unit) {
    val theme = AtharTheme
    AtharSheet(onDismiss = onDismiss, title = stringResource(R.string.settings_about_title)) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AtharText(text = stringResource(R.string.settings_about_title), style = theme.typography.title)
            AtharText(text = stringResource(R.string.settings_about_version, versionName ?: "—"), style = theme.typography.caption, color = theme.colors.muted)
            Spacer(Modifier.height(12.dp))
            AtharText(text = stringResource(R.string.settings_about_author), style = theme.typography.body, color = theme.colors.ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            AtharText(text = stringResource(R.string.settings_about_inspiration), style = theme.typography.caption, color = theme.colors.muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            AtharText(text = stringResource(R.string.settings_about_local), style = theme.typography.caption, color = theme.colors.muted, textAlign = TextAlign.Center)
        }
    }
}
