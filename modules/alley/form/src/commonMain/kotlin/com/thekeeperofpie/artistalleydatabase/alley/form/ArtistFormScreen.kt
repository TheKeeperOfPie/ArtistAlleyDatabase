package com.thekeeperofpie.artistalleydatabase.alley.form

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_action_edit_images
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_edit_end_tables
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_edit_notes
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_edit_start_tables
import artistalleydatabase.modules.alley.form.generated.resources.Res
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_action_done
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_action_save_tooltip
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_booth_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_commissions_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_form_notes_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_header
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_instructions_header
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_name_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_notes_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_portfolio_links_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_social_links_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_store_links_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_summary_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_artist_title
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_catalog_error_megabytes
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_catalog_header
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_catalog_links_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_catalog_warning_adult_section
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_done_add_to_calendar_action
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_done_add_to_calendar_prompt
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_done_thanks_subtitle
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_done_thanks_title
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_done_update_action_edit
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_done_update_prompt
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_done_validation_text
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_error_saving_bad_fields
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_last_response_restored
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_notes
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_previous_year_action_confirm
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_previous_year_prompt
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_private_key_prompt_1
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_saved_changes
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rallies_action_add
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rallies_header
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_action_delete
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_action_restore
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_end_tables_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_links_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_name_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_notes_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_prize_limit_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_prize_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_start_tables_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_table_min_placeholder
import artistalleydatabase.modules.alley.form.generated.resources.alley_form_stamp_rally_tables_placeholder
import com.composeunstyled.rememberScrollbarState
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistTable
import com.thekeeperofpie.artistalleydatabase.alley.artist.details.ArtistVerificationDialogContent
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.ArtistForm
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.ArtistFormState
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.ArtistInferenceField
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.ArtistPreviousYearData
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.inference.MergeArtistPrompt
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.rememberBoothValidator
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormMergeBehavior
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImageUtils
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImagesEditScreen
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.PlatformImageCache
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.StampRallyForm
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.StampRallyFormState
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.StampRallySummaryRow
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.rememberErrorState
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ContentSavingBox
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.GenericExitDialog
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ScrollableSideBySide
import com.thekeeperofpie.artistalleydatabase.alley.edit.utils.PreventUnloadEffect
import com.thekeeperofpie.artistalleydatabase.alley.form.ArtistFormScreen.State.ErrorState
import com.thekeeperofpie.artistalleydatabase.alley.fullName
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistEntryDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.Booth
import com.thekeeperofpie.artistalleydatabase.alley.models.ImageUploadUtils
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.alley.shortName
import com.thekeeperofpie.artistalleydatabase.alley.ui.InfiniteProgressIndicator
import com.thekeeperofpie.artistalleydatabase.alley.utils.AlleyUtils
import com.thekeeperofpie.artistalleydatabase.entry.form.EntryForm2
import com.thekeeperofpie.artistalleydatabase.entry.form.EntryForm2.rememberFocusState
import com.thekeeperofpie.artistalleydatabase.entry.form.rememberLinkValidator
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.Delete
import com.thekeeperofpie.artistalleydatabase.icons.filled.DoneAll
import com.thekeeperofpie.artistalleydatabase.icons.filled.HandPackage
import com.thekeeperofpie.artistalleydatabase.icons.filled.RestoreFromTrash
import com.thekeeperofpie.artistalleydatabase.icons.filled.Start
import com.thekeeperofpie.artistalleydatabase.icons.filled.Warning
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils.asBytes
import com.thekeeperofpie.artistalleydatabase.utils.buildconfig.LocalBuildConfig
import com.thekeeperofpie.artistalleydatabase.utils_compose.ArrowBackIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.DisplayConstants
import com.thekeeperofpie.artistalleydatabase.utils_compose.LocalDateTimeFormatter
import com.thekeeperofpie.artistalleydatabase.utils_compose.TaskState
import com.thekeeperofpie.artistalleydatabase.utils_compose.ThemeAwareElevatedCard
import com.thekeeperofpie.artistalleydatabase.utils_compose.TooltipIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.TrailingDropdownIcon
import com.thekeeperofpie.artistalleydatabase.utils_compose.conditionally
import com.thekeeperofpie.artistalleydatabase.utils_compose.currentWindowSizeClass
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.NavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.rememberNavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.ComposeSaver
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.StateUtils
import com.thekeeperofpie.artistalleydatabase.utils_scrollbars.PrimaryVerticalScrollbar
import com.thekeeperofpie.artistalleydatabase.utils_theme.AlleyTheme
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.vinceglb.filekit.size
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant
import artistalleydatabase.modules.alley.edit.generated.resources.Res as AlleyEditRes

object ArtistFormScreen {

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        onClickBack: (force: Boolean) -> Unit,
        onClickEditImages: (displayName: String, NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit,
        viewModel: ArtistFormViewModel = assistedMetroViewModel<ArtistFormViewModel, ArtistFormViewModel.Factory> {
            create(
                dataYear = dataYear,
                savedStateHandle = it.createSavedStateHandle(),
            )
        },
    ) {
        LaunchedEffect(viewModel) {
            viewModel.initialize()
        }
        val seriesById by viewModel.tagAutocomplete.seriesByUuid.collectAsStateWithLifecycle()
        val merchById by viewModel.tagAutocomplete.merchByUuid.collectAsStateWithLifecycle()
        ArtistFormScreen(
            dataYear = dataYear,
            state = viewModel.state,
            seriesById = { seriesById },
            seriesPredictions = viewModel::seriesPredictions,
            merchById = { merchById },
            merchPredictions = viewModel::merchPredictions,
            tablePredictions = viewModel::tablePredictions,
            onClickBack = onClickBack,
            onClickDone = viewModel::onClickDone,
            onConfirmMerge = viewModel::onConfirmMerge,
            onClickEditAgain = viewModel::onClickEditAgain,
            onClickEditImages = onClickEditImages,
        )
    }

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        state: State,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        tablePredictions: (String) -> Flow<List<ArtistTable>>,
        onClickBack: (force: Boolean) -> Unit,
        onClickDone: () -> Unit,
        onConfirmMerge: (Map<ArtistInferenceField, Boolean>) -> Unit,
        onClickEditAgain: () -> Unit,
        onClickEditImages: (displayName: String, NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit,
    ) {
        val snackbarHostState = remember { SnackbarHostState() }
        val saveTaskState = state.saveTaskState
        LaunchedEffect(saveTaskState) {
            snapshotFlow { saveTaskState.lastError }
                .filterNotNull()
                .collectLatest {
                    snackbarHostState.showSnackbar(
                        message = it.message.toString(),
                        withDismissAction = true,
                        duration = SnackbarDuration.Indefinite,
                    )
                    saveTaskState.clearError()
                }
        }
        LaunchedEffect(saveTaskState) {
            snapshotFlow { saveTaskState.lastResult }
                .mapNotNull { it?.second }
                .collectLatest {
                    when (it) {
                        is State.SaveResult.ArtistSaveFailed -> {
                            snackbarHostState.showSnackbar(
                                message = it.errorMessage,
                                withDismissAction = true,
                                duration = SnackbarDuration.Indefinite,
                            )
                            saveTaskState.clearResult()
                        }
                        is State.SaveResult.ImageUploadFailed -> {
                            snackbarHostState.showSnackbar(
                                message = it.errorMessage,
                                withDismissAction = true,
                                duration = SnackbarDuration.Indefinite,
                            )
                            saveTaskState.clearResult()
                        }
                        State.SaveResult.Success -> {
                            snackbarHostState.showSnackbar(
                                message = getString(Res.string.alley_form_saved_changes),
                                duration = SnackbarDuration.Long,
                            )
                            saveTaskState.clearResult()
                        }
                    }
                }
        }

        val windowSizeClass = currentWindowSizeClass()
        val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
        val errorState = rememberErrorState(state.artistFormState)
        val progress = state.progress.collectAsStateWithLifecycle().value
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(
                                Res.string.alley_form_artist_title,
                                stringResource(dataYear.shortName),
                                state.artistFormState.info.name.value.text,
                            )
                        )
                    },
                    navigationIcon = { ArrowBackIconButton(onClick = { onClickBack(false) }) },
                    actions = {
                        if (progress == State.Progress.LOADED) {
                            val enabled = !errorState.hasAnyError
                            TooltipIconButton(
                                icon = Icons.Default.DoneAll,
                                tooltipText = stringResource(Res.string.alley_form_action_save_tooltip),
                                enabled = enabled,
                                onClick = onClickDone,
                            )
                        }
                    },
                    modifier = Modifier
                        .conditionally(!isExpanded, Modifier.widthIn(max = 960.dp))
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier.fillMaxWidth()
        ) { scaffoldPadding ->
            Box(Modifier.padding(scaffoldPadding)) {
                when (progress) {
                    State.Progress.LOADING ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            InfiniteProgressIndicator()
                        }
                    State.Progress.LOADED -> {
                        val initialArtist by state.initialArtist.collectAsStateWithLifecycle()
                        val initialRallies by state.initialRallies.collectAsStateWithLifecycle()
                        val initialFormDiff by state.initialFormDiff.collectAsStateWithLifecycle()
                        val previousYearEntry by state.previousYearData.collectAsStateWithLifecycle()
                        Form(
                            dataYear = dataYear,
                            saveTaskState = saveTaskState,
                            state = state,
                            errorState = errorState,
                            initialArtist = { initialArtist },
                            initialRallies = { initialRallies },
                            initialFormDiff = { initialFormDiff },
                            previousYearData = { previousYearEntry },
                            seriesById = seriesById,
                            seriesPredictions = seriesPredictions,
                            merchById = merchById,
                            merchPredictions = merchPredictions,
                            tablePredictions = tablePredictions,
                            onClickDone = onClickDone,
                            onConfirmMerge = onConfirmMerge,
                            onClickEditImages = onClickEditImages,
                        )

                        val errorMessage =
                            stringResource(Res.string.alley_form_error_saving_bad_fields)
                        GenericExitDialog(
                            onClickBack = { onClickBack(true) },
                            onClickSave = onClickDone,
                            saveErrorMessage = { errorMessage.takeIf { errorState.hasAnyError } },
                        )
                        PreventUnloadEffect()
                    }
                    State.Progress.BAD_AUTH -> PrivateKeyPrompt(
                        state = state,
                    )
                    State.Progress.DONE -> DonePrompt(dataYear, onClickEditAgain)
                }
            }
        }
    }

    @Composable
    private fun Form(
        dataYear: DataYear,
        state: State,
        errorState: ErrorState,
        initialArtist: () -> ArtistDatabaseEntry.Impl?,
        initialRallies: () -> List<StampRallyDatabaseEntry>,
        initialFormDiff: () -> ArtistEntryDiff?,
        previousYearData: () -> ArtistPreviousYearData?,
        saveTaskState: TaskState<State.SaveResult>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        tablePredictions: (String) -> Flow<List<ArtistTable>>,
        onClickDone: () -> Unit,
        onConfirmMerge: (Map<ArtistInferenceField, Boolean>) -> Unit,
        onClickEditImages: (displayName: String, NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        ContentSavingBox(
            saving = saveTaskState.isActive && saveTaskState.isManualTrigger,
            modifier = modifier
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                var showMerge by rememberSaveable { mutableStateOf(false) }

                Row {
                    val mergeList = remember {
                        movableContentOf {
                            previousYearData()?.let {
                                MergeArtistPrompt(
                                    previousYearData = it,
                                    onConfirmMerge = {
                                        onConfirmMerge(it)
                                        showMerge = false
                                    },
                                )
                            }
                        }
                    }

                    val previousYearData = previousYearData()
                    ScrollableSideBySide(
                        showSecondary = { showMerge && previousYearData != null },
                        primary = {
                            Column {
                                LastResponseHeader(initialFormDiff()?.timestamp)

                                if (previousYearData != null) {
                                    PreviousYearPrompt(onClickMerge = { showMerge = true })
                                }

                                InstructionsHeader()

                                CatalogSection(
                                    dataYear = dataYear,
                                    state = state.artistFormState,
                                    errorState = errorState,
                                    initialArtist = initialArtist,
                                    seriesById = seriesById,
                                    seriesPredictions = seriesPredictions,
                                    merchById = merchById,
                                    merchPredictions = merchPredictions,
                                    onClickEditImages = onClickEditImages,
                                )

                                HorizontalDivider()

                                ArtistForm(
                                    formState = state.artistFormState,
                                    errorState = errorState,
                                    initialArtist = initialArtist,
                                    initialFormDiff = initialFormDiff,
                                    seriesById = seriesById,
                                    seriesPredictions = seriesPredictions,
                                    merchById = merchById,
                                    merchPredictions = merchPredictions,
                                )

                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider()

                                if (dataYear.hasRallies) {
                                    StampRallySection(
                                        dataYear = dataYear,
                                        state = state,
                                        initialRallies = initialRallies,
                                        seriesById = seriesById,
                                        seriesPredictions = seriesPredictions,
                                        merchById = merchById,
                                        merchPredictions = merchPredictions,
                                        tablePredictions = tablePredictions,
                                        onClickEditImages = onClickEditImages,
                                        modifier = modifier,
                                    )
                                }

                                Spacer(Modifier.height(16.dp))

                                FilledTonalButton(
                                    onClick = onClickDone,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(stringResource(Res.string.alley_form_action_done))
                                }
                            }
                        },
                        secondary = { mergeList() },
                        secondaryExpanded = { mergeList() },
                    )
                }
            }
        }
    }

    private fun newStampRallyFormState(state: State) = StampRallyFormState().apply {
        val booth =
            state.artistFormState.info.booth.value.text.toString()
        if (booth.isNotBlank()) {
            tables += ArtistTable(booth = booth, name = null)
        }
    }

    @Composable
    private fun ArtistForm(
        formState: State.FormState,
        errorState: ErrorState,
        initialArtist: () -> ArtistDatabaseEntry.Impl?,
        initialFormDiff: () -> ArtistEntryDiff?,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
    ) {
        val focusState = rememberFocusState(
            listOfNotNull(
                formState.info.booth,
                formState.info.name,
                formState.info.summary,
                formState.links.stateSocialLinks,
                formState.links.stateStoreLinks,
                formState.links.statePortfolioLinks,
                formState.links.stateCommissions,
                formState.series.stateInferred,
                formState.series.stateConfirmed,
                formState.merch.stateInferred,
                formState.merch.stateConfirmed,
                formState.notes,
                formState.formNotes,
            )
        )

        ArtistForm(
            initialArtist = initialArtist,
            focusState = focusState,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                this@ArtistForm.ProfileImageSection(
                    image = { formState.profileImage },
                    onImageSelected = { formState.profileImage = it },
                )

                Text(
                    text = stringResource(Res.string.alley_form_artist_header),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
            }
            BoothSection(
                state = formState.info.booth,
                label = { Text(stringResource(Res.string.alley_form_artist_booth_placeholder)) },
                errorText = errorState.boothErrorMessage,
            )
            NameSection(
                state = formState.info.name,
                label = { Text(stringResource(Res.string.alley_form_artist_name_placeholder)) },
            )
            SummarySection(
                state = formState.info.summary,
                label = { Text(stringResource(Res.string.alley_form_artist_summary_placeholder)) },
            )
            Spacer(Modifier.height(12.dp))
            PasteLinkSection(formState.links)
            SocialLinksSection(
                state = formState.links.stateSocialLinks,
                links = formState.links.socialLinks,
                label = { Text(stringResource(Res.string.alley_form_artist_social_links_placeholder)) },
                pendingErrorMessage = errorState.socialLinksErrorMessage,
            )
            StoreLinksSection(
                state = formState.links.stateStoreLinks,
                storeLinks = formState.links.storeLinks,
                label = { Text(stringResource(Res.string.alley_form_artist_store_links_placeholder)) },
                pendingErrorMessage = errorState.storeLinksErrorMessage,
            )
            PortfolioLinksSection(
                state = formState.links.statePortfolioLinks,
                portfolioLinks = formState.links.portfolioLinks,
                label = { Text(stringResource(Res.string.alley_form_artist_portfolio_links_placeholder)) },
                pendingErrorMessage = errorState.portfolioLinksErrorMessage,
            )
            CommissionsSection(
                state = formState.links.stateCommissions,
                commissions = formState.links.commissions,
                label = { Text(stringResource(Res.string.alley_form_artist_commissions_placeholder)) },
            )

            SeriesInferredSection(
                state = formState.series.stateInferred,
                inferred = formState.series.inferred,
                seriesById = seriesById,
                seriesPredictions = seriesPredictions,
                initiallyHide = false,
                showUnknownIndicator = false,
            )

            MerchInferredSection(
                state = formState.merch.stateInferred,
                inferred = formState.merch.inferred,
                merchById = merchById,
                merchPredictions = merchPredictions,
                initiallyHide = false,
                showUnknownIndicator = false,
            )

            NotesSection(
                state = formState.notes,
                initialValue = this@ArtistForm.initialArtist?.notes,
                label = { Text(stringResource(Res.string.alley_form_artist_notes_placeholder)) },
            )
            NotesSection(
                state = formState.formNotes,
                initialValue = initialFormDiff()?.notes,
                header = Res.string.alley_form_notes,
                label = { Text(stringResource(Res.string.alley_form_artist_form_notes_placeholder)) },
            )
        }
    }

    @Composable
    private fun StampRallySection(
        dataYear: DataYear,
        state: State,
        initialRallies: () -> List<StampRallyDatabaseEntry>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: suspend (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: suspend (String) -> Flow<List<MerchInput>>,
        tablePredictions: suspend (String) -> Flow<List<ArtistTable>>,
        onClickEditImages: (displayName: String, NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        Column(modifier = modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.alley_form_stamp_rallies_header),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )

                if (state.stampRallyStates.size < StampRallyDatabaseEntry.MAX_STAMP_RALLIES) {
                    FilledTonalButton(
                        onClick = {
                            state.stampRallyStates += newStampRallyFormState(
                                state
                            )
                        },
                    ) {
                        Text(stringResource(Res.string.alley_form_stamp_rallies_action_add))
                    }
                }
            }

            StampRallyForms(
                dataYear = dataYear,
                state = state,
                initialRallies = initialRallies,
                seriesById = seriesById,
                seriesPredictions = seriesPredictions,
                merchById = merchById,
                merchPredictions = merchPredictions,
                tablePredictions = tablePredictions,
                onClickEditImages = onClickEditImages,
            )

            if (state.stampRallyStates.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
            }

            HorizontalDivider()
        }
    }

    @Composable
    private fun StampRallyForms(
        dataYear: DataYear,
        state: State,
        initialRallies: () -> List<StampRallyDatabaseEntry>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: suspend (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: suspend (String) -> Flow<List<MerchInput>>,
        tablePredictions: suspend (String) -> Flow<List<ArtistTable>>,
        onClickEditImages: (displayName: String, NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            state.stampRallyStates.forEach { formState ->
                var expanded by rememberSaveable { mutableStateOf(false) }
                ThemeAwareElevatedCard {
                    val errorState = key(formState) { rememberErrorState(formState) }
                    val focusState = key(formState) {
                        rememberFocusState(
                            listOf(
                                formState.fandom,
                                formState.stateTables,
                                formState.stateLinks,
                                formState.tableMin,
                                formState.prize,
                                formState.prizeLimit,
                                formState.stateSeries,
                                formState.stateMerch,
                                formState.notes,
                            )
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { expanded = !expanded }
                        ) {
                            val edited by remember {
                                derivedStateOf {
                                    // TODO: Is this too expensive?
                                    val before = initialRallies().find {
                                        it.id == formState.editorState.id.value.text.toString()
                                    }
                                    val captured = formState.captureDatabaseEntry(dataYear)
                                    val after = captured.second.copy(
                                        images = captured.first.map { it.toCatalogImage() }
                                    )
                                    StampRallyDatabaseEntry.hasChanged(before, after)
                                }
                            }

                            CompositionLocalProvider(
                                LocalContentColor provides when {
                                    formState.editorState.deleted -> AlleyTheme.colorScheme.negative
                                    edited -> AlleyTheme.colorScheme.positive
                                    else -> LocalContentColor.current
                                }
                            ) {
                                val booth =
                                    formState.tables.toList()
                                        .firstOrNull()?.booth?.ifBlank { null }
                                        ?: formState.stateTables.value.text.toString()
                                StampRallySummaryRow(
                                    stampRallyId = formState.editorState.id.value.text.toString(),
                                    fandom = formState.fandom.value.text.toString(),
                                    hostTable = booth,
                                    tables = formState.tables.map { it.booth },
                                    series = formState.series
                                        .plus(
                                            formState.stateSeries.value.text.toString()
                                                .ifBlank { null }
                                                ?.let { SeriesInput.Custom(it) }
                                        )
                                        .filterNotNull(),
                                    modifier = Modifier.weight(1f)
                                        .alpha(if (formState.editorState.deleted) 0.35f else 1f)
                                )
                            }

                            TooltipIconButton(
                                icon = if (formState.editorState.deleted) {
                                    Icons.Default.RestoreFromTrash
                                } else {
                                    Icons.Default.Delete
                                },
                                tooltipText = stringResource(
                                    if (formState.editorState.deleted) {
                                        Res.string.alley_form_stamp_rally_action_restore
                                    } else {
                                        Res.string.alley_form_stamp_rally_action_delete
                                    }
                                ),
                                onClick = {
                                    if (formState.editorState.deleted) {
                                        formState.editorState.deleted = false
                                    } else {
                                        val [images, entry] =
                                            formState.captureDatabaseEntry(dataYear)
                                        // If deleting an empty rally, just remove from list
                                        if (images.isEmpty() &&
                                            entry == newStampRallyFormState(state)
                                                .captureDatabaseEntry(dataYear)
                                                .second
                                        ) {
                                            state.stampRallyStates -= formState
                                        } else {
                                            formState.editorState.deleted = true
                                        }
                                    }
                                },
                            )

                            if (!formState.editorState.deleted) {
                                TrailingDropdownIcon(
                                    expanded = expanded,
                                    contentDescription = null,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        if (!formState.editorState.deleted && expanded) {
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                            StampRallyForm(
                                state = formState,
                                errorState = errorState,
                                focusState = focusState,
                                initialStampRally = {
                                    initialRallies().find {
                                        it.id == formState.editorState.id.value.text.toString()
                                    }
                                },
                                seriesById = seriesById,
                                seriesPredictions = seriesPredictions,
                                merchById = merchById,
                                merchPredictions = merchPredictions,
                                tablePredictions = tablePredictions,
                            ) {
                                val requestKey =
                                    rememberNavigationRequestKey(ImagesEditScreen.REQUEST_KEY)
                                ImagesSection(
                                    images = formState.images,
                                    requestKey = requestKey,
                                    onClickEditImages = {
                                        onClickEditImages(
                                            formState.fandom.value.text.toString(),
                                            requestKey,
                                            formState.images.toList(),
                                        )
                                    },
                                )
                                FandomSection(
                                    state = formState.fandom,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_name_placeholder)) },
                                )
                                TablesSection(
                                    state = formState.stateTables,
                                    tables = formState.tables,
                                    predictions = tablePredictions,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_tables_placeholder)) },
                                )
                                TableCheckboxesSection(
                                    state = formState.stateStartTables,
                                    tables = formState.tables,
                                    selectedTables = formState.startTables,
                                    icon = Icons.Filled.Start,
                                    title = AlleyEditRes.string.alley_edit_stamp_rally_edit_start_tables,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_start_tables_placeholder)) },
                                )
                                TableCheckboxesSection(
                                    state = formState.stateEndTables,
                                    tables = formState.tables,
                                    selectedTables = formState.endTables,
                                    icon = Icons.Filled.HandPackage,
                                    title = AlleyEditRes.string.alley_edit_stamp_rally_edit_end_tables,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_end_tables_placeholder)) },
                                )
                                LinksSection(
                                    state = formState.stateLinks,
                                    links = formState.links,
                                    pendingErrorMessage = errorState.linksErrorMessage,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_links_placeholder)) },
                                )
                                TableMinSection(
                                    state = formState.tableMin,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_table_min_placeholder)) },
                                )
                                PrizeSection(
                                    state = formState.prize,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_prize_placeholder)) },
                                )
                                PrizeLimitSection(
                                    state = formState.prizeLimit,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_prize_limit_placeholder)) },
                                )
                                PrizeMerchSection(
                                    formState.statePrizeMerch,
                                    formState.prizeMerch,
                                    merchById,
                                    merchPredictions
                                )
                                SeriesSection(
                                    state = formState.stateSeries,
                                    series = formState.series,
                                    seriesById = seriesById,
                                    seriesPredictions = seriesPredictions,
                                    showUnknownIndicator = false,
                                )
                                MerchSection(
                                    formState.stateMerch,
                                    formState.merch,
                                    merchById,
                                    merchPredictions
                                )
                                NotesSection(
                                    state = formState.notes,
                                    initialValue = this.initialStampRally?.notes,
                                    header = AlleyEditRes.string.alley_edit_stamp_rally_edit_notes,
                                    label = { Text(stringResource(Res.string.alley_form_stamp_rally_notes_placeholder)) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun LastResponseHeader(timestamp: Instant?) {
        if (timestamp != null) {
            val dateTimeFormatter = LocalDateTimeFormatter.current
            val dateTimeText = remember(dateTimeFormatter, timestamp) {
                dateTimeFormatter.formatDateTime(timestamp)
            }

            OutlinedCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(
                        Res.string.alley_form_last_response_restored,
                        dateTimeText,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }

    @Composable
    private fun PrivateKeyPrompt(state: State) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            val scrollState = rememberScrollState()
            val scrollbarState = rememberScrollbarState(scrollState)
            OutlinedCard(modifier = Modifier.widthIn(max = DisplayConstants.DETAILS_CONTENT_WIDTH)) {
                Box {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.verticalScroll(scrollState)
                            .padding(start = 24.dp, end = 48.dp, top = 24.dp, bottom = 24.dp)
                    ) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            Text(
                                text = stringResource(Res.string.alley_form_private_key_prompt_1),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        ArtistVerificationDialogContent(state.artistFormState.info.booth,)
                    }
                    Box(modifier = Modifier.matchParentSize()) {
                        PrimaryVerticalScrollbar(
                            scrollbarState = scrollbarState,
                            modifier = Modifier.align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }
    }

    @Stable
    @Composable
    private fun rememberErrorState(state: State.FormState): ErrorState {
        val boothErrorMessage by rememberBoothValidator(state.info.booth)
        val socialLinksErrorMessage by rememberLinkValidator(state.links.stateSocialLinks)
        val storeLinksErrorMessage by rememberLinkValidator(state.links.stateStoreLinks)
        val portfolioLinksErrorMessage by rememberLinkValidator(state.links.statePortfolioLinks)
        val catalogLinksErrorMessage by rememberLinkValidator(state.links.stateCatalogLinks)
        return ErrorState(
            boothErrorMessage = { boothErrorMessage },
            socialLinksErrorMessage = { socialLinksErrorMessage },
            storeLinksErrorMessage = { storeLinksErrorMessage },
            portfolioLinksErrorMessage = { portfolioLinksErrorMessage },
            catalogLinksErrorMessage = { catalogLinksErrorMessage },
        )
    }

    @Composable
    private fun PreviousYearPrompt(onClickMerge: () -> Unit) {
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.alley_form_previous_year_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(weight = 1f)
                )
                FilledTonalButton(onClick = onClickMerge) {
                    Text(stringResource(Res.string.alley_form_previous_year_action_confirm))
                }
            }
        }
    }

    @Composable
    private fun InstructionsHeader() {
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
        ) {
            Text(
                text = stringResource(Res.string.alley_form_artist_instructions_header),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }

    @Composable
    private fun DonePrompt(dataYear: DataYear, onClickEditAgain: () -> Unit) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            OutlinedCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = stringResource(Res.string.alley_form_done_thanks_title),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                    Text(
                        text = stringResource(
                            Res.string.alley_form_done_thanks_subtitle,
                            stringResource(dataYear.shortName)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(
                            Res.string.alley_form_done_validation_text,
                            AlleyUtils.primaryContactDiscordUsername,
                        ),
                        textAlign = TextAlign.Center,
                    )

                    val showCalendarAction = remember(dataYear) {
                        FormUtils.showCalendarAction(dataYear)
                    }
                    if (showCalendarAction) {
                        Text(
                            text = stringResource(Res.string.alley_form_done_add_to_calendar_prompt),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }

                    val conventionName = stringResource(dataYear.fullName)
                    val encryptedFormLink by produceState<String?>(null) {
                        value = FormUtils.generateEncryptedFormLink()
                    }

                    if (showCalendarAction) {
                        val uriHandler = LocalUriHandler.current
                        FilledTonalButton(
                            enabled = encryptedFormLink != null,
                            onClick = {
                                val link = encryptedFormLink ?: return@FilledTonalButton
                                uriHandler.openUri(
                                    FormUtils.generateAddToCalendarLink(
                                        dataYear = dataYear,
                                        conventionName = conventionName,
                                        encryptedFormLink = link,
                                    )
                                )
                            },
                        ) {
                            Text(stringResource(Res.string.alley_form_done_add_to_calendar_action))
                        }
                    }

                    Text(
                        text = stringResource(Res.string.alley_form_done_update_prompt),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    FilledTonalButton(onClick = onClickEditAgain) {
                        Text(stringResource(Res.string.alley_form_done_update_action_edit))
                    }
                }
            }
        }
    }

    @Composable
    private fun CatalogSection(
        dataYear: DataYear,
        state: State.FormState,
        errorState: ErrorState,
        initialArtist: () -> ArtistDatabaseEntry.Impl?,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        onClickEditImages: (displayName: String, NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit,
    ) {
        Column {
            val requestKey = rememberNavigationRequestKey(ImagesEditScreen.REQUEST_KEY)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                    Text(
                        text = stringResource(Res.string.alley_form_catalog_header),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    val showAdultSectionWarning by remember(dataYear, state) {
                        derivedStateOf {
                            if (dataYear != DataYear.ANIME_EXPO_2026) return@derivedStateOf false
                            Booth.fromStringOrNull(state.info.booth.value.text.toString())
                                ?.letters in setOf("U", "V")
                        }
                    }
                    if (showAdultSectionWarning) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )

                                Text(
                                    text = stringResource(Res.string.alley_form_catalog_warning_adult_section),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }

                    val buildConfig = LocalBuildConfig.current
                    val showError by remember {
                        derivedStateOf {
                            val images = state.images.toList()
                            images.size > ImageUploadUtils.maxArtistUploadCount(buildConfig.isDebug) || images.any {
                                it is EditImage.LocalImage && PlatformImageCache[it.key]?.size()
                                    ?.asBytes()
                                    ?.let { it > ImageUtils.maxUploadSize(buildConfig.isDebug) } == true
                            }
                        }
                    }
                    if (showError) {
                        Text(
                            text = stringResource(
                                Res.string.alley_form_catalog_error_megabytes,
                                ImageUploadUtils.maxArtistUploadCount(buildConfig.isDebug),
                                ImageUtils.maxUploadSize(buildConfig.isDebug).inWholeMegabytes,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                if (state.images.isNotEmpty()) {
                    FilledTonalButton(
                        onClick = {
                            onClickEditImages(
                                state.info.booth.value.text.toString(),
                                requestKey,
                                state.images.toList(),
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            stringResource(AlleyEditRes.string.alley_edit_artist_action_edit_images)
                        )
                    }
                }
            }

            val focusState = rememberFocusState(
                listOf(
                    state.links.stateCatalogLinks,
                    state.series.stateConfirmed,
                    state.merch.stateConfirmed,
                )
            )

            ArtistForm(
                initialArtist = initialArtist,
                focusState = focusState,
            ) {
                ImagesSection(
                    images = state.images,
                    requestKey = requestKey,
                    onClickEditImages = {
                        onClickEditImages(
                            state.info.booth.value.text.toString(),
                            requestKey,
                            state.images.toList(),
                        )
                    }.takeIf { state.images.isEmpty() },
                )

                if (state.images.isNotEmpty()) {
                    CatalogLinksSection(
                        state = state.links.stateCatalogLinks,
                        catalogLinks = state.links.catalogLinks,
                        label = { Text(stringResource(Res.string.alley_form_catalog_links_placeholder)) },
                        pendingErrorMessage = errorState.catalogLinksErrorMessage,
                    )
                    SeriesConfirmedSection(
                        state = state.series.stateConfirmed,
                        confirmed = state.series.confirmed,
                        seriesById = seriesById,
                        seriesPredictions = seriesPredictions,
                        showUnknownIndicator = false,
                    )
                    MerchConfirmedSection(
                        state = state.merch.stateConfirmed,
                        confirmed = state.merch.confirmed,
                        merchById = merchById,
                        merchPredictions = merchPredictions,
                        showUnknownIndicator = false,
                    )
                }
            }
        }
    }

    @Stable
    class State(
        val initialArtist: StateFlow<ArtistDatabaseEntry.Impl?>,
        val initialRallies: StateFlow<List<StampRallyDatabaseEntry>>,
        val initialFormDiff: StateFlow<ArtistEntryDiff?>,
        val previousYearData: StateFlow<ArtistPreviousYearData?>,
        val progress: StateFlow<Progress>,
        val stampRallyStates: SnapshotStateList<StampRallyFormState>,
        val artistFormState: FormState,
        val saveTaskState: TaskState<SaveResult>,
    ) {
        fun applyDatabaseEntry(
            artist: ArtistDatabaseEntry.Impl,
            seriesById: Map<SeriesId, SeriesInfo>,
            merchById: Map<MerchId, MerchInfo>,
            mergeBehavior: FormMergeBehavior,
        ) = apply {
            artistFormState.info.applyValues(
                booth = artist.booth,
                name = artist.name,
                summary = artist.summary,
                notes = artist.notes,
                mergeBehavior = mergeBehavior,
            )

            artistFormState.links.applyRawValues(
                socialLinks = artist.socialLinks,
                storeLinks = artist.storeLinks,
                portfolioLinks = artist.portfolioLinks,
                catalogLinks = artist.catalogLinks,
                commissions = artist.commissions,
                mergeBehavior = mergeBehavior,
            )

            artistFormState.series.applyValues(
                inferred = artist.seriesInferred,
                inferredIds = artist.seriesInferredIds,
                confirmed = artist.seriesConfirmed,
                confirmedIds = artist.seriesConfirmedIds,
                seriesById = seriesById,
                mergeBehavior = mergeBehavior,
            )
            artistFormState.merch.applyValues(
                inferred = artist.merchInferred,
                inferredIds = artist.merchInferredIds,
                confirmed = artist.merchConfirmed,
                confirmedIds = artist.merchConfirmedIds,
                merchById = merchById,
                mergeBehavior = mergeBehavior,
            )
        }

        fun captureDatabaseEntry(
            artist: ArtistDatabaseEntry.Impl,
        ): ArtistFormState.CapturedState {
            val (booth, name, summary, notes) = artistFormState.info.captureValues()
            val (socialLinks, storeLinks, portfolioLinks, catalogLinks, commissions) = artistFormState.links.captureValues()

            val [seriesInferred, seriesConfirmed] = artistFormState.series.captureValues()
            val [merchInferred, merchConfirmed] = artistFormState.merch.captureValues()

            val profileImage = artistFormState.profileImage
            val images = artistFormState.images.toList()
            return ArtistFormState.CapturedState(
                profileImage = profileImage,
                images = images,
                artist = artist.copy(
                    booth = booth,
                    name = name,
                    summary = summary,
                    socialLinks = socialLinks,
                    storeLinks = storeLinks,
                    portfolioLinks = portfolioLinks,
                    catalogLinks = catalogLinks,
                    notes = notes,
                    commissions = commissions,
                    seriesInferred = seriesInferred.map {
                        when (it) {
                            is SeriesInput.Custom -> it.value
                            is SeriesInput.Series -> it.info.seriesId.legacyId
                        }
                    },
                    seriesInferredIds = seriesInferred.filterIsInstance<SeriesInput.Series>()
                        .map { it.info.seriesId },
                    seriesConfirmed = seriesConfirmed.map {
                        when (it) {
                            is SeriesInput.Custom -> it.value
                            is SeriesInput.Series -> it.info.seriesId.legacyId
                        }
                    },
                    seriesConfirmedIds = seriesConfirmed.filterIsInstance<SeriesInput.Series>()
                        .map { it.info.seriesId },
                    merchInferred = merchInferred.map {
                        when (it) {
                            is MerchInput.Custom -> it.value
                            is MerchInput.Merch -> it.info.merchId.legacyId
                        }
                    },
                    merchInferredIds = merchInferred.filterIsInstance<MerchInput.Merch>()
                        .map { it.info.merchId },
                    merchConfirmed = merchConfirmed.map {
                        when (it) {
                            is MerchInput.Custom -> it.value
                            is MerchInput.Merch -> it.info.merchId.legacyId
                        }
                    },
                    merchConfirmedIds = merchConfirmed.filterIsInstance<MerchInput.Merch>()
                        .map { it.info.merchId },
                ),
            )
        }

        @Serializable
        enum class Progress {
            LOADING, LOADED, BAD_AUTH, DONE,
        }

        @Serializable
        sealed interface SaveResult {
            @Serializable
            data object Success : SaveResult

            @Serializable
            data class ImageUploadFailed(val errorMessage: String) : SaveResult

            @Serializable
            data class ArtistSaveFailed(val errorMessage: String) : SaveResult
        }

        @Stable
        class FormState(
            profileImage: EditImage? = null,
            val images: SnapshotStateList<EditImage> = SnapshotStateList(),
            val info: ArtistFormState.InfoState = ArtistFormState.InfoState(),
            val links: ArtistFormState.LinksState = ArtistFormState.LinksState(),
            val series: ArtistFormState.SeriesState = ArtistFormState.SeriesState(),
            val merch: ArtistFormState.MerchState = ArtistFormState.MerchState(),
            val notes: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
            val formNotes: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        ) {
            var profileImage by mutableStateOf(profileImage)

            object Saver : ComposeSaver<FormState, List<Any?>> {
                override fun SaverScope.save(value: FormState) = listOf(
                    with(StateUtils.nullableJsonSaver<EditImage>()) { save(value.profileImage) },
                    with(StateUtils.snapshotListJsonSaver<EditImage>()) { save(value.images) },
                    with(ArtistFormState.InfoState.Saver) { save(value.info) },
                    with(ArtistFormState.LinksState.Saver) { save(value.links) },
                    with(ArtistFormState.SeriesState.Saver) { save(value.series) },
                    with(ArtistFormState.MerchState.Saver) { save(value.merch) },
                    with(EntryForm2.SingleTextState.Saver) { save(value.notes) },
                    with(EntryForm2.SingleTextState.Saver) { save(value.formNotes) },
                )

                @Suppress("UNCHECKED_CAST")
                override fun restore(value: List<Any?>) = FormState(
                    profileImage = with(StateUtils.nullableJsonSaver<EditImage>()) {
                        (value[0] as? String)?.let {
                            restore(
                                it
                            )
                        }
                    },
                    images = with(StateUtils.snapshotListJsonSaver<EditImage>()) { restore(value[1] as String) },
                    info = with(ArtistFormState.InfoState.Saver) { restore(value[2] as List<Any>) },
                    links = with(ArtistFormState.LinksState.Saver) { restore(value[3] as List<Any>) },
                    series = with(ArtistFormState.SeriesState.Saver) { restore(value[4] as List<Any>) },
                    merch = with(ArtistFormState.MerchState.Saver) { restore(value[5] as List<Any>) },
                    notes = with(EntryForm2.SingleTextState.Saver) { restore(value[6]!!) },
                    formNotes = with(EntryForm2.SingleTextState.Saver) { restore(value[7]!!) },
                )
            }
        }

        @Stable
        class ErrorState(
            val boothErrorMessage: () -> String?,
            val socialLinksErrorMessage: () -> String?,
            val storeLinksErrorMessage: () -> String?,
            val portfolioLinksErrorMessage: () -> String?,
            val catalogLinksErrorMessage: () -> String?,
        ) {
            val hasAnyError by derivedStateOf {
                boothErrorMessage() != null ||
                        socialLinksErrorMessage() != null ||
                        storeLinksErrorMessage() != null ||
                        portfolioLinksErrorMessage() != null ||
                        catalogLinksErrorMessage() != null
            }
        }
    }
}
