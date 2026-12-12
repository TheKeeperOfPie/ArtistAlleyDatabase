package com.thekeeperofpie.artistalleydatabase.alley.sync

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntry
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistWithUserDataProvider
import com.thekeeperofpie.artistalleydatabase.alley.functions.BackendDatabases
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.RefreshToken
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.user.UserId
import com.thekeeperofpie.artistalleydatabase.alley.functions.user.AlleyUserDatabase
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchEntryProvider
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyWithUserDataProvider
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesWithUserDataProvider
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyUserAuth
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistNotes
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.MerchUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.StampRallyNotes
import com.thekeeperofpie.artistalleydatabase.alley.user.StampRallyUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.UserArtist
import com.thekeeperofpie.artistalleydatabase.alley.user.UserArtistNotes
import com.thekeeperofpie.artistalleydatabase.alley.user.UserMerch
import com.thekeeperofpie.artistalleydatabase.alley.user.UserRefreshToken
import com.thekeeperofpie.artistalleydatabase.alley.user.UserSeries
import com.thekeeperofpie.artistalleydatabase.alley.user.UserStampRally
import com.thekeeperofpie.artistalleydatabase.alley.user.UserStampRallyNotes
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.EncryptedArtistId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.EncryptedNotes
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.EncryptedStampRallyId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.time.Instant

internal val ORIGIN =
    LocalDate(year = 2026, month = Month.JULY, day = 4).atStartOfDayIn(TimeZone.UTC)
internal val USER_ID = UserId("testUserId")
internal const val PASSWORD_VERIFIER_HASH = "testPasswordVerifierHash"

internal suspend fun createServerDatabase(): AlleyUserDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    AlleyUserDatabase.Schema.create(driver).await()
    return BackendDatabases.userDatabase(driver).apply {
        userQueries.provisionUser(USER_ID)
        userQueries.provisionRefreshToken(
            UserRefreshToken(
                userId = USER_ID,
                refreshToken = RefreshToken("testRefreshToken"),
                createdAt = ORIGIN,
                deviceIdentifier = null,
            )
        )
    }
}

private suspend fun encryptedText(value: String) =
    AlleyUserAuth.symmetricEncrypt(AlleyUserAuth.DESKTOP_STATIC_KEY, value)

internal val artistData = ArtistWithUserDataProvider.values
    .mapIndexed { index, data ->
        val [favorite, ignored] = when (index % 3) {
            0 -> true to false
            1 -> true to true
            2 -> false to true
            else -> throw IllegalStateException()
        }
        ArtistData(
            data.copy(
                userEntry = data.userEntry.copy(
                    favorite = favorite,
                    ignored = ignored
                )
            )
        )
    }

internal val artistNotesData = artistData
    .mapIndexed { index, data ->
        ArtistNotesData(
            Triple(
                data.source.artist,
                data.source.userEntry,
                ArtistNotes(
                    artistId = data.source.artist.id,
                    dataYear = data.source.artist.year,
                    notes = "notes-$index",
                    generation = 0,
                    updatedAt = null,
                ),
            )
        )
    }

internal val stampRallyData = StampRallyWithUserDataProvider.values
    .mapIndexed { index, data ->
        val [favorite, ignored] = when (index % 3) {
            0 -> true to false
            1 -> true to true
            2 -> false to true
            else -> throw IllegalStateException()
        }
        StampRallyData(
            data.copy(
                userEntry = data.userEntry.copy(
                    favorite = favorite,
                    ignored = ignored
                )
            )
        )
    }

internal val stampRallyNotesData = stampRallyData
    .mapIndexed { index, data ->
        StampRallyNotesData(
            Triple(
                data.source.stampRally,
                data.source.userEntry,
                StampRallyNotes(
                    stampRallyId = data.source.stampRally.id,
                    notes = "notes-$index",
                    generation = 0,
                    updatedAt = null,
                ),
            )
        )
    }

internal val seriesData = SeriesWithUserDataProvider.values
    .mapIndexed { index, data ->
        val favorite = index % 2 == 0
        SeriesData(data.copy(userEntry = data.userEntry.copy(favorite = favorite)))
    }

internal val merchData = MerchEntryProvider.values
    .mapIndexed { index, data ->
        val favorite = index % 2 == 0
        MerchData(
            MerchWithUserData(
                merch = data,
                userEntry = MerchUserEntry(
                    merchId = data.uuid,
                    favorite = favorite,
                    generation = 0L,
                    updatedAt = null,
                )
            )
        )
    }

internal data class ArtistData(val source: ArtistWithUserData) {

    fun toEdited(favorite: Boolean, ignored: Boolean) = copy(
        source = source.copy(
            userEntry = source.userEntry.copy(favorite = favorite, ignored = ignored)
        )
    )

    fun toUserEntry(updatedAt: Instant, generation: Long) =
        source.userEntry.copy(updatedAt = updatedAt, generation = generation)

    fun toPayload(updatedAt: Instant, generation: Long) = UserDataSyncPayload.Artist(
        generation = generation,
        dataYear = source.artist.year,
        id = source.artist.id,
        favorite = source.userEntry.favorite,
        ignored = source.userEntry.ignored,
        updatedAt = updatedAt,
    )

    fun toServerModel(updatedAt: Instant, generation: Long) = UserArtist(
        userId = USER_ID,
        dataYear = source.artist.year,
        artistId = source.artist.id,
        favorite = source.userEntry.favorite,
        ignored = source.userEntry.ignored,
        updatedAt = updatedAt,
        generation = generation,
    )
}

internal data class ArtistNotesData(val source: Triple<ArtistEntry, ArtistUserEntry, ArtistNotes>) {

    fun toEdited(notes: String) =
        copy(source = source.copy(third = source.third.copy(notes = notes)))

    fun toUserEntry(updatedAt: Instant, generation: Long) =
        source.third.copy(updatedAt = updatedAt, generation = generation)

    suspend fun toPayload(updatedAt: Instant, generation: Long) =
        UserDataSyncPayload.ArtistNotes(
            generation = generation,
            dataYear = source.third.dataYear,
            artistId = EncryptedArtistId(encryptedText(source.third.artistId)),
            notes = source.third.notes?.let { encryptedText(it) }?.let(::EncryptedNotes),
            updatedAt = updatedAt,
        )

    suspend fun toServerModel(updatedAt: Instant, generation: Long) = UserArtistNotes(
        userId = USER_ID,
        dataYear = source.third.dataYear,
        artistId = EncryptedArtistId(encryptedText(source.third.artistId)),
        notes = source.third.notes?.let { encryptedText(it) },
        updatedAt = updatedAt,
        generation = generation,
    )
}

internal data class StampRallyData(val source: StampRallyWithUserData) {

    fun toEdited(favorite: Boolean, ignored: Boolean) = copy(
        source = source.copy(
            userEntry = source.userEntry.copy(favorite = favorite, ignored = ignored)
        )
    )

    fun toUserEntry(updatedAt: Instant, generation: Long) =
        source.userEntry.copy(updatedAt = updatedAt, generation = generation)

    fun toPayload(updatedAt: Instant, generation: Long) = UserDataSyncPayload.StampRally(
        generation = generation,
        id = source.stampRally.id,
        favorite = source.userEntry.favorite,
        ignored = source.userEntry.ignored,
        updatedAt = updatedAt,
    )

    fun toServerModel(updatedAt: Instant, generation: Long) = UserStampRally(
        userId = USER_ID,
        stampRallyId = source.stampRally.id,
        favorite = source.userEntry.favorite,
        ignored = source.userEntry.ignored,
        updatedAt = updatedAt,
        generation = generation,
    )
}

internal data class StampRallyNotesData(val source: Triple<StampRallyDatabaseEntry, StampRallyUserEntry, StampRallyNotes>) {

    fun toEdited(notes: String) =
        copy(source = source.copy(third = source.third.copy(notes = notes)))

    fun toUserEntry(updatedAt: Instant, generation: Long) =
        source.third.copy(updatedAt = updatedAt, generation = generation)

    suspend fun toPayload(updatedAt: Instant, generation: Long) =
        UserDataSyncPayload.StampRallyNotes(
            generation = generation,
            stampRallyId = EncryptedStampRallyId(encryptedText(source.third.stampRallyId)),
            notes = source.third.notes?.let { encryptedText(it) }?.let(::EncryptedNotes),
            updatedAt = updatedAt,
        )

    suspend fun toServerModel(updatedAt: Instant, generation: Long) = UserStampRallyNotes(
        userId = USER_ID,
        stampRallyId = EncryptedStampRallyId(encryptedText(source.third.stampRallyId)),
        notes = source.third.notes?.let { encryptedText(it) },
        updatedAt = updatedAt,
        generation = generation,
    )
}

internal data class SeriesData(val source: SeriesWithUserData) {

    fun toEdited(favorite: Boolean) = copy(
        source = source.copy(
            userEntry = source.userEntry.copy(favorite = favorite)
        )
    )

    fun toUserEntry(updatedAt: Instant, generation: Long) =
        source.userEntry.copy(updatedAt = updatedAt, generation = generation)

    fun toPayload(updatedAt: Instant, generation: Long) = UserDataSyncPayload.Series(
        generation = generation,
        id = source.series.uuid.toString(),
        favorite = source.userEntry.favorite,
        updatedAt = updatedAt,
    )

    fun toServerModel(updatedAt: Instant, generation: Long) = UserSeries(
        userId = USER_ID,
        seriesId = source.series.uuid.toString(),
        favorite = source.userEntry.favorite,
        updatedAt = updatedAt,
        generation = generation,
    )
}

internal data class MerchData(val source: MerchWithUserData) {

    fun toEdited(favorite: Boolean) = copy(
        source = source.copy(
            userEntry = source.userEntry.copy(favorite = favorite)
        )
    )

    fun toUserEntry(updatedAt: Instant, generation: Long) =
        source.userEntry.copy(updatedAt = updatedAt, generation = generation)

    fun toPayload(updatedAt: Instant, generation: Long) = UserDataSyncPayload.Merch(
        generation = generation,
        id = source.merch.uuid,
        favorite = source.userEntry.favorite,
        updatedAt = updatedAt,
    )

    fun toServerModel(updatedAt: Instant, generation: Long) = UserMerch(
        userId = USER_ID,
        merchId = source.merch.uuid,
        favorite = source.userEntry.favorite,
        updatedAt = updatedAt,
        generation = generation,
    )
}
