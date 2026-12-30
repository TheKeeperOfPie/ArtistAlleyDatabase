package com.thekeeperofpie.artistalleydatabase.alley.tags

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalInspectionMode
import artistalleydatabase.modules.alley.generated.resources.Res
import artistalleydatabase.modules.alley.generated.resources.alley_language_option_default
import artistalleydatabase.modules.alley.generated.resources.alley_language_option_english
import artistalleydatabase.modules.alley.generated.resources.alley_language_option_native
import artistalleydatabase.modules.alley.generated.resources.alley_language_option_romaji
import com.thekeeperofpie.artistalleydatabase.alley.models.AniListType
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesRowId
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.user.SeriesUserEntry
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListLanguageOption
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesSource
import org.jetbrains.compose.resources.StringResource
import kotlin.random.Random
import kotlin.uuid.Uuid

val AniListLanguageOption.textWithExplanation: StringResource
    get() = when (this) {
        AniListLanguageOption.DEFAULT -> Res.string.alley_language_option_default
        AniListLanguageOption.ENGLISH -> Res.string.alley_language_option_english
        AniListLanguageOption.NATIVE -> Res.string.alley_language_option_native
        AniListLanguageOption.ROMAJI -> Res.string.alley_language_option_romaji
    }

@Composable
fun previewSeriesWithUserData(id: String): SeriesWithUserData {
    if (!LocalInspectionMode.current) throw IllegalStateException("Must be in preview")
    val random = Random(id.hashCode())
    return SeriesWithUserData(
        series = SeriesInfo(
            rowid = SeriesRowId(0),
            id = id,
            uuid = Uuid.fromLongs(random.nextLong(), random.nextLong()),
            notes = null,
            aniListId = null,
            aniListType = AniListType.NONE,
            wikipediaId = null,
            tmdbId = null,
            tmdbType = null,
            steamId = null,
            steamImagePath = null,
            openLibraryId = null,
            source = SeriesSource.NONE,
            titlePreferred = id,
            titleEnglish = id,
            titleRomaji = id,
            titleNative = id,
            synonyms = emptyList(),
            link = null,
        ),
        userEntry = SeriesUserEntry(
            seriesId = id,
            favorite = false,
            generation = 0,
            updatedAt = null,
        ),
    )
}


internal object TagUtils {
    const val TAGS_TO_SHOW = 5
    fun combineForDisplay(
        inferred: List<String>,
        confirmed: List<String>,
        randomSeed: Int,
        showOnlyConfirmedTags: Boolean = false,
        highlight: Set<String>,
    ): Pair<List<String>, List<String>> {
        val random = Random(randomSeed)
        var tags = confirmed.shuffled(random)
        if (!showOnlyConfirmedTags && tags.size < TAGS_TO_SHOW) {
            tags = tags + inferred.shuffled(random)
        }
        return tags.partition { it in highlight }
    }
}
