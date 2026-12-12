package com.thekeeperofpie.artistalleydatabase.alley.sync

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.thekeeperofpie.artistalleydatabase.alley.data.toArtistEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.toSeriesEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.toStampRallyEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.AlleySqlDatabase
import com.thekeeperofpie.artistalleydatabase.alley.database.DaoUtils
import com.thekeeperofpie.artistalleydatabase.alley.database.TestQueries
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.database.UserNotesDao
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.user.UserDataHandler
import com.thekeeperofpie.artistalleydatabase.alley.functions.user.AlleyUserDatabase
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendUserRequest
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyUserAuth
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyUserPasswordState
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyUserSettings
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.asClock
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TestTimeSource

class UserDataSyncTest {

    private val timeSource = TestTimeSource()
    private val clock = timeSource.asClock(ORIGIN)
    private val userAuth = AlleyUserAuth()
    private val settings = TestAlleyUserSettings()

    // TODO: Replace with Burst when it supports Kotlin 2.5.0
    @Test
    fun singleDevice_uploadOnce_artists() = runTest {
        singleDevice_uploadOnce(ParametersArtists)
    }

    @Test
    fun singleDevice_uploadOnce_artistNotes() = runTest {
        singleDevice_uploadOnce(ParametersArtistNotes)
    }

    @Test
    fun singleDevice_uploadOnce_rallies() = runTest {
        singleDevice_uploadOnce(ParametersStampRallies)
    }

    @Test
    fun singleDevice_uploadOnce_rallyNotes() = runTest {
        singleDevice_uploadOnce(ParametersStampRallyNotes)
    }

    @Test
    fun singleDevice_uploadOnce_series() = runTest {
        singleDevice_uploadOnce(ParametersSeries)
    }

    @Test
    fun singleDevice_uploadOnce_merch() = runTest {
        singleDevice_uploadOnce(ParametersMerch)
    }

    private fun <Source, UserEntry, Payload, ServerModel> singleDevice_uploadOnce(parameters: Parameters<Source, UserEntry, Payload, ServerModel>) =
        runTest {
            val (clientDatabase, serverDatabase, userEntryDao, userNotesDao, syncer, settings, data) =
                createTestData(parameters)

            parameters.insertUserEntry(userEntryDao, userNotesDao, data[0])
            timeSource += 3.seconds
            parameters.insertUserEntry(userEntryDao, userNotesDao, data[1])
            timeSource += 5.seconds
            parameters.insertUserEntry(userEntryDao, userNotesDao, data[2])

            val expectedServerGeneration = 1L
            syncer.sendClientPayloadToServerAndSync2(
                parameters = parameters,
                serverDatabase = serverDatabase,
                expectedClientGeneration = 0L,
                expectedPayload = with(parameters) {
                    listOf(
                        data[0].toPayload(ORIGIN, expectedServerGeneration),
                        data[1].toPayload(ORIGIN + 3.seconds, expectedServerGeneration),
                        data[2].toPayload(ORIGIN + 8.seconds, expectedServerGeneration),
                    )
                },
                expectedHttpStatus = 200,
                expectedServerGeneration = 1L,
                expectedServerPayload = with(parameters) {
                    listOf(
                        data[0].toPayload(ORIGIN, expectedServerGeneration),
                        data[1].toPayload(ORIGIN + 3.seconds, expectedServerGeneration),
                        data[2].toPayload(ORIGIN + 8.seconds, expectedServerGeneration),
                    )
                },
            )

            with(parameters) {
                serverDatabase.getServerEntries()
                    .shouldContainExactlyInAnyOrder(
                        data[0].toServerModel(ORIGIN, expectedServerGeneration),
                        data[1].toServerModel(ORIGIN + 3.seconds, expectedServerGeneration),
                        data[2].toServerModel(ORIGIN + 8.seconds, expectedServerGeneration),
                    )

                clientDatabase.getClientEntries()
                    .shouldContainExactlyInAnyOrder(
                        data[0].toUserEntry(ORIGIN, expectedServerGeneration),
                        data[1].toUserEntry(ORIGIN + 3.seconds, expectedServerGeneration),
                        data[2].toUserEntry(ORIGIN + 8.seconds, expectedServerGeneration),
                    )
            }
        }

    @Test
    fun singleDevice_downloadOnce_artists() = runTest {
        singleDevice_downloadOnce(ParametersArtists)
    }

    @Test
    fun singleDevice_downloadOnce_artistNotes() = runTest {
        singleDevice_downloadOnce(ParametersArtistNotes)
    }

    @Test
    fun singleDevice_downloadOnce_rallies() = runTest {
        singleDevice_downloadOnce(ParametersStampRallies)
    }

    @Test
    fun singleDevice_downloadOnce_rallyNotes() = runTest {
        singleDevice_downloadOnce(ParametersStampRallyNotes)
    }

    @Test
    fun singleDevice_downloadOnce_series() = runTest {
        singleDevice_downloadOnce(ParametersSeries)
    }

    @Test
    fun singleDevice_downloadOnce_merch() = runTest {
        singleDevice_downloadOnce(ParametersMerch)
    }

    private fun <Source, UserEntry, Payload, ServerModel> singleDevice_downloadOnce(parameters: Parameters<Source, UserEntry, Payload, ServerModel>) =
        runTest {
            val (clientDatabase, serverDatabase, userEntryDao, userNotesDao, syncer, settings, data) =
                createTestData(parameters)

            with(parameters) {
                data.map { it.toServerModel(ORIGIN + 3.seconds, 1) }
                    .forEach { serverDatabase.insertServerEntry(it) }
            }
            serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()

            val expectedGeneration = 1L

            syncer.sendClientPayloadToServerAndSync2(
                parameters = parameters,
                serverDatabase = serverDatabase,
                expectedClientGeneration = 0L,
                expectedPayload = emptyList(),
                expectedHttpStatus = 409,
                expectedServerGeneration = expectedGeneration,
                expectedServerPayload = with(parameters) {
                    data.map { it.toPayload(ORIGIN + 3.seconds, expectedGeneration) }
                },
            )

            with(parameters) {
                clientDatabase.getClientEntries()
                    .shouldContainExactlyInAnyOrder(
                        data.map {
                            it.toUserEntry(ORIGIN + 3.seconds, 1L)
                        }
                    )
            }
        }

    @Test
    fun singleDevice_uploadExclusiveAndDownloadReconciled() = runTest {
        val (clientDatabase, serverDatabase, userEntryDao, userNotesDao, syncer, settings, data) =
            createTestData(artistData = artistData.take(6).toList())

        val artistDataClient = data.take(3)
        val artistDataServer = data.drop(3)

        timeSource += 3.seconds
        artistDataClient.forEach { userEntryDao.insertArtistUserEntry(it.source.userEntry) }
        artistDataServer.forEach {
            serverDatabase.userArtistQueries.insertUserArtist(
                it.toServerModel(ORIGIN - 3.seconds, 1L)
            )
        }
        serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()
            .shouldBe(1L)

        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 0L,
            expectedPayloadArtists = artistDataClient.map {
                it.toPayload(ORIGIN + 3.seconds, 1L)
            },
            expectedHttpStatus = 409,
            expectedServerGeneration = 1L,
            expectedServerPayloadArtists = artistDataServer.map {
                it.toPayload(ORIGIN - 3.seconds, 1L)
            },
        )

        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artistDataClient.map {
                    it.source.userEntry.copy(
                        generation = 2L,
                        updatedAt = ORIGIN + 3.seconds,
                    )
                } + artistDataServer.map {
                    it.source.userEntry.copy(
                        generation = 1L,
                        updatedAt = ORIGIN - 3.seconds,
                    )
                }
            )

        // TODO: When re-schedule sync is added, assert that a new client sync is sent to server

        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 1L,
            expectedPayloadArtists = artistDataClient.map {
                it.toPayload(updatedAt = ORIGIN + 3.seconds, generation = 2L)
            },
            expectedHttpStatus = 200,
            expectedServerGeneration = 2L,
            expectedServerPayloadArtists = artistDataClient.map {
                it.toPayload(ORIGIN + 3.seconds, 2L)
            },
        )

        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artistDataClient.map {
                    it.source.userEntry.copy(
                        generation = 2L,
                        updatedAt = ORIGIN + 3.seconds,
                    )
                } + artistDataServer.map {
                    it.source.userEntry.copy(
                        generation = 1L,
                        updatedAt = ORIGIN - 3.seconds,
                    )
                }
            )
    }

    @Test
    fun singleDevice_uploadConflict_lastWins() = runTest {
        val (clientDatabase, serverDatabase, userEntryDao, userNotesDao, syncer, settings, data) =
            createTestData()

        val artist = data.first().toEdited(favorite = false, ignored = false)

        // Insert a local non-favorited artist
        userEntryDao.insertArtistUserEntry(artist.source.userEntry)

        // Insert a higher generation on the server which favorites the artist
        serverDatabase.userArtistQueries.insertUserArtist(
            artist.toEdited(favorite = true, ignored = false)
                .toServerModel(ORIGIN + 3.seconds, 2L)
        )
        serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()
        serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()
            .shouldBe(2L)

        timeSource += 3.seconds

        // Upload a diff that the server has a higher generation for (2L)
        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 0L,
            expectedPayloadArtists = listOf(artist.toPayload(ORIGIN, 1L)),
            // Fails, rejecting the diff, requiring the client to rebase
            expectedHttpStatus = 409,
            expectedServerGeneration = 2L,
            expectedServerPayloadArtists = listOf(
                artist.toEdited(favorite = true, ignored = false)
                    .toPayload(ORIGIN + 3.seconds, 2L)
            ),
        )

        // Assert the client now has the artist favorited
        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artist.toEdited(favorite = true, ignored = false)
                    .source.userEntry.copy(updatedAt = ORIGIN + 3.seconds, generation = 2L)
            )

        timeSource += 3.seconds

        // Have the client mark the artist ignored and push a newer update to the server
        // Insert multiple times to ensure generation only shifts once to 3
        arrayOf(
            artist.toEdited(favorite = true, ignored = true),
            artist.toEdited(favorite = false, ignored = false),
            artist.toEdited(favorite = true, ignored = true),
        ).forEach {
            userEntryDao.insertArtistUserEntry(it.source.userEntry)
        }

        timeSource += 3.seconds

        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 2L,
            expectedPayloadArtists = listOf(
                artist.toEdited(favorite = true, ignored = true)
                    .toPayload(ORIGIN + 6.seconds, 3L)
            ),
            expectedHttpStatus = 200,
            expectedServerGeneration = 3L,
            expectedServerPayloadArtists = listOf(
                artist.toEdited(favorite = true, ignored = true)
                    .toPayload(ORIGIN + 6.seconds, 3L)
            ),
        )

        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artist.toEdited(favorite = true, ignored = true)
                    .source.userEntry.copy(updatedAt = ORIGIN + 6.seconds, generation = 3L)
            )
    }

    @Test
    fun singleDevice_uploadConflict_keepsHigherLocalGeneration() = runTest {
        val (clientDatabase, serverDatabase, userEntryDao, userNotesDao, syncer, settings, data) =
            createTestData()

        val artist1 = data[0].toEdited(favorite = false, ignored = true)
        val artist2 = data[1].toEdited(favorite = false, ignored = true)

        arrayOf(artist1, artist2).forEach {
            userEntryDao.insertArtistUserEntry(it.source.userEntry)
        }

        // Insert a higher generation on the server which favorites artists
        arrayOf(artist1, artist2).forEach {
            serverDatabase.userArtistQueries.insertUserArtist(
                it.toEdited(favorite = true, ignored = true)
                    .toServerModel(ORIGIN + 3.seconds, 2L)
            )
        }

        serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()
        serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()
            .shouldBe(2L)

        timeSource += 3.seconds

        // This doesn't call sendClientPayloadToServerAndSync in order to intercept before the
        // server response gets applied to the client
        val clientPayload = syncer.getPayload()
        clientPayload.artists.shouldContainExactlyInAnyOrder(
            artist1.toPayload(ORIGIN, 1L),
            artist2.toPayload(ORIGIN, 1L),
        )

        // Upload a diff and return a payload updating both locally
        val [httpStatus1, reconcileResponse1] =
            UserDataHandler.syncFromClient(clock, USER_ID, clientPayload, serverDatabase)
        httpStatus1.shouldBe(409)
        reconcileResponse1.shouldBeInstanceOf<BackendUserRequest.Sync.Response.Conflict>()
            .payload
            .should {
                it.generation.shouldBe(2L)
                it.artists.shouldContainExactlyInAnyOrder(
                    artist1.toEdited(favorite = true, ignored = true)
                        .toPayload(ORIGIN + 3.seconds, 2L),
                    artist2.toEdited(favorite = true, ignored = true)
                        .toPayload(ORIGIN + 3.seconds, 2L),
                )
            }

        // Pretending that the user edited something before the server returned,
        // update artist2 locally to disagree with the server
        timeSource += 3.seconds
        userEntryDao.insertArtistUserEntry(
            artist2.toEdited(favorite = true, ignored = false).source.userEntry
        )

        // Assert the client ignored the artist2 update from the server
        syncer.syncFromServer(reconcileResponse1)
        settings.lastSyncGeneration.shouldBe(2L)
        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artist1.toEdited(favorite = true, ignored = true)
                    .source.userEntry.copy(updatedAt = ORIGIN + 3.seconds, generation = 2L),
                artist2.toEdited(favorite = true, ignored = false)
                    .source.userEntry.copy(updatedAt = ORIGIN + 6.seconds, generation = 3L)
            )

        // TODO: When re-schedule sync is added, assert that a new client sync is sent to server

        // Try to re-upload artist2 to the server
        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 2L,
            expectedPayloadArtists = listOf(
                artist2.toEdited(favorite = true, ignored = false)
                    .toPayload(updatedAt = ORIGIN + 6.seconds, generation = 3L)
            ),
            expectedHttpStatus = 200,
            expectedServerGeneration = 3L,
            expectedServerPayloadArtists = listOf(
                artist2.toEdited(favorite = true, ignored = false)
                    .toPayload(ORIGIN + 6.seconds, 3L),
            )
        )

        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artist1.toEdited(favorite = true, ignored = true)
                    .source.userEntry.copy(updatedAt = ORIGIN + 3.seconds, generation = 2L),
                artist2.toEdited(favorite = true, ignored = false)
                    .source.userEntry.copy(updatedAt = ORIGIN + 6.seconds, generation = 3L)
            )

        serverDatabase.testQueries.getAllUserArtists(USER_ID).awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artist1.toEdited(favorite = true, ignored = true)
                    .toServerModel(updatedAt = ORIGIN + 3.seconds, generation = 2L),
                artist2.toEdited(favorite = true, ignored = false)
                    .toServerModel(updatedAt = ORIGIN + 6.seconds, generation = 3L)
            )
    }

    @Test
    fun singleDevice_syncButServerWasReset() = runTest {
        val (clientDatabase, serverDatabase, userEntryDao, userNotesDao, syncer, settings, data) =
            createTestData(artistData = artistData.take(6).toList())

        val artistDataClient = data.take(3)
        val artistDataServer = data.drop(3)

        artistDataServer.forEach {
            serverDatabase.userArtistQueries.insertUserArtist(
                it.toServerModel(ORIGIN - 3.seconds, 1L)
            )
        }
        serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()
            .shouldBe(1L)

        timeSource += 3.seconds

        // Client outpaces server
        settings.lastSyncGeneration = 10L
        artistDataClient.forEach { userEntryDao.insertArtistUserEntry(it.toUserEntry(ORIGIN, 10L)) }

        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 10L,
            expectedPayloadArtists = artistDataClient.map { it.toPayload(ORIGIN + 3.seconds, 11L) },
            expectedHttpStatus = 409,
            expectedServerGeneration = 1L,
            expectedServerPayloadArtists = artistDataServer.map {
                it.toPayload(ORIGIN - 3.seconds, 1L)
            },
        )

        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artistDataClient.map {
                    it.toUserEntry(
                        updatedAt = ORIGIN + 3.seconds,
                        generation = 2L,
                    )
                } + artistDataServer.map {
                    it.toUserEntry(
                        updatedAt = ORIGIN - 3.seconds,
                        generation = 1L,
                    )
                }
            )

        // TODO: When re-schedule sync is added, assert that a new client sync is sent to server

        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 1L,
            expectedPayloadArtists = artistDataClient.map { it.toPayload(ORIGIN + 3.seconds, 2L) },
            expectedHttpStatus = 200,
            expectedServerGeneration = 2L,
            expectedServerPayloadArtists = artistDataClient.map {
                it.toPayload(ORIGIN + 3.seconds, 2L)
            },
        )

        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artistDataClient.map {
                    it.source.userEntry.copy(
                        generation = 2L,
                        updatedAt = ORIGIN + 3.seconds,
                    )
                } + artistDataServer.map {
                    it.source.userEntry.copy(
                        generation = 1L,
                        updatedAt = ORIGIN - 3.seconds,
                    )
                }
            )
    }

    @Test
    fun singleDevice_uploadOutdated_preservesServerValue() = runTest {
        val (clientDatabase, serverDatabase, userEntryDao, userNotesDao, syncer, settings, data) =
            createTestData()

        val artist = data.first()

        // In the future relative to client, make an edit on the server
        serverDatabase.userArtistQueries.insertUserArtist(
            artist.toEdited(favorite = false, ignored = true)
                .toServerModel(ORIGIN + 3.seconds, 1L)
        )
        serverDatabase.userQueries.incrementUserGeneration(USER_ID).awaitAsOne()
            .shouldBe(1L)

        // Create a client conflict
        settings.lastSyncGeneration = 1L
        userEntryDao.insertArtistUserEntry(
            artist.toEdited(favorite = true, ignored = true).source.userEntry
        )

        syncer.sendClientPayloadToServerAndSync(
            serverDatabase = serverDatabase,
            expectedClientGeneration = 1L,
            expectedPayloadArtists = listOf(
                artist.toEdited(favorite = true, ignored = true)
                    .toPayload(ORIGIN, 2L)
            ),
            expectedHttpStatus = 200,
            expectedServerGeneration = 2L,
            expectedServerPayloadArtists = listOf(
                artist.toEdited(favorite = false, ignored = true)
                    .toPayload(ORIGIN + 3.seconds, 2L)
            ),
        )

        // Client should be up to date with server
        clientDatabase.testQueries.getArtistUserEntries().awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artist.toEdited(favorite = false, ignored = true)
                    .source.userEntry.copy(updatedAt = ORIGIN + 3.seconds, generation = 2L)
            )

        // Server should have generation bumped but preserve state
        serverDatabase.testQueries.getAllUserArtists(USER_ID).awaitAsList()
            .shouldContainExactlyInAnyOrder(
                artist.toEdited(favorite = false, ignored = true)
                    .toServerModel(ORIGIN + 3.seconds, 2L)
            )
    }

    @Test
    fun clientSendsPasswordVerifierHash() = runTest {
        (val syncer) = createTestData()
        syncer.getPayload().userPasswordVerifierHash.shouldBeNull()
        settings.userPasswordVerifierHash = PASSWORD_VERIFIER_HASH
        syncer.getPayload().userPasswordVerifierHash.shouldBe(PASSWORD_VERIFIER_HASH)
    }

    @Test
    fun serverBadPassword_savesSalt() = runTest {
        (val syncer) = createTestData()
        userAuth.submitPassword("3939")
        settings.userSalt.shouldBeNull()

        syncer.syncFromServer(BackendUserRequest.Sync.Response.BadPassword("testServerUserSalt"))
        settings.userSalt.shouldBe("testServerUserSalt")
        settings.lastSyncGeneration.shouldBeNull()

        userAuth.passwordState.shouldBe(AlleyUserPasswordState.MISMATCH)
    }

    @Test
    fun missingPassword_savesSalt() = runTest {
        (val syncer) = createTestData()
        settings.userSalt.shouldBeNull()

        syncer.syncFromServer(BackendUserRequest.Sync.Response.BadPassword("testServerUserSalt"))
        settings.userSalt.shouldBe("testServerUserSalt")
        settings.lastSyncGeneration.shouldBeNull()

        userAuth.passwordState.shouldBe(AlleyUserPasswordState.MISSING)
    }

    context(scope: TestScope)
    private suspend fun createTestData(
        artistData: List<ArtistData> = com.thekeeperofpie.artistalleydatabase.alley.sync.artistData
            .take(3).toList(),
    ): TestData<ArtistData> {
        val clientDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        val clientDatabase = createClientDatabase(clientDriver, artistData)
        val userEntryDao = UserEntryDao(
            driver = { clientDriver },
            database = { clientDatabase },
            settings = settings,
            clock = clock,
        )
        val userNotesDao = UserNotesDao(
            database = { clientDatabase },
            settings = settings,
            clock = clock,
        )
        val syncer = AlleyUserDataSyncer(
            applicationScope = scope,
            database = { clientDatabase },
            userDataSyncDao = UserDataSyncDao(database = { clientDatabase }),
            userEntryDao = userEntryDao,
            userNotesDao = userNotesDao,
            userAuth = userAuth,
            settings = settings,
        )
        return TestData(
            clientDatabase = clientDatabase,
            serverDatabase = createServerDatabase(),
            userEntryDao = userEntryDao,
            userNotesDao = userNotesDao,
            syncer = syncer,
            settings = settings,
            data = artistData,
        )
    }

    context(scope: TestScope)
    private suspend fun <Source> createTestData(
        parameters: Parameters<Source, *, *, *>,
    ): TestData<Source> {
        val clientDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        val clientDatabase = createClientDatabase(clientDriver, parameters)
        val userEntryDao = UserEntryDao(
            driver = { clientDriver },
            database = { clientDatabase },
            settings = settings,
            clock = clock,
        )
        val userNotesDao = UserNotesDao(
            database = { clientDatabase },
            settings = settings,
            clock = clock,
        )
        val syncer = AlleyUserDataSyncer(
            applicationScope = scope,
            database = { clientDatabase },
            userDataSyncDao = UserDataSyncDao(database = { clientDatabase }),
            userEntryDao = userEntryDao,
            userNotesDao = userNotesDao,
            userAuth = AlleyUserAuth(),
            settings = settings,
        )
        return TestData(
            clientDatabase = clientDatabase,
            serverDatabase = createServerDatabase(),
            userEntryDao = userEntryDao,
            userNotesDao = userNotesDao,
            syncer = syncer,
            settings = settings,
            data = parameters.data(),
        )
    }

    private suspend fun createClientDatabase(
        driver: SqlDriver,
        artistData: List<ArtistData>,
    ): AlleySqlDatabase {
        AlleySqlDatabase.Schema.create(driver).await()
        return DaoUtils.createAlleySqlDatabase(driver).apply {
            artistData.forEach {
                testQueries.insertArtist(it.source.artist.databaseEntry.toArtistEntry(it.source.artist.year))
            }
        }
    }

    private suspend fun <Source> createClientDatabase(
        driver: SqlDriver,
        parameters: Parameters<Source, *, *, *>,
    ): AlleySqlDatabase {
        AlleySqlDatabase.Schema.create(driver).await()
        return DaoUtils.createAlleySqlDatabase(driver).apply {
            with(parameters) {
                data().forEach {
                    testQueries.insertBaseEntry(it)
                }
            }
        }
    }

    private suspend fun AlleyUserDataSyncer.sendClientPayloadToServerAndSync(
        serverDatabase: AlleyUserDatabase,
        expectedClientGeneration: Long,
        expectedPayloadArtists: List<UserDataSyncPayload.Artist>,
        expectedHttpStatus: Short,
        expectedServerGeneration: Long,
        expectedServerPayloadArtists: List<UserDataSyncPayload.Artist>,
    ) {
        val clientPayload = getPayload()
        clientPayload.generation.shouldBe(expectedClientGeneration)
        clientPayload.artists.shouldContainExactlyInAnyOrder(expectedPayloadArtists)

        val [httpStatus, serverResponse] =
            UserDataHandler.syncFromClient(clock, USER_ID, clientPayload, serverDatabase)
        httpStatus.shouldBe(expectedHttpStatus)
        when (serverResponse) {
            is BackendUserRequest.Sync.Response.BadPassword -> null
            is BackendUserRequest.Sync.Response.Conflict -> serverResponse.payload
            is BackendUserRequest.Sync.Response.Success -> serverResponse.payload
        }?.should {
            it.generation.shouldBe(expectedServerGeneration)
            it.artists.shouldContainExactlyInAnyOrder(expectedServerPayloadArtists)
        }
        syncFromServer(serverResponse)
        settings.lastSyncGeneration.shouldBe(expectedServerGeneration)
    }

    private suspend fun <Payload> AlleyUserDataSyncer.sendClientPayloadToServerAndSync2(
        parameters: Parameters<*, *, Payload, *>,
        serverDatabase: AlleyUserDatabase,
        expectedClientGeneration: Long,
        expectedPayload: List<Payload>,
        expectedHttpStatus: Short,
        expectedServerGeneration: Long,
        expectedServerPayload: List<Payload>,
    ) {
        val clientPayload = getPayload()
        clientPayload.generation.shouldBe(expectedClientGeneration)
        parameters.field(clientPayload).shouldContainExactlyInAnyOrder(expectedPayload)

        val [httpStatus, serverResponse] =
            UserDataHandler.syncFromClient(clock, USER_ID, clientPayload, serverDatabase)

        if (serverResponse is BackendUserRequest.Sync.Response.BadPassword &&
            parameters.requiresPassword
        ) {
            settings.userPasswordVerifierHash = PASSWORD_VERIFIER_HASH
            sendClientPayloadToServerAndSync2(
                parameters = parameters,
                serverDatabase = serverDatabase,
                expectedClientGeneration = expectedClientGeneration,
                expectedPayload = expectedPayload,
                expectedHttpStatus = expectedHttpStatus,
                expectedServerGeneration = expectedServerGeneration,
                expectedServerPayload = expectedServerPayload,
            )
            return
        }

        httpStatus.shouldBe(expectedHttpStatus)
        val payload = when (serverResponse) {
            is BackendUserRequest.Sync.Response.BadPassword -> null
            is BackendUserRequest.Sync.Response.Conflict -> serverResponse.payload
            is BackendUserRequest.Sync.Response.Success -> serverResponse.payload
        }

        syncFromServer(serverResponse)

        if (payload != null) {
            payload.generation.shouldBe(expectedServerGeneration)
            parameters.field(payload).shouldContainExactlyInAnyOrder(expectedServerPayload)
            settings.userSalt
                .shouldBe(serverResponse.userSalt)
                .shouldBe(
                    serverDatabase.userQueries.getUserMetadata(USER_ID).awaitAsOne().salt
                )
        }
    }

    private val ParametersArtists = Parameters(
        data = { artistData.take(3).toList() },
        field = { it.artists },
        insertBaseEntry = {
            insertArtist(it.source.artist.databaseEntry.toArtistEntry(it.source.artist.year))
        },
        insertUserEntry = { entryDao, _, data -> entryDao.insertArtistUserEntry(data.source.userEntry) },
        insertServerEntry = { userArtistQueries.insertUserArtist(it) },
        getClientEntries = { testQueries.getArtistUserEntries().awaitAsList() },
        getServerEntries = { testQueries.getAllUserArtists(USER_ID).awaitAsList() },
        toUserEntry = ArtistData::toUserEntry,
        toPayload = ArtistData::toPayload,
        toServerModel = ArtistData::toServerModel,
    )

    private val ParametersArtistNotes = Parameters(
        data = { artistNotesData.take(3).toList() },
        field = { it.artistNotes },
        insertBaseEntry = {
            insertArtist(it.source.first.databaseEntry.toArtistEntry(it.source.first.year))
        },
        insertUserEntry = { _, notesDao, data ->
            notesDao.updateArtistNotes(
                artistId = data.source.first.id,
                year = data.source.second.dataYear,
                notes = data.source.third.notes,
            )
        },
        insertServerEntry = { userArtistNotesQueries.insertUserArtistNotes(it) },
        getClientEntries = { testQueries.getArtistNotes().awaitAsList() },
        getServerEntries = { testQueries.getAllUserArtistNotes(USER_ID).awaitAsList() },
        toUserEntry = ArtistNotesData::toUserEntry,
        toPayload = ArtistNotesData::toPayload,
        toServerModel = ArtistNotesData::toServerModel,
        requiresPassword = true,
    )

    private val ParametersStampRallies = Parameters(
        data = { stampRallyData.take(3).toList() },
        field = { it.rallies },
        insertBaseEntry = {
            insertStampRally(it.source.stampRally.toStampRallyEntry(it.source.stampRally.year))
        },
        insertUserEntry = { entryDao, _, data -> entryDao.insertStampRallyUserEntry(data.source.userEntry) },
        insertServerEntry = { userStampRallyQueries.insertUserStampRally(it) },
        getClientEntries = { testQueries.getStampRallyUserEntries().awaitAsList() },
        getServerEntries = { testQueries.getAllUserStampRallies(USER_ID).awaitAsList() },
        toUserEntry = StampRallyData::toUserEntry,
        toPayload = StampRallyData::toPayload,
        toServerModel = StampRallyData::toServerModel,
    )

    private val ParametersStampRallyNotes = Parameters(
        data = { stampRallyNotesData.take(3).toList() },
        field = { it.rallyNotes },
        insertBaseEntry = { insertStampRally(it.source.first.toStampRallyEntry(it.source.first.year)) },
        insertUserEntry = { _, notesDao, data ->
            notesDao.updateStampRallyNotes(
                stampRallyId = data.source.first.id,
                notes = data.source.third.notes,
            )
        },
        insertServerEntry = { userStampRallyNotesQueries.insertUserStampRallyNotes(it) },
        getClientEntries = { testQueries.getStampRallyNotes().awaitAsList() },
        getServerEntries = { testQueries.getAllUserStampRallyNotes(USER_ID).awaitAsList() },
        toUserEntry = StampRallyNotesData::toUserEntry,
        toPayload = StampRallyNotesData::toPayload,
        toServerModel = StampRallyNotesData::toServerModel,
        requiresPassword = true,
    )

    private val ParametersSeries = Parameters(
        data = { seriesData.take(3).toList() },
        field = { it.series },
        insertBaseEntry = { insertSeries(it.source.series.toSeriesEntry()) },
        insertUserEntry = { entryDao, _, data -> entryDao.insertSeriesUserEntry(data.source.userEntry) },
        insertServerEntry = { userSeriesQueries.insertUserSeries(it) },
        getClientEntries = { testQueries.getSeriesUserEntries().awaitAsList() },
        getServerEntries = { testQueries.getAllUserSeries(USER_ID).awaitAsList() },
        toUserEntry = SeriesData::toUserEntry,
        toPayload = SeriesData::toPayload,
        toServerModel = SeriesData::toServerModel,
    )

    private val ParametersMerch = Parameters(
        data = { merchData.take(3).toList() },
        field = { it.merch },
        insertBaseEntry = { insertMerch(it.source.merch) },
        insertUserEntry = { entryDao, _, data -> entryDao.insertMerchUserEntry(data.source.userEntry) },
        insertServerEntry = { userMerchQueries.insertUserMerch(it) },
        getClientEntries = { testQueries.getMerchUserEntries().awaitAsList() },
        getServerEntries = { testQueries.getAllUserMerch(USER_ID).awaitAsList() },
        toUserEntry = MerchData::toUserEntry,
        toPayload = MerchData::toPayload,
        toServerModel = MerchData::toServerModel,
    )

    data class Parameters<Source, UserEntry, Payload, ServerModel>(
        val data: () -> List<Source>,
        val field: (UserDataSyncPayload) -> List<Payload>?,
        val insertBaseEntry: suspend TestQueries.(Source) -> Unit,
        val insertUserEntry: suspend (UserEntryDao, UserNotesDao, Source) -> Unit,
        val insertServerEntry: suspend AlleyUserDatabase.(ServerModel) -> Unit,
        val getClientEntries: suspend AlleySqlDatabase.() -> List<UserEntry>,
        val getServerEntries: suspend AlleyUserDatabase.() -> List<ServerModel>,
        val toUserEntry: Source.(updatedAt: Instant, generation: Long) -> UserEntry,
        val toPayload: suspend Source.(updatedAt: Instant, generation: Long) -> Payload,
        val toServerModel: suspend Source.(updatedAt: Instant, generation: Long) -> ServerModel,
        val requiresPassword: Boolean = false,
    )

    private data class TestData<Source>(
        val clientDatabase: AlleySqlDatabase,
        val serverDatabase: AlleyUserDatabase,
        val userEntryDao: UserEntryDao,
        val userNotesDao: UserNotesDao,
        val syncer: AlleyUserDataSyncer,
        val settings: AlleyUserSettings,
        val data: List<Source>,
    )
}
