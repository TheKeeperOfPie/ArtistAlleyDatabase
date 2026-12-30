package com.thekeeperofpie.artistalleydatabase.alley.artist.map

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryGridModel
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.alley.settings.ArtistAlleySettings
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistUserEntry
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_app_state.TransformViewModel
import com.thekeeperofpie.artistalleydatabase.utils_compose.getOrPut
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
@AssistedInject
class ArtistMapViewModel(
    artistEntryDao: ArtistEntryDao,
    merchCache: MerchCache,
    seriesEntryCache: SeriesEntryCache,
    userEntryDao: UserEntryDao,
    settings: ArtistAlleySettings,
    @Assisted route: AlleyDestination.ArtistMap,
    @Assisted savedStateHandle: SavedStateHandle,
) : TransformViewModel(savedStateHandle) {
    val id = route.id

    val artist by transform {
        val showOnlyConfirmedTags = settings.showOnlyConfirmedTags
        val allSeries = seriesEntryCache.series
        val allMerch by merchCache.allMerch.collectAsState()
        produceState<ArtistEntryGridModel?>(null, allSeries, allMerch, showOnlyConfirmedTags) {
            // Need to observe updates since it's possible to
            // toggle favorite from inside the map
            artistEntryDao.getEntry(route.year, id)
                .filterNotNull()
                .mapLatest {
                    ArtistEntryGridModel.buildFromEntry(
                        randomSeed = randomSeed,
                        showOnlyConfirmedTags = showOnlyConfirmedTags,
                        allSeries = allSeries,
                        allMerch = allMerch,
                        entry = it,
                    )
                }
                .collectLatest { value = it }
        }.value
    }

    private val randomSeed =
        savedStateHandle.getOrPut("randomSeed") { Random.nextInt().absoluteValue }
    private val mutationUpdates = MutableSharedFlow<ArtistUserEntry>(5, 5)

    init {
        viewModelScope.launch(CustomDispatchers.IO) {
            mutationUpdates.collectLatest {
                userEntryDao.insertArtistUserEntry(it)
            }
        }
    }

    fun onFavoriteToggle(entry: ArtistEntryGridModel, favorite: Boolean) {
        mutationUpdates.tryEmit(entry.userEntry.copy(favorite = favorite))
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(
            route: AlleyDestination.ArtistMap,
            savedStateHandle: SavedStateHandle,
        ): ArtistMapViewModel
    }
}
