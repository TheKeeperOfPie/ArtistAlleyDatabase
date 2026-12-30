package com.thekeeperofpie.artistalleydatabase.alley.map.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarWithGapState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import artistalleydatabase.modules.alley.generated.resources.Res
import artistalleydatabase.modules.alley.generated.resources.alley_map_search_tags_clear
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryGridModel
import com.thekeeperofpie.artistalleydatabase.alley.map.HighlightedTableCell
import com.thekeeperofpie.artistalleydatabase.alley.map.MapScreen
import com.thekeeperofpie.artistalleydatabase.alley.map.MapViewModel
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesRowId
import com.thekeeperofpie.artistalleydatabase.alley.series.name
import com.thekeeperofpie.artistalleydatabase.alley.settings.ArtistAlleySettings
import com.thekeeperofpie.artistalleydatabase.alley.ui.AlleyTagAutocompleteSearchBar
import com.thekeeperofpie.artistalleydatabase.anilist.data.LocalLanguageOptionMedia
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.Clear
import com.thekeeperofpie.artistalleydatabase.utils_compose.filter.hideOrPartiallyExpand
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
object FavoritesMapScreen {

    @Composable
    operator fun invoke(
        settings: ArtistAlleySettings,
        mapTransformState: MapScreen.TransformState,
        onArtistClick: (ArtistEntryGridModel, Int) -> Unit,
        scaffoldPadding: PaddingValues,
        bottomSheetState: SheetState,
        viewModel: FavoritesMapViewModel,
        modifier: Modifier = Modifier,
        mapViewModel: MapViewModel = assistedMetroViewModel<MapViewModel, MapViewModel.Factory> {
            create({ settings.dataYear }, it.createSavedStateHandle())
        },
    ) {
        val seriesByRowId by viewModel.tagAutocomplete.seriesByRowId.collectAsStateWithLifecycle()
        val merchById by viewModel.tagAutocomplete.merchById.collectAsStateWithLifecycle()
        FavoritesMapScreen(
            filterState = viewModel.filterState,
            query = viewModel.query,
            tagResults = viewModel::tagResults,
            mapTransformState = mapTransformState,
            scaffoldPadding = scaffoldPadding,
            bottomSheetState = bottomSheetState,
            highlightedBooths = viewModel::highlightedBooths,
            seriesIdIn = viewModel::seriesRowIdIn,
            merchIdIn = viewModel::merchIdIn,
            seriesByRowId = { seriesByRowId },
            merchById = { merchById },
            onArtistClick = onArtistClick,
            onSeriesSelected = viewModel::onSeriesSelected,
            onMerchSelected = viewModel::onMerchSelected,
            onClearTags = viewModel::onClearTags,
            mapViewModel = mapViewModel,
        )
    }

    @Composable
    operator fun invoke(
        filterState: FavoritesMapFilterState,
        query: TextFieldState,
        tagResults: () -> Pair<List<MerchInfo>, List<SeriesInfo>>,
        mapTransformState: MapScreen.TransformState,
        highlightedBooths: () -> Set<String>,
        seriesIdIn: () -> List<SeriesRowId>,
        merchIdIn: () -> List<String>,
        seriesByRowId: () -> Map<SeriesRowId, SeriesInfo>,
        merchById: () -> Map<String, MerchInfo>,
        onArtistClick: (ArtistEntryGridModel, Int) -> Unit,
        onSeriesSelected: (SeriesInfo, Boolean) -> Unit,
        onMerchSelected: (MerchInfo, Boolean) -> Unit,
        onClearTags: () -> Unit,
        mapViewModel: MapViewModel,
        scaffoldPadding: PaddingValues,
        bottomSheetState: SheetState,
        modifier: Modifier = Modifier,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            val highlightedBooths = highlightedBooths()
            val isFiltered by remember {
                derivedStateOf {
                    merchIdIn().isNotEmpty() || seriesIdIn().isNotEmpty()
                }
            }
            val scope = rememberCoroutineScope()
            val searchBarState = rememberSearchBarWithGapState()
            MapScreen(
                viewModel = mapViewModel,
                transformState = mapTransformState,
                showSlider = false,
                // Add a bit to avoid overlapping bottom nav bar
                bottomContentPadding = scaffoldPadding.calculateBottomPadding() + 48.dp,
                modifier = Modifier.pointerInput(Unit) {
                    awaitEachGesture {
                        val event =
                            awaitPointerEvent(pass = PointerEventPass.Initial)
                        if (event.changes.any { it.pressed }) {
                            scope.launch { searchBarState.animateToCollapsed() }
                            scope.launch { bottomSheetState.hideOrPartiallyExpand() }
                        }
                    }
                }
            ) { table ->
                HighlightedTableCell(
                    mapViewModel = mapViewModel,
                    table = table,
                    highlight = if (isFiltered) {
                        table.booth in highlightedBooths
                    } else {
                        table.favorite
                    },
                    showImages = {
                        mapTransformState.showImages &&
                                (!isFiltered || table.booth in highlightedBooths)
                    },
                    showText = { mapTransformState.showText },
                    showCatalogHighlight = !isFiltered,
                    showOutdatedCatalogs = mapViewModel::showOutdatedCatalogs,
                    onArtistClick = onArtistClick,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .width(600.dp)
                    .align(Alignment.TopCenter)
            ) {
                AlleyTagAutocompleteSearchBar(
                    query = query,
                    tagResults = tagResults,
                    onSeriesSelected = onSeriesSelected,
                    onMerchSelected = onMerchSelected,
                    searchBarState = searchBarState,
                )

                val seriesIdIn = seriesIdIn()
                val merchIdIn = merchIdIn()
                val seriesByRowId = seriesByRowId()
                val merchById = merchById()
                val languageOptionMedia = LocalLanguageOptionMedia.current
                if (merchIdIn.isNotEmpty() || seriesIdIn.isNotEmpty()) {
                    LazyRow(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceDim.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        item(key = "clear") {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(Res.string.alley_map_search_tags_clear),
                                modifier = Modifier.clickable(onClick = onClearTags)
                            )
                        }
                        items(
                            items = merchIdIn,
                            key = { "merch$it" },
                            contentType = { "merch" }) {
                            val merch = merchById[it]
                            FilterChip(
                                selected = true,
                                label = { Text(merch?.name.orEmpty()) },
                                onClick = { merch?.let { onMerchSelected(it, false) } },
                            )
                        }
                        items(
                            items = seriesIdIn,
                            key = { "series$it" },
                            contentType = { "series" }) {
                            val series = seriesByRowId[it]
                            FilterChip(
                                selected = true,
                                label = { Text(series?.name(languageOptionMedia).orEmpty()) },
                                onClick = { series?.let { onSeriesSelected(it, false) } },
                            )
                        }
                    }
                }
            }
        }
    }
}
