package com.thekeeperofpie.artistalleydatabase.alley.user

import com.thekeeperofpie.artistalleydatabase.utils.kotlin.ApplicationScope
import dev.zacsweers.metro.Inject
import js.array.toJsArray
import js.buffer.ArrayBuffer
import js.coroutines.resumeWithError
import js.errors.JsErrorLike
import js.objects.unsafeJso
import js.typedarrays.Uint8Array
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import web.crypto.AesGcmParams
import web.crypto.AlgorithmIdentifier
import web.crypto.CryptoKey
import web.crypto.KeyFormat
import web.crypto.KeyUsage
import web.crypto.Pbkdf2Params
import web.crypto.crypto
import web.crypto.decrypt
import web.crypto.deriveBits
import web.crypto.encrypt
import web.crypto.importKey
import web.crypto.raw
import web.encoding.TextDecoder
import web.encoding.TextEncoder
import web.events.EventHandler
import web.idb.IDBRequest
import web.idb.IDBTransactionMode
import web.idb.IDBValidKey
import web.idb.indexedDB
import web.idb.readonly
import web.idb.readwrite
import kotlin.coroutines.resume

private val ENCRYPTION_KEY_STORE = "encryptionKeys"
private val ENCRYPTION_KEY = IDBValidKey("encryptionKey")

@Inject
class AlleyAuthKeyStore(
    private val applicationScope: ApplicationScope,
    private val settings: AlleyUserSettings,
) {

    private val database = applicationScope.async {
        val request = indexedDB.open("AlleyKeys", 1.0)
        request.onupgradeneeded = EventHandler {
            val database = request.transaction?.db ?: return@EventHandler
            if (!database.objectStoreNames.contains(ENCRYPTION_KEY_STORE)) {
                database.createObjectStore(ENCRYPTION_KEY_STORE)
            }
        }
        request.await()
    }

    fun submitClientSidePassword(password: String) = applicationScope.launch {
        val salt = settings.userSalt ?: return@launch

        val textEncoder = TextEncoder()
        val subtle = crypto.subtle
        val baseKey = subtle.importKey(
            format = KeyFormat.raw,
            keyData = textEncoder.encode(password),
            algorithm = "PBKDF2",
            extractable = false,
            keyUsages = listOf(KeyUsage.deriveBits).toJsArray(),
        )

        val derivedBits = subtle.deriveBits(
            algorithm = unsafeJso<Pbkdf2Params> {
                this.name = "PBKDF2"
                this.salt = Uint8Array.fromHex(salt)
                this.iterations = 600_000
                this.hash = AlgorithmIdentifier("SHA-512")
            },
            baseKey = baseKey,
            length = 64,
        )

        val verifierHash = Uint8Array(buffer = derivedBits, byteOffset = 0, length = 32).toHex()

        val encryptionKey = subtle.importKey(
            format = KeyFormat.raw,
            keyData = Uint8Array(buffer = derivedBits, byteOffset = 32, length = 32),
            algorithm = "AES-GCM",
            extractable = false,
            keyUsages = listOf(KeyUsage.encrypt, KeyUsage.decrypt).toJsArray(),
        )

        database.await()
            .transaction(ENCRYPTION_KEY_STORE, IDBTransactionMode.readwrite)
            .objectStore(ENCRYPTION_KEY_STORE)
            .put(key = ENCRYPTION_KEY, value = encryptionKey)
            .await()

        settings.userPasswordVerifierHash = verifierHash
    }

    suspend fun encryptor(): AlleyUserEncryptor {
        val encryptionKey = database.await()
            .transaction(ENCRYPTION_KEY_STORE, IDBTransactionMode.readonly)
            .objectStore(ENCRYPTION_KEY_STORE)
            .get(ENCRYPTION_KEY)
            .await()!!
            .unsafeCast<CryptoKey>()
        val encoder = TextEncoder()
        val decoder = TextDecoder()
        return object : AlleyUserEncryptor {
            override suspend fun encrypt(value: String): String {
                val iv = crypto.getRandomValues(Uint8Array(12))
                val encrypted = crypto.subtle.encrypt(
                    algorithm = unsafeJso<AesGcmParams> {
                        this.name = "AES-GCM"
                        this.iv = iv
                    },
                    key = encryptionKey,
                    data = encoder.encode(value),
                )

                val resultArray = Uint8Array<ArrayBuffer>(iv.byteLength + encrypted.byteLength)
                resultArray.set(array = iv, offset = 0)
                resultArray.set(array = Uint8Array(encrypted), offset = 12)
                return resultArray.toBase64()
            }

            override suspend fun decrypt(encrypted: String): String {
                val bytes = Uint8Array.fromBase64(encrypted)
                val iv = bytes.slice(0, 12)
                val encrypted = bytes.slice(12)
                val resultArray = crypto.subtle.decrypt(
                    unsafeJso<AesGcmParams> {
                        this.name = "AES-GCM"
                        this.iv = iv
                    },
                    encryptionKey,
                    encrypted,
                )
                return decoder.decode(resultArray)
            }
        }
    }

    suspend fun clear() {
        settings.userPasswordVerifierHash = null
        database.await()
            .transaction(ENCRYPTION_KEY_STORE, IDBTransactionMode.readwrite)
            .objectStore(ENCRYPTION_KEY_STORE)
            .clear()
            .await()
    }

    private suspend fun <T : JsAny?> IDBRequest<T>.await() =
        suspendCancellableCoroutine { continuation ->
            this.onsuccess = EventHandler { continuation.resume(result) }
            this.onerror = EventHandler { continuation.resumeWithError(error as JsErrorLike?) }
        }
}
