package com.thekeeperofpie.artistalleydatabase.alley.edit.rallies

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import com.github.terrakok.fuzzykot.MicroFuzz
import com.thekeeperofpie.artistalleydatabase.alley.edit.tags.EditTagAutocomplete
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.Fixed
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.milliseconds

@AssistedInject
class StampRallyListViewModel(
    seriesEntryCache: SeriesEntryCache,
    private val stampRallyCache: StampRallyCache,
    val tagAutocomplete: EditTagAutocomplete,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val query by savedStateHandle.saveable(saver = TextFieldState.Saver.Fixed) { TextFieldState() }
    private val dataYear = savedStateHandle.getMutableStateFlow("dataYear", DataYear.LATEST)
    private val sortBy = savedStateHandle.getMutableStateFlow("sortBy", StampRallyListSortBy.HOST)
    private val stampRallyEntries = dataYear.flatMapLatest(stampRallyCache::stampRallies)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val debouncedQuery = snapshotFlow { query.text.toString() }
        .debounce(500.milliseconds)

    private val entries = combine(
        stampRallyEntries,
        debouncedQuery,
        snapshotFlow { seriesEntryCache.seriesById },
        ::Triple
    )
        .mapLatest { [entries, query, allSeries] ->
            if (query.isBlank()) {
                return@mapLatest entries
            }

            entries.filter {
                (MicroFuzz.ratio(query, it.id) > 10) ||
                        (MicroFuzz.ratio(query, it.hostTable) > 10) ||
                        (MicroFuzz.ratio(query, it.fandom) > 10) ||
                        it.tables.any { MicroFuzz.ratio(query, it) > 10 } ||
                        it.series.any {
                            val seriesId = (it as? SerializedSeries.Series)?.id ?: return@any false
                            val info = allSeries[seriesId] ?: return@any false
                            MicroFuzz.ratio(query, info.titleRomaji) > 10 ||
                                    MicroFuzz.ratio(query, info.titleEnglish) > 10 ||
                                    MicroFuzz.ratio(query, info.titleNative) > 10
                        }
            }
        }
        .flatMapLatest { artists ->
            sortBy.mapLatest {
                when (it) {
                    StampRallyListSortBy.HOST -> artists.sortedBy { it.hostTable }
                    StampRallyListSortBy.FANDOM -> artists.sortedWith(
                        compareBy(String.CASE_INSENSITIVE_ORDER) { it.fandom.orEmpty() }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    internal val state = StampRallyListScreen.State(
        query = query,
        dataYear = dataYear,
        sortBy = sortBy,
        entries = entries,
    )

    fun refresh() = stampRallyCache.refresh()

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(savedStateHandle: SavedStateHandle): StampRallyListViewModel
    }
}
