package com.athar.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.horizontalScroll
import com.athar.core.designsystem.component.AtharPageHeader
import com.athar.core.designsystem.component.AtharSegment
import com.athar.core.designsystem.component.AtharSegmentedControl
import com.athar.core.designsystem.display.currentUiLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.common.money.Money
import com.athar.core.designsystem.component.AtharCard
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.display.LocalDisplayCurrency
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.domain.model.Account
import com.athar.core.domain.model.Cadence
import com.athar.core.domain.model.Category
import com.athar.core.domain.model.CategoryKind
import com.athar.core.domain.model.MANUAL_ACCOUNT_ID
import com.athar.core.domain.model.RecurringRule
import com.athar.core.domain.model.RecurringSuggestion
import com.athar.core.domain.model.TxType
import java.util.Locale
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun RecurringRulesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecurringRulesViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val rules by viewModel.state.collectAsStateWithLifecycle()
    val materialized by viewModel.lastMaterializeCount.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val categoriesAll by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val lastAccepted by viewModel.lastAccepted.collectAsStateWithLifecycle()
    LaunchedEffect(lastAccepted) {
        if (lastAccepted != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearLastAccepted()
        }
    }
    val currency = LocalDisplayCurrency.current
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var manage by rememberSaveable { mutableStateOf(false) }
    var expandSuggestions by rememberSaveable { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<RecurringRule?>(null) }
    var runNow by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf<RecurringSuggestion?>(null) }
    var editingRouting by remember { mutableStateOf<RecurringRule?>(null) }

    val hasCalendar = rules.any { it.isActive && it.type == TxType.EXPENSE }
    val calendar = hasCalendar && !manage
    val calendarScroll = rememberScrollState()
    val rulesScroll = rememberScrollState()
    val back: () -> Unit = { if (showAdd) showAdd = false else onBack() }
    BackHandler(showAdd, onBack = back)
    Column(modifier.fillMaxSize().background(theme.colors.parchment)) {
        AtharPageHeader(stringResource(if (showAdd) R.string.settings_recurring_form_title else R.string.settings_recurring_overline), onBack = back)
        if (hasCalendar && !showAdd) {
            AtharSegmentedControl(
                segments = listOf(
                    AtharSegment(false, stringResource(R.string.settings_rules_calendar)),
                    AtharSegment(true, stringResource(R.string.settings_rules_manage)),
                ), selected = manage, onSelect = { manage = it },
                modifier = Modifier.padding(horizontal = theme.spacing.m),
            )
        }
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(if (showAdd) rememberScrollState() else if (calendar) calendarScroll else rulesScroll)
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            if (showAdd) {
                AddRuleForm(
                    currency = currency,
                    accounts = accounts,
                    onSave = { displayName, merchant, amount, type, accountId, cadence, dayOfMonth, startDate ->
                        viewModel.add(
                            displayName = displayName,
                            merchant = merchant,
                            amountText = amount,
                            currency = currency,
                            type = type,
                            accountId = accountId,
                            categoryId = null,
                            cadence = cadence,
                            dayOfMonth = dayOfMonth,
                            startDate = startDate,
                        )
                        manage = true
                        showAdd = false
                    },
                )
            } else {
                PrimaryActionButton(stringResource(R.string.settings_recurring_add), onClick = { showAdd = true })
                lastAccepted?.let { merchant ->
                    AtharCard(modifier = Modifier.fillMaxWidth()) {
                        AtharText(
                            text = stringResource(R.string.settings_rule_created, merchant),
                            style = theme.typography.body,
                            color = theme.colors.olive,
                        )
                    }
                }

                if (calendar) {
                    SubscriptionsBoard(rules = rules, onOpenRule = { editingRouting = it })
                } else {
                    if (suggestions.isNotEmpty()) {
                        AtharCard(modifier = Modifier.fillMaxWidth().clickable { expandSuggestions = !expandSuggestions }) {
                            Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                                AtharText(
                                    text = stringResource(R.string.settings_recurring_suggestions_title, suggestions.size),
                                    style = theme.typography.headline,
                                    color = theme.colors.ember,
                                )
                                AtharText(
                                    text = stringResource(if (expandSuggestions) R.string.settings_hide_suggestions else R.string.settings_view_suggestions),
                                    style = theme.typography.body,
                                    color = theme.colors.muted,
                                )
                            }
                        }
                        if (expandSuggestions) suggestions.forEach { s ->
                            SuggestionRow(
                                suggestion = s,
                                onAccept = { confirming = s },
                            )
                        }
                    }

                    if (rules.isEmpty()) {
                        AtharCard {
                            AtharText(
                                text = stringResource(R.string.settings_recurring_empty),
                                style = theme.typography.body,
                                color = theme.colors.muted,
                            )
                        }
                    } else {
                        val (active, paused) = rules.partition { it.isActive }
                        if (active.isNotEmpty()) {
                            val monthlyTotal = active
                                .filter { it.type == TxType.EXPENSE && it.cadence == Cadence.MONTHLY }
                                .fold(Money.zero(currency)) { acc, r ->
                                    if (r.amount.currency == currency) acc + r.amount else acc
                                }
                            SubscriptionsHeader(activeCount = active.size, monthlyTotal = monthlyTotal)
                            AtharText(
                                text = stringResource(R.string.settings_recurring_active_section),
                                style = theme.typography.overline,
                                color = theme.colors.muted,
                            )
                            active.forEach { rule ->
                                RuleRow(
                                    rule = rule,
                                    accounts = accounts,
                                    categories = categoriesAll,
                                    onEditRouting = { editingRouting = rule },
                                    onToggle = { viewModel.toggle(rule.id, !rule.isActive) },
                                    onDelete = { deleting = rule },
                                )
                            }
                        }
                        if (paused.isNotEmpty()) {
                            AtharText(
                                text = stringResource(R.string.settings_recurring_paused_section, paused.size),
                                style = theme.typography.overline,
                                color = theme.colors.muted,
                            )
                            paused.forEach { rule ->
                                RuleRow(
                                    rule = rule,
                                    accounts = accounts,
                                    categories = categoriesAll,
                                    onEditRouting = { editingRouting = rule },
                                    onToggle = { viewModel.toggle(rule.id, !rule.isActive) },
                                    onDelete = { deleting = rule },
                                )
                            }
                        }
                    }
                }
                if (rules.any { it.isActive }) {
                    AtharCard {
                        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                            AtharText(text = stringResource(R.string.settings_recurring_how_title), style = theme.typography.headline)
                            AtharText(
                                text = stringResource(R.string.settings_recurring_how_body),
                                style = theme.typography.body,
                                color = theme.colors.muted,
                            )
                            materialized?.let { count ->
                                AtharText(
                                    text = stringResource(R.string.settings_recurring_materialized, count),
                                    style = theme.typography.caption,
                                    color = theme.colors.olive,
                                )
                            }
                            PrimaryActionButton(
                                text = stringResource(R.string.settings_recurring_run_now),
                                onClick = { runNow = true },
                            )
                        }
                    }

                }
            }
        }
        deleting?.let { rule ->
            TaskConfirmation(stringResource(R.string.settings_rule_delete, rule.displayName),
                stringResource(R.string.settings_rule_delete_body), stringResource(R.string.settings_action_delete),
                onDismiss = { deleting = null }) {
                deleting = null
                viewModel.delete(rule.id)
            }
        }
        if (runNow) {
            TaskConfirmation(stringResource(R.string.settings_recurring_run_now),
                stringResource(R.string.settings_recurring_how_body), stringResource(R.string.settings_recurring_run_now),
                onDismiss = { runNow = false }) {
                runNow = false
                viewModel.materializeNow()
            }
        }
        confirming?.let { suggestion ->
            val notesText = stringResource(R.string.settings_recurring_auto_detected_notes, suggestion.occurrenceCount)
            ConfirmSuggestionSheet(
                suggestion = suggestion,
                categories = categoriesAll,
                accounts = accounts,
                onDismiss = { confirming = null },
                onConfirm = { cadence, dayOfMonth, dayOfWeek, monthOfYear, accountId, categoryId ->
                    viewModel.acceptSuggestion(
                        suggestion = suggestion,
                        notes = notesText,
                        cadence = cadence,
                        dayOfMonth = dayOfMonth,
                        dayOfWeek = dayOfWeek,
                        monthOfYear = monthOfYear,
                        accountId = accountId,
                        categoryId = categoryId,
                    )
                    confirming = null
                },
            )
        }

        editingRouting?.let { rule ->
            EditRuleRoutingSheet(
                rule = rule,
                accounts = accounts,
                categories = categoriesAll,
                onDismiss = { editingRouting = null },
                onSave = { accountId, categoryId ->
                    viewModel.updateRouting(rule.id, accountId, categoryId)
                    editingRouting = null
                },
            )
        }
    }
}

@Composable
private fun AddRuleForm(
    currency: String,
    accounts: List<Account>,
    onSave: (displayName: String, merchant: String, amount: String, type: TxType, accountId: String, cadence: Cadence, dayOfMonth: Int?, startDate: kotlinx.datetime.LocalDate) -> Unit,
) {
    val theme = AtharTheme
    var displayName by rememberSaveable { mutableStateOf("") }
    var merchant by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(TxType.EXPENSE) }
    val defaultAccountId = remember(accounts) { defaultRecurringAccountId(accounts, MANUAL_ACCOUNT_ID) }
    var selectedAccountId by rememberSaveable(defaultAccountId) { mutableStateOf(defaultAccountId) }
    var cadence by rememberSaveable { mutableStateOf(Cadence.MONTHLY) }
    var dayOfMonth by rememberSaveable { mutableStateOf("") }
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }

    var attempted by rememberSaveable { mutableStateOf(false) }
    val valid = (displayName.isNotBlank() || merchant.isNotBlank()) && recurringAmount(amount, currency) != null &&
        (cadence == Cadence.WEEKLY || dayOfMonth.isBlank() || dayOfMonth.toIntOrNull() in 1..31)
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            AtharTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = stringResource(R.string.settings_recurring_field_name),
                modifier = Modifier.fillMaxWidth(),
            )
            AtharTextField(
                value = merchant,
                onValueChange = { merchant = it },
                label = stringResource(R.string.settings_recurring_field_merchant),
                modifier = Modifier.fillMaxWidth(),
            )
            AtharTextField(
                value = amount,
                onValueChange = { amount = it },
                label = stringResource(R.string.settings_recurring_field_amount, currency),
                modifier = Modifier.fillMaxWidth(),
                keyboardType = KeyboardType.Decimal,
            )
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                Chip(label = stringResource(R.string.settings_recurring_type_expense), selected = type == TxType.EXPENSE, accent = theme.colors.ember,
                    onClick = { type = TxType.EXPENSE })
                Chip(label = stringResource(R.string.settings_recurring_type_income), selected = type == TxType.INCOME, accent = theme.colors.olive,
                    onClick = { type = TxType.INCOME })
            }
            RecurringAccountPicker(
                accounts = accounts,
                selectedAccountId = selectedAccountId,
                onSelectAccount = { selectedAccountId = it },
            )
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                Chip(label = stringResource(R.string.settings_recurring_cadence_monthly), selected = cadence == Cadence.MONTHLY, accent = theme.colors.ember,
                    onClick = { cadence = Cadence.MONTHLY })
                Chip(label = stringResource(R.string.settings_recurring_cadence_weekly), selected = cadence == Cadence.WEEKLY, accent = theme.colors.ember,
                    onClick = { cadence = Cadence.WEEKLY })
                Chip(label = stringResource(R.string.settings_recurring_cadence_quarterly), selected = cadence == Cadence.QUARTERLY, accent = theme.colors.ember,
                    onClick = { cadence = Cadence.QUARTERLY })
                Chip(label = stringResource(R.string.settings_recurring_cadence_yearly), selected = cadence == Cadence.YEARLY, accent = theme.colors.ember,
                    onClick = { cadence = Cadence.YEARLY })
            }
            if (cadence != Cadence.WEEKLY) {
                AtharTextField(
                    value = dayOfMonth,
                    onValueChange = { dayOfMonth = it.filter { c -> c.isDigit() }.take(2) },
                    label = stringResource(R.string.settings_rule_day),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number,
                )
            }
            if (attempted && !valid) {
                AtharText(stringResource(R.string.settings_rule_invalid), color = theme.colors.crimson)
            }
            PrimaryActionButton(
                text = stringResource(R.string.settings_recurring_save),
                onClick = {
                    attempted = true
                    if (!valid) return@PrimaryActionButton
                    val dom = if (cadence == Cadence.WEEKLY) null else dayOfMonth.toIntOrNull() ?: today.dayOfMonth
                    val startDate = if (cadence != Cadence.WEEKLY && dom != null) {
                        val jt = java.time.LocalDate.of(today.year, today.monthNumber, 1)
                            .let { firstOfMonth ->
                                val safeDom = dom.coerceIn(1, firstOfMonth.lengthOfMonth())
                                firstOfMonth.withDayOfMonth(safeDom)
                            }
                        kotlinx.datetime.LocalDate(jt.year, jt.monthValue, jt.dayOfMonth)
                    } else {
                        today
                    }
                    onSave(displayName, merchant, amount, type, selectedAccountId, cadence, dom, startDate)
                },
            )
        }
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, accent: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(theme.spacing.s))
            .background(if (selected) accent else theme.colors.divider)
            .clickable(onClick = onClick)
            .padding(horizontal = theme.spacing.m, vertical = theme.spacing.s),
    ) {
        AtharText(
            text = label,
            style = theme.typography.caption,
            color = if (selected) theme.colors.parchment else theme.colors.ink,
        )
    }
}

@Composable
private fun RuleRow(
    rule: RecurringRule,
    accounts: List<Account>,
    categories: List<Category>,
    onEditRouting: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val theme = AtharTheme
    val accountLabel = accountDisplayName(rule.accountId, accounts)
    val categoryLabel = recurringCategoryDisplayName(rule.categoryId, categories)
    AtharCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = theme.spacing.s)) {
                    AtharText(text = rule.displayName, style = theme.typography.headline)
                    AtharText(
                        text = "${cadenceLabel(rule.cadence)} · ${rule.merchant}",
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                    AtharText(
                        text = stringResource(R.string.settings_recurring_row_account_category, accountLabel, categoryLabel),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                    AtharText(
                        text = stringResource(R.string.settings_recurring_row_next, rule.nextRunDate.toString()),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                }
                AtharNumber(
                    money = rule.amount,
                    color = if (rule.type == TxType.INCOME) theme.colors.olive else theme.colors.ember,
                )
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(theme.spacing.s))
                        .background(if (rule.isActive) theme.colors.olive else theme.colors.divider)
                        .clickable(onClick = onToggle)
                        .padding(horizontal = theme.spacing.m, vertical = 14.dp),
                ) {
                    AtharText(
                        text = if (rule.isActive) {
                            stringResource(R.string.settings_rule_pause)
                        } else {
                            stringResource(R.string.settings_rule_resume)
                        },
                        style = theme.typography.caption,
                        color = if (rule.isActive) theme.colors.parchment else theme.colors.ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(theme.spacing.s))
                        .background(theme.colors.divider)
                        .clickable(onClick = onEditRouting)
                        .padding(horizontal = theme.spacing.m, vertical = 14.dp),
                ) {
                    AtharText(
                        text = stringResource(R.string.settings_recurring_row_edit_routing),
                        style = theme.typography.caption,
                        color = theme.colors.ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(theme.spacing.s))
                        .background(theme.colors.divider)
                        .clickable(onClick = onDelete)
                        .padding(horizontal = theme.spacing.m, vertical = 14.dp),
                ) {
                    AtharText(text = stringResource(R.string.settings_action_delete), style = theme.typography.caption, color = theme.colors.crimson)
                }
            }
        }
    }
}

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
private fun EditRuleRoutingSheet(
    rule: RecurringRule,
    accounts: List<Account>,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit,
) {
    val theme = AtharTheme
    val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultAccountId = remember(rule, accounts) { defaultRecurringAccountId(accounts, rule.accountId) }
    var selectedAccountId by remember(rule.id, defaultAccountId) { mutableStateOf(defaultAccountId) }
    val expectedKind = if (rule.type == TxType.INCOME) {
        CategoryKind.INCOME
    } else {
        CategoryKind.EXPENSE
    }
    val pickable = categories.filter { it.kind == expectedKind && !it.archived }
    val defaultCategoryId = rule.categoryId
        ?.takeIf { id -> pickable.any { it.id == id } }
    var selectedCategoryId by remember(rule.id, defaultCategoryId) { mutableStateOf(defaultCategoryId) }
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            AtharText(
                text = stringResource(R.string.settings_recurring_route_title),
                style = theme.typography.headline,
            )
            Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
                AtharText(text = rule.displayName, style = theme.typography.title)
                AtharText(
                    text = "${cadenceLabel(rule.cadence)} · ${rule.merchant}",
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
                AtharNumber(
                    money = rule.amount,
                    color = if (rule.type == TxType.INCOME) theme.colors.olive else theme.colors.ember,
                )
            }

            RecurringAccountPicker(
                accounts = accounts,
                selectedAccountId = selectedAccountId,
                onSelectAccount = { selectedAccountId = it },
            )

            AtharText(
                text = stringResource(R.string.settings_recurring_confirm_category),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            NoCategoryChoice(
                selected = selectedCategoryId == null,
                onClick = { selectedCategoryId = null },
            )
            com.athar.core.designsystem.component.AtharCategoryPicker(
                items = pickable.map {
                    com.athar.core.designsystem.component.AtharPickerItem(key = it.id, labelEn = it.name, labelAr = it.nameAr)
                },
                selectedKey = selectedCategoryId,
                onSelect = { selectedCategoryId = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 240.dp),
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(theme.spacing.s))
                        .background(theme.colors.divider)
                        .clickable(onClick = onDismiss)
                        .padding(theme.spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    AtharText(
                        text = stringResource(R.string.settings_action_cancel),
                        style = theme.typography.headline,
                        color = theme.colors.ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .clip(RoundedCornerShape(theme.spacing.s))
                        .background(theme.colors.ember)
                        .clickable { onSave(selectedAccountId, selectedCategoryId) }
                        .padding(theme.spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    AtharText(
                        text = stringResource(R.string.settings_recurring_route_save),
                        style = theme.typography.headline,
                        color = theme.colors.parchment,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoCategoryChoice(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(theme.spacing.s))
            .background(if (selected) theme.colors.olive else theme.colors.divider)
            .clickable(onClick = onClick)
            .padding(theme.spacing.s),
    ) {
        AtharText(
            text = stringResource(R.string.settings_recurring_route_uncategorized),
            style = theme.typography.body,
            color = if (selected) theme.colors.parchment else theme.colors.ink,
        )
    }
}

@Composable
private fun SuggestionRow(
    suggestion: RecurringSuggestion,
    onAccept: () -> Unit,
) {
    val theme = AtharTheme
    AtharCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.padding(end = theme.spacing.s)) {
                    AtharText(text = suggestion.merchant, style = theme.typography.headline)
                    AtharText(
                        text = stringResource(
                            R.string.settings_recurring_suggestion_counts,
                            suggestion.occurrenceCount,
                            suggestion.typicalDayOfMonth.toString(),
                        ),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                    AtharText(
                        text = stringResource(R.string.settings_recurring_suggestion_last, suggestion.lastSeen.toString()),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                }
                AtharNumber(
                    money = suggestion.amount,
                    color = if (suggestion.type == TxType.INCOME) theme.colors.olive else theme.colors.ember,
                )
            }
            PrimaryActionButton(
                text = stringResource(R.string.settings_recurring_create_rule),
                onClick = onAccept,
            )
        }
    }
}

@Composable
private fun cadenceLabel(c: Cadence): String = when (c) {
    Cadence.MONTHLY -> stringResource(R.string.settings_recurring_cadence_monthly)
    Cadence.WEEKLY -> stringResource(R.string.settings_recurring_cadence_weekly)
    Cadence.QUARTERLY -> stringResource(R.string.settings_recurring_cadence_quarterly)
    Cadence.YEARLY -> stringResource(R.string.settings_recurring_cadence_yearly)
}

@Composable
private fun PrimaryActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AtharTheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(theme.shapes.pill)
            .background(theme.colors.ink)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(theme.spacing.m),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(text = text, style = theme.typography.headline, color = theme.colors.parchment)
    }
}

@Composable
private fun SubscriptionsHeader(activeCount: Int, monthlyTotal: Money) {
    val theme = AtharTheme
    AtharCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
            AtharText(
                text = stringResource(R.string.settings_recurring_active_count, activeCount),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                AtharText(
                    text = stringResource(R.string.settings_recurring_monthly_total_label),
                    style = theme.typography.body,
                    color = theme.colors.muted,
                )
                AtharNumber(money = monthlyTotal, color = theme.colors.ember)
            }
        }
    }
}

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
private fun ConfirmSuggestionSheet(
    suggestion: RecurringSuggestion,
    categories: List<com.athar.core.domain.model.Category>,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onConfirm: (Cadence, Int?, Int?, Int?, String, String?) -> Unit,
) {
    val theme = AtharTheme
    val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var cadence by remember { mutableStateOf(suggestion.cadence) }
    var dayOfMonth by remember { mutableStateOf(suggestion.typicalDayOfMonth.toString()) }
    val expectedKind = if (suggestion.type == TxType.INCOME) {
        com.athar.core.domain.model.CategoryKind.INCOME
    } else {
        com.athar.core.domain.model.CategoryKind.EXPENSE
    }
    val pickable = categories.filter { it.kind == expectedKind && !it.archived }
    val defaultCategoryId = suggestion.suggestedCategoryId
        ?.takeIf { id -> pickable.any { it.id == id } }
    var selectedCategoryId by remember(suggestion, defaultCategoryId) { mutableStateOf(defaultCategoryId) }
    val defaultAccountId = remember(suggestion, accounts) {
        defaultRecurringAccountId(accounts, suggestion.suggestedAccountId)
    }
    var selectedAccountId by remember(defaultAccountId) { mutableStateOf(defaultAccountId) }
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            AtharText(
                text = stringResource(R.string.settings_recurring_confirm_title),
                style = theme.typography.headline,
            )
            Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
                AtharText(text = suggestion.merchant, style = theme.typography.title)
                AtharText(
                    text = stringResource(
                        R.string.settings_recurring_suggestion_counts,
                        suggestion.occurrenceCount,
                        suggestion.typicalDayOfMonth.toString(),
                    ),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
                AtharNumber(
                    money = suggestion.amount,
                    color = if (suggestion.type == TxType.INCOME) theme.colors.olive else theme.colors.ember,
                )
            }

            AtharText(
                text = stringResource(R.string.settings_recurring_confirm_cadence),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                Cadence.entries.forEach { c ->
                    CadenceChip(
                        text = cadenceLabel(c),
                        selected = c == cadence,
                        onClick = { cadence = c },
                    )
                }
            }

            if (cadence != Cadence.WEEKLY) {
                AtharTextField(
                    value = dayOfMonth,
                    onValueChange = { dayOfMonth = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = stringResource(R.string.settings_recurring_field_day_of_month),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number,
                )
            }

            RecurringAccountPicker(
                accounts = accounts,
                selectedAccountId = selectedAccountId,
                onSelectAccount = { selectedAccountId = it },
            )

            AtharText(
                text = stringResource(R.string.settings_recurring_confirm_category),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            com.athar.core.designsystem.component.AtharCategoryPicker(
                items = pickable.map {
                    com.athar.core.designsystem.component.AtharPickerItem(key = it.id, labelEn = it.name, labelAr = it.nameAr)
                },
                selectedKey = selectedCategoryId,
                onSelect = { selectedCategoryId = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 240.dp),
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(theme.spacing.s))
                        .background(theme.colors.divider)
                        .clickable(onClick = onDismiss)
                        .padding(theme.spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    AtharText(
                        text = stringResource(R.string.settings_action_cancel),
                        style = theme.typography.headline,
                        color = theme.colors.ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .clip(RoundedCornerShape(theme.spacing.s))
                        .background(theme.colors.ember)
                        .clickable {
                            val dom = dayOfMonth.toIntOrNull()?.coerceIn(1, 31)
                            val dow = if (cadence == Cadence.WEEKLY) suggestion.dayOfWeek else null
                            val moy = if (cadence == Cadence.YEARLY) suggestion.monthOfYear else null
                            onConfirm(cadence, dom, dow, moy, selectedAccountId, selectedCategoryId)
                        }
                        .padding(theme.spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    AtharText(
                        text = stringResource(R.string.settings_recurring_confirm_create),
                        style = theme.typography.headline,
                        color = theme.colors.parchment,
                    )
                }
            }
        }
    }
}

private fun defaultRecurringAccountId(accounts: List<Account>, preferredAccountId: String?): String =
    preferredAccountId
        ?.takeIf { preferred -> accounts.any { it.id == preferred } }
        ?: accounts.firstOrNull { it.id == MANUAL_ACCOUNT_ID }?.id
        ?: accounts.firstOrNull()?.id
        ?: MANUAL_ACCOUNT_ID

@Composable
private fun accountDisplayName(accountId: String, accounts: List<Account>): String =
    accounts.firstOrNull { it.id == accountId }?.name
        ?: if (accountId == MANUAL_ACCOUNT_ID) {
            stringResource(R.string.settings_recurring_row_manual_account)
        } else {
            stringResource(R.string.settings_recurring_row_unknown_account, accountId)
        }

@Composable
private fun recurringCategoryDisplayName(categoryId: String?, categories: List<Category>): String {
    if (categoryId.isNullOrBlank()) {
        return stringResource(R.string.settings_recurring_route_uncategorized)
    }
    val category = categories.firstOrNull { it.id == categoryId }
        ?: return stringResource(R.string.settings_recurring_row_unknown_category, categoryId)
    val isArabic = currentUiLocale().language.equals("ar", ignoreCase = true)
    return if (isArabic) {
        category.nameAr.ifBlank { category.name }
    } else {
        category.name.ifBlank { category.nameAr }
    }
}

@Composable
private fun RecurringAccountPicker(
    accounts: List<Account>,
    selectedAccountId: String,
    onSelectAccount: (String) -> Unit,
) {
    if (accounts.size <= 1) return
    val theme = AtharTheme
    Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
        AtharText(
            text = stringResource(R.string.settings_recurring_field_account),
            style = theme.typography.caption,
            color = theme.colors.muted,
        )
        accounts.forEach { account ->
            RecurringAccountChoice(
                account = account,
                selected = selectedAccountId == account.id,
                onClick = { onSelectAccount(account.id) },
            )
        }
    }
}

@Composable
private fun RecurringAccountChoice(
    account: Account,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(theme.spacing.s))
            .background(if (selected) theme.colors.olive else theme.colors.divider)
            .clickable(onClick = onClick)
            .padding(theme.spacing.s),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
            AtharText(
                text = account.name,
                style = theme.typography.body,
                color = if (selected) theme.colors.parchment else theme.colors.ink,
            )
            AtharText(
                text = account.currency,
                style = theme.typography.caption,
                color = if (selected) theme.colors.parchment else theme.colors.muted,
            )
        }
    }
}

@Composable
private fun CadenceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(theme.spacing.s))
            .background(if (selected) theme.colors.ember else theme.colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = theme.spacing.m, vertical = theme.spacing.s),
    ) {
        AtharText(
            text = text,
            style = theme.typography.body,
            color = if (selected) theme.colors.parchment else theme.colors.ink,
        )
    }
}