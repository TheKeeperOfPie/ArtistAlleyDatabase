package com.thekeeperofpie.artistalleydatabase.alley.series

import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListLanguageOption
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlinx.serialization.Serializable

@Serializable
sealed interface SeriesInput {

    val uuidOrValue: String

    fun name(languageOption: AniListLanguageOption): String

    fun otherTitles(languageOption: AniListLanguageOption): List<String>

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

// TODO: Use separate storage mechanism for custom
fun ArtistDatabaseEntry.inferredSeriesInputs(seriesById: Map<SeriesId, SeriesInfo>): List<SeriesInput> {
    val inferredSeries = seriesInferredIds.mapNotNull { seriesById[it] }.map(SeriesInput::Series)
    val inferredCustom = seriesInferred.toMutableList().apply {
        removeAll { legacyId -> inferredSeries.any { series -> series.info.seriesId.legacyId == legacyId } }
    }.map(SeriesInput::Custom)
    return inferredSeries + inferredCustom
}

fun ArtistDatabaseEntry.confirmedSeriesInputs(seriesById: Map<SeriesId, SeriesInfo>): List<SeriesInput> {
    val confirmedSeries = seriesConfirmedIds.mapNotNull { seriesById[it] }.map(SeriesInput::Series)
    val confirmedCustom = seriesConfirmed.toMutableList().apply {
        removeAll { legacyId -> confirmedSeries.any { series -> series.info.seriesId.legacyId == legacyId } }
    }.map(SeriesInput::Custom)
    return confirmedSeries + confirmedCustom
}

fun StampRallyDatabaseEntry.seriesInputs(seriesById: Map<SeriesId, SeriesInfo>): List<SeriesInput> {
    val series = seriesIds.mapNotNull { seriesById[it] }.map(SeriesInput::Series)
    val custom = this.series.toMutableList().apply {
        removeAll { legacyId -> series.any { series -> series.info.seriesId.legacyId == legacyId } }
    }.map(SeriesInput::Custom)
    return series + custom
}