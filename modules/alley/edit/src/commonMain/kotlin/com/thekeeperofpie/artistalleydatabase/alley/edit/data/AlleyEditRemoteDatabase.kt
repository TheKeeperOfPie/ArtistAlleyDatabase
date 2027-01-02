package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageFileData
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallySummary
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.LastViewedEvent
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

expect class AlleyEditRemoteDatabase {
    internal suspend fun lastViewedUpdates(
        instanceId: Uuid,
        events: Flow<LastViewedEvent>,
        onEvent: (LastViewedEvent) -> Unit,
    )

    suspend fun databaseCreate()

    suspend fun loadArtist(dataYear: DataYear, artistId: Uuid): ArtistBackendEntry?
    suspend fun loadArtistWithFormMetadata(
        dataYear: DataYear,
        artistId: Uuid,
    ): BackendRequest.ArtistWithFormMetadata.Response?

    suspend fun loadArtistHistory(dataYear: DataYear, artistId: Uuid): List<ArtistHistoryEntry>
    suspend fun loadArtists(dataYear: DataYear): List<ArtistSummary>
    suspend fun saveArtist(
        dataYear: DataYear,
        initial: ArtistBackendEntry?,
        updated: ArtistBackendEntry,
    ): BackendRequest.ArtistSave.Response

    suspend fun deleteArtist(
        dataYear: DataYear,
        expected: ArtistBackendEntry,
    ): BackendRequest.ArtistDelete.Response

    suspend fun fetchUploadImageUrls(
        dataYear: DataYear,
        artistId: Uuid?,
        artistImageData: List<ImageFileData>,
        stampRallyIdsToImageData: Map<String, List<ImageFileData>>,
    ): BackendRequest.UploadImageUrls.Response

    suspend fun loadSeries(): List<SeriesInfo>
    suspend fun saveSeries(
        initial: SeriesInfo?,
        updated: SeriesInfo,
    ): BackendRequest.SeriesSave.Response

    suspend fun deleteSeries(expected: SeriesInfo): BackendRequest.SeriesDelete.Response

    suspend fun loadMerch(): List<MerchInfo>
    suspend fun saveMerch(
        initial: MerchInfo?,
        updated: MerchInfo,
    ): BackendRequest.MerchSave.Response

    suspend fun deleteMerch(expected: MerchInfo): BackendRequest.MerchDelete.Response

    suspend fun generateFormLink(
        dataYear: DataYear,
        artistId: Uuid,
        forceRegenerate: Boolean,
    ): String?

    suspend fun loadArtistFormQueue(dataYear: DataYear): List<ArtistFormQueueEntry>
    suspend fun loadArtistFormHistory(dataYear: DataYear): List<ArtistFormHistoryEntry>
    suspend fun loadArtistWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
    ): BackendRequest.ArtistWithFormEntry.Response?

    suspend fun loadArtistWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        formTimestamp: Instant,
    ): BackendRequest.ArtistWithHistoricalFormEntry.Response?

    suspend fun saveArtistAndClearFormEntry(
        dataYear: DataYear,
        initial: ArtistBackendEntry,
        updated: ArtistBackendEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.ArtistCommitForm.Response

    suspend fun fakeArtistFormLink(): String?
    suspend fun deleteFakeArtistData()

    suspend fun loadStampRallies(dataYear: DataYear): List<StampRallySummary>
    suspend fun loadStampRally(dataYear: DataYear, stampRallyId: String): StampRallyBackendEntry?
    suspend fun loadStampRallyHistory(
        dataYear: DataYear,
        stampRallyId: String,
    ): List<StampRallyHistoryEntry>

    suspend fun saveStampRally(
        dataYear: DataYear,
        initial: StampRallyBackendEntry?,
        updated: StampRallyBackendEntry,
    ): BackendRequest.StampRallySave.Response

    suspend fun deleteStampRally(
        dataYear: DataYear,
        expected: StampRallyBackendEntry,
    ): BackendRequest.StampRallyDelete.Response

    suspend fun deleteStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        expected: StampRallyBackendEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.StampRallyDeleteFromForm.Response

    suspend fun loadStampRallyFormQueue(): List<StampRallyFormQueueEntry>
    suspend fun loadStampRallyFormHistory(): List<StampRallyFormHistoryEntry>

    suspend fun loadStampRallyWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
    ): BackendRequest.StampRallyWithFormEntry.Response?

    suspend fun loadStampRallyWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
        formTimestamp: Instant,
    ): BackendRequest.StampRallyWithHistoricalFormEntry.Response?

    suspend fun saveStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        initial: StampRallyBackendEntry?,
        updated: StampRallyBackendEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.StampRallyCommitForm.Response

    suspend fun loadRemoteArtistData(dataYear: DataYear): List<ArtistRemoteSummary>
    suspend fun loadRemoteArtistDataForDiff(dataYear: DataYear): Map<ArtistRemoteEntry.Id, ArtistRemoteEntry>
    suspend fun loadRemoteArtistData(
        dataYear: DataYear,
        id: ArtistRemoteEntry.Id,
    ): ArtistRemoteEntry?

    suspend fun loadRemoteArtistDataHistory(dataYear: DataYear): List<ArtistRemoteSummary>
    suspend fun loadRemoteArtistDataHistory(
        dataYear: DataYear,
        id: ArtistRemoteEntry.Id,
        timestamp: Instant?,
    ): ArtistRemoteEntry?

    suspend fun submitRemoteArtistData(dataYear: DataYear, data: List<ArtistRemoteEntry>)
    suspend fun saveRemoteArtistData(
        dataYear: DataYear,
        initial: ArtistBackendEntry?,
        updated: ArtistBackendEntry,
        entry: ArtistRemoteEntry,
        isHistory: Boolean,
    ): BackendRequest.SaveRemoteArtistData.Response

    suspend fun queueArtistCatalog(dataYear: DataYear, artistId: Uuid, booth: String, link: String?)
    suspend fun loadArtistCatalogsQueue(dataYear: DataYear): List<Triple<Uuid, String, String>>

    suspend fun queueStampRally(dataYear: DataYear, link: String, booths: Set<String>)
    suspend fun deleteStampRallyQueueEntry(dataYear: DataYear, link: String)
    suspend fun loadStampRalliesQueue(dataYear: DataYear): List<StampRallyQueueEntry>
}
