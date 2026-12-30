package com.thekeeperofpie.artistalleydatabase.alley.series

import androidx.paging.PagingSource
import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.alley.database.AlleySqlDatabase
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistAlleyDatabase
import com.thekeeperofpie.artistalleydatabase.alley.database.DaoUtils
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesByIdWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesByIdsWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.database.SeriesQueries
import com.thekeeperofpie.artistalleydatabase.alley.models.AniListType
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesRowId
import com.thekeeperofpie.artistalleydatabase.alley.user.SeriesUserEntry
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListLanguageOption
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesSource
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.PlatformDispatchers
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlin.uuid.Uuid

fun SqlCursor.toSeriesEntry(database: AlleySqlDatabase) =
    database.seriesQueries.getSeriesById("").mapper(this)

fun SqlCursor.toSeriesWithUserData(database: AlleySqlDatabase): SeriesWithUserData =
    database.seriesQueries.getSeriesByIdWithUserData("").mapper(this).toSeriesWithUserData()

fun GetSeriesByIdWithUserData.toSeriesWithUserData() = SeriesWithUserData(
    series = SeriesInfo(
        rowid = SeriesRowId(rowid),
        id = id,
        uuid = Uuid.parse(uuid),
        notes = notes,
        aniListId = aniListId,
        aniListType = AniListType.parse(aniListType),
        wikipediaId = wikipediaId,
        tmdbId = tmdbId,
        tmdbType = tmdbType,
        steamId = steamId,
        steamImagePath = steamImagePath,
        openLibraryId = openLibraryId,
        source = source ?: SeriesSource.NONE,
        titlePreferred = titlePreferred,
        titleEnglish = titleEnglish,
        titleRomaji = titleRomaji,
        titleNative = titleNative,
        synonyms = synonyms.orEmpty(),
        link = link,
    ),
    userEntry = SeriesUserEntry(
        seriesId = uuid,
        favorite = DaoUtils.coerceBooleanForJs(favorite),
        generation = 0,
        updatedAt = updatedAt,
    )
)

fun GetSeriesByIdsWithUserData.toSeriesWithUserData() = SeriesWithUserData(
    series = SeriesInfo(
        rowid = SeriesRowId(rowid),
        id = id,
        uuid = Uuid.parse(uuid),
        notes = notes,
        aniListId = aniListId,
        aniListType = AniListType.parse(aniListType),
        wikipediaId = wikipediaId,
        tmdbId = tmdbId,
        tmdbType = tmdbType,
        steamId = steamId,
        steamImagePath = steamImagePath,
        openLibraryId = openLibraryId,
        source = source ?: SeriesSource.NONE,
        titlePreferred = titlePreferred,
        titleEnglish = titleEnglish,
        titleRomaji = titleRomaji,
        titleNative = titleNative,
        synonyms = synonyms.orEmpty(),
        link = link,
    ),
    userEntry = SeriesUserEntry(
        seriesId = uuid,
        favorite = DaoUtils.coerceBooleanForJs(favorite),
        generation = 0,
        updatedAt = updatedAt,
    )
)

@OptIn(ExperimentalCoroutinesApi::class)
@SingleIn(AppScope::class)
class SeriesEntryDao(
    private val driver: suspend () -> SqlDriver,
    private val database: suspend () -> AlleySqlDatabase,
    private val seriesDao: suspend () -> SeriesQueries = { database().seriesQueries },
) {
    @Inject
    constructor(database: ArtistAlleyDatabase) : this(
        driver = database::driver,
        database = database::database,
    )

    private val selectFields = listOf(
        "rowid",
        "id",
        "uuid",
        "notes",
        "aniListId",
        "aniListType",
        "wikipediaId",
        "tmdbId",
        "tmdbType",
        "steamId",
        "steamImagePath",
        "openLibraryId",
        "source",
        "titlePreferred",
        "titleEnglish",
        "titleRomaji",
        "titleNative",
        "synonyms",
        "link",
        "inferred2024",
        "inferred2025",
        "inferredAnimeExpo2026",
        "inferredAnimeNyc2024",
        "inferredAnimeNyc2025",
        "inferredAnimeNyc2026",
        "confirmed2024",
        "confirmed2025",
        "confirmedAnimeExpo2026",
        "confirmedAnimeNyc2024",
        "confirmedAnimeNyc2025",
        "confirmedAnimeNyc2026",
    ).joinToString { "seriesEntry.$it" }

    suspend fun getSeriesAndImageIds() = seriesDao().getSeriesAndImageIds().awaitAsList()
        .map {
            SeriesImageInfo(
                id = it.id,
                aniListId = it.aniListId,
                wikipediaId = it.wikipediaId,
                tmdbId = it.tmdbId,
                tmdbType = it.tmdbType,
                steamId = it.steamId,
                steamImagePath = it.steamImagePath,
                openLibraryId = it.openLibraryId,
            )
        }
        .associateBy { it.id }

    fun getSeriesById(id: String): Flow<SeriesInfo> =
        flowFromSuspend { seriesDao() }
            .flatMapLatest { it.getSeriesById(id).asFlow().mapToOneOrNull(PlatformDispatchers.IO) }
            .mapLatest { it?.toSeriesInfo() ?: fallbackSeriesWithUserData(id).series }

    fun getSeriesByIdWithUserData(id: String): Flow<SeriesWithUserData> =
        flowFromSuspend { seriesDao() }
            .flatMapLatest {
                it.getSeriesByIdWithUserData(id).asFlow().mapToOneOrNull(PlatformDispatchers.IO)
            }
            .mapLatest { it?.toSeriesWithUserData() ?: fallbackSeriesWithUserData(id) }

    fun getSeriesByIdWithUserData(id: SeriesId): Flow<SeriesWithUserData> =
        getSeriesByIdWithUserData(id.legacyId)

    suspend fun observeSeriesByIdsWithUserData(ids: List<String>): Flow<List<SeriesWithUserData>> {
        if (ids.isEmpty()) return flowOf(emptyList())
        return seriesDao().getSeriesByIdsWithUserData(ids).asFlow()
            .mapToList(PlatformDispatchers.IO)
            .mapLatest { it.associateBy { it.id } }
            .mapLatest { series ->
                ids.map { series[it]?.toSeriesWithUserData() ?: fallbackSeriesWithUserData(it) }
            }
    }

    private fun DataYear.popularityColumn(showOnlyConfirmedTags: Boolean) = when (this) {
        DataYear.ANIME_EXPO_2023 -> ""
        DataYear.ANIME_EXPO_2024 -> if (showOnlyConfirmedTags) {
            "confirmed2024"
        } else {
            "inferred2024"
        }
        DataYear.ANIME_EXPO_2025 -> if (showOnlyConfirmedTags) {
            "confirmed2025"
        } else {
            "inferred2025"
        }
        DataYear.ANIME_EXPO_2026 -> if (showOnlyConfirmedTags) {
            "confirmedAnimeExpo2026"
        } else {
            "inferredAnimeExpo2026"
        }
        DataYear.ANIME_NYC_2024 -> if (showOnlyConfirmedTags) {
            "confirmedAnimeNyc2024"
        } else {
            "inferredAnimeNyc2024"
        }
        DataYear.ANIME_NYC_2025 -> if (showOnlyConfirmedTags) {
            "confirmedAnimeNyc2025"
        } else {
            "inferredAnimeNyc2025"
        }
        DataYear.ANIME_NYC_2026 -> if (showOnlyConfirmedTags) {
            "confirmedAnimeNyc2026"
        } else {
            "inferredAnimeNyc2026"
        }
    }

    fun searchSeries(
        languageOption: AniListLanguageOption,
        year: DataYear,
        query: String,
        randomSeed: Int,
        seriesFilterParams: SeriesSortFilterController.FilterParams,
        favoriteOnly: Boolean = false,
    ): PagingSource<Int, SeriesWithUserData> {
        val queries = query.split(Regex("\\s+"))
        val matchOrQuery = DaoUtils.makeMatchAndQuery(queries)
        val targetColumns = listOfNotNull(
            "id",
            "titleEnglish",
            "titleRomaji",
            "titleNative",
            "titlePreferred",
            "synonyms",
        )
        val matchQuery = buildString {
            append("'{ ${targetColumns.joinToString(separator = " ")} } : $matchOrQuery'")
        }

        val favoritesStatement = "seriesUserEntry.favorite = 1"
            .takeIf { favoriteOnly }.orEmpty()
        val filteredSourcesStatement = getFilteredSourcesStatement(
            seriesFilterParams = seriesFilterParams,
            sourceKey = if (query.isEmpty()) "source" else "sourceAsKey",
            aniListTypeKey = if (query.isEmpty()) "aniListType" else "aniListTypeAsKey",
        )

        val popularityColumn = year.popularityColumn(seriesFilterParams.showOnlyConfirmedTags)
        var whereStatement = ""
        if (favoritesStatement.isNotEmpty() ||
            filteredSourcesStatement.isNotEmpty() ||
            year != DataYear.ANIME_EXPO_2023
        ) {
            whereStatement += "WHERE "
            if (year != DataYear.ANIME_EXPO_2023) {
                whereStatement += "$popularityColumn > 0"
                if (favoritesStatement.isNotEmpty() || filteredSourcesStatement.isNotEmpty()) {
                    whereStatement += " AND "
                }
            }
            whereStatement += favoritesStatement
            if (favoritesStatement.isNotEmpty() && filteredSourcesStatement.isNotEmpty()) {
                whereStatement += " AND"
            }
            whereStatement += filteredSourcesStatement
        }

        val additionalSelectStatement =
            ", seriesEntry_fts.aniListType as aniListTypeAsKey, seriesEntry_fts.source as sourceAsKey, seriesEntry_fts.uuid as uuidAsKey"

        val nameOrderBy = when (languageOption) {
            AniListLanguageOption.DEFAULT -> "titlePreferred"
            AniListLanguageOption.ENGLISH -> "titleEnglish"
            AniListLanguageOption.NATIVE -> "titleNative"
            AniListLanguageOption.ROMAJI -> "titleRomaji"
        }
        val ascending = if (seriesFilterParams.sortAscending) "ASC" else "DESC"
        val sortSuffix = when (seriesFilterParams.sortOption) {
            SeriesSearchSortOption.RANDOM -> "ORDER BY SIN(seriesEntry.rowid + $randomSeed)"
            SeriesSearchSortOption.NAME -> "ORDER BY seriesEntry.$nameOrderBy COLLATE NOCASE"
            SeriesSearchSortOption.POPULARITY -> "ORDER BY seriesEntry." +
                    "${popularityColumn.ifEmpty { "inferred2025" }} COLLATE NOCASE"
        } + " $ascending" + " NULLS LAST"

        if (query.isEmpty()) {
            val joinStatement = """
                LEFT OUTER JOIN seriesUserEntry
                ON seriesEntry.uuid = seriesUserEntry.seriesId
            """.trimIndent()

            val countStatement = """
                SELECT COUNT(*) FROM seriesEntry
                $joinStatement
                $whereStatement
            """.trimIndent()
            val statement = """
                SELECT $selectFields, seriesUserEntry.favorite, seriesUserEntry.updatedAt
                FROM seriesEntry
                $joinStatement
                $whereStatement
                $sortSuffix
            """.trimIndent()

            return DaoUtils.queryPagingSource(
                driver = driver,
                database = database,
                countStatement = countStatement,
                statement = statement,
                tableNames = listOf("seriesEntry", "seriesUserEntry"),
                mapper = { cursor, database -> cursor.toSeriesWithUserData(database) },
            )
        }

        val likeStatement = targetColumns.joinToString(separator = "\nOR ") {
            "(${DaoUtils.makeLikeAndQuery("seriesEntry_fts.$it", queries)})"
        }

        val joinStatement = """
            LEFT OUTER JOIN seriesUserEntry
            ON uuidAsKey = seriesUserEntry.seriesId
        """.trimIndent()

        val countStatement = DaoUtils.buildSearchCountStatement(
            tableName = "seriesEntry",
            ftsTableName = "seriesEntry_fts",
            idField = "id",
            matchQuery = matchQuery,
            likeStatement = likeStatement,
            additionalSelectStatement = additionalSelectStatement,
            additionalJoinStatement = joinStatement,
            andStatement = whereStatement,
        )
        val statement = DaoUtils.buildSearchStatement(
            tableName = "seriesEntry",
            ftsTableName = "seriesEntry_fts",
            select = "$selectFields, seriesUserEntry.favorite, seriesUserEntry.updatedAt",
            idField = "id",
            likeOrderBy = "",
            orderBy = sortSuffix,
            matchQuery = matchQuery,
            likeStatement = likeStatement,
            additionalSelectStatement = additionalSelectStatement,
            additionalJoinStatement = joinStatement,
            andStatement = whereStatement,
        )

        return DaoUtils.queryPagingSource(
            driver = driver,
            database = database,
            countStatement = countStatement,
            statement = statement,
            tableNames = listOf("seriesEntry_fts", "seriesUserEntry"),
            mapper = { cursor, database -> cursor.toSeriesWithUserData(database) },
        )
    }

    suspend fun searchSeriesForAutocomplete(
        query: String,
        dataYear: DataYear? = null,
        showOnlyConfirmedTags: Boolean = false,
    ): List<SeriesInfo> {
        if (query.isBlank()) return emptyList()
        val queries = query.split(Regex("\\s+"))
        val matchOrQuery = DaoUtils.makeMatchAndQuery(queries)
        val targetColumns = listOfNotNull(
            "titleEnglish",
            "titleRomaji",
            "titleNative",
            "synonyms",
        )
        val matchQuery = buildString {
            append("'{ ${targetColumns.joinToString(separator = " ")} } : $matchOrQuery'")
        }

        val likeStatement = targetColumns.joinToString(separator = "\nOR ") {
            "(${DaoUtils.makeLikeAndQuery("seriesEntry_fts.$it", queries)})"
        }

        val whereStatement = dataYear?.popularityColumn(showOnlyConfirmedTags)
            ?.let { "WHERE $it > 0" }
            .orEmpty()

        val statement = DaoUtils.buildSearchStatement(
            tableName = "seriesEntry",
            ftsTableName = "seriesEntry_fts",
            idField = "id",
            likeOrderBy = "ORDER BY rank",
            matchQuery = matchQuery,
            likeStatement = likeStatement,
            andStatement = whereStatement,
            select = selectFields,
        ) + " LIMIT 10"

        val database = database()
        return DaoUtils.makeQuery(
            driver = driver(),
            statement = statement,
            tableNames = listOf("seriesEntry", "seriesEntry_fts"),
            mapper = { it.toSeriesEntry(database) }
        ).awaitAsList().map { it.toSeriesInfo() }
    }

    suspend fun hasRallies(dataYear: DataYear, series: String) =
        seriesDao().getRallyCount(dataYear, series).awaitAsOne() > 0

    suspend fun getSeries() = seriesDao().getSeries().awaitAsList()

    suspend fun getSeriesTitles() = seriesDao().getSeriesTitles().awaitAsList()

    suspend fun getSeriesChangelog() = seriesDao().getSeriesChangelog().awaitAsList()

    private fun getFilteredSourcesStatement(
        seriesFilterParams: SeriesSortFilterController.FilterParams,
        sourceKey: String = "source",
        aniListTypeKey: String = "aniListType",
    ): String {
        val filteredSources = seriesFilterParams.sourceIn
            .flatMap {
                when (it) {
                    SeriesFilterOption.ALL -> SeriesSource.entries
                    SeriesFilterOption.ANIME_MANGA -> listOf(
                        SeriesSource.ANIME,
                        SeriesSource.MANGA,
                    )
                    SeriesFilterOption.GAMES -> listOf(SeriesSource.GAME, SeriesSource.VIDEO_GAME)
                    SeriesFilterOption.TV -> listOf(SeriesSource.TV)
                    SeriesFilterOption.MOVIES -> listOf(SeriesSource.MOVIE)
                    SeriesFilterOption.BOOKS -> listOf(
                        SeriesSource.BOOK,
                        SeriesSource.LIGHT_NOVEL,
                        SeriesSource.NOVEL
                    )
                    SeriesFilterOption.WEB_SERIES -> listOf(
                        SeriesSource.WEB_NOVEL,
                        SeriesSource.WEB_SERIES,
                        SeriesSource.WEBTOON,
                    )
                    SeriesFilterOption.VISUAL_NOVELS -> listOf(SeriesSource.VISUAL_NOVEL)
                    SeriesFilterOption.MUSIC -> listOf(SeriesSource.MUSIC)
                    SeriesFilterOption.MULTIMEDIA -> listOf(SeriesSource.MULTIMEDIA_PROJECT)
                    SeriesFilterOption.VTUBERS -> listOf(SeriesSource.VTUBER)
                    SeriesFilterOption.OTHER -> listOf(
                        SeriesSource.COMIC,
                        SeriesSource.NONE,
                        SeriesSource.OTHER,
                    )
                }
            }

        if (filteredSources.isEmpty()) return ""

        var statement = "("
        filteredSources.forEachIndexed { index, source ->
            if (index != 0) {
                statement += " OR "
            }
            statement += "$sourceKey = '${source.name}'"
        }
        if (filteredSources.contains(SeriesSource.ANIME)) {
            statement += " OR $aniListTypeKey = 'ANIME'"
        }
        if (filteredSources.contains(SeriesSource.MANGA)) {
            statement += " OR $aniListTypeKey = 'MANGA'"
        }
        statement += ")"
        return statement
    }

    private fun fallbackSeriesWithUserData(id: String) = SeriesWithUserData(
        series = SeriesInfo.fake(id),
        userEntry = SeriesUserEntry(
            seriesId = id,
            favorite = false,
            generation = 0,
            updatedAt = null,
        )
    )
}
