package com.thekeeperofpie.artistalleydatabase.alley.favorite

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination.Export
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination.FavoriteArtistsChangelog
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination.FavoriteMerchChangelog
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination.FavoriteRalliesChangelog
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination.FavoriteSeriesChangelog
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination.Merch
import com.thekeeperofpie.artistalleydatabase.alley.AlleyDestination.Series
import com.thekeeperofpie.artistalleydatabase.alley.PlatformSpecificConfig
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryGridModel
import com.thekeeperofpie.artistalleydatabase.alley.artist.search.ArtistSearchQuery
import com.thekeeperofpie.artistalleydatabase.alley.artist.search.ArtistSearchScreenEventHandler
import com.thekeeperofpie.artistalleydatabase.alley.artist.search.ArtistSortFilterController
import com.thekeeperofpie.artistalleydatabase.alley.artist.search.ArtistSortFilterParams
import com.thekeeperofpie.artistalleydatabase.alley.data.MerchEntry
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.favorite.FavoritesScreen.State
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.navigation.AlleyNavigator
import com.thekeeperofpie.artistalleydatabase.alley.rallies.StampRallyEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.rallies.search.StampRallyFilterParams
import com.thekeeperofpie.artistalleydatabase.alley.rallies.search.StampRallySearchQuery
import com.thekeeperofpie.artistalleydatabase.alley.rallies.search.StampRallySearchScreenEventHandler
import com.thekeeperofpie.artistalleydatabase.alley.rallies.search.StampRallySortFilterController
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesSortFilterController
import com.thekeeperofpie.artistalleydatabase.alley.settings.ArtistAlleySettings
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyAuthUseCase
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.MerchUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.SeriesUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.user.StampRallyUserEntry
import com.thekeeperofpie.artistalleydatabase.alley.utils.AlleyUtils
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListLanguageOption
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.utils.buildconfig.BuildConfig
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_app_state.TransformViewModel
import com.thekeeperofpie.artistalleydatabase.utils_compose.getOrPut
import com.thekeeperofpie.artistalleydatabase.utils_compose.paging.enforceUniqueIds
import com.thekeeperofpie.artistalleydatabase.utils_compose.paging.mapOnIO
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.Fixed
import com.thekeeperofpie.artistalleydatabase.utils_compose.stateInForCompose
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.random.Random
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
@AssistedInject
class FavoritesViewModel(
    artistEntryDao: ArtistEntryDao,
    private val buildConfig: BuildConfig,
    stampRallyEntryDao: StampRallyEntryDao,
    internal val merchCache: MerchCache,
    merchEntryDao: MerchEntryDao,
    val seriesEntryCache: SeriesEntryCache,
    seriesEntryDao: SeriesEntryDao,
    userEntryDao: UserEntryDao,
    internal val settings: ArtistAlleySettings,
    dispatchers: CustomDispatchers,
    artistSortFilterControllerFactory: ArtistSortFilterController.Factory,
    stampRallySortFilterControllerFactory: StampRallySortFilterController.Factory,
    private val navigator: AlleyNavigator,
    authUseCaseFactory: AlleyAuthUseCase.Factory,
    @Assisted savedStateHandle: SavedStateHandle,
) : TransformViewModel(savedStateHandle) {

    private var year
        get() = settings.dataYear
        set(value) {
            settings.dataYear = value
        }

    private val artistSortFilterController = artistSortFilterControllerFactory.create(
        scope = viewModelScope,
        savedStateHandle = savedStateHandle,
        dataYear = ::year,
        lockedMerchId = null,
        lockedSeries = { null },
    )

    private val stampRallySortFilterController = stampRallySortFilterControllerFactory.create(
        scope = viewModelScope,
        lockedSeries = { null },
        dataYear = ::year,
        savedStateHandle = savedStateHandle,
    )

    private var tab by savedStateHandle.saveable { mutableStateOf(FavoritesScreen.EntryTab.ARTISTS) }
    private val query by savedStateHandle.saveable(saver = TextFieldState.Saver.Fixed) { TextFieldState() }
    private val randomSeed =
        savedStateHandle.getOrPut("randomSeed") { Random.nextInt().absoluteValue }

    private val inputs by derivedStateOf {
        Triple(query.text.toString(), year, artistSortFilterController.filterParams)
    }

    private val artistsUnfilteredCount by transform {
        val year = year
        val query = query.text.toString()
        produceState(0, year, query) {
            artistEntryDao.searchCount(
                year = year,
                searchQuery = ArtistSearchQuery(
                    query = query,
                    filterParams = ArtistSortFilterParams.unfiltered(),
                    seriesByQuery = emptyList(),
                    merchByQuery = emptyList(),
                    randomSeed = randomSeed,
                ),
                onlyFavorites = true,
            ).collectLatest { value = it }
        }.value
    }

    private val seriesByQuery = snapshotFlow { inputs }
        .mapLatest { [query, dataYear, filterParams] ->
            seriesEntryDao.searchSeriesForAutocomplete(
                query = query,
                dataYear = dataYear,
                showOnlyConfirmedTags = filterParams.showOnlyConfirmedTags,
            )
        }
        .stateInForCompose(emptyList())

    private val merchByQuery = snapshotFlow { inputs }
        .mapLatest { [query, dataYear] ->
            merchEntryDao.searchMerchForAutocomplete(
                query = query,
                dataYear = dataYear,
            ).map { MerchId(Uuid.parse(it.uuid), it.name) }
        }
        .stateInForCompose(emptyList())

    private data class Inputs(
        val inputs: Triple<String, DataYear, ArtistSortFilterParams>,
        val seriesByQuery: List<SeriesInfo>,
        val merchByQuery: List<MerchId>,
        val allSeries: Map<String, GetSeriesTitles>,
        val allMerch: Map<String, MerchEntry>,
    )

    private val artistEntries =
        combine(
            snapshotFlow { inputs },
            seriesByQuery,
            merchByQuery,
            snapshotFlow { seriesEntryCache.series },
            merchCache.allMerch,
            ::Inputs
        )
            .flatMapLatest { (inputs, seriesByQuery, merchByQuery, allSeries, allMerch) ->
                val [query, year, filterParams] = inputs
                val searchQuery = ArtistSearchQuery(
                    query = query,
                    filterParams = filterParams,
                    seriesByQuery = seriesByQuery,
                    merchByQuery = merchByQuery,
                    randomSeed = randomSeed,
                )
                Pager(PagingConfig(pageSize = PlatformSpecificConfig.defaultPageSize)) {
                    artistEntryDao.searchPagingSource(
                        year = year,
                        searchQuery = searchQuery,
                        onlyFavorites = true,
                    )
                }.flow
                    .map {
                        it.mapOnIO {
                            ArtistEntryGridModel.buildFromEntry(
                                randomSeed = randomSeed,
                                showOnlyConfirmedTags = filterParams.showOnlyConfirmedTags,
                                entry = it,
                                allSeries = allSeries,
                                allMerch = allMerch,
                                seriesIdsToHighlight = searchQuery.seriesIdsByQuery,
                                merchIdsToHighlight = searchQuery.merchByQuerySet,
                            )
                        }
                    }
            }
            .flowOn(dispatchers.io)
            .cachedIn(viewModelScope)

    private val stampRallyUnfilteredCount by transform {
        val year = year
        val query = query.text.toString()
        produceState(0, year, query) {
            stampRallyEntryDao.searchCount(
                year = year,
                searchQuery = StampRallySearchQuery(
                    query = query,
                    filterParams = StampRallyFilterParams.unfiltered(),
                    randomSeed = randomSeed,
                ),
                onlyFavorites = true,
            ).collectLatest { value = it }
        }.value
    }

    private val stampRallyEntries =
        snapshotFlow { inputs to stampRallySortFilterController.filterParams }
            .flatMapLatest { [inputs, filterParams] ->
                val [query, year, showOnlyConfirmedTags] = inputs
                Pager(PagingConfig(pageSize = PlatformSpecificConfig.defaultPageSize)) {
                    stampRallyEntryDao.searchPagingSource(
                        year = year,
                        searchQuery = StampRallySearchQuery(query, filterParams, randomSeed),
                        onlyFavorites = true,
                    )
                }.flow
            }
            .flowOn(dispatchers.io)
            .cachedIn(viewModelScope)

    private val seriesSortFilterController = SeriesSortFilterController(settings, savedStateHandle)

    data class SeriesInputs(
        val query: String,
        val year: DataYear,
        val languageOption: AniListLanguageOption,
        val filterParams: SeriesSortFilterController.FilterParams,
    )

    private val seriesEntries = snapshotFlow {
        SeriesInputs(
            query = query.text.toString(),
            year = year,
            languageOption = settings.languageOption,
            filterParams = seriesSortFilterController.filterParams,
        )
    }.flatMapLatest { (query, year, languageOption, filterParams) ->
        if (year == DataYear.ANIME_EXPO_2023) {
            flowOf(PagingData.empty())
        } else {
            Pager(PagingConfig(pageSize = PlatformSpecificConfig.defaultPageSize)) {
                seriesEntryDao.searchSeries(
                    languageOption = languageOption,
                    year = year,
                    query = query,
                    randomSeed = randomSeed,
                    seriesFilterParams = filterParams,
                    favoriteOnly = true,
                )
            }.flow
        }
    }
        .enforceUniqueIds { it.series.id }
        .flowOn(dispatchers.io)
        .cachedIn(viewModelScope)

    private val merchEntries = snapshotFlow { query.text.toString() to year }
        .flatMapLatest { [query, year] ->
            if (year == DataYear.ANIME_EXPO_2023) {
                flowOf(PagingData.empty())
            } else {
                Pager(PagingConfig(pageSize = PlatformSpecificConfig.defaultPageSize)) {
                    if (query.isBlank()) {
                        merchEntryDao.getMerch(year, favoriteOnly = true)
                    } else {
                        merchEntryDao.searchMerch(year, query, favoriteOnly = true)
                    }
                }.flow
            }
        }
        .enforceUniqueIds { it.merch.name }
        .flowOn(dispatchers.io)
        .cachedIn(viewModelScope)

    private val artistMutationUpdates = MutableSharedFlow<ArtistUserEntry>(5, 5)
    private val rallyMutationUpdates = MutableSharedFlow<StampRallyUserEntry>(5, 5)
    private val seriesMutationUpdates = MutableSharedFlow<SeriesUserEntry>(5, 5)
    private val merchMutationUpdates = MutableSharedFlow<MerchUserEntry>(5, 5)

    private val authUseCase = authUseCaseFactory.create(viewModelScope, savedStateHandle)

    val state = State(
        randomSeed = randomSeed,
        tab = ::tab,
        onTabChange = { tab = it },
        query = query,
        displayType = { settings.displayType },
        year = ::year,
        onYearChange = { year = it },
        authState = authUseCase::state,
        artistsEntries = artistEntries,
        artistsSortFilterState = artistSortFilterController.state,
        artistsUnfilteredCount = ::artistsUnfilteredCount,
        ralliesEntries = stampRallyEntries,
        ralliesSortFilterState = stampRallySortFilterController.state,
        ralliesUnfilteredCount = ::stampRallyUnfilteredCount,
        seriesEntries = seriesEntries,
        seriesSortFilterState = seriesSortFilterController.state,
        merchEntries = merchEntries,
    )

    init {
        viewModelScope.launch(dispatchers.io) {
            artistMutationUpdates.collectLatest {
                userEntryDao.insertArtistUserEntry(it)
            }
        }
        viewModelScope.launch(dispatchers.io) {
            rallyMutationUpdates.collectLatest {
                userEntryDao.insertStampRallyUserEntry(it)
            }
        }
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

    fun onEvent(
        event: FavoritesScreen.Event,
        onNavigateToArtists: () -> Unit,
        onNavigateToRallies: () -> Unit,
        onNavigateToSeries: () -> Unit,
        onNavigateToMerch: () -> Unit,
    ) = when (event) {
        is FavoritesScreen.Event.OpenMerch -> navigator.navigate(Merch(year, event.merch))
        is FavoritesScreen.Event.OpenSeries ->
            navigator.navigate(Series(year, event.series))
        FavoritesScreen.Event.NavigateToArtists -> onNavigateToArtists()
        FavoritesScreen.Event.NavigateToRallies -> onNavigateToRallies()
        FavoritesScreen.Event.NavigateToSeries -> onNavigateToSeries()
        FavoritesScreen.Event.NavigateToMerch -> onNavigateToMerch()
        is FavoritesScreen.Event.SeriesFavoriteToggle ->
            seriesMutationUpdates.tryEmit(event.series.userEntry.copy(favorite = event.favorite))
        is FavoritesScreen.Event.MerchFavoriteToggle ->
            merchMutationUpdates.tryEmit(event.merch.userEntry.copy(favorite = event.favorite))
        FavoritesScreen.Event.OpenChangelog -> {
            when (tab) {
                FavoritesScreen.EntryTab.ARTISTS -> navigator.navigate(
                    FavoriteArtistsChangelog(year)
                )
                FavoritesScreen.EntryTab.RALLIES -> navigator.navigate(
                    FavoriteRalliesChangelog(year)
                )
                FavoritesScreen.EntryTab.SERIES -> navigator.navigate(
                    FavoriteSeriesChangelog(year)
                )
                FavoritesScreen.EntryTab.MERCH -> navigator.navigate(
                    FavoriteMerchChangelog(year)
                )
            }
        }
        is FavoritesScreen.Event.OpenExport -> navigator.navigate(Export(event.dataYear))
        FavoritesScreen.Event.OpenSettings -> navigator.navigate(AlleyDestination.Settings)
        is FavoritesScreen.Event.ArtistSearchEvent -> ArtistSearchScreenEventHandler.onEvent(
            navigator = navigator,
            sortFilterController = artistSortFilterController,
            year = ::year,
            onMutationUpdate = artistMutationUpdates::tryEmit,
            event = event.event,
        )
        is FavoritesScreen.Event.StampRallySearchEvent -> StampRallySearchScreenEventHandler.onEvent(
            navigator = navigator,
            sortFilterController = stampRallySortFilterController,
            year = ::year,
            onMutationUpdate = rallyMutationUpdates::tryEmit,
            event = event.event,
        )
        is FavoritesScreen.Event.Auth -> authUseCase.onEvent(
            loginUrl = { AlleyUtils.discordLoginUrl(buildConfig.isDebug) },
            deleteAccountUrl = { AlleyUtils.discordDeleteAccountUrl(buildConfig.isDebug) },
            event = event.event,
        )
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(savedStateHandle: SavedStateHandle): FavoritesViewModel
    }
}
