package com.thekeeperofpie.artistalleydatabase.alley.edit.artist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.ArtistInference
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.SameArtistPrompter
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.AlleyEditDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.tags.EditTagAutocomplete
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_compose.ExclusiveTask
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext
import kotlin.uuid.Uuid

@AssistedInject
class ArtistAddViewModel(
    private val artistInference: ArtistInference,
    private val database: AlleyEditDatabase,
    private val dispatchers: CustomDispatchers,
    val tagAutocomplete: EditTagAutocomplete,
    @Assisted private val dataYear: DataYear,
    @Assisted artistId: Uuid,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val saveTask: ExclusiveTask<Pair<ArtistFormState.CapturedState, Boolean>, BackendRequest.ArtistSave.Response> =
        ExclusiveTask(viewModelScope, ::save)
    private val artistFormState = savedStateHandle.saveable(
        key = "artistFormState",
        saver = ArtistFormState.Saver,
        init = { ArtistFormState(artistId) },
    )

    val sameArtistPrompter = SameArtistPrompter(
        scope = viewModelScope,
        artistInference = artistInference,
        artistFormState = artistFormState,
        dispatchers = dispatchers,
        savedStateHandle = savedStateHandle,
    )

    val state = ArtistAddScreen.State(
        artistFormState = artistFormState,
        saveTaskState = saveTask.state,
        sameArtistState = sameArtistPrompter.state,
    )

    fun seriesPredictions(query: String) = tagAutocomplete.seriesPredictions(query)
        .mapLatest { it.map(SeriesInput::Series) }
    fun merchPredictions(query: String) = tagAutocomplete.merchPredictions(query)
        .mapLatest { it.map(MerchInput::Merch) }

    fun onClickSave() = saveTask.triggerAuto { captureDatabaseEntry(false) }
    fun onClickDone() = saveTask.triggerManual { captureDatabaseEntry(true) }

    private fun captureDatabaseEntry(
        isManual: Boolean,
    ): Pair<ArtistFormState.CapturedState, Boolean> = state.artistFormState
        .captureDatabaseEntry(dataYear = dataYear, verifiedArtist = false) to isManual

    private suspend fun save(pair: Pair<ArtistFormState.CapturedState, Boolean>) =
        withContext(dispatchers.io) {
            val [capturedState, isManual] = pair

            // TODO: Adding with images doesn't work
            (val profileImage, val images, val databaseEntry = artist) = capturedState

            val hasChanged = ArtistDatabaseEntry.hasChanged(null, databaseEntry)
            if (!isManual &&
                !hasChanged &&
                profileImage !is EditImage.LocalImage &&
                images.none { it is EditImage.LocalImage }) {
                // Don't save if no data has changed
                return@withContext BackendRequest.ArtistSave.Response.Success
            }

            database.saveArtist(
                dataYear = dataYear,
                initial = null,
                updated = databaseEntry,
            ).also {
                if (it is BackendRequest.ArtistSave.Response.Success) {
                    if (!isManual) {
                        state.artistFormState.applyDatabaseEntry(
                            artist = databaseEntry,
                            seriesById = tagAutocomplete.seriesByUuid.first(),
                            merchById = tagAutocomplete.merchByUuid.first(),
                        )
                    }
                }
            }
        }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(
            dataYear: DataYear,
            artistId: Uuid,
            savedStateHandle: SavedStateHandle,
        ): ArtistAddViewModel
    }
}
