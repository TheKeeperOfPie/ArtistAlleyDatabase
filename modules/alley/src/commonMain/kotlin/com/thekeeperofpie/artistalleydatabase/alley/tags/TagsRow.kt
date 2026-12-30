package com.thekeeperofpie.artistalleydatabase.alley.tags

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchTitle
import com.thekeeperofpie.artistalleydatabase.alley.series.name
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListLanguageOption
import com.thekeeperofpie.artistalleydatabase.anilist.data.LocalLanguageOptionMedia
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_compose.fadingEdgeEnd
import kotlin.uuid.Uuid

private val ChipHeightModifier = Modifier.height(24.dp)

@Composable
internal fun TagsRow(
    seriesHighlighted: List<GetSeriesTitles>,
    seriesRemaining: List<GetSeriesTitles>,
    merchHighlighted: List<MerchTitle>,
    merchRemaining: List<MerchTitle>,
    onSeriesClick: (SeriesId) -> Unit,
    onMerchClick: (MerchId) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tagsHighlighted = remember(seriesHighlighted, merchHighlighted) {
        seriesHighlighted.map(Tag::Series) + merchHighlighted.map(Tag::Merch)
    }
    val tagsRemaining = remember(seriesRemaining, merchRemaining) {
        seriesRemaining.map(Tag::Series) + merchRemaining.map(Tag::Merch)
    }
    TagsRow(
        tagsHighlighted = tagsHighlighted,
        tagsRemaining = tagsRemaining,
        onTagClick = {
            when (it) {
                is Tag.Merch -> onMerchClick(it.title.id)
                is Tag.Series -> onSeriesClick(SeriesId(Uuid.parse(it.titles.uuid), it.titles.id))
            }
        },
        onMoreClick = onMoreClick,
        modifier = modifier,
    )
}

@Composable
private fun TagsRow(
    tagsHighlighted: List<Tag>,
    tagsRemaining: List<Tag>,
    onTagClick: (Tag) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (tagsHighlighted.isEmpty() && tagsRemaining.isEmpty()) return
    val languageOption = LocalLanguageOptionMedia.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth()
            .fadingEdgeEnd(
                startTransparent = 0.dp,
                startOpaque = 0.dp,
                endOpaque = 32.dp,
                endTransparent = 16.dp,
            )
            .then(modifier)
    ) {
        val highlightedColors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.primary,
            labelColor = MaterialTheme.colorScheme.onPrimary,
        )
        val remainingColors = AssistChipDefaults.assistChipColors(
            labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        )
        val highlightedBorder = AssistChipDefaults.assistChipBorder(enabled = true)
        val remainingBorder = AssistChipDefaults.assistChipBorder(enabled = false)
        val highlighted = tagsHighlighted.take(TagUtils.TAGS_TO_SHOW)
        highlighted.forEach {
            AssistChip(
                colors = highlightedColors,
                border = highlightedBorder,
                onClick = { onTagClick(it) },
                label = { Text(text = it.name(languageOption)) },
                modifier = ChipHeightModifier
            )
        }
        tagsRemaining.take((TagUtils.TAGS_TO_SHOW - highlighted.size).coerceAtLeast(0))
            .forEach {
                AssistChip(
                    colors = remainingColors,
                    border = remainingBorder,
                    onClick = { onTagClick(it) },
                    label = { Text(text = it.name(languageOption)) },
                    modifier = ChipHeightModifier
                )
            }
        if ((tagsHighlighted.size + tagsRemaining.size) > TagUtils.TAGS_TO_SHOW) {
            AssistChip(
                colors = remainingColors,
                border = remainingBorder,
                onClick = { onMoreClick() },
                label = { Text("...") },
                modifier = ChipHeightModifier
            )
        }
    }
}

private sealed interface Tag {
    fun name(languageOption: AniListLanguageOption): String

    data class Series(val titles: GetSeriesTitles) : Tag {
        override fun name(languageOption: AniListLanguageOption) = titles.name(languageOption)
    }

    data class Merch(val title: MerchTitle) : Tag {
        override fun name(languageOption: AniListLanguageOption) = title.title
    }
}