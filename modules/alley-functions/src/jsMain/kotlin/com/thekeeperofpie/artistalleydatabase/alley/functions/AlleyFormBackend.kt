package com.thekeeperofpie.artistalleydatabase.alley.functions

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import com.thekeeperofpie.artistalleydatabase.alley.form.data.ArtistFormEntry
import com.thekeeperofpie.artistalleydatabase.alley.form.data.ArtistFormNonce
import com.thekeeperofpie.artistalleydatabase.alley.form.data.StampRallyFormEntry
import com.thekeeperofpie.artistalleydatabase.alley.functions.aws4fetch.awsClient
import com.thekeeperofpie.artistalleydatabase.alley.functions.form.AlleyFormDatabase
import com.thekeeperofpie.artistalleydatabase.alley.functions.secrets.BuildKonfig
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageUploadUtils
import com.thekeeperofpie.artistalleydatabase.alley.models.PresignedImageUrl
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallySummary
import com.thekeeperofpie.artistalleydatabase.alley.models.makeArtistKey
import com.thekeeperofpie.artistalleydatabase.alley.models.makeStampRallyKey
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendFormRequest
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import kotlinx.coroutines.await
import kotlinx.io.bytestring.hexToByteString
import kotlinx.serialization.json.Json
import org.khronos.webgl.Uint8Array
import org.khronos.webgl.get
import org.w3c.fetch.Response
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal object AlleyFormBackend {

    suspend fun handleRequest(context: EventContext, path: String): Response {
        val pathSegments = path.removePrefix("/").split("/")
        val firstSegment = pathSegments.getOrNull(0)

        // Assumes that middleware has authorized non-form requests already
        return when (firstSegment) {
            "image" -> BackendUtils.loadImage(
                context,
                pathSegments.drop(1).joinToString(separator = "/")
            )
            "uploadImage" ->
                BackendUtils.uploadImage(
                    context,
                    pathSegments.drop(1).joinToString(separator = "/")
                )
            else -> handleFormRequest(
                context = context,
                request = Json.decodeFromString<BackendFormRequest>(
                    context.request.text().await(),
                ),
            )
        }
    }

    private suspend fun handleFormRequest(
        context: EventContext,
        request: BackendFormRequest,
    ): Response {
        val signature = context.request.headers.get(AlleyCryptography.SIGNATURE_HEADER_KEY)
            ?: return Utils.unauthorizedResponse

        val messageBytes = Uint8Array(
            Json.encodeToString<BackendFormRequest>(request)
                .encodeToByteArray()
                .toTypedArray()
        )
        val signatureBytes = signature.hexToByteString().toByteArray()

        val formDatabase = BackendDatabases.formDatabase(context)
        val publicKeyQueries = formDatabase.alleyFormPublicKeyQueries

        suspend fun tryRecoverPublicKey(recoveryByte: Byte): Pair<Uuid, String>? {
            val bytes = NobleCurves.P384.recoverPublicKey(
                signature = Uint8Array((byteArrayOf(recoveryByte) + signatureBytes).toTypedArray()),
                message = messageBytes,
            ).let { bytes -> ByteArray(bytes.length) { bytes[it] } }
            val candidatePublicKey = AlleyCryptography.convertRawPublicKey(bytes)
            return publicKeyQueries
                .getArtistId(candidatePublicKey)
                .awaitAsOneOrNull()
                ?.let { it to candidatePublicKey }
        }

        val (expectedArtistId, expectedPublicKey) = listOf<Byte>(0, 1, 2, 3)
            .firstNotNullOfOrNull { tryRecoverPublicKey(it) }
            ?: return Utils.unauthorizedResponse

        val valid = AlleyCryptography.verifySignature<BackendFormRequest>(
            publicKey = expectedPublicKey,
            signature = signature,
            payload = request,
        )
        if (!valid) return Utils.unauthorizedResponse

        return with(request) {
            when (this) {
                is BackendFormRequest.Nonce ->
                    generateNonce(
                        artistId = expectedArtistId,
                        database = formDatabase,
                        requestTimestamp = timestamp,
                    )
                        ?.let { makeResponse(it) }
                        ?: Utils.unauthorizedResponse
                is BackendFormRequest.Artist -> makeResponse(
                    loadArtist(
                        context,
                        this,
                        expectedArtistId
                    )
                )
                is BackendFormRequest.ArtistSave ->
                    if (Uuid.parse(this.afterArtist.id) != expectedArtistId) {
                        Utils.unauthorizedResponse
                    } else {
                        makeResponse(saveArtist(context, this, expectedArtistId))
                    }
                is BackendFormRequest.UploadImageUrls ->
                    if (this.artistId != expectedArtistId) {
                        Utils.unauthorizedResponse
                    } else {
                        makeResponse(generateUploadImageUrls(context, this))
                    }
            }
        }
    }

    private suspend fun generateNonce(
        artistId: Uuid,
        database: AlleyFormDatabase,
        requestTimestamp: Instant,
    ): Uuid? {
        val timestamp = Clock.System.now()
        if (timestamp > requestTimestamp + 30.minutes) return null
        val nonce = Uuid.generateV7NonMonotonicAt(timestamp)
        database.alleyFormNonceQueries.insertNonce(
            ArtistFormNonce(artistId = artistId, nonce = nonce, timestamp = timestamp)
        )
        return nonce
    }

    private suspend fun loadArtist(
        context: EventContext,
        request: BackendFormRequest.Artist,
        artistId: Uuid,
    ): BackendFormRequest.Artist.Response? {
        val artist = BackendUtils.loadArtist(context, request.dataYear, artistId)
            ?.copy(
                editorNotes = null,
                lastEditor = null,
                lastEditTime = null
            ) // Strip identifying info
            ?: return null

        val booth = artist.booth
        val (cachedStampRalliesJson, cachedStampRallies) =
            BackendUtils.loadStampRallySummaries(context, request.dataYear)
        val stampRallies =
            (cachedStampRallies ?: Json.decodeFromString<List<StampRallySummary>>(
                cachedStampRalliesJson
            ))
                .filter { it.hostTable == booth || it.tables.contains(booth) }
                .mapNotNull {
                    val request = BackendRequest.StampRally(artist.year, it.id)
                    BackendUtils.loadStampRally(context, request)
                }

        val artistFormDiff = BackendUtils.loadArtistFormDiff(context, request.dataYear, artistId)
        val stampRallyFormDiffs =
            BackendUtils.loadStampRallyFormDiffs(context, request.dataYear, artistId)
        return BackendFormRequest.Artist.Response(
            artist = artist,
            stampRallies = stampRallies,
            artistFormDiff = artistFormDiff,
            stampRallyFormDiffs = stampRallyFormDiffs,
        )
    }

    private suspend fun saveArtist(
        context: EventContext,
        request: BackendFormRequest.ArtistSave,
        artistId: Uuid,
    ): BackendFormRequest.ArtistSave.Response {
        val database = BackendDatabases.formDatabase(context)
        try {
            val expectedNonce =
                database.alleyFormNonceQueries.getNonce(artistId).awaitAsOneOrNull()
            if (expectedNonce == null || request.nonce != expectedNonce.nonce) {
                return BackendFormRequest.ArtistSave.Response.Failed("Invalid nonce")
            }
        } finally {
            database.alleyFormNonceQueries.clearNonce(artistId)
        }

        val beforeArtist = request.beforeArtist
        val afterArtist = request.afterArtist
        val timestamp = Clock.System.now()
        val artistFormEntry = if (!ArtistDatabaseEntry.hasChanged(beforeArtist, afterArtist)) {
            null
        } else {
            ArtistFormEntry(
                artistId = artistId,
                dataYear = request.dataYear,
                beforeBooth = beforeArtist.booth,
                beforeName = beforeArtist.name,
                beforeSummary = beforeArtist.summary,
                beforeSocialLinks = beforeArtist.socialLinks,
                beforeStoreLinks = beforeArtist.storeLinks,
                beforePortfolioLinks = beforeArtist.portfolioLinks,
                beforeCatalogLinks = beforeArtist.catalogLinks,
                beforeNotes = beforeArtist.notes,
                beforeCommissions = beforeArtist.commissions,
                beforeSeriesInferred = beforeArtist.seriesInferred,
                beforeSeriesInferredIds = beforeArtist.seriesInferredIds,
                beforeSeriesConfirmed = beforeArtist.seriesConfirmed,
                beforeSeriesConfirmedIds = beforeArtist.seriesConfirmedIds,
                beforeMerchInferred = beforeArtist.merchInferred,
                beforeMerchInferredIds = beforeArtist.merchInferredIds,
                beforeMerchConfirmed = beforeArtist.merchConfirmed,
                beforeMerchConfirmedIds = beforeArtist.merchConfirmedIds,
                beforeImages = beforeArtist.images,
                beforeProfileImage = beforeArtist.profileImage,
                afterBooth = afterArtist.booth,
                afterName = afterArtist.name,
                afterSummary = afterArtist.summary,
                afterSocialLinks = afterArtist.socialLinks,
                afterStoreLinks = afterArtist.storeLinks,
                afterPortfolioLinks = afterArtist.portfolioLinks,
                afterCatalogLinks = afterArtist.catalogLinks,
                afterNotes = afterArtist.notes,
                afterCommissions = afterArtist.commissions,
                afterSeriesInferred = afterArtist.seriesInferred,
                afterSeriesInferredIds = afterArtist.seriesInferredIds,
                afterSeriesConfirmed = afterArtist.seriesConfirmed,
                afterSeriesConfirmedIds = afterArtist.seriesConfirmedIds,
                afterMerchInferred = afterArtist.merchInferred,
                afterMerchInferredIds = afterArtist.merchInferredIds,
                afterMerchConfirmed = afterArtist.merchConfirmed,
                afterMerchConfirmedIds = afterArtist.merchConfirmedIds,
                afterImages = afterArtist.images,
                afterProfileImage = afterArtist.profileImage,
                formNotes = request.formNotes,
                timestamp = timestamp,
            )
        }

        val existingStampRallyFormEntries =
            database.stampRallyFormEntryQueries.getFormEntriesByArtist(request.dataYear, artistId)
                .awaitAsList()
        val finalizedStampRallies = request.afterStampRallies.map { after ->
            val before = request.beforeStampRallies.find { it.id == after.id }
                ?: existingStampRallyFormEntries.find { it.stampRallyId == after.id }
            val finalizedId = if (after.id.isEmpty() || before == null) {
                Uuid.random()
            } else {
                Uuid.parse(after.id)
            }
            val tables = after.tables.let {
                val afterBooth = afterArtist.booth
                if (afterBooth == null || it.contains(afterBooth)) {
                    it
                } else {
                    it + afterBooth
                }
            }
            after.copy(id = finalizedId.toString(), tables = tables)
        }

        val updatedStampRallyFormEntries = finalizedStampRallies.mapNotNull { after ->
            val before = request.beforeStampRallies.find { it.id == after.id }
            if (!StampRallyDatabaseEntry.hasChanged(before, after)) return@mapNotNull null
            StampRallyFormEntry(
                dataYear = request.dataYear,
                artistId = artistId,
                stampRallyId = after.id,
                beforeFandom = before?.fandom,
                beforeTables = before?.tables,
                beforeStartTables = before?.startTables,
                beforeEndTables = before?.endTables,
                beforeLinks = before?.links,
                beforeTableMin = before?.tableMin,
                beforePrize = before?.prize,
                beforePrizeLimit = before?.prizeLimit,
                beforePrizeMerch = before?.prizeMerch,
                beforePrizeMerchIds = before?.prizeMerchIds,
                beforeSeries = before?.series,
                beforeSeriesIds = before?.seriesIds,
                beforeMerch = before?.merch,
                beforeMerchIds = before?.merchIds,
                beforeNotes = before?.notes,
                beforeImages = before?.images,
                afterFandom = after.fandom,
                afterTables = after.tables,
                afterStartTables = after.startTables,
                afterEndTables = after.endTables,
                afterLinks = after.links,
                afterTableMin = after.tableMin,
                afterPrize = after.prize,
                afterPrizeLimit = after.prizeLimit,
                afterPrizeMerch = after.prizeMerch,
                afterPrizeMerchIds = after.prizeMerchIds,
                afterSeries = after.series,
                afterSeriesIds = after.seriesIds,
                afterMerch = after.merch,
                afterMerchIds = after.merchIds,
                afterNotes = after.notes,
                afterImages = after.images,
                deleted = false,
                timestamp = timestamp,
            )
        }

        val deletedStampRallies = request.deletedRallyIds
            .map {
                StampRallyFormEntry(
                    dataYear = request.dataYear,
                    artistId = artistId,
                    stampRallyId = it,
                    beforeFandom = null,
                    beforeTables = null,
                    beforeStartTables = null,
                    beforeEndTables = null,
                    beforeLinks = null,
                    beforeTableMin = null,
                    beforePrize = null,
                    beforePrizeLimit = null,
                    beforePrizeMerch = null,
                    beforePrizeMerchIds = null,
                    beforeSeries = null,
                    beforeSeriesIds = null,
                    beforeMerch = null,
                    beforeMerchIds = null,
                    beforeNotes = null,
                    beforeImages = null,
                    afterFandom = null,
                    afterTables = null,
                    afterStartTables = null,
                    afterEndTables = null,
                    afterLinks = null,
                    afterTableMin = null,
                    afterPrize = null,
                    afterPrizeLimit = null,
                    afterPrizeMerch = null,
                    afterPrizeMerchIds = null,
                    afterSeries = null,
                    afterSeriesIds = null,
                    afterMerch = null,
                    afterMerchIds = null,
                    afterNotes = null,
                    afterImages = null,
                    deleted = true,
                    timestamp = timestamp,
                )
            }
            .filter { rallyEntry ->
                request.beforeStampRallies.any { it.id == rallyEntry.stampRallyId }
            }

        if (artistFormEntry != null) {
            database.artistFormEntryQueries.insertFormEntry(artistFormEntry)
        }
        updatedStampRallyFormEntries.forEach {
            database.stampRallyFormEntryQueries.insertFormEntry(it)
        }
        deletedStampRallies.forEach {
            database.stampRallyFormEntryQueries.insertFormEntry(it)
        }
        BackendDatabases.editDatabase(context)
            .artistEntryQueries
            .markArtistHasSubmittedForm(request.dataYear, artistId)
        return BackendFormRequest.ArtistSave.Response.Success(finalizedStampRallies)
    }

    private suspend fun generateUploadImageUrls(
        context: EventContext,
        request: BackendFormRequest.UploadImageUrls,
    ): BackendFormRequest.UploadImageUrls.Response {
        val errorMessage = when {
            request.artistImageData.size > ImageUploadUtils.maxArtistUploadCount(BuildKonfig.debug) ->
                "Too many artist images"
            request.stampRallyIdsToImageData.size > StampRallyDatabaseEntry.MAX_STAMP_RALLIES ->
                "Too many stamp rallies"
            request.stampRallyIdsToImageData
                .any { it.value.size > ImageUploadUtils.maxStampRallyUploadCount(BuildKonfig.debug) } ->
                "Too many stamp rally images"
            else -> null
        }
        if (errorMessage != null) {
            return BackendFormRequest.UploadImageUrls.Response.Failed(errorMessage)
        }

        val awsClient = awsClient(context.env)
        val baseImagesUrl = context.env.IMAGES_CLOUDFLARE_URL

        val artistUrls = request.artistImageData
            .associate {
                val key = ImageUploadUtils.makeArtistKey(
                    dataYear = request.dataYear,
                    artistId = request.artistId,
                    imageId = Uuid.random(),
                    extension = it.extension,
                )
                it.id to PresignedImageUrl(
                    key = key,
                    url = BackendUtils.buildPresignedUrl(awsClient, baseImagesUrl, key),
                )
            }

        val stampRallyUrls = request.stampRallyIdsToImageData.mapValues {
            val stampRallyId = it.key
            it.value.associate {
                val key = ImageUploadUtils.makeStampRallyKey(
                    dataYear = request.dataYear,
                    stampRallyId = stampRallyId,
                    imageId = Uuid.random(),
                    extension = it.extension,
                )
                it.id to PresignedImageUrl(
                    key = key,
                    url = BackendUtils.buildPresignedUrl(awsClient, baseImagesUrl, key),
                )
            }
        }

        return BackendFormRequest.UploadImageUrls.Response.Success(
            artistUrls = artistUrls,
            stampRallyUrls = stampRallyUrls,
        )
    }

    private inline fun <reified Request : BackendFormRequest.WithResponse<Response>, reified Response> Request.makeResponse(
        response: Response?,
    ): org.w3c.fetch.Response = if (response == null) {
        Utils.jsonResponse(null)
    } else {
        Utils.jsonResponse<Response>(response)
    }
}
