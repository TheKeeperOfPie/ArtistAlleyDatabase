package com.thekeeperofpie.artistalleydatabase.alley.user

interface AlleyUserEncryptor {
    suspend fun encrypt(value: String): String
    suspend fun decrypt(encrypted: String): String
}
