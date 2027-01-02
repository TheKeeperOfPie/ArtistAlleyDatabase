package com.thekeeperofpie.artistalleydatabase.alley.edit.series

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.ArtistCache
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.AlleyEditDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.tags.EditTagAutocomplete
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.utils.ExclusiveProgressJob
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

@AssistedInject
class SeriesResolutionViewModel(
    private val artistCache: ArtistCache,
    private val editDatabase: AlleyEditDatabase,
    private val tagAutocomplete: EditTagAutocomplete,
    // TODO: Rename since this is custom value instead of ID
    @Assisted private val seriesId: String,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val commitJob = ExclusiveProgressJob(viewModelScope, ::commit)

    val artists = flowFromSuspend { loadArtists() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val progress get() = commitJob.state

    fun seriesPredictions(query: String) =
        tagAutocomplete.seriesPredictions(query, allowCustom = false)

    fun onClickDone(series: SeriesInfo) = commitJob.launch { series }

    private suspend fun loadArtists() = artistCache.artists(DataYear.LATEST).first().filter {
        it.seriesInferred.any { it is SerializedSeries.Custom && it.value == seriesId } ||
                it.seriesConfirmed.any { it is SerializedSeries.Custom && it.value == seriesId }
    }

    private suspend fun commit(series: SeriesInfo): BackendRequest.ArtistSave.Response {
        loadArtists().forEach {
            val artist = editDatabase.loadArtist(DataYear.LATEST, it.id) ?: return@forEach
            val response = editDatabase.saveArtist(
                dataYear = DataYear.LATEST,
                initial = artist,
                updated = artist.copy(
                    seriesInferred = artist.seriesInferred.mapTo(mutableSetOf()) {
                        if (it is SerializedSeries.Custom && it.value == seriesId) {
                            SerializedSeries.Series(series.seriesId)
                        } else {
                            it
                        }
                    },
                    seriesConfirmed = artist.seriesConfirmed.mapTo(mutableSetOf()) {
                        if (it is SerializedSeries.Custom && it.value == seriesId) {
                            SerializedSeries.Series(series.seriesId)
                        } else {
                            it
                        }
                    },
                )
            )
            if (response != BackendRequest.ArtistSave.Response.Success) {
                return@commit response
            }
        }

        return BackendRequest.ArtistSave.Response.Success
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(seriesId: String, savedStateHandle: SavedStateHandle): SeriesResolutionViewModel
    }
}
