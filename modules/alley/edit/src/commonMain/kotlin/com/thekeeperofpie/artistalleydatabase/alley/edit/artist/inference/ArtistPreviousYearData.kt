package com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId

data class ArtistPreviousYearData(
    val artistId: String,
    val name: Pair<DataYear, String>?,
    val summary: Pair<DataYear, String>?,
    val socialLinks: Pair<DataYear, List<String>>?,
    val storeLinks: Pair<DataYear, List<String>>?,
    val series: Pair<DataYear, List<SeriesId>>?,
    val merch: Pair<DataYear, List<MerchId>>?,
)
