package com.thekeeperofpie.artistalleydatabase.alley.models.network

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.UserDataSyncPayload
import kotlinx.serialization.Serializable

@Serializable
sealed interface BackendUserRequest {

    // Split out because KotlinX Serialization doesn't support <*> star type parameters
    interface WithResponse<Response>

    @Serializable
    data class Sync(
        val syncPayload: UserDataSyncPayload,
    ) : BackendUserRequest, WithResponse<Sync.Response> {

        @Serializable
        sealed interface Response {

            val userSalt: String

            @Serializable
            data class BadPassword(override val userSalt: String) : Response

            @Serializable
            data class Conflict(
                override val userSalt: String,
                val payload: UserDataSyncPayload,
            ) : Response

            @Serializable
            data class Success(
                override val userSalt: String,
                val payload: UserDataSyncPayload,
            ) : Response

        }
    }
}
