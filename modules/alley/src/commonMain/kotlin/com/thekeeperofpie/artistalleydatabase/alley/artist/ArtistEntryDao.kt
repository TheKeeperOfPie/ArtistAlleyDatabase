package com.thekeeperofpie.artistalleydatabase.alley.artist

import androidx.paging.PagingSource
import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrDefault
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.alley.artist.details.ArtistWithStampRalliesEntry
import com.thekeeperofpie.artistalleydatabase.alley.artist.search.ArtistSearchQuery
import com.thekeeperofpie.artistalleydatabase.alley.artist.search.ArtistSearchSortOption
import com.thekeeperofpie.artistalleydatabase.alley.artist.search.ArtistTag
import com.thekeeperofpie.artistalleydatabase.alley.data.toArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.AlleySqlDatabase
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistAlleyDatabase
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistChangelogEntryQueries
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistEntryEditQueries
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistEntryQueries
import com.thekeeperofpie.artistalleydatabase.alley.database.DaoUtils
import com.thekeeperofpie.artistalleydatabase.alley.database.artistEntry.GetEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistInferenceData
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistSummary
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesRowId
import com.thekeeperofpie.artistalleydatabase.alley.rallies.toStampRallyEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistUserEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.CommissionType
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.Link
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TagYearFlag
import com.thekeeperofpie.artistalleydatabase.utils.DatabaseUtils
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.PlatformDispatchers
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlin.uuid.Uuid

private fun SqlCursor.toArtistWithUserData(
    database: AlleySqlDatabase,
    dataYear: DataYear,
): ArtistWithUserData =
    database.artistEntryQueries.getEntry(dataYear, AlleyCryptography.FAKE_ARTIST_ID).mapper(this)
        .toArtistWithUserData(dataYear)

private fun GetEntry.toArtistWithUserData(dataYear: DataYear) = ArtistWithUserData(
    artist = ArtistEntry(
        ArtistDatabaseEntry.Impl(
            year = dataYear,
            id = id.toString(),
            status = status ?: ArtistStatus.UNKNOWN,
            booth = booth,
            name = name,
            summary = summary,
            socialLinks = socialLinks,
            storeLinks = storeLinks,
            portfolioLinks = portfolioLinks,
            catalogLinks = catalogLinks,
            driveLink = null,
            notes = notes,
            commissions = commissions,
            seriesInferred = seriesInferred,
            seriesInferredIds = seriesInferredIds,
            seriesConfirmed = seriesConfirmed,
            seriesConfirmedIds = seriesConfirmedIds,
            merchInferred = merchInferred,
            merchInferredIds = merchInferredIds,
            merchConfirmed = merchConfirmed,
            merchConfirmedIds = merchConfirmedIds,
            _images = images,
            fallbackImageYear = fallbackImageYear,
            tempImages = tempImages.orEmpty(),
            profileImage = profileImage,
            embeds = embeds.orEmpty(),
            editorNotes = editorNotes,
            lastEditor = lastEditor,
            lastEditTime = lastEditTime,
            verifiedArtist = verifiedArtist,
            newArtist = DaoUtils.coerceBooleanForJs(newArtist),
        )
    ),
    userEntry = ArtistUserEntry(
        artistId = id.toString(),
        dataYear = dataYear,
        favorite = DaoUtils.coerceBooleanForJs(favorite),
        ignored = DaoUtils.coerceBooleanForJs(ignored),
        generation = 0, // TODO: Read real generation/lastUpdated?
        updatedAt = updatedAt,
    )
)

fun com.thekeeperofpie.artistalleydatabase.alley.data.ArtistEntry.toArtistEntry() =
    ArtistEntry(toArtistDatabaseEntry())

@OptIn(ExperimentalCoroutinesApi::class)
@SingleIn(AppScope::class)
class ArtistEntryDao(
    private val driver: suspend () -> SqlDriver,
    private val database: suspend () -> AlleySqlDatabase,
    private val dao: suspend () -> ArtistEntryQueries = { database().artistEntryQueries },
    private val daoChangelog: suspend () -> ArtistChangelogEntryQueries = { database().artistChangelogEntryQueries },
    private val daoEdit: suspend () -> ArtistEntryEditQueries = { database().artistEntryEditQueries },
) {
    @Inject
    constructor(database: ArtistAlleyDatabase) : this(
        driver = database::driver,
        database = database::database,
    )

    suspend fun getEntriesByBooth(year: DataYear, booth: String) =
        dao().getEntriesByBooth(year, booth)
            .awaitAsList()
            .map { it.toArtistEntry() }

    fun getEntry(year: DataYear, id: String) = flowFromSuspend { dao() }
        .flatMapLatest { it.getEntry(year, Uuid.parse(id)).asFlow() }
        .mapToOneOrNull(PlatformDispatchers.IO)
        .mapLatest { it?.toArtistWithUserData(year) }

    fun getEntryWithStampRallies(
        dataYear: DataYear,
        artistId: String,
    ): Flow<ArtistWithStampRalliesEntry> =
        getEntry(dataYear, artistId)
            .filterNotNull()
            .mapLatest { artist ->
                dao().transactionWithResult {
                    val stampRallies =
                        dao().getStampRallyEntries(dataYear, Uuid.parse(artistId)).awaitAsList()
                            .map { it.toStampRallyEntry(dataYear) }
                    ArtistWithStampRalliesEntry(artist, stampRallies)
                }
            }

    fun search(
        year: DataYear,
        searchQuery: ArtistSearchQuery,
        onlyFavorites: Boolean = false,
        lockedBooths: Set<String> = emptySet(),
    ): Pair<String, String> {
        val filterParams = searchQuery.filterParams
        val andClauses = mutableListOf<String>().apply {
            this += "artistEntry.dataYear = '${year.serializedName}'"
            if (onlyFavorites) this += "artistUserEntry.favorite = 1"
            if (lockedBooths.isNotEmpty()) {
                this += "artistEntry.booth IN " +
                        lockedBooths.joinToString(
                            prefix = "(",
                            separator = ",",
                            postfix = ")"
                        ) { "'$it'" }
            }

            // TODO: This will include embeds
            if (ArtistTag.HAS_CATALOG in filterParams.artistTagsIn) {
                this += "artistEntry.images != '[]'"
                if (!filterParams.showOutdatedCatalogs) {
                    this += "artistEntry.fallbackImageYear IS NULL"
                }
            } else if (ArtistTag.HAS_CATALOG in filterParams.artistTagsNotIn) {
                if (filterParams.showOutdatedCatalogs) {
                    this += "artistEntry.images = '[]'"
                    this += "artistEntry.fallbackImageYear IS NULL"
                } else {
                    this += "(artistEntry.images = '[]' OR artistEntry.fallbackImageYear IS NOT NULL)"
                }
            }

            if (ArtistTag.VERIFIED in filterParams.artistTagsIn) {
                this += "artistEntry.verifiedArtist = 1"
            } else if (ArtistTag.VERIFIED in filterParams.artistTagsNotIn) {
                this += "artistEntry.verifiedArtist = 0"
            }

            when (year) {
                DataYear.ANIME_EXPO_2023,
                DataYear.ANIME_NYC_2024,
                    -> Unit // First respective years, no data
                else -> if (ArtistTag.NEW in filterParams.artistTagsIn) {
                    this += "artistEntry.newArtist = 1"
                } else if (ArtistTag.NEW in filterParams.artistTagsNotIn) {
                    this += "artistEntry.newArtist = 0"
                }
            }

            val commissionFlags = filterParams.commissionsIn.fold(0) { flags, type ->
                val index = CommissionType.entries.indexOf(type)
                flags or (1 shl index)
            }

            if (commissionFlags != 0) {
                this += "(artistEntry.commissionFlags & $commissionFlags) != 0"
            }

            val linkFlags = filterParams.linkTypesIn.fold(0) { flags, type ->
                val index = Link.Type.entries.indexOf(type)
                if (index < 32) {
                    flags or (1 shl index)
                } else {
                    flags
                }
            }
            val linkFlags2 = filterParams.linkTypesIn.fold(0) { flags, type ->
                val index = Link.Type.entries.indexOf(type)
                if (index >= 32) {
                    flags or (1 shl (index - 32))
                } else {
                    flags
                }
            }

            val linkTypeStatements = mutableListOf<String>()
            if (linkFlags != 0) {
                linkTypeStatements += "(artistEntry.linkFlags & $linkFlags) != 0"
            }
            if (linkFlags2 != 0) {
                linkTypeStatements += "(artistEntry.linkFlags2 & $linkFlags2) != 0"
            }

            if (linkTypeStatements.isNotEmpty()) {
                this += "(${linkTypeStatements.joinToString(separator = " OR ")})"
            }

            // TODO: Re-add exhibitor tags
//            if (year == DataYear.ANIME_NYC_2025) {
//                val exhibitorTagFlags =
//                    AnimeNycExhibitorTags.parseFlags(filterParams.exhibitorTagsIn)
//                if (exhibitorTagFlags != 0L) {
//                    this += "(artistEntry.exhibitorTagFlags & $exhibitorTagFlags) != 0"
//                }
//            }

            // TODO: Locked series/merch doesn't enforce AND
            if (filterParams.seriesIn.isNotEmpty()) {
                val flag = TagYearFlag.getFlag(year, confirmed = filterParams.showOnlyConfirmedTags)
                val yearFilter = "(artistSeriesConnection.yearFlags & $flag) != 0 AND "

                val seriesList = filterParams.seriesIn.joinToString(separator = ",") {
                    DatabaseUtils.sqlEscapeString(it.rowid.toString())
                }

                this += "artistEntry.rowid IN (SELECT artistRowId from artistSeriesConnection WHERE " +
                        yearFilter +
                        "artistSeriesConnection.seriesRowId IN ($seriesList))"
            }

            if (filterParams.merchIn.isNotEmpty()) {
                val flag = TagYearFlag.getFlag(year, confirmed = filterParams.showOnlyConfirmedTags)
                val yearFilter = "(artistMerchConnection.yearFlags & $flag) != 0 AND "

                val merchList = filterParams.merchIn.joinToString(separator = ",") {
                    DatabaseUtils.sqlEscapeString(it)
                }

                this += "artistEntry.rowid IN (SELECT artistRowId from artistMerchConnection WHERE " +
                        yearFilter +
                        "artistMerchConnection.merchId IN ($merchList))"
            }

            if (!onlyFavorites && filterParams.hideFavorited) {
                this += "(artistUserEntry.favorite IS NULL OR artistUserEntry.favorite = 0)"
            }

            if (filterParams.hideIgnored) {
                this += "(artistUserEntry.ignored IS NULL OR artistUserEntry.ignored = 0)"
            }
        }

        val ascending = if (filterParams.sortAscending) "ASC" else "DESC"
        val sortSuffix = when (filterParams.sortOption) {
            ArtistSearchSortOption.BOOTH -> "ORDER BY artistEntry.booth COLLATE NOCASE"
            ArtistSearchSortOption.ARTIST -> "ORDER BY artistEntry.name COLLATE NOCASE"
            ArtistSearchSortOption.RANDOM -> "ORDER BY SIN(artistEntry.rowid + ${searchQuery.randomSeed})"
        } + " $ascending" + " NULLS LAST"
        val selectSuffix =
            ", artistUserEntry.favorite, artistUserEntry.ignored, artistUserEntry.updatedAt"

        val joinStatement = """
                LEFT OUTER JOIN artistUserEntry
                ON idAsKey = artistUserEntry.artistId
                AND '${year.serializedName}' = artistUserEntry.dataYear
            """.trimIndent()

        val andStatement = andClauses.takeIf { it.isNotEmpty() }
            ?.joinToString(prefix = "WHERE ", separator = "\nAND ").orEmpty()

        val selectFields = listOf(
            "id",
            "dataYear",
            "status",
            "booth",
            "name",
            "summary",
            "socialLinks",
            "storeLinks",
            "portfolioLinks",
            "catalogLinks",
            "linkFlags",
            "linkFlags2",
            "notes",
            "commissions",
            "commissionFlags",
            "seriesInferred",
            "seriesInferredIds",
            "seriesConfirmed",
            "seriesConfirmedIds",
            "merchInferred",
            "merchInferredIds",
            "merchConfirmed",
            "merchConfirmedIds",
            "images",
            "fallbackImageYear",
            "tempImages",
            "profileImage",
            "embeds",
            "editorNotes",
            "lastEditor",
            "lastEditTime",
            "verifiedArtist",
            "newArtist",
        ).joinToString { "artistEntry.$it" }

        if (searchQuery.query.isEmpty()) {
            val countStatement = """
                SELECT COUNT(*)
                FROM artistEntry
                ${joinStatement.replace("idAsKey", "artistEntry.id")}
                $andStatement
            """.trimIndent()
            val statement = """
                SELECT $selectFields$selectSuffix
                FROM artistEntry
                ${joinStatement.replace("idAsKey", "artistEntry.id")}
                $andStatement
                ${sortSuffix.replace("_fts", "")}
                """.trimIndent()

            return countStatement to statement
        }

        val queries = searchQuery.query.split(Regex("\\s+"))
        val matchOrQuery = DaoUtils.makeMatchAndQuery(queries)
        val targetColumns = listOfNotNull(
            "booth",
            "name",
            "summary",
            "notes",
        )

        val matchOptions = mutableListOf<String>()
        val matchQuery = buildString {
            append("'")
            append(matchOptions.joinToString(separator = " ", postfix = " "))
            append("{ ${targetColumns.joinToString(separator = " ")} } : $matchOrQuery'")
        }

        var likeStatement = targetColumns.joinToString(separator = "\nOR ") {
            "(${DaoUtils.makeLikeAndQuery("artistEntry_fts.$it", queries)})"
        }

        if (searchQuery.seriesByQuery.isNotEmpty()) {
            val flag = TagYearFlag.getFlag(year, confirmed = filterParams.showOnlyConfirmedTags)
            val yearFilter = "(artistSeriesConnection.yearFlags & $flag) != 0 AND "

            val seriesList = searchQuery.seriesByQuery.joinToString(separator = ",") {
                DatabaseUtils.sqlEscapeString(it.rowid.rowid.toString())
            }

            likeStatement += " OR ("
            likeStatement += "artistEntry_fts.rowid IN (SELECT artistRowId from artistSeriesConnection WHERE " +
                    yearFilter +
                    "artistSeriesConnection.seriesRowId IN ($seriesList))"
            likeStatement += ")"
        }

        if (searchQuery.merchByQuery.isNotEmpty()) {
            val flag = TagYearFlag.getFlag(year, confirmed = filterParams.showOnlyConfirmedTags)
            val yearFilter = "(artistMerchConnection.yearFlags & $flag) != 0 AND "

            val merchList = searchQuery.merchByQuery.joinToString(separator = ",") {
                DatabaseUtils.sqlEscapeString(it.legacyId)
            }

            likeStatement += " OR ("
            likeStatement += "artistEntry_fts.rowid IN (SELECT artistRowId from artistMerchConnection WHERE " +
                    yearFilter +
                    "artistMerchConnection.merchId IN ($merchList))"
            likeStatement += ")"
        }

        val countStatement = DaoUtils.buildSearchCountStatement(
            tableName = "artistEntry",
            ftsTableName = "artistEntry_fts",
            idField = "id",
            matchQuery = matchQuery,
            likeStatement = likeStatement,
            additionalJoinStatement = joinStatement,
            andStatement = andStatement,
        )

        val statement = DaoUtils.buildSearchStatement(
            tableName = "artistEntry",
            ftsTableName = "artistEntry_fts",
            select = "$selectFields$selectSuffix",
            idField = "id",
            likeOrderBy = "",
            matchQuery = matchQuery,
            likeStatement = likeStatement,
            additionalJoinStatement = joinStatement,
            orderBy = sortSuffix,
            andStatement = andStatement,
        )

        return countStatement to statement
    }

    suspend fun searchCount(
        year: DataYear,
        searchQuery: ArtistSearchQuery,
        onlyFavorites: Boolean = false,
        lockedBooths: Set<String> = emptySet(),
    ): Flow<Int> {
        val [countStatement, _] = search(year, searchQuery, onlyFavorites, lockedBooths)
        return DaoUtils.makeQuery(
            driver(),
            statement = countStatement,
            tableNames = listOf("artistEntry_fts", "artistUserEntry"),
            mapper = { it.getLong(0)!!.toInt() },
        ).asFlow()
            .mapToOneOrDefault(0, PlatformDispatchers.IO)
    }

    fun searchPagingSource(
        year: DataYear,
        searchQuery: ArtistSearchQuery,
        onlyFavorites: Boolean = false,
        lockedBooths: Set<String> = emptySet(),
    ): PagingSource<Int, ArtistWithUserData> {
        val [countStatement, searchStatement] = search(
            year = year,
            searchQuery = searchQuery,
            onlyFavorites = onlyFavorites,
            lockedBooths = lockedBooths,
        )

        return DaoUtils.queryPagingSource(
            driver = driver,
            database = database,
            countStatement = countStatement,
            statement = searchStatement,
            tableNames = listOf("artistEntry_fts", "artistUserEntry"),
            mapper = { cursor, database -> cursor.toArtistWithUserData(database, year) },
        )
    }

    suspend fun searchBooths(
        year: DataYear,
        seriesIds: Set<SeriesRowId>,
        merchIds: Set<String>,
        showOnlyConfirmedTags: Boolean = false,
    ): Set<String> {
        val tableName = "artistEntry"
        val andClauses = mutableListOf<String>().apply {
            this += "artistEntry.dataYear = '${year.serializedName}'"
            if (seriesIds.isNotEmpty()) {
                val flag = TagYearFlag.getFlag(year, confirmed = showOnlyConfirmedTags)
                val yearFilter = "(artistSeriesConnection.yearFlags & $flag) != 0 AND "

                val seriesList = seriesIds.joinToString(separator = ",") {
                    DatabaseUtils.sqlEscapeString(it.rowid.toString())
                }

                this += "artistEntry.rowid IN (SELECT artistRowId from artistSeriesConnection WHERE " +
                        yearFilter +
                        "artistSeriesConnection.seriesRowId IN ($seriesList))"
            }

            if (merchIds.isNotEmpty()) {
                val flag = TagYearFlag.getFlag(
                    year,
                    confirmed = showOnlyConfirmedTags
                )
                val yearFilter = "(artistMerchConnection.yearFlags & $flag) != 0 AND "

                val merchList = merchIds.joinToString(separator = ",") {
                    DatabaseUtils.sqlEscapeString(it)
                }

                this += "artistEntry.rowid IN (SELECT artistRowId from artistMerchConnection WHERE " +
                        yearFilter +
                        "artistMerchConnection.merchId IN ($merchList))"
            }
        }

        val andStatement = andClauses.takeIf { it.isNotEmpty() }
            ?.joinToString(prefix = "WHERE ", separator = "\nAND ").orEmpty()

        val selectFields = listOf("booth").joinToString { "artistEntry.$it" }

        val statement = """
            SELECT $selectFields
            FROM artistEntry
            $andStatement
        """.trimIndent()
        return DaoUtils.makeQuery(
            driver = driver(),
            statement = statement,
            tableNames = listOf(tableName),
            parameters = emptyList(),
            mapper = { it.getString(0).orEmpty() },
        ).awaitAsList()
            .mapNotNull { it.ifBlank { null } }
            .toSet()
    }

    suspend fun getImagesById(year: DataYear, artistId: Uuid) =
        dao().getImagesById(year, artistId).awaitAsOneOrNull()

    suspend fun getAllEntries(year: DataYear) =
        dao().getAllEntries(year).awaitAsList()
            .map {
                ArtistSummary(
                    status = ArtistStatus.UNKNOWN,
                    id = it.id,
                    booth = it.booth,
                    name = it.name,
                    socialLinks = it.socialLinks,
                    storeLinks = it.storeLinks,
                    portfolioLinks = it.portfolioLinks,
                    catalogLinks = it.catalogLinks,
                    seriesInferred = it.seriesInferred,
                    seriesConfirmed = it.seriesConfirmed,
                    merchInferred = it.merchInferred,
                    merchConfirmed = it.merchConfirmed,
                    images = it.images,
                )
            }

    suspend fun getArtistInferenceData(dataYear: DataYear) =
        daoEdit().getArtistInferenceData(dataYear)
            .awaitAsList()
            .map {
                ArtistInferenceData(
                    artistId = it.id,
                    name = it.name,
                    socialLinks = it.socialLinks,
                    storeLinks = it.storeLinks,
                    portfolioLinks = it.portfolioLinks,
                    catalogLinks = it.catalogLinks,
                )
            }

    suspend fun getTables(dataYear: DataYear): List<ArtistTable> =
        dao().getTables(dataYear)
            .awaitAsList()
            .mapNotNull {
                // Rallies are tracked by booth, so if one doesn't exist, skip
                val booth = it.booth ?: return@mapNotNull null
                ArtistTable(booth = booth, name = it.name)
            }

    suspend fun getChangelog(dataYear: DataYear, catalogsOnly: Boolean) =
        daoChangelog().getAllEntries(
            dataYear = dataYear,
            catalogsOnly = if (catalogsOnly) 1L else 0L
        )
            .awaitAsList()
            .map {
                ArtistChangelogEntry(
                    artistId = it.artistId,
                    date = it.date,
                    booth = it.booth,
                    name = it.name,
                    seriesInferred = it.seriesInferred,
                    seriesConfirmed = it.seriesConfirmed,
                    merchInferred = it.merchInferred,
                    merchConfirmed = it.merchConfirmed,
                    isBrandNew = it.isBrandNew,
                    images = it.images,
                    isTempImages = it.isTempImages,
                )
            }

    suspend fun getChangelogEntry(dataYear: DataYear, artistId: Uuid, date: String) =
        daoChangelog().getEntry(dataYear, artistId, date)
            .awaitAsOneOrNull()
            ?.let {
                ArtistChangelogEntry(
                    artistId = it.artistId,
                    date = it.date,
                    booth = it.booth,
                    name = it.name,
                    seriesInferred = it.seriesInferred,
                    seriesConfirmed = it.seriesConfirmed,
                    merchInferred = it.merchInferred,
                    merchConfirmed = it.merchConfirmed,
                    isBrandNew = it.isBrandNew,
                    images = it.images,
                    isTempImages = it.isTempImages,
                )
            }

    data class ArtistChangelogEntry(
        val artistId: Uuid,
        val date: String,
        val booth: String?,
        val name: String,
        val seriesInferred: Set<SeriesId>?,
        val seriesConfirmed: Set<SeriesId>?,
        val merchInferred: Set<MerchId>?,
        val merchConfirmed: Set<MerchId>?,
        val isBrandNew: Boolean,
        val images: List<DatabaseImage>?,
        val isTempImages: Boolean,
    )
}
