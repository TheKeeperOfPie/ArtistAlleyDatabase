package com.thekeeperofpie.artistalleydatabase.alley.user

import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendUserRequest
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.AES
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.runBlocking
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.io.bytestring.hexToByteString
import kotlinx.io.bytestring.toHexString

@SingleIn(AppScope::class)
@Inject
actual class AlleyUserAuth {

    actual var isLoggedIn: Boolean by mutableStateOf(false)
        private set

    actual var passwordState: AlleyUserPasswordState? by mutableStateOf(null)
        private set

    actual fun startAuth(url: String) {
        isLoggedIn = true
        passwordState = AlleyUserPasswordState.MISSING
    }

    actual fun logOut() {
        isLoggedIn = false
        passwordState = null
    }

    actual fun deleteAccount(url: String) {
        isLoggedIn = false
        passwordState = null
    }

    actual fun submitPassword(password: String) {
        passwordState = AlleyUserPasswordState.CORRECT
    }

    actual suspend fun encryptor(): AlleyUserEncryptor = object : AlleyUserEncryptor {
        override suspend fun encrypt(value: String) = symmetricEncrypt(DESKTOP_STATIC_KEY, value)
        override suspend fun decrypt(encrypted: String) =
            symmetricDecrypt(DESKTOP_STATIC_KEY, encrypted)
    }

    actual suspend fun sync(payload: UserDataSyncPayload): BackendUserRequest.Sync.Response =
        throw UnsupportedOperationException()

    companion object {
        @VisibleForTesting
        val DESKTOP_STATIC_KEY = runBlocking { AlleyCryptography.generateSymmetricEncryptionKey() }

        // Doesn't use GCM because tests can't reproduce the random IV to get a comparable value;
        // should never be used in production
        @OptIn(DelicateCryptographyApi::class)
        @VisibleForTesting
        suspend fun symmetricEncrypt(key: String, payload: String): String =
            CryptographyProvider.Default.get(AES.ECB).keyDecoder()
                .decodeFromByteString(AES.Key.Format.RAW, key.hexToByteString())
                .cipher()
                .encrypt(payload.encodeToByteString())
                .toHexString()

        @OptIn(DelicateCryptographyApi::class)
        @VisibleForTesting
        suspend fun symmetricDecrypt(key: String, payload: String): String =
            CryptographyProvider.Default.get(AES.ECB)
                .keyDecoder()
                .decodeFromByteString(AES.Key.Format.RAW, key.hexToByteString())
                .cipher()
                .decrypt(payload.hexToByteString())
                .decodeToString()
    }

    actual fun onBadPassword() {
        passwordState = if (passwordState == AlleyUserPasswordState.CORRECT) {
            AlleyUserPasswordState.MISMATCH
        } else {
            AlleyUserPasswordState.MISSING
        }
    }
}
