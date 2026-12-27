package com.athar.feature.trends

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.athar.core.designsystem.component.*
import com.athar.core.designsystem.theme.AtharTheme

private enum class CategoryView { Share, Top, All }

@Composable
internal fun CategoryExplorer(state: TrendsState, onEvent: (TrendsEvent) -> Unit) {
    val theme = AtharTheme
    var view by rememberSaveable { mutableStateOf(CategoryView.Share) }
    fun open(key: String) = onEvent(TrendsEvent.OpenEvidence(TrendsEvidenceRequest.Bucket(key)))
    AtharCard {
        Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(theme.spacing.s)) {
            AtharText(stringResource(R.string.lens_categories), style = theme.typography.headline)
            TrendsChoices(listOf(
                AtharSegment(CategoryView.Share, stringResource(R.string.lens_share)),
                AtharSegment(CategoryView.Top, stringResource(R.string.lens_top)),
                AtharSegment(CategoryView.All, stringResource(R.string.lens_all)),
            ), view) { view = it }
            if (view == CategoryView.Share) {
                AtharProportionBar(segments = state.categorySplit.map { segment ->
                    val label = bucketLabel(segment.key, segment.labelAr, segment.labelEn)
                    segment.copy(labelAr = label, labelEn = label)
                }, onSegmentClick = ::open)
            } else {
                val bars = if (view == CategoryView.All) {
                    val options = state.filterCategoryOptions.associateBy { it.id }
                    state.spending.categories.map { (key, value) ->
                        val option = options[key]
                        val label = bucketLabel(key, option?.labelAr.orEmpty(), option?.labelEn.orEmpty())
                        AtharBarItem(key = key, labelAr = label, labelEn = label, value = value)
                    }
                } else state.categories.map { item ->
                    val label = bucketLabel(item.key, item.labelAr, item.labelEn.orEmpty())
                    item.copy(labelAr = label, labelEn = label)
                }
                AtharText(stringResource(R.string.trends_top_categories_hint), style = theme.typography.caption, color = theme.colors.muted)
                AtharBarChart(items = bars, onItemClick = ::open)
            }
        }
    }
}
