package com.thekeeperofpie.artistalleydatabase.alley.edit.artist

import androidx.compose.ui.util.fastForEachReversed
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistHistoryEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ListDiff
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries

data class ArtistHistoryEntryWithDiff(
    val entry: ArtistHistoryEntry,
    val socialLinksDiff: ListDiff<String>?,
    val storeLinksDiff: ListDiff<String>?,
    val portfolioLinksDiff: ListDiff<String>?,
    val catalogLinksDiff: ListDiff<String>?,
    val commissionsDiff: ListDiff<String>?,
    val seriesInferredDiff: ListDiff<SerializedSeries>?,
    val seriesConfirmedDiff: ListDiff<SerializedSeries>?,
    val merchInferredDiff: ListDiff<SerializedMerch>?,
    val merchConfirmedDiff: ListDiff<SerializedMerch>?,
) {
    companion object {
        fun calculateDiffs(entries: List<ArtistHistoryEntry>): List<ArtistHistoryEntryWithDiff> {
            val oldestEntry = entries.lastOrNull()
            var lastSocialLinks = oldestEntry?.socialLinks.orEmpty()
            var lastStoreLinks = oldestEntry?.storeLinks.orEmpty()
            var lastPortfolioLinks = oldestEntry?.portfolioLinks.orEmpty()
            var lastCatalogLinks = oldestEntry?.catalogLinks.orEmpty()
            var lastCommissions = oldestEntry?.commissions.orEmpty()
            var lastSeriesInferred = oldestEntry?.seriesInferred.orEmpty()
            var lastSeriesConfirmed = oldestEntry?.seriesConfirmed.orEmpty()
            var lastMerchInferred = oldestEntry?.merchInferred.orEmpty()
            var lastMerchConfirmed = oldestEntry?.merchConfirmed.orEmpty()
            val results = mutableListOf<ArtistHistoryEntryWithDiff>()
            entries.fastForEachReversed {
                val socialLinksDiff = ListDiff.diffList(lastSocialLinks, it.socialLinks)
                val storeLinksDiff = ListDiff.diffList(lastStoreLinks, it.storeLinks)
                val portfolioLinksDiff = ListDiff.diffList(lastPortfolioLinks, it.portfolioLinks)
                val catalogLinksDiff = ListDiff.diffList(lastCatalogLinks, it.catalogLinks)
                val commissionsDiff = ListDiff.diffList(lastCommissions, it.commissions)
                val seriesInferredDiff = ListDiff.diffSet(lastSeriesInferred, it.seriesInferred)
                val seriesConfirmedDiff = ListDiff.diffSet(lastSeriesConfirmed, it.seriesConfirmed)
                val merchInferredDiff = ListDiff.diffSet(lastMerchInferred, it.merchInferred)
                val merchConfirmedDiff = ListDiff.diffSet(lastMerchConfirmed, it.merchConfirmed)
                results += ArtistHistoryEntryWithDiff(
                    entry = it,
                    socialLinksDiff = socialLinksDiff,
                    storeLinksDiff = storeLinksDiff,
                    portfolioLinksDiff = portfolioLinksDiff,
                    catalogLinksDiff = catalogLinksDiff,
                    commissionsDiff = commissionsDiff,
                    seriesInferredDiff = seriesInferredDiff,
                    seriesConfirmedDiff = seriesConfirmedDiff,
                    merchInferredDiff = merchInferredDiff,
                    merchConfirmedDiff = merchConfirmedDiff,
                )

                lastSocialLinks = it.socialLinks ?: lastSocialLinks
                lastStoreLinks = it.storeLinks ?: lastStoreLinks
                lastPortfolioLinks = it.portfolioLinks ?: lastPortfolioLinks
                lastCatalogLinks = it.catalogLinks ?: lastCatalogLinks
                lastCommissions = it.commissions ?: lastCommissions
                lastSeriesInferred = it.seriesInferred ?: lastSeriesInferred
                lastSeriesConfirmed = it.seriesConfirmed ?: lastSeriesConfirmed
                lastMerchInferred = it.merchInferred ?: lastMerchInferred
                lastMerchConfirmed = it.merchConfirmed ?: lastMerchConfirmed
            }

            // Reverse again re-order reverse chronologically
            return results.reversed()
        }
    }
}
