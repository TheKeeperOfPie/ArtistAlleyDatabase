package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import app.cash.sqldelight.async.coroutines.awaitAsList
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistAlleyDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.form.ArtistFormAccessKey
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyBackendEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TableMin
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

object DebugTestData {

    private var initialized = false

    suspend fun initialize(
        alleyDatabase: ArtistAlleyDatabase,
        editRemoteDatabase: AlleyEditRemoteDatabase,
        formRemoteDatabase: AlleyFormRemoteDatabase,
    ) {
        if (initialized) return
        initialized = true

        val seriesByLegacyId = alleyDatabase.database().seriesQueries.getSeries().awaitAsList()
            .associate { (val id, val uuid) -> id to SeriesId(uuid, id) }
        val merchByLegacyId = alleyDatabase.database().merchQueries.getMerch().awaitAsList()
            .associate { (val name, val uuid) -> name to MerchId(uuid, name) }

        val dataYear = DataYear.LATEST
        val artist = initializeTestArtist(
            dataYear = dataYear,
            remoteDatabase = editRemoteDatabase,
            seriesByLegacyId = seriesByLegacyId,
            merchByLegacyId = merchByLegacyId,
        )
        val seriesInferred = artist.seriesInferred.drop(1) + SerializedSeries.Custom("SeriesD")
        val merchConfirmed =
            artist.merchConfirmed.drop(1) + SerializedMerch.Merch(merchByLegacyId["Photocards"]!!)
        val artistAfter = artist.copy(
            name = artist.name + " - edited",
            summary = "New description",
            seriesInferred = seriesInferred.toSet(),
            merchConfirmed = merchConfirmed.toSet(),
        )

        val stampRally = initializeTestStampRally(
            dataYear = dataYear,
            database = editRemoteDatabase,
            seriesByLegacyId = seriesByLegacyId,
            merchByLegacyId = merchByLegacyId,
        )
        val stampRallyAfter = stampRally?.copy(
            fandom = stampRally.fandom + " - edited",
            tables = listOf("C38", "C39", "C41"),
            prizeLimit = 25,
            series = (stampRally.series.drop(1) + SerializedSeries.Custom("SeriesD")).toSet(),
            merch = (stampRally.merch.drop(1) + SerializedMerch.Merch(merchByLegacyId["Photocards"]!!)).toSet(),
        )

        editRemoteDatabase
            .generateFormLink(
                dataYear = artist.dataYear,
                artistId = artist.id,
                forceRegenerate = false,
            )
            ?.substringAfter("${AlleyCryptography.ACCESS_KEY_PARAM}=")
            ?.let(ArtistFormAccessKey::setKey)
        formRemoteDatabase.saveArtist(
            artist.dataYear,
            beforeArtist = artist,
            afterArtist = artistAfter,
            beforeStampRallies = listOfNotNull(stampRally),
            afterStampRallies = listOfNotNull(stampRallyAfter),
            deletedRallyIds = emptyList(),
            formNotes = "Some test artist form notes",
        )

        editRemoteDatabase.submitRemoteArtistData(
            dataYear = dataYear,
            data = listOf(
                ArtistRemoteEntry(
                    confirmedId = null,
                    booth = "C38",
                    name = "First last",
                    summary = "New remote synced summary",
                    links = artist.socialLinks + "https://instagram.com/example" + "https://example.carrd.co",
                    timestamp = Clock.System.now(),
                ),
                ArtistRemoteEntry(
                    confirmedId = null,
                    booth = "C42",
                    name = "Second third",
                    summary = "Other artist remote synced summary",
                    links = listOf("https://bsky.app/example", "https://example2.carrd.co"),
                    timestamp = Clock.System.now(),
                ),
            )
        )
    }

    private suspend fun initializeTestArtist(
        dataYear: DataYear,
        remoteDatabase: AlleyEditRemoteDatabase,
        seriesByLegacyId: Map<String, SeriesId>,
        merchByLegacyId: Map<String, MerchId>,
    ): ArtistBackendEntry {
        // Seed some initial data to make it easier to test out features locally
        val artistUpdates = listOf<(ArtistBackendEntry) -> ArtistBackendEntry>(
            { it.copy(name = "First Last", lastEditor = "firstlast@example.org") },
            { it.copy(summary = "Description", lastEditor = "fakeemail@example.com") },
            {
                it.copy(
                    socialLinks = listOf(
                        "https://example.com/social",
                        "https://example.com/profile",
                    ),
                    notes = "Test notes",
                    editorNotes = "Added links",
                )
            },
            {
                it.copy(
                    storeLinks = listOf("https://example.org/store"),
                    portfolioLinks = listOf("https://example.net/portfolio"),
                    notes = "",
                )
            },
            {
                it.copy(
                    commissions = listOf("On-site", "Online"),
                    notes = "More test notes",
                    editorNotes = "Added commissions",
                )
            },
            {
                val seriesInferred =
                    setOf(SerializedSeries.Custom("SeriesA"), SerializedSeries.Custom("SeriesB"))
                val merchInferred = setOf(SerializedMerch.Merch(merchByLegacyId["Prints"]!!))
                it.copy(
                    seriesInferred = seriesInferred,
                    merchInferred = merchInferred,
                    editorNotes = "",
                )
            },
            {
                val seriesInferred = it.seriesInferred + SerializedSeries.Custom("SeriesC")
                val merchInferred =
                    it.merchInferred + SerializedMerch.Merch(merchByLegacyId["Charms"]!!)
                it.copy(
                    seriesInferred = seriesInferred,
                    merchInferred = merchInferred,
                    lastEditor = "firstlast@example.com",
                )
            },
            {
                val seriesInferred = it.seriesInferred - SerializedSeries.Custom("SeriesA")
                val merchInferred =
                    it.merchInferred - SerializedMerch.Merch(merchByLegacyId["Prints"]!!)
                val seriesConfirmed =
                    setOf(SerializedSeries.Custom("SeriesA"), SerializedSeries.Custom("SeriesC"))
                val merchConfirmed = setOf(
                    SerializedMerch.Merch(merchByLegacyId["Prints"]!!),
                    SerializedMerch.Merch(merchByLegacyId["Washi tape"]!!),
                )
                it.copy(
                    seriesInferred = seriesInferred,
                    merchInferred = merchInferred,
                    seriesConfirmed = seriesConfirmed,
                    merchConfirmed = merchConfirmed,
                )
            },
        )
        var previous =
            ArtistBackendEntry(
                dataYear = dataYear,
                id = AlleyCryptography.FAKE_ARTIST_ID,
                status = ArtistStatus.UNKNOWN,
                booth = "C38",
                name = "",
                summary = null,
                socialLinks = emptyList(),
                storeLinks = emptyList(),
                portfolioLinks = emptyList(),
                catalogLinks = emptyList(),
                notes = null,
                commissions = emptyList(),
                seriesInferred = emptySet(),
                seriesConfirmed = emptySet(),
                merchInferred = emptySet(),
                merchConfirmed = emptySet(),
                images = emptyList(),
                tempImages = emptyList(),
                profileImage = null,
                editorNotes = null,
                lastEditor = "fakeemail@example.com",
                lastEditTime = Clock.System.now() - 1.hours,
                verifiedArtist = false,
            )
        remoteDatabase.saveArtist(dataYear = dataYear, initial = null, updated = previous)
        remoteDatabase.saveArtist(
            dataYear = dataYear, initial = null, updated = previous.copy(
                booth = "C39",
                name = "Test artist 2",
            )
        )
        remoteDatabase.saveArtist(
            dataYear = dataYear, initial = null, updated = previous.copy(
                booth = "C40",
                name = "Test artist 3",
            )
        )
        artistUpdates.forEach {
            val next = it(previous).copy(lastEditTime = previous.lastEditTime!! + 1.seconds)
            remoteDatabase.saveArtist(
                dataYear = dataYear,
                initial = previous,
                updated = next
            )
            previous = next
        }

        remoteDatabase.queueArtistCatalog(
            dataYear = previous.dataYear,
            artistId = previous.id,
            booth = previous.booth ?: "C38",
            link = "https://example.com",
        )
        return previous
    }

    private suspend fun initializeTestStampRally(
        dataYear: DataYear,
        database: AlleyEditRemoteDatabase,
        seriesByLegacyId: Map<String, SeriesId>,
        merchByLegacyId: Map<String, MerchId>,
    ): StampRallyBackendEntry? {
        if (!dataYear.hasRallies) return null
        val updates = listOf<(StampRallyBackendEntry) -> StampRallyBackendEntry>(
            {
                it.copy(
                    tables = listOf("C38", "C39", "C40"),
                    links = listOf("https://example.com"),
                    lastEditor = "firstlast@example.org",
                )
            },
            {
                it.copy(
                    notes = "Sticker pack contains 5 stickers",
                    lastEditor = "fakeemail@example.org",
                )
            },
        )

        val prizeMerch = setOf(
            SerializedMerch.Merch(merchByLegacyId["Charms"]!!),
            SerializedMerch.Merch(merchByLegacyId["Prints"]!!),
            SerializedMerch.Merch(merchByLegacyId["Stickers"]!!),
        )
        val series = setOf(
            SerializedSeries.Series(seriesByLegacyId["Vocaloid"]!!),
            SerializedSeries.Series(seriesByLegacyId["Original"]!!),
        )
        val merch =setOf(
            SerializedMerch.Merch(merchByLegacyId["Stickers"]!!),
            SerializedMerch.Merch(merchByLegacyId["Photocards"]!!),
        )
        var previous = StampRallyBackendEntry(
            dataYear = dataYear,
            id = Uuid.random().toString(),
            fandom = "Test stamp rally",
            tables = listOf("C38", "C39"),
            startTables = setOf("C38"),
            endTables = setOf("C38", "C39"),
            links = emptyList(),
            tableMin = TableMin.Price(5),
            totalCost = 15,
            prize = "3 charms, sticker pack, risograph",
            prizeLimit = 50,
            prizeMerch = prizeMerch,
            series = series,
            merch = merch,
            notes = null,
            images = emptyList(),
            editorNotes = "No images available",
            lastEditor = null,
            lastEditTime = Clock.System.now(),
        )
        database.saveStampRally(
            dataYear = dataYear,
            initial = null,
            updated = previous
        )
        updates.forEach {
            val next = it(previous).copy(lastEditTime = previous.lastEditTime!! + 1.seconds)
            database.saveStampRally(
                dataYear = DataYear.LATEST,
                initial = previous,
                updated = next
            )
            previous = next
        }

        database.queueStampRally(
            dataYear = previous.dataYear,
            booths = setOf("C38", "C39"),
            link = "https://example.com",
        )

        return previous
    }
}
