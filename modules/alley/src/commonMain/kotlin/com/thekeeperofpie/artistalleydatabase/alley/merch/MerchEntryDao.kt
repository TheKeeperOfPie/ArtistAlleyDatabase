package com.thekeeperofpie.artistalleydatabase.alley.merch

import androidx.paging.PagingSource
import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.alley.data.ColumnAdapters
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.AlleySqlDatabase
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistAlleyDatabase
import com.thekeeperofpie.artistalleydatabase.alley.database.DaoUtils
import com.thekeeperofpie.artistalleydatabase.alley.database.GetMerchById
import com.thekeeperofpie.artistalleydatabase.alley.database.MerchQueries
import com.thekeeperofpie.artistalleydatabase.alley.database.getBooleanFixed
import com.thekeeperofpie.artistalleydatabase.alley.user.MerchUserEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TagYearFlag
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.PlatformDispatchers
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlin.uuid.Uuid

fun SqlCursor.toMerchEntry() = MerchEntry(
    name = getString(0)!!,
    uuid = Uuid.parse(getString(1)!!),
    notes = getString(2),
    categories = getString(3),
    yearFlags = getLong(4)!!,
)

fun SqlCursor.toMerchWithUserData(): MerchWithUserData {
    val uuid = getString(1)!!
    return MerchWithUserData(
        merch = MerchEntry(
            name = getString(0)!!,
            uuid = Uuid.parse(uuid),
            notes = getString(2),
            categories = getString(3),
            yearFlags = getLong(4)!!,
        ),
        userEntry = MerchUserEntry(
            merchId = uuid,
            favorite = getBooleanFixed(5),
            generation = 0,
            updatedAt = getString(6)?.let(ColumnAdapters.instantAdapter::decode),
        )
    )
}

fun GetMerchById.toMerchWithUserData() = MerchWithUserData(
    merch = MerchEntry(
        name = name,
        uuid = uuid,
        notes = notes,
        categories = categories,
        yearFlags = yearFlags,
    ),
    userEntry = MerchUserEntry(
        merchId = uuid.toString(),
        favorite = DaoUtils.coerceBooleanForJs(favorite),
        generation = 0,
        updatedAt = updatedAt,
    )
)

@OptIn(ExperimentalCoroutinesApi::class)
@SingleIn(AppScope::class)
class MerchEntryDao(
    private val driver: suspend () -> SqlDriver,
    private val database: suspend () -> AlleySqlDatabase,
    private val merchDao: suspend () -> MerchQueries = { database().merchQueries },
) {
    @Inject
    constructor(database: ArtistAlleyDatabase) : this(
        driver = database::driver,
        database = database::database,
    )

    private val selectFields = listOf(
        "name",
        "uuid",
        "notes",
        "categories",
        "yearFlags",
    ).joinToString { "merchEntry.$it" }

    fun getMerchById(id: String) = flowFromSuspend { merchDao() }
        .flatMapLatest {
            it.getMerchById(id).asFlow().mapToOneOrNull(PlatformDispatchers.IO)
        }
        .mapLatest { it?.toMerchWithUserData() }

    fun getMerchById(id: MerchId) = getMerchById(id.legacyId)

    fun getMerch(
        year: DataYear,
        favoriteOnly: Boolean = false,
    ): PagingSource<Int, MerchWithUserData> {
        val favoritePrefix = if (favoriteOnly) {
            "merchUserEntry.favorite = 1 AND "
        } else {
            ""
        }

        val joinStatement = """
            LEFT OUTER JOIN merchUserEntry
            ON merchEntry.uuid = merchUserEntry.merchId
        """.trimIndent()

        val flag = TagYearFlag.getFlag(year, false)
        val yearFilter = "(yearFlags & $flag) != 0"
        val countStatement = """
            SELECT COUNT(*) FROM merchEntry
            $joinStatement
            WHERE $favoritePrefix $yearFilter
        """.trimIndent()
        val statement = """
            SELECT $selectFields, merchUserEntry.favorite, merchUserEntry.updatedAt FROM merchEntry
            $joinStatement
            WHERE $favoritePrefix $yearFilter
            ORDER BY name COLLATE NOCASE
        """.trimIndent()
        return DaoUtils.queryPagingSource(
            driver = driver,
            database = database,
            countStatement = countStatement,
            statement = statement,
            tableNames = listOf("merchEntry", "merchUserEntry"),
            mapper = { cursor, _ -> cursor.toMerchWithUserData() },
        )
    }

    suspend fun getMerchEntries(year: DataYear): List<MerchEntry> =
        merchDao().getMerchEntries(TagYearFlag.getFlag(year, confirmed = false))
            .awaitAsList()
            .filterNot { it.name.contains("Commissions") }

    suspend fun getFandomMerchEntries(year: DataYear) =
        merchDao().getFandomMerchEntries(year).awaitAsList()

    suspend fun getPrizeMerchEntries(year: DataYear) =
        merchDao().getPrizeMerchEntries(year).awaitAsList()

    fun searchMerch(
        year: DataYear,
        query: String,
        favoriteOnly: Boolean = false,
    ): PagingSource<Int, MerchWithUserData> {
        val queries = query.split(Regex("\\s+"))
        val matchOrQuery = DaoUtils.makeMatchAndQuery(queries)
        val likeAndQuery = DaoUtils.makeLikeAndQuery("merchEntry_fts.name", queries)

        val matchQuery = "'{ name notes } : $matchOrQuery'"

        val joinStatement = """
            LEFT OUTER JOIN merchUserEntry
            ON uuidAsKey = merchUserEntry.merchId
        """.trimIndent()

        val andClauses = buildList {
            if (favoriteOnly) {
                add("WHERE merchUserEntry.favorite = 1")
            }

            val flag = TagYearFlag.getFlag(year, false)
            add("(yearFlags & $flag) != 0")
        }
        val andStatement = andClauses.takeIf { it.isNotEmpty() }
            ?.joinToString(prefix = "WHERE ", separator = "\nAND ").orEmpty()

        val countStatement = DaoUtils.buildSearchCountStatement(
            tableName = "merchEntry",
            ftsTableName = "merchEntry_fts",
            idField = "name",
            matchQuery = matchQuery,
            likeStatement = likeAndQuery,
            additionalSelectStatement = ", merchEntry_fts.uuid as uuidAsKey",
            additionalJoinStatement = joinStatement,
            andStatement = andStatement,
        )
        val statement = DaoUtils.buildSearchStatement(
            tableName = "merchEntry",
            ftsTableName = "merchEntry_fts",
            select = "$selectFields, merchUserEntry.favorite, merchUserEntry.updatedAt",
            idField = "name",
            likeOrderBy = "ORDER BY merchEntry_fts.name COLLATE NOCASE",
            matchQuery = matchQuery,
            likeStatement = likeAndQuery,
            additionalSelectStatement = ", merchEntry_fts.uuid as uuidAsKey",
            additionalJoinStatement = joinStatement,
            andStatement = andStatement,
        )

        return DaoUtils.queryPagingSource(
            driver = driver,
            database = database,
            countStatement = countStatement,
            statement = statement,
            tableNames = listOf("merchEntry_fts", "merchUserEntry"),
            mapper = { cursor, _ -> cursor.toMerchWithUserData() },
        )
    }

    suspend fun searchMerchForAutocomplete(
        query: String,
        dataYear: DataYear? = null,
        showOnlyConfirmedTags: Boolean = false,
    ): List<MerchEntry> {
        if (query.isBlank()) return emptyList()
        val queries = query.split(Regex("\\s+"))
        val matchOrQuery = DaoUtils.makeMatchAndQuery(queries)
        val targetColumns = listOfNotNull(
            "name",
        )
        val matchQuery = buildString {
            append("'{ ${targetColumns.joinToString(separator = " ")} } : $matchOrQuery'")
        }

        val likeStatement = targetColumns.joinToString(separator = "\nOR ") {
            "(${DaoUtils.makeLikeAndQuery("merchEntry_fts.$it", queries)})"
        }

        val whereStatement = if (dataYear != null) {
            val flag = TagYearFlag.getFlag(dataYear, confirmed = showOnlyConfirmedTags)
            "WHERE (yearFlags & $flag) != 0"
        } else {
            ""
        }

        val statement = DaoUtils.buildSearchStatement(
            tableName = "merchEntry",
            ftsTableName = "merchEntry_fts",
            idField = "name",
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
            tableNames = listOf("merchEntry", "merchEntry_fts"),
            mapper = { it.toMerchEntry() }
        ).awaitAsList()
    }

    suspend fun getMerch() = merchDao().getMerch().awaitAsList()

    suspend fun getMerchChangelog() = merchDao().getMerchChangelog().awaitAsList()
}
