package com.thekeeperofpie.artistalleydatabase.shared.alley.data

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

// TODO: Making these value classes doesn't work due to KotlinX Serialization error
@Serializable
data class SeriesId(val id: Uuid, val legacyId: String)

@Serializable
data class MerchId(val id: Uuid, val legacyId: String)