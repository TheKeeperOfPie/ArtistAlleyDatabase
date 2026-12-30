package com.thekeeperofpie.artistalleydatabase.alley.changelog.favorites

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import com.thekeeperofpie.artistalleydatabase.alley.changelog.ChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.changelog.toChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.alley.settings.ArtistAlleySettings
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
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
import kotlin.math.absoluteValue
import kotlin.random.Random
import kotlin.uuid.Uuid

@AssistedInject
class FavoriteSeriesChangelogViewModel(
    internal val merchCache: MerchCache,
    val seriesEntryCache: SeriesEntryCache,
    settings: ArtistAlleySettings,
    useCaseFactory: FavoritesChangelogUseCase.Factory,
    userEntryDao: UserEntryDao,
    @Assisted private val dataYear: DataYear,
    @Assisted savedStateHandle: SavedStateHandle,
) : TransformViewModel(savedStateHandle) {

    var showOnlyConfirmedTags by
    savedStateHandle.saveable { mutableStateOf(settings.showOnlyConfirmedTags) }

    private val randomSeed =
        savedStateHandle.getOrPut("randomSeed") { Random.nextInt().absoluteValue }

    private val input by transform  {
        val seriesFavorites by produceState(emptySet()) {
            userEntryDao.getSeriesFavorites().collectLatest { value = it }
        }
        Input(showOnlyConfirmedTags, seriesFavorites)
    }

    val useCase = useCaseFactory.create(
        scope = viewModelScope,
        savedStateHandle = savedStateHandle,
        dataYear = dataYear,
        randomSeed = randomSeed,
        input = ::input,
        filterArtist = { input ->
            (artist.seriesConfirmed?.any { it in input.favoriteSeriesIds } == true) ||
                    (!input.showOnlyConfirmedTags && (artist.seriesInferred?.any { it in input.favoriteSeriesIds } == true))
        },
        filterRally = { allSeries, _, input ->
            rally.series
                .map {
                    val series = allSeries[it]!!
                    SeriesId(Uuid.parse(series.uuid), series.id)
                }
                .any { it in input.favoriteSeriesIds }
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
            showOnlyConfirmedTags = changes.input.showOnlyConfirmedTags,
            seriesIdsToHighlight = changes.input.favoriteSeriesIds,
            merchIdsToHighlight = emptySet()
        )

    data class Input(
        val showOnlyConfirmedTags: Boolean,
        val favoriteSeriesIds: Set<SeriesId>,
    )

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(
            dataYear: DataYear,
            savedStateHandle: SavedStateHandle,
        ): FavoriteSeriesChangelogViewModel
    }
}
