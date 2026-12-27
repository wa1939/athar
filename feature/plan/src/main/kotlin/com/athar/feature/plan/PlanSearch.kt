package com.athar.feature.plan

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.component.AtharTextField
import com.athar.core.designsystem.component.image
import com.athar.core.designsystem.theme.AtharTheme

internal fun <T> List<T>.planMatches(query: String, label: (T) -> String): List<T> {
    val term = query.trim()
    return if (term.isEmpty()) this else filter { label(it).contains(term, ignoreCase = true) }
}

/** Filters only the rows, never a section's financial totals. */
@Composable
internal fun <T> PlanSearch(items: List<T>, title: Int, label: (T) -> String): List<T> {
    if (items.size < 2) return items
    var open by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val matches = items.planMatches(query, label)
    val hint = stringResource(R.string.plan_search_in, stringResource(title))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (open) AtharTextField(query, { query = it }, hint, Modifier.weight(1f))
        else AtharText("${stringResource(title)} · ${items.size}", Modifier.weight(1f), AtharTheme.typography.headline)
        IconButton(onClick = { open = !open; query = "" }) {
            Icon(if (open) AtharIcon.Close.image else AtharIcon.Search.image,
                if (open) stringResource(R.string.plan_overview_clear) else hint, tint = AtharTheme.colors.goldInk)
        }
    }
    if (matches.isEmpty()) AtharText(stringResource(R.string.plan_search_empty), color = AtharTheme.colors.muted)
    return matches
}
