package com.thekeeperofpie.artistalleydatabase.alley.user

// TODO: Not a good mechanism, but avoids circular dependency between :alley:sync and :alley:user
interface AlleyUserDatabaseMetadataProvider {
    suspend fun hasEncryptedValues(): Boolean
}
