package com.thekeeperofpie.artistalleydatabase.alley.changelog

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.data.StampRallyEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_compose.getOrPut
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlin.math.absoluteValue
import kotlin.random.Random
import kotlin.uuid.Uuid

@AssistedInject
class StampRallyChangelogViewModel(
    stampRallyEntryDao: StampRallyEntryDao,
    dispatchers: CustomDispatchers,
    val seriesEntryCache: SeriesEntryCache,
    internal val merchCache: MerchCache,
    userEntryDao: UserEntryDao,
    @Assisted dataYear: DataYear,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val randomSeed =
        savedStateHandle.getOrPut("randomSeed") { Random.nextInt().absoluteValue }

    private data class Inputs(
        val tagFavorites: UserEntryDao.TagFavorites,
        val allRallies: Map<Uuid, StampRallyEntry>,
        val allSeries: Map<String, GetSeriesTitles>,
        val allMerch: Map<String, MerchEntry>,
    )

    internal val changes = combine(
        userEntryDao.getTagFavorites(),
        flowFromSuspend { stampRallyEntryDao.getAllEntriesForChangelog(dataYear) },

        snapshotFlow { seriesEntryCache.series },
        merchCache.allMerch,
        ::Inputs
    )
        .mapLatest { [tagFavorites, allRallies, allSeries, allMerch] ->
            stampRallyEntryDao.getChangelog(dataYear)
                .mapNotNull {
                    it.toChangelogEntry(
                        dataYear = dataYear,
                        allRallies = allRallies,
                        allSeries = allSeries,
                        allMerch = allMerch,
                        randomSeed = randomSeed,
                        seriesIdsToHighlight = tagFavorites.seriesIds,
                        merchIdsToHighlight = tagFavorites.merchIds,
                    )
                }
        }
        .mapLatest {
            it.groupBy { it.date }
                .toList()
                .sortedByDescending { it.first }
                .map {
                    val (added, updated) = it.second.partition { it.isBrandNew }
                    StampRallyChangelogScreen.DayChange(
                        date = it.first,
                        added = added.sortRalliesForChangelog(),
                        updated = updated.sortRalliesForChangelog(),
                    )
                }
        }
        .flowOn(dispatchers.io)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(
            dataYear: DataYear,
            savedStateHandle: SavedStateHandle,
        ): StampRallyChangelogViewModel
    }
}
