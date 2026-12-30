package com.thekeeperofpie.artistalleydatabase.alley.artist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.tags.TagUtils
import com.thekeeperofpie.artistalleydatabase.entry.EntryId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlin.uuid.Uuid

class ArtistEntryGridModel(
    val data: ArtistWithUserData,
    val seriesHighlighted: List<SeriesId>,
    val seriesRemaining: List<SeriesId>,
    val merchHighlighted: List<MerchId>,
    val merchRemaining: List<MerchId>,
) {

    val artist get() = data.artist
    val userEntry get() = data.userEntry

    val id = EntryId("artist_entry", artist.id)

    var favorite by mutableStateOf(userEntry.favorite)
    var ignored by mutableStateOf(userEntry.ignored)

    val booth get() = artist.booth
    val title get() = artist.name

    companion object {

        fun buildFromEntry(
            randomSeed: Int,
            showOnlyConfirmedTags: Boolean,
            entry: ArtistWithUserData,
            allSeries: Map<String, GetSeriesTitles>,
            allMerch: Map<String, MerchEntry>,
            seriesIdsToHighlight: Set<SeriesId> = emptySet(),
            merchIdsToHighlight: Set<MerchId> = emptySet(),
        ): ArtistEntryGridModel {
            val artist = entry.artist
            val [merchHighlighted, merchRemaining] = TagUtils.combineForDisplay(
                inferred = artist.merchInferred.map {
                    val merch = allMerch[it]!!
                    MerchId(Uuid.parse(merch.uuid), merch.name)
                },
                confirmed = artist.merchConfirmed.map {
                    val merch = allMerch[it]!!
                    MerchId(Uuid.parse(merch.uuid), merch.name)
                },
                randomSeed = randomSeed,
                showOnlyConfirmedTags = showOnlyConfirmedTags,
                highlight = merchIdsToHighlight,
            )

            val [seriesHighlighted, seriesRemaining] = TagUtils.combineForDisplay(
                inferred = artist.seriesInferred.map {
                    val series = allSeries[it]!!
                    SeriesId(Uuid.parse(series.uuid), series.id)
                },
                confirmed = artist.seriesConfirmed.map {
                    val series = allSeries[it]!!
                    SeriesId(Uuid.parse(series.uuid), series.id)
                },
                randomSeed = randomSeed,
                showOnlyConfirmedTags = showOnlyConfirmedTags,
                highlight = seriesIdsToHighlight,
            )

            return ArtistEntryGridModel(
                data = ArtistWithUserData(artist, entry.userEntry),
                seriesHighlighted = seriesHighlighted,
                seriesRemaining = seriesRemaining,
                merchHighlighted = merchHighlighted,
                merchRemaining = merchRemaining,
            )
        }
    }
}
