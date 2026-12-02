package com.thekeeperofpie.artistalleydatabase.alley.models

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.algorithms.EC
import dev.whyoleg.cryptography.algorithms.ECDSA
import dev.whyoleg.cryptography.algorithms.HMAC
import dev.whyoleg.cryptography.algorithms.RSA
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.algorithms.SHA384
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encode
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.io.bytestring.hexToByteString
import kotlinx.io.bytestring.toHexString
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.uuid.Uuid

object AlleyCryptography {

    const val ACCESS_KEY_PARAM = "accessKey"
    const val ACCESS_KEY_ENCRYPTED_PARAM = "accessKeyEncrypted"
    const val ENCRYPTION_KEY = "encryptionKey"
    const val SIGNATURE_HEADER_KEY = "X-CustomSignature"

    val FAKE_ARTIST_ID = Uuid.parse("11111111-1111-1111-1111-111111111111")
    val FAKE_RALLY_ID = Uuid.parse("22222222-2222-2222-2222-222222222222")

    suspend fun generate(): AlleyCryptographyKeys {
        val ecdsa = CryptographyProvider.Default.get(ECDSA)
        val keyPair = ecdsa.keyPairGenerator(EC.Curve.P384).generateKey()
        val publicKey = keyPair.publicKey
            .encodeToByteString(EC.PublicKey.Format.DER)
            .toHexString()

        val privateKey = keyPair.privateKey
            .encodeToByteString(EC.PrivateKey.Format.DER)
            .toHexString()

        return AlleyCryptographyKeys(publicKey, privateKey)
    }

    suspend inline fun <reified T> signRequest(
        privateKey: String,
        payload: T,
    ): String {
        val ecdsa = CryptographyProvider.Default.get(ECDSA)
        val privateKey = ecdsa.privateKeyDecoder(EC.Curve.P384)
            .decodeFromByteString(EC.PrivateKey.Format.DER, privateKey.hexToByteString())
        return privateKey.signatureGenerator(SHA384, ECDSA.SignatureFormat.RAW)
            .generateSignature(Json.encodeToString<T>(payload).encodeToByteString())
            .toHexString()
    }

    suspend fun convertRawPublicKey(rawBytes: ByteArray) =
        CryptographyProvider.Default.get(ECDSA)
            .publicKeyDecoder(EC.Curve.P384)
            .decodeFromByteArray(EC.PublicKey.Format.RAW, rawBytes)
            .encodeToByteString(EC.PublicKey.Format.DER)
            .toHexString()

    suspend inline fun <reified T> verifySignature(
        publicKey: String,
        signature: String,
        payload: T,
    ): Boolean {
        val ecdsa = CryptographyProvider.Default.get(ECDSA)
        val publicKey = ecdsa.publicKeyDecoder(EC.Curve.P384)
            .decodeFromByteString(EC.PublicKey.Format.DER, publicKey.hexToByteString())
        return publicKey.signatureVerifier(SHA384, ECDSA.SignatureFormat.RAW)
            .tryVerifySignature(
                data = Json.encodeToString<T>(payload).encodeToByteString(),
                signature = signature.hexToByteString(),
            )
    }

    suspend fun generateOneTimeEncryptionKeys(): AlleyCryptographyKeys {
        val rsaOaep = CryptographyProvider.Default.get(RSA.OAEP)
        val keys = rsaOaep.keyPairGenerator(digest = SHA384).generateKey()
        return AlleyCryptographyKeys(
            publicKey = keys.publicKey.encodeToByteString(RSA.PublicKey.Format.DER)
                .toHexString(),
            privateKey = keys.privateKey.encodeToByteString(RSA.PrivateKey.Format.DER)
                .toHexString(),
        )
    }

    suspend fun oneTimeEncrypt(publicKey: String, payload: String): String =
        CryptographyProvider.Default.get(RSA.OAEP)
            .publicKeyDecoder(SHA384)
            .decodeFromByteString(
                format = RSA.PublicKey.Format.DER,
                byteString = publicKey.hexToByteString(),
            )
            .encryptor()
            .encrypt(payload.encodeToByteString())
            .toHexString()

    suspend fun oneTimeDecrypt(privateKey: String, payload: String): String =
        CryptographyProvider.Default.get(RSA.OAEP)
            .privateKeyDecoder(SHA384)
            .decodeFromByteString(
                format = RSA.PrivateKey.Format.DER,
                byteString = privateKey.hexToByteString(),
            )
            .decryptor()
            // TODO: Figure out why this is quoted
            .decrypt(payload.removeSurrounding("\"").hexToByteString())
            .decodeToString()

    suspend fun generateSymmetricEncryptionKey(): String =
        CryptographyProvider.Default.get(AES.GCM)
            .keyGenerator()
            .generateKey()
            .encodeToByteString(AES.Key.Format.RAW)
            .toHexString()

    suspend fun symmetricEncrypt(key: String, payload: String): String =
        CryptographyProvider.Default.get(AES.GCM).keyDecoder()
            .decodeFromByteString(AES.Key.Format.RAW, key.hexToByteString())
            .cipher()
            .encrypt(payload.encodeToByteString())
            .toHexString()

    suspend fun symmetricDecrypt(key: String, payload: String): String =
        CryptographyProvider.Default.get(AES.GCM)
            .keyDecoder()
            .decodeFromByteString(AES.Key.Format.RAW, key.hexToByteString())
            .cipher()
            .decrypt(payload.hexToByteString())
            .decodeToString()

    suspend fun hashUserId(pepper: String, userId: String): String {
        val hmac = CryptographyProvider.Default.get(HMAC)
        // TODO: Finalize algorithm
        val key = hmac.keyDecoder(SHA256)
            .decodeFromByteString(HMAC.Key.Format.RAW, pepper.hexToByteString())
        return key.signatureGenerator()
            .generateSignature(userId.encodeToByteString())
            .let(Base64::encode)
    }
}
