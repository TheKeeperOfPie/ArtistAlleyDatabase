package com.thekeeperofpie.artistalleydatabase.alley.artist.search

import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId

data class ArtistSearchQuery(
    val query: String,
    val filterParams: ArtistSortFilterParams,
    val seriesByQuery: List<SeriesInfo>,
    val merchByQuery: List<MerchId>,
    val randomSeed: Int,
) {
    val seriesIdsByQuery by lazy(LazyThreadSafetyMode.NONE) {
        seriesByQuery.map { SeriesId(it.uuid, it.id) }.toSet()
    }
    val merchByQuerySet by lazy(LazyThreadSafetyMode.NONE) { merchByQuery.toSet() }
}
