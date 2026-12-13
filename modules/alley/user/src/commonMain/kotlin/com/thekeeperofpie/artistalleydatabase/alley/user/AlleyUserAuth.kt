package com.thekeeperofpie.artistalleydatabase.alley.user

import androidx.compose.ui.platform.UriHandler
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendUserRequest
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
expect class AlleyUserAuth {

    var isLoggedIn: Boolean
        private set

    var passwordState: AlleyUserPasswordState?
        private set

    fun startAuth(uriHandler: UriHandler, url: String)

    fun submitPassword(password: String)

    suspend fun encryptor(): AlleyUserEncryptor

    suspend fun sync(payload: UserDataSyncPayload): BackendUserRequest.Sync.Response

    fun onBadPassword()
}

enum class AlleyUserPasswordState {
    NOT_NEEDED, MISSING, CORRECT, MISMATCH
}

@Suppress("UnusedReceiverParameter")
internal val AlleyUserAuth.COOKIE_CLIENT_AUTH_SIGNAL get() = "AADB_Authorized"
