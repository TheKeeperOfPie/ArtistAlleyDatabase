package com.thekeeperofpie.artistalleydatabase.alley.changelog.favorites

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.thekeeperofpie.artistalleydatabase.alley.changelog.ChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.changelog.toChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_app_state.TransformViewModel
import com.thekeeperofpie.artistalleydatabase.utils_compose.getOrPut
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.mapLatest
import kotlin.math.absoluteValue
import kotlin.random.Random
import kotlin.uuid.Uuid

@AssistedInject
class FavoriteArtistsChangelogViewModel(
    internal val merchCache: MerchCache,
    val seriesEntryCache: SeriesEntryCache,
    useCaseFactory: FavoritesChangelogUseCase.Factory,
    userEntryDao: UserEntryDao,
    @Assisted private val dataYear: DataYear,
    @Assisted savedStateHandle: SavedStateHandle,
) : TransformViewModel(savedStateHandle) {

    private val randomSeed =
        savedStateHandle.getOrPut("randomSeed") { Random.nextInt().absoluteValue }

    private val input by transform {
        val artistFavorites by produceState(emptySet(), dataYear) {
            userEntryDao.getArtistFavorites(dataYear)
                .mapLatest {
                    // TODO: Are all artists guaranteed to be UUIDs?
                    it.map { Uuid.parse(it) }.toSet()
                }
                .collectLatest { value = it }
        }
        val tagFavorites by produceState(UserEntryDao.TagFavorites(emptySet(), emptySet())) {
            userEntryDao.getTagFavorites().collectLatest { value = it }
        }
        Input(
            favoriteArtistIds = artistFavorites,
            favoriteSeriesIds = tagFavorites.seriesIds,
            favoriteMerchIds = tagFavorites.merchIds
        )
    }

    val useCase = useCaseFactory.create(
        scope = viewModelScope,
        savedStateHandle = savedStateHandle,
        dataYear = dataYear,
        randomSeed = randomSeed,
        input = ::input,
        filterArtist = { input ->
            this.artist.artistId in input.favoriteArtistIds
        },
        filterRally = { _, _, _ ->
            // TODO: Include rallies by favorite artists
            false
        },
    )

    internal val changes by derivedStateOf {
        val changes = useCase.changes
        changes.changes.map {
            FavoritesChangelogScreen.DayChange(
                date = it.date,
                addedArtists = it.addedArtists.map { it.toChangelogEntry(changes) },
                updatedArtists = it.updatedArtists.map { it.toChangelogEntry(changes) },
                addedRallies = it.addedRallies,
                updatedRallies = it.updatedRallies,
            )
        }
    }

    private fun ChangelogEntry.Artist.toChangelogEntry(changes: FavoritesChangelogUseCase.Changes<Input>) =
        artist.toChangelogEntry(
            dataYear = dataYear,
            randomSeed = randomSeed,
            showOnlyConfirmedTags = false,
            seriesIdsToHighlight = changes.input.favoriteSeriesIds,
            merchIdsToHighlight = changes.input.favoriteMerchIds,
        )

    data class Input(
        val favoriteArtistIds: Set<Uuid>,
        val favoriteSeriesIds: Set<SeriesId>,
        val favoriteMerchIds: Set<MerchId>,
    )

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(
            dataYear: DataYear,
            savedStateHandle: SavedStateHandle,
        ): FavoriteArtistsChangelogViewModel
    }
}
