package com.thekeeperofpie.artistalleydatabase.alley.changelog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import artistalleydatabase.modules.alley.generated.resources.Res
import artistalleydatabase.modules.alley.generated.resources.alley_changelog_title
import com.composeunstyled.rememberScrollbarState
import com.thekeeperofpie.artistalleydatabase.alley.database.GetSeriesTitles
import com.thekeeperofpie.artistalleydatabase.alley.images.CatalogImage
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchTitle
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_compose.ArrowBackIconButton
import com.thekeeperofpie.artistalleydatabase.utils_scrollbars.PrimaryVerticalScrollbar
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

internal object StampRallyChangelogScreen {

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        onClickBack: () -> Unit,
        onClickStampRally: (StampRallyChangelogEntry) -> Unit,
        onClickSeries: (SeriesId) -> Unit,
        onClickMerch: (MerchId) -> Unit,
        onClickImage: (StampRallyChangelogEntry, CatalogImage) -> Unit,
        viewModel: StampRallyChangelogViewModel = assistedMetroViewModel<StampRallyChangelogViewModel, StampRallyChangelogViewModel.Factory> {
            create(dataYear = dataYear, savedStateHandle = it.createSavedStateHandle())
        },
    ) {
        val changes by viewModel.changes.collectAsStateWithLifecycle()
        StampRallyChangelogScreen(
            changes = { changes },
            seriesTitles = viewModel.seriesEntryCache::seriesById,
            merchTitles = viewModel.merchCache::merchTitles,
            onClickBack = onClickBack,
            onClickStampRally = onClickStampRally,
            onClickSeries = onClickSeries,
            onClickMerch = onClickMerch,
            onClickImage = onClickImage,
        )
    }

    @Composable
    operator fun invoke(
        changes: () -> List<DayChange>,
        seriesTitles: () -> Map<SeriesId, GetSeriesTitles>,
        merchTitles: () -> Map<MerchId, MerchTitle>,
        onClickBack: () -> Unit,
        onClickStampRally: (StampRallyChangelogEntry) -> Unit,
        onClickSeries: (SeriesId) -> Unit,
        onClickMerch: (MerchId) -> Unit,
        onClickImage: (StampRallyChangelogEntry, CatalogImage) -> Unit,
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = { ArrowBackIconButton(onClickBack) },
                    title = { Text(stringResource(Res.string.alley_changelog_title)) },
                )
            },
        ) {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize().padding(it)
            ) {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 200.dp),
                    modifier = Modifier.widthIn(max = 960.dp)
                ) {
                    changes().forEach {
                        changelogDayHeader(listState, it.date)
                        stampRallyChangelogDay(
                            date = it.date,
                            added = it.added,
                            updated = it.updated,
                            seriesTitles = seriesTitles,
                            merchTitles = merchTitles,
                            onClickStampRally = onClickStampRally,
                            onClickSeries = onClickSeries,
                            onClickMerch = onClickMerch,
                            onClickImage = onClickImage,
                        )
                    }
                }

                PrimaryVerticalScrollbar(
                    scrollbarState = rememberScrollbarState(listState),
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }

    data class DayChange(
        val date: LocalDate,
        val added: List<StampRallyChangelogEntry>,
        val updated: List<StampRallyChangelogEntry>,
    )
}
