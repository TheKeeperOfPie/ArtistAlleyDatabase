package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageFileData
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyBackendEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.uuid.Uuid

@SingleIn(AppScope::class)
@Inject
class AlleyFormDatabase(
    private val remoteDatabase: AlleyFormRemoteDatabase,
) {
    suspend fun loadArtist(dataYear: DataYear) = remoteDatabase.loadArtist(dataYear)

    suspend fun saveArtist(
        dataYear: DataYear,
        beforeArtist: ArtistBackendEntry,
        afterArtist: ArtistBackendEntry,
        beforeStampRallies: List<StampRallyBackendEntry>,
        afterStampRallies: List<StampRallyBackendEntry>,
        deletedRallyIds: List<String>,
        formNotes: String,
    ) = remoteDatabase.saveArtist(
        dataYear = dataYear,
        beforeArtist = beforeArtist,
        afterArtist = afterArtist,
        beforeStampRallies = beforeStampRallies,
        afterStampRallies = afterStampRallies,
        deletedRallyIds = deletedRallyIds,
        formNotes = formNotes,
    )

    suspend fun fetchUploadImageUrls(
        dataYear: DataYear,
        artistId: Uuid,
        artistImageData: List<ImageFileData>,
        stampRallyIdsToImageData: Map<String, List<ImageFileData>>,
    ) = remoteDatabase.fetchUploadImageUrls(
        dataYear = dataYear,
        artistId = artistId,
        artistImageData = artistImageData,
        stampRallyIdsToImageData = stampRallyIdsToImageData,
    )
}
