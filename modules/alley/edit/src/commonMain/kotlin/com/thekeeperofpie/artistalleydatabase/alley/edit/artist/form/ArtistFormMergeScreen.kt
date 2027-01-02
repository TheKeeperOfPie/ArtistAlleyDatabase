package com.thekeeperofpie.artistalleydatabase.alley.edit.artist.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Checkbox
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
import artistalleydatabase.modules.alley.edit.generated.resources.Res
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_booth
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_catalog_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_commissions
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_images
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_merch_confirmed
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_merch_inferred
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_name
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_notes
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_portfolio_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_profile_image
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_series_confirmed
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_series_inferred
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_social_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_store_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_field_label_summary
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_action_save
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_action_save_and_edit
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_notes
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_outdated
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_timestamp_prefix
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_title_booth_name
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_form_merge_title_name
import com.thekeeperofpie.artistalleydatabase.alley.edit.ArtistAlleyEditGraph
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.ArtistForm
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.ArtistFormState
import com.thekeeperofpie.artistalleydatabase.alley.edit.artist.rememberErrorState
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormMergeBehavior
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImageUtils
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ContentSavingBox
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ScrollableSideBySide
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistEntryDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.ListDiff
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal object ArtistFormMergeScreen {

    val REQUEST_KEY = NavigationRequestKey<Unit>("ArtistFormMergeScreen")

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        artistId: Uuid,
        onClickBack: (force: Boolean) -> Unit,
        onClickBackAndEditArtist: (artistId: Uuid) -> Unit,
        viewModel: ArtistFormMergeViewModel = assistedMetroViewModel<ArtistFormMergeViewModel, ArtistFormMergeViewModel.Factory> {
            create(dataYear, artistId)
        },
    ) {
        val artistWithFormEntry by viewModel.entry.collectAsStateWithLifecycle()
        val seriesById by viewModel.tagAutocomplete.seriesByUuid.collectAsStateWithLifecycle()
        val seriesByLegacyId by viewModel.tagAutocomplete.seriesById.collectAsStateWithLifecycle()
        val merchById by viewModel.tagAutocomplete.merchByUuid.collectAsStateWithLifecycle()
        val merchByLegacyId by viewModel.tagAutocomplete.merchById.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val saveTaskState = viewModel.saveTaskState
        ArtistFormMergeScreen(
            dataYear = dataYear,
            artistId = artistId,
            snackbarHostState = snackbarHostState,
            entry = { artistWithFormEntry?.run { artist to formDiff } },
            saving = { saveTaskState.showBlockingLoadingIndicator },
            seriesById = { seriesById },
            seriesByLegacyId = { seriesByLegacyId },
            merchById = { merchById },
            merchByLegacyId = { merchByLegacyId },
            onClickBack = onClickBack,
            onClickSave = {
                viewModel.onClickSave(
                    capturedState = it,
                    openArtistEditAfter = false,
                )
            },
            onClickSaveAndEdit = {
                viewModel.onClickSave(
                    capturedState = it,
                    openArtistEditAfter = true,
                )
            },
        )

        GenericTaskErrorEffect(saveTaskState, snackbarHostState)

        val navigationResults = LocalNavigationResults.current
        LaunchedEffect(navigationResults, saveTaskState) {
            snapshotFlow { saveTaskState.lastResult }
                .filterNotNull()
                .collectLatest { (_, pair) ->
                    val (result, artistId) = pair
                    when (result) {
                        is BackendRequest.ArtistCommitForm.Response.Failed -> {
                            snackbarHostState.showSnackbar(message = result.errorMessage)
                            saveTaskState.clearResult()
                        }
                        is BackendRequest.ArtistCommitForm.Response.Outdated -> {
                            snackbarHostState.showSnackbar(message = getString(Res.string.alley_edit_artist_form_merge_outdated))
                            saveTaskState.clearResult()
                        }
                        is BackendRequest.ArtistCommitForm.Response.Success -> {
                            saveTaskState.clearResult()
                            navigationResults[REQUEST_KEY] = Unit
                            if (artistId == null) {
                                onClickBack(true)
                            } else {
                                onClickBackAndEditArtist(artistId)
                            }
                        }
                    }
                }
        }
    }

    @Composable
    operator fun invoke(
        dataYear: DataYear,
        artistId: Uuid,
        snackbarHostState: SnackbarHostState,
        entry: () -> Pair<ArtistDatabaseEntry.Impl, ArtistEntryDiff>?,
        saving: () -> Boolean,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesByLegacyId: () -> Map<String, SeriesInfo>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchByLegacyId: () -> Map<String, MerchInfo>,
        onClickBack: (force: Boolean) -> Unit,
        onClickSave: (ArtistFormState.CapturedState) -> Unit,
        onClickSaveAndEdit: (ArtistFormState.CapturedState) -> Unit?,
    ) {
        val buildConfig = LocalBuildConfig.current
        val entry = entry()
        val fieldState = rememberFieldState(entry()?.second)
        val seriesById = seriesById()
        val seriesByLegacyId = seriesByLegacyId()
        val merchById = merchById()
        val merchByLegacyId = merchByLegacyId()
        val artistFormState by remember(buildConfig, entry, fieldState, seriesById, merchById, seriesByLegacyId, merchByLegacyId) {
            derivedStateOf {
                val entry = entry() ?: return@derivedStateOf null
                val [initialArtist, formDiff] = entry
                fieldState.applyChanges(
                    isDebug = buildConfig.isDebug,
                    base = initialArtist,
                    seriesById = seriesById,
                    seriesByLegacyId = seriesByLegacyId,
                    merchById = merchById,
                    merchByLegacyId = merchByLegacyId,
                    diff = formDiff,
                )
            }
        }
        val initialArtist = entry()?.first
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        val conventionName = stringResource(dataYear.shortName)
                        val name = initialArtist?.name ?: initialArtist?.id.orEmpty()
                        val booth = initialArtist?.booth.orEmpty()
                        val text = if (booth.isEmpty()) {
                            stringResource(
                                Res.string.alley_edit_artist_form_merge_title_name,
                                conventionName,
                                name,
                            )
                        } else {
                            stringResource(
                                Res.string.alley_edit_artist_form_merge_title_booth_name,
                                conventionName,
                                booth,
                                name,
                            )
                        }
                        Text(text = text)
                    },
                    navigationIcon = { ArrowBackIconButton(onClick = { onClickBack(true) }) },
                    actions = {
                        TooltipIconButton(
                            icon = Icons.Default.SaveAs,
                            tooltipText = stringResource(Res.string.alley_edit_artist_form_merge_action_save_and_edit),
                            onClick = {
                                artistFormState?.captureDatabaseEntry(dataYear, true)?.let {
                                    onClickSaveAndEdit(it)
                                }
                            },
                        )
                        TooltipIconButton(
                            icon = Icons.Default.Save,
                            tooltipText = stringResource(Res.string.alley_edit_artist_form_merge_action_save),
                            onClick = {
                                artistFormState?.captureDatabaseEntry(dataYear, true)?.let {
                                    onClickSave(it)
                                }
                            },
                        )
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
                if (initialArtist == null || artistFormState == null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = modifier.padding(32.dp)
                    ) {
                        InfiniteProgressIndicator()
                    }
                } else {
                    val fieldsList = remember(fieldState) {
                        movableContentOf {
                            FieldsList(
                                fieldState = fieldState,
                                diff = entry()?.second,
                            )
                        }
                    }
                    ScrollableSideBySide(
                        showSecondary = { true },
                        primary = {
                            ArtistPreview(
                                initialArtist = { initialArtist },
                                artistFormState = artistFormState,
                                formTimestamp = entry()?.second?.timestamp,
                                seriesById = { seriesById },
                                merchById = { merchById },
                            )
                        },
                        secondary = { fieldsList() },
                        secondaryExpanded = { fieldsList() },
                    )
                }
            }
        }
    }

    @Composable
    private fun ArtistPreview(
        initialArtist: () -> ArtistDatabaseEntry.Impl?,
        artistFormState: ArtistFormState?,
        formTimestamp: Instant?,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        merchById: () -> Map<MerchId, MerchInfo>,
        modifier: Modifier = Modifier,
    ) {
        if (artistFormState != null) {
            Column {
                if (formTimestamp != null) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = LocalContentColor.current.copy(alpha = 0.6f))) {
                                    append(stringResource(Res.string.alley_edit_artist_form_merge_timestamp_prefix))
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
                ArtistForm(
                    initialArtist = initialArtist,
                    state = artistFormState,
                    errorState = rememberErrorState(artistFormState),
                    seriesById = seriesById,
                    seriesPredictions = { emptyFlow() },
                    merchById = merchById,
                    merchPredictions = { emptyFlow() },
                    forceLocked = true,
                    showStatus = false,
                    showImages = true,
                    showEditorNotes = false,
                    modifier = modifier.fillMaxWidth(),
                )
            }
        }
    }

    @Composable
    private fun FieldsList(
        fieldState: FieldState,
        diff: ArtistEntryDiff?,
        modifier: Modifier = Modifier,
    ) {
        Column(modifier = modifier.fillMaxWidth()) {
            val formNotes = diff?.formNotes
            if (!formNotes.isNullOrBlank()) {
                OutlinedCard(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(Res.string.alley_edit_artist_form_merge_notes),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
                    )
                    Text(
                        text = formNotes,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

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

            ArtistField.entries.forEach { field ->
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
                        ArtistField.IMAGES_ADDED -> diff?.images?.added?.joinToString()
                        ArtistField.IMAGES_REMOVED -> diff?.images?.deleted?.joinToString()
                        ArtistField.PROFILE_IMAGE -> diff?.profileImage.toString()
                        ArtistField.BOOTH -> diff?.booth
                        ArtistField.NAME -> diff?.name
                        ArtistField.SUMMARY -> diff?.summary
                        ArtistField.SOCIAL_LINKS_ADDED -> diff?.socialLinks?.added?.joinToString()
                        ArtistField.SOCIAL_LINKS_REMOVED -> diff?.socialLinks?.deleted?.joinToString()
                        ArtistField.STORE_LINKS_ADDED -> diff?.storeLinks?.added?.joinToString()
                        ArtistField.STORE_LINKS_REMOVED -> diff?.storeLinks?.deleted?.joinToString()
                        ArtistField.PORTFOLIO_LINKS_ADDED -> diff?.portfolioLinks?.added?.joinToString()
                        ArtistField.PORTFOLIO_LINKS_REMOVED -> diff?.portfolioLinks?.deleted?.joinToString()
                        ArtistField.CATALOG_LINKS_ADDED -> diff?.catalogLinks?.added?.joinToString()
                        ArtistField.CATALOG_LINKS_REMOVED -> diff?.catalogLinks?.deleted?.joinToString()
                        ArtistField.NOTES -> diff?.notes
                        ArtistField.COMMISSIONS_ADDED -> diff?.commissions?.added?.joinToString()
                        ArtistField.COMMISSIONS_REMOVED -> diff?.commissions?.deleted?.joinToString()
                        ArtistField.SERIES_INFERRED_ADDED -> diff?.seriesInferred?.added?.joinToString()
                        ArtistField.SERIES_INFERRED_REMOVED -> diff?.seriesInferred?.deleted?.joinToString()
                        ArtistField.SERIES_CONFIRMED_ADDED -> diff?.seriesConfirmed?.added?.joinToString()
                        ArtistField.SERIES_CONFIRMED_REMOVED -> diff?.seriesConfirmed?.deleted?.joinToString()
                        ArtistField.MERCH_INFERRED_ADDED -> diff?.merchInferred?.added?.joinToString()
                        ArtistField.MERCH_INFERRED_REMOVED -> diff?.merchInferred?.deleted?.joinToString()
                        ArtistField.MERCH_CONFIRMED_ADDED -> diff?.merchConfirmed?.added?.joinToString()
                        ArtistField.MERCH_CONFIRMED_REMOVED -> diff?.merchConfirmed?.deleted?.joinToString()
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
    private class FieldState(private val map: SnapshotStateMap<ArtistField, Boolean>) {
        val keys get() = map.keys
        val values get() = map.values
        operator fun get(field: ArtistField) = map[field] ?: false
        operator fun set(field: ArtistField, checked: Boolean) = map.set(field, checked)

        fun applyChanges(
            isDebug: Boolean,
            base: ArtistDatabaseEntry.Impl,
            seriesById: Map<SeriesId, SeriesInfo>,
            seriesByLegacyId: Map<String, SeriesInfo>,
            merchById: Map<MerchId, MerchInfo>,
            merchByLegacyId: Map<String, MerchInfo>,
            diff: ArtistEntryDiff,
        ): ArtistFormState {
            fun <T> applyDiff(
                base: T,
                diff: T?,
                field: ArtistField,
            ) = if (this[field]) {
                diff ?: base
            } else {
                base
            }

            fun <T> applyDiff(
                base: List<T>,
                diff: ListDiff<T>?,
                added: ArtistField,
                deleted: ArtistField,
            ): List<T> {
                val base = base.toMutableSet()
                if (this[deleted]) base.removeAll(diff?.deleted.orEmpty().toSet())
                if (this[added]) base.addAll(diff?.added.orEmpty().toSet())
                return base.sortedBy { diff?.after?.indexOf(it) }
            }

            val seriesInferred = applyDiff(
                base.seriesInferred,
                diff.seriesInferred,
                ArtistField.SERIES_INFERRED_ADDED,
                ArtistField.SERIES_INFERRED_REMOVED,
            )
            val seriesConfirmed = applyDiff(
                base.seriesConfirmed,
                diff.seriesConfirmed,
                ArtistField.SERIES_CONFIRMED_ADDED,
                ArtistField.SERIES_CONFIRMED_REMOVED,
            )
            val merchInferred = applyDiff(
                base.merchInferred,
                diff.merchInferred,
                ArtistField.MERCH_INFERRED_ADDED,
                ArtistField.MERCH_INFERRED_REMOVED,
            )
            val merchConfirmed = applyDiff(
                base.merchConfirmed,
                diff.merchConfirmed,
                ArtistField.MERCH_CONFIRMED_ADDED,
                ArtistField.MERCH_CONFIRMED_REMOVED,
            )
            val artist = base.copy(
                _images = applyDiff(
                    base.images,
                    diff.images,
                    ArtistField.IMAGES_ADDED,
                    ArtistField.IMAGES_REMOVED,
                ),
                profileImage = applyDiff(
                    base.profileImage,
                    diff.profileImage,
                    ArtistField.PROFILE_IMAGE
                ),
                booth = applyDiff(base.booth, diff.booth, ArtistField.BOOTH),
                name = applyDiff(base.name, diff.name, ArtistField.NAME),
                summary = applyDiff(base.summary, diff.summary, ArtistField.SUMMARY),
                socialLinks = applyDiff(
                    base.socialLinks,
                    diff.socialLinks,
                    ArtistField.SOCIAL_LINKS_ADDED,
                    ArtistField.SOCIAL_LINKS_REMOVED,
                ),
                storeLinks = applyDiff(
                    base.storeLinks,
                    diff.storeLinks,
                    ArtistField.STORE_LINKS_ADDED,
                    ArtistField.STORE_LINKS_REMOVED,
                ),
                portfolioLinks = applyDiff(
                    base.portfolioLinks,
                    diff.portfolioLinks,
                    ArtistField.PORTFOLIO_LINKS_ADDED,
                    ArtistField.PORTFOLIO_LINKS_REMOVED,
                ),
                catalogLinks = applyDiff(
                    base.catalogLinks,
                    diff.catalogLinks,
                    ArtistField.CATALOG_LINKS_ADDED,
                    ArtistField.CATALOG_LINKS_REMOVED,
                ),
                notes = diff.notes ?: base.notes,
                commissions = applyDiff(
                    base.commissions,
                    diff.commissions,
                    ArtistField.COMMISSIONS_ADDED,
                    ArtistField.COMMISSIONS_REMOVED,
                ),
                seriesInferred = seriesInferred,
                seriesInferredIds = seriesInferred.mapNotNull { seriesByLegacyId[it]?.seriesId },
                seriesConfirmed = seriesConfirmed,
                seriesConfirmedIds = seriesConfirmed.mapNotNull { seriesByLegacyId[it]?.seriesId },
                merchInferred = merchInferred,
                merchInferredIds = merchInferred.mapNotNull { merchByLegacyId[it]?.merchId },
                merchConfirmed = merchConfirmed,
                merchConfirmedIds = merchConfirmed.mapNotNull { merchByLegacyId[it]?.merchId },
            )
            return ArtistFormState()
                .applyDatabaseEntry(
                    artist = artist,
                    seriesById = seriesById,
                    merchById = merchById,
                    mergeBehavior = FormMergeBehavior.REPLACE,
                ).apply {
                    profileImage = artist.profileImage?.let { ImageUtils.toEditImage(isDebug, it) }
                    images.replaceAll(artist.images.map { ImageUtils.toEditImage(isDebug, it) })
                }
        }
    }

    @Composable
    private fun rememberFieldState(diff: ArtistEntryDiff?): FieldState {
        val map = rememberSaveable(diff) {
            mutableStateMapOf<ArtistField, Boolean>().apply {
                if (diff == null) return@apply
                ArtistField.entries.forEach {
                    val include = when (it) {
                        ArtistField.IMAGES_ADDED -> diff.images?.added != null
                        ArtistField.IMAGES_REMOVED -> diff.images?.deleted != null
                        ArtistField.PROFILE_IMAGE -> diff.profileImage != null
                        ArtistField.BOOTH -> diff.booth != null
                        ArtistField.NAME -> diff.name != null
                        ArtistField.SUMMARY -> diff.summary != null
                        ArtistField.SOCIAL_LINKS_ADDED -> diff.socialLinks?.added != null
                        ArtistField.SOCIAL_LINKS_REMOVED -> diff.socialLinks?.deleted != null
                        ArtistField.STORE_LINKS_ADDED -> diff.storeLinks?.added != null
                        ArtistField.STORE_LINKS_REMOVED -> diff.storeLinks?.deleted != null
                        ArtistField.PORTFOLIO_LINKS_ADDED -> diff.portfolioLinks?.added != null
                        ArtistField.PORTFOLIO_LINKS_REMOVED -> diff.portfolioLinks?.deleted != null
                        ArtistField.CATALOG_LINKS_ADDED -> diff.catalogLinks?.added != null
                        ArtistField.CATALOG_LINKS_REMOVED -> diff.catalogLinks?.deleted != null
                        ArtistField.NOTES -> diff.notes != null
                        ArtistField.COMMISSIONS_ADDED -> diff.commissions?.added != null
                        ArtistField.COMMISSIONS_REMOVED -> diff.commissions?.deleted != null
                        ArtistField.SERIES_INFERRED_ADDED -> diff.seriesInferred?.added != null
                        ArtistField.SERIES_INFERRED_REMOVED -> diff.seriesInferred?.deleted != null
                        ArtistField.SERIES_CONFIRMED_ADDED -> diff.seriesConfirmed?.added != null
                        ArtistField.SERIES_CONFIRMED_REMOVED -> diff.seriesConfirmed?.deleted != null
                        ArtistField.MERCH_INFERRED_ADDED -> diff.merchInferred?.added != null
                        ArtistField.MERCH_INFERRED_REMOVED -> diff.merchInferred?.deleted != null
                        ArtistField.MERCH_CONFIRMED_ADDED -> diff.merchConfirmed?.added != null
                        ArtistField.MERCH_CONFIRMED_REMOVED -> diff.merchConfirmed?.deleted != null
                    }
                    if (!include) return@forEach
                    this[it] = it.isRemoved
                }
            }
        }
        return remember(map) { FieldState(map) }
    }

    private enum class ArtistField(val label: StringResource) {
        IMAGES_ADDED(Res.string.alley_edit_artist_field_label_images),
        IMAGES_REMOVED(Res.string.alley_edit_artist_field_label_images),
        PROFILE_IMAGE(Res.string.alley_edit_artist_field_label_profile_image),
        BOOTH(Res.string.alley_edit_artist_field_label_booth),
        NAME(Res.string.alley_edit_artist_field_label_name),
        SUMMARY(Res.string.alley_edit_artist_field_label_summary),
        SOCIAL_LINKS_ADDED(Res.string.alley_edit_artist_field_label_social_links),
        SOCIAL_LINKS_REMOVED(Res.string.alley_edit_artist_field_label_social_links),
        STORE_LINKS_ADDED(Res.string.alley_edit_artist_field_label_store_links),
        STORE_LINKS_REMOVED(Res.string.alley_edit_artist_field_label_store_links),
        PORTFOLIO_LINKS_ADDED(Res.string.alley_edit_artist_field_label_portfolio_links),
        PORTFOLIO_LINKS_REMOVED(Res.string.alley_edit_artist_field_label_portfolio_links),
        CATALOG_LINKS_ADDED(Res.string.alley_edit_artist_field_label_catalog_links),
        CATALOG_LINKS_REMOVED(Res.string.alley_edit_artist_field_label_catalog_links),
        NOTES(Res.string.alley_edit_artist_field_label_notes),
        COMMISSIONS_ADDED(Res.string.alley_edit_artist_field_label_commissions),
        COMMISSIONS_REMOVED(Res.string.alley_edit_artist_field_label_commissions),
        SERIES_INFERRED_ADDED(Res.string.alley_edit_artist_field_label_series_inferred),
        SERIES_INFERRED_REMOVED(Res.string.alley_edit_artist_field_label_series_inferred),
        SERIES_CONFIRMED_ADDED(Res.string.alley_edit_artist_field_label_series_confirmed),
        SERIES_CONFIRMED_REMOVED(Res.string.alley_edit_artist_field_label_series_confirmed),
        MERCH_INFERRED_ADDED(Res.string.alley_edit_artist_field_label_merch_inferred),
        MERCH_INFERRED_REMOVED(Res.string.alley_edit_artist_field_label_merch_inferred),
        MERCH_CONFIRMED_ADDED(Res.string.alley_edit_artist_field_label_merch_confirmed),
        MERCH_CONFIRMED_REMOVED(Res.string.alley_edit_artist_field_label_merch_confirmed),
        ;

        val isRemoved: Boolean
            get() = when (this) {
                PROFILE_IMAGE,
                IMAGES_ADDED,
                BOOTH,
                NAME,
                SUMMARY,
                SOCIAL_LINKS_ADDED,
                STORE_LINKS_ADDED,
                PORTFOLIO_LINKS_ADDED,
                CATALOG_LINKS_ADDED,
                NOTES,
                COMMISSIONS_ADDED,
                SERIES_INFERRED_ADDED,
                SERIES_CONFIRMED_ADDED,
                MERCH_INFERRED_ADDED,
                MERCH_CONFIRMED_ADDED,
                    -> false
                IMAGES_REMOVED,
                SOCIAL_LINKS_REMOVED,
                STORE_LINKS_REMOVED,
                PORTFOLIO_LINKS_REMOVED,
                CATALOG_LINKS_REMOVED,
                COMMISSIONS_REMOVED,
                SERIES_INFERRED_REMOVED,
                SERIES_CONFIRMED_REMOVED,
                MERCH_INFERRED_REMOVED,
                MERCH_CONFIRMED_REMOVED,
                    -> true
            }
    }
}
