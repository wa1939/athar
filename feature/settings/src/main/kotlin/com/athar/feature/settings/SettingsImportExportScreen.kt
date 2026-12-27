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
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharSettingRow
import com.athar.core.designsystem.component.AtharGroupCard
import com.athar.core.designsystem.theme.AtharTint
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

private enum class TransferTask(val title: Int, val icon: AtharIcon, val tint: AtharTint) {
    Statement(R.string.settings_csv_action_import, AtharIcon.Bank, AtharTint.Gold),
    Budget(R.string.settings_budget_targets_title, AtharIcon.Wallet, AtharTint.Olive),
    Wishlist(R.string.settings_wishlist_import_title, AtharIcon.Heart, AtharTint.Rose),
    Investments(R.string.settings_investment_import_title, AtharIcon.Users, AtharTint.Teal),
    Csv(R.string.settings_csv_download, AtharIcon.Table, AtharTint.Olive),
    Tax(R.string.settings_tax_title, AtharIcon.File, AtharTint.Gold),
}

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
    var taxYear by rememberSaveable { mutableStateOf(java.time.Year.now().value) }

    val csvLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewCsvImport(context.contentResolver, uri) }
    val budgetTargetLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewBudgetTargetsImport(context.contentResolver, uri) }
    val wishlistImportLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewWishlistImport(context.contentResolver, uri) }
    val investmentImportLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri -> if (uri != null) viewModel.previewInvestmentImport(context.contentResolver, uri) }
    val csvExportLauncher = rememberLauncherForActivityResult(CreateDocument("text/csv")) { uri -> if (uri != null) viewModel.exportCsv(context.contentResolver, uri) }
    val taxExportLauncher = rememberLauncherForActivityResult(CreateDocument("application/pdf")) { uri -> if (uri != null) viewModel.exportTaxReport(context.contentResolver, uri, taxYear) }
    val tmoapTypes = arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "application/octet-stream", "*/*")

    var task by rememberSaveable { mutableStateOf<TransferTask?>(null) }
    var discard by rememberSaveable { mutableStateOf(false) }
    val working = csvStatus is CsvStatus.Working || budgetStatus is BudgetTargetStatus.Working ||
        wishlistStatus is WishlistImportStatus.Working || investmentStatus is InvestmentImportStatus.Working ||
        taxStatus is TaxExportStatus.Working
    val preview = csvStatus is CsvStatus.Preview || csvStatus is CsvStatus.MappingRequired ||
        budgetStatus is BudgetTargetStatus.Preview || wishlistStatus is WishlistImportStatus.Preview ||
        investmentStatus is InvestmentImportStatus.Preview
    val close: () -> Unit = {
        when (task) {
            TransferTask.Statement, TransferTask.Csv -> viewModel.clearCsvStatus()
            TransferTask.Budget -> viewModel.clearBudgetTargetStatus()
            TransferTask.Wishlist -> viewModel.clearWishlistImportStatus()
            TransferTask.Investments -> viewModel.clearInvestmentImportStatus()
            TransferTask.Tax -> viewModel.clearTaxExportStatus()
            null -> Unit
        }
        task = null
        discard = false
    }
    val back: () -> Unit = {
        when {
            working -> Unit
            preview -> discard = true
            task != null -> close()
            else -> onBack()
        }
    }
    BackHandler(task != null, onBack = back)
    if (discard) TaskConfirmation(
        stringResource(R.string.settings_discard_review), stringResource(R.string.settings_discard_copy),
        stringResource(R.string.settings_discard_action), onDismiss = { discard = false }, onConfirm = close,
    )
    val menuScroll = rememberScrollState()
    val detailScroll = androidx.compose.runtime.key(task) { rememberScrollState() }
    Column(modifier.fillMaxSize().background(theme.colors.parchment)) {
        AtharPageHeader(title = stringResource(task?.title ?: R.string.settings_import_export_title), onBack = back)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(if (task == null) menuScroll else detailScroll)
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (task == TransferTask.Csv || task == TransferTask.Tax) {
                AtharText(stringResource(R.string.settings_plain_export), style = theme.typography.body)
            }
            when (task) {
                null -> {
                    val imports = listOf(TransferTask.Statement, TransferTask.Budget, TransferTask.Wishlist, TransferTask.Investments)
                    val exports = listOf(TransferTask.Csv, TransferTask.Tax)
                    AtharGroupCard(imports.size, stringResource(R.string.settings_import_section),
                        note = stringResource(R.string.settings_review_notice)) { i ->
                        val item = imports[i]
                        AtharSettingRow(item.icon, item.tint, stringResource(item.title), onClick = { task = item })
                    }
                    AtharGroupCard(exports.size, stringResource(R.string.settings_export_section),
                        note = stringResource(R.string.settings_plain_export)) { i ->
                        val item = exports[i]
                        AtharSettingRow(item.icon, item.tint, stringResource(item.title), onClick = { task = item })
                    }
                }
                TransferTask.Csv -> {
                    AtharText(stringResource(R.string.settings_csv_scope), style = theme.typography.body)
                    when (val status = csvStatus) {
                        CsvStatus.Working -> AtharText(stringResource(R.string.settings_status_working))
                        is CsvStatus.Exported -> AtharText(stringResource(R.string.settings_csv_exported, status.count), color = theme.colors.olive)
                        is CsvStatus.Failed -> AtharText(stringResource(R.string.settings_export_failure), color = theme.colors.crimson)
                        else -> Unit
                    }
                    if (!working) PrimaryButton(stringResource(R.string.settings_csv_download),
                        onClick = { csvExportLauncher.launch("athar-transactions.csv") })
                }
                TransferTask.Statement -> CsvImportCard(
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
                    onClear = viewModel::clearCsvStatus,
                )
                TransferTask.Budget -> BudgetTargetImportCard(
                    status = budgetStatus,
                    onImport = { budgetTargetLauncher.launch(tmoapTypes) },
                    onConfirmImport = viewModel::confirmBudgetTargetsImport,
                    onCancelPreview = viewModel::cancelBudgetTargetsImportPreview,
                    onClear = viewModel::clearBudgetTargetStatus,
                )
                TransferTask.Wishlist -> WishlistImportCard(
                    status = wishlistStatus,
                    onImport = { wishlistImportLauncher.launch(tmoapTypes) },
                    onConfirmImport = viewModel::confirmWishlistImport,
                    onCancelPreview = viewModel::cancelWishlistImportPreview,
                    onClear = viewModel::clearWishlistImportStatus,
                )
                TransferTask.Investments -> InvestmentImportCard(
                    status = investmentStatus,
                    onImport = { investmentImportLauncher.launch(tmoapTypes) },
                    onConfirmImport = viewModel::confirmInvestmentImport,
                    onCancelPreview = viewModel::cancelInvestmentImportPreview,
                    onClear = viewModel::clearInvestmentImportStatus,
                )
                TransferTask.Tax -> TaxExportCard(
                    year = taxYear,
                    status = taxStatus,
                    onYearChange = { year -> taxYear = year.coerceIn(2000, 2100) },
                    onExport = { taxExportLauncher.launch("athar-tax-$taxYear.pdf") },
                    onClear = viewModel::clearTaxExportStatus,
                )
            }
        }
    }
}