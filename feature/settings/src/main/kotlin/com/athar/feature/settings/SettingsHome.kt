package com.athar.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.designsystem.component.AtharGroupCard
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharSettingRow
import com.athar.core.designsystem.component.AtharSheet
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.display.CurrencyCatalog
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.content

// ─────────────────────────────────────────────────────────────────────────────
// Settings root — Aurum redesign, wave 1 (DESIGN.md · IA)
//
// Six grouped lists of 60 dp rows: Preferences · Messages · Your data ·
// Categorization · Manage · Support. Long explanations live behind ⓘ sheets;
// heavy flows are pushed pages (SettingsMessagesScreen, SettingsImportExportScreen,
// SettingsCategorizationScreen). The card composibles in SettingsScreen.kt keep
// their behaviour unchanged — only their home moved.
// ─────────────────────────────────────────────────────────────────────────────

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
                    subtitle = catalogSubtitle, onClick = { sheet = SettingsSheet.MerchantCatalog },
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
        SettingsSheet.MerchantCatalog -> AtharSheet(onDismiss = { sheet = null }, title = stringResource(R.string.settings_merchant_catalog_title)) {
            // The catalog's full surface (toggle · status · refresh · reset) lives here only — not duplicated
            // on the pushed Categorization page.
            MerchantCatalogCard(
                state = merchantCatalog,
                onToggleUpdates = viewModel::setMerchantCatalogUpdates,
                onRefresh = viewModel::refreshMerchantCatalog,
                onReset = viewModel::resetMerchantCatalog,
            )
        }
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
