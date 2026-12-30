package com.thekeeperofpie.artistalleydatabase.alley.changelog.favorites

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.SavedStateHandle
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.changelog.ChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.changelog.StampRallyChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.changelog.sortArtistsForChangelog
import com.thekeeperofpie.artistalleydatabase.alley.changelog.sortRalliesForChangelog
import com.thekeeperofpie.artistalleydatabase.alley.changelog.toChangelogEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_app_state.AutomaticTransformScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.datetime.LocalDate

class FavoritesChangelogUseCase<Input>(
    artistEntryDao: ArtistEntryDao,
    stampRallyEntryDao: StampRallyEntryDao,
    merchCache: MerchCache,
    seriesEntryCache: SeriesEntryCache,
    @Assisted scope: CoroutineScope,
    @Assisted savedStateHandle: SavedStateHandle,
    @Assisted randomSeed: Int,
    @Assisted dataYear: DataYear,
    @Assisted input: () -> Input,
    @Assisted private val filterArtist: ChangelogEntry.Artist.(Input) -> Boolean,
    @Assisted private val filterRally: StampRallyChangelogEntry.(
        allSeries: Map<String, GetSeriesTitles>,
        allMerch: Map<String, MerchEntry>,
        Input,
    ) -> Boolean,
) {
    private val transformScope =
        AutomaticTransformScope(scope, savedStateHandle, "FavoritesChangelogUseCase")

    private val changelog by transformScope.transform {
        val allSeries = seriesEntryCache.series
        val allMerch by merchCache.allMerch.collectAsState()
        produceState(emptyList(), dataYear, randomSeed, allSeries, allMerch) {
            val artists = artistEntryDao.getChangelog(dataYear, false)
                .map(ChangelogEntry::Artist)
            val allRallies = stampRallyEntryDao.getAllEntriesForChangelog(dataYear)
            val stampRallies = stampRallyEntryDao.getChangelog(dataYear)
                .mapNotNull {
                    it.toChangelogEntry(
                        dataYear = dataYear,
                        allRallies = allRallies,
                        allSeries = allSeries,
                        allMerch = allMerch,
                        randomSeed = randomSeed,
                    )
                }
                .map(ChangelogEntry::StampRally)
            value = (artists + stampRallies)
                .groupBy { it.date }
                .toList()
                .sortedByDescending { it.first }
        }.value
    }

    internal val changes by transformScope.transform {
        val changelog = changelog
        val input = input()
        val allSeries = seriesEntryCache.series
        val allMerch by merchCache.allMerch.collectAsState()
        val changes = changelog.mapNotNull {
            val artists = it.second.filterIsInstance<ChangelogEntry.Artist>()
            val rallies = it.second.filterIsInstance<ChangelogEntry.StampRally>()
                .map { it.stampRally }
            val [addedArtists, updatedArtists] =
                artists.filterArtists(input)
                    .partition { it.artist.isBrandNew }
            val [addedRallies, updatedRallies] = rallies.filterRallies(allSeries, allMerch, input)
                .partition { it.isBrandNew }
            if (addedArtists.isEmpty() &&
                updatedArtists.isEmpty() &&
                addedRallies.isEmpty() &&
                updatedRallies.isEmpty()
            ) {
                return@mapNotNull null
            }
            Change(
                date = it.first,
                addedArtists = addedArtists.sortArtistsForChangelog(),
                updatedArtists = updatedArtists.sortArtistsForChangelog(),
                addedRallies = addedRallies.sortRalliesForChangelog(),
                updatedRallies = updatedRallies.sortRalliesForChangelog(),
            )
        }
        Changes(
            changes = changes,
            input = input,
        )
    }

    private fun List<ChangelogEntry.Artist>.filterArtists(input: Input) =
        filter { it.filterArtist(input) }

    private fun List<StampRallyChangelogEntry>.filterRallies(
        allSeries: Map<String, GetSeriesTitles>,
        allMerch: Map<String, MerchEntry>,
        input: Input,
    ) = filter { it.filterRally(allSeries, allMerch, input) }

    data class Changes<Input>(
        val changes: List<Change>,
        val input: Input,
    )

    data class Change(
        val date: LocalDate,
        val addedArtists: List<ChangelogEntry.Artist>,
        val updatedArtists: List<ChangelogEntry.Artist>,
        val addedRallies: List<StampRallyChangelogEntry>,
        val updatedRallies: List<StampRallyChangelogEntry>,
    )

    data class TagFavorites(
        val seriesIds: Set<SeriesId>,
        val merchIds: Set<MerchId>,
    )


    @Inject
    class Factory(
        private val artistEntryDao: ArtistEntryDao,
        private val stampRallyEntryDao: StampRallyEntryDao,
        private val merchCache: MerchCache,
        private val seriesEntryCache: SeriesEntryCache,
    ) {
        fun <Input> create(
            @Assisted scope: CoroutineScope,
            @Assisted savedStateHandle: SavedStateHandle,
            @Assisted dataYear: DataYear,
            @Assisted randomSeed: Int,
            @Assisted input: () -> Input,
            @Assisted filterArtist: ChangelogEntry.Artist.(Input) -> Boolean,
            @Assisted filterRally: StampRallyChangelogEntry.(
                allSeries: Map<String, GetSeriesTitles>,
                allMerch: Map<String, MerchEntry>,
                Input,
            ) -> Boolean,
        ) = FavoritesChangelogUseCase(
            artistEntryDao = artistEntryDao,
            stampRallyEntryDao = stampRallyEntryDao,
            merchCache = merchCache,
            seriesEntryCache = seriesEntryCache,
            scope = scope,
            savedStateHandle = savedStateHandle,
            dataYear = dataYear,
            randomSeed = randomSeed,
            input = input,
            filterArtist = filterArtist,
            filterRally = filterRally,
        )
    }
}
