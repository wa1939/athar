package com.athar.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.component.*
import com.athar.core.designsystem.display.AtharNumerals
import com.athar.core.designsystem.display.currentUiLocale
import com.athar.core.designsystem.theme.*
import com.athar.core.domain.model.*
import java.time.format.DateTimeFormatter
import kotlinx.datetime.LocalDate

@Composable
internal fun ledgerDate(date: LocalDate): String {
    val locale = currentUiLocale()
    return AtharNumerals.toLatinDigits(java.time.LocalDate.parse(date.toString())
        .format(DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy".replace('،', if (locale.language == "ar") '،' else ','), locale)))
}

@Composable
internal fun LedgerDay(date: LocalDate) {
    val theme = AtharTheme
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        AtharText(ledgerDate(date), Modifier.semantics { heading() }, theme.typography.caption, theme.colors.goldInk)
        Spacer(Modifier.weight(1f).height(1.dp).background(theme.colors.divider))
    }
}

@Composable
internal fun LedgerMark(tx: Transaction) {
    val c = AtharTheme.colors
    val (icon, tint) = when {
        tx.status == TxStatus.PENDING -> AtharIcon.Inbox to AtharTint.Terra
        tx.status == TxStatus.DISMISSED -> AtharIcon.Archive to AtharTint.Slate
        tx.type == TxType.INCOME -> AtharIcon.Wallet to AtharTint.Olive
        tx.type == TxType.TRANSFER -> AtharIcon.Swap to AtharTint.Teal
        else -> AtharIcon.Receipt to AtharTint.Gold
    }
    Box(Modifier.size(36.dp).clip(AtharTheme.shapes.tile).background(tint.container(c)), contentAlignment = Alignment.Center) {
        Icon(icon.image, null, Modifier.size(20.dp), tint = tint.content(c))
    }
}

@Composable
internal fun EditorHeading(title: String, date: LocalDate, pending: Boolean = false) {
    val theme = AtharTheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(44.dp).clip(theme.shapes.tile).background(AtharTint.Gold.container(theme.colors)),
            contentAlignment = Alignment.Center) {
            Icon(if (pending) AtharIcon.Inbox.image else AtharIcon.Receipt.image, null, tint = theme.colors.goldInk)
        }
        Column(Modifier.weight(1f)) {
            AtharText(title, Modifier.semantics { heading() }, theme.typography.subtitle)
            AtharText(ledgerDate(date), style = theme.typography.caption, color = theme.colors.muted)
        }
    }
    if (pending) AtharText(stringResource(R.string.pulse_pending_save), style = theme.typography.caption, color = theme.colors.goldInk)
}
