package com.thekeeperofpie.artistalleydatabase.alley.edit.rallies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistTable
import com.thekeeperofpie.artistalleydatabase.alley.edit.ArtistTableAutocomplete
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.AlleyEditDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImageUploader
import com.thekeeperofpie.artistalleydatabase.alley.edit.tags.EditTagAutocomplete
import com.thekeeperofpie.artistalleydatabase.alley.links.LinkModel
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_compose.ExclusiveTask
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.replaceAll
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@AssistedInject
class StampRallyAddViewModel(
    private val database: AlleyEditDatabase,
    private val dispatchers: CustomDispatchers,
    private val imageUploader: ImageUploader,
    val tagAutocomplete: EditTagAutocomplete,
    val artistTableAutocomplete: ArtistTableAutocomplete,
    private val rallyInference: StampRallyInference,
    @Assisted private val dataYear: DataYear,
    @Assisted stampRallyId: String,
    @Assisted booths: Set<String>,
    @Assisted link: String?,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val saveTask: ExclusiveTask<Triple<List<EditImage>, StampRallyDatabaseEntry, Boolean>, BackendRequest.StampRallySave.Response> =
        ExclusiveTask(viewModelScope, ::save)

    private val stampRallyFormState = savedStateHandle.saveable(
        key = "stampRallyFormState",
        saver = StampRallyFormState.Saver,
        init = {
            StampRallyFormState(stampRallyId).apply {
                tables.addAll(booths.map { ArtistTable(booth = it, name = null) })
                if (link != null) {
                    links += LinkModel.parse(link)
                }
            }
        },
    )

    val state = StampRallyAddScreen.State(
        stampRallyFormState = stampRallyFormState,
        saveTaskState = saveTask.state,
    )

    fun seriesPredictions(query: String) = tagAutocomplete.seriesPredictions(query)
        .map { it.map(SeriesInput::Series) }
    fun merchPredictions(query: String) = tagAutocomplete.merchPredictions(query)
        .map { it.map(MerchInput::Merch) }
    fun tablePredictions(query: String) = artistTableAutocomplete.predictions(dataYear, query)

    fun inferRallies(tables: List<String>, seriesIds: List<SeriesId>) =
        rallyInference.inferRallies(
            dataYear = dataYear,
            input = StampRallyInference.Input(
                tables = tables.toSet(),
                seriesIds = seriesIds.toSet(),
            )
        )

    fun onClickSave() = saveTask.triggerAuto { captureDatabaseEntry(false) }
    fun onClickDone() = saveTask.triggerManual { captureDatabaseEntry(true) }

    private fun captureDatabaseEntry(
        isManual: Boolean,
    ): Triple<List<EditImage>, StampRallyDatabaseEntry, Boolean> {
        val [images, databaseEntry] = state.stampRallyFormState
            .captureDatabaseEntry(dataYear = dataYear)
        return Triple(images, databaseEntry, isManual)
    }

    private suspend fun save(triple: Triple<List<EditImage>, StampRallyDatabaseEntry, Boolean>) =
        withContext(dispatchers.io) {
            val [images, databaseEntry, isManual] = triple

            val hasChanged = StampRallyDatabaseEntry.hasChanged(null, databaseEntry)
            if (!isManual && !hasChanged && images.none { it is EditImage.LocalImage }) {
                // Don't save if no data has changed
                return@withContext BackendRequest.StampRallySave.Response.Success
            }

            val stampRallyId = triple.second.id
            val imagesResult = imageUploader.uploadImages(
                dataYear = dataYear,
                artistId = null,
                profileImage = null,
                artistImages = emptyList(),
                stampRallyImages = mapOf(stampRallyId to triple.first),
            )

            val (stampRallyCatalogImages, uploadedImages) = when (imagesResult) {
                ImageUploader.UploadResult.Empty -> emptyList<DatabaseImage>() to emptyMap()
                is ImageUploader.UploadResult.Error ->
                    return@withContext BackendRequest.StampRallySave.Response.Failed(imagesResult.message)
                is ImageUploader.UploadResult.Success ->
                    imagesResult.stampRallyDatabaseImages[stampRallyId].orEmpty() to imagesResult.uploadedImages
            }

            val newStampRallyImages = state.stampRallyFormState.images.toList()
                .map { uploadedImages[it] ?: it }
            state.stampRallyFormState.images.replaceAll(newStampRallyImages)

            val updatedStampRally = databaseEntry.copy(images = stampRallyCatalogImages)
            database.saveStampRally(
                dataYear = dataYear,
                initial = null,
                updated = updatedStampRally,
            ).also {
                if (it is BackendRequest.StampRallySave.Response.Success) {
                    if (!isManual) {
                        state.stampRallyFormState.applyDatabaseEntry(
                            stampRally = databaseEntry,
                            seriesById = tagAutocomplete.seriesByUuid.first(),
                            merchById = tagAutocomplete.merchByUuid.first(),
                            tablesByBooth = artistTableAutocomplete.tablesByBooth(dataYear).first(),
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
            stampRallyId: String,
            booths: Set<String>,
            link: String?,
            savedStateHandle: SavedStateHandle,
        ): StampRallyAddViewModel
    }
}
