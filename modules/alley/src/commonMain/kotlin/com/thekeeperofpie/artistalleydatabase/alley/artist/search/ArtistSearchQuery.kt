package com.thekeeperofpie.artistalleydatabase.alley.artist.search

import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo

data class ArtistSearchQuery(
    val query: String,
    val filterParams: ArtistSortFilterParams,
    val seriesByQuery: List<SeriesInfo>,
    val merchByQuery: List<String>,
    val randomSeed: Int,
) {
    val seriesIdsByQuery by lazy(LazyThreadSafetyMode.NONE) { seriesByQuery.map { it.id }.toSet() }
    val merchByQuerySet by lazy(LazyThreadSafetyMode.NONE) { merchByQuery.toSet() }
}
