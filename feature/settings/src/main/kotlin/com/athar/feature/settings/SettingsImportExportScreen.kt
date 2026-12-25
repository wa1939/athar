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
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.theme.AtharTheme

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
