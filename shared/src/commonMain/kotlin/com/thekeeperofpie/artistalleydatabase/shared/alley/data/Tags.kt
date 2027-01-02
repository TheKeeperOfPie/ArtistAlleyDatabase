package com.thekeeperofpie.artistalleydatabase.shared.alley.data

import kotlinx.serialization.Serializable

@Serializable
sealed interface SerializedSeries {
    @Serializable
    data class Series(val id: SeriesId) : SerializedSeries

    @Serializable
    data class Custom(val value: String) : SerializedSeries
}

@Serializable
sealed interface SerializedMerch {
    @Serializable
    data class Merch(val id: MerchId) : SerializedMerch

    @Serializable
    data class Custom(val value: String) : SerializedMerch
}