package com.thekeeperofpie.artistalleydatabase.alley.merch

import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import kotlinx.serialization.Serializable

@Serializable
sealed interface MerchInput {

    val uuidOrValue: String

    val name: String

    fun toSerialized() = when (this) {
        is Custom -> SerializedMerch.Custom(value)
        is Merch -> SerializedMerch.Merch(info.merchId)
    }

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

fun SerializedMerch.toInput(merchById: Map<MerchId, MerchInfo>) = when (this) {
    is SerializedMerch.Custom -> MerchInput.Custom(value)
    is SerializedMerch.Merch -> merchById[id]?.let(MerchInput::Merch)
        ?: MerchInput.Custom(id.legacyId)
}
