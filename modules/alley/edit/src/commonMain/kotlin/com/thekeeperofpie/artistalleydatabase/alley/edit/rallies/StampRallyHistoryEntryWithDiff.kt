package com.thekeeperofpie.artistalleydatabase.alley.edit.rallies

import androidx.compose.ui.util.fastForEachReversed
import com.thekeeperofpie.artistalleydatabase.alley.models.ListDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyHistoryEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries

data class StampRallyHistoryEntryWithDiff(
    val entry: StampRallyHistoryEntry,
    val tablesDiff: ListDiff<String>?,
    val linksDiff: ListDiff<String>?,
    val prizeMerchDiff: ListDiff<SerializedMerch>?,
    val seriesDiff: ListDiff<SerializedSeries>?,
    val merchDiff: ListDiff<SerializedMerch>?,
) {
    companion object {
        fun calculateDiffs(entries: List<StampRallyHistoryEntry>): List<StampRallyHistoryEntryWithDiff> {
            val oldestEntry = entries.lastOrNull()
            var lastTables = oldestEntry?.tables.orEmpty()
            var lastLinks = oldestEntry?.links.orEmpty()
            var lastPrizeMerch = oldestEntry?.prizeMerch.orEmpty()
            var lastSeries = oldestEntry?.series.orEmpty()
            var lastMerch = oldestEntry?.merch.orEmpty()
            val results = mutableListOf<StampRallyHistoryEntryWithDiff>()
            entries.fastForEachReversed {
                val tablesDiff = ListDiff.diffList(lastTables, it.tables)
                val linksDiff = ListDiff.diffList(lastLinks, it.links)
                val prizeMerchDiff = ListDiff.diffSet(lastPrizeMerch, it.prizeMerch)
                val seriesDiff = ListDiff.diffSet(lastSeries, it.series)
                val merchDiff = ListDiff.diffSet(lastMerch, it.merch)
                results += StampRallyHistoryEntryWithDiff(
                    entry = it,
                    tablesDiff = tablesDiff,
                    linksDiff = linksDiff,
                    prizeMerchDiff = prizeMerchDiff,
                    seriesDiff = seriesDiff,
                    merchDiff = merchDiff,
                )

                lastTables = it.tables ?: lastTables
                lastLinks = it.links ?: lastLinks
                lastPrizeMerch = it.prizeMerch ?: lastPrizeMerch
                lastSeries = it.series ?: lastSeries
                lastMerch = it.merch ?: lastMerch
            }

            // Reverse again re-order reverse chronologically
            return results.reversed()
        }
    }
}
