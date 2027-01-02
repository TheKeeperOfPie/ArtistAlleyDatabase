package com.thekeeperofpie.artistalleydatabase.alley.data

import app.cash.sqldelight.ColumnAdapter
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
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlin.time.Instant
import kotlin.uuid.Uuid

object ColumnAdapters {

    val listStringAdapter = object : ColumnAdapter<List<String>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<List<String>>(databaseValue)

        override fun encode(value: List<String>) = Json.encodeToString(value)
    }

    val setStringAdapter = object : ColumnAdapter<Set<String>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<String>>(databaseValue)

        override fun encode(value: Set<String>) = Json.encodeToString(value)
    }

    val setSerializedSeriesAdapter = object : ColumnAdapter<Set<SerializedSeries>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<SerializedSeries>>(databaseValue)

        override fun encode(value: Set<SerializedSeries>) = Json.encodeToString(value)
    }

    val setSerializedMerchAdapter = object : ColumnAdapter<Set<SerializedMerch>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Set<SerializedMerch>>(databaseValue)

        override fun encode(value: Set<SerializedMerch>) = Json.encodeToString(value)
    }

    val listDatabaseImageAdapter = object : ColumnAdapter<List<DatabaseImage>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<List<DatabaseImage>>(databaseValue)

        override fun encode(value: List<DatabaseImage>) = Json.encodeToString(value)
    }

    val databaseImageAdapter = object : ColumnAdapter<DatabaseImage, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<DatabaseImage>(databaseValue)

        override fun encode(value: DatabaseImage) = Json.encodeToString(value)
    }

    val artistStatusAdapter = object : ColumnAdapter<ArtistStatus, String> {
        override fun decode(databaseValue: String) =
            ArtistStatus.entries.find { it.name == databaseValue } ?: ArtistStatus.UNKNOWN

        override fun encode(value: ArtistStatus) = value.name
    }

    val instantAdapter = object : ColumnAdapter<Instant, String> {
        override fun decode(databaseValue: String) = try {
            Instant.parse(databaseValue)
        } catch (_: IllegalArgumentException) {
            Instant.DISTANT_PAST
        }

        override fun encode(value: Instant) = value.toString()
    }

    val instantEpochSecondsAdapter = object : ColumnAdapter<Instant, Long> {
        override fun decode(databaseValue: Long) = try {
            Instant.fromEpochSeconds(databaseValue)
        } catch (_: IllegalArgumentException) {
            Instant.DISTANT_PAST
        }

        override fun encode(value: Instant) = value.epochSeconds
    }

    private val localDateAdapter = object : ColumnAdapter<LocalDate, String> {
        override fun decode(databaseValue: String) = LocalDate.parse(databaseValue)

        override fun encode(value: LocalDate) = value.toString()
    }

    val uuidAdapter = object : ColumnAdapter<Uuid, String> {
        override fun decode(databaseValue: String) = Uuid.parse(databaseValue)

        override fun encode(value: Uuid) = value.toString()
    }

    val dataYearAdapter = object : ColumnAdapter<DataYear, String> {
        override fun decode(databaseValue: String) =
            DataYear.entries.first { it.serializedName == databaseValue }

        override fun encode(value: DataYear) = value.serializedName
    }

    val tableMinAdapter = object : ColumnAdapter<TableMin, Long> {
        override fun decode(databaseValue: Long) = TableMin.parseFromValue(databaseValue.toInt())

        override fun encode(value: TableMin) = value.serializedValue.toLong()
    }

    val embedsAdapter = object : ColumnAdapter<Map<String, DatabaseImage>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<Map<String, DatabaseImage>>(databaseValue)

        override fun encode(value: Map<String, DatabaseImage>) = Json.encodeToString(value)
    }

    val listSeriesIdAdapter = object : ColumnAdapter<List<SeriesId>, String> {
        override fun decode(databaseValue: String) =
            Json.decodeFromString<List<SeriesId>>(databaseValue)

        override fun encode(value: List<SeriesId>) = Json.encodeToString(value)
    }

    val listMerchIdAdapter = object : ColumnAdapter<List<MerchId>, String> {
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

    val artistEntryAdapter = ArtistEntry.Adapter(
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
    )
    val artistChangelogEntryAdapter = ArtistChangelogEntry.Adapter(
        artistIdAdapter = uuidAdapter,
        dataYearAdapter = dataYearAdapter,
        seriesInferredAdapter = setSeriesIdAdapter,
        seriesConfirmedAdapter = setSeriesIdAdapter,
        merchInferredAdapter = setMerchIdAdapter,
        merchConfirmedAdapter = setMerchIdAdapter,
        imagesAdapter = listDatabaseImageAdapter,
    )
    val stampRallyEntryAdapter = StampRallyEntry.Adapter(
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
    )

    val seriesEntryAdapter = SeriesEntry.Adapter(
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
    )

    val seriesEntryChangelogAdapter = SeriesEntryChangelog.Adapter(
        dateAdapter = localDateAdapter,
        seriesIdsAdapter = setStringAdapter,
        seriesUuidsAdapter = setSeriesIdAdapter,
    )

    val stampRallySeriesConnectionAdapter = StampRallySeriesConnection.Adapter(
        dataYearAdapter = dataYearAdapter,
    )

    val stampRallyMerchConnectionAdapter = StampRallyMerchConnection.Adapter(
        dataYearAdapter = dataYearAdapter,
    )

    val stampRallyPrizeMerchConnectionAdapter = StampRallyPrizeMerchConnection.Adapter(
        dataYearAdapter = dataYearAdapter,
    )

    val stampRallyChangelogEntryAdapter = StampRallyChangelogEntry.Adapter(
        stampRallyIdAdapter = uuidAdapter,
        dataYearAdapter = dataYearAdapter,
        imagesAdapter = listDatabaseImageAdapter,
    )

    val merchEntryAdapter = MerchEntry.Adapter(
        uuidAdapter = uuidAdapter,
    )

    val merchEntryChangelogAdapter = MerchEntryChangelog.Adapter(
        dateAdapter = localDateAdapter,
        merchIdsAdapter = setStringAdapter,
        merchUuidsAdapter = setMerchIdAdapter,
    )
}
