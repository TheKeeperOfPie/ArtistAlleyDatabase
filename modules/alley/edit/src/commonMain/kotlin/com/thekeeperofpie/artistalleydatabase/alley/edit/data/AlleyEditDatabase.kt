package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistTable
import com.thekeeperofpie.artistalleydatabase.alley.data.toMerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageFileData
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallySummary
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.series.toSeriesInfo
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Instant
import kotlin.uuid.Uuid

@SingleIn(AppScope::class)
@Inject
class AlleyEditDatabase(
    private val artistEntryDao: ArtistEntryDao,
    private val merchEntryDao: MerchEntryDao,
    private val seriesEntryDao: SeriesEntryDao,
    private val stampRallyEntryDao: StampRallyEntryDao,
    private val remoteDatabase: AlleyEditRemoteDatabase,
) {
    suspend fun databaseCreate() = remoteDatabase.databaseCreate()

    // TODO: Failure result
    suspend fun loadArtists(dataYear: DataYear): List<ArtistSummary> =
        remoteDatabase.loadArtists(dataYear)

    suspend fun loadArtist(dataYear: DataYear, artistId: Uuid) =
        remoteDatabase.loadArtist(dataYear, artistId)

    suspend fun loadArtistWithFormMetadata(dataYear: DataYear, artistId: Uuid) =
        remoteDatabase.loadArtistWithFormMetadata(dataYear, artistId)

    suspend fun loadArtistHistory(dataYear: DataYear, artistId: Uuid) =
        remoteDatabase.loadArtistHistory(dataYear, artistId)

    suspend fun loadSeries(): Map<String, SeriesInfo> =
        (seriesEntryDao.getSeries().map { it.toSeriesInfo() } + remoteDatabase.loadSeries())
            .associateBy { it.id }

    suspend fun loadMerch(): Map<String, MerchInfo> {
        return (merchEntryDao.getMerch().map { it.toMerchInfo() } + remoteDatabase.loadMerch())
            .associateBy { it.name }
    }

    suspend fun loadTables(dataYear: DataYear): List<ArtistTable> = when (dataYear) {
        DataYear.ANIME_EXPO_2023,
        DataYear.ANIME_EXPO_2024,
        DataYear.ANIME_EXPO_2025,
        DataYear.ANIME_NYC_2024,
        DataYear.ANIME_NYC_2025,
            -> emptyList()
        DataYear.ANIME_EXPO_2026,
        DataYear.ANIME_NYC_2026 -> artistEntryDao.getTables(dataYear)
    }

    suspend fun saveArtist(
        dataYear: DataYear,
        initial: ArtistBackendEntry?,
        updated: ArtistBackendEntry,
    ) = remoteDatabase.saveArtist(dataYear, initial, updated)

    suspend fun deleteArtist(
        dataYear: DataYear,
        expected: ArtistBackendEntry,
    ) = remoteDatabase.deleteArtist(dataYear, expected)

    suspend fun fetchUploadImageUrls(
        dataYear: DataYear,
        artistId: Uuid?,
        artistImageData: List<ImageFileData>,
        stampRallyIdsToImageData: Map<String, List<ImageFileData>>,
    ) = remoteDatabase.fetchUploadImageUrls(
        dataYear = dataYear,
        artistId = artistId,
        artistImageData = artistImageData,
        stampRallyIdsToImageData = stampRallyIdsToImageData,
    )

    suspend fun saveSeries(
        initial: SeriesInfo?,
        updated: SeriesInfo,
    ): BackendRequest.SeriesSave.Response =
        remoteDatabase.saveSeries(initial, updated)

    suspend fun deleteSeries(expected: SeriesInfo) = remoteDatabase.deleteSeries(expected)

    suspend fun saveMerch(
        initial: MerchInfo?,
        updated: MerchInfo,
    ): BackendRequest.MerchSave.Response =
        remoteDatabase.saveMerch(initial, updated)

    suspend fun deleteMerch(expected: MerchInfo) = remoteDatabase.deleteMerch(expected)

    suspend fun generateFormLink(
        dataYear: DataYear,
        artistId: Uuid,
        forceRegenerate: Boolean,
    ): String? = remoteDatabase.generateFormLink(dataYear, artistId, forceRegenerate)

    suspend fun loadArtistFormQueue(dataYear: DataYear): List<ArtistFormQueueEntry> =
        remoteDatabase.loadArtistFormQueue(dataYear)

    suspend fun loadArtistFormQueueHistory(dataYear: DataYear): List<ArtistFormHistoryEntry> =
        remoteDatabase.loadArtistFormHistory(dataYear)

    suspend fun loadArtistWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
    ): BackendRequest.ArtistWithFormEntry.Response? =
        remoteDatabase.loadArtistWithFormEntry(dataYear, artistId)

    suspend fun loadArtistWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        formTimestamp: Instant,
    ): BackendRequest.ArtistWithHistoricalFormEntry.Response? =
        remoteDatabase.loadArtistWithHistoricalFormEntry(dataYear, artistId, formTimestamp)

    suspend fun saveArtistAndClearFormEntry(
        dataYear: DataYear,
        initial: ArtistBackendEntry,
        updated: ArtistBackendEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.ArtistCommitForm.Response = remoteDatabase.saveArtistAndClearFormEntry(
        dataYear = dataYear,
        initial = initial,
        updated = updated,
        formEntryTimestamp = formEntryTimestamp,
    )

    suspend fun fakeArtistFormLink(): String? = remoteDatabase.fakeArtistFormLink()
    suspend fun deleteFakeArtistData() = remoteDatabase.deleteFakeArtistData()

    suspend fun loadStampRallies(dataYear: DataYear): List<StampRallySummary> =
        remoteDatabase.loadStampRallies(dataYear)

    suspend fun loadStampRally(dataYear: DataYear, stampRallyId: String) =
        remoteDatabase.loadStampRally(dataYear, stampRallyId)

    suspend fun saveStampRally(
        dataYear: DataYear,
        initial: StampRallyBackendEntry?,
        updated: StampRallyBackendEntry,
    ) = remoteDatabase.saveStampRally(dataYear, initial, updated)

    suspend fun loadStampRallyHistory(dataYear: DataYear, stampRallyId: String) =
        remoteDatabase.loadStampRallyHistory(dataYear, stampRallyId)

    suspend fun deleteStampRally(
        dataYear: DataYear,
        expected: StampRallyBackendEntry,
    ) = remoteDatabase.deleteStampRally(dataYear, expected)

    suspend fun deleteStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        expected: StampRallyBackendEntry,
        formEntryTimestamp: Instant,
    ) = remoteDatabase.deleteStampRallyAndClearFormEntry(
        dataYear = dataYear,
        artistId = artistId,
        expected = expected,
        formEntryTimestamp = formEntryTimestamp,
    )

    suspend fun loadStampRallyFormQueue(): List<StampRallyFormQueueEntry> =
        remoteDatabase.loadStampRallyFormQueue()

    suspend fun loadStampRallyFormQueueHistory(): List<StampRallyFormHistoryEntry> =
        remoteDatabase.loadStampRallyFormHistory()

    suspend fun loadStampRallyWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
    ): BackendRequest.StampRallyWithFormEntry.Response? =
        remoteDatabase.loadStampRallyWithFormEntry(dataYear, artistId, stampRallyId)

    suspend fun loadStampRallyWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
        formTimestamp: Instant,
    ): BackendRequest.StampRallyWithHistoricalFormEntry.Response? =
        remoteDatabase.loadStampRallyWithHistoricalFormEntry(
            dataYear,
            artistId,
            stampRallyId,
            formTimestamp
        )

    suspend fun saveStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        initial: StampRallyBackendEntry?,
        updated: StampRallyBackendEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.StampRallyCommitForm.Response =
        remoteDatabase.saveStampRallyAndClearFormEntry(
            dataYear = dataYear,
            artistId = artistId,
            initial = initial,
            updated = updated,
            formEntryTimestamp = formEntryTimestamp,
        )

    suspend fun loadRemoteArtistData(dataYear: DataYear) =
        remoteDatabase.loadRemoteArtistData(dataYear)

    suspend fun loadRemoteArtistDataForDiff(dataYear: DataYear) =
        remoteDatabase.loadRemoteArtistDataForDiff(dataYear)

    suspend fun loadRemoteArtistData(dataYear: DataYear, id: ArtistRemoteEntry.Id) =
        remoteDatabase.loadRemoteArtistData(dataYear = dataYear, id = id)

    suspend fun loadRemoteArtistDataHistory(dataYear: DataYear) =
        remoteDatabase.loadRemoteArtistDataHistory(dataYear)

    suspend fun loadRemoteArtistDataHistory(
        dataYear: DataYear,
        id: ArtistRemoteEntry.Id,
        timestamp: Instant?,
    ) = remoteDatabase.loadRemoteArtistDataHistory(
        dataYear = dataYear,
        id = id,
        timestamp = timestamp,
    )

    suspend fun submitRemoteArtistData(dataYear: DataYear, data: List<ArtistRemoteEntry>) =
        remoteDatabase.submitRemoteArtistData(dataYear, data)

    suspend fun saveRemoteArtistData(
        dataYear: DataYear,
        initial: ArtistBackendEntry?,
        updated: ArtistBackendEntry,
        entry: ArtistRemoteEntry,
        isHistory: Boolean,
    ): BackendRequest.SaveRemoteArtistData.Response = remoteDatabase.saveRemoteArtistData(
        dataYear = dataYear,
        initial = initial,
        updated = updated,
        entry = entry,
        isHistory = isHistory,
    )

    suspend fun queueArtistCatalog(dataYear: DataYear, artistId: Uuid, booth: String, link: String?) =
        remoteDatabase.queueArtistCatalog(dataYear, artistId, booth, link)

    suspend fun loadArtistCatalogsQueue(dataYear: DataYear) =
        remoteDatabase.loadArtistCatalogsQueue(dataYear)

    suspend fun deleteStampRallyQueueEntry(dataYear: DataYear, link: String) =
        remoteDatabase.deleteStampRallyQueueEntry(dataYear, link)

    suspend fun loadStampRalliesQueue(dataYear: DataYear) =
        remoteDatabase.loadStampRalliesQueue(dataYear)
}
