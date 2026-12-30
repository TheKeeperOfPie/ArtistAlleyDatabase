package com.thekeeperofpie.artistalleydatabase.alley.changelog.favorites

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.createSavedStateHandle
import artistalleydatabase.modules.alley.generated.resources.Res
import artistalleydatabase.modules.alley.generated.resources.alley_favorite_rallies_changelog_title
import com.thekeeperofpie.artistalleydatabase.alley.changelog.StampRallyChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.images.CatalogImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import org.jetbrains.compose.resources.stringResource

object FavoriteRalliesChangelogScreen {

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        onClickBack: () -> Unit,
        onClickStampRally: (StampRallyChangelogEntry) -> Unit,
        onClickSeries: (SeriesId) -> Unit,
        onClickMerch: (MerchId) -> Unit,
        onClickStampRallyImage: (StampRallyChangelogEntry, CatalogImage) -> Unit,
        viewModel: FavoriteRalliesChangelogViewModel = assistedMetroViewModel<FavoriteRalliesChangelogViewModel, FavoriteRalliesChangelogViewModel.Factory> {
            create(
                dataYear = dataYear,
                savedStateHandle = it.createSavedStateHandle(),
            )
        },
    ) {
        FavoritesChangelogScreen(
            dataYear = dataYear,
            changes = viewModel::changes,
            seriesTitles = viewModel.seriesEntryCache::seriesById,
            merchTitles = viewModel.merchCache::merchTitles,
            showOnlyConfirmedTags = null,
            onChangeShowOnlyConfirmedTags = {},
            onClickBack = onClickBack,
            onClickArtist = {},
            onClickStampRally = onClickStampRally,
            onClickSeries = onClickSeries,
            onClickMerch = onClickMerch,
            onClickArtistImage = { _, _ -> },
            onClickStampRallyImage = onClickStampRallyImage,
            title = { Text(stringResource(Res.string.alley_favorite_rallies_changelog_title)) },
        )
    }
}
