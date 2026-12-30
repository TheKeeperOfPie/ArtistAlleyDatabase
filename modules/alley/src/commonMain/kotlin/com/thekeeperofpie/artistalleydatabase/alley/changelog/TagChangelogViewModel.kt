package com.thekeeperofpie.artistalleydatabase.alley.changelog

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesWithUserData
import com.thekeeperofpie.artistalleydatabase.alley.settings.ArtistAlleySettings
import com.thekeeperofpie.artistalleydatabase.alley.user.MerchUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.SeriesUserEntry
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_app_state.TransformViewModel
import com.thekeeperofpie.artistalleydatabase.utils_compose.getOrPut
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.random.Random
import kotlin.uuid.Uuid

@AssistedInject
class TagChangelogViewModel(
    artistEntryDao: ArtistEntryDao,
    seriesEntryDao: SeriesEntryDao,
    internal val merchCache: MerchCache,
    merchEntryDao: MerchEntryDao,
    stampRallyEntryDao: StampRallyEntryDao,
    dispatchers: CustomDispatchers,
    val seriesEntryCache: SeriesEntryCache,
    settings: ArtistAlleySettings,
    userEntryDao: UserEntryDao,
    @Assisted dataYear: DataYear,
    @Assisted private val seriesId: String? = null,
    @Assisted private val merchId: String? = null,
    @Assisted savedStateHandle: SavedStateHandle,
) : TransformViewModel(savedStateHandle) {

    var showOnlyConfirmedTags by savedStateHandle.saveable { mutableStateOf(settings.showOnlyConfirmedTags) }

    val series by transform {
        produceState<SeriesWithUserData?>(null, seriesId) {
            if (seriesId != null) {
                seriesEntryDao.getSeriesByIdWithUserData(seriesId).collectLatest { value = it }
            }
        }.value
    }

    val merch by transform {
        produceState<MerchWithUserData?>(null, merchId) {
            if (merchId != null) {
                merchEntryDao.getMerchById(merchId).collectLatest { value = it }
            }
        }.value
    }

    private val randomSeed =
        savedStateHandle.getOrPut("randomSeed") { Random.nextInt().absoluteValue }

    val changes by transform {
        val allSeries = seriesEntryCache.series
        val allMerch by merchCache.allMerch.collectAsState()
        val changelog by produceState(emptyList(), allSeries, allMerch) {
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
        }

        changelog.mapNotNull {
            val artists =
                it.second.filterIsInstance<ChangelogEntry.Artist>()
            val rallies = it.second.filterIsInstance<ChangelogEntry.StampRally>()
                .map { it.stampRally }
            val [addedArtists, updatedArtists] = artists.filterArtists(
                allSeries = allSeries,
                allMerch = allMerch,
                showOnlyConfirmedTags = showOnlyConfirmedTags,
            )
                .partition { it.artist.isBrandNew }
            val [addedRallies, updatedRallies] = rallies.filterRallies(allSeries, allMerch)
                .partition { it.isBrandNew }
            if (addedArtists.isEmpty() &&
                updatedArtists.isEmpty() &&
                addedRallies.isEmpty() &&
                updatedRallies.isEmpty()
            ) {
                return@mapNotNull null
            }
            TagChangelogScreen.DayChange(
                date = it.first,
                addedArtists = addedArtists
                    .map {
                        it.artist.toChangelogEntry(
                            dataYear,
                            randomSeed,
                            showOnlyConfirmedTags
                        )
                    }
                    .sortArtistsForChangelog(),
                updatedArtists = updatedArtists
                    .map {
                        it.artist.toChangelogEntry(
                            dataYear,
                            randomSeed,
                            showOnlyConfirmedTags
                        )
                    }
                    .sortArtistsForChangelog(),
                addedRallies = addedRallies.sortRalliesForChangelog(),
                updatedRallies = updatedRallies.sortRalliesForChangelog(),
            )
        }
    }

    private val seriesMutationUpdates = MutableSharedFlow<SeriesUserEntry>(5, 5)
    private val merchMutationUpdates = MutableSharedFlow<MerchUserEntry>(5, 5)

    init {
        viewModelScope.launch(dispatchers.io) {
            seriesMutationUpdates.collectLatest {
                userEntryDao.insertSeriesUserEntry(it)
            }
        }
        viewModelScope.launch(dispatchers.io) {
            merchMutationUpdates.collectLatest {
                userEntryDao.insertMerchUserEntry(it)
            }
        }
    }

    private fun List<ChangelogEntry.Artist>.filterArtists(
        allSeries: Map<String, GetSeriesTitles>,
        allMerch: Map<String, MerchEntry>,
        showOnlyConfirmedTags: Boolean,
    ): List<ChangelogEntry.Artist> {
        val targetSeriesId = allSeries[seriesId]?.let {
            SeriesId(Uuid.parse(it.uuid), it.id)
        }
        val targetMerchId = allMerch[seriesId]?.let {
            MerchId(Uuid.parse(it.uuid), it.name)
        }
        return when {
            seriesId != null -> filter {
                (it.artist.seriesConfirmed?.contains(targetSeriesId) == true) ||
                        (!showOnlyConfirmedTags && (it.artist.seriesInferred?.contains(
                            targetSeriesId
                        ) == true))
            }
            merchId != null -> filter {
                (it.artist.merchConfirmed?.contains(targetMerchId) == true) ||
                        (!showOnlyConfirmedTags && (it.artist.merchInferred?.contains(targetMerchId) == true))
            }
            else -> this
        }
    }

    private fun List<StampRallyChangelogEntry>.filterRallies(
        allSeries: Map<String, GetSeriesTitles>,
        allMerch: Map<String, MerchEntry>,
    ): List<StampRallyChangelogEntry> {
        val targetSeriesId = allSeries[seriesId]?.let {
            SeriesId(Uuid.parse(it.uuid), it.id)
        }
        val targetMerchId = allMerch[seriesId]?.let {
            MerchId(Uuid.parse(it.uuid), it.name)
        }
        return when {
            seriesId != null -> filter {
                it.rally.series.map {
                    val series = allSeries[it]!!
                    SeriesId(Uuid.parse(series.uuid), series.id)
                }.contains(targetSeriesId)
            }
            merchId != null -> filter {
                it.rally.merch.map {
                    val merch = allMerch[it]!!
                    MerchId(Uuid.parse(merch.uuid), merch.name)
                }.contains(targetMerchId)
            }
            else -> this
        }
    }

    fun onSeriesFavoriteToggle(data: SeriesWithUserData, favorite: Boolean) {
        seriesMutationUpdates.tryEmit(data.userEntry.copy(favorite = favorite))
    }

    fun onMerchFavoriteToggle(data: MerchWithUserData, favorite: Boolean) {
        merchMutationUpdates.tryEmit(data.userEntry.copy(favorite = favorite))
    }


    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(
            dataYear: DataYear,
            seriesId: String?,
            merchId: String?,
            savedStateHandle: SavedStateHandle,
        ): TagChangelogViewModel
    }
}
