package com.thekeeperofpie.artistalleydatabase.alley.edit.rallies

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import artistalleydatabase.modules.alley.edit.generated.resources.Res
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_title_adding
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_action_save_and_exit_tooltip
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_action_save_tooltip
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistTable
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.EditImagesButton
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImagesEditScreen
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ContentSavingBox
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.FormSaveButton
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.LazyColumnSideBySide
import com.thekeeperofpie.artistalleydatabase.alley.images.ImageGrid
import com.thekeeperofpie.artistalleydatabase.alley.images.ImagePager
import com.thekeeperofpie.artistalleydatabase.alley.images.rememberImagePagerState
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.alley.shortName
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.DoneAll
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_compose.ArrowBackIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.GenericTaskErrorEffect
import com.thekeeperofpie.artistalleydatabase.utils_compose.TaskState
import com.thekeeperofpie.artistalleydatabase.utils_compose.TooltipIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.NavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.NavigationResultEffect
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.rememberNavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.replaceAll
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import org.jetbrains.compose.resources.stringResource

object StampRallyAddScreen {

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        stampRallyId: String,
        booths: Set<String>,
        link: String?,
        onClickBack: (force: Boolean) -> Unit,
        onClickEditImages: (NavigationRequestKey<List<EditImage>>, displayName: String, List<EditImage>) -> Unit,
        viewModel: StampRallyAddViewModel = assistedMetroViewModel<StampRallyAddViewModel, StampRallyAddViewModel.Factory> {
            create(
                dataYear = dataYear,
                stampRallyId = stampRallyId,
                booths = booths,
                link = link,
                savedStateHandle = it.createSavedStateHandle(),
            )
        },
    ) {
        val seriesById by viewModel.tagAutocomplete.seriesByUuid.collectAsStateWithLifecycle()
        val merchById by viewModel.tagAutocomplete.merchByUuid.collectAsStateWithLifecycle()
        StampRallyAddScreen(
            dataYear = dataYear,
            state = viewModel.state,
            seriesById = { seriesById },
            seriesPredictions = viewModel::seriesPredictions,
            merchById = { merchById },
            merchPredictions = viewModel::merchPredictions,
            tablePredictions = viewModel::tablePredictions,
            inferRallies = viewModel::inferRallies,
            onClickBack = onClickBack,
            onClickEditImages = onClickEditImages,
            onClickSave = viewModel::onClickSave,
            onClickDone = viewModel::onClickDone,
        )
    }

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        state: State,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: suspend (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: suspend (String) -> Flow<List<MerchInput>>,
        tablePredictions: suspend (String) -> Flow<List<ArtistTable>>,
        inferRallies: (List<String>, List<SeriesId>) -> Flow<StampRallyInference.Output>,
        onClickBack: (force: Boolean) -> Unit,
        onClickEditImages: (NavigationRequestKey<List<EditImage>>, displayName: String, List<EditImage>) -> Unit,
        onClickSave: () -> Unit,
        onClickDone: () -> Unit,
    ) {
        val snackbarHostState = remember { SnackbarHostState() }
        val saveTaskState = state.saveTaskState
        GenericTaskErrorEffect(saveTaskState, snackbarHostState)
        LaunchedEffect(saveTaskState) {
            snapshotFlow { saveTaskState.lastResult }
                .filterNotNull()
                .collectLatest { (isManual, result) ->
                    when (result) {
                        is BackendRequest.StampRallySave.Response.Failed -> {
                            snackbarHostState.showSnackbar(message = result.errorMessage)
                            saveTaskState.clearResult()
                        }
                        is BackendRequest.StampRallySave.Response.Outdated -> {
                            // TODO
                        }
                        is BackendRequest.StampRallySave.Response.Success -> {
                            saveTaskState.clearResult()
                            if (isManual) {
                                onClickBack(true)
                            }
                        }
                    }
                }
        }


        val errorState = rememberErrorState(state.stampRallyFormState)
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(
                                Res.string.alley_edit_artist_edit_title_adding,
                                stringResource(dataYear.shortName),
                            ),
                        )
                    },
                    navigationIcon = { ArrowBackIconButton(onClick = { onClickBack(false) }) },
                    actions = {
                        val enabled = !errorState.hasAnyError
                        FormSaveButton(
                            enabled = enabled,
                            saveTaskState = saveTaskState,
                            tooltip = Res.string.alley_edit_stamp_rally_action_save_tooltip,
                            onClickSave = onClickSave,
                        )
                        TooltipIconButton(
                            icon = Icons.Default.DoneAll,
                            tooltipText = stringResource(Res.string.alley_edit_stamp_rally_action_save_and_exit_tooltip),
                            enabled = enabled,
                            onClick = onClickDone,
                        )
                    },
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier.fillMaxWidth()
        ) { scaffoldPadding ->
            ContentSavingBox(
                saving = saveTaskState.showBlockingLoadingIndicator,
                modifier = Modifier.padding(scaffoldPadding)
            ) {
                val imagePagerState = rememberImagePagerState(state.stampRallyFormState.images, 0)
                val imagesRequestKey = rememberNavigationRequestKey(ImagesEditScreen.REQUEST_KEY)
                NavigationResultEffect(imagesRequestKey) {
                    state.stampRallyFormState.images.replaceAll(it)
                }
                LazyColumnSideBySide(
                    showSecondary = { state.stampRallyFormState.images.isNotEmpty() },
                    primary = {
                        item("form") {
                            Column {
                                StampRalliesInferred(
                                    state = state.stampRallyFormState,
                                    inferRallies = inferRallies,
                                    seriesById = seriesById,
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 12.dp
                                    )
                                )
                                if (state.stampRallyFormState.images.isEmpty()) {
                                    EditImagesButton(
                                        images = state.stampRallyFormState.images,
                                        onClickEdit = {
                                            onClickEditImages(
                                                imagesRequestKey,
                                                state.stampRallyFormState.fandom.value.text.toString(),
                                                emptyList(),
                                            )
                                        },
                                        modifier = Modifier.align(Alignment.CenterHorizontally)
                                    )
                                }
                                StampRallyForm(
                                    state = state.stampRallyFormState,
                                    errorState = errorState,
                                    initialStampRally = { null },
                                    seriesById = seriesById,
                                    seriesPredictions = seriesPredictions,
                                    merchById = merchById,
                                    merchPredictions = merchPredictions,
                                    tablePredictions = tablePredictions,
                                    onClickEditImages = { requestKey, images ->
                                        onClickEditImages(
                                            requestKey,
                                            state.stampRallyFormState.fandom.value.text.toString(),
                                            images,
                                        )
                                    }
                                )
                            }
                        }
                    },
                    secondary = {
                        item("imagePager") {
                            Column {
                                ImagePager(
                                    images = state.stampRallyFormState.images,
                                    pagerState = imagePagerState,
                                    sharedElementId = state.stampRallyFormState.editorState.id.value.text.toString(),
                                    onClickPage = {
                                        // TODO: Open images screen
                                    },
                                    onClickFullscreen = null,
                                )

                                EditImagesButton(
                                    images = state.stampRallyFormState.images,
                                    onClickEdit = {
                                        onClickEditImages(
                                            imagesRequestKey,
                                            state.stampRallyFormState.fandom.value.text.toString(),
                                            state.stampRallyFormState.images.toList()
                                        )
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                            }
                        }
                    },
                    secondaryExpanded = {
                        Column {
                            EditImagesButton(
                                images = state.stampRallyFormState.images,
                                onClickEdit = {
                                    onClickEditImages(
                                        imagesRequestKey,
                                        state.stampRallyFormState.fandom.value.text.toString(),
                                        state.stampRallyFormState.images.toList()
                                    )
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            ImageGrid(
                                images = state.stampRallyFormState.images,
                                onClickImage = {},
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                )
            }
        }
    }

    @Stable
    class State(
        val stampRallyFormState: StampRallyFormState,
        val saveTaskState: TaskState<BackendRequest.StampRallySave.Response>,
    )
}
