package com.thekeeperofpie.artistalleydatabase.alley.series

import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListLanguageOption
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlinx.serialization.Serializable

@Serializable
sealed interface SeriesInput {

    val uuidOrValue: String

    fun name(languageOption: AniListLanguageOption): String

    fun otherTitles(languageOption: AniListLanguageOption): List<String>

    fun toSerialized() = when (this) {
        is Custom -> SerializedSeries.Custom(value)
        is Series -> SerializedSeries.Series(info.seriesId)
    }

    @Serializable
    data class Series(val info: SeriesInfo) : SeriesInput {
        override val uuidOrValue: String
            get() = info.uuid.toString()

        override fun name(languageOption: AniListLanguageOption) = info.name(languageOption)

        override fun otherTitles(languageOption: AniListLanguageOption) =
            info.otherTitles(languageOption)
    }

    @Serializable
    data class Custom(val value: String) : SeriesInput {
        override val uuidOrValue: String
            get() = value

        override fun name(languageOption: AniListLanguageOption) = value

        override fun otherTitles(languageOption: AniListLanguageOption) = emptyList<String>()
    }
}

fun SerializedSeries.toInput(seriesById: Map<SeriesId, SeriesInfo>) = when (this) {
    is SerializedSeries.Custom -> SeriesInput.Custom(value)
    is SerializedSeries.Series -> seriesById[id]?.let(SeriesInput::Series)
        ?: SeriesInput.Custom(id.legacyId)
}
