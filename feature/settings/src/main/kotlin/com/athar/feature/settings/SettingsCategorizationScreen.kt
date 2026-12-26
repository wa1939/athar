package com.athar.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.designsystem.component.AtharPageHeader
import com.athar.core.designsystem.theme.AtharTheme

/**
 * Categorization · pushed page — the bulk-categorize wizard only. The merchant catalog, community
 * rules and support diagnostics live on the Settings root (its Categorization / Support groups), so
 * they are not duplicated here; the root's ViewModel is shared (see AtharApp.settingsAreaViewModel).
 */
@Composable
fun SettingsCategorizationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val context = LocalContext.current
    val bulkStatus by viewModel.bulkCategorizeStatus.collectAsStateWithLifecycle()
    var bulkPromptCopied by remember { mutableStateOf(false) }
    val bulkPromptClipboardLabel = stringResource(R.string.settings_bulk_cat_prompt_clip_label)

    val bulkExportLauncher = rememberLauncherForActivityResult(CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportUncategorized(context.contentResolver, uri, com.athar.core.domain.repo.MerchantBulkExportMode.FULL_CONTEXT)
    }
    val bulkPrivateExportLauncher = rememberLauncherForActivityResult(CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportUncategorized(context.contentResolver, uri, com.athar.core.domain.repo.MerchantBulkExportMode.NO_RAW_BODY)
    }
    val bulkImportLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewCategorizations(context.contentResolver, uri) }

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
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sheets
// ─────────────────────────────────────────────────────────────────────────────
