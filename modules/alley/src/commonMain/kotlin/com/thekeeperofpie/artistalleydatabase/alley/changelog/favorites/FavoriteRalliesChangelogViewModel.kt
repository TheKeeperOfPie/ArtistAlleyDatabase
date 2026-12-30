package com.thekeeperofpie.artistalleydatabase.alley.changelog.favorites

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.thekeeperofpie.artistalleydatabase.alley.changelog.sortRalliesForChangelog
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
import kotlin.math.absoluteValue
import kotlin.random.Random

@AssistedInject
class FavoriteRalliesChangelogViewModel(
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
        val rallyFavorites by produceState(emptySet()) {
            userEntryDao.getRallyFavorites().collectLatest { value = it }
        }
        val tagFavorites by produceState(UserEntryDao.TagFavorites(emptySet(), emptySet())) {
            userEntryDao.getTagFavorites().collectLatest { value = it }
        }
        Input(
            favoriteRallyIds = rallyFavorites,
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
        filterArtist = { false },
        filterRally = { _, _, input ->
            // TODO: 2023 stamp rallies should crash because of not being UUIDs
            stampRallyId.toString() in input.favoriteRallyIds
        },
    )


    internal val changes by derivedStateOf {
        val changes = useCase.changes
        changes.changes.map {
            FavoritesChangelogScreen.DayChange(
                date = it.date,
                addedArtists = emptyList(),
                updatedArtists = emptyList(),
                addedRallies = it.addedRallies.sortRalliesForChangelog(),
                updatedRallies = it.updatedRallies.sortRalliesForChangelog(),
            )
        }
    }

    data class Input(
        val favoriteRallyIds: Set<String>,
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
        ): FavoriteRalliesChangelogViewModel
    }
}
