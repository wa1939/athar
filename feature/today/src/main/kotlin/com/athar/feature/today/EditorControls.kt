package com.athar.feature.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.athar.core.designsystem.component.AtharCategoryPicker
import com.athar.core.designsystem.component.AtharPickerItem
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.core.designsystem.theme.MinTouchTarget
import com.athar.core.domain.model.Category
import com.athar.core.domain.model.TxType

@Composable
internal fun AmountShortcuts(value: String, original: String? = null, onChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AtharTheme.spacing.xs),
    ) {
        listOf(5, 10, 50, 100).forEach { step ->
            incrementAmount(value, step)?.let { next ->
                EditorChip("\u2066+$step\u2069") { onChange(next) }
            }
        }
        if (original != null && value != original) {
            EditorChip(stringResource(R.string.editor_restore)) { onChange(original) }
        } else if (value.isNotEmpty()) {
            EditorChip(stringResource(R.string.editor_clear)) { onChange("") }
        }
    }
}

@Composable
internal fun EditorCategories(
    categories: List<Category>,
    selectedId: String?,
    merchant: String,
    type: TxType,
    suggestions: List<ManualEntrySuggestion>,
    onSelect: (String?) -> Unit,
) {
    val theme = AtharTheme
    val focus = LocalFocusManager.current
    var expanded by rememberSaveable(type) { mutableStateOf(false) }
    val selected = categories.firstOrNull { it.id == selectedId }
    val shortcuts = categoryShortcuts(categories, merchant, type, suggestions)
    val options = (shortcuts + categories).distinctBy { it.id }.filterNot { it.id == selectedId }.take(4)
    Column(verticalArrangement = Arrangement.spacedBy(theme.spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AtharText(
                selected?.localizedName() ?: selectedId ?: stringResource(R.string.add_tx_label_category_optional),
                modifier = Modifier.weight(1f),
                style = theme.typography.body,
            )
            if (selectedId != null) {
                EditorChip(stringResource(R.string.editor_clear)) { onSelect(null) }
            }
            EditorChip(stringResource(if (expanded) R.string.editor_hide else R.string.editor_browse), expanded) {
                focus.clearFocus()
                expanded = !expanded
            }
        }
        if (!expanded) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.xs),
            ) {
                options.forEach { category ->
                    EditorChip(category.localizedName()) {
                        focus.clearFocus()
                        onSelect(category.id)
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(180), expandFrom = Alignment.Top),
            exit = shrinkVertically(tween(140), shrinkTowards = Alignment.Top),
        ) {
            AtharCategoryPicker(
                items = categories.map { AtharPickerItem(it.id, it.name, it.nameAr) },
                selectedKey = selectedId,
                onSelect = {
                    focus.clearFocus()
                    onSelect(it)
                    expanded = false
                },
                modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
            )
        }
    }
}

@Composable
private fun EditorChip(text: String, active: Boolean = false, onClick: () -> Unit) {
    val theme = AtharTheme
    val background by animateColorAsState(
        if (active) theme.colors.ink else theme.colors.surface, tween(150), label = "editor choice",
    )
    Box(
        Modifier.heightIn(min = MinTouchTarget)
            .clip(RoundedCornerShape(50))
            .background(background)
            .semantics { selected = active }
            .clickable(onClick = onClick)
            .padding(horizontal = theme.spacing.sm, vertical = theme.spacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(text, style = theme.typography.caption, color = if (active) theme.colors.parchment else theme.colors.ink)
    }
}
