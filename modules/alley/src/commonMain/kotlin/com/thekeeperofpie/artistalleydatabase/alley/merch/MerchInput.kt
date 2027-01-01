package com.thekeeperofpie.artistalleydatabase.alley.merch

import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import kotlinx.serialization.Serializable

@Serializable
sealed interface MerchInput {

    val uuidOrValue: String

    val name: String

    @Serializable
    data class Merch(val info: MerchInfo) : MerchInput {
        override val uuidOrValue: String
            get() = info.uuid.toString()

        override val name: String
            get() = info.name
    }

    @Serializable
    data class Custom(val value: String) : MerchInput {
        override val uuidOrValue: String
            get() = value

        override val name: String
            get() = value
    }
}

// TODO: Use separate storage mechanism for custom
fun ArtistDatabaseEntry.inferredMerchInputs(merchById: Map<MerchId, MerchInfo>): List<MerchInput> {
    val inferredMerch = merchInferredIds.mapNotNull { merchById[it] }.map(MerchInput::Merch)
    val inferredCustom = merchInferred.toMutableList().apply {
        removeAll { legacyId -> inferredMerch.any { merch -> merch.info.merchId.legacyId == legacyId } }
    }.map(MerchInput::Custom)
    return inferredMerch + inferredCustom
}

fun ArtistDatabaseEntry.confirmedMerchInputs(merchById: Map<MerchId, MerchInfo>): List<MerchInput> {
    val confirmedMerch = merchConfirmedIds.mapNotNull { merchById[it] }.map(MerchInput::Merch)
    val confirmedCustom = merchConfirmed.toMutableList().apply {
        removeAll { legacyId -> confirmedMerch.any { merch -> merch.info.merchId.legacyId == legacyId } }
    }.map(MerchInput::Custom)
    return confirmedMerch + confirmedCustom
}

fun StampRallyDatabaseEntry.prizeMerchInputs(merchById: Map<MerchId, MerchInfo>): List<MerchInput> {
    val merch = prizeMerchIds.mapNotNull { merchById[it] }.map(MerchInput::Merch)
    val custom = prizeMerch.toMutableList().apply {
        removeAll { legacyId -> merch.any { merch -> merch.info.merchId.legacyId == legacyId } }
    }.map(MerchInput::Custom)
    return merch + custom
}

fun StampRallyDatabaseEntry.merchInputs(merchById: Map<MerchId, MerchInfo>): List<MerchInput> {
    val merch = merchIds.mapNotNull { merchById[it] }.map(MerchInput::Merch)
    val custom = this.merch.toMutableList().apply {
        removeAll { legacyId -> merch.any { merch -> merch.info.merchId.legacyId == legacyId } }
    }.map(MerchInput::Custom)
    return merch + custom
}