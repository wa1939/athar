@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.athar.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.*
import com.athar.core.designsystem.display.CurrencyCatalog
import com.athar.core.designsystem.display.LocalDisplayCurrency
import com.athar.core.designsystem.display.MoneyTextFormat
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.container
import com.athar.core.designsystem.theme.content
import com.athar.core.domain.model.Account
import com.athar.core.domain.model.AccountBalance
import com.athar.core.domain.model.AccountRouting
import com.athar.core.domain.model.AccountType
import com.athar.core.domain.model.MANUAL_ACCOUNT_ID

private enum class AccountPanel { Add, Actions, Edit, Reconcile, Delete }

@Composable
fun AccountsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountsViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val balances by viewModel.balances.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val errorDetail by viewModel.errorDetail.collectAsStateWithLifecycle()
    val reconcileEvent by viewModel.reconcileEvent.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf(AccountFilter.Active) }
    var query by rememberSaveable { mutableStateOf("") }
    var searching by rememberSaveable { mutableStateOf(false) }
    var panel by rememberSaveable { mutableStateOf<AccountPanel?>(null) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val current = balances.firstOrNull { it.account.id == selected }
    val visible = remember(balances, filter, query) { balances.filteredAccounts(filter, query) }
    val scroll = rememberScrollState()
    val dismiss = { if (!saving) panel = null }
    val editing = panel == AccountPanel.Edit || panel == AccountPanel.Add

    LaunchedEffect(reconcileEvent) {
        if (reconcileEvent != null) {
            kotlinx.coroutines.delay(4_000)
            viewModel.clearReconcileEvent()
        }
    }
    Column(modifier.fillMaxSize().background(theme.colors.parchment).imePadding()) {
        AtharPageHeader(stringResource(R.string.settings_accounts_overline), onBack)
        reconcileEvent?.let { ReconcileToast(it, viewModel::clearReconcileEvent) }
        Column(
            Modifier.verticalScroll(scroll).padding(horizontal = 20.dp).padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AccountFilter.entries.forEach { option ->
                        val label = when (option) {
                            AccountFilter.Active -> R.string.accounts_active
                            AccountFilter.Cards -> R.string.accounts_cards
                            AccountFilter.Archived -> R.string.accounts_archived
                        }
                        AccountChoice(stringResource(label), filter == option) { filter = option }
                    }
                }
                IconButton(onClick = { searching = !searching; query = "" }) {
                    Icon(
                        if (searching) AtharIcon.Close.image else AtharIcon.Search.image,
                        stringResource(if (searching) R.string.accounts_clear else R.string.accounts_search),
                        tint = theme.colors.ink,
                    )
                }
            }
            if (searching) {
                AtharTextField(query, { query = it }, stringResource(R.string.accounts_search), Modifier.fillMaxWidth())
            } else if (filter != AccountFilter.Archived && visible.isNotEmpty()) {
                BalanceSummary(visible, cards = filter == AccountFilter.Cards)
            }
            if (filter != AccountFilter.Archived) {
                AccountButton(stringResource(if (filter == AccountFilter.Cards) R.string.accounts_add_card else R.string.settings_accounts_add)) {
                    viewModel.clearError()
                    selected = null
                    panel = AccountPanel.Add
                }
            }
            if (visible.isEmpty()) {
                AtharCard {
                    AtharText(stringResource(when {
                        query.isNotBlank() -> R.string.accounts_none
                        filter == AccountFilter.Archived -> R.string.accounts_no_archive
                        filter == AccountFilter.Cards -> R.string.accounts_no_cards
                        else -> R.string.settings_accounts_empty
                    }))
                    if (query.isNotBlank()) TextButton(onClick = { query = "" }) { AtharText(stringResource(R.string.accounts_clear)) }
                }
            } else {
                AtharGroupCard(rowCount = visible.size) { index ->
                    val balance = visible[index]
                    AccountRow(balance) {
                        selected = balance.account.id
                        panel = AccountPanel.Actions
                    }
                }
            }
        }
    }

    val errorText = when (error) {
        AccountError.SAVE_FAILED -> stringResource(R.string.settings_accounts_error_save_failed)
        AccountError.UPDATE_FAILED -> stringResource(R.string.settings_accounts_error_update_failed)
        AccountError.ARCHIVE_FAILED -> stringResource(R.string.settings_accounts_error_archive_failed)
        AccountError.DELETE_HAS_TRANSACTIONS -> stringResource(R.string.settings_accounts_error_delete_has_transactions)
        null -> null
    }
    if (errorText != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { AtharText(errorText) },
            text = { errorDetail?.let { AtharText(it, style = theme.typography.caption) } },
            confirmButton = { TextButton(onClick = viewModel::clearError) { AtharText(stringResource(R.string.settings_action_ok)) } },
            containerColor = theme.colors.surface,
        )
    }
    if (editing && (panel == AccountPanel.Add || current != null)) {
        val account = current?.account
        AccountEditor(account, filter == AccountFilter.Cards, saving, dismiss) { name, type, amount, aliases, notes ->
            val saved = {
                panel = null
                if (account == null || (filter == AccountFilter.Cards && type != AccountType.CREDIT_CARD)) {
                    filter = if (type == AccountType.CREDIT_CARD) AccountFilter.Cards else AccountFilter.Active
                }
                query = ""
                searching = false
            }
            if (account == null) {
                viewModel.add(name, type, amount.currency, amount.amount.toPlainString(), aliases, notes, saved)
            } else {
                viewModel.update(account.copy(
                    name = name, type = type, openingBalance = amount,
                    smsSenders = AccountRouting.normalizeAliases(aliases), notes = notes.trim().ifBlank { null },
                ), saved)
            }
        }
    }
    if (current == null) return
    val account = current.account
    when (panel) {
        AccountPanel.Actions -> AccountActions(current, dismiss, { panel = it }) {
            viewModel.setArchived(account.id, !account.archived)
            dismiss()
        }
        AccountPanel.Reconcile -> {
            val label = stringResource(R.string.settings_accounts_reconcile_default_merchant)
            ReconcileBalanceSheet(current, label, dismiss) { target, note ->
                viewModel.reconcile(account.id, target, note, label)
                dismiss()
            }
        }
        AccountPanel.Delete -> AlertDialog(
            onDismissRequest = dismiss,
            containerColor = theme.colors.surface,
            title = { AtharText(stringResource(R.string.accounts_delete, account.name), style = theme.typography.headline) },
            text = { AtharText(stringResource(R.string.accounts_warning)) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(account.id); dismiss() }) {
                    AtharText(stringResource(R.string.settings_action_delete), color = theme.colors.crimson)
                }
            },
            dismissButton = { TextButton(onClick = dismiss) { AtharText(stringResource(R.string.settings_action_cancel)) } },
        )
        else -> Unit
    }
}

@Composable
private fun BalanceSummary(rows: List<AccountBalance>, cards: Boolean) {
    val theme = AtharTheme
    val totals = remember(rows, cards) {
        if (cards) rows.cardDebtTotals() else rows.currencyTotals()
    }
    Column(Modifier.fillMaxWidth().animateContentSize(tween(180)), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AtharText(stringResource(if (cards) R.string.accounts_card_total else R.string.accounts_net), style = theme.typography.body)
        totals.values.forEach { amount ->
            key(cards, amount.currency) { AtharNumber(amount, landmark = totals.size == 1) }
        }
        if (totals.size > 1) {
            AtharText(stringResource(R.string.settings_accounts_net_worth_mixed), style = theme.typography.caption, color = theme.colors.muted)
        }
    }
}

@Composable
private fun AccountRow(balance: AccountBalance, onClick: () -> Unit) {
    val theme = AtharTheme
    val account = balance.account
    val card = account.type == AccountType.CREDIT_CARD
    val icon = when (account.type) {
        AccountType.CREDIT_CARD -> AtharIcon.Wallet
        AccountType.CASH -> AtharIcon.Coins
        AccountType.INVESTMENT -> AtharIcon.Trends
        else -> AtharIcon.Bank
    }
    val tint = if (card) AtharTint.Plum else AtharTint.Slate
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(38.dp).background(tint.container(theme.colors), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(icon.image, null, tint = tint.content(theme.colors), modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            AtharText(account.name, style = theme.typography.headline, maxLines = 2)
            val status = when {
                !card -> accountTypeLabel(account.type)
                balance.current.isNegative() -> stringResource(R.string.accounts_owed)
                balance.current.isPositive() -> stringResource(R.string.accounts_credit)
                else -> stringResource(R.string.accounts_paid)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AtharText(status, style = theme.typography.caption, color = theme.colors.muted)
                AtharNumber(
                    if (card && balance.current.isNegative()) -balance.current else balance.current,
                    color = if (balance.current.isNegative()) theme.colors.crimson else theme.colors.ink,
                )
            }
        }
        Icon(AtharIcon.ChevronForward.image, null, tint = theme.colors.muted)
    }
}

@Composable
private fun AccountActions(balance: AccountBalance, dismiss: () -> Unit, open: (AccountPanel) -> Unit, archive: () -> Unit) {
    val account = balance.account
    val theme = AtharTheme
    AtharSheet(onDismiss = dismiss, title = account.name) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            AtharText(accountTypeLabel(account.type), color = theme.colors.muted, style = theme.typography.caption)
            AtharNumber(balance.current)
            if (account.smsSenders.isNotEmpty()) {
                AtharText(stringResource(R.string.settings_accounts_sms_routes, account.smsSenders.joinToString(", ")), style = theme.typography.caption)
            }
            account.notes?.let { AtharText(it, style = theme.typography.body) }
            AtharSettingRow(AtharIcon.Refresh, AtharTint.Teal, stringResource(R.string.settings_accounts_reconcile_title), onClick = { open(AccountPanel.Reconcile) })
            AtharSettingRow(AtharIcon.Settings, AtharTint.Slate, stringResource(R.string.settings_accounts_form_edit_title), onClick = { open(AccountPanel.Edit) })
            AtharSettingRow(AtharIcon.Archive, AtharTint.Gold, stringResource(
                if (account.archived) R.string.settings_accounts_action_unarchive else R.string.settings_accounts_action_archive,
            ), onClick = archive)
            if (account.id != MANUAL_ACCOUNT_ID) {
                TextButton(onClick = { open(AccountPanel.Delete) }, modifier = Modifier.fillMaxWidth()) {
                    AtharText(stringResource(R.string.settings_action_delete), color = theme.colors.crimson)
                }
            }
        }
    }
}

@Composable
private fun ReconcileToast(event: ReconcileEvent, onDismiss: () -> Unit) {
    val theme = AtharTheme
    val (text, color) = when (event) {
        is ReconcileEvent.Done -> {
            val delta = Money.ofMinor(event.deltaMinor, event.currency)
            val body = stringResource(
                R.string.settings_accounts_reconcile_done,
                MoneyTextFormat.format(delta.amount, delta.currency, currentUiLocale()),
            )
            body to theme.colors.olive
        }
        is ReconcileEvent.NoChange ->
            stringResource(R.string.settings_accounts_reconcile_nochange) to theme.colors.muted
        is ReconcileEvent.Failed -> event.reason to theme.colors.crimson
    }
    AtharCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss)) {
        AtharText(text = text, style = theme.typography.body, color = color)
    }
}

@Composable
private fun ReconcileBalanceSheet(
    balance: AccountBalance,
    defaultLabel: String,
    dismiss: () -> Unit,
    confirm: (String, String?) -> Unit,
) {
    val theme = AtharTheme
    val card = balance.account.type == AccountType.CREDIT_CARD
    var negative by rememberSaveable { mutableStateOf(balance.current.isNegative() || (card && balance.current.isZero())) }
    var value by rememberSaveable { mutableStateOf(balance.current.amount.abs().toPlainString()) }
    var note by rememberSaveable { mutableStateOf("") }
    val amount = accountAmount(value, balance.account.currency, negative)
    AtharSheet(onDismiss = dismiss, title = stringResource(R.string.settings_accounts_reconcile_title)) {
        Column(Modifier.imePadding().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AtharText(balance.account.name, style = theme.typography.headline)
            AtharText(stringResource(R.string.settings_accounts_reconcile_current), style = theme.typography.caption)
            AtharNumber(balance.current)
            BalanceInput(
                card, value, { value = it }, negative, { negative = it }, amount == null,
                stringResource(if (card) R.string.accounts_card_target else R.string.settings_accounts_reconcile_target_label, balance.account.currency),
            )
            AtharTextField(note, { note = it }, stringResource(R.string.settings_accounts_reconcile_note_hint), Modifier.fillMaxWidth(), singleLine = false)
            AtharText(stringResource(R.string.settings_accounts_reconcile_body, defaultLabel), style = theme.typography.caption)
            AccountButton(stringResource(R.string.settings_accounts_reconcile_confirm), amount != null) {
                if (amount != null) confirm(amount.amount.toPlainString(), note.trim().ifBlank { null })
            }
        }
    }
}

@Composable
private fun AccountEditor(
    account: Account?,
    addingCard: Boolean,
    saving: Boolean,
    dismiss: () -> Unit,
    save: (String, AccountType, Money, String, String) -> Unit,
) {
    val theme = AtharTheme
    val defaultCurrency = LocalDisplayCurrency.current
    var name by rememberSaveable { mutableStateOf(account?.name.orEmpty()) }
    var type by rememberSaveable { mutableStateOf(account?.type ?: if (addingCard) AccountType.CREDIT_CARD else AccountType.CHECKING) }
    var currency by rememberSaveable { mutableStateOf(account?.currency ?: defaultCurrency) }
    var currencyOpen by remember { mutableStateOf(false) }
    var opening by rememberSaveable { mutableStateOf(account?.openingBalance?.amount?.abs()?.toPlainString().orEmpty()) }
    val card = type == AccountType.CREDIT_CARD
    var negative by rememberSaveable { mutableStateOf(account?.openingBalance?.takeUnless { it.isZero() }?.isNegative() ?: card) }
    var senders by rememberSaveable { mutableStateOf(account?.smsSenders?.joinToString(", ").orEmpty()) }
    var notes by rememberSaveable { mutableStateOf(account?.notes.orEmpty()) }
    var details by rememberSaveable { mutableStateOf(senders.isNotEmpty() || notes.isNotBlank()) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val amount = accountAmount(opening.ifBlank { "0" }, currency, negative)
    val title = if (account == null) R.string.settings_accounts_form_add_title else R.string.settings_accounts_form_edit_title
    AtharSheet(onDismiss = dismiss, title = stringResource(title)) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AccountType.entries.forEach { option ->
                    AccountChoice(accountTypeLabel(option), option == type) {
                        if (account == null && option != type && opening.isBlank()) negative = option == AccountType.CREDIT_CARD
                        type = option
                    }
                }
            }
            val missing = submitted && name.isBlank()
            AtharTextField(
                name, { name = it }, stringResource(R.string.settings_accounts_field_name), Modifier.fillMaxWidth(),
                isError = missing, supportingText = if (missing) stringResource(R.string.accounts_required) else null,
            )
            Box {
                AtharSettingRow(
                    icon = AtharIcon.Globe, tint = AtharTint.Teal, title = stringResource(R.string.accounts_currency),
                    value = currency, subtitle = if (account == null) null else stringResource(R.string.accounts_fixed),
                    onClick = if (account == null) ({ currencyOpen = true }) else null,
                )
                val arabic = currentUiLocale().language == "ar"
                DropdownMenu(expanded = currencyOpen, onDismissRequest = { currencyOpen = false }, containerColor = theme.colors.surface) {
                    CurrencyCatalog.supported.forEach { entry ->
                        DropdownMenuItem(
                            text = { AtharText("${entry.code} · ${if (arabic) entry.labelAr else entry.labelEn}") },
                            onClick = { currency = entry.code; currencyOpen = false },
                        )
                    }
                }
            }
            BalanceInput(
                card, opening, { opening = it }, negative, { negative = it }, amount == null,
                stringResource(if (card) R.string.accounts_card_opening else R.string.settings_accounts_field_opening, currency),
            )
            AtharSettingRow(AtharIcon.Message, AtharTint.Olive, stringResource(R.string.accounts_more), onClick = { details = !details })
            AnimatedVisibility(details) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AtharTextField(
                        senders, { senders = it }, stringResource(R.string.settings_accounts_field_sms_senders),
                        Modifier.fillMaxWidth(), singleLine = false,
                        supportingText = stringResource(R.string.settings_accounts_field_sms_senders_help),
                    )
                    AtharTextField(notes, { notes = it }, stringResource(R.string.settings_accounts_field_notes), Modifier.fillMaxWidth(), singleLine = false)
                }
            }
            AccountButton(stringResource(if (account == null) R.string.settings_action_save else R.string.settings_accounts_save_edits), !saving && amount != null) {
                submitted = true
                if (name.isNotBlank() && amount != null) save(name.trim(), type, amount, senders, notes)
            }
        }
    }
}

@Composable
private fun BalanceInput(
    card: Boolean,
    value: String,
    setValue: (String) -> Unit,
    negative: Boolean,
    setNegative: (Boolean) -> Unit,
    invalid: Boolean,
    label: String,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AccountChoice(stringResource(if (card) R.string.accounts_owed else R.string.accounts_negative), negative) { setNegative(true) }
        AccountChoice(stringResource(if (card) R.string.accounts_credit else R.string.accounts_positive), !negative) { setNegative(false) }
    }
    AtharTextField(
        value, setValue, label, Modifier.fillMaxWidth(), placeholder = "0.00", keyboardType = KeyboardType.Decimal,
        isError = invalid,
        supportingText = when {
            invalid -> stringResource(R.string.accounts_invalid)
            card -> stringResource(R.string.accounts_card_help)
            else -> null
        },
    )
}

@Composable
private fun AccountChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    val theme = AtharTheme
    Box(
        Modifier.clip(CircleShape).selectable(selected, role = Role.RadioButton, onClick = onClick).heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(
            label,
            Modifier.background(if (selected) theme.colors.ink else theme.colors.surface3, CircleShape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            style = theme.typography.caption, color = if (selected) theme.colors.parchment else theme.colors.ink,
        )
    }
}

@Composable
private fun AccountButton(label: String, enabled: Boolean = true, action: () -> Unit) {
    val theme = AtharTheme
    Button(
        onClick = action, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = theme.colors.ink, disabledContainerColor = theme.colors.surface3),
    ) {
        AtharText(label, style = theme.typography.headline, color = if (enabled) theme.colors.parchment else theme.colors.muted)
    }
}

@Composable
private fun accountTypeLabel(type: AccountType): String = when (type) {
    AccountType.CHECKING -> stringResource(R.string.settings_account_type_checking)
    AccountType.SAVINGS -> stringResource(R.string.settings_account_type_savings)
    AccountType.CREDIT_CARD -> stringResource(R.string.settings_account_type_credit_card)
    AccountType.CASH -> stringResource(R.string.settings_account_type_cash)
    AccountType.INVESTMENT -> stringResource(R.string.settings_account_type_investment)
    AccountType.OTHER -> stringResource(R.string.settings_account_type_other)
}