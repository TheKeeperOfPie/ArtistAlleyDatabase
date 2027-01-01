package com.thekeeperofpie.artistalleydatabase.alley.edit.artist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import artistalleydatabase.modules.alley.edit.generated.resources.Res
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_action_copy_form
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_action_generate_link_tooltip
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_action_request_merge_tooltip
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_action_save_and_exit_tooltip
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_action_save_tooltip
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_delete_failed
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_delete_failed_outdated
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_form_link_action_cancel
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_form_link_action_copy
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_form_link_action_generate
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_form_link_description
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_form_link_description_exists
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_form_link_description_generated
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_form_link_title
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_outdated
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_pending_form_abandon_description
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_pending_form_abandon_title
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_pending_form_action_abandon
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_pending_form_action_cancel
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_pending_form_warning
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_pending_form_warning_action_open
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_title_editing_booth_name
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_title_editing_name
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_error_saving_bad_fields
import com.hoc081098.flowext.interval
import com.thekeeperofpie.artistalleydatabase.alley.PlatformSpecificConfig
import com.thekeeperofpie.artistalleydatabase.alley.PlatformType
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.form.ArtistFormAccessKey
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.form.ArtistFormMergeScreen
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.ArtistInferenceField
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.ArtistInferenceFieldState
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.ArtistInferenceUtils
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.ArtistPreviousYearData
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.MergeArtistPrompt
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.SameArtistPrompt
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.SameArtistPrompter
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.rememberArtistInferenceFieldState
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormMergeBehavior
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImagesEditScreen
import com.thekeeperofpie.artistalleydatabase.alley.edit.lastviewed.ActiveUserData
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ContentSavingBox
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.DeleteButton
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.FormHistoryButton
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.FormRefreshButton
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.FormSaveButton
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.GenericExitDialog
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.LazyColumnSideBySide
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ScrollableColumn
import com.thekeeperofpie.artistalleydatabase.alley.images.ImageGrid
import com.thekeeperofpie.artistalleydatabase.alley.images.ImagePager
import com.thekeeperofpie.artistalleydatabase.alley.images.rememberImagePagerState
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.models.AlleyCryptography
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.alley.shortName
import com.thekeeperofpie.artistalleydatabase.alley.ui.InfiniteProgressIndicator
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.AddLink
import com.thekeeperofpie.artistalleydatabase.icons.filled.CopyAll
import com.thekeeperofpie.artistalleydatabase.icons.filled.DoneAll
import com.thekeeperofpie.artistalleydatabase.icons.filled.Merge
import com.thekeeperofpie.artistalleydatabase.icons.filled.Warning
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.LastViewedEvent
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.LastViewedPage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils.AnimationUtils
import com.thekeeperofpie.artistalleydatabase.utils.JobProgress
import com.thekeeperofpie.artistalleydatabase.utils.buildconfig.LocalBuildConfig
import com.thekeeperofpie.artistalleydatabase.utils_compose.ArrowBackIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.GenericTaskErrorEffect
import com.thekeeperofpie.artistalleydatabase.utils_compose.TaskState
import com.thekeeperofpie.artistalleydatabase.utils_compose.TooltipIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.NavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.NavigationResultEffect
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.rememberNavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.replaceAll
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.serialization.json.Json
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

private val ACTIVE_DELAY_DURATION = 10.minutes
private val ACTIVE_DELAY_STEP = 30.seconds
private const val ACTIVE_DELAY_MIN_ALPHA = 0.15f

object ArtistEditScreen {

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        artistId: Uuid,
        catalogLink: String?,
        onClickBack: (force: Boolean) -> Unit,
        onClickEditImages: (NavigationRequestKey<List<EditImage>>, displayName: String, List<EditImage>) -> Unit,
        onClickHistory: () -> Unit,
        onClickMerge: () -> Unit,
        onClickDebugForm: (formLink: String) -> Unit,
        viewModel: ArtistEditViewModel = assistedMetroViewModel<ArtistEditViewModel, ArtistEditViewModel.Factory> {
            create(
                dataYear = dataYear,
                artistId = artistId,
                catalogLink = catalogLink,
                savedStateHandle = it.createSavedStateHandle(),
            )
        },
    ) {
        NavigationResultEffect(ImagesEditScreen.REQUEST_KEY) { images ->
            Snapshot.withMutableSnapshot {
                viewModel.state.artistFormState.images.clear()
                viewModel.state.artistFormState.images += images
            }
        }
        NavigationResultEffect(ArtistHistoryScreen.REQUEST_KEY) {
            viewModel.initialize(force = true)
        }
        NavigationResultEffect(ArtistFormMergeScreen.REQUEST_KEY) {
            viewModel.initialize(force = true)
        }
        LaunchedEffect(viewModel) {
            viewModel.initialize()
        }
        val seriesById by viewModel.tagAutocomplete.seriesByUuid.collectAsStateWithLifecycle()
        val merchById by viewModel.tagAutocomplete.merchByUuid.collectAsStateWithLifecycle()
        ArtistEditScreen(
            dataYear = dataYear,
            artistId = artistId,
            state = viewModel.state,
            usersToVisits = { viewModel.usersToVisits },
            seriesById = { seriesById },
            seriesPredictions = viewModel::seriesPredictions,
            merchById = { merchById },
            merchPredictions = viewModel::merchPredictions,
            generateFormLink = viewModel::generateFormLink,
            hasPendingChanges = viewModel::hasPendingChanges,
            onClickBack = onClickBack,
            onClickEditImages = { requestKey, images ->
                onClickEditImages(
                    requestKey,
                    viewModel.state.artistFormState.info.name.value.text.toString(),
                    images,
                )
            },
            onClickRefresh = { viewModel.initialize(force = true) },
            onClickHistory = onClickHistory,
            onClickMerge = onClickMerge,
            onClickSave = viewModel::onClickSave,
            onClickDone = viewModel::onClickDone,
            onClearFormLink = viewModel::onClearFormLink,
            onClickDebugForm = onClickDebugForm,
            onClickSameArtist = viewModel.sameArtistPrompter::onClickSameArtist,
            onDenySameArtist = viewModel.sameArtistPrompter::onDenySameArtist,
            onConfirmSameArtist = viewModel.sameArtistPrompter::onConfirmSameArtist,
            onConfirmMerge = viewModel::onConfirmMerge,
            onConfirmDelete = viewModel::onConfirmDelete,
        )
    }

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        artistId: Uuid,
        state: State,
        usersToVisits: () -> Map<String, List<LastViewedEvent.Sync.PageVisit>>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        generateFormLink: (forceRegenerate: Boolean) -> Unit,
        hasPendingChanges: () -> Boolean,
        onClickBack: (force: Boolean) -> Unit,
        onClickEditImages: (NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit,
        onClickRefresh: () -> Unit,
        onClickHistory: () -> Unit,
        onClickMerge: () -> Unit,
        onClickSave: () -> Unit,
        onClickDone: () -> Unit,
        onClearFormLink: () -> Unit,
        onClickDebugForm: (formLink: String) -> Unit,
        onClickSameArtist: (artistId: Uuid) -> Unit,
        onDenySameArtist: () -> Unit,
        onConfirmSameArtist: () -> Unit,
        onConfirmMerge: (Map<ArtistInferenceField, Boolean>) -> Unit,
        onConfirmDelete: () -> Unit,
    ) {
        val snackbarHostState = remember { SnackbarHostState() }
        val saveTaskState = state.saveTaskState
        GenericTaskErrorEffect(saveTaskState, snackbarHostState)
        LaunchedEffect(saveTaskState) {
            snapshotFlow { saveTaskState.lastResult }
                .filterNotNull()
                .collectLatest { (isManual, result) ->
                    when (result) {
                        is BackendRequest.ArtistSave.Response.Failed -> {
                            snackbarHostState.showSnackbar(message = result.errorMessage)
                            saveTaskState.clearResult()
                        }
                        is BackendRequest.ArtistSave.Response.Outdated -> {
                            snackbarHostState.showSnackbar(message = getString(Res.string.alley_edit_artist_edit_outdated))
                            saveTaskState.clearResult()
                        }
                        is BackendRequest.ArtistSave.Response.Success -> {
                            saveTaskState.clearResult()
                            if (isManual) {
                                onClickBack(true)
                            }
                        }
                    }
                }
        }

        DeleteProgressEffect(state.deleteProgress, snackbarHostState, onClickBack)

        val errorState = rememberErrorState(state.artistFormState)
        var showFormLinkDialog by remember { mutableStateOf(false) }
        var requestedMergingArtist by rememberSaveable { mutableStateOf(false) }
        val previousYearData by state.previousYearData.collectAsStateWithLifecycle()
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.height(IntrinsicSize.Min)
                        ) {
                            val usersToVisits = usersToVisits()
                            val activeUserData = remember(artistId, usersToVisits) {
                                ActiveUserData(LastViewedPage.ArtistEdit(artistId), usersToVisits)
                            }
                            activeUserData.users.forEach {
                                val timestamp = it.timestamp
                                fun alpha(): Float {
                                    val now = Clock.System.now()
                                    val inactive = now - ACTIVE_DELAY_DURATION
                                    return if (timestamp < inactive) {
                                        ACTIVE_DELAY_MIN_ALPHA
                                    } else if (timestamp >= now) {
                                        1f
                                    } else {
                                        AnimationUtils.lerp(
                                            start = ACTIVE_DELAY_MIN_ALPHA,
                                            end = 1f,
                                            progress = ((timestamp - inactive) / ACTIVE_DELAY_DURATION).toFloat(),
                                        )
                                    }
                                }

                                val alpha by produceState(alpha(), timestamp) {
                                    interval(
                                        initialDelay = ACTIVE_DELAY_STEP,
                                        period = ACTIVE_DELAY_STEP
                                    )
                                        .collectLatest { value = alpha() }
                                }
                                TooltipBox(
                                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                                        positioning = TooltipAnchorPosition.Below,
                                    ),
                                    tooltip = {
                                        PlainTooltip {
                                            Text(
                                                text = "${it.identifier}\n${
                                                    HumanReadable.timeAgo(
                                                        timestamp
                                                    )
                                                }",
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    },
                                    state = rememberTooltipState(),
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .aspectRatio(1f, matchHeightConstraintsFirst = true)
                                        .alpha(alpha)
                                        .background(it.backgroundColor, CircleShape)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = it.identifier.take(1),
                                            autoSize = TextAutoSize.StepBased(
                                                4.sp,
                                                LocalTextStyle.current.fontSize
                                            ),
                                            color = it.textColor,
                                        )
                                    }
                                }
                            }

                            val formState = state.artistFormState
                            val name = formState.info.name.value.text.ifBlank {
                                formState.editorState.id.value.text.toString()
                            }
                            val conventionName = stringResource(dataYear.shortName)
                            val booth = formState.info.booth.value.text.toString()
                            val text = if (booth.isNotEmpty()) {
                                stringResource(
                                    Res.string.alley_edit_artist_edit_title_editing_booth_name,
                                    conventionName,
                                    booth,
                                    name,
                                )
                            } else {
                                stringResource(
                                    Res.string.alley_edit_artist_edit_title_editing_name,
                                    conventionName,
                                    name,
                                )
                            }
                            Text(text = text)
                        }
                    },
                    navigationIcon = { ArrowBackIconButton(onClick = { onClickBack(false) }) },
                    actions = {
                        val clipboardManager = LocalClipboardManager.current
                        AppBarActions(
                            errorState = errorState,
                            saveTaskState = saveTaskState,
                            hasPendingChanges = hasPendingChanges,
                            hasPreviousYearData = { previousYearData != null },
                            onClickCopyForm = {
                                clipboardManager.setText(buildAnnotatedString {
                                    append(
                                        Json.encodeToString(
                                            state.artistFormState.captureDatabaseEntry(
                                                dataYear = dataYear,
                                                verifiedArtist = false,
                                            )
                                        )
                                    )
                                })
                            },
                            onClickRefresh = onClickRefresh,
                            onClickGenerateFormLink = { showFormLinkDialog = true },
                            onClickHistory = onClickHistory,
                            onClickSave = onClickSave,
                            onClickDone = onClickDone,
                            onClickRequestMerge = {
                                requestedMergingArtist = !requestedMergingArtist
                            },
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
                val imagePagerState = rememberImagePagerState(state.artistFormState.images, 0)
                val initialArtist by state.initialArtist.collectAsStateWithLifecycle()
                val artistProgress by state.artistProgress.collectAsStateWithLifecycle()
                val sameArtist by state.sameArtistState.sameArtist.collectAsStateWithLifecycle()
                val imagesRequestKey = rememberNavigationRequestKey(ImagesEditScreen.REQUEST_KEY)
                NavigationResultEffect(imagesRequestKey) {
                    state.artistFormState.images.replaceAll(it)
                }

                val sameArtistPrompt = remember {
                    movableContentOf {
                        SameArtistPrompt(
                            sameArtist = sameArtist,
                            onDenySameArtist = onDenySameArtist,
                            onConfirmSameArtist = onConfirmSameArtist,
                        )
                    }
                }

                val fieldState = rememberArtistInferenceFieldState()
                val showMergingArtist by remember { derivedStateOf { requestedMergingArtist && previousYearData != null } }
                val mergeList = remember {
                    movableContentOf {
                        previousYearData?.let {
                            MergeArtistPrompt(
                                fieldState = fieldState,
                                previousYearData = it,
                                onConfirmMerge = {
                                    onConfirmMerge(it)
                                    requestedMergingArtist = false
                                },
                            )
                        }
                    }
                }

                val mergingFormState = rememberMergingFormState(
                    year = { initialArtist?.year },
                    artistFormState = state.artistFormState,
                    previousYearData = { previousYearData },
                    fieldState = fieldState,
                    seriesById = seriesById,
                    merchById = merchById,
                )

                LazyColumnSideBySide(
                    showSecondary = {
                        !sameArtist.isEmpty() ||
                                showMergingArtist ||
                                state.artistFormState.images.isNotEmpty()
                    },
                    primary = {
                        item("form") {
                            Form(
                                state = state,
                                artistFormState = if (showMergingArtist) {
                                    mergingFormState.second
                                } else {
                                    state.artistFormState
                                },
                                initialArtist = {
                                    if (showMergingArtist) {
                                        mergingFormState.first
                                    } else {
                                        initialArtist
                                    }
                                },
                                errorState = errorState,
                                seriesById = seriesById,
                                seriesPredictions = seriesPredictions,
                                merchById = merchById,
                                merchPredictions = merchPredictions,
                                hasPendingChanges = hasPendingChanges,
                                onClickMerge = onClickMerge,
                                onClickSameArtist = onClickSameArtist,
                                onConfirmDelete = onConfirmDelete,
                                forceLocked = { !sameArtist.isEmpty() || showMergingArtist },
                                onClickAddImages = {
                                    onClickEditImages(imagesRequestKey, emptyList())
                                },
                            )
                        }
                    },
                    secondary = {
                        if (!sameArtist.isEmpty()) {
                            item("sameArtistPrompt") {
                                sameArtistPrompt()
                            }
                        } else if (showMergingArtist) {
                            item("mergeList") {
                                mergeList()
                            }
                        } else {
                            item("imagePager") {
                                Column {
                                    ImagePager(
                                        images = state.artistFormState.images,
                                        pagerState = imagePagerState,
                                        sharedElementId = state.artistFormState.editorState.id.value.text.toString(),
                                        onClickPage = {
                                            // TODO: Open images screen
                                        },
                                        onClickFullscreen = null,
                                    )

                                    if (initialArtist != null && artistProgress !is JobProgress.Loading) {
                                        EditImagesButton(
                                            images = state.artistFormState.images,
                                            onClickEdit = {
                                                onClickEditImages(
                                                    imagesRequestKey,
                                                    state.artistFormState.images.toList()
                                                )
                                            },
                                            modifier = Modifier.align(Alignment.CenterHorizontally)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    secondaryExpanded = {
                        if (!sameArtist.isEmpty() || showMergingArtist) {
                            ScrollableColumn {
                                if (!sameArtist.isEmpty()) {
                                    sameArtistPrompt()
                                } else if (showMergingArtist) {
                                    mergeList()
                                }
                            }
                        } else {
                            Column {
                                EditImagesButton(
                                    images = state.artistFormState.images,
                                    onClickEdit = {
                                        onClickEditImages(
                                            imagesRequestKey,
                                            state.artistFormState.images.toList()
                                        )
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                                ImageGrid(
                                    images = state.artistFormState.images,
                                    onClickImage = {},
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (showFormLinkDialog) {
                val formMetadata by state.formMetadata.collectAsStateWithLifecycle()
                val formLink by state.formLink.collectAsStateWithLifecycle()
                FormLinkDialog(
                    formMetadata = formMetadata,
                    formLink = { formLink },
                    onDismiss = {
                        if (formLink != null) {
                            onClearFormLink()
                        }
                        showFormLinkDialog = false
                    },
                    onClickGenerate = generateFormLink,
                    onClickDebugForm = onClickDebugForm,
                )
            } else {
                val errorMessage =
                    stringResource(Res.string.alley_edit_artist_error_saving_bad_fields)
                GenericExitDialog(
                    onClickBack = { onClickBack(true) },
                    onClickSave = onClickDone,
                    saveErrorMessage = { errorMessage.takeIf { errorState.hasAnyError } },
                )
            }
        }
    }

    @Composable
    private fun rememberMergingFormState(
        year: () -> DataYear?,
        artistFormState: ArtistFormState,
        previousYearData: () -> ArtistPreviousYearData?,
        fieldState: ArtistInferenceFieldState,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        merchById: () -> Map<MerchId, MerchInfo>,
    ): Pair<ArtistDatabaseEntry.Impl?, ArtistFormState> {
        val saveableStateRegistry = LocalSaveableStateRegistry.current
        val saverScope = remember(saveableStateRegistry) {
            SaverScope { value ->
                saveableStateRegistry == null ||
                        saveableStateRegistry.canBeSaved(value)
            }
        }

        return remember(
            saveableStateRegistry,
            artistFormState,
            previousYearData,
            fieldState,
            seriesById,
            merchById,
        ) {
            derivedStateOf {
                val year = year()
                val previousYearData = previousYearData()
                if (year == null || previousYearData == null) {
                    return@derivedStateOf null to ArtistFormState()
                }
                val formEntry = artistFormState.captureDatabaseEntry(
                    dataYear = year,
                    verifiedArtist = false, // Shouldn't be used
                ).artist

                val mergeEntry = ArtistInferenceUtils.mergeEntry(
                    formEntry = formEntry,
                    previousYearData = previousYearData,
                    fieldState = fieldState.map,
                )

                // Save and restore to copy instance
                val saved = with(saverScope) {
                    with(ArtistFormState.Saver) {
                        save(artistFormState)
                    }
                }
                val restored = ArtistFormState.Saver.restore(saved)
                restored.applyDatabaseEntry(
                    artist = mergeEntry,
                    seriesById = seriesById(),
                    merchById = merchById(),
                    mergeBehavior = FormMergeBehavior.APPEND,
                )
                formEntry to restored
            }
        }.value
    }

    @Composable
    private fun DeleteProgressEffect(
        deleteProgress: StateFlow<JobProgress<BackendRequest.ArtistDelete.Response>>,
        snackbarHostState: SnackbarHostState,
        onClickBack: (force: Boolean) -> Unit,
    ) {
        LaunchedEffect(deleteProgress) {
            deleteProgress.collectLatest {
                when (it) {
                    is JobProgress.Finished.Result<BackendRequest.ArtistDelete.Response> ->
                        when (it.value) {
                            is BackendRequest.ArtistDelete.Response.Failed -> snackbarHostState.showSnackbar(
                                message = getString(Res.string.alley_edit_artist_edit_delete_failed)
                            )
                            is BackendRequest.ArtistDelete.Response.Outdated -> snackbarHostState.showSnackbar(
                                message = getString(Res.string.alley_edit_artist_edit_delete_failed_outdated)
                            )
                            BackendRequest.ArtistDelete.Response.Success -> onClickBack(true)
                        }
                    is JobProgress.Finished.UnhandledError<*> ->
                        snackbarHostState.showSnackbar(message = getString(Res.string.alley_edit_artist_edit_delete_failed))
                    is JobProgress.Idle<*>,
                    is JobProgress.Loading<*>,
                        -> Unit
                }
            }
        }
    }

    @Composable
    private fun AppBarActions(
        errorState: ArtistErrorState,
        saveTaskState: TaskState<BackendRequest.ArtistSave.Response>,
        hasPendingChanges: () -> Boolean,
        hasPreviousYearData: () -> Boolean,
        onClickCopyForm: () -> Unit,
        onClickRefresh: () -> Unit,
        onClickGenerateFormLink: () -> Unit,
        onClickHistory: () -> Unit,
        onClickSave: () -> Unit,
        onClickDone: () -> Unit,
        onClickRequestMerge: () -> Unit,
    ) {
        if (hasPreviousYearData()) {
            TooltipIconButton(
                icon = Icons.Default.Merge,
                tooltipText = stringResource(Res.string.alley_edit_artist_action_request_merge_tooltip),
                onClick = onClickRequestMerge,
            )
        }
        TooltipIconButton(
            icon = Icons.Default.CopyAll,
            tooltipText = stringResource(Res.string.alley_edit_artist_action_copy_form),
            onClick = onClickCopyForm,
        )

        FormRefreshButton(hasPendingChanges, onClickRefresh)

        TooltipIconButton(
            icon = Icons.Default.AddLink,
            tooltipText = stringResource(Res.string.alley_edit_artist_action_generate_link_tooltip),
            onClick = onClickGenerateFormLink,
        )

        FormHistoryButton(hasPendingChanges, onClickHistory)

        val enabled = !errorState.hasAnyError
        FormSaveButton(
            enabled = enabled,
            saveTaskState = saveTaskState,
            tooltip = Res.string.alley_edit_artist_action_save_tooltip,
            onClickSave = onClickSave,
        )
        TooltipIconButton(
            icon = Icons.Default.DoneAll,
            tooltipText = stringResource(Res.string.alley_edit_artist_action_save_and_exit_tooltip),
            enabled = enabled,
            onClick = onClickDone,
        )
    }

    @Composable
    private fun Form(
        state: State,
        artistFormState: ArtistFormState,
        initialArtist: () -> ArtistDatabaseEntry.Impl?,
        errorState: ArtistErrorState,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        hasPendingChanges: () -> Boolean,
        onClickMerge: () -> Unit,
        onClickSameArtist: (artistId: Uuid) -> Unit,
        onConfirmDelete: () -> Unit,
        onClickAddImages: () -> Unit,
        forceLocked: () -> Boolean,
    ) {
        Column {
            val formMetadata by state.formMetadata.collectAsStateWithLifecycle()
            if (formMetadata?.hasPendingFormSubmission == true) {
                PendingFormSubmissionPrompt(hasPendingChanges, onClickMerge)
            }
            val initialArtist = initialArtist()
            val artistProgress by state.artistProgress.collectAsStateWithLifecycle()
            if (initialArtist == null || artistProgress is JobProgress.Loading) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(32.dp)
                ) {
                    InfiniteProgressIndicator()
                }
            } else {
                val inferredArtists by state.sameArtistState.inferredArtists
                    .collectAsStateWithLifecycle()
                PotentialSameArtists(
                    inferredArtists = inferredArtists,
                    onClickSameArtist = onClickSameArtist,
                )

                if (state.artistFormState.images.isEmpty()) {
                    EditImagesButton(
                        images = state.artistFormState.images,
                        onClickEdit = onClickAddImages,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                ArtistForm(
                    initialArtist = { initialArtist },
                    state = artistFormState,
                    errorState = errorState,
                    seriesById = seriesById,
                    seriesPredictions = seriesPredictions,
                    merchById = merchById,
                    merchPredictions = merchPredictions,
                    forceLocked = forceLocked(),
                )

                if (formMetadata?.hasPendingFormSubmission != true) {
                    DeleteButton(
                        onConfirmDelete = onConfirmDelete,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun PendingFormSubmissionPrompt(
        hasPendingChanges: () -> Boolean,
        onClickMerge: () -> Unit,
    ) {
        OutlinedCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color.Yellow,
                )
                Text(
                    text = stringResource(Res.string.alley_edit_artist_edit_pending_form_warning),
                    modifier = Modifier.weight(1f)
                )

                var showDialog by remember { mutableStateOf(false) }
                FilledTonalButton(onClick = {
                    if (hasPendingChanges()) {
                        showDialog = true
                    } else {
                        onClickMerge()
                    }
                }) {
                    Text(stringResource(Res.string.alley_edit_artist_edit_pending_form_warning_action_open))
                }

                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = { showDialog = false },
                        title = { Text(stringResource(Res.string.alley_edit_artist_edit_pending_form_abandon_title)) },
                        text = { Text(stringResource(Res.string.alley_edit_artist_edit_pending_form_abandon_description)) },
                        confirmButton = {
                            TextButton(onClick = {
                                onClickMerge()
                                showDialog = false
                            }) {
                                Text(stringResource(Res.string.alley_edit_artist_edit_pending_form_action_abandon))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDialog = false }) {
                                Text(stringResource(Res.string.alley_edit_artist_edit_pending_form_action_cancel))
                            }
                        }
                    )
                }
            }
        }
    }

    @Composable
    private fun FormLinkDialog(
        formMetadata: State.FormMetadata?,
        formLink: () -> String?,
        onDismiss: () -> Unit,
        onClickGenerate: (forceRegenerate: Boolean) -> Unit,
        onClickDebugForm: (formLink: String) -> Unit,
    ) {
        NavigationBackHandler(
            state = rememberNavigationEventState(NavigationEventInfo.None),
            onBackCompleted = onDismiss,
        )

        var loading by remember(formLink()) { mutableStateOf(false) }

        @Suppress("SimplifyBooleanWithConstants")
        val isDebug =
            PlatformSpecificConfig.type == PlatformType.DESKTOP || LocalBuildConfig.current.isDebug
        AlertDialog(
            onDismissRequest = onDismiss,
            icon = if (formMetadata?.hasFormLink == true) {
                {
                    Icon(imageVector = Icons.Default.Warning, null)
                }
            } else null,
            title = { Text(stringResource(Res.string.alley_edit_artist_edit_form_link_title)) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // TODO: Surface errors
                    val formLink = formLink()
                    if (formLink == null) {
                        if (formMetadata?.hasFormLink == true) {
                            Text(stringResource(Res.string.alley_edit_artist_edit_form_link_description_exists))
                        } else {
                            Text(stringResource(Res.string.alley_edit_artist_edit_form_link_description))
                        }
                    } else {
                        Text(stringResource(Res.string.alley_edit_artist_edit_form_link_description_generated))
                        OutlinedTextField(value = formLink, onValueChange = {}, readOnly = true)

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            val clipboardManager = LocalClipboardManager.current
                            FilledTonalButton(onClick = {
                                try {
                                    clipboardManager.setText(AnnotatedString(formLink))
                                } catch (_: Throwable) {
                                }
                            }) {
                                Text(stringResource(Res.string.alley_edit_artist_edit_form_link_action_copy))
                            }
                            if (isDebug) {
                                val key =
                                    formLink.substringAfter("?${AlleyCryptography.ACCESS_KEY_PARAM}=")
                                FilledTonalButton(onClick = {
                                    ArtistFormAccessKey.setKey(key)
                                    onClickDebugForm(formLink)
                                    onDismiss()
                                }) {
                                    Text("Open form")
                                }
                                FilledTonalButton(onClick = {
                                    ArtistFormAccessKey.setKey(key.dropLast(10))
                                    onClickDebugForm(formLink)
                                    onDismiss()
                                }) {
                                    Text("Open broken form")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val hasFormLink = formMetadata?.hasFormLink == true
                val countdown by produceState(if (hasFormLink) 5 else 0, hasFormLink) {
                    if (hasFormLink) {
                        (4 downTo 0).forEach {
                            delay(1.seconds)
                            value = it
                        }
                    }
                }
                if (formLink() == null) {
                    TextButton(
                        onClick = {
                            if (!loading && (countdown <= 0 || isDebug)) {
                                val forceRegenerate = formMetadata?.hasFormLink == true
                                loading = true
                                onClickGenerate(forceRegenerate)
                            }
                        },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val textAlpha by animateFloatAsState(if (countdown <= 0) 1f else 0f)
                            Text(
                                text = stringResource(Res.string.alley_edit_artist_edit_form_link_action_generate),
                                modifier = Modifier.graphicsLayer { alpha = textAlpha }
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = countdown > 0,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                Text(countdown.toString())
                            }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = loading,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                InfiniteProgressIndicator()
                            }
                        }
                    }
                } else {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.alley_edit_artist_edit_form_link_action_cancel))
                    }
                }
            },
            dismissButton = if (formLink() == null) {
                {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.alley_edit_artist_edit_form_link_action_cancel))
                    }
                }
            } else null,
            properties = DialogProperties(dismissOnClickOutside = false),
        )
    }

    @Stable
    class State(
        val artistProgress: StateFlow<JobProgress<Unit>>,
        val initialArtist: StateFlow<ArtistDatabaseEntry.Impl?>,
        val previousYearData: StateFlow<ArtistPreviousYearData?>,
        val artistFormState: ArtistFormState,
        val formMetadata: StateFlow<FormMetadata?>,
        val formLink: StateFlow<String?>,
        val saveTaskState: TaskState<BackendRequest.ArtistSave.Response>,
        val sameArtistState: SameArtistPrompter.State,
        val deleteProgress: StateFlow<JobProgress<BackendRequest.ArtistDelete.Response>>,
    ) {
        data class FormMetadata(
            val hasPendingFormSubmission: Boolean,
            val hasFormLink: Boolean,
        )
    }
}
