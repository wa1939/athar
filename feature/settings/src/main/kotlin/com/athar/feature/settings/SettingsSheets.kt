package com.athar.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharSheet
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.display.CurrencyCatalog
import com.athar.core.designsystem.theme.AtharTheme
import kotlinx.coroutines.delay

// Bottom sheets of the settings root (language, currency, backup, own accounts, about) and shared row/field pieces.
@Composable
internal fun SectionLabel(text: String) {
    AtharText(text = text, style = AtharTheme.typography.overline, color = AtharTheme.colors.muted, modifier = Modifier.padding(top = 4.dp, start = 4.dp))
}

@Composable
internal fun SettingsSearchField(query: String, onQueryChange: (String) -> Unit) {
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
        val hint = stringResource(R.string.settings_search_hint)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                AtharText(text = hint, style = theme.typography.body, color = theme.colors.muted)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = theme.typography.body.copy(color = theme.colors.ink),
                cursorBrush = SolidColor(theme.colors.ember),
                // The editable node carries the label itself: the layered hint Text can be culled
                // from the accessibility tree under the (empty) field — TalkBack and UI tests
                // both need the label on the thing you actually touch.
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = hint },
            )
        }
    }
}

/** Radio row used by the language and currency sheets. */
@Composable
internal fun SheetOption(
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
internal fun OptionBadge(text: String) {
    val theme = AtharTheme
    Box(
        Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(theme.colors.surface3),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(text = text, style = theme.typography.caption, color = theme.colors.ink)
    }
}

@Composable
internal fun LanguageSheet(currentTag: String, isAr: Boolean, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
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
internal fun CurrencySheet(currentCode: String, isAr: Boolean, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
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
internal fun BackupSheet(status: BackupStatus, onExport: () -> Unit, onImport: () -> Unit, onClearStatus: () -> Unit, onDismiss: () -> Unit) {
    val theme = AtharTheme
    AtharSheet(onDismiss = onDismiss, title = stringResource(R.string.settings_backup_title)) {
        AtharText(text = stringResource(R.string.settings_backup_body), style = theme.typography.caption, color = theme.colors.muted)
        Spacer(Modifier.height(14.dp))
        BackupStatusText(status = status, onClearStatus = onClearStatus)
        if (status != BackupStatus.Working) {
            PrimaryButton(text = stringResource(R.string.settings_backup_passphrase_export_confirm), onClick = onExport)
            Spacer(Modifier.height(16.dp))
            AtharText(stringResource(R.string.settings_backup_before), style = theme.typography.body)
            Spacer(Modifier.height(8.dp))
            SecondaryButton(text = stringResource(R.string.settings_backup_passphrase_import_title), onClick = onImport)
        }
        Spacer(Modifier.height(6.dp))
        AtharText(text = stringResource(R.string.settings_backup_encryption_note), style = theme.typography.caption, color = theme.colors.muted)
    }
}

@Composable
internal fun BackupStatusText(status: BackupStatus, onClearStatus: () -> Unit) {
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
internal fun OwnAccountsSheet(accounts: List<String>, onSave: (String) -> Unit, onDismiss: () -> Unit) {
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
internal fun AboutSheet(versionName: String?, onDismiss: () -> Unit) {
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