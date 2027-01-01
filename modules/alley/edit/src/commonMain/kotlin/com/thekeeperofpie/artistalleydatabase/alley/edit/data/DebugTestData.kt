package com.thekeeperofpie.artistalleydatabase.alley.edit.data

import app.cash.sqldelight.async.coroutines.awaitAsList
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistAlleyDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.form.ArtistFormAccessKey
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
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
        val seriesInferred = artist.seriesInferred.drop(1) + "SeriesD"
        val merchConfirmed = artist.merchConfirmed.drop(1) + "Photocards"
        val artistAfter = artist.copy(
            name = artist.name + " - edited",
            summary = "New description",
            seriesInferred = seriesInferred,
            seriesInferredIds = seriesInferred.mapNotNull { seriesByLegacyId[it] },
            merchConfirmed = merchConfirmed,
            merchConfirmedIds = merchConfirmed.mapNotNull { merchByLegacyId[it] },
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
            series = stampRally.series.drop(1) + "SeriesD",
            merch = stampRally.merch.drop(1) + "Photocards",
        )

        editRemoteDatabase
            .generateFormLink(
                dataYear = artist.year,
                artistId = Uuid.parse(artist.id),
                forceRegenerate = false,
            )
            ?.substringAfter("${AlleyCryptography.ACCESS_KEY_PARAM}=")
            ?.let(ArtistFormAccessKey::setKey)
        formRemoteDatabase.saveArtist(
            artist.year,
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
    ): ArtistDatabaseEntry.Impl {
        // Seed some initial data to make it easier to test out features locally
        val artistUpdates = listOf<(ArtistDatabaseEntry.Impl) -> ArtistDatabaseEntry.Impl>(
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
                val seriesInferred = listOf("SeriesA", "SeriesB")
                val merchInferred = listOf("Prints")
                it.copy(
                    seriesInferred = seriesInferred,
                    seriesInferredIds = seriesInferred.mapNotNull { seriesByLegacyId[it] },
                    merchInferred = merchInferred,
                    merchInferredIds = merchInferred.mapNotNull { merchByLegacyId[it] },
                    editorNotes = "",
                )
            },
            {
                val seriesInferred = it.seriesInferred + listOf("SeriesC")
                val merchInferred = it.merchInferred + listOf("Charms")
                it.copy(
                    seriesInferred = seriesInferred,
                    seriesInferredIds = seriesInferred.mapNotNull { seriesByLegacyId[it] },
                    merchInferred = merchInferred,
                    merchInferredIds = merchInferred.mapNotNull { merchByLegacyId[it] },
                    lastEditor = "firstlast@example.com",
                )
            },
            {
                val seriesInferred = it.seriesInferred - listOf("SeriesA")
                val merchInferred = it.merchInferred - listOf("Prints")
                val seriesConfirmed = listOf("SeriesA", "SeriesC")
                val merchConfirmed = listOf("Prints", "Washi tape")
                it.copy(
                    seriesInferred = seriesInferred,
                    seriesInferredIds = seriesInferred.mapNotNull { seriesByLegacyId[it] },
                    merchInferred = merchInferred,
                    merchInferredIds = merchInferred.mapNotNull { merchByLegacyId[it] },
                    seriesConfirmed = seriesConfirmed,
                    seriesConfirmedIds = seriesConfirmed.mapNotNull { seriesByLegacyId[it] },
                    merchConfirmed = merchConfirmed,
                    merchConfirmedIds = merchConfirmed.mapNotNull { merchByLegacyId[it] }.also {
                        println("merchConfirmedIds = $it")
                    },
                )
            },
        )
        var previous =
            ArtistDatabaseEntry.Impl(
                year = dataYear,
                id = AlleyCryptography.FAKE_ARTIST_ID.toString(),
                status = ArtistStatus.UNKNOWN,
                booth = "C38",
                name = "",
                summary = null,
                socialLinks = emptyList(),
                storeLinks = emptyList(),
                portfolioLinks = emptyList(),
                catalogLinks = emptyList(),
                driveLink = null,
                notes = null,
                commissions = emptyList(),
                seriesInferred = emptyList(),
                seriesInferredIds = emptyList(),
                seriesConfirmed = emptyList(),
                seriesConfirmedIds = emptyList(),
                merchInferred = emptyList(),
                merchInferredIds = emptyList(),
                merchConfirmed = emptyList(),
                merchConfirmedIds = emptyList(),
                _images = emptyList(),
                fallbackImageYear = null,
                tempImages = emptyList(),
                profileImage = null,
                embeds = emptyMap(),
                editorNotes = null,
                lastEditor = "fakeemail@example.com",
                lastEditTime = Clock.System.now() - 1.hours,
                verifiedArtist = false,
                newArtist = false,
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
            dataYear = previous.year,
            artistId = Uuid.parse(previous.id),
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
    ): StampRallyDatabaseEntry? {
        if (!dataYear.hasRallies) return null
        val updates = listOf<(StampRallyDatabaseEntry) -> StampRallyDatabaseEntry>(
            {
                it.copy(
                    tables = listOf("C38", "C39", "C40"),
                    links = listOf("https://example.com"),
                    confirmed = true,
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

        val prizeMerch = listOf("Charms", "Prints", "Stickers")
        val series = listOf("Vocaloid", "Original")
        val merch = listOf("Stickers", "Photocards")
        var previous = StampRallyDatabaseEntry(
            year = dataYear,
            id = Uuid.random().toString(),
            fandom = "Test stamp rally",
            hostTable = "C39",
            tables = listOf("C38", "C39"),
            startTables = setOf("C38"),
            endTables = setOf("C38", "C39"),
            links = emptyList(),
            tableMin = TableMin.Price(5),
            totalCost = 15,
            prize = "3 charms, sticker pack, risograph",
            prizeLimit = 50,
            prizeMerch = prizeMerch,
            prizeMerchIds = prizeMerch.map { merchByLegacyId[it]!! },
            series = series,
            seriesIds = series.map { seriesByLegacyId[it]!! },
            merch = merch,
            merchIds = merch.map { merchByLegacyId[it]!! },
            notes = null,
            images = emptyList(),
            confirmed = false,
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
            dataYear = previous.year,
            booths = setOf("C38", "C39"),
            link = "https://example.com",
        )

        return previous
    }
}
