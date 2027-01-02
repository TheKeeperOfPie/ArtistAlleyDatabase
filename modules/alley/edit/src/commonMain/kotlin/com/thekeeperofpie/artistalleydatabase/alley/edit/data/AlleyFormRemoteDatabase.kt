package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageFileData
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendFormRequest
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import kotlin.uuid.Uuid

expect class AlleyFormRemoteDatabase {

    suspend fun loadArtist(dataYear: DataYear): BackendFormRequest.Artist.Response?

    suspend fun saveArtist(
        dataYear: DataYear,
        beforeArtist: ArtistBackendEntry,
        afterArtist: ArtistBackendEntry,
        beforeStampRallies: List<StampRallyBackendEntry>,
        afterStampRallies: List<StampRallyBackendEntry>,
        deletedRallyIds: List<String>,
        formNotes: String,
    ): BackendFormRequest.ArtistSave.Response

    suspend fun fetchUploadImageUrls(
        dataYear: DataYear,
        artistId: Uuid,
        artistImageData: List<ImageFileData>,
        stampRallyIdsToImageData: Map<String, List<ImageFileData>>,
    ): BackendFormRequest.UploadImageUrls.Response
}
