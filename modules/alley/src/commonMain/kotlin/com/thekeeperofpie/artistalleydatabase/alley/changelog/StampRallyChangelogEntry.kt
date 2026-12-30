package com.thekeeperofpie.artistalleydatabase.alley.changelog

import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.StampRallyEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.images.AlleyImageUtils
import com.thekeeperofpie.artistalleydatabase.alley.images.CatalogImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlinx.datetime.LocalDate
import kotlin.random.Random
import kotlin.uuid.Uuid

data class StampRallyChangelogEntry(
    val stampRallyId: Uuid,
    val date: LocalDate,
    val images: List<CatalogImage>,
    val rally: StampRallyEntry,
    val isBrandNew: Boolean,
    val seriesHighlighted: List<SeriesId>,
    val seriesRemaining: List<SeriesId>,
    val merchHighlighted: List<MerchId>,
    val merchRemaining: List<MerchId>,
)

fun com.thekeeperofpie.artistalleydatabase.alley.data.StampRallyChangelogEntry.toChangelogEntry(
    dataYear: DataYear,
    allRallies: Map<Uuid, StampRallyEntry>,
    allSeries: Map<String, GetSeriesTitles>,
    allMerch: Map<String, MerchEntry>,
    randomSeed: Int,
    seriesIdsToHighlight: Set<SeriesId> = emptySet(),
    merchIdsToHighlight: Set<MerchId> = emptySet(),
): StampRallyChangelogEntry? {
    val rally = allRallies[stampRallyId] ?: return null
    val random = Random(randomSeed)
    val [seriesHighlighted, seriesRemaining] = rally.series
        .map {
            val series = allSeries[it]!!
            SeriesId(Uuid.parse(series.uuid), series.id)
        }
        .shuffled(random)
        .partition { it in seriesIdsToHighlight }
    val [merchHighlighted, merchRemaining] = (rally.prizeMerch?.map {
        val merch = allMerch[it]!!
        MerchId(Uuid.parse(merch.uuid), merch.name)
    }.orEmpty() + rally.merch.map {
        val merch = allMerch[it]!!
        MerchId(Uuid.parse(merch.uuid), merch.name)
    }).shuffled(random)
        .partition { it in merchIdsToHighlight }
    return StampRallyChangelogEntry(
        stampRallyId = stampRallyId,
        date = LocalDate.parse(date),
        images = AlleyImageUtils.getRallyImages(dataYear, images.orEmpty()),
        rally = rally,
        isBrandNew = isBrandNew,
        seriesHighlighted = seriesHighlighted,
        seriesRemaining = seriesRemaining,
        merchHighlighted = merchHighlighted,
        merchRemaining = merchRemaining,
    )
}
