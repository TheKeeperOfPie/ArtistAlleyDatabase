package com.thekeeperofpie.artistalleydatabase.alley.series.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.anilist.data.type.MediaType
import com.eygraber.compose.placeholder.PlaceholderHighlight
import com.eygraber.compose.placeholder.material3.placeholder
import com.eygraber.compose.placeholder.material3.shimmer
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.models.AniListType
import com.thekeeperofpie.artistalleydatabase.alley.models.Logo
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.alley.series.name
import com.thekeeperofpie.artistalleydatabase.alley.tags.TagsRow
import com.thekeeperofpie.artistalleydatabase.alley.ui.FavoriteIconButton
import com.thekeeperofpie.artistalleydatabase.alley.ui.UnrecognizedTagIcon
import com.thekeeperofpie.artistalleydatabase.alley.ui.sharedElement
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListDataUtils
import com.thekeeperofpie.artistalleydatabase.anilist.data.LocalLanguageOptionMedia
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.Book
import com.thekeeperofpie.artistalleydatabase.icons.filled.Link
import com.thekeeperofpie.artistalleydatabase.icons.filled.Monitor
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_compose.TooltipIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.optionalClickable

@Composable
internal fun SeriesRow(
    series: List<GetSeriesTitles>,
    onSeriesClick: (SeriesId) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) = SeriesRow(
    seriesHighlighted = emptyList(),
    seriesRemaining = series,
    onSeriesClick = onSeriesClick,
    onMoreClick = onMoreClick,
    modifier = modifier,
)

@Composable
internal fun SeriesRow(
    seriesHighlighted: List<GetSeriesTitles>,
    seriesRemaining: List<GetSeriesTitles>,
    onSeriesClick: (SeriesId) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TagsRow(
        seriesHighlighted = seriesHighlighted,
        seriesRemaining = seriesRemaining,
        merchHighlighted = emptyList(),
        merchRemaining = emptyList(),
        onSeriesClick = onSeriesClick,
        onMerchClick = {},
        onMoreClick = onMoreClick,
        modifier = modifier,
    )
}

@Composable
fun SeriesRow(
    data: com.thekeeperofpie.artistalleydatabase.alley.series.SeriesWithUserData?,
    onFavoriteToggle: (Boolean) -> Unit,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    showAllTitles: Boolean = false,
    showNotes: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    SeriesRow(
        series = data?.series?.let(SeriesInput::Series),
        favoritesButton = {
            val languageOptionMedia = LocalLanguageOptionMedia.current
            FavoriteIconButton(
                entryText = { data?.series?.name(languageOptionMedia) },
                favorite = { data?.userEntry?.favorite },
                onFavoriteToggle = onFavoriteToggle,
            )
        },
        onClick = onClick,
        showAllTitles = showAllTitles,
        showNotes = showNotes,
        textStyle = textStyle,
        modifier = modifier,
    )
}

// TODO: Split this into concrete subclass implementations?
@Composable
fun SeriesRow(
    series: SeriesInput?,
    favoritesButton: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    showAllTitles: Boolean = false,
    showNotes: Boolean = false,
    showUnknownIndicator: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .optionalClickable(onClick)
            .height(IntrinsicSize.Min)
    ) {
        favoritesButton?.invoke()

        Box {
            AsyncImage(
                model = series,
                null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxHeight()
                    .width(56.dp)
                    .height(80.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .sharedElement("seriesImage", series?.uuidOrValue)
            )

            // TODO: Show on other series image usages
            if (series is SeriesInput.Series &&
                series.info.tmdbId != null && series.info.tmdbType != null
            ) {
                Icon(
                    imageVector = Logo.TMDB.icon,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .padding(2.dp)
                )
            }
        }

        // For highlighting tag that needs resolution in edit app
        if (series is SeriesInput.Custom && showUnknownIndicator) {
            UnrecognizedTagIcon()
        }

        Column(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .placeholder(
                    visible = series == null,
                    highlight = PlaceholderHighlight.shimmer(),
                )
        ) {
            val languageOptionMedia = LocalLanguageOptionMedia.current
            val name = series?.name(languageOptionMedia).orEmpty()
            Text(
                text = name,
                color = textStyle.color.takeOrElse { MaterialTheme.colorScheme.secondary },
                style = textStyle,
            )

            if (showAllTitles) {
                val otherTitles = series?.otherTitles(languageOptionMedia)
                if (!otherTitles.isNullOrEmpty()) {
                    Text(
                        text = otherTitles.joinToString(separator = " / "),
                        style = textStyle,
                        modifier = Modifier.padding(start = 32.dp)
                    )
                }
            }

            if (showNotes && series is SeriesInput.Series && !series.info.notes.isNullOrEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = series.info.notes.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (series is SeriesInput.Series) {
            val uriHandler = LocalUriHandler.current
            if (series.info.aniListId != null) {
                val mediaType = when (series.info.aniListType) {
                    AniListType.NONE -> MediaType.UNKNOWN__
                    AniListType.ANIME -> MediaType.ANIME
                    AniListType.MANGA -> MediaType.MANGA
                }
                val icon = when (series.info.aniListType) {
                    AniListType.NONE -> Icons.Default.Monitor
                    AniListType.ANIME -> Icons.Default.Monitor
                    AniListType.MANGA -> Icons.Default.Book
                }
                val aniListUrl =
                    AniListDataUtils.mediaUrl(mediaType, series.info.aniListId.toString())
                TooltipIconButton(
                    icon = icon,
                    tooltipText = aniListUrl,
                    onClick = { uriHandler.openUri(aniListUrl) },
                )
            }

            val link = series.info.resolvedLink
            if (link != null) {
                TooltipIconButton(
                    icon = Icons.Default.Link,
                    tooltipText = link,
                    onClick = { uriHandler.openUri(link) },
                )
            }
        }
    }
}
