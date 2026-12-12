package com.thekeeperofpie.artistalleydatabase.alley.sync

import app.cash.sqldelight.async.coroutines.awaitAsOne
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.user.UserDataHandler
import com.thekeeperofpie.artistalleydatabase.alley.functions.user.AlleyUserDatabase
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendUserRequest
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.asClock
import kotlin.test.Test
import kotlin.time.TestTimeSource

class UserDataSyncPasswordTest {

    private val timeSource = TestTimeSource()
    private val clock = timeSource.asClock(ORIGIN)

    private val artistNotes = artistNotesData.first()
    private val rallyNotes = stampRallyNotesData.first()

    @Test
    fun notRequired() = runTest {
        val serverDatabase = createServerDatabase()
        val payload = UserDataSyncPayload(0, userPasswordVerifierHash = null)
        payload.hasEncryptedNotes().shouldBeFalse()
        val [status, response] = UserDataHandler.syncFromClient(
            clock = clock,
            userId = USER_ID,
            payload = payload,
            database = serverDatabase,
        )
        status.shouldBe(200)
        response.shouldBeInstanceOf<BackendUserRequest.Sync.Response.Success>()
        serverDatabase.getServerStoredVerifierHash().shouldBeNull()
    }

    @Test
    fun notRequired_setAnyways() = runTest {
        val serverDatabase = createServerDatabase()
        val payload = UserDataSyncPayload(0, userPasswordVerifierHash = PASSWORD_VERIFIER_HASH)
        payload.hasEncryptedNotes().shouldBeFalse()
        val [status, response] = UserDataHandler.syncFromClient(
            clock = clock,
            userId = USER_ID,
            payload = payload,
            database = serverDatabase,
        )
        status.shouldBe(200)
        response.shouldBeInstanceOf<BackendUserRequest.Sync.Response.Success>()
        serverDatabase.getServerStoredVerifierHash().shouldBe(PASSWORD_VERIFIER_HASH)
    }

    @Test
    fun artistNotes_requiresPassword() = runTest {
        testRequiresPassword(
            UserDataSyncPayload(
                generation = 0,
                userPasswordVerifierHash = null,
                artistNotes = listOf(artistNotes.toPayload(ORIGIN, 1L)),
            )
        )
    }

    @Test
    fun rallyNotes_requiresPassword() = runTest {
        testRequiresPassword(
            UserDataSyncPayload(
                generation = 0,
                userPasswordVerifierHash = null,
                rallyNotes = listOf(rallyNotes.toPayload(ORIGIN, 1L)),
            )
        )
    }

    @Test
    fun missingVerifier_respondsBadPassword() = runTest {
        val serverDatabase = createServerDatabase()
        serverDatabase.userQueries.setPasswordVerifierHash(PASSWORD_VERIFIER_HASH, USER_ID)

        val [status, response] = UserDataHandler.syncFromClient(
            clock = clock,
            userId = USER_ID,
            payload = UserDataSyncPayload(
                generation = 0,
                userPasswordVerifierHash = null,
                artistNotes = listOf(artistNotes.toPayload(ORIGIN, 1L)),
            ),
            database = serverDatabase,
        )
        status.shouldBe(422)
        response.shouldBeBadPassword(serverDatabase)

        // Check the server verifier didn't change
        serverDatabase.getServerStoredVerifierHash().shouldBe(PASSWORD_VERIFIER_HASH)
    }

    @Test
    fun matchingVerifier_respondsSuccess() = runTest {
        val serverDatabase = createServerDatabase()
        serverDatabase.userQueries.setPasswordVerifierHash(PASSWORD_VERIFIER_HASH, USER_ID)
        val [status, response] = UserDataHandler.syncFromClient(
            clock = clock,
            userId = USER_ID,
            payload = UserDataSyncPayload(
                generation = 0,
                userPasswordVerifierHash = PASSWORD_VERIFIER_HASH,
                artistNotes = listOf(artistNotes.toPayload(ORIGIN, 1L)),
            ),
            database = serverDatabase,
        )
        status.shouldBe(200)
        response.shouldBeInstanceOf<BackendUserRequest.Sync.Response.Success>()
        serverDatabase.getServerStoredVerifierHash().shouldBe(PASSWORD_VERIFIER_HASH)
    }

    @Test
    fun mismatchVerifier_respondsBadPassword() = runTest {
        val serverDatabase = createServerDatabase()
        serverDatabase.userQueries.setPasswordVerifierHash(PASSWORD_VERIFIER_HASH, USER_ID)

        val [status, response] = UserDataHandler.syncFromClient(
            clock = clock,
            userId = USER_ID,
            payload = UserDataSyncPayload(
                generation = 0,
                userPasswordVerifierHash = "badVerifier",
                artistNotes = listOf(artistNotes.toPayload(ORIGIN, 1L)),
            ),
            database = serverDatabase,
        )
        status.shouldBe(422)
        response.shouldBeBadPassword(serverDatabase)

        // Check the server verifier didn't change
        serverDatabase.getServerStoredVerifierHash().shouldBe(PASSWORD_VERIFIER_HASH)
    }

    private suspend fun AlleyUserDatabase.getServerStoredVerifierHash() =
        userQueries.getUserMetadata(USER_ID).awaitAsOne()
            .passwordVerifierHash

    private suspend fun BackendUserRequest.Sync.Response.shouldBeBadPassword(
        serverDatabase: AlleyUserDatabase,
    ) {
        shouldBeInstanceOf<BackendUserRequest.Sync.Response.BadPassword>()
            .userSalt
            .shouldBe(
                serverDatabase.userQueries.getUserMetadata(USER_ID).awaitAsOne().salt
            )
    }

    private suspend fun testRequiresPassword(basePayload: UserDataSyncPayload) {
        basePayload.hasEncryptedNotes().shouldBeTrue()
        val serverDatabase = createServerDatabase()

        val [status1, response1] = UserDataHandler.syncFromClient(
            clock = clock,
            userId = USER_ID,
            payload = basePayload,
            database = serverDatabase,
        )
        status1.shouldBe(422)
        response1.shouldBeBadPassword(serverDatabase)

        val [status2, response2] = UserDataHandler.syncFromClient(
            clock = clock,
            userId = USER_ID,
            payload = basePayload.copy(userPasswordVerifierHash = PASSWORD_VERIFIER_HASH),
            database = serverDatabase,
        )
        status2.shouldBe(200)
        response2.shouldBeInstanceOf<BackendUserRequest.Sync.Response.Success>()
        serverDatabase.getServerStoredVerifierHash().shouldBe(PASSWORD_VERIFIER_HASH)
    }
}
