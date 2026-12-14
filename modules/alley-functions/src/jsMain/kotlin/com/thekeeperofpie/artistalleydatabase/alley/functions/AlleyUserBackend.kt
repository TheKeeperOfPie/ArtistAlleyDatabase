package com.thekeeperofpie.artistalleydatabase.alley.functions

import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.AuthToken
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.RefreshToken
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.user.UserDataHandler
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.user.UserId
import com.thekeeperofpie.artistalleydatabase.alley.functions.cloudflare.cookies
import com.thekeeperofpie.artistalleydatabase.alley.functions.cloudflare.createAuthToken
import com.thekeeperofpie.artistalleydatabase.alley.functions.cloudflare.createRefreshToken
import com.thekeeperofpie.artistalleydatabase.alley.functions.cloudflare.crypto
import com.thekeeperofpie.artistalleydatabase.alley.functions.discord.DiscordAuthApi
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyAuthorization
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendUserRequest
import com.thekeeperofpie.artistalleydatabase.alley.user.AuthCode
import com.thekeeperofpie.artistalleydatabase.alley.user.UserRefreshToken
import com.thekeeperofpie.artistalleydatabase.alley.user.UserSession
import kotlinx.coroutines.await
import kotlinx.serialization.json.Json
import org.w3c.dom.url.URL
import org.w3c.fetch.Headers
import org.w3c.fetch.Response
import org.w3c.fetch.ResponseInit
import kotlin.time.Clock

internal object AlleyUserBackend {

    private val unauthorized
        get() = Response("", ResponseInit(status = 401, headers = Headers().apply {
            attachRefreshToken(null)
        }))

    private val forbidden
        get() = Response("", ResponseInit(status = 403, headers = Headers().apply {
            attachAuthToken(null)
        }))

    suspend fun handleRequest(context: EventContext, path: String): Response {
        val pathSegments = path.removePrefix("/").split("/")
        val firstSegment = pathSegments.getOrNull(0)

        return when (firstSegment) {
            "", null -> Json.decodeFromString<BackendUserRequest>(context.request.text().await())
                .run {
                    when (this) {
                        is BackendUserRequest.Sync -> handleSync(context, this)
                    }
                }
            "login" -> handleLogin(context)
            "delete" -> handleAccountDeletion(context)
            "refresh" -> when (pathSegments.getOrNull(1)) {
                // Path must be /refresh prefixed to receive the cookie set by the server
                "logout" -> handleLogout(context)
                else -> handleAuthRefresh(context)
            }
            "auth" -> handleAuthCode(context)
            "check" -> checkAuth(context)
            else -> Response("", ResponseInit(status = 404))
        }
    }

    private suspend fun handleLogin(context: EventContext): Response {
        val url = URL(context.request.url)
        val params = url.searchParams
        val code = params.get("code") ?: return Response("", ResponseInit(status = 404))
        val state = params.get("state") ?: return Response("", ResponseInit(status = 404))

        val userId = getUserIdAndRevokeDiscordToken(context, code)
            ?: return Response("", ResponseInit(status = 404))

        BackendDatabases.userDatabase(context).authCodeQueries
            .insertCode(AuthCode(state, userId))

        return Response("", ResponseInit(status = 200, headers = Headers().apply {
            attachRefreshToken(null)
            attachAuthToken(null)
        }))
    }

    private suspend fun handleLogout(context: EventContext): Response {
        val cookies = context.request.headers.cookies
        val refreshToken = cookies[AlleyAuthorization.COOKIE_REFRESH_TOKEN]
            ?.let(::RefreshToken)
            ?: return unauthorized

        val database = BackendDatabases.userDatabase(context)
        val userId =
            database.userRefreshTokenQueries.checkRefreshToken(refreshToken).awaitAsOneOrNull()
                ?: return unauthorized

        database.userRefreshTokenQueries.deleteRefreshToken(userId, refreshToken)

        return Response("", ResponseInit(status = 200, headers = Headers().apply {
            attachRefreshToken(null)
            attachAuthToken(null)
        }))
    }

    private suspend fun handleAccountDeletion(context: EventContext): Response {
        val url = URL(context.request.url)
        val params = url.searchParams
        val code = params.get("code") ?: return Response("", ResponseInit(status = 404))
        val userSalt = params.get("state") ?: return Response("", ResponseInit(status = 404))

        val userId = getUserIdAndRevokeDiscordToken(context, code)
            ?: return Response("", ResponseInit(status = 404))

        val database = BackendDatabases.userDatabase(context)
        val expectedUserSalt = database.userQueries.getUserMetadata(userId)
            .awaitAsOneOrNull()
            ?.salt
        if (expectedUserSalt != userSalt) {
            return Response(
                """
                <!DOCTYPE html>
                <html lang="en">
                  <head>
                    <meta charset="utf-8">
                    <meta name="color-scheme" content="dark light" />
                    <title>Artist Alley Directory Account Deletion</title>
                  </head>
                  <body>
                    <h1>Discord account did not match the account which requested deletion</h1>
                  </body>
                </html>
            """.trimIndent(),
                ResponseInit(
                    status = 404,
                    headers = Headers().apply {
                        set("Content-Type", "text/html")
                    },
                )
            )
        }
        database.userQueries
            .deleteUserAccount(userId)
            .await()

        return Response(
            """
                <!DOCTYPE html>
                <html lang="en">
                  <head>
                    <meta charset="utf-8">
                    <meta name="color-scheme" content="dark light" />
                    <title>Artist Alley Directory Account Deletion</title>
                  </head>
                  <body>
                    <h1>Account deleted, refresh the app and it should be logged out</h1>
                  </body>
                </html>
            """.trimIndent(),
            ResponseInit(
                status = 200,
                headers = Headers().apply {
                    attachRefreshToken(null)
                    attachAuthToken(null)
                    set("Content-Type", "text/html")
                },
            )
        )
    }

    private suspend fun getUserIdAndRevokeDiscordToken(
        context: EventContext,
        authCode: String,
    ): UserId? {
        val authResponse = DiscordAuthApi.getAuth(context.env, authCode)
        return try {
            DiscordAuthApi.getUserId(authResponse.accessToken)?.let {
                UserId(AlleyCryptography.hashUserId(context.env.USER_ID_PEPPER, it))
            }
        } finally {
            try {
                DiscordAuthApi.revokeToken(
                    context.env,
                    authResponse.accessToken,
                    isRefreshToken = false
                )
            } finally {
                DiscordAuthApi.revokeToken(
                    context.env,
                    authResponse.accessToken,
                    isRefreshToken = true
                )
            }
        }
    }

    private suspend fun handleAuthCode(context: EventContext): Response {
        val authCode = context.request.text().await()
        val database = BackendDatabases.userDatabase(context)

        val userId = database.authCodeQueries.consumeCode(authCode).awaitAsOneOrNull()
            ?: return Response("", ResponseInit(status = 403, headers = Headers()))

        database.userQueries.provisionUser(userId)

        // TODO: Only store token hashes rather than raw token
        val refreshToken = crypto.createRefreshToken()
        database.userRefreshTokenQueries.provisionRefreshToken(
            UserRefreshToken(
                userId = userId,
                refreshToken = refreshToken,
                createdAt = Clock.System.now(),
                deviceIdentifier = context.request.headers.get("User-Agent"),
            )
        )

        val authToken = crypto.createAuthToken()
        database.userSessionQueries.createSession(
            UserSession(
                userId = userId,
                refreshToken = refreshToken,
                authToken = authToken,
                createdAt = Clock.System.now(),
            )
        )

        return Response("", ResponseInit(status = 200, headers = Headers().apply {
            attachRefreshToken(refreshToken)
            attachAuthToken(authToken)
        }))
    }

    private suspend fun handleAuthRefresh(context: EventContext): Response {
        // TODO: Pass the userId and only check that row
        val database = BackendDatabases.userDatabase(context)
        val cookies = context.request.headers.cookies
        val refreshToken = cookies[AlleyAuthorization.COOKIE_REFRESH_TOKEN]
            ?.let(::RefreshToken)
            ?: return unauthorized

        val userId =
            database.userRefreshTokenQueries.checkRefreshToken(refreshToken).awaitAsOneOrNull()
                ?: return unauthorized

        val oldAuthToken = cookies[AlleyAuthorization.COOKIE_AUTH_TOKEN]
        if (oldAuthToken != null) {
            database.userSessionQueries.revokeAuthToken(userId, AuthToken(oldAuthToken))
        }

        val newAuthToken = crypto.createAuthToken()
        database.userSessionQueries.createSession(
            UserSession(
                userId = userId,
                refreshToken = refreshToken,
                authToken = newAuthToken,
                createdAt = Clock.System.now(),
            )
        )

        return Response("", ResponseInit(status = 200, headers = Headers().apply {
            attachAuthToken(newAuthToken)
        }))
    }

    private suspend fun checkAuth(context: EventContext): Response {
        val database = BackendDatabases.userDatabase(context)
        val authToken = context.request.headers.cookies[AlleyAuthorization.COOKIE_AUTH_TOKEN]
            ?: return forbidden
        database.userSessionQueries.checkAuthToken(AuthToken(authToken)).awaitAsOneOrNull()
            ?: return forbidden
        // TODO: Time based expiry
        return Response("", ResponseInit(status = 200, headers = Headers()))
    }

    private fun Headers.attachRefreshToken(refreshToken: RefreshToken?) {
        if (refreshToken == null) {
            attachAuthToken(null)
        }

        val maxAge = if (refreshToken == null) 0 else 31536000
        append(
            "Set-Cookie",
            "${AlleyAuthorization.COOKIE_REFRESH_TOKEN}=${refreshToken?.token.orEmpty()}; Max-Age=$maxAge; Path=/user/api/refresh; Secure; HttpOnly; SameSite=Strict"
        )
        val authorized = if (refreshToken == null) 0 else 1
        append(
            "Set-Cookie",
            "${AlleyAuthorization.COOKIE_INSECURE_AUTHORIZED}=$authorized; Path=/; Max-Age=$maxAge; Secure; SameSite=Strict"
        )

    }

    private fun Headers.attachAuthToken(authToken: AuthToken?) {
        val maxAge = if (authToken == null) 0 else 86400
        append(
            "Set-Cookie",
            "${AlleyAuthorization.COOKIE_AUTH_TOKEN}=${authToken?.token.orEmpty()}; Max-Age=$maxAge; Path=/user/api; Secure; HttpOnly; SameSite=Strict"
        )
    }

    private suspend fun handleSync(
        context: EventContext,
        request: BackendUserRequest.Sync,
    ): Response {
        val userId = readUserIdFromAuthToken(context) ?: return forbidden
        val driver = ManualTransactionSqlDriver(
            DatabaseDrivers.userSqlDriver(context),
            context.env.ARTIST_ALLEY_USER_DB
        )
        val database = BackendDatabases.userDatabase(context, driver)

        val [httpStatus, response] = UserDataHandler.syncFromClient(
            clock = Clock.System,
            userId = userId,
            payload = request.syncPayload,
            database = database,
        )
        return request.makeResponse(response = response, status = httpStatus)
    }

    private suspend fun readUserIdFromAuthToken(context: EventContext): UserId? {
        val database = BackendDatabases.userDatabase(context)
        // TODO: Check expiry
        val authToken = context.request.headers.cookies[AlleyAuthorization.COOKIE_AUTH_TOKEN]
            ?: return null
        return database.userSessionQueries.checkAuthToken(AuthToken(authToken)).awaitAsOneOrNull()
    }

    @Suppress("UnusedReceiverParameter")
    private inline fun <reified Request : BackendUserRequest.WithResponse<Response>, reified Response> Request.makeResponse(
        response: Response?,
        status: Short = 200,
    ): org.w3c.fetch.Response = if (response == null) {
        Utils.jsonResponse(value = null, status = status)
    } else {
        Utils.jsonResponse<Response>(value = response, status = status)
    }
}
