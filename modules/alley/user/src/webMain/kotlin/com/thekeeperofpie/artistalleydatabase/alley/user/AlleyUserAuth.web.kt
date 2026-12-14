package com.thekeeperofpie.artistalleydatabase.alley.user

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.eygraber.uri.Uri
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendUserRequest
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.ApplicationScope
import com.thekeeperofpie.artistalleydatabase.utils.web.LockManager
import com.thekeeperofpie.artistalleydatabase.utils.web.cookieStore
import com.thekeeperofpie.artistalleydatabase.utils.web.promise
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.browser.localStorage
import kotlinx.browser.window
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.await
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@SingleIn(AppScope::class)
@Inject
actual class AlleyUserAuth(
    private val appScope: ApplicationScope,
    private val keyStore: AlleyAuthKeyStore,
    private val settings: AlleyUserSettings,
    private val userApi: AlleyUserApi,
    private val databaseMetadataProvider: AlleyUserDatabaseMetadataProvider? = null,
) {

    actual var isLoggedIn: Boolean by mutableStateOf(false)
        private set

    actual var passwordState: AlleyUserPasswordState? by mutableStateOf(null)
        private set

    // Block other requests until the auth code is checked,
    // otherwise a parallel request could clear the token
    private var checkedAuthCode = CompletableDeferred<Unit>()

    init {
        appScope.launch {
            try {
                isLoggedIn = cookieStore.get(COOKIE_CLIENT_AUTH_SIGNAL).await()?.value != null
                checkAuth()
                cookieStore.addEventListener("change") {
                    val changedAuth = it.changed.toList()
                        .find { it.name == COOKIE_CLIENT_AUTH_SIGNAL }
                    if (changedAuth != null) {
                        isLoggedIn = true
                    }
                    val deletedAuth = it.deleted.toList()
                        .find { it.name == COOKIE_CLIENT_AUTH_SIGNAL }
                    if (deletedAuth != null) {
                        isLoggedIn = false
                    }
                }
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
            }
        }

        appScope.launch {
            if (!settings.pendingUserAuthCode.isNullOrEmpty()) {
                try {
                    // Use web lock to avoid double initialization of a tab from
                    // exchanging the auth code multiple times
                    (window.navigator as Navigator).locks.request<JsAny?>("AADB_authCode") {
                        promise {
                            val pendingUserAuthCode = settings.pendingUserAuthCode
                            if (pendingUserAuthCode != null &&
                                cookieStore.get(COOKIE_CLIENT_AUTH_SIGNAL).await()?.value == null
                            ) {
                                userApi.exchangeAuthCode(pendingUserAuthCode)
                            }
                            null
                        }
                    }.await()
                } catch (_: Throwable) {
                    currentCoroutineContext().ensureActive()
                    val pendingUserAuthCode = settings.pendingUserAuthCode
                    if (pendingUserAuthCode != null) {
                        userApi.exchangeAuthCode(pendingUserAuthCode)
                    }
                }
                settings.pendingUserAuthCode = null
                delay(1.seconds)
            }
            checkedAuthCode.complete(Unit)

            if (databaseMetadataProvider?.hasEncryptedValues() == true) {
                try {
                    encryptor()
                } catch (_: Throwable) {
                    currentCoroutineContext().ensureActive()
                    onBadPassword()
                }
            }
        }
    }

    actual fun startAuth(url: String) {
        appScope.launch {
            val keys = AlleyCryptography.generateOneTimeEncryptionKeys()
            // Writes backing the state are async, so navigating can stop the window before it
            // gets written, instead access the API directly to write the raw value
            // TODO: Use digital signature instead of raw key?
            localStorage.setItem("pendingUserAuthCode", keys.publicKey)
            window.location.href = url + "&state=${Uri.encode(keys.publicKey)}"
        }
    }

    actual fun logOut() {
        appScope.launch {
            try {
                keyStore.clear()
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
            }
            userApi.logOut()
        }
    }

    actual fun deleteAccount(url: String) {
        appScope.launch {
            try {
                keyStore.clear()
            } catch (t: Throwable) {
                currentCoroutineContext().ensureActive()
                t.printStackTrace()
            }
            window.location.href = url + "&state=${settings.userSalt?.let(Uri::encode)}"
        }
    }

    private fun checkAuth() {
        appScope.launch {
            try {
                checkedAuthCode.await()
                userApi.checkAuth()
            } catch (_: Throwable) {
                currentCoroutineContext().ensureActive()
            }
        }
    }

    actual fun submitPassword(password: String) {
        passwordState = null
        appScope.launch {
            keyStore.submitClientSidePassword(password)
        }
    }

    actual suspend fun encryptor(): AlleyUserEncryptor = try {
        keyStore.encryptor()
    } catch (t: Throwable) {
        onBadPassword()
        throw t
    }

    actual suspend fun sync(payload: UserDataSyncPayload): BackendUserRequest.Sync.Response =
        userApi.sync(payload)

    actual fun onBadPassword() {
        passwordState = if (settings.userPasswordVerifierHash.isNullOrBlank()) {
            AlleyUserPasswordState.MISSING
        } else {
            AlleyUserPasswordState.MISMATCH
        }
    }
}

private external interface Navigator {
    val locks: LockManager
}
