package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import com.hoc081098.flowext.interval
import com.thekeeperofpie.artistalleydatabase.alley.data.AlleyDataUtils
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography.generateOneTimeEncryptionKeys
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageFileData
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyFormQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallySummary
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.utils.AlleyUtils
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.LastViewedEvent
import com.thekeeperofpie.artistalleydatabase.utils.ConsoleLogger
import com.thekeeperofpie.artistalleydatabase.utils.buildconfig.BuildConfig
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLProtocol
import io.ktor.http.contentType
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.browser.window
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

@SingleIn(AppScope::class)
@Inject
actual class AlleyEditRemoteDatabase(
    private val buildConfig: BuildConfig,
    private val dispatchers: CustomDispatchers,
    private val ktorClient: HttpClient,
) {
    private val client by lazy {
        HttpClient {
            install(WebSockets)
        }
    }

    internal actual suspend fun lastViewedUpdates(
        instanceId: Uuid,
        events: Flow<LastViewedEvent>,
        onEvent: (LastViewedEvent) -> Unit,
    ) {
        val isInsecure = window.location.protocol == "http:"
        client.webSocket(
            method = HttpMethod.Get,
            host = window.location.host,
            path = "/edit/api/updates",
            request = {
                url.protocol = if (isInsecure) URLProtocol.WS else URLProtocol.WSS
                url.parameters.append("instanceId", instanceId.toString())
            }
        ) {
            coroutineScope {
                launch {
                    for (event in incoming) {
                        when (event) {
                            is Frame.Binary,
                            is Frame.Close,
                            is Frame.Ping,
                            is Frame.Pong -> ConsoleLogger.log("Received incoming frame $event")
                            is Frame.Text ->
                                onEvent(Json.decodeFromString<LastViewedEvent>(event.readText()))
                        }
                    }
                }
                launch {
                    events.collect { event ->
                        ConsoleLogger.log("Sending event $event")
                        outgoing.send(Frame.Text(Json.encodeToString(event)))
                    }
                }
                launch {
                    // TODO: Only send ping 60 seconds after any last event
                    val initialDelay = if (buildConfig.isDebug) 5.seconds else 60.seconds
                    val period = if (buildConfig.isDebug) 15.seconds else 60.seconds
                    interval(initialDelay = initialDelay, period = period)
                        .collectLatest {
                            outgoing.send(Frame.Ping(byteArrayOf()))
                        }
                }
            }
        }
    }

    actual suspend fun databaseCreate() {
        sendRequest(BackendRequest.DatabaseCreate)
    }

    // TODO: Error handling
    actual suspend fun loadArtist(dataYear: DataYear, artistId: Uuid): ArtistDatabaseEntry.Impl? =
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.Artist(dataYear, artistId))
        }

    actual suspend fun loadArtistWithFormMetadata(
        dataYear: DataYear,
        artistId: Uuid,
    ): BackendRequest.ArtistWithFormMetadata.Response? =
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.ArtistWithFormMetadata(dataYear, artistId))
        }

    actual suspend fun loadArtistHistory(
        dataYear: DataYear,
        artistId: Uuid,
    ): List<ArtistHistoryEntry> = withContext(dispatchers.io) {
        sendRequest(BackendRequest.ArtistHistory(dataYear, artistId)).orEmpty()
    }

    actual suspend fun loadArtists(dataYear: DataYear): List<ArtistSummary> =
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.Artists(dataYear)).orEmpty()
        }

    actual suspend fun saveArtist(
        dataYear: DataYear,
        initial: ArtistDatabaseEntry.Impl?,
        updated: ArtistDatabaseEntry.Impl,
    ): BackendRequest.ArtistSave.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.ArtistSave(
                        dataYear = dataYear,
                        initial = initial,
                        updated = updated,
                    )
                )!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.ArtistSave.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun deleteArtist(
        dataYear: DataYear,
        expected: ArtistDatabaseEntry.Impl,
    ): BackendRequest.ArtistDelete.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.ArtistDelete(dataYear, expected))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.ArtistDelete.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun fetchUploadImageUrls(
        dataYear: DataYear,
        artistId: Uuid?,
        artistImageData: List<ImageFileData>,
        stampRallyIdsToImageData: Map<String, List<ImageFileData>>,
    ): BackendRequest.UploadImageUrls.Response = withContext(dispatchers.io) {
        try {
            sendRequest(
                BackendRequest.UploadImageUrls(
                    dataYear,
                    artistId,
                    artistImageData,
                    stampRallyIdsToImageData
                )
            )!!
        } catch (t: Throwable) {
            currentCoroutineContext().ensureActive()
            t.printStackTrace()
            BackendRequest.UploadImageUrls.Response.Failed(t.message.orEmpty())
        }
    }

    // TODO: Cache this and rely on manual refresh to avoid extra row reads
    actual suspend fun loadSeries(): List<SeriesInfo> =
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.Series).orEmpty()
        }

    actual suspend fun saveSeries(
        initial: SeriesInfo?,
        updated: SeriesInfo,
    ): BackendRequest.SeriesSave.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.SeriesSave(initial = initial, updated = updated))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.SeriesSave.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun deleteSeries(expected: SeriesInfo): BackendRequest.SeriesDelete.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.SeriesDelete(expected))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.SeriesDelete.Response.Failed(t.message.orEmpty())
            }
        }

    // TODO: Cache this and rely on manual refresh to avoid extra row reads
    actual suspend fun loadMerch(): List<MerchInfo> =
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.Merch).orEmpty()
        }

    actual suspend fun saveMerch(
        initial: MerchInfo?,
        updated: MerchInfo,
    ): BackendRequest.MerchSave.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.MerchSave(initial = initial, updated = updated))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.MerchSave.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun deleteMerch(expected: MerchInfo): BackendRequest.MerchDelete.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.MerchDelete(expected))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.MerchDelete.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun generateFormLink(
        dataYear: DataYear,
        artistId: Uuid,
        forceRegenerate: Boolean,
    ): String? =
        withContext(dispatchers.io) {
            val oneTimeKeys = generateOneTimeEncryptionKeys()
            try {
                val response = sendRequest(
                    BackendRequest.GenerateFormKey(
                        artistId = artistId,
                        publicKeyForResponse = oneTimeKeys.publicKey,
                        forceRegenerate = forceRegenerate,
                    )
                ) ?: return@withContext null
                val accessKey = AlleyCryptography.oneTimeDecrypt(
                    privateKey = oneTimeKeys.privateKey,
                    payload = response,
                )

                formLink(accessKey)
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun loadArtistFormQueue(dataYear: DataYear): List<ArtistFormQueueEntry> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.ArtistFormQueue(dataYear)) ?: emptyList()
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                emptyList()
            }
        }

    actual suspend fun loadArtistFormHistory(dataYear: DataYear): List<ArtistFormHistoryEntry> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.ArtistFormHistory(dataYear)) ?: emptyList()
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                emptyList()
            }
        }

    actual suspend fun loadArtistWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
    ): BackendRequest.ArtistWithFormEntry.Response? =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.ArtistWithFormEntry(dataYear, artistId))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun loadArtistWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        formTimestamp: Instant,
    ): BackendRequest.ArtistWithHistoricalFormEntry.Response? =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.ArtistWithHistoricalFormEntry(
                        dataYear = dataYear,
                        artistId = artistId,
                        formTimestamp = formTimestamp,
                    )
                )
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun saveArtistAndClearFormEntry(
        dataYear: DataYear,
        initial: ArtistDatabaseEntry.Impl,
        updated: ArtistDatabaseEntry.Impl,
        formEntryTimestamp: Instant,
    ): BackendRequest.ArtistCommitForm.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.ArtistCommitForm(
                        dataYear = dataYear,
                        initial = initial,
                        updated = updated,
                        formEntryTimestamp = formEntryTimestamp
                    )
                ) ?: BackendRequest.ArtistCommitForm.Response.Failed("Failed to commit form diff")
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.ArtistCommitForm.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun fakeArtistFormLink(): String? =
        withContext(dispatchers.io) {
            val oneTimeKeys = generateOneTimeEncryptionKeys()
            try {
                val response = sendRequest(
                    BackendRequest.FakeArtistData(
                        publicKeyForResponse = oneTimeKeys.publicKey,
                    )
                ) ?: return@withContext null
                val accessKey = AlleyCryptography.oneTimeDecrypt(
                    privateKey = oneTimeKeys.privateKey,
                    payload = response,
                )
                formLink(accessKey)
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun deleteFakeArtistData() {
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.DeleteFakeArtistData)
        }
    }

    actual suspend fun loadStampRallies(dataYear: DataYear): List<StampRallySummary> =
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.StampRallies(dataYear)).orEmpty()
        }

    actual suspend fun loadStampRally(
        dataYear: DataYear,
        stampRallyId: String,
    ): StampRallyDatabaseEntry? =
        withContext(dispatchers.io) {
            sendRequest(BackendRequest.StampRally(dataYear, stampRallyId))
        }

    actual suspend fun loadStampRallyHistory(
        dataYear: DataYear,
        stampRallyId: String,
    ): List<StampRallyHistoryEntry> = withContext(dispatchers.io) {
        sendRequest(BackendRequest.StampRallyHistory(dataYear, stampRallyId)).orEmpty()
    }

    actual suspend fun saveStampRally(
        dataYear: DataYear,
        initial: StampRallyDatabaseEntry?,
        updated: StampRallyDatabaseEntry,
    ): BackendRequest.StampRallySave.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.StampRallySave(
                        dataYear = dataYear,
                        initial = initial,
                        updated = updated,
                    )
                )!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.StampRallySave.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun deleteStampRally(
        dataYear: DataYear,
        expected: StampRallyDatabaseEntry,
    ): BackendRequest.StampRallyDelete.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.StampRallyDelete(dataYear, expected))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.StampRallyDelete.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun deleteStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        expected: StampRallyDatabaseEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.StampRallyDeleteFromForm.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.StampRallyDeleteFromForm(
                        dataYear,
                        artistId,
                        expected,
                        formEntryTimestamp
                    )
                )!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.StampRallyDeleteFromForm.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun loadStampRallyFormQueue(): List<StampRallyFormQueueEntry> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.StampRallyFormQueue) ?: emptyList()
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                emptyList()
            }
        }

    actual suspend fun loadStampRallyFormHistory(): List<StampRallyFormHistoryEntry> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.StampRallyFormHistory) ?: emptyList()
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                emptyList()
            }
        }

    actual suspend fun loadStampRallyWithFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
    ): BackendRequest.StampRallyWithFormEntry.Response? =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.StampRallyWithFormEntry(
                        dataYear = dataYear,
                        artistId = artistId,
                        stampRallyId = stampRallyId,
                    )
                )
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun loadStampRallyWithHistoricalFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
        formTimestamp: Instant,
    ): BackendRequest.StampRallyWithHistoricalFormEntry.Response? =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.StampRallyWithHistoricalFormEntry(
                        dataYear = dataYear,
                        artistId = artistId,
                        stampRallyId = stampRallyId,
                        formTimestamp = formTimestamp,
                    )
                )
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun saveStampRallyAndClearFormEntry(
        dataYear: DataYear,
        artistId: Uuid,
        initial: StampRallyDatabaseEntry?,
        updated: StampRallyDatabaseEntry,
        formEntryTimestamp: Instant,
    ): BackendRequest.StampRallyCommitForm.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.StampRallyCommitForm(
                        dataYear = dataYear,
                        artistId = artistId,
                        initial = initial,
                        updated = updated,
                        formEntryTimestamp = formEntryTimestamp
                    )
                )
                    ?: BackendRequest.StampRallyCommitForm.Response.Failed("Failed to commit form diff")
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.StampRallyCommitForm.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun loadRemoteArtistData(dataYear: DataYear): List<ArtistRemoteSummary> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.RemoteArtistData(dataYear = dataYear))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            } ?: emptyList()
        }

    actual suspend fun loadRemoteArtistData(
        dataYear: DataYear,
        id: ArtistRemoteEntry.Id,
    ): ArtistRemoteEntry? =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.RemoteArtistDataEntry(dataYear = dataYear, id = id))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun loadRemoteArtistDataForDiff(
        dataYear: DataYear,
    ): Map<ArtistRemoteEntry.Id, ArtistRemoteEntry> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.RemoteArtistDataForDiff(dataYear = dataYear))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            } ?: emptyMap()
        }

    actual suspend fun loadRemoteArtistDataHistory(dataYear: DataYear): List<ArtistRemoteSummary> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.RemoteArtistDataHistory(dataYear = dataYear))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            } ?: emptyList()
        }

    actual suspend fun loadRemoteArtistDataHistory(
        dataYear: DataYear,
        id: ArtistRemoteEntry.Id,
        timestamp: Instant?,
    ): ArtistRemoteEntry? =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.RemoteArtistDataHistoryEntry(
                        dataYear = dataYear,
                        id = id,
                        timestamp = timestamp,
                    )
                )
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                null
            }
        }

    actual suspend fun submitRemoteArtistData(dataYear: DataYear, data: List<ArtistRemoteEntry>) {
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.SubmitRemoteArtistData(dataYear = dataYear, data = data))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
            }
        }
    }

    actual suspend fun saveRemoteArtistData(
        dataYear: DataYear,
        initial: ArtistDatabaseEntry.Impl?,
        updated: ArtistDatabaseEntry.Impl,
        entry: ArtistRemoteEntry,
        isHistory: Boolean,
    ): BackendRequest.SaveRemoteArtistData.Response =
        withContext(dispatchers.io) {
            try {
                sendRequest(
                    BackendRequest.SaveRemoteArtistData(
                        dataYear = dataYear,
                        initial = initial,
                        updated = updated,
                        entry = entry,
                        isHistory = isHistory,
                    )
                )!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                BackendRequest.SaveRemoteArtistData.Response.Failed(t.message.orEmpty())
            }
        }

    actual suspend fun queueArtistCatalog(dataYear: DataYear, artistId: Uuid, booth: String, link: String?): Unit =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.QueueArtistCatalog(dataYear, artistId, booth, link))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
            }
        }

    actual suspend fun loadArtistCatalogsQueue(dataYear: DataYear): List<Triple<Uuid, String, String>> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.ArtistCatalogsQueue(dataYear))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                emptyList()
            }
        }

    actual suspend fun queueStampRally(
        dataYear: DataYear,
        link: String,
        booths: Set<String>,
    ): Unit =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.QueueStampRally(dataYear, link, booths))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
            }
        }

    actual suspend fun deleteStampRallyQueueEntry(dataYear: DataYear, link: String): Unit =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.DeleteStampRallyQueueEntry(dataYear, link))
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
            }
        }

    actual suspend fun loadStampRalliesQueue(dataYear: DataYear): List<StampRallyQueueEntry> =
        withContext(dispatchers.io) {
            try {
                sendRequest(BackendRequest.StampRalliesQueue(dataYear))!!
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
                emptyList()
            }
        }

    private fun formLink(accessKey: String): String = AlleyDataUtils.formLink(
        if (buildConfig.isDebug) window.location.origin else AlleyUtils.formUrl,
        accessKey
    )

    private suspend inline fun <reified Request, reified Response> sendRequest(
        request: Request,
    ): Response? where Request : BackendRequest, Request : BackendRequest.WithResponse<Response> {
        val response = ktorClient.post(window.origin + "/edit/api") {
            contentType(ContentType.Application.Json)
            setBody<BackendRequest>(request)
        }
        if (response.status != HttpStatusCode.OK) {
            // TODO: Surface errors
            return null
        }
        return response.body<Response>()
    }
}
