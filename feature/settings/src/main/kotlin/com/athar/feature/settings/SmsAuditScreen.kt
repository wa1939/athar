package com.athar.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.core.designsystem.component.AtharCard
import com.athar.core.designsystem.component.AtharEmptyState
import com.athar.core.designsystem.component.AtharSegment
import com.athar.core.designsystem.component.AtharSegmentedControl
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.theme.AtharTheme
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.TextButton
import com.athar.core.designsystem.component.AtharPageHeader
import com.athar.core.domain.model.SmsParseStatus
import com.athar.core.domain.repo.SmsAuditEntry

@Composable
fun SmsAuditScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SmsAuditViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = AtharTheme
    var filter by rememberSaveable { mutableStateOf<SmsParseStatus?>(null) }
    var senders by rememberSaveable { mutableStateOf(false) }
    val filtered = state.entriesFor(filter)
    val total = when (filter) {
        SmsParseStatus.PARSED -> state.totalParsed
        SmsParseStatus.FAILED -> state.totalFailed
        SmsParseStatus.IGNORED -> state.totalIgnored
        null -> state.totalParsed + state.totalFailed + state.totalIgnored
    }
    val reset: () -> Unit = { viewModel.selectSender(null); filter = null; senders = false }
    val narrowed = state.sender != null || filter != null
    val back: () -> Unit = {
        when {
            senders -> senders = false
            state.sender != null -> viewModel.selectSender(null)
            filter != null -> filter = null
            else -> onBack()
        }
    }
    androidx.activity.compose.BackHandler(narrowed || senders, onBack = back)
    Column(modifier.fillMaxSize().background(theme.colors.parchment)) {
        AtharPageHeader(title = state.sender ?: stringResource(R.string.settings_sms_audit_title), onBack = back)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = theme.spacing.m),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.s),
        ) {
            if (state.isLoading) {
                item { AtharText(stringResource(R.string.settings_status_working)) }
                return@LazyColumn
            }
            if (state.entries.isEmpty() && !narrowed) {
                item { AtharEmptyState(stringResource(R.string.settings_sms_audit_empty),
                    subtle = stringResource(R.string.settings_sms_audit_empty_subtle)) }
                return@LazyColumn
            }
            item { StatsCard(state) }
            item {
                AtharSegmentedControl(
                    segments = listOf(
                        AtharSegment<SmsParseStatus?>(null, stringResource(R.string.settings_sms_audit_filter_all)),
                        AtharSegment<SmsParseStatus?>(SmsParseStatus.PARSED, stringResource(R.string.settings_sms_audit_filter_parsed)),
                        AtharSegment<SmsParseStatus?>(SmsParseStatus.FAILED, stringResource(R.string.settings_sms_audit_filter_failed)),
                        AtharSegment<SmsParseStatus?>(SmsParseStatus.IGNORED, stringResource(R.string.settings_sms_audit_filter_ignored)),
                    ),
                    selected = filter,
                    onSelect = { senders = false; filter = it },
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AtharText(stringResource(R.string.settings_audit_count, filtered.size, total),
                        style = theme.typography.caption, modifier = Modifier.weight(1f))
                    if (narrowed) {
                        TextButton(onClick = reset) { AtharText(stringResource(R.string.settings_audit_reset)) }
                    } else {
                        TextButton(onClick = { senders = !senders }) {
                            AtharText(stringResource(R.string.settings_audit_senders))
                        }
                    }
                }
            }
            if (senders && !narrowed) {
                item { SenderHealthCard(state) { senders = false; viewModel.selectSender(it) } }
            }
            if (filtered.isEmpty()) item { AtharText(stringResource(R.string.settings_audit_none)) }
            items(filtered, key = { it.id }) { entry -> EntryCard(entry) }
        }
    }
}

@Composable
private fun StatsCard(state: SmsAuditState) {
    val theme = AtharTheme
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Stat(label = stringResource(R.string.settings_sms_audit_filter_parsed), value = state.totalParsed, color = theme.colors.olive)
                Stat(label = stringResource(R.string.settings_sms_audit_filter_failed), value = state.totalFailed, color = theme.colors.ember)
                Stat(label = stringResource(R.string.settings_sms_audit_filter_ignored), value = state.totalIgnored, color = theme.colors.muted)
            }
            AtharText(
                text = stringResource(R.string.settings_sms_audit_parse_rate, state.parseRatePercent),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
        }
    }
}

@Composable
private fun SenderHealthCard(state: SmsAuditState, select: (String) -> Unit) {
    if (state.senderHealth.isEmpty()) return

    val theme = AtharTheme
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            AtharText(
                text = stringResource(R.string.settings_sms_audit_sender_health_title),
                style = theme.typography.headline,
            )
            AtharText(
                text = stringResource(R.string.settings_sms_audit_sender_health_body),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
            state.senderHealth.forEach { sender ->
                SenderHealthRow(sender) { select(sender.sender) }
            }
        }
    }
}

@Composable
private fun SenderHealthRow(sender: SmsSenderHealth, select: () -> Unit) {
    val theme = AtharTheme
    val accent = when {
        sender.failed > 0 -> theme.colors.ember
        sender.ignored > 0 -> theme.colors.dust
        else -> theme.colors.olive
    }
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = select).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(accent),
        )
        Column(modifier = Modifier.weight(1f)) {
            AtharText(text = sender.sender, style = theme.typography.body)
            AtharText(
                text = stringResource(
                    R.string.settings_sms_audit_sender_health_counts,
                    sender.parsed,
                    sender.failed,
                    sender.ignored,
                ),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
        }
        AtharText(
            text = sender.total.toString(),
            style = theme.typography.headline,
            color = accent,
        )
    }
}

@Composable
private fun Stat(label: String, value: Int, color: androidx.compose.ui.graphics.Color) {
    val theme = AtharTheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AtharText(text = value.toString(), style = theme.typography.title, color = color)
        AtharText(text = label, style = theme.typography.caption, color = theme.colors.muted)
    }
}

@Composable
private fun EntryCard(entry: SmsAuditEntry) {
    val theme = AtharTheme
    val accent = when (entry.status) {
        SmsParseStatus.PARSED -> theme.colors.olive
        SmsParseStatus.FAILED -> theme.colors.ember
        SmsParseStatus.IGNORED -> theme.colors.muted
    }
    AtharCard {
        Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent),
                )
                AtharText(text = entry.sender, style = theme.typography.headline)
            }
            val label = when (entry.status) {
                SmsParseStatus.PARSED -> R.string.settings_sms_audit_filter_parsed
                SmsParseStatus.FAILED -> R.string.settings_sms_audit_filter_failed
                SmsParseStatus.IGNORED -> R.string.settings_sms_audit_filter_ignored
            }
            val date = java.time.Instant.ofEpochMilli(entry.receivedAt.toEpochMilliseconds())
                .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime().withNano(0)
            AtharText("${stringResource(label)} · ${date.toLocalDate()} ${date.toLocalTime()}",
                style = theme.typography.caption, color = accent)
            var reveal by remember(entry.id) { mutableStateOf(false) }
            TextButton(onClick = { reveal = !reveal }) {
                AtharText(stringResource(if (reveal) R.string.settings_audit_hide else R.string.settings_audit_reveal))
            }
            if (reveal) {
                AtharText(entry.body, style = theme.typography.body)
                entry.error?.let { AtharText(it, style = theme.typography.caption, color = theme.colors.crimson) }
            }
        }
    }
}
