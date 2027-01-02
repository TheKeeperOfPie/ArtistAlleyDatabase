import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.thekeeperofpie.artistalleydatabase.alley.data.ArtistChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.ArtistEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntryChangelog
import com.thekeeperofpie.artistalleydatabase.alley.data.SeriesEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.SeriesEntryChangelog
import com.thekeeperofpie.artistalleydatabase.alley.data.StampRallyChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.StampRallyEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.StampRallyMerchConnection
import com.thekeeperofpie.artistalleydatabase.alley.data.StampRallyPrizeMerchConnection
import com.thekeeperofpie.artistalleydatabase.alley.data.StampRallySeriesConnection
import com.thekeeperofpie.artistalleydatabase.alley.form.data.ArtistFormEntryHistory
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistNotes
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.MerchUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.SeriesUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.StampRallyNotes
import com.thekeeperofpie.artistalleydatabase.alley.user.StampRallyUserEntry
import com.thekeeperofpie.artistalleydatabase.build_logic.edit.BuildLogicEditDatabase
import com.thekeeperofpie.artistalleydatabase.build_logic.form.BuildLogicFormDatabase
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.ArtistEntry2023
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.ArtistEntry2024
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.ArtistEntry2025
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.ArtistEntryAnimeExpo2026
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.ArtistEntryAnimeNyc2024
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.ArtistEntryAnimeNyc2025
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.ArtistEntryAnimeNyc2026
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.StampRallyEntry2023
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.StampRallyEntry2024
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.StampRallyEntry2025
import com.thekeeperofpie.artistalleydatabase.buildlogic.edit.StampRallyEntryAnimeExpo2026
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesSource
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TableMin
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TmdbType
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.VersionCatalogsExtension
import java.io.File
import java.util.zip.CRC32
import kotlin.time.Instant
import kotlin.time.measureTimedValue
import kotlin.uuid.Uuid

context(task: Task)
internal inline fun <T> trackStage(name: String, block: () -> T): T {
    val (value, duration) = measureTimedValue { block() }
    task.logger.lifecycle("${task.name} $name took $duration")
    return value
}

internal object Utils {

    internal val listStringAdapter = object : ColumnAdapter<List<String>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<List<String>>(databaseValue)

        override fun encode(value: List<String>) = Json.encodeToString(value)
    }

    internal val setStringAdapter = object : ColumnAdapter<Set<String>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<String>>(databaseValue)

        override fun encode(value: Set<String>) = Json.encodeToString(value)
    }

    private val dataYearAdapter = object : ColumnAdapter<DataYear, String> {
        override fun decode(databaseValue: String) =
            DataYear.entries.first { it.serializedName == databaseValue }

        override fun encode(value: DataYear) = value.serializedName
    }

    private val listDatabaseImageAdapter = object : ColumnAdapter<List<DatabaseImage>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<List<DatabaseImage>>(databaseValue)

        override fun encode(value: List<DatabaseImage>) = Json.encodeToString(value)
    }

    private val databaseImageAdapter = object : ColumnAdapter<DatabaseImage, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<DatabaseImage>(databaseValue)

        override fun encode(value: DatabaseImage) = Json.encodeToString(value)
    }

    private val artistStatusAdapter = object : ColumnAdapter<ArtistStatus, String> {
        override fun decode(databaseValue: String) =
            ArtistStatus.entries.find { it.name == databaseValue } ?: ArtistStatus.UNKNOWN

        override fun encode(value: ArtistStatus) = value.name
    }

    private val instantAdapter = object : ColumnAdapter<Instant, String> {
        override fun decode(databaseValue: String) = try {
            Instant.parse(databaseValue)
        } catch (_: IllegalArgumentException) {
            Instant.DISTANT_PAST
        }

        override fun encode(value: Instant) = value.toString()
    }

    private val localDateAdapter = object : ColumnAdapter<LocalDate, String> {
        override fun decode(databaseValue: String) = LocalDate.parse(databaseValue)

        override fun encode(value: LocalDate) = value.toString()
    }

    val uuidAdapter = object : ColumnAdapter<Uuid, String> {
        override fun decode(databaseValue: String) = Uuid.parse(databaseValue)

        override fun encode(value: Uuid) = value.toString()
    }

    val tableMinAdapter = object : ColumnAdapter<TableMin, Long> {
        override fun decode(databaseValue: Long) = TableMin.parseFromValue(databaseValue.toInt())

        override fun encode(value: TableMin) = value.serializedValue.toLong()
    }

    private val embedsAdapter = object : ColumnAdapter<Map<String, DatabaseImage>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Map<String, DatabaseImage>>(databaseValue)

        override fun encode(value: Map<String, DatabaseImage>) = Json.encodeToString(value)
    }

    private val setSerializedSeriesAdapter = object : ColumnAdapter<Set<SerializedSeries>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<SerializedSeries>>(databaseValue)

        override fun encode(value: Set<SerializedSeries>) = Json.encodeToString(value)
    }

    private val setSerializedMerchAdapter = object : ColumnAdapter<Set<SerializedMerch>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<SerializedMerch>>(databaseValue)

        override fun encode(value: Set<SerializedMerch>) = Json.encodeToString(value)
    }

    private val listSeriesIdAdapter = object : ColumnAdapter<List<SeriesId>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<List<SeriesId>>(databaseValue)

        override fun encode(value: List<SeriesId>) = Json.encodeToString(value)
    }

    private val listMerchIdAdapter = object : ColumnAdapter<List<MerchId>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<List<MerchId>>(databaseValue)

        override fun encode(value: List<MerchId>) = Json.encodeToString(value)
    }

    private val setSeriesIdAdapter = object : ColumnAdapter<Set<SeriesId>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<SeriesId>>(databaseValue)

        override fun encode(value: Set<SeriesId>) = Json.encodeToString(value)
    }

    private val setMerchIdAdapter = object : ColumnAdapter<Set<MerchId>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<MerchId>>(databaseValue)

        override fun encode(value: Set<MerchId>) = Json.encodeToString(value)
    }

    fun hash(file: File, vararg inputs: Any): Long {
        val crc32 = CRC32()
        inputs.forEach {
            crc32.update(it.toString().toByteArray())
        }
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (input.read(buffer).also { bytesRead = it } != -1) {
                crc32.update(buffer, 0, bytesRead)
            }
        }
        return crc32.value
    }

    context(task: Task)
    suspend fun readSqlFile(driver: SqlDriver, database: Transacter, sqlFile: File): Boolean {
        val sqlText = sqlFile.readText().lines().joinToString("\n") {
            it.replace("CREATE TABLE", "CREATE TABLE IF NOT EXISTS")
                .replace("INSERT INTO", "INSERT OR REPLACE INTO")
        }

        return readSqlFile(driver, database, sqlText, sqlFile.absolutePath)
    }

    context(task: Task)
    suspend fun readSqlFile(
        driver: SqlDriver,
        database: Transacter,
        sqlText: String,
        filePath: String? = null,
    ): Boolean = try {
        database.transaction {
            val statements = mutableListOf<String>()
            val statement = StringBuilder()
            var inQuote = false
            sqlText.forEach {
                if (it == '\'') {
                    inQuote = !inQuote
                }
                if (it == ';' && !inQuote) {
                    statement.toString()
                        .trim()
                        .takeIf { it.isNotEmpty() }
                        ?.let(statements::add)
                    statement.clear()
                } else {
                    statement.append(it)
                }
            }
            statement.toString()
                .trim()
                .takeIf { it.isNotEmpty() }
                ?.let(statements::add)

            statements.forEach {
                driver.execute(null, it, 0)
            }
        }
        true
    } catch (throwable: Throwable) {
        currentCoroutineContext().ensureActive()
        try {
            driver.execute(null, "ROLLBACK TRANSACTION", 0).await()
        } catch (_: Throwable) {
            currentCoroutineContext().ensureActive()
        }
        task.logger.error("Failed to read $filePath", throwable)
        false
    }

    fun createEditDatabase(): Pair<JdbcSqliteDriver, BuildLogicEditDatabase> {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        return driver to createEditDatabase(driver)
    }

    fun createEditDatabase(driver: SqlDriver): BuildLogicEditDatabase {
        try {
            BuildLogicEditDatabase.Schema.create(driver)
        } catch (_: Throwable) {
            Thread.sleep(5000)
            BuildLogicEditDatabase.Schema.create(driver)
        }
        val database = BuildLogicEditDatabase(
            driver = driver,
            artistEntry2023Adapter = ArtistEntry2023.Adapter(
                artistNamesAdapter = listStringAdapter,
                linksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
            ),
            artistEntry2024Adapter = ArtistEntry2024.Adapter(
                linksAdapter = listStringAdapter,
                storeLinksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                seriesInferredAdapter = listStringAdapter,
                seriesConfirmedAdapter = listStringAdapter,
                merchInferredAdapter = listStringAdapter,
                merchConfirmedAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                fallbackImageYearAdapter = dataYearAdapter,
            ),
            artistEntry2025Adapter = ArtistEntry2025.Adapter(
                linksAdapter = listStringAdapter,
                storeLinksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                seriesInferredAdapter = listStringAdapter,
                seriesConfirmedAdapter = listStringAdapter,
                merchInferredAdapter = listStringAdapter,
                merchConfirmedAdapter = listStringAdapter,
                commissionsAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                fallbackImageYearAdapter = dataYearAdapter,
            ),
            artistEntryAnimeExpo2026Adapter = ArtistEntryAnimeExpo2026.Adapter(
                statusAdapter = artistStatusAdapter,
                socialLinksAdapter = listStringAdapter,
                storeLinksAdapter = listStringAdapter,
                portfolioLinksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                seriesInferredAdapter = listStringAdapter,
                seriesConfirmedAdapter = listStringAdapter,
                merchInferredAdapter = listStringAdapter,
                merchConfirmedAdapter = listStringAdapter,
                commissionsAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                tempImagesAdapter = listDatabaseImageAdapter,
                profileImageAdapter = databaseImageAdapter,
                fallbackImageYearAdapter = dataYearAdapter,
                embedsAdapter = embedsAdapter,
                lastEditTimeAdapter = instantAdapter,
            ),
            artistEntryAnimeNyc2024Adapter = ArtistEntryAnimeNyc2024.Adapter(
                linksAdapter = listStringAdapter,
                storeLinksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                seriesInferredAdapter = listStringAdapter,
                seriesConfirmedAdapter = listStringAdapter,
                merchInferredAdapter = listStringAdapter,
                merchConfirmedAdapter = listStringAdapter,
                commissionsAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                fallbackImageYearAdapter = dataYearAdapter,
            ),
            artistEntryAnimeNyc2025Adapter = ArtistEntryAnimeNyc2025.Adapter(
                linksAdapter = listStringAdapter,
                storeLinksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                seriesInferredAdapter = listStringAdapter,
                seriesConfirmedAdapter = listStringAdapter,
                merchInferredAdapter = listStringAdapter,
                merchConfirmedAdapter = listStringAdapter,
                commissionsAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                fallbackImageYearAdapter = dataYearAdapter,
            ),
            artistEntryAnimeNyc2026Adapter = ArtistEntryAnimeNyc2026.Adapter(
                statusAdapter = artistStatusAdapter,
                socialLinksAdapter = listStringAdapter,
                storeLinksAdapter = listStringAdapter,
                portfolioLinksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                seriesInferredAdapter = listStringAdapter,
                seriesConfirmedAdapter = listStringAdapter,
                merchInferredAdapter = listStringAdapter,
                merchConfirmedAdapter = listStringAdapter,
                commissionsAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                tempImagesAdapter = listDatabaseImageAdapter,
                profileImageAdapter = databaseImageAdapter,
                fallbackImageYearAdapter = dataYearAdapter,
                embedsAdapter = embedsAdapter,
                lastEditTimeAdapter = instantAdapter,
            ),
            artistEntryAdapter = ArtistEntry.Adapter(
                idAdapter = uuidAdapter,
                dataYearAdapter = dataYearAdapter,
                statusAdapter = artistStatusAdapter,
                socialLinksAdapter = listStringAdapter,
                storeLinksAdapter = listStringAdapter,
                portfolioLinksAdapter = listStringAdapter,
                catalogLinksAdapter = listStringAdapter,
                seriesInferredAdapter = listStringAdapter,
                seriesInferredIdsAdapter = listSeriesIdAdapter,
                seriesConfirmedAdapter = listStringAdapter,
                seriesConfirmedIdsAdapter = listSeriesIdAdapter,
                merchInferredAdapter = listStringAdapter,
                merchInferredIdsAdapter = listMerchIdAdapter,
                merchConfirmedAdapter = listStringAdapter,
                merchConfirmedIdsAdapter = listMerchIdAdapter,
                commissionsAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                tempImagesAdapter = listDatabaseImageAdapter,
                profileImageAdapter = databaseImageAdapter,
                fallbackImageYearAdapter = dataYearAdapter,
                embedsAdapter = embedsAdapter,
                lastEditTimeAdapter = instantAdapter,
            ),
            artistChangelogEntryAdapter = ArtistChangelogEntry.Adapter(
                artistIdAdapter = uuidAdapter,
                dataYearAdapter = dataYearAdapter,
                seriesInferredAdapter = setSeriesIdAdapter,
                seriesConfirmedAdapter = setSeriesIdAdapter,
                merchInferredAdapter = setMerchIdAdapter,
                merchConfirmedAdapter = setMerchIdAdapter,
                imagesAdapter = listDatabaseImageAdapter,
            ),
            stampRallyEntry2023Adapter = StampRallyEntry2023.Adapter(
                tablesAdapter = listStringAdapter,
                linksAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
            ),
            stampRallyEntry2024Adapter = StampRallyEntry2024.Adapter(
                tablesAdapter = listStringAdapter,
                linksAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                tableMinAdapter = tableMinAdapter,
            ),
            stampRallyEntry2025Adapter = StampRallyEntry2025.Adapter(
                tablesAdapter = listStringAdapter,
                linksAdapter = listStringAdapter,
                seriesAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                tableMinAdapter = tableMinAdapter,
            ),
            stampRallyEntryAnimeExpo2026Adapter = StampRallyEntryAnimeExpo2026.Adapter(
                tablesAdapter = listStringAdapter,
                startTablesAdapter = setStringAdapter,
                endTablesAdapter = setStringAdapter,
                linksAdapter = listStringAdapter,
                tableMinAdapter = tableMinAdapter,
                prizeMerchAdapter = listStringAdapter,
                seriesAdapter = listStringAdapter,
                merchAdapter = listStringAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                lastEditTimeAdapter = instantAdapter,
            ),
            stampRallyEntryAdapter = StampRallyEntry.Adapter(
                dataYearAdapter = dataYearAdapter,
                tablesAdapter = listStringAdapter,
                startTablesAdapter = setStringAdapter,
                endTablesAdapter = setStringAdapter,
                linksAdapter = listStringAdapter,
                tableMinAdapter = tableMinAdapter,
                prizeMerchAdapter = listStringAdapter,
                prizeMerchIdsAdapter = listMerchIdAdapter,
                seriesAdapter = listStringAdapter,
                seriesIdsAdapter = listSeriesIdAdapter,
                merchAdapter = listStringAdapter,
                merchIdsAdapter = listMerchIdAdapter,
                imagesAdapter = listDatabaseImageAdapter,
                lastEditTimeAdapter = instantAdapter,
            ),
            stampRallyChangelogEntryAdapter = StampRallyChangelogEntry.Adapter(
                stampRallyIdAdapter = uuidAdapter,
                dataYearAdapter = dataYearAdapter,
                imagesAdapter = listDatabaseImageAdapter,
            ),
            artistNotesAdapter = ArtistNotes.Adapter(
                dataYearAdapter = dataYearAdapter,
                updatedAtAdapter = instantAdapter,
            ),
            artistUserEntryAdapter = ArtistUserEntry.Adapter(
                dataYearAdapter = dataYearAdapter,
                updatedAtAdapter = instantAdapter,
            ),
            seriesEntryAdapter = SeriesEntry.Adapter(
                uuidAdapter = uuidAdapter,
                sourceAdapter = object : ColumnAdapter<SeriesSource, String> {
                    override fun decode(databaseValue: String) =
                        SeriesSource.entries.find { it.name == databaseValue }
                            ?: SeriesSource.NONE

                    override fun encode(value: SeriesSource) = value.name
                },
                synonymsAdapter = listStringAdapter,
                tmdbTypeAdapter = object : ColumnAdapter<TmdbType, String> {
                    override fun decode(databaseValue: String) =
                        TmdbType.entries.find { it.name == databaseValue }
                            ?: TmdbType.TV

                    override fun encode(value: TmdbType) = value.name
                },
            ),
            seriesEntryChangelogAdapter = SeriesEntryChangelog.Adapter(
                dateAdapter = localDateAdapter,
                seriesIdsAdapter = setStringAdapter,
                seriesUuidsAdapter = setSeriesIdAdapter,
            ),
            seriesUserEntryAdapter = SeriesUserEntry.Adapter(
                updatedAtAdapter = instantAdapter,
            ),
            stampRallySeriesConnectionAdapter = StampRallySeriesConnection.Adapter(
                dataYearAdapter = dataYearAdapter,
            ),
            stampRallyMerchConnectionAdapter = StampRallyMerchConnection.Adapter(
                dataYearAdapter = dataYearAdapter,
            ),
            stampRallyNotesAdapter = StampRallyNotes.Adapter(
                updatedAtAdapter = instantAdapter,
            ),
            stampRallyPrizeMerchConnectionAdapter = StampRallyPrizeMerchConnection.Adapter(
                dataYearAdapter = dataYearAdapter,
            ),
            stampRallyUserEntryAdapter = StampRallyUserEntry.Adapter(
                updatedAtAdapter = instantAdapter,
            ),
            merchEntryAdapter = MerchEntry.Adapter(
                uuidAdapter = uuidAdapter,
            ),
            merchEntryChangelogAdapter = MerchEntryChangelog.Adapter(
                dateAdapter = localDateAdapter,
                merchIdsAdapter = setStringAdapter,
                merchUuidsAdapter = setMerchIdAdapter,
            ),
            merchUserEntryAdapter = MerchUserEntry.Adapter(
                updatedAtAdapter = instantAdapter,
            ),
        )
        return database
    }

    fun createFormDatabase(): Pair<JdbcSqliteDriver, BuildLogicFormDatabase> {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            BuildLogicFormDatabase.Schema.create(driver)
        } catch (_: Throwable) {
            Thread.sleep(5000)
            BuildLogicFormDatabase.Schema.create(driver)
        }
        val database = BuildLogicFormDatabase(
            driver = driver,
            artistFormEntryHistoryAdapter = ArtistFormEntryHistory.Adapter(
                artistIdAdapter = uuidAdapter,
                dataYearAdapter = dataYearAdapter,
                beforeSocialLinksAdapter = listStringAdapter,
                beforeStoreLinksAdapter = listStringAdapter,
                beforePortfolioLinksAdapter = listStringAdapter,
                beforeCatalogLinksAdapter = listStringAdapter,
                beforeCommissionsAdapter = listStringAdapter,
                beforeSeriesInferredAdapter = setSerializedSeriesAdapter,
                beforeSeriesConfirmedAdapter = setSerializedSeriesAdapter,
                beforeMerchInferredAdapter = setSerializedMerchAdapter,
                beforeMerchConfirmedAdapter = setSerializedMerchAdapter,
                beforeImagesAdapter = listDatabaseImageAdapter,
                beforeProfileImageAdapter = databaseImageAdapter,
                afterSocialLinksAdapter = listStringAdapter,
                afterStoreLinksAdapter = listStringAdapter,
                afterPortfolioLinksAdapter = listStringAdapter,
                afterCatalogLinksAdapter = listStringAdapter,
                afterCommissionsAdapter = listStringAdapter,
                afterSeriesInferredAdapter = setSerializedSeriesAdapter,
                afterSeriesConfirmedAdapter = setSerializedSeriesAdapter,
                afterMerchInferredAdapter = setSerializedMerchAdapter,
                afterMerchConfirmedAdapter = setSerializedMerchAdapter,
                afterImagesAdapter = listDatabaseImageAdapter,
                afterProfileImageAdapter = databaseImageAdapter,
                timestampAdapter = instantAdapter,
            )
        )
        return driver to database
    }
}

fun Project.resolveLibraries(vararg names: String) = names.map {
    val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
    try {
        libs.findLibrary(it.removePrefix("libs.").removePrefix("kspProcessors.")).get()
    } catch (t: Throwable) {
        throw IllegalArgumentException("Failed to find $it", t)
    }
}
