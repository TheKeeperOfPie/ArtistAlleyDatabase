package com.thekeeperofpie.artistalleydatabase.alley.functions

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import com.thekeeperofpie.artistalleydatabase.alley.data.toArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.toStampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.functions.aws4fetch.AwsClient
import com.thekeeperofpie.artistalleydatabase.alley.functions.aws4fetch.AwsParamsInit
import com.thekeeperofpie.artistalleydatabase.alley.functions.aws4fetch.AwsSignInit
import com.thekeeperofpie.artistalleydatabase.alley.functions.secrets.BuildKonfig
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistEntryDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.ListDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyEntryDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallySummary
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.cloudflare.ResponseWithBody
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import kotlinx.coroutines.await
import org.w3c.dom.url.URL
import org.w3c.fetch.FOLLOW
import org.w3c.fetch.Headers
import org.w3c.fetch.Request
import org.w3c.fetch.RequestInit
import org.w3c.fetch.RequestRedirect
import org.w3c.fetch.Response
import org.w3c.fetch.ResponseInit
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal fun ArtistDatabaseEntry.Impl.fixForJs() =
    copy(
        verifiedArtist = coerceBooleanForJs(verifiedArtist),
        newArtist = coerceBooleanForJs(newArtist),
    )

internal fun StampRallyDatabaseEntry.fixForJs() =
    copy(confirmed = coerceBooleanForJs(confirmed))

// TODO: js target boolean equality broken
// JS interop infers this as 0, whereas KotlinX Serialization requires true
@Suppress("EQUALITY_NOT_APPLICABLE_WARNING")
internal fun coerceBooleanForJs(value: Boolean?) = value == true || value.toString() == "1"

/** Shared utilities between [AlleyEditBackend] and [AlleyFormBackend] */
internal object BackendUtils {

    suspend fun loadArtist(context: EventContext, dataYear: DataYear, artistId: Uuid) =
        BackendDatabases.editDatabase(context)
            .artistEntryQueries
            .getArtist(dataYear, artistId)
            .awaitAsOneOrNull()
            ?.toArtistDatabaseEntry()
            ?.fixForJs()

    suspend fun loadArtistFormDiff(
        context: EventContext,
        dataYear: DataYear,
        artistId: Uuid,
    ): ArtistEntryDiff? {
        val formEntry = BackendDatabases.formDatabase(context)
            .artistFormEntryQueries
            .getFormEntry(dataYear, artistId)
            .awaitAsOneOrNull()
            ?: return null
        return ArtistEntryDiff(
            images = ListDiff.diffList(
                previous = formEntry.beforeImages,
                next = formEntry.afterImages,
                diffBy = { it.name },
            ),
            profileImage = formEntry.afterProfileImage
                .takeIf { it?.name != formEntry.beforeProfileImage?.name },
            booth = formEntry.afterBooth.orEmpty()
                .takeIf { it != formEntry.beforeBooth.orEmpty() },
            name = formEntry.afterName.orEmpty()
                .takeIf { it != formEntry.beforeName.orEmpty() },
            summary = formEntry.afterSummary.orEmpty()
                .takeIf { it != formEntry.beforeSummary.orEmpty() },
            notes = formEntry.afterNotes.orEmpty()
                .takeIf { it != formEntry.beforeNotes.orEmpty() },
            socialLinks = ListDiff.diffList(
                formEntry.beforeSocialLinks,
                formEntry.afterSocialLinks
            ),
            storeLinks = ListDiff.diffList(
                formEntry.beforeStoreLinks,
                formEntry.afterStoreLinks
            ),
            portfolioLinks = ListDiff.diffList(
                formEntry.beforePortfolioLinks,
                formEntry.afterPortfolioLinks
            ),
            catalogLinks = ListDiff.diffList(
                formEntry.beforeCatalogLinks,
                formEntry.afterCatalogLinks
            ),
            commissions = ListDiff.diffList(
                formEntry.beforeCommissions,
                formEntry.afterCommissions
            ),
            seriesInferred = ListDiff.diffList(
                formEntry.beforeSeriesInferred,
                formEntry.afterSeriesInferred,
            ),
            seriesInferredIds = ListDiff.diffList(
                formEntry.beforeSeriesInferredIds,
                formEntry.afterSeriesInferredIds,
            ),
            seriesConfirmed = ListDiff.diffList(
                formEntry.beforeSeriesConfirmed,
                formEntry.afterSeriesConfirmed
            ),
            seriesConfirmedIds = ListDiff.diffList(
                formEntry.beforeSeriesConfirmedIds,
                formEntry.afterSeriesConfirmedIds,
            ),
            merchInferred = ListDiff.diffList(
                formEntry.beforeMerchInferred,
                formEntry.afterMerchInferred,
            ),
            merchInferredIds = ListDiff.diffList(
                formEntry.beforeMerchInferredIds,
                formEntry.afterMerchInferredIds,
            ),
            merchConfirmed = ListDiff.diffList(
                formEntry.beforeMerchConfirmed,
                formEntry.afterMerchConfirmed
            ),
            merchConfirmedIds = ListDiff.diffList(
                formEntry.beforeMerchConfirmedIds,
                formEntry.afterMerchConfirmedIds,
            ),
            formNotes = formEntry.formNotes.orEmpty(),
            timestamp = formEntry.timestamp,
        )
    }

    suspend fun loadArtistFormHistoryDiff(
        context: EventContext,
        dataYear: DataYear,
        artistId: Uuid,
        timestamp: Instant,
    ): ArtistEntryDiff? {
        val formEntry = BackendDatabases.formDatabase(context)
            .artistFormEntryQueries
            .getFormHistoryEntry(dataYear, artistId, timestamp)
            .awaitAsOneOrNull()
            ?: return null
        return ArtistEntryDiff(
            images = ListDiff.diffList(
                previous = formEntry.beforeImages,
                next = formEntry.afterImages,
                diffBy = { it.name },
            ),
            profileImage = formEntry.afterProfileImage
                .takeIf { it?.name != formEntry.beforeProfileImage?.name },
            booth = formEntry.afterBooth.orEmpty()
                .takeIf { it != formEntry.beforeBooth.orEmpty() },
            name = formEntry.afterName.orEmpty()
                .takeIf { it != formEntry.beforeName.orEmpty() },
            summary = formEntry.afterSummary.orEmpty()
                .takeIf { it != formEntry.beforeSummary.orEmpty() },
            notes = formEntry.afterNotes.orEmpty()
                .takeIf { it != formEntry.beforeNotes.orEmpty() },
            socialLinks = ListDiff.diffList(
                formEntry.beforeSocialLinks,
                formEntry.afterSocialLinks,
            ),
            storeLinks = ListDiff.diffList(
                formEntry.beforeStoreLinks,
                formEntry.afterStoreLinks,
            ),
            portfolioLinks = ListDiff.diffList(
                formEntry.beforePortfolioLinks,
                formEntry.afterPortfolioLinks,
            ),
            catalogLinks = ListDiff.diffList(
                formEntry.beforeCatalogLinks,
                formEntry.afterCatalogLinks
            ),
            commissions = ListDiff.diffList(
                formEntry.beforeCommissions,
                formEntry.afterCommissions,
            ),
            seriesInferred = ListDiff.diffList(
                formEntry.beforeSeriesInferred,
                formEntry.afterSeriesInferred,
            ),
            seriesInferredIds = ListDiff.diffList(
                formEntry.beforeSeriesInferredIds,
                formEntry.afterSeriesInferredIds,
            ),
            seriesConfirmed = ListDiff.diffList(
                formEntry.beforeSeriesConfirmed,
                formEntry.afterSeriesConfirmed,
            ),
            seriesConfirmedIds = ListDiff.diffList(
                formEntry.beforeSeriesConfirmedIds,
                formEntry.afterSeriesConfirmedIds,
            ),
            merchInferred = ListDiff.diffList(
                formEntry.beforeMerchInferred,
                formEntry.afterMerchInferred,
            ),
            merchInferredIds = ListDiff.diffList(
                formEntry.beforeMerchInferredIds,
                formEntry.afterMerchInferredIds,
            ),
            merchConfirmed = ListDiff.diffList(
                formEntry.beforeMerchConfirmed,
                formEntry.afterMerchConfirmed,
            ),
            merchConfirmedIds = ListDiff.diffList(
                formEntry.beforeMerchConfirmedIds,
                formEntry.afterMerchConfirmedIds,
            ),
            formNotes = formEntry.formNotes.orEmpty(),
            timestamp = formEntry.timestamp,
        )
    }

    suspend fun loadStampRally(
        context: EventContext,
        request: BackendRequest.StampRally,
    ): StampRallyDatabaseEntry? =
        BackendDatabases.editDatabase(context)
            .stampRallyEntryQueries
            .getStampRally(request.dataYear, request.stampRallyId)
            .awaitAsOneOrNull()
            ?.toStampRallyDatabaseEntry()
            ?.fixForJs()

    suspend fun loadStampRallyFormDiffs(
        context: EventContext,
        dataYear: DataYear,
        artistId: Uuid,
    ): List<StampRallyEntryDiff> = BackendDatabases.formDatabase(context)
        .stampRallyFormEntryQueries
        .getFormEntriesByArtist(dataYear, artistId)
        .awaitAsList()
        .map { formEntry ->
            StampRallyEntryDiff(
                images = ListDiff.diffList(
                    previous = formEntry.beforeImages,
                    next = formEntry.afterImages,
                    diffBy = { it.name },
                ),
                id = formEntry.stampRallyId,
                fandom = formEntry.afterFandom.orEmpty()
                    .takeIf { it != formEntry.beforeFandom.orEmpty() },
                tables = ListDiff.diffList(
                    formEntry.beforeTables,
                    formEntry.afterTables,
                ),
                startTables = ListDiff.diffSet(
                    formEntry.beforeStartTables,
                    formEntry.afterStartTables,
                ),
                endTables = ListDiff.diffSet(
                    formEntry.beforeEndTables,
                    formEntry.afterEndTables,
                ),
                links = ListDiff.diffList(formEntry.beforeLinks, formEntry.afterLinks),
                tableMin = formEntry.afterTableMin.takeIf { it != formEntry.beforeTableMin },
                prize = formEntry.afterPrize.takeIf { it != formEntry.beforePrize },
                prizeLimit = formEntry.afterPrizeLimit.takeIf { it != formEntry.beforePrizeLimit },
                prizeMerch = ListDiff.diffList(
                    formEntry.beforePrizeMerch,
                    formEntry.afterPrizeMerch
                ),
                series = ListDiff.diffList(
                    formEntry.beforeSeries,
                    formEntry.afterSeries
                ),
                merch = ListDiff.diffList(formEntry.beforeMerch, formEntry.afterMerch),
                notes = formEntry.afterNotes.takeIf { it != formEntry.beforeNotes },
                deleted = coerceBooleanForJs(formEntry.deleted),
                timestamp = formEntry.timestamp,
            )
        }

    suspend fun loadStampRallyFormDiff(
        context: EventContext,
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
    ): StampRallyEntryDiff? = BackendDatabases.formDatabase(context)
        .stampRallyFormEntryQueries
        .getFormEntriesByStampRally(dataYear, artistId, stampRallyId)
        .awaitAsOneOrNull()
        ?.let { formEntry ->
            StampRallyEntryDiff(
                images = ListDiff.diffList(
                    previous = formEntry.beforeImages,
                    next = formEntry.afterImages,
                    diffBy = { it.name },
                ),
                id = formEntry.stampRallyId,
                fandom = formEntry.afterFandom.orEmpty()
                    .takeIf { it != formEntry.beforeFandom.orEmpty() },
                tables = ListDiff.diffList(
                    formEntry.beforeTables,
                    formEntry.afterTables,
                ),
                startTables = ListDiff.diffSet(
                    formEntry.beforeStartTables,
                    formEntry.afterStartTables,
                ),
                endTables = ListDiff.diffSet(
                    formEntry.beforeEndTables,
                    formEntry.afterEndTables,
                ),
                links = ListDiff.diffList(formEntry.beforeLinks, formEntry.afterLinks),
                tableMin = formEntry.afterTableMin.takeIf { it != formEntry.beforeTableMin },
                prize = formEntry.afterPrize.takeIf { it != formEntry.beforePrize },
                prizeLimit = formEntry.afterPrizeLimit.takeIf { it != formEntry.beforePrizeLimit },
                prizeMerch = ListDiff.diffList(
                    formEntry.beforePrizeMerch,
                    formEntry.afterPrizeMerch
                ),
                series = ListDiff.diffList(
                    formEntry.beforeSeries,
                    formEntry.afterSeries
                ),
                merch = ListDiff.diffList(formEntry.beforeMerch, formEntry.afterMerch),
                notes = formEntry.afterNotes.takeIf { it != formEntry.beforeNotes },
                deleted = coerceBooleanForJs(formEntry.deleted),
                timestamp = formEntry.timestamp,
            )
        }

    suspend fun loadStampRallyFormHistoryDiff(
        context: EventContext,
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
        timestamp: Instant,
    ): StampRallyEntryDiff? = BackendDatabases.formDatabase(context)
        .stampRallyFormEntryQueries
        .getFormHistoryEntry(dataYear, artistId, stampRallyId, timestamp)
        .awaitAsOneOrNull()
        ?.let { formEntry ->
            StampRallyEntryDiff(
                images = ListDiff.diffList(
                    previous = formEntry.beforeImages,
                    next = formEntry.afterImages,
                    diffBy = { it.name },
                ),
                id = formEntry.stampRallyId,
                fandom = formEntry.afterFandom.orEmpty()
                    .takeIf { it != formEntry.beforeFandom.orEmpty() },
                tables = ListDiff.diffList(
                    formEntry.beforeTables,
                    formEntry.afterTables,
                ),
                startTables = ListDiff.diffSet(
                    formEntry.beforeStartTables,
                    formEntry.afterStartTables,
                ),
                endTables = ListDiff.diffSet(
                    formEntry.beforeEndTables,
                    formEntry.afterEndTables,
                ),
                links = ListDiff.diffList(formEntry.beforeLinks, formEntry.afterLinks),
                tableMin = formEntry.afterTableMin.takeIf { it != formEntry.beforeTableMin },
                prize = formEntry.afterPrize.takeIf { it != formEntry.beforePrize },
                prizeLimit = formEntry.afterPrizeLimit.takeIf { it != formEntry.beforePrizeLimit },
                prizeMerch = ListDiff.diffList(
                    formEntry.beforePrizeMerch,
                    formEntry.afterPrizeMerch
                ),
                series = ListDiff.diffList(
                    formEntry.beforeSeries,
                    formEntry.afterSeries
                ),
                merch = ListDiff.diffList(formEntry.beforeMerch, formEntry.afterMerch),
                notes = formEntry.afterNotes.takeIf { it != formEntry.beforeNotes },
                deleted = coerceBooleanForJs(formEntry.deleted),
                timestamp = formEntry.timestamp,
            )
        }

    /**
     * Exposes image for local development so that it doesn't access the remote R2 bucket via the
     * public domain.
     */
    suspend fun loadImage(context: EventContext, key: String): Response {
        if (!BuildKonfig.debug) return Utils.unauthorizedResponse
        val file = context.env.ARTIST_ALLEY_IMAGES_BUCKET.get(key).await()
            ?: return Response(null, ResponseInit(status = 404))
        return Response(file.body, ResponseInit(headers = Headers().apply {
            val contentType = file.httpMetadata.contentType
            if (contentType != null) {
                set("Content-Type", contentType)
            }
        }))
    }

    suspend fun uploadImage(context: EventContext, path: String): Response {
        if (!BuildKonfig.debug) return Utils.unauthorizedResponse
        context.env.ARTIST_ALLEY_IMAGES_BUCKET
            .put(path, context.request.unsafeCast<ResponseWithBody>().body)
            .await()
        return Response("")
    }

    suspend fun buildPresignedUrl(client: AwsClient, baseImagesUrl: String, key: String): String {
        val url =
            URL("$baseImagesUrl/$key").apply {
                searchParams.set(
                    "X-Amz-Expires",
                    20.minutes.inWholeSeconds.toString(),
                )
            }
        val request = Request(
            input = url,
            init = RequestInit(
                headers = Headers(),
                method = "PUT",
                cache = undefined,
                integrity = undefined,
                redirect = RequestRedirect.FOLLOW,
            )
        )

        return client.sign(request, AwsParamsInit(AwsSignInit(signQuery = true))).await().url
    }

    suspend fun loadStampRallySummaries(
        context: EventContext,
        dataYear: DataYear,
    ): Pair<String, List<StampRallySummary>?> {
        val cacher = KeyValueCacher(context)
        val cachedStampRalliesJson = cacher.getStampRalliesJson()
        if (cachedStampRalliesJson != null) {
            return cachedStampRalliesJson to null
        }

        val stampRallies = BackendDatabases.editDatabase(context).stampRallyEntryQueries
            .getStampRallies(dataYear)
            .awaitAsList()
            .map {
                StampRallySummary(
                    id = it.id,
                    fandom = it.fandom,
                    hostTable = it.tables.firstOrNull().orEmpty(),
                    tables = it.tables,
                    series = it.seriesIds,
                )
            }
        return cacher.putStampRallies(stampRallies) to stampRallies
    }
}
