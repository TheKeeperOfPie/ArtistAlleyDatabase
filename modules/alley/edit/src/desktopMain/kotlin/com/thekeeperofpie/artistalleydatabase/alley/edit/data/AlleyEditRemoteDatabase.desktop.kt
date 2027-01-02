package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptographyKeys
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistEntryDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageFileData
import com.thekeeperofpie.artistalleydatabase.alley.models.ListDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyEntryDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.models.toArtistSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.toStampRallySummary
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyEntryDao
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.LastViewedEvent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

@SingleIn(AppScope::class)
@Inject
actual class AlleyEditRemoteDatabase(
    private val artistEntryDao: ArtistEntryDao,
    private val stampRallyEntryDao: StampRallyEntryDao,
) {
    private val artistsByDataYearAndId =
        mutableMapOf<DataYear, MutableMap<String, ArtistDatabaseEntry.Impl>>()
    private val artistHistoryByDataYearAndId =
        mutableMapOf<DataYear, MutableMap<String, MutableList<ArtistHistoryEntry>>>()

    private val series = mutableMapOf<Uuid, SeriesInfo>()
    private val merch = mutableMapOf<Uuid, MerchInfo>()

    private val stampRalliesByDataYearAndId =
        mutableMapOf<DataYear, MutableMap<String, StampRallyDatabaseEntry>>()
    private val stampRallyHistoryByDataYearAndId =
        mutableMapOf<DataYear, MutableMap<String, MutableList<StampRallyHistoryEntry>>>()

    internal val artistKeys = mutableMapOf<Uuid, AlleyCryptographyKeys>()
    internal val artistFormQueue = mutableMapOf<Uuid, ArtistFormSubmission>()
    internal val artistFormHistory = mutableListOf<ArtistFormSubmission>()

    internal val stampRallyFormQueue = mutableMapOf<Pair<Uuid, String>, StampRallyFormSubmission>()
    internal val stampRallyFormHistory = mutableListOf<StampRallyFormSubmission>()

    private var fakeArtistPrivateKey: String? = null

    private var remoteArtistData = mutableMapOf<DataYear, List<ArtistRemoteEntry>>()
    private var remoteArtistDataHistory = mutableMapOf<DataYear, List<ArtistRemoteEntry>>()

    private var artistCatalogsQueue =
        mutableMapOf<DataYear, MutableList<Triple<Uuid, String, String>>>()
    private var stampRallyLinksQueue = mutableMapOf<DataYear, MutableList<StampRallyQueueEntry>>()

    private val simulatedLatency = 1.seconds

    internal actual suspend fun lastViewedUpdates(
        instanceId: Uuid,
        events: Flow<LastViewedEvent>,
        onEvent: (LastViewedEvent) -> Unit,
    ) {
        // TODO
    }

    actual suspend fun databaseCreate(): Unit = Unit

    actual suspend fun loadArtist(dataYear: DataYear, artistId: Uuid): ArtistDatabaseEntry.Impl? {
        simulateLatency()
        return artistsByDataYearAndId[dataYear]?.get(artistId.toString())
            ?: artistEntryDao.getEntry(dataYear, artistId.toString())
                .firstOrNull()
                ?.artist
                ?.databaseEntry
    }

    actual suspend fun loadArtistWithFormMetadata(
        dataYear: DataYear,
        artistId: Uuid,
    ): BackendRequest.ArtistWithFormMetadata.Response? {
        simulateLatency()
        return artistsByDataYearAndId[dataYear]?.get(artistId.toString())?.let {
            BackendRequest.ArtistWithFormMetadata.Response(
                artist = it,
                hasPendingFormSubmission = artistFormQueue[artistId] != null,
                hasFormLink = artistKeys[artistId] != null,
            )
        }
    }

    actual suspend fun loadArtistHistory(
        dataYear: DataYear,
        artistId: Uuid,
    ): List<ArtistHistoryEntry> =
        artistHistoryByDataYearAndId[dataYear]?.get(artistId.toString()).orEmpty()
            .sortedByDescending { it.timestamp }

    actual suspend fun loadArtists(dataYear: DataYear) =
        artistsByDataYearAndId[dataYear]?.values.orEmpty().toList().map { it.toArtistSummary() }

    actual suspend fun saveArtist(
        dataYear: DataYear,
        initial: ArtistDatabaseEntry.Impl?,
        updated: ArtistDatabaseEntry.Impl,
    ): BackendRequest.ArtistSave.Response = saveArtist(dataYear, initial, updated, null, null)

    private suspend fun saveArtist(
        dataYear: DataYear,
        initial: ArtistDatabaseEntry.Impl?,
        updated: ArtistDatabaseEntry.Impl,
        formTimestamp: Instant?,
        remoteTimestamp: Instant?,
    ): BackendRequest.ArtistSave.Response {
        simulateLatency()
        val oldArtist = loadArtist(dataYear, Uuid.parse(updated.id))
        if (oldArtist != null && oldArtist != initial) {
            return BackendRequest.ArtistSave.Response.Outdated(oldArtist)
        }
        val historyEntry = ArtistHistoryEntry.create(
            before = oldArtist,
            after = updated,
            formTimestamp = formTimestamp,
            remoteTimestamp = remoteTimestamp,
        ).copy(lastEditor = "local")
        artistHistoryByDataYearAndId.getOrPut(dataYear) { mutableMapOf() }
            .getOrPut(updated.id) { mutableListOf() }
            .add(historyEntry)
        artistsByDataYearAndId.getOrPut(dataYear) { mutableMapOf() }[updated.id] = updated
        return BackendRequest.ArtistSave.Response.Success
    }

    actual suspend fun deleteArtist(
        dataYear: DataYear,
        expected: ArtistDatabaseEntry.Impl,
    ): BackendRequest.ArtistDelete.Response {
        val artistId = Uuid.parse(expected.id)
        val currentArtist = loadArtist(dataYear, artistId)
        if (expected != currentArtist) {
            return BackendRequest.ArtistDelete.Response.Outdated(currentArtist)
        }

        artistsByDataYearAndId[dataYear]?.remove(expected.id)
        return BackendRequest.ArtistDelete.Response.Success
    }

    actual suspend fun fetchUploadImageUrls(
        dataYear: DataYear,
        artistId: Uuid?,
        artistImageData: List<ImageFileData>,
        stampRallyIdsToImageData: Map<String, List<ImageFileData>>,
    ): BackendRequest.UploadImageUrls.Response =
        BackendRequest.UploadImageUrls.Response.Success(emptyMap(), emptyMap())

    actual suspend fun loadSeries(): List<SeriesInfo> = series.values.toList()

    actual suspend fun saveSeries(
        initial: SeriesInfo?,
        updated: SeriesInfo,
    ): BackendRequest.SeriesSave.Response {
        simulateLatency()
        val existing = initial?.uuid?.let { series[it] }
        if (existing != null && existing != initial) {
            return BackendRequest.SeriesSave.Response.Outdated(existing)
        }
        series[updated.uuid] = updated
        return BackendRequest.SeriesSave.Response.Success
    }

    actual suspend fun deleteSeries(expected: SeriesInfo): BackendRequest.SeriesDelete.Response {
        val currentSeries = series[expected.uuid]
        if (expected != currentSeries) {
            return BackendRequest.SeriesDelete.Response.Outdated(currentSeries)
        }

        series.remove(expected.uuid)
        return BackendRequest.SeriesDelete.Response.Success
    }

    actual suspend fun loadMerch(): List<MerchInfo> = merch.values.toList()

    actual suspend fun saveMerch(
        initial: MerchInfo?,
        updated: MerchInfo,
    ): BackendRequest.MerchSave.Response {
        simulateLatency()
        val existing = initial?.uuid?.let { merch[it] }
        if (existing != null && existing != initial) {
            return BackendRequest.MerchSave.Response.Outdated(existing)
        }
        merch[updated.uuid] = updated
        return BackendRequest.MerchSave.Response.Success
    }

    actual suspend fun deleteMerch(expected: MerchInfo): BackendRequest.MerchDelete.Response {
        val currentMerch = merch[expected.uuid]
        if (expected != currentMerch) {
            return BackendRequest.MerchDelete.Response.Outdated(currentMerch)
        }

        merch.remove(expected.uuid)
        return BackendRequest.MerchDelete.Response.Success
    }

    actual suspend fun generateFormLink(
        dataYear: DataYear,
        artistId: Uuid,
        forceRegenerate: Boolean,
    ): String? {
        simulateLatency()
        if (artistKeys[artistId] != null && !forceRegenerate) return null
        val keys = AlleyCryptography.generate()
        artistKeys[artistId] = keys

        if (artistId == AlleyCryptography.FAKE_ARTIST_ID) {
            fakeArtistPrivateKey = keys.privateKey
        }

        return "localhost://form?${AlleyCryptography.ACCESS_KEY_PARAM}=${keys.privateKey}"
    }

    actual suspend fun loadArtistFormQueue(dataYear: DataYear): List<ArtistFormQueueEntry> =
        artistFormQueue.values.map {
            ArtistFormQueueEntry(
                artistId = Uuid.parse(it.after.id),
                booth = it.after.booth?.ifBlank { null } ?: it.before.booth,
                name = it.after.name.ifBlank { null } ?: it.before.name,
            )
        }

    actual suspend fun loadArtistFormHistory(dataYear: DataYear): List<ArtistFormHistoryEntry> =
        artistFormHistory.map {
            ArtistFormHistoryEntry(
                artistId = Uuid.parse(it.after.id),
                booth = it.after.booth?.ifBlank { null } ?: it.before.booth,
                name = it.after.name.ifBlank { null } ?: it.before.name,
                timestamp = it.timestamp,
            )
        }

    actual suspend fun loadArtistWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
    ): BackendRequest.ArtistWithFormEntry.Response? {
        val formSubmission = artistFormQueue[artistId] ?: return null
        return BackendRequest.ArtistWithFormEntry.Response(
            artist = loadArtist(dataYear, artistId) ?: return null,
            formDiff = formSubmission.toArtistEntryDiff(),
        )
    }

    actual suspend fun loadArtistWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        formTimestamp: Instant,
    ): BackendRequest.ArtistWithHistoricalFormEntry.Response? {
        val formSubmission =
            findArtistFormHistoryEntry(dataYear, artistId, formTimestamp) ?: return null
        return BackendRequest.ArtistWithHistoricalFormEntry.Response(
            artist = loadArtist(dataYear, artistId) ?: return null,
            formDiff = formSubmission.toArtistEntryDiff(),
        )
    }

    actual suspend fun saveArtistAndClearFormEntry(
        dataYear: DataYear,
        initial: ArtistDatabaseEntry.Impl,
        updated: ArtistDatabaseEntry.Impl,
        formEntryTimestamp: Instant,
    ): BackendRequest.ArtistCommitForm.Response {
        val artistId = Uuid.parse(updated.id)
        if (artistFormQueue[artistId]?.timestamp == formEntryTimestamp ||
            findArtistFormHistoryEntry(dataYear, artistId, formEntryTimestamp) != null
        ) {
            saveArtist(
                dataYear = dataYear,
                initial = initial,
                updated = updated.copy(verifiedArtist = true),
                formTimestamp = formEntryTimestamp,
                remoteTimestamp = null,
            )
            artistFormQueue.remove(artistId)?.let {
                artistFormHistory += it
            }
        }
        return BackendRequest.ArtistCommitForm.Response.Success
    }

    actual suspend fun fakeArtistFormLink() =
        fakeArtistPrivateKey?.let { "localhost://form/artist?${AlleyCryptography.ACCESS_KEY_PARAM}=$it" }

    actual suspend fun deleteFakeArtistData() {
        fakeArtistPrivateKey = null
        artistKeys.remove(AlleyCryptography.FAKE_ARTIST_ID)
        artistFormHistory.removeIf { it.before.id == AlleyCryptography.FAKE_ARTIST_ID.toString() }
        artistFormQueue.remove(AlleyCryptography.FAKE_ARTIST_ID)
    }

    actual suspend fun loadStampRallies(dataYear: DataYear) =
        stampRalliesByDataYearAndId[dataYear]?.values.orEmpty().toList()
            .map { it.toStampRallySummary() }

    actual suspend fun loadStampRally(
        dataYear: DataYear,
        stampRallyId: String,
    ): StampRallyDatabaseEntry? {
        simulateLatency()
        return stampRalliesByDataYearAndId[dataYear]?.get(stampRallyId)
            ?: stampRallyEntryDao.getEntry(dataYear, stampRallyId)
                ?.stampRally
    }

    actual suspend fun loadStampRallyHistory(
        dataYear: DataYear,
        stampRallyId: String,
    ): List<StampRallyHistoryEntry> =
        stampRallyHistoryByDataYearAndId[dataYear]?.get(stampRallyId).orEmpty()
            .sortedByDescending { it.timestamp }

    actual suspend fun saveStampRally(
        dataYear: DataYear,
        initial: StampRallyDatabaseEntry?,
        updated: StampRallyDatabaseEntry,
    ): BackendRequest.StampRallySave.Response = saveStampRally(dataYear, initial, updated, null)

    actual suspend fun deleteStampRally(
        dataYear: DataYear,
        expected: StampRallyDatabaseEntry,
    ): BackendRequest.StampRallyDelete.Response {
        val stampRallyId = expected.id
        val currentStampRally = loadStampRally(dataYear, stampRallyId)
        if (expected != currentStampRally) {
            return BackendRequest.StampRallyDelete.Response.Outdated(currentStampRally)
        }

        stampRalliesByDataYearAndId[dataYear]?.remove(expected.id)
        return BackendRequest.StampRallyDelete.Response.Success
    }

    actual suspend fun deleteStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        expected: StampRallyDatabaseEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.StampRallyDeleteFromForm.Response {
        val stampRallyId = expected.id
        val currentStampRally = loadStampRally(dataYear, stampRallyId)
        if (expected != currentStampRally) {
            return BackendRequest.StampRallyDeleteFromForm.Response.Outdated(currentStampRally)
        }

        if (stampRallyFormQueue[artistId to stampRallyId]?.timestamp == formEntryTimestamp ||
            findStampRallyFormHistoryEntry(
                dataYear = dataYear,
                artistId = artistId,
                stampRallyId = stampRallyId,
                formTimestamp = formEntryTimestamp,
            ) != null
        ) {
            stampRallyFormQueue.remove(artistId to stampRallyId)?.let {
                stampRallyFormHistory += it
            }

            stampRalliesByDataYearAndId[dataYear]?.remove(expected.id)
        }
        return BackendRequest.StampRallyDeleteFromForm.Response.Success
    }

    actual suspend fun loadStampRallyFormQueue(): List<StampRallyFormQueueEntry> =
        stampRallyFormQueue.values.map {
            StampRallyFormQueueEntry(
                artistId = it.artistId,
                stampRallyId = it.stampRallyId,
                hostTable = it.after?.hostTable?.ifBlank { null } ?: it.before?.hostTable,
                fandom = it.after?.fandom?.ifBlank { null } ?: it.before?.fandom,
            )
        }

    actual suspend fun loadStampRallyFormHistory(): List<StampRallyFormHistoryEntry> =
        stampRallyFormHistory.map {
            StampRallyFormHistoryEntry(
                artistId = it.artistId,
                stampRallyId = it.stampRallyId,
                hostTable = it.after?.hostTable?.ifBlank { null } ?: it.before?.hostTable,
                fandom = it.after?.fandom?.ifBlank { null } ?: it.before?.fandom,
                timestamp = it.timestamp,
            )
        }

    private suspend fun saveStampRally(
        dataYear: DataYear,
        initial: StampRallyDatabaseEntry?,
        updated: StampRallyDatabaseEntry,
        formTimestamp: Instant?,
    ): BackendRequest.StampRallySave.Response {
        simulateLatency()
        val oldStampRally = loadStampRally(dataYear, updated.id)
        if (oldStampRally != null && oldStampRally != initial) {
            return BackendRequest.StampRallySave.Response.Outdated(oldStampRally)
        }
        val historyEntry = StampRallyHistoryEntry.create(oldStampRally, updated, formTimestamp)
            .copy(lastEditor = "local")
        stampRallyHistoryByDataYearAndId.getOrPut(dataYear) { mutableMapOf() }
            .getOrPut(updated.id) { mutableListOf() }
            .add(historyEntry)
        stampRalliesByDataYearAndId.getOrPut(dataYear) { mutableMapOf() }[updated.id] = updated
        return BackendRequest.StampRallySave.Response.Success
    }


    actual suspend fun loadStampRallyWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
    ): BackendRequest.StampRallyWithFormEntry.Response? {
        val formSubmission = stampRallyFormQueue[artistId to stampRallyId] ?: return null
        return BackendRequest.StampRallyWithFormEntry.Response(
            stampRally = loadStampRally(dataYear, stampRallyId),
            formDiff = formSubmission.toStampRallyEntryDiff(),
        )
    }

    actual suspend fun loadStampRallyWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
        formTimestamp: Instant,
    ): BackendRequest.StampRallyWithHistoricalFormEntry.Response? {
        val formSubmission =
            findStampRallyFormHistoryEntry(dataYear, artistId, stampRallyId, formTimestamp)
                ?: return null
        return BackendRequest.StampRallyWithHistoricalFormEntry.Response(
            stampRally = loadStampRally(dataYear, stampRallyId) ?: return null,
            formDiff = formSubmission.toStampRallyEntryDiff(),
        )
    }

    actual suspend fun saveStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        initial: StampRallyDatabaseEntry?,
        updated: StampRallyDatabaseEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.StampRallyCommitForm.Response {
        val stampRallyId = updated.id
        val currentStampRally = loadStampRally(dataYear, stampRallyId)
        if (currentStampRally != null && initial != currentStampRally) {
            return BackendRequest.StampRallyCommitForm.Response.Outdated(currentStampRally)
        }
        if (stampRallyFormQueue[artistId to stampRallyId]?.timestamp == formEntryTimestamp ||
            findStampRallyFormHistoryEntry(
                dataYear,
                artistId,
                stampRallyId,
                formEntryTimestamp
            ) != null
        ) {
            saveStampRally(
                dataYear = dataYear,
                initial = initial,
                updated = updated,
                formTimestamp = formEntryTimestamp,
            )
            stampRallyFormQueue.remove(artistId to stampRallyId)?.let {
                stampRallyFormHistory += it
            }
        }
        return BackendRequest.StampRallyCommitForm.Response.Success
    }

    actual suspend fun loadRemoteArtistData(dataYear: DataYear): List<ArtistRemoteSummary> =
        remoteArtistData[dataYear]
            ?.map {
                ArtistRemoteSummary(
                    confirmedId = it.confirmedId,
                    booth = it.booth,
                    name = it.name,
                    timestamp = it.timestamp,
                )
            }
            .orEmpty()

    actual suspend fun loadRemoteArtistDataForDiff(
        dataYear: DataYear,
    ): Map<ArtistRemoteEntry.Id, ArtistRemoteEntry> =
        remoteArtistDataHistory[dataYear]
            ?.groupBy { it.id }
            ?.mapValues { it.value.maxBy { it.timestamp } }
            .orEmpty() +
                remoteArtistData[dataYear]?.associateBy { it.id }.orEmpty()

    actual suspend fun loadRemoteArtistData(
        dataYear: DataYear,
        id: ArtistRemoteEntry.Id,
    ): ArtistRemoteEntry? = remoteArtistData[dataYear]?.find { it.id == id }

    actual suspend fun loadRemoteArtistDataHistory(dataYear: DataYear): List<ArtistRemoteSummary> =
        remoteArtistDataHistory[dataYear]
            ?.groupBy { it.booth to it.name }
            ?.map {
                val entry = it.value.maxBy { it.timestamp }
                ArtistRemoteSummary(
                    confirmedId = entry.confirmedId,
                    booth = it.key.first,
                    name = it.key.second,
                    timestamp = entry.timestamp,
                )
            }
            .orEmpty()

    actual suspend fun loadRemoteArtistDataHistory(
        dataYear: DataYear,
        id: ArtistRemoteEntry.Id,
        timestamp: Instant?,
    ): ArtistRemoteEntry? =
        if (timestamp == null) {
            remoteArtistDataHistory[dataYear]
                ?.groupBy { it.booth to it.name }
                ?.asSequence()
                ?.map { it.value.maxBy { it.timestamp } }
                ?.find { it.id == id }
        } else {
            remoteArtistDataHistory[dataYear]?.find { it.id == id && it.timestamp == timestamp }
        }

    actual suspend fun submitRemoteArtistData(dataYear: DataYear, data: List<ArtistRemoteEntry>) {
        remoteArtistData[dataYear] = data
    }

    actual suspend fun saveRemoteArtistData(
        dataYear: DataYear,
        initial: ArtistDatabaseEntry.Impl?,
        updated: ArtistDatabaseEntry.Impl,
        entry: ArtistRemoteEntry,
        isHistory: Boolean,
    ): BackendRequest.SaveRemoteArtistData.Response {
        when (val artistSaveResponse = saveArtist(
            dataYear = dataYear,
            initial = initial,
            updated = updated,
            formTimestamp = null,
            remoteTimestamp = entry.timestamp,
        )) {
            is BackendRequest.ArtistSave.Response.Failed ->
                return BackendRequest.SaveRemoteArtistData.Response.Failed(
                    artistSaveResponse.errorMessage
                )
            is BackendRequest.ArtistSave.Response.Outdated ->
                return BackendRequest.SaveRemoteArtistData.Response.Outdated(
                    artistSaveResponse.current
                )
            BackendRequest.ArtistSave.Response.Success -> Unit
        }
        remoteArtistData[dataYear]
            ?.minus(entry)
            ?.let { remoteArtistData[dataYear] = it }

        if (!isHistory) {
            remoteArtistDataHistory[dataYear] =
                remoteArtistDataHistory[dataYear].orEmpty() +
                        entry.copy(confirmedId = Uuid.parse(updated.id))
        }

        return BackendRequest.SaveRemoteArtistData.Response.Success
    }

    actual suspend fun queueArtistCatalog(
        dataYear: DataYear,
        artistId: Uuid,
        booth: String,
        link: String?,
    ) {
        val list = artistCatalogsQueue.getOrPut(dataYear) { mutableListOf() }
        if (link == null) {
            list.removeIf { it.first == artistId }
        } else {
            list.add(Triple(artistId, booth, link))
        }
    }

    actual suspend fun loadArtistCatalogsQueue(dataYear: DataYear): List<Triple<Uuid, String, String>> =
        artistCatalogsQueue[dataYear]?.toList().orEmpty()

    actual suspend fun queueStampRally(dataYear: DataYear, link: String, booths: Set<String>) {
        val list = stampRallyLinksQueue.getOrPut(dataYear) { mutableListOf() }
        list.add(StampRallyQueueEntry(link = link, booths = booths))
    }

    actual suspend fun deleteStampRallyQueueEntry(dataYear: DataYear, link: String) {
        val list = stampRallyLinksQueue.getOrPut(dataYear) { mutableListOf() }
        list.removeIf { it.link == link }
    }

    actual suspend fun loadStampRalliesQueue(dataYear: DataYear): List<StampRallyQueueEntry> =
        stampRallyLinksQueue[dataYear]?.toList().orEmpty()

    private suspend fun simulateLatency() = delay(simulatedLatency)

    private fun findArtistFormHistoryEntry(
        dataYear: DataYear,
        artistId: Uuid,
        formTimestamp: Instant,
    ) =
        artistFormHistory.find {
            it.after.year == dataYear &&
                    it.after.id == artistId.toString() &&
                    it.timestamp == formTimestamp
        }

    private fun findStampRallyFormHistoryEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
        formTimestamp: Instant,
    ) = stampRallyFormHistory.find {
        it.after?.year == dataYear &&
                it.artistId == artistId &&
                it.after.id == stampRallyId &&
                it.timestamp == formTimestamp
    }

    internal data class ArtistFormSubmission(
        val before: ArtistDatabaseEntry.Impl,
        val after: ArtistDatabaseEntry.Impl,
        val formNotes: String,
        val timestamp: Instant = Clock.System.now(),
    ) {
        fun toArtistEntryDiff() = ArtistEntryDiff(
            images = ListDiff.diffList(
                previous = before.images,
                next = after.images,
                diffBy = { it.name },
            ),
            profileImage = after.profileImage.takeIf { it?.name != before.profileImage?.name },
            booth = after.booth.orEmpty().takeIf { it != before.booth.orEmpty() },
            name = after.name.takeIf { it != before.name },
            summary = after.summary.orEmpty().takeIf { it != before.summary.orEmpty() },
            notes = after.notes.orEmpty().takeIf { it != before.notes.orEmpty() },
            socialLinks = ListDiff.diffList(before.socialLinks, after.socialLinks),
            storeLinks = ListDiff.diffList(before.storeLinks, after.storeLinks),
            portfolioLinks = ListDiff.diffList(
                before.portfolioLinks,
                after.portfolioLinks,
            ),
            catalogLinks = ListDiff.diffList(before.catalogLinks, after.catalogLinks),
            commissions = ListDiff.diffList(before.commissions, after.commissions),
            seriesInferred = ListDiff.diffList(
                before.seriesInferred,
                after.seriesInferred,
            ),
            seriesInferredIds = ListDiff.diffList(
                before.seriesInferredIds,
                after.seriesInferredIds,
            ),
            seriesConfirmed =
                ListDiff.diffList(before.seriesConfirmed, after.seriesConfirmed),
            seriesConfirmedIds = ListDiff.diffList(
                before.seriesConfirmedIds,
                after.seriesConfirmedIds,
            ),
            merchInferred = ListDiff.diffList(before.merchInferred, after.merchInferred),
            merchInferredIds = ListDiff.diffList(before.merchInferredIds, after.merchInferredIds),
            merchConfirmed = ListDiff.diffList(
                before.merchConfirmed,
                after.merchConfirmed,
            ),
            merchConfirmedIds = ListDiff.diffList(
                before.merchConfirmedIds,
                after.merchConfirmedIds,
            ),
            formNotes = formNotes,
            timestamp = timestamp,
        )
    }

    internal data class StampRallyFormSubmission(
        val artistId: Uuid,
        val stampRallyId: String,
        val before: StampRallyDatabaseEntry?,
        val after: StampRallyDatabaseEntry?,
        val timestamp: Instant = Clock.System.now(),
    ) {
        fun toStampRallyEntryDiff(): StampRallyEntryDiff {
            return if (after == null) {
                StampRallyEntryDiff(
                    images = null,
                    id = stampRallyId,
                    fandom = null,
                    tables = null,
                    startTables = null,
                    endTables = null,
                    links = null,
                    tableMin = null,
                    prize = null,
                    prizeLimit = null,
                    prizeMerch = null,
                    series = null,
                    merch = null,
                    notes = null,
                    deleted = true,
                    timestamp = timestamp,
                )
            } else {
                StampRallyEntryDiff(
                    images = ListDiff.diffList(
                        previous = before?.images,
                        next = after.images,
                        diffBy = { it.name },
                    ),
                    id = stampRallyId,
                    fandom = after.fandom.takeIf { it != before?.fandom.orEmpty() },
                    tables = ListDiff.diffList(before?.tables, after.tables),
                    startTables = ListDiff.diffSet(before?.startTables, after.startTables),
                    endTables = ListDiff.diffSet(before?.endTables, after.endTables),
                    links = ListDiff.diffList(before?.links, after.links),
                    tableMin = after.tableMin.takeIf { it != before?.tableMin },
                    prize = after.prize.takeIf { it != before?.prize },
                    prizeLimit = after.prizeLimit.takeIf { it != before?.prizeLimit },
                    prizeMerch = ListDiff.diffList(before?.prizeMerch, after.prizeMerch),
                    series = ListDiff.diffList(before?.series, after.series),
                    merch = ListDiff.diffList(before?.merch, after.merch),
                    notes = after.notes.takeIf { it != before?.notes },
                    deleted = false,
                    timestamp = timestamp,
                )
            }
        }
    }
}
