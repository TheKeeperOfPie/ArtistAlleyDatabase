package com.thekeeperofpie.artistalleydatabase.alley.functions.auth.user

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import com.thekeeperofpie.artistalleydatabase.alley.functions.user.AlleyUserDatabase
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendUserRequest
import com.thekeeperofpie.artistalleydatabase.alley.user.UserArtist
import com.thekeeperofpie.artistalleydatabase.alley.user.UserArtistNotes
import com.thekeeperofpie.artistalleydatabase.alley.user.UserMerch
import com.thekeeperofpie.artistalleydatabase.alley.user.UserSeries
import com.thekeeperofpie.artistalleydatabase.alley.user.UserStampRally
import com.thekeeperofpie.artistalleydatabase.alley.user.UserStampRallyNotes
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.EncryptedNotes
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import kotlin.time.Clock

object UserDataHandler {
    suspend fun syncFromClient(
        clock: Clock,
        userId: UserId,
        payload: UserDataSyncPayload,
        database: AlleyUserDatabase,
    ): Pair<Short, BackendUserRequest.Sync.Response> {
        (val userSalt = salt, val passwordVerifierHash, val currentGeneration = generation) =
            database.userQueries.getUserMetadata(userId).awaitAsOne()

        if (passwordVerifierHash != null) {
            if (payload.userPasswordVerifierHash != passwordVerifierHash) {
                return 422.toShort() to BackendUserRequest.Sync.Response.BadPassword(userSalt)
            }
        } else {
            if (payload.userPasswordVerifierHash == null) {
                if (payload.hasEncryptedNotes()) {
                    return 422.toShort() to BackendUserRequest.Sync.Response.BadPassword(userSalt)
                }
            } else {
                database.userQueries.setPasswordVerifierHash(
                    passwordVerifierHash = payload.userPasswordVerifierHash,
                    userId = userId,
                )
            }
        }

        val httpStatus = when {
            // Server was reset, rebase everything
            currentGeneration < (payload.generation ?: 0) -> 409
            // Client isn't up to date with the server, just return a sync payload
            payload.generation != currentGeneration -> 409
            else -> 200
        }

        val lowerGeneration = when {
            // Server was reset, set lower to 0 and send everything
            currentGeneration < (payload.generation ?: 0) -> 0
            else -> payload.generation ?: 0L
        }

        val upperGeneration = when {
            currentGeneration < (payload.generation ?: 0) -> currentGeneration
            payload.generation != currentGeneration -> currentGeneration
            payload.isEmpty() -> currentGeneration
            else -> commitDiff(clock, database, userId, payload)
        }

        val responsePayload = getChangesBetween(
            database = database,
            userId = userId,
            userPasswordVerifierHash = passwordVerifierHash,
            lowerGeneration = lowerGeneration,
            upperGeneration = upperGeneration,
        )
        val response = if (httpStatus == 409) {
            BackendUserRequest.Sync.Response.Conflict(userSalt, responsePayload)
        } else {
            BackendUserRequest.Sync.Response.Success(userSalt, responsePayload)
        }
        return httpStatus.toShort() to response
    }

    private suspend fun getChangesBetween(
        database: AlleyUserDatabase,
        userId: UserId,
        userPasswordVerifierHash: String?,
        lowerGeneration: Long,
        upperGeneration: Long,
    ): UserDataSyncPayload {
        val artistChanges = database.userArtistQueries.getChangesBetween(
            userId = userId,
            lowerGeneration = lowerGeneration,
            upperGeneration = upperGeneration,
        ).awaitAsList()

        val artistNotesChanges = database.userArtistNotesQueries.getChangesBetween(
            userId = userId,
            lowerGeneration = lowerGeneration,
            upperGeneration = upperGeneration,
        ).awaitAsList()

        val stampRallyChanges = database.userStampRallyQueries.getChangesBetween(
            userId = userId,
            lowerGeneration = lowerGeneration,
            upperGeneration = upperGeneration,
        ).awaitAsList()

        val stampRallyNotesChanges = database.userStampRallyNotesQueries.getChangesBetween(
            userId = userId,
            lowerGeneration = lowerGeneration,
            upperGeneration = upperGeneration,
        ).awaitAsList()

        val seriesChanges = database.userSeriesQueries.getChangesBetween(
            userId = userId,
            lowerGeneration = lowerGeneration,
            upperGeneration = upperGeneration,
        ).awaitAsList()

        val merchChanges = database.userMerchQueries.getChangesBetween(
            userId = userId,
            lowerGeneration = lowerGeneration,
            upperGeneration = upperGeneration,
        ).awaitAsList()

        // TODO: Remove the client's own uploaded changes so only the diff is passed back
        return UserDataSyncPayload(
            generation = upperGeneration,
            userPasswordVerifierHash = userPasswordVerifierHash,
            artists = artistChanges.map {
                UserDataSyncPayload.Artist(
                    generation = it.generation,
                    dataYear = it.dataYear,
                    id = it.artistId,
                    favorite = it.favorite,
                    ignored = it.ignored,
                    updatedAt = it.updatedAt,
                )
            },
            artistNotes = artistNotesChanges.map {
                UserDataSyncPayload.ArtistNotes(
                    generation = it.generation,
                    dataYear = it.dataYear,
                    artistId = it.artistId,
                    notes = it.notes?.let(::EncryptedNotes),
                    updatedAt = it.updatedAt,
                )
            },
            rallies = stampRallyChanges.map {
                UserDataSyncPayload.StampRally(
                    generation = it.generation,
                    id = it.stampRallyId,
                    favorite = it.favorite,
                    ignored = it.ignored,
                    updatedAt = it.updatedAt,
                )
            },
            rallyNotes = stampRallyNotesChanges.map {
                UserDataSyncPayload.StampRallyNotes(
                    generation = it.generation,
                    stampRallyId = it.stampRallyId,
                    notes = it.notes?.let(::EncryptedNotes),
                    updatedAt = it.updatedAt,
                )
            },
            series = seriesChanges.map {
                UserDataSyncPayload.Series(
                    generation = it.generation,
                    id = it.seriesId,
                    favorite = it.favorite,
                    updatedAt = it.updatedAt,
                )
            },
            merch = merchChanges.map {
                UserDataSyncPayload.Merch(
                    generation = it.generation,
                    id = it.merchId,
                    favorite = it.favorite,
                    updatedAt = it.updatedAt,
                )
            },
        )
    }

    private suspend fun commitDiff(
        clock: Clock,
        database: AlleyUserDatabase,
        userId: UserId,
        payload: UserDataSyncPayload,
    ): Long {
        // Must be queried outside transaction because Cloudflare D1 cannot return results in batch
        val nextGeneration =
            database.userQueries.incrementUserGeneration(userId).awaitAsOne()
        return database.transactionWithResult {
            val now = clock.now()
            // TODO: Handle deletions
            payload.artists?.forEach {
                database.userArtistQueries.insertUserArtist(
                    UserArtist(
                        userId = userId,
                        dataYear = it.dataYear,
                        artistId = it.id,
                        favorite = it.favorite,
                        ignored = it.ignored,
                        generation = nextGeneration,
                        updatedAt = it.updatedAt?.coerceAtMost(now) ?: now,
                    )
                )
            }
            payload.artistNotes?.forEach {
                database.userArtistNotesQueries.insertUserArtistNotes(
                    UserArtistNotes(
                        userId = userId,
                        dataYear = it.dataYear,
                        artistId = it.artistId,
                        notes = it.notes?.notes,
                        generation = nextGeneration,
                        updatedAt = it.updatedAt?.coerceAtMost(now) ?: now,
                    )
                )
            }

            payload.rallies?.forEach {
                database.userStampRallyQueries.insertUserStampRally(
                    UserStampRally(
                        userId = userId,
                        stampRallyId = it.id,
                        favorite = it.favorite,
                        ignored = it.ignored,
                        generation = nextGeneration,
                        updatedAt = it.updatedAt?.coerceAtMost(now) ?: now,
                    )
                )
            }

            payload.rallyNotes?.forEach {
                database.userStampRallyNotesQueries.insertUserStampRallyNotes(
                    UserStampRallyNotes(
                        userId = userId,
                        stampRallyId = it.stampRallyId,
                        notes = it.notes?.notes,
                        generation = nextGeneration,
                        updatedAt = it.updatedAt?.coerceAtMost(now) ?: now,
                    )
                )
            }

            payload.series?.forEach {
                database.userSeriesQueries.insertUserSeries(
                    UserSeries(
                        userId = userId,
                        seriesId = it.id,
                        favorite = it.favorite,
                        generation = nextGeneration,
                        updatedAt = it.updatedAt?.coerceAtMost(now) ?: now,
                    )
                )
            }

            payload.merch?.forEach {
                database.userMerchQueries.insertUserMerch(
                    UserMerch(
                        userId = userId,
                        merchId = it.id,
                        favorite = it.favorite,
                        generation = nextGeneration,
                        updatedAt = it.updatedAt?.coerceAtMost(now) ?: now,
                    )
                )
            }

            nextGeneration
        }
    }
}
