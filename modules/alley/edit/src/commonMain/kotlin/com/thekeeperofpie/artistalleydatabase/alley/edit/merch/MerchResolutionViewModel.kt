package com.thekeeperofpie.artistalleydatabase.alley.edit.merch

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.ArtistCache
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.AlleyEditDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.tags.EditTagAutocomplete
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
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
class MerchResolutionViewModel(
    private val artistCache: ArtistCache,
    private val editDatabase: AlleyEditDatabase,
    private val tagAutocomplete: EditTagAutocomplete,
    // TODO: Rename
    @Assisted private val merchId: String,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val commitJob = ExclusiveProgressJob(viewModelScope, ::commit)

    val artists = flowFromSuspend { loadArtists() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val progress get() = commitJob.state

    fun merchPredictions(query: String) =
        tagAutocomplete.merchPredictions(query, allowCustom = false)

    fun onClickDone(merch: MerchInfo) = commitJob.launch { merch }

    private suspend fun loadArtists() = artistCache.artists(DataYear.LATEST).first().filter {
        it.merchInferred.any { it is SerializedMerch.Custom && it.value == merchId } ||
                it.merchConfirmed.any { it is SerializedMerch.Custom && it.value == merchId }
    }

    private suspend fun commit(merch: MerchInfo): BackendRequest.ArtistSave.Response {
        loadArtists().forEach {
            val artist = editDatabase.loadArtist(DataYear.LATEST, it.id) ?: return@forEach
            val response = editDatabase.saveArtist(
                dataYear = DataYear.LATEST,
                initial = artist,
                updated = artist.copy(
                    merchInferred = artist.merchInferred.mapTo(mutableSetOf()) {
                        if (it is SerializedMerch.Custom && it.value == merchId) {
                            SerializedMerch.Merch(merch.merchId)
                        } else {
                            it
                        }
                    },
                    merchConfirmed = artist.merchConfirmed.mapTo(mutableSetOf()) {
                        if (it is SerializedMerch.Custom && it.value == merchId) {
                            SerializedMerch.Merch(merch.merchId)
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
        fun create(merchId: String, savedStateHandle: SavedStateHandle): MerchResolutionViewModel
    }
}
