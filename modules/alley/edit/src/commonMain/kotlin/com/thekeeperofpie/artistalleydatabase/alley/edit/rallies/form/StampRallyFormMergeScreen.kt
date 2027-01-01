package com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import artistalleydatabase.modules.alley.edit.generated.resources.Res
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_action_save_and_edit
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_end_tables
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_fandom
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_images
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_merch
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_notes
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_prize
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_prize_limit
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_prize_merch
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_series
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_start_tables
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_table_min
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_field_label_tables
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_form_merge_action_save
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_form_merge_delete_action_confirm
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_form_merge_delete_prompt
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_form_merge_outdated
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_form_merge_timestamp_prefix
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_form_merge_title_fandom
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_stamp_rally_form_merge_title_host_table_fandom
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistTable
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormMergeBehavior
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImageUtils
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.StampRalliesInferred
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.StampRallyForm
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.StampRallyFormState
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.StampRallyInference
import com.thekeeperofpie.artistalleydatabase.alley.edit.rallies.rememberErrorState
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ContentSavingBox
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ScrollableSideBySide
import com.thekeeperofpie.artistalleydatabase.alley.models.ListDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyEntryDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.network.BackendRequest
import com.thekeeperofpie.artistalleydatabase.alley.shortName
import com.thekeeperofpie.artistalleydatabase.alley.ui.InfiniteProgressIndicator
import com.thekeeperofpie.artistalleydatabase.alley.ui.theme.AlleyTheme
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.Save
import com.thekeeperofpie.artistalleydatabase.icons.filled.SaveAs
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TableMin
import com.thekeeperofpie.artistalleydatabase.utils.buildconfig.LocalBuildConfig
import com.thekeeperofpie.artistalleydatabase.utils_compose.ArrowBackIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.DisplayConstants
import com.thekeeperofpie.artistalleydatabase.utils_compose.GenericTaskErrorEffect
import com.thekeeperofpie.artistalleydatabase.utils_compose.LocalDateTimeFormatter
import com.thekeeperofpie.artistalleydatabase.utils_compose.TooltipIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.LocalNavigationResults
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.NavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.replaceAll
import com.thekeeperofpie.artistalleydatabase.utils_theme.AlleyTheme
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal object StampRallyFormMergeScreen {

    val REQUEST_KEY = NavigationRequestKey<Unit>("ArtistFormMergeScreen")

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        artistId: Uuid,
        stampRallyId: String,
        onClickBack: (force: Boolean) -> Unit,
        onClickBackAndEdit: (stampRallyId: Uuid) -> Unit,
        viewModel: StampRallyFormMergeViewModel = assistedMetroViewModel<StampRallyFormMergeViewModel, StampRallyFormMergeViewModel.Factory> {
            create(
                dataYear = dataYear,
                artistId = artistId,
                stampRallyId = stampRallyId,
                savedStateHandle = it.createSavedStateHandle(),
            )
        },
    ) {
        val stampRallyWithFormEntry by viewModel.entry.collectAsStateWithLifecycle()
        val seriesById by viewModel.tagAutocomplete.seriesByUuid.collectAsStateWithLifecycle()
        val merchById by viewModel.tagAutocomplete.merchByUuid.collectAsStateWithLifecycle()
        val tablesByBooth by viewModel.tablesByBooth.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val saveTaskState = viewModel.saveTaskState
        val deleteTaskState = viewModel.deleteTaskState
        StampRallyFormMergeScreen(
            dataYear = dataYear,
            stampRallyId = stampRallyId,
            snackbarHostState = snackbarHostState,
            entry = { stampRallyWithFormEntry?.run { stampRally to formDiff } },
            saving = {
                saveTaskState.showBlockingLoadingIndicator ||
                        deleteTaskState.showBlockingLoadingIndicator
            },
            seriesById = { seriesById },
            merchById = { merchById },
            tablesByBooth = { tablesByBooth },
            inferRallies = viewModel::inferRallies,
            onClickBack = onClickBack,
            onClickSave = { images, updated ->
                viewModel.onClickSave(
                    images = images,
                    updated = updated,
                    openEditAfter = false,
                )
            },
            onClickSaveAndEdit = { images, updated ->
                viewModel.onClickSave(
                    images = images,
                    updated = updated,
                    openEditAfter = true,
                )
            },
            onConfirmDelete = viewModel::onConfirmDelete,
        )

        GenericTaskErrorEffect(saveTaskState, snackbarHostState)
        GenericTaskErrorEffect(deleteTaskState, snackbarHostState)

        val navigationResults = LocalNavigationResults.current
        LaunchedEffect(navigationResults, saveTaskState) {
            snapshotFlow { saveTaskState.lastResult }
                .filterNotNull()
                .collectLatest { [_, pair] ->
                    val [result, rallyId] = pair
                    when (result) {
                        is BackendRequest.StampRallyCommitForm.Response.Failed -> {
                            snackbarHostState.showSnackbar(message = result.errorMessage)
                            saveTaskState.clearResult()
                        }
                        is BackendRequest.StampRallyCommitForm.Response.Outdated -> {
                            snackbarHostState.showSnackbar(message = getString(Res.string.alley_edit_stamp_rally_form_merge_outdated))
                            saveTaskState.clearResult()
                        }
                        is BackendRequest.StampRallyCommitForm.Response.Success -> {
                            saveTaskState.clearResult()
                            navigationResults[REQUEST_KEY] = Unit
                            if (rallyId == null) {
                                onClickBack(true)
                            } else {
                                onClickBackAndEdit(rallyId)
                            }
                        }
                    }
                }
        }
        LaunchedEffect(navigationResults, deleteTaskState) {
            snapshotFlow { deleteTaskState.lastResult }
                .filterNotNull()
                .collectLatest { (_, result) ->
                    when (result) {
                        is BackendRequest.StampRallyDeleteFromForm.Response.Failed -> {
                            snackbarHostState.showSnackbar(message = result.errorMessage)
                            deleteTaskState.clearResult()
                        }
                        is BackendRequest.StampRallyDeleteFromForm.Response.Outdated -> {
                            snackbarHostState.showSnackbar(message = getString(Res.string.alley_edit_stamp_rally_form_merge_outdated))
                            deleteTaskState.clearResult()
                        }
                        is BackendRequest.StampRallyDeleteFromForm.Response.Success -> {
                            deleteTaskState.clearResult()
                            navigationResults[REQUEST_KEY] = Unit
                            onClickBack(true)
                        }
                    }
                }
        }
    }

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        stampRallyId: String,
        snackbarHostState: SnackbarHostState,
        entry: () -> Pair<StampRallyDatabaseEntry?, StampRallyEntryDiff>?,
        saving: () -> Boolean,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        merchById: () -> Map<MerchId, MerchInfo>,
        tablesByBooth: () -> Map<String, ArtistTable>,
        inferRallies: (List<String>, List<SeriesId>) -> Flow<StampRallyInference.Output>,
        onClickBack: (force: Boolean) -> Unit,
        onClickSave: (List<EditImage>, StampRallyDatabaseEntry) -> Unit,
        onClickSaveAndEdit: (List<EditImage>, StampRallyDatabaseEntry) -> Unit,
        onConfirmDelete: (() -> Unit)?,
    ) {
        val buildConfig = LocalBuildConfig.current
        val entry = entry()
        val initialStampRally = entry()?.first
        val formDiff = entry()?.second
        val fieldState = rememberFieldState(formDiff)
        val seriesByIdMap = seriesById()
        val merchByIdMap = merchById()
        val tablesByBoothMap = tablesByBooth()
        val stampRallyFormState by remember(buildConfig, entry, fieldState, seriesByIdMap, merchByIdMap) {
            derivedStateOf {
                formDiff ?: return@derivedStateOf null
                fieldState.applyChanges(
                    isDebug = buildConfig.isDebug,
                    base = initialStampRally ?: StampRallyDatabaseEntry.empty(
                        dataYear,
                        stampRallyId
                    ),
                    seriesById = seriesByIdMap,
                    merchById = merchByIdMap,
                    tablesByBooth = tablesByBoothMap,
                    diff = formDiff,
                )
            }
        }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        val conventionName = stringResource(dataYear.shortName)
                        val fandom = initialStampRally?.fandom ?: initialStampRally?.id.orEmpty()
                        val hostTable = initialStampRally?.hostTable.orEmpty()
                        val text = if (hostTable.isEmpty()) {
                            stringResource(
                                Res.string.alley_edit_stamp_rally_form_merge_title_fandom,
                                conventionName,
                                fandom,
                            )
                        } else {
                            stringResource(
                                Res.string.alley_edit_stamp_rally_form_merge_title_host_table_fandom,
                                conventionName,
                                hostTable,
                                fandom,
                            )
                        }
                        Text(text = text)
                    },
                    navigationIcon = { ArrowBackIconButton(onClick = { onClickBack(true) }) },
                    actions = {
                        if (formDiff?.deleted == false) {
                            TooltipIconButton(
                                icon = Icons.Default.SaveAs,
                                tooltipText = stringResource(Res.string.alley_edit_artist_form_merge_action_save_and_edit),
                                onClick = {
                                    stampRallyFormState?.captureDatabaseEntry(dataYear)?.let {
                                        onClickSaveAndEdit(it.first, it.second)
                                    }
                                },
                            )
                            TooltipIconButton(
                                icon = Icons.Default.Save,
                                tooltipText = stringResource(Res.string.alley_edit_stamp_rally_form_merge_action_save),
                                onClick = {
                                    stampRallyFormState?.captureDatabaseEntry(dataYear)?.let {
                                        onClickSave(it.first, it.second)
                                    }
                                },
                            )
                        }
                    },
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier.fillMaxWidth()
        ) { scaffoldPadding ->
            ContentSavingBox(
                saving = saving(),
                modifier = Modifier.fillMaxWidth().padding(scaffoldPadding)
            ) {
                val modifier = Modifier.widthIn(max = DisplayConstants.MAX_CONTENT_WIDTH).align(Alignment.TopCenter)
                if (stampRallyFormState == null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = modifier.padding(32.dp)
                    ) {
                        InfiniteProgressIndicator()
                    }
                } else {
                    val secondary = remember {
                        movableContentOf {
                            if (formDiff?.deleted == true && onConfirmDelete != null) {
                                DeletePrompt(onConfirmDelete = onConfirmDelete)
                            } else {
                                FieldsList(fieldState = fieldState, diff = formDiff)
                            }
                        }
                    }
                    ScrollableSideBySide(
                        showSecondary = { true },
                        primary = {
                            StampRallyPreview(
                                initialStampRally = { initialStampRally },
                                stampRallyFormState = stampRallyFormState,
                                formTimestamp = formDiff?.timestamp,
                                seriesById = seriesById,
                                inferRallies = inferRallies,
                                merchById = merchById,
                            )
                        },
                        secondary = { secondary() },
                        secondaryExpanded = { secondary() },
                    )
                }
            }
        }
    }

    @Composable
    private fun StampRallyPreview(
        initialStampRally: () -> StampRallyDatabaseEntry?,
        stampRallyFormState: StampRallyFormState?,
        formTimestamp: Instant?,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        merchById: () -> Map<MerchId, MerchInfo>,
        inferRallies: (List<String>, List<SeriesId>) -> Flow<StampRallyInference.Output>,
        modifier: Modifier = Modifier,
    ) {
        if (stampRallyFormState != null) {
            Column {
                if (formTimestamp != null) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = LocalContentColor.current.copy(alpha = 0.6f))) {
                                    append(stringResource(Res.string.alley_edit_stamp_rally_form_merge_timestamp_prefix))
                                }
                                append(' ')
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                    append(
                                        LocalDateTimeFormatter.current
                                            .formatDateTime(formTimestamp)
                                    )
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                StampRalliesInferred(
                    state = stampRallyFormState,
                    inferRallies = inferRallies,
                    seriesById = seriesById,
                    callerId = stampRallyFormState.editorState.id.value.text.toString(),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
                )

                StampRallyForm(
                    initialStampRally = initialStampRally,
                    state = stampRallyFormState,
                    errorState = rememberErrorState(stampRallyFormState),
                    seriesById = seriesById,
                    seriesPredictions = { emptyFlow() },
                    merchById = merchById,
                    merchPredictions = { emptyFlow() },
                    tablePredictions = { emptyFlow() },
                    showImages = true,
                    forceLocked = true,
                    modifier = modifier.fillMaxWidth(),
                )
            }
        }
    }

    @Composable
    private fun DeletePrompt(onConfirmDelete: () -> Unit) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(stringResource(Res.string.alley_edit_stamp_rally_form_merge_delete_prompt))
            FilledTonalButton(onClick = onConfirmDelete) {
                Text(stringResource(Res.string.alley_edit_stamp_rally_form_merge_delete_action_confirm))
            }
        }
    }

    @Composable
    private fun FieldsList(
        fieldState: FieldState,
        diff: StampRallyEntryDiff?,
        modifier: Modifier = Modifier,
    ) {
        Column(modifier = modifier.fillMaxWidth()) {
            // TODO: Add rally specific form notes?
            val groupState by remember(fieldState) {
                derivedStateOf {
                    when {
                        fieldState.values.all { it } -> ToggleableState.On
                        fieldState.values.any { it } -> ToggleableState.Indeterminate
                        else -> ToggleableState.Off
                    }
                }
            }

            TriStateCheckbox(
                state = groupState,
                onClick = {
                    val newValue = when (groupState) {
                        ToggleableState.On -> false
                        ToggleableState.Off,
                        ToggleableState.Indeterminate,
                            -> true
                    }
                    fieldState.keys.toSet().forEach {
                        fieldState[it] = newValue
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            StampRallyField.entries.forEach { field ->
                if (!fieldState.keys.contains(field)) return@forEach
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = fieldState[field],
                        onCheckedChange = { fieldState[field] = it },
                    )
                    Text(stringResource(field.label))

                    val fieldText = when (field) {
                        StampRallyField.IMAGES_ADDED -> diff?.images?.added?.joinToString()
                        StampRallyField.IMAGES_REMOVED -> diff?.images?.deleted?.joinToString()
                        StampRallyField.FANDOM -> diff?.fandom
                        StampRallyField.TABLES_ADDED -> diff?.tables?.added?.joinToString()
                        StampRallyField.TABLES_REMOVED -> diff?.tables?.deleted?.joinToString()
                        StampRallyField.START_TABLES_ADDED -> diff?.startTables?.added?.joinToString()
                        StampRallyField.START_TABLES_REMOVED -> diff?.startTables?.deleted?.joinToString()
                        StampRallyField.END_TABLES_ADDED -> diff?.endTables?.added?.joinToString()
                        StampRallyField.END_TABLES_REMOVED -> diff?.endTables?.deleted?.joinToString()
                        StampRallyField.LINKS_ADDED -> diff?.links?.added?.joinToString()
                        StampRallyField.LINKS_REMOVED -> diff?.links?.deleted?.joinToString()
                        StampRallyField.TABLE_MIN -> diff?.tableMin?.toString()
                        StampRallyField.PRIZE -> diff?.prize
                        StampRallyField.PRIZE_LIMIT -> diff?.prizeLimit?.toString()
                        StampRallyField.PRIZE_MERCH_ADDED -> diff?.prizeMerch?.added?.joinToString()
                        StampRallyField.PRIZE_MERCH_REMOVED -> diff?.prizeMerch?.deleted?.joinToString()
                        StampRallyField.SERIES_ADDED -> diff?.series?.added?.joinToString()
                        StampRallyField.SERIES_REMOVED -> diff?.series?.deleted?.joinToString()
                        StampRallyField.MERCH_ADDED -> diff?.merch?.added?.joinToString()
                        StampRallyField.MERCH_REMOVED -> diff?.merch?.deleted?.joinToString()
                        StampRallyField.NOTES -> diff?.notes
                    }.orEmpty()
                    Text(
                        text = fieldText,
                        color = if (field.isRemoved) {
                            AlleyTheme.colorScheme.negative
                        } else {
                            Color.Unspecified
                        },
                    )
                }
            }
        }
    }

    @Stable
    private class FieldState(private val map: SnapshotStateMap<StampRallyField, Boolean>) {
        val keys get() = map.keys
        val values get() = map.values
        operator fun get(field: StampRallyField) = map[field] ?: false
        operator fun set(field: StampRallyField, checked: Boolean) = map.set(field, checked)

        fun applyChanges(
            isDebug: Boolean,
            base: StampRallyDatabaseEntry,
            seriesById: Map<SeriesId, SeriesInfo>,
            merchById: Map<MerchId, MerchInfo>,
            tablesByBooth: Map<String, ArtistTable>,
            diff: StampRallyEntryDiff,
        ): StampRallyFormState {
            fun <T> applyDiff(
                base: T,
                diff: T?,
                field: StampRallyField,
            ) = if (this[field]) {
                diff ?: base
            } else {
                base
            }

            fun <T> applyDiff(
                base: List<T>,
                diff: ListDiff<T>?,
                added: StampRallyField,
                deleted: StampRallyField,
            ): List<T> {
                val base = base.toMutableSet()
                if (this[deleted]) base.removeAll(diff?.deleted.orEmpty().toSet())
                if (this[added]) base.addAll(diff?.added.orEmpty().toSet())
                return base.sortedBy { diff?.after?.indexOf(it) }
            }

            fun <T> applyDiff(
                base: Set<T>,
                diff: ListDiff<T>?,
                added: StampRallyField,
                deleted: StampRallyField,
            ): Set<T> {
                val base = base.toMutableSet()
                if (this[deleted]) base.removeAll(diff?.deleted.orEmpty().toSet())
                if (this[added]) base.addAll(diff?.added.orEmpty().toSet())
                return base.toMutableSet()
            }

            val tables = applyDiff(
                base.tables,
                diff.tables,
                StampRallyField.TABLES_ADDED,
                StampRallyField.TABLES_REMOVED,
            )
            val tableMin = applyDiff(base.tableMin, diff.tableMin, StampRallyField.TABLE_MIN)

            val stampRally = base.copy(
                images = applyDiff(
                    base.images,
                    diff.images,
                    StampRallyField.IMAGES_ADDED,
                    StampRallyField.IMAGES_REMOVED,
                ),
                fandom = applyDiff(base.fandom, diff.fandom, StampRallyField.FANDOM),
                tables = tables,
                startTables = applyDiff(
                    base.startTables,
                    diff.startTables,
                    StampRallyField.START_TABLES_ADDED,
                    StampRallyField.START_TABLES_REMOVED,
                ),
                endTables = applyDiff(
                    base.endTables,
                    diff.endTables,
                    StampRallyField.END_TABLES_ADDED,
                    StampRallyField.END_TABLES_REMOVED,
                ),
                links = applyDiff(
                    base.links,
                    diff.links,
                    StampRallyField.LINKS_ADDED,
                    StampRallyField.LINKS_REMOVED,
                ),
                tableMin = tableMin,
                totalCost = when (tableMin) {
                    TableMin.Any -> null
                    TableMin.Free -> 0
                    TableMin.Other -> null
                    TableMin.Paid -> null
                    is TableMin.Price -> tableMin.usd * tables.size.toLong()
                    null -> null
                },
                prize = applyDiff(base.prize, diff.prize, StampRallyField.PRIZE),
                prizeLimit = applyDiff(
                    base.prizeLimit,
                    diff.prizeLimit,
                    StampRallyField.PRIZE_LIMIT
                ),
                prizeMerch = applyDiff(
                    base.prizeMerch,
                    diff.prizeMerch,
                    StampRallyField.PRIZE_MERCH_ADDED,
                    StampRallyField.PRIZE_MERCH_REMOVED,
                ),
                series = applyDiff(
                    base.series,
                    diff.series,
                    StampRallyField.SERIES_ADDED,
                    StampRallyField.SERIES_REMOVED,
                ),
                merch = applyDiff(
                    base.merch,
                    diff.merch,
                    StampRallyField.MERCH_ADDED,
                    StampRallyField.MERCH_REMOVED,
                ),
                notes = applyDiff(base.notes, diff.notes, StampRallyField.NOTES),
            )
            return StampRallyFormState().applyDatabaseEntry(
                stampRally = stampRally,
                seriesById = seriesById,
                merchById = merchById,
                tablesByBooth = tablesByBooth,
                mergeBehavior = FormMergeBehavior.REPLACE,
            ).apply {
                images.replaceAll(stampRally.images.map { ImageUtils.toEditImage(isDebug, it) })
            }
        }
    }

    @Composable
    private fun rememberFieldState(diff: StampRallyEntryDiff?): FieldState {
        val map = rememberSaveable(diff) {
            mutableStateMapOf<StampRallyField, Boolean>().apply {
                if (diff == null) return@apply
                StampRallyField.entries.forEach {
                    val include = when (it) {
                        StampRallyField.IMAGES_ADDED -> diff.images?.added != null
                        StampRallyField.IMAGES_REMOVED -> diff.images?.deleted != null
                        StampRallyField.FANDOM -> diff.fandom != null
                        StampRallyField.TABLES_ADDED -> diff.tables?.added != null
                        StampRallyField.TABLES_REMOVED -> diff.tables?.deleted != null
                        StampRallyField.START_TABLES_ADDED -> diff.startTables?.added != null
                        StampRallyField.START_TABLES_REMOVED -> diff.startTables?.deleted != null
                        StampRallyField.END_TABLES_ADDED -> diff.endTables?.added != null
                        StampRallyField.END_TABLES_REMOVED -> diff.endTables?.deleted != null
                        StampRallyField.LINKS_ADDED -> diff.links?.added != null
                        StampRallyField.LINKS_REMOVED -> diff.links?.deleted != null
                        StampRallyField.TABLE_MIN -> diff.tableMin != null
                        StampRallyField.PRIZE -> diff.prize != null
                        StampRallyField.PRIZE_LIMIT -> diff.prizeLimit != null
                        StampRallyField.PRIZE_MERCH_ADDED -> diff.prizeMerch?.added != null
                        StampRallyField.PRIZE_MERCH_REMOVED -> diff.prizeMerch?.deleted != null
                        StampRallyField.SERIES_ADDED -> diff.series?.added != null
                        StampRallyField.SERIES_REMOVED -> diff.series?.deleted != null
                        StampRallyField.MERCH_ADDED -> diff.merch?.added != null
                        StampRallyField.MERCH_REMOVED -> diff.merch?.deleted != null
                        StampRallyField.NOTES -> diff.notes != null
                    }
                    if (!include) return@forEach
                    this[it] = it.isRemoved
                }
            }
        }
        return remember(map) { FieldState(map) }
    }

    private enum class StampRallyField(val label: StringResource) {
        IMAGES_ADDED(Res.string.alley_edit_stamp_rally_field_label_images),
        IMAGES_REMOVED(Res.string.alley_edit_stamp_rally_field_label_images),
        FANDOM(Res.string.alley_edit_stamp_rally_field_label_fandom),
        TABLES_ADDED(Res.string.alley_edit_stamp_rally_field_label_tables),
        TABLES_REMOVED(Res.string.alley_edit_stamp_rally_field_label_tables),
        START_TABLES_ADDED(Res.string.alley_edit_stamp_rally_field_label_start_tables),
        START_TABLES_REMOVED(Res.string.alley_edit_stamp_rally_field_label_start_tables),
        END_TABLES_ADDED(Res.string.alley_edit_stamp_rally_field_label_end_tables),
        END_TABLES_REMOVED(Res.string.alley_edit_stamp_rally_field_label_end_tables),
        LINKS_ADDED(Res.string.alley_edit_stamp_rally_field_label_links),
        LINKS_REMOVED(Res.string.alley_edit_stamp_rally_field_label_links),
        TABLE_MIN(Res.string.alley_edit_stamp_rally_field_label_table_min),
        PRIZE(Res.string.alley_edit_stamp_rally_field_label_prize),
        PRIZE_LIMIT(Res.string.alley_edit_stamp_rally_field_label_prize_limit),
        PRIZE_MERCH_ADDED(Res.string.alley_edit_stamp_rally_field_label_prize_merch),
        PRIZE_MERCH_REMOVED(Res.string.alley_edit_stamp_rally_field_label_prize_merch),
        SERIES_ADDED(Res.string.alley_edit_stamp_rally_field_label_series),
        SERIES_REMOVED(Res.string.alley_edit_stamp_rally_field_label_series),
        MERCH_ADDED(Res.string.alley_edit_stamp_rally_field_label_merch),
        MERCH_REMOVED(Res.string.alley_edit_stamp_rally_field_label_merch),
        NOTES(Res.string.alley_edit_stamp_rally_field_label_notes),
        ;

        val isRemoved: Boolean
            get() = when (this) {
                IMAGES_ADDED,
                FANDOM,
                TABLES_ADDED,
                START_TABLES_ADDED,
                END_TABLES_ADDED,
                LINKS_ADDED,
                TABLE_MIN,
                PRIZE,
                PRIZE_LIMIT,
                PRIZE_MERCH_ADDED,
                SERIES_ADDED,
                MERCH_ADDED,
                NOTES,
                    -> false
                IMAGES_REMOVED,
                TABLES_REMOVED,
                START_TABLES_REMOVED,
                END_TABLES_REMOVED,
                LINKS_REMOVED,
                PRIZE_MERCH_REMOVED,
                SERIES_REMOVED,
                MERCH_REMOVED,
                    -> true
            }
    }
}
