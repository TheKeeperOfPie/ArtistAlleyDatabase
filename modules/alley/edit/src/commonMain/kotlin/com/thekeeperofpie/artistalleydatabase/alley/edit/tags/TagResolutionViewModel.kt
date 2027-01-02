package com.thekeeperofpie.artistalleydatabase.alley.edit.tags

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.ArtistCache
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistSummary
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

@AssistedInject
class TagResolutionViewModel(
    private val artistCache: ArtistCache,
    dispatchers: CustomDispatchers,
    tagAutocomplete: EditTagAutocomplete,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val unknownSeriesAndArtists: StateFlow<List<Pair<String, List<ArtistSummary>>>> =
        artistCache.artists(DataYear.LATEST)
            .mapLatest {
                val unknown = mutableMapOf<String, MutableList<ArtistSummary>>()
                it.forEach { artist ->
                    val unknownSeries =
                        artist.seriesInferred.filterIsInstance<SerializedSeries.Custom>() +
                                artist.seriesConfirmed.filterIsInstance<SerializedSeries.Custom>()
                    unknownSeries.forEach {
                        unknown.getOrPut(it.value) { mutableListOf() }.add(artist)
                    }
                }
                unknown.entries.map { it.toPair() }
                    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.first })
            }
            .flowOn(dispatchers.io)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val unknownMerchAndArtists: StateFlow<List<Pair<String, List<ArtistSummary>>>> =
        artistCache.artists(DataYear.LATEST)
            .mapLatest {
                val unknown = mutableMapOf<String, MutableList<ArtistSummary>>()
                it.forEach { artist ->
                    val unknownMerch =
                        artist.merchInferred.filterIsInstance<SerializedMerch.Custom>() +
                                artist.merchConfirmed.filterIsInstance<SerializedMerch.Custom>()
                    unknownMerch.forEach {
                        unknown.getOrPut(it.value) { mutableListOf() }.add(artist)
                    }
                }
                unknown.entries.map { it.toPair() }
                    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.first })
            }
            .flowOn(dispatchers.io)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun onRefresh() = artistCache.refresh()

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(savedStateHandle: SavedStateHandle): TagResolutionViewModel
    }
}
