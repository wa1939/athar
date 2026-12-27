package com.athar.feature.plan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.designsystem.component.AtharCard
import com.athar.core.designsystem.component.AtharEmptyState
import com.athar.core.designsystem.component.AtharGroupCard
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharNumber
import com.athar.core.designsystem.component.AtharSettingRow
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.display.AtharNumerals
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.designsystem.theme.MinTouchTarget
import com.athar.core.domain.model.RecurringSuggestion
import com.athar.core.domain.model.TxType
import com.athar.feature.plan.bills.ManualRuleEditorSheet
import java.time.temporal.ChronoUnit
import kotlinx.datetime.LocalDate

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BillsContent(viewModel: BillsViewModel = hiltViewModel(), onOpenDebtScenario: (() -> Unit)? = null,
    onOpenCashScenario: (() -> Unit)? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = AtharTheme
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationsGranted by remember { mutableStateOf(hasPostNotificationsPermission(context)) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        notificationsGranted = granted
        viewModel.onEvent(BillsEvent.SetRemindersEnabled(granted))
    }
    var selectedDay by remember(state.calendarDays) { mutableStateOf<LocalDate?>(null) }
    val bills = state.items.billsForDate(selectedDay)
    var detailItem by remember { mutableStateOf<BillItem?>(null) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsGranted = hasPostNotificationsPermission(context)
                viewModel.onEvent(BillsEvent.RefreshDate)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BillsSummaryCard(state)
        // Explicit manual-commitment entry point — always reachable from the Bills list.
        ReminderButton(
            text = stringResource(R.string.plan_bills033_add_commitment),
            onClick = { viewModel.onEvent(BillsEvent.OpenManualRuleEditor) },
            primary = true,
        )
        BillsCalendarStrip(state.calendarDays, selectedDay) { day ->
            selectedDay = day.takeUnless { it == selectedDay }
        }
        if (selectedDay != null) ReminderButton(stringResource(R.string.plan_overview_bill_clear),
            onClick = { selectedDay = null }, primary = false)
        // Honest bounded-view disclosure: the list covers a window around today. This
        // never claims anything about payment — older occurrences simply aren't listed.
        if (state.coverage?.uiHistoryTruncated == true) {
            AtharText(
                text = stringResource(R.string.plan_bills_coverage_bounded),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
        }
        if (selectedDay == null && state.suggestedCommitments.isNotEmpty()) {
            SuggestedCommitmentsCard(
                commitments = state.suggestedCommitments,
                onCreateRule = { viewModel.onEvent(BillsEvent.CreateRuleFromSuggestion(it)) },
            )
        }
        if (state.items.isEmpty() && !state.isLoading) {
            AtharEmptyState(
                text = stringResource(R.string.plan_bills_empty_text),
                subtle = stringResource(R.string.plan_bills_empty_subtle),
            )
        } else {
            val matches = PlanSearch(bills, R.string.plan_tab_bills) { "${it.title} ${it.detail} ${it.dueDate}" }
            if (!state.isLoading && matches.isNotEmpty()) {
                AtharText(stringResource(R.string.plan_bills_summary_subtitle, matches.size.toString(),
                    (selectedDay ?: state.horizonEnd)?.toString().orEmpty()),
                    style = theme.typography.caption, color = theme.colors.muted)
            }
            if (matches.isNotEmpty()) AtharGroupCard(rowCount = matches.size) { i ->
                BillRow(item = matches[i], today = state.today, onOpenDetail = { detailItem = it })
            }
        }
        val actions = listOfNotNull(onOpenDebtScenario, onOpenCashScenario)
        if (actions.isNotEmpty()) AtharGroupCard(actions.size) { i ->
            val debt = i == 0 && onOpenDebtScenario != null
            AtharSettingRow(if (debt) AtharIcon.Bank else AtharIcon.Trends,
                if (debt) AtharTint.Slate else AtharTint.Teal,
                stringResource(if (debt) R.string.debt_scenario_entry else R.string.cash_scenario_entry),
                onClick = actions[i])
        }
        BillReminderCard(
            enabled = state.remindersEnabled,
            notificationsGranted = notificationsGranted,
            onEnable = {
                if (hasPostNotificationsPermission(context)) {
                    notificationsGranted = true
                    viewModel.onEvent(BillsEvent.SetRemindersEnabled(true))
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onDisable = { viewModel.onEvent(BillsEvent.SetRemindersEnabled(false)) },
        )
    }

    detailItem?.let { item ->
        BillDetailSheet(
            item = item,
            today = state.today,
            onDismiss = { detailItem = null },
            onPause = {
                viewModel.onEvent(BillsEvent.SetRuleActive(item.ruleId, active = false))
                detailItem = null
            },
            onDelete = {
                viewModel.onEvent(BillsEvent.CancelRule(item.ruleId))
                detailItem = null
            },
        )
    }

    state.manualRuleEditor?.let { editor ->
        ManualRuleEditorSheet(
            editor = editor,
            onUpdateDraft = { viewModel.onEvent(BillsEvent.UpdateManualRuleDraft(it)) },
            onSubmit = { viewModel.onEvent(BillsEvent.SubmitManualRule) },
            onDismiss = { viewModel.onEvent(BillsEvent.DismissManualRuleEditor) },
        )
    }
}

@Composable
private fun BillReminderCard(
    enabled: Boolean,
    notificationsGranted: Boolean,
    onEnable: () -> Unit,
    onDisable: () -> Unit,
) {
    val theme = AtharTheme
    val active = enabled && notificationsGranted
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            AtharText(
                text = stringResource(
                    when {
                        active -> R.string.plan_bills_reminders_on_title
                        enabled && !notificationsGranted -> R.string.plan_bills_reminders_permission_title
                        else -> R.string.plan_bills_reminders_title
                    },
                ),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            AtharText(
                text = stringResource(
                    when {
                        active -> R.string.plan_bills035_reminders_body
                        enabled && !notificationsGranted -> R.string.plan_bills_reminders_permission_body
                        else -> R.string.plan_bills035_reminders_body
                    },
                ),
                style = theme.typography.body,
                color = theme.colors.ink,
            )
            ReminderButton(
                text = stringResource(
                    if (active) R.string.plan_bills_reminders_disable else R.string.plan_bills_reminders_enable,
                ),
                onClick = if (active) onDisable else onEnable,
                primary = !active,
            )
        }
    }
}

@Composable
private fun ReminderButton(
    text: String,
    onClick: () -> Unit,
    primary: Boolean,
) {
    val theme = AtharTheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchTarget)
            .clip(theme.shapes.pill)
            .background(if (primary) theme.colors.ink else theme.colors.surface3)
            .clickable(onClick = onClick)
            .padding(theme.spacing.m),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(
            text = text,
            style = theme.typography.body,
            color = if (primary) theme.colors.parchment else theme.colors.ink,
        )
    }
}

@Composable
private fun BillsSummaryCard(state: BillsState) {
    val theme = AtharTheme
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            AtharText(
                text = stringResource(R.string.plan_bills035_summary_30_days),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            // One row per currency — amounts are never merged across currencies.
            state.outgoingNext30ByCurrency.forEachIndexed { i, currencyTotal ->
                AtharNumber(money = currencyTotal.total, landmark = i == 0)
            }
            if (state.outgoingNext30ByCurrency.isEmpty()) {
                AtharText(stringResource(if (state.isLoading) R.string.plan_section_loading else R.string.plan_no_outgoing),
                    style = theme.typography.headline)
            }

        }
    }
}

@Composable
private fun SuggestedCommitmentsCard(
    commitments: List<SuggestedCommitment>,
    onCreateRule: (RecurringSuggestion) -> Unit,
) {
    val theme = AtharTheme
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            AtharText(
                text = stringResource(R.string.plan_bills_suggestions_title),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            AtharText(
                text = stringResource(R.string.plan_bills_suggestions_subtitle),
                style = theme.typography.body,
                color = theme.colors.ink,
            )
            commitments.forEach { commitment ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(theme.spacing.m),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(theme.spacing.xs),
                    ) {
                        AtharText(
                            text = commitment.merchant,
                            style = theme.typography.headline,
                            color = theme.colors.ink,
                        )
                        AtharText(
                            text = cadenceLabel(commitment.cadence),
                            style = theme.typography.caption,
                            color = theme.colors.muted,
                        )
                    }
                    AtharNumber(
                        money = commitment.amount,
                        color = theme.colors.muted,
                    )
                }
                ReminderButton(
                    text = stringResource(R.string.plan_bills_suggestions_create),
                    onClick = { onCreateRule(commitment.source) },
                    primary = false,
                )
            }
        }
    }
}

@Composable
private fun BillsCalendarStrip(days: List<BillCalendarDay>, selected: LocalDate?, onPick: (LocalDate) -> Unit) {
    if (days.isEmpty()) return
    val theme = AtharTheme
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(
            items = days,
            key = { it.date.toString() },
        ) { day ->
            CalendarDayChip(day, day.date == selected) { onPick(day.date) }
        }
    }
}

@Composable
private fun CalendarDayChip(day: BillCalendarDay, selected: Boolean, onPick: () -> Unit) {
    val theme = AtharTheme
    val hasBills = day.count > 0
    Column(
        modifier = Modifier
            .width(52.dp)
            .heightIn(min = MinTouchTarget)
            .clip(theme.shapes.tile)
            .background(when {
                selected -> theme.colors.ink
                hasBills -> theme.colors.surface
                else -> theme.colors.surface3
            })
            .then(if (hasBills) Modifier.selectable(selected, role = Role.Button, onClick = onPick) else Modifier)
            .padding(vertical = theme.spacing.s),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        // WM081: calendar digits follow the UI locale (Arabic-Indic in Arabic).
        AtharText(
            text = AtharNumerals.localize(day.date.dayOfMonth.toString(), currentUiLocale()),
            style = theme.typography.body,
            color = if (selected) theme.colors.parchment else theme.colors.ink,
        )
        AtharText(
            text = java.time.Month.of(day.date.monthNumber).getDisplayName(java.time.format.TextStyle.SHORT, currentUiLocale()),
            style = theme.typography.caption,
            color = if (selected) theme.colors.parchment else theme.colors.ink,
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (hasBills) theme.colors.ember else theme.colors.divider),
        )
    }
}

@Composable
private fun BillRow(item: BillItem, today: LocalDate?, onOpenDetail: (BillItem) -> Unit) {
    val theme = AtharTheme
    Box(Modifier.fillMaxWidth().clickable { onOpenDetail(item) }.padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            DateBadge(item = item, today = today)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                AtharText(
                    text = item.title.ifBlank { stringResource(R.string.plan_bills_unknown_title) },
                    style = theme.typography.headline,
                    color = theme.colors.ink,
                )
                AtharText(
                    text = itemSubtitle(item),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
            }
            AtharNumber(
                money = item.amount,
                color = if (item.type == TxType.INCOME) theme.colors.olive else theme.colors.goldInk,
            )
        }
    }
}

/**
 * One-tap detail for an expected occurrence: status truth, and for paid items the
 * real matching evidence (charge date and transaction id) — a genuine trace source
 * two taps deep from the Bills list. Offers pause (reversible) and a confirmed
 * permanent cancel of the underlying rule.
 */
@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
private fun BillDetailSheet(
    item: BillItem,
    today: LocalDate?,
    onDismiss: () -> Unit,
    onPause: () -> Unit,
    onDelete: () -> Unit,
) {
    val theme = AtharTheme
    val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmDelete by remember(item.id) { mutableStateOf(false) }
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = theme.shapes.sheet,
        sheetState = sheetState,
        containerColor = theme.colors.parchment,
        contentColor = theme.colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(theme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
                AtharText(
                    text = item.title.ifBlank { stringResource(R.string.plan_bills_unknown_title) },
                    style = theme.typography.title,
                )
                item.detail.takeIf { it.isNotBlank() }?.let {
                    AtharText(text = it, style = theme.typography.caption, color = theme.colors.muted)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                    AtharNumber(
                        money = item.amount,
                        color = if (item.type == TxType.INCOME) theme.colors.olive else theme.colors.goldInk,
                    )
                    item.cadence?.let {
                        AtharText(text = cadenceLabel(it), style = theme.typography.caption, color = theme.colors.muted)
                    }
                }
                AtharText(
                    text = stringResource(R.string.plan_bills_detail_due, item.dueDate.toString()),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
                AtharText(
                    text = statusLabel(item, today),
                    style = theme.typography.body,
                    color = when (item.status) {
                        BillStatus.PAID -> theme.colors.olive
                        BillStatus.UNCONFIRMED -> theme.colors.goldInk
                        BillStatus.DUE_TODAY -> theme.colors.goldInk
                        BillStatus.UPCOMING -> theme.colors.muted
                    },
                )
            }

            // Real evidence trace: the exact confirmed charge that settled this
            // occurrence — the matcher's own bound transaction record (date, amount,
            // currency, account, merchant). Never a synthesized or capped row.
            val evidence = item.evidence
            if (item.status == BillStatus.PAID && evidence != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(theme.shapes.tile)
                        .background(theme.colors.surface)
                        .padding(theme.spacing.s),
                    verticalArrangement = Arrangement.spacedBy(theme.spacing.xs),
                ) {
                    AtharText(
                        text = stringResource(R.string.plan_bills_detail_evidence_title),
                        style = theme.typography.caption,
                        color = theme.colors.olive,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
                    ) {
                        AtharText(
                            text = stringResource(R.string.plan_bills033_evidence_charged),
                            style = theme.typography.caption,
                            color = theme.colors.muted,
                        )
                        AtharNumber(money = evidence.amount, color = theme.colors.ink)
                    }
                    AtharText(
                        text = stringResource(R.string.plan_bills_detail_evidence_date, evidence.date.toString()),
                        style = theme.typography.body,
                        color = theme.colors.ink,
                    )
                    AtharText(
                        text = stringResource(R.string.plan_bills033_evidence_account, evidence.accountId),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                    AtharText(
                        text = stringResource(R.string.plan_bills033_evidence_merchant, evidence.merchant),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                    AtharText(
                        text = stringResource(R.string.plan_bills_detail_evidence_ref, evidence.transactionId),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                }
            } else {
                AtharText(
                    text = stringResource(R.string.plan_bills_detail_evidence_missing),
                    style = theme.typography.caption,
                    color = theme.colors.muted,
                )
            }

            ReminderButton(
                text = stringResource(R.string.plan_bills_detail_pause),
                onClick = onPause,
                primary = false,
            )
            ReminderButton(
                text = stringResource(
                    if (confirmDelete) {
                        R.string.plan_bills_detail_confirm_delete
                    } else {
                        R.string.plan_bills_detail_delete
                    },
                ),
                onClick = {
                    if (confirmDelete) {
                        onDelete()
                    } else {
                        confirmDelete = true
                    }
                },
                primary = false,
            )
        }
    }
}

@Composable
private fun DateBadge(item: BillItem, today: LocalDate?) {
    val theme = AtharTheme
    Column(
        modifier = Modifier
            .width(58.dp)
            .heightIn(min = MinTouchTarget)
            .clip(theme.shapes.tile)
            .background(theme.colors.divider),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AtharText(
            text = AtharNumerals.localize(item.dueDate.dayOfMonth.toString(), currentUiLocale()),
            style = theme.typography.body,
            color = theme.colors.ink,
        )
        AtharText(
            text = statusLabel(item, today),
            style = theme.typography.caption,
            color = when (item.status) {
                BillStatus.PAID -> theme.colors.olive
                BillStatus.UNCONFIRMED -> theme.colors.goldInk
                BillStatus.DUE_TODAY -> theme.colors.goldInk
                BillStatus.UPCOMING -> theme.colors.muted
            },
            maxLines = 1,
        )
    }
}

@Composable
private fun itemSubtitle(item: BillItem): String =
    listOfNotNull(
        item.cadence?.let { cadenceLabel(it) }?.takeIf { it.isNotBlank() },
        item.detail.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

@Composable
private fun cadenceLabel(cadence: BillCadenceLabel): String = when (cadence) {
    BillCadenceLabel.MONTHLY -> stringResource(R.string.plan_bills_cadence_monthly)
    BillCadenceLabel.WEEKLY -> stringResource(R.string.plan_bills_cadence_weekly)
    BillCadenceLabel.QUARTERLY -> stringResource(R.string.plan_bills_cadence_quarterly)
    BillCadenceLabel.YEARLY -> stringResource(R.string.plan_bills_cadence_yearly)
}

@Composable
private fun statusLabel(item: BillItem, today: LocalDate?): String = when (item.status) {
    BillStatus.PAID -> stringResource(R.string.plan_bills_status_paid)
    BillStatus.UNCONFIRMED -> stringResource(R.string.plan_bills_status_unconfirmed)
    BillStatus.DUE_TODAY -> stringResource(R.string.plan_bills_today)
    BillStatus.UPCOMING -> {
        if (today == null) {
            item.dueDate.monthNumber.toString()
        } else {
            val days = ChronoUnit.DAYS.between(today.toJava(), item.dueDate.toJava()).toInt()
            when {
                days in 1..6 -> stringResource(R.string.plan_bills_in_days_short, days)
                else -> item.dueDate.monthNumber.toString()
            }
        }
    }
}

private fun LocalDate.toJava(): java.time.LocalDate =
    java.time.LocalDate.of(year, monthNumber, dayOfMonth)

private fun hasPostNotificationsPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
