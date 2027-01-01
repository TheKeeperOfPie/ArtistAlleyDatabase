package com.thekeeperofpie.artistalleydatabase.alley.edit.artist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.allCaps
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import artistalleydatabase.modules.alley.edit.generated.resources.Res
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_action_add_images
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_action_hide_inferred
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_action_show_inferred
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_booth
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_catalog_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_commissions
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_editor_notes
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_id
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_merch_confirmed
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_merch_inferred
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_name
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_notes
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_portfolio_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_profile_image
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_series_confirmed
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_series_inferred
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_social_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_status
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_store_links
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_artist_edit_summary
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_paste_link_label
import artistalleydatabase.modules.alley.edit.generated.resources.alley_edit_paste_link_placeholder
import artistalleydatabase.modules.alley.generated.resources.alley_artist_commission_on_site
import artistalleydatabase.modules.alley.generated.resources.alley_artist_commission_on_site_tooltip
import artistalleydatabase.modules.alley.generated.resources.alley_artist_commission_online
import artistalleydatabase.modules.alley.generated.resources.alley_artist_commission_online_tooltip
import com.eygraber.uri.Uri
import com.thekeeperofpie.artistalleydatabase.alley.edit.EntryEditMetadata
import com.thekeeperofpie.artistalleydatabase.alley.edit.MetadataSection
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImagesSection
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditableImage
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.ImagesEditScreen
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.PlatformImageCache
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.BasicMultiTextSection
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.FieldRevertDialog
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.FormHeaderIconAndTitle
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.LinksSection
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ListFieldRevertDialog
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.NotesSection
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.RevertDialogState
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.SeriesSection
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.ShowRevertIconButton
import com.thekeeperofpie.artistalleydatabase.alley.edit.ui.rememberListRevertDialogState
import com.thekeeperofpie.artistalleydatabase.alley.links.CommissionModel
import com.thekeeperofpie.artistalleydatabase.alley.links.LinkModel
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.merch.confirmedMerchInputs
import com.thekeeperofpie.artistalleydatabase.alley.merch.inferredMerchInputs
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.alley.series.confirmedSeriesInputs
import com.thekeeperofpie.artistalleydatabase.alley.series.inferredSeriesInputs
import com.thekeeperofpie.artistalleydatabase.alley.ui.UnrecognizedTagIcon
import com.thekeeperofpie.artistalleydatabase.entry.EntryLockState
import com.thekeeperofpie.artistalleydatabase.entry.form.DropdownSection
import com.thekeeperofpie.artistalleydatabase.entry.form.EntryForm2
import com.thekeeperofpie.artistalleydatabase.entry.form.EntryForm2.rememberFocusState
import com.thekeeperofpie.artistalleydatabase.entry.form.EntryFormScope
import com.thekeeperofpie.artistalleydatabase.entry.form.SingleTextSection
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.automirrored.filled.Assignment
import com.thekeeperofpie.artistalleydatabase.icons.filled.AddPhotoAlternate
import com.thekeeperofpie.artistalleydatabase.icons.filled.Badge
import com.thekeeperofpie.artistalleydatabase.icons.filled.Brush
import com.thekeeperofpie.artistalleydatabase.icons.filled.Diversity3
import com.thekeeperofpie.artistalleydatabase.icons.filled.Link
import com.thekeeperofpie.artistalleydatabase.icons.filled.Store
import com.thekeeperofpie.artistalleydatabase.icons.filled.TableRestaurant
import com.thekeeperofpie.artistalleydatabase.icons.filled.Visibility
import com.thekeeperofpie.artistalleydatabase.icons.filled.VisibilityOff
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.LinkCategory
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.category
import com.thekeeperofpie.artistalleydatabase.utils_compose.CustomIcons
import com.thekeeperofpie.artistalleydatabase.utils_compose.TooltipIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.NavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_compose.navigation.rememberNavigationRequestKey
import com.thekeeperofpie.artistalleydatabase.utils_theme.AlleyTheme
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds
import artistalleydatabase.modules.alley.generated.resources.Res as AlleyRes

@LayoutScopeMarker
@Immutable
interface ArtistFormScope : EntryFormScope {
    val initialArtist: ArtistDatabaseEntry.Impl?

    @Composable
    fun PasteLinkSection(state: ArtistFormState.LinksState)

    @Composable
    fun StatusSection(
        state: EntryForm2.DropdownState,
        metadata: EntryEditMetadata,
    )

    @Composable
    fun ImagesSection(
        images: SnapshotStateList<EditImage>,
        requestKey: NavigationRequestKey<List<EditImage>>,
        onClickEditImages: (() -> Unit)? = null,
    )

    @Composable
    fun IdSection(
        state: EntryForm2.SingleTextState,
        forceLock: Boolean = false,
        errorText: (() -> String?)? = null,
    )

    @Composable
    fun InfoSections(state: ArtistFormState.InfoState, boothErrorMessage: (() -> String?)? = null)

    @Composable
    fun ProfileImageSection(
        image: () -> EditImage?,
        onImageSelected: (EditImage?) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        val scope = rememberCoroutineScope()
        val addLauncher = rememberFilePickerLauncher(
            type = FileKitType.Image,
            mode = FileKitMode.Single,
        ) {
            if (it != null) {
                scope.launch {
                    val imageKey = PlatformImageCache.add(it)
                    onImageSelected(EditImage.LocalImage(imageKey, it))
                }
            }
        }

        OutlinedCard(onClick = { addLauncher.launch() }, modifier = modifier.size(72.dp)) {
            val profileImage = image()
            if (profileImage == null) {
                Box(
                    contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()
                        .padding(4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = stringResource(Res.string.alley_edit_artist_action_add_images)
                        )
                        val textStyle = MaterialTheme.typography.labelSmall
                        Text(
                            text = stringResource(Res.string.alley_edit_artist_edit_profile_image),
                            style = textStyle,
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 6.sp,
                                maxFontSize = textStyle.fontSize,
                            ),
                        )
                    }
                }
            } else {
                EditableImage(
                    image = profileImage,
                    onImageSelected = onImageSelected,
                    targetSize = 72.dp,
                )
            }
        }
    }

    @Composable
    fun BoothSection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)? = null,
        errorText: (() -> String?)? = null,
    )

    @Composable
    fun NameSection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)? = null,
    )

    @Composable
    fun SummarySection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)? = null,
    )

    @Composable
    fun LinkSections(
        state: ArtistFormState.LinksState,
        linksErrorMessage: () -> String? = { null },
        storeLinksErrorMessage: () -> String? = { null },
        portfolioLinksErrorMessage: () -> String? = { null },
        catalogLinksErrorMessage: () -> String? = { null },
    )

    @Composable
    fun SocialLinksSection(
        state: EntryForm2.SingleTextState,
        links: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)? = null,
        pendingErrorMessage: () -> String? = { null },
    )

    @Composable
    fun StoreLinksSection(
        state: EntryForm2.SingleTextState,
        storeLinks: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)? = null,
        pendingErrorMessage: () -> String? = { null },
    )

    @Composable
    fun PortfolioLinksSection(
        state: EntryForm2.SingleTextState,
        portfolioLinks: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)? = null,
        pendingErrorMessage: () -> String? = { null },
    )

    @Composable
    fun CatalogLinksSection(
        state: EntryForm2.SingleTextState,
        catalogLinks: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)? = null,
        pendingErrorMessage: () -> String? = { null },
    )

    @Composable
    fun CommissionsSection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)? = null,
        commissions: SnapshotStateList<CommissionModel>,
    )

    @Composable
    fun SeriesInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<SeriesInput>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        initiallyHide: Boolean = false,
        showUnknownIndicator: Boolean = true,
    )

    @Composable
    fun SeriesInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<SeriesInput>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        showItems: () -> Boolean,
        onShowItems: (Boolean) -> Unit,
        initiallyHide: Boolean,
        showUnknownIndicator: Boolean,
    )

    @Composable
    fun SeriesConfirmedSection(
        state: EntryForm2.SingleTextState,
        confirmed: SnapshotStateList<SeriesInput>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        showUnknownIndicator: Boolean = true,
    )

    @Composable
    fun MerchInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<MerchInput>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        initiallyHide: Boolean,
        showUnknownIndicator: Boolean = true,
    )

    @Composable
    fun MerchInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<MerchInput>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        showItems: () -> Boolean,
        onShowItems: (Boolean) -> Unit,
        initiallyHide: Boolean,
        showUnknownIndicator: Boolean,
    )

    @Composable
    fun MerchConfirmedSection(
        state: EntryForm2.SingleTextState,
        confirmed: SnapshotStateList<MerchInput>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        showUnknownIndicator: Boolean = true,
    )

    @Composable
    fun NotesSection(
        state: EntryForm2.SingleTextState,
        initialValue: String?,
        header: StringResource = Res.string.alley_edit_artist_edit_notes,
        label: @Composable (() -> Unit)? = null,
    )
}

@LayoutScopeMarker
@Immutable
private abstract class ArtistFormScopeImpl(
    entryFormScope: EntryFormScope,
) : ArtistFormScope, EntryFormScope by entryFormScope {

    abstract override val initialArtist: ArtistDatabaseEntry.Impl?

    @Composable
    override fun PasteLinkSection(state: ArtistFormState.LinksState) {
        if (!forceLocked) {
            val placeholder =
                AnnotatedString(stringResource(Res.string.alley_edit_paste_link_placeholder))
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = "",
                    onValueChange = {
                        ArtistForm.processPastedLink(state, link = it)
                    },
                    label = {
                        Text(stringResource(Res.string.alley_edit_paste_link_label))
                    },
                    visualTransformation = VisualTransformation {
                        TransformedText(placeholder, object : OffsetMapping {
                            override fun originalToTransformed(offset: Int) = 0
                            override fun transformedToOriginal(offset: Int) = 0
                        })
                    },
                    placeholder = {
                        Text(stringResource(Res.string.alley_edit_paste_link_placeholder))
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    @Composable
    override fun StatusSection(
        state: EntryForm2.DropdownState,
        metadata: EntryEditMetadata,
    ) {
        DropdownSection(
            state = state,
            headerText = { Text(stringResource(Res.string.alley_edit_artist_edit_status)) },
            options = ArtistStatus.entries,
            optionToText = { stringResource(it.title) },
            leadingIcon = { Icon(imageVector = it.icon, null) },
            expandedItemText = {
                Column {
                    Text(stringResource(it.title))
                    Text(
                        text = it.description(metadata.lastEditor),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(start = 32.dp)
                    )
                }
            },
        )
    }

    @Composable
    override fun ImagesSection(
        images: SnapshotStateList<EditImage>,
        requestKey: NavigationRequestKey<List<EditImage>>,
        onClickEditImages: (() -> Unit)?,
    ) {
        EditImagesSection(images, requestKey, onClickEditImages)
    }

    @Composable
    override fun IdSection(
        state: EntryForm2.SingleTextState,
        forceLock: Boolean,
        errorText: (() -> String?)?,
    ) {
        val revertDialogState = rememberRevertDialogState(initialArtist?.id)
        SingleTextSection(
            state = state,
            headerText = { Text(stringResource(Res.string.alley_edit_artist_edit_id)) },
            forceLocked = forceLock || forceLocked,
            outputTransformation = revertDialogState.outputTransformation,
            errorText = errorText,
            additionalHeaderActions = {
                with(this@ArtistFormScopeImpl) {
                    ShowRevertIconButton(revertDialogState, state)
                }
            },
        )

        FieldRevertDialog(revertDialogState, state, Res.string.alley_edit_artist_edit_id)
    }

    @Composable
    override fun InfoSections(
        state: ArtistFormState.InfoState,
        boothErrorMessage: (() -> String?)?,
    ) {
        BoothSection(state = state.booth, errorText = boothErrorMessage)
        NameSection(state.name)
        SummarySection(state.summary)
    }

    @Composable
    override fun BoothSection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)?,
        errorText: (() -> String?)?,
    ) {
        val revertDialogState = rememberRevertDialogState(initialArtist?.booth)
        SingleTextSection(
            state = state,
            headerText = {
                FormHeaderIconAndTitle(
                    Icons.Default.TableRestaurant,
                    Res.string.alley_edit_artist_edit_booth
                )
            },
            inputTransformation = InputTransformation.maxLength(4).allCaps(Locale.current),
            outputTransformation = revertDialogState.outputTransformation,
            label = label,
            errorText = errorText,
            additionalHeaderActions = {
                with(this@ArtistFormScopeImpl) {
                    ShowRevertIconButton(revertDialogState, state)
                }
            },
        )

        FieldRevertDialog(revertDialogState, state, Res.string.alley_edit_artist_edit_booth)
    }

    @Composable
    override fun NameSection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)?,
    ) {
        val revertDialogState = rememberRevertDialogState(initialArtist?.name)
        SingleTextSection(
            state = state,
            headerText = {
                FormHeaderIconAndTitle(Icons.Default.Badge, Res.string.alley_edit_artist_edit_name)
            },
            outputTransformation = revertDialogState.outputTransformation,
            label = label,
            additionalHeaderActions = {
                with(this@ArtistFormScopeImpl) {
                    ShowRevertIconButton(revertDialogState, state)
                }
            },
        )

        FieldRevertDialog(revertDialogState, state, Res.string.alley_edit_artist_edit_name)
    }

    @Composable
    override fun SummarySection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)?,
    ) {
        val revertDialogState = rememberRevertDialogState(initialArtist?.summary)
        SingleTextSection(
            state = state,
            headerText = {
                FormHeaderIconAndTitle(
                    CustomIcons.TextAd,
                    Res.string.alley_edit_artist_edit_summary
                )
            },
            outputTransformation = revertDialogState.outputTransformation,
            label = label,
            additionalHeaderActions = {
                with(this@ArtistFormScopeImpl) {
                    ShowRevertIconButton(revertDialogState, state)
                }
            },
        )

        FieldRevertDialog(revertDialogState, state, Res.string.alley_edit_artist_edit_summary)
    }

    @Composable
    override fun LinkSections(
        state: ArtistFormState.LinksState,
        linksErrorMessage: () -> String?,
        storeLinksErrorMessage: () -> String?,
        portfolioLinksErrorMessage: () -> String?,
        catalogLinksErrorMessage: () -> String?,
    ) {
        SocialLinksSection(
            state = state.stateSocialLinks,
            links = state.socialLinks,
            pendingErrorMessage = linksErrorMessage,
        )
        StoreLinksSection(
            state = state.stateStoreLinks,
            storeLinks = state.storeLinks,
            pendingErrorMessage = storeLinksErrorMessage,
        )
        PortfolioLinksSection(
            state = state.statePortfolioLinks,
            portfolioLinks = state.portfolioLinks,
            pendingErrorMessage = portfolioLinksErrorMessage,
        )
        CatalogLinksSection(
            state = state.stateCatalogLinks,
            catalogLinks = state.catalogLinks,
            pendingErrorMessage = catalogLinksErrorMessage,
        )
        CommissionsSection(state = state.stateCommissions, commissions = state.commissions)
    }

    @Composable
    override fun SocialLinksSection(
        state: EntryForm2.SingleTextState,
        links: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)?,
        pendingErrorMessage: () -> String?,
    ) {
        LinksSection(
            state = state,
            title = Res.string.alley_edit_artist_edit_social_links,
            header = {
                FormHeaderIconAndTitle(
                    Icons.Default.Diversity3,
                    Res.string.alley_edit_artist_edit_social_links
                )
            },
            listRevertDialogState =
                rememberListRevertDialogState(initialArtist?.socialLinks?.map(LinkModel::parse)),
            items = links,
            label = label,
            pendingErrorMessage = pendingErrorMessage,
        )
    }

    @Composable
    override fun StoreLinksSection(
        state: EntryForm2.SingleTextState,
        storeLinks: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)?,
        pendingErrorMessage: () -> String?,
    ) {
        LinksSection(
            state = state,
            title = Res.string.alley_edit_artist_edit_store_links,
            header = {
                FormHeaderIconAndTitle(
                    Icons.Default.Store,
                    Res.string.alley_edit_artist_edit_store_links
                )
            },
            listRevertDialogState =
                rememberListRevertDialogState(initialArtist?.storeLinks?.map(LinkModel::parse)),
            items = storeLinks,
            label = label,
            pendingErrorMessage = pendingErrorMessage,
        )
    }

    @Composable
    override fun PortfolioLinksSection(
        state: EntryForm2.SingleTextState,
        portfolioLinks: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)?,
        pendingErrorMessage: () -> String?,
    ) {
        LinksSection(
            state = state,
            title = Res.string.alley_edit_artist_edit_portfolio_links,
            header = {
                FormHeaderIconAndTitle(
                    CustomIcons.GalleryThumbnail,
                    Res.string.alley_edit_artist_edit_portfolio_links
                )
            },
            listRevertDialogState =
                rememberListRevertDialogState(initialArtist?.portfolioLinks?.map(LinkModel::parse)),
            items = portfolioLinks,
            label = label,
            pendingErrorMessage = pendingErrorMessage,
        )
    }

    @Composable
    override fun CatalogLinksSection(
        state: EntryForm2.SingleTextState,
        catalogLinks: SnapshotStateList<LinkModel>,
        label: @Composable (() -> Unit)?,
        pendingErrorMessage: () -> String?,
    ) {
        LinksSection(
            state = state,
            title = Res.string.alley_edit_artist_edit_catalog_links,
            header = {
                FormHeaderIconAndTitle(
                    CustomIcons.Browse,
                    Res.string.alley_edit_artist_edit_catalog_links
                )
            },
            listRevertDialogState =
                rememberListRevertDialogState(initialArtist?.catalogLinks?.map(LinkModel::parse)),
            items = catalogLinks,
            label = label,
            pendingErrorMessage = pendingErrorMessage,
        )
    }

    @Composable
    override fun CommissionsSection(
        state: EntryForm2.SingleTextState,
        label: @Composable (() -> Unit)?,
        commissions: SnapshotStateList<CommissionModel>,
    ) {
        val onSiteText = stringResource(AlleyRes.string.alley_artist_commission_on_site)
        val onSiteSubText = stringResource(AlleyRes.string.alley_artist_commission_on_site_tooltip)
        val onlineText = stringResource(AlleyRes.string.alley_artist_commission_online)
        val onlineSubText = stringResource(AlleyRes.string.alley_artist_commission_online_tooltip)
        val initialCommissions = remember(initialArtist?.commissions) {
            initialArtist?.commissions?.map(CommissionModel::parse).orEmpty()
        }
        val listRevertDialogState = rememberListRevertDialogState(initialCommissions)
        fun itemToText(model: CommissionModel): String =
            when (model) {
                is CommissionModel.Link -> model.host ?: model.link
                CommissionModel.OnSite -> onSiteText
                CommissionModel.Online -> onlineText
                is CommissionModel.Unknown -> model.value
            }
        BasicMultiTextSection(
            state = state,
            header = {
                FormHeaderIconAndTitle(
                    Icons.Default.Brush,
                    Res.string.alley_edit_artist_edit_commissions
                )
            },
            items = commissions,
            initialItems = initialCommissions,
            leadingIcon = {
                when (it) {
                    is CommissionModel.Link -> Icons.Default.Link
                    CommissionModel.OnSite -> Icons.Default.TableRestaurant
                    CommissionModel.Online -> Icons.AutoMirrored.Default.Assignment
                    is CommissionModel.Unknown -> null
                }?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                    )
                }
            },
            itemToText = ::itemToText,
            itemToSubText = {
                when (it) {
                    is CommissionModel.Link -> if (it.host == null) null else it.link
                    CommissionModel.OnSite -> onSiteSubText
                    CommissionModel.Online -> onlineSubText
                    is CommissionModel.Unknown -> null
                }
            },
            itemToSerializedValue = { it.serializedValue },
            itemToCommitted = CommissionModel::parse,
            label = label,
            predictions = {
                flowOf(
                    if (it.isBlank()) {
                        listOf(CommissionModel.Online, CommissionModel.OnSite)
                    } else {
                        emptyList()
                    }
                )
            },
            preferPrediction = false,
            listRevertDialogState = listRevertDialogState,
        )

        ListFieldRevertDialog(
            dialogState = listRevertDialogState,
            label = Res.string.alley_edit_artist_edit_commissions,
            items = commissions,
            itemsToText = { it.joinToString { itemToText(it) } },
        )
    }

    @Composable
    override fun SeriesInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<SeriesInput>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        initiallyHide: Boolean,
        showUnknownIndicator: Boolean,
    ) {
        var showItems by rememberSaveable(initiallyHide) { mutableStateOf(!initiallyHide) }
        SeriesInferredSection(
            state = state,
            inferred = inferred,
            seriesById = seriesById,
            seriesPredictions = seriesPredictions,
            showItems = { showItems },
            onShowItems = { showItems = it },
            initiallyHide = initiallyHide,
            showUnknownIndicator = showUnknownIndicator,
        )
    }

    @Composable
    override fun SeriesInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<SeriesInput>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        showItems: () -> Boolean,
        onShowItems: (Boolean) -> Unit,
        initiallyHide: Boolean,
        showUnknownIndicator: Boolean,
    ) {
        val seriesByIdMap = seriesById()
        val initialInferred = remember(seriesByIdMap, initialArtist?.seriesInferred, initialArtist?.seriesInferredIds) {
            initialArtist?.inferredSeriesInputs(seriesByIdMap)
        }

        val revertDialogStateInferred = rememberListRevertDialogState(initialInferred)

        SeriesSection(
            state = state,
            title = Res.string.alley_edit_artist_edit_series_inferred,
            header = {
                FormHeaderIconAndTitle(
                    CustomIcons.TvGen,
                    Res.string.alley_edit_artist_edit_series_inferred
                )
            },
            listRevertDialogState = revertDialogStateInferred,
            items = inferred,
            showItems = { forceLocked || showItems() },
            predictions = seriesPredictions,
            showUnknownIndicator = showUnknownIndicator,
            additionalHeaderActions = {
                if (!this@ArtistFormScopeImpl.forceLocked && (!showItems() || initiallyHide)) {
                    ArtistForm.ShowInferredButton(
                        showingInferred = showItems(),
                        onClick = { onShowItems(it) },
                    )
                }
            },
        )
    }

    @Composable
    override fun SeriesConfirmedSection(
        state: EntryForm2.SingleTextState,
        confirmed: SnapshotStateList<SeriesInput>,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        showUnknownIndicator: Boolean,
    ) {
        val seriesById = seriesById()
        val initialConfirmed = remember(seriesById, initialArtist?.seriesConfirmed, initialArtist?.seriesConfirmedIds) {
            initialArtist?.confirmedSeriesInputs(seriesById).orEmpty()
        }
        val revertDialogStateConfirmed = rememberListRevertDialogState(initialConfirmed)
        SeriesSection(
            state = state,
            title = Res.string.alley_edit_artist_edit_series_confirmed,
            header = {
                FormHeaderIconAndTitle(
                    CustomIcons.TvGen,
                    Res.string.alley_edit_artist_edit_series_confirmed
                )
            },
            listRevertDialogState = revertDialogStateConfirmed,
            items = confirmed,
            predictions = seriesPredictions,
            showUnknownIndicator = showUnknownIndicator,
        )
    }

    @Composable
    override fun MerchInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<MerchInput>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        initiallyHide: Boolean,
        showUnknownIndicator: Boolean,
    ) {
        var showItems by rememberSaveable(initiallyHide) { mutableStateOf(!initiallyHide) }
        MerchInferredSection(
            state = state,
            inferred = inferred,
            merchById = merchById,
            merchPredictions = merchPredictions,
            showItems = { showItems },
            onShowItems = { showItems = it },
            initiallyHide = initiallyHide,
            showUnknownIndicator = showUnknownIndicator,
        )
    }

    @Composable
    override fun MerchInferredSection(
        state: EntryForm2.SingleTextState,
        inferred: SnapshotStateList<MerchInput>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        showItems: () -> Boolean,
        onShowItems: (Boolean) -> Unit,
        initiallyHide: Boolean,
        showUnknownIndicator: Boolean,
    ) {
        val merchByIdMap = merchById()
        val initialInferred = remember(merchByIdMap, initialArtist?.merchInferred, initialArtist?.merchInferredIds) {
            initialArtist?.inferredMerchInputs(merchByIdMap).orEmpty()
        }
        val listRevertDialogStateInferred = rememberListRevertDialogState(initialInferred)
        BasicMultiTextSection(
            state = state,
            header = {
                FormHeaderIconAndTitle(
                    CustomIcons.Package2,
                    Res.string.alley_edit_artist_edit_merch_inferred
                )
            },
            initialItems = initialInferred,
            equalsComparison = { it.name },
            items = inferred,
            showItems = { forceLocked || showItems() },
            predictions = merchPredictions,
            itemToCommitted = MerchInput::Custom,
            itemToText = { it.name },
            itemToSubText = {
                when (it) {
                    is MerchInput.Custom -> null
                    is MerchInput.Merch -> it.info.notes
                }
            },
            itemToSerializedValue = { it.name },
            leadingIcon = {
                if (it is MerchInput.Custom && showUnknownIndicator) {
                    UnrecognizedTagIcon()
                }
            },
            predictionToText = {
                when (it) {
                    is MerchInput.Custom -> "\"${it.name}\""
                    is MerchInput.Merch -> it.name
                }
            },
            listRevertDialogState = listRevertDialogStateInferred,
            additionalHeaderActions = {
                if (!this@ArtistFormScopeImpl.forceLocked && (!showItems() || initiallyHide)) {
                    ArtistForm.ShowInferredButton(
                        showingInferred = showItems(),
                        onClick = { onShowItems(it) },
                    )
                }
            },
        )

        ListFieldRevertDialog(
            dialogState = listRevertDialogStateInferred,
            label = Res.string.alley_edit_artist_edit_merch_inferred,
            items = inferred,
            itemsToText = { it.joinToString { it.name } },
        )
    }

    @Composable
    override fun MerchConfirmedSection(
        state: EntryForm2.SingleTextState,
        confirmed: SnapshotStateList<MerchInput>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        showUnknownIndicator: Boolean,
    ) {
        val merchById = merchById()
        val initialConfirmed = remember(merchById, initialArtist?.merchConfirmed, initialArtist?.merchConfirmedIds) {
            initialArtist?.confirmedMerchInputs(merchById).orEmpty()
        }

        val listRevertDialogStateConfirmed = rememberListRevertDialogState(initialConfirmed)
        BasicMultiTextSection(
            state = state,
            header = {
                FormHeaderIconAndTitle(
                    CustomIcons.Package2,
                    Res.string.alley_edit_artist_edit_merch_confirmed
                )
            },
            initialItems = initialConfirmed,
            equalsComparison = { it.name },
            items = confirmed,
            predictions = merchPredictions,
            itemToCommitted = MerchInput::Custom,
            itemToText = { it.name },
            itemToSubText = {
                when (it) {
                    is MerchInput.Custom -> null
                    is MerchInput.Merch -> it.info.notes
                }
            },
            itemToSerializedValue = { it.name },
            leadingIcon = {
                if (it is MerchInput.Custom && showUnknownIndicator) {
                    UnrecognizedTagIcon()
                }
            },
            predictionToText = {
                when (it) {
                    is MerchInput.Custom -> "\"${it.name}\""
                    is MerchInput.Merch -> it.name
                }
            },
            listRevertDialogState = listRevertDialogStateConfirmed,
        )

        ListFieldRevertDialog(
            dialogState = listRevertDialogStateConfirmed,
            label = Res.string.alley_edit_artist_edit_merch_confirmed,
            items = confirmed,
            itemsToText = { it.joinToString { it.name } },
        )
    }

    @Composable
    override fun NotesSection(
        state: EntryForm2.SingleTextState,
        initialValue: String?,
        header: StringResource,
        label: @Composable (() -> Unit)?,
    ) {
        val revertDialogState = rememberRevertDialogState(initialValue)
        NotesSection(state, revertDialogState, header, label)
    }

    @Composable
    private fun rememberRevertDialogState(initialValue: String?): RevertDialogState {
        val positiveColor = AlleyTheme.colorScheme.positive
        return remember(initialArtist, initialValue) {
            RevertDialogState(positiveColor, initialArtist, initialValue.orEmpty())
        }
    }
}

object ArtistForm {

    @Composable
    operator fun invoke(
        state: ArtistFormState,
        errorState: ArtistErrorState,
        initialArtist: () -> ArtistDatabaseEntry.Impl?,
        seriesById: () -> Map<SeriesId, SeriesInfo>,
        seriesPredictions: (String) -> Flow<List<SeriesInput>>,
        merchById: () -> Map<MerchId, MerchInfo>,
        merchPredictions: (String) -> Flow<List<MerchInput>>,
        modifier: Modifier = Modifier,
        forceLockId: Boolean = false,
        showStatus: Boolean = true,
        showImages: Boolean = false,
        showEditorNotes: Boolean = true,
        forceLocked: Boolean = false,
        showUnknownIndicator: Boolean = true,
        onClickEditImages: ((NavigationRequestKey<List<EditImage>>, List<EditImage>) -> Unit)? = null,
    ) {
        val hasImages by remember { derivedStateOf { state.images.isNotEmpty() } }
        val showSeriesConfirmed by remember(forceLocked) {
            derivedStateOf { forceLocked || hasImages || state.series.confirmed.isNotEmpty() }
        }
        val showMerchConfirmed by remember(forceLocked) {
            derivedStateOf { forceLocked || hasImages || state.merch.confirmed.isNotEmpty() }
        }
        var showSeriesInferred by rememberSaveable(hasImages) { mutableStateOf(!hasImages) }
        var showMerchInferred by rememberSaveable(hasImages) { mutableStateOf(!hasImages) }
        val focusState = rememberFocusState(
            listOfNotNull(
                state.editorState.status.takeIf { showStatus },
                state.editorState.id,
                state.info.booth,
                state.info.name,
                state.info.summary,
                state.links.stateSocialLinks,
                state.links.stateStoreLinks,
                state.links.statePortfolioLinks,
                state.links.stateCatalogLinks,
                state.links.stateCommissions,
                state.series.stateInferred.takeIf { showSeriesInferred },
                state.series.stateConfirmed.takeIf { showSeriesConfirmed },
                state.merch.stateInferred.takeIf { showMerchInferred },
                state.merch.stateConfirmed.takeIf { showMerchConfirmed },
                state.info.notes,
                state.editorState.editorNotes.takeIf { showEditorNotes },
            )
        )
        ArtistForm(
            focusState = focusState,
            initialArtist = initialArtist,
            forceLocked = forceLocked,
            modifier = modifier
        ) ArtistFormScope@{
            MetadataSection(state.metadata)
            PasteLinkSection(state = state.links)
            if (showStatus) {
                StatusSection(state = state.editorState.status, metadata = state.metadata)
            }

            if (showImages) {
                val requestKey = rememberNavigationRequestKey(ImagesEditScreen.REQUEST_KEY)
                ImagesSection(
                    images = state.images,
                    requestKey = requestKey,
                    onClickEditImages = if (onClickEditImages == null) null else {
                        {
                            onClickEditImages(requestKey, state.images.toList())
                        }
                    },
                )
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                this@ArtistFormScope.ProfileImageSection(
                    image = { state.profileImage },
                    onImageSelected = { state.profileImage = it },
                )

                this@ArtistFormScope.IdSection(
                    state = state.editorState.id,
                    forceLock = forceLockId,
                    errorText = errorState.idErrorMessage,
                )
            }
            InfoSections(state.info, boothErrorMessage = errorState.boothErrorMessage)

            LinkSections(
                state = state.links,
                linksErrorMessage = errorState.socialLinksErrorMessage,
                storeLinksErrorMessage = errorState.storeLinksErrorMessage,
                portfolioLinksErrorMessage = errorState.portfolioLinksErrorMessage,
                catalogLinksErrorMessage = errorState.catalogLinksErrorMessage,
            )

            SeriesInferredSection(
                state = state.series.stateInferred,
                inferred = state.series.inferred,
                seriesById = seriesById,
                seriesPredictions = seriesPredictions,
                showItems = { showSeriesInferred },
                onShowItems = { showSeriesInferred = it },
                initiallyHide = hasImages,
                showUnknownIndicator = showUnknownIndicator,
            )

            if (showSeriesConfirmed) {
                SeriesConfirmedSection(
                    state = state.series.stateConfirmed,
                    confirmed = state.series.confirmed,
                    seriesById = seriesById,
                    seriesPredictions = seriesPredictions,
                    showUnknownIndicator = showUnknownIndicator,
                )
            }

            MerchInferredSection(
                state = state.merch.stateInferred,
                inferred = state.merch.inferred,
                merchById = merchById,
                merchPredictions = merchPredictions,
                showItems = { showMerchInferred },
                onShowItems = { showMerchInferred = it },
                initiallyHide = hasImages,
                showUnknownIndicator = showUnknownIndicator,
            )

            if (showMerchConfirmed) {
                MerchConfirmedSection(
                    state = state.merch.stateConfirmed,
                    confirmed = state.merch.confirmed,
                    merchById = merchById,
                    merchPredictions = merchPredictions,
                    showUnknownIndicator = showUnknownIndicator,
                )
            }

            NotesSection(state.info.notes, this@ArtistFormScope.initialArtist?.notes)
            if (showEditorNotes) {
                NotesSection(
                    state = state.editorState.editorNotes,
                    initialValue = this@ArtistFormScope.initialArtist?.editorNotes,
                    header = Res.string.alley_edit_artist_edit_editor_notes,
                )
            }
        }
    }

    @Composable
    operator fun invoke(
        focusState: EntryForm2.FocusState,
        initialArtist: () -> ArtistDatabaseEntry.Impl?,
        modifier: Modifier = Modifier,
        forceLocked: Boolean = false,
        content: @Composable ArtistFormScope.() -> Unit,
    ) {
        EntryForm2(forceLocked = forceLocked, focusState = focusState, modifier = modifier) {
            val scope = remember(this, initialArtist) {
                object : ArtistFormScopeImpl(this) {
                    override val initialArtist: ArtistDatabaseEntry.Impl?
                        get() = initialArtist()
                }
            }
            scope.content()
        }
    }

    internal fun processPastedLink(
        state: ArtistFormState.LinksState,
        link: String,
    ) {
        if (link.length < 6) return
        val fixedLink = Uri.parseOrNull(link)
            ?.buildUpon()
            ?.clearQuery()
            ?.scheme("https")
            ?.toString()
            ?: link
        val linkModel = LinkModel.parse(fixedLink)

        when (linkModel.type.category) {
            LinkCategory.PORTFOLIOS -> {
                if (!state.portfolioLinks.contains(linkModel)) {
                    state.portfolioLinks += linkModel
                    state.statePortfolioLinks.lockState = EntryLockState.UNLOCKED
                }
            }
            LinkCategory.SOCIALS,
            LinkCategory.SUPPORT,
                -> {
                if (!state.socialLinks.contains(linkModel)) {
                    state.socialLinks += linkModel
                    state.stateSocialLinks.lockState = EntryLockState.UNLOCKED
                }
            }
            LinkCategory.STORES -> {
                if (!state.storeLinks.contains(linkModel)) {
                    state.storeLinks += linkModel
                    state.stateStoreLinks.lockState = EntryLockState.UNLOCKED
                }
            }
            LinkCategory.COMMISSIONS -> {
                val commissionModel = CommissionModel.parse(fixedLink)
                if (!state.commissions.contains(commissionModel)) {
                    state.commissions += commissionModel
                    state.stateCommissions.lockState = EntryLockState.UNLOCKED
                }
            }
            LinkCategory.OTHER -> Unit // TODO: Show an error?
        }
    }

    @Composable
    internal fun ShowInferredButton(
        showingInferred: Boolean,
        onClick: (requestShowInferred: Boolean) -> Unit,
    ) {
        TooltipIconButton(
            icon = if (showingInferred) {
                Icons.Default.Visibility
            } else {
                Icons.Default.VisibilityOff
            },
            tooltipText = stringResource(
                if (showingInferred) {
                    Res.string.alley_edit_artist_edit_action_hide_inferred
                } else {
                    Res.string.alley_edit_artist_edit_action_show_inferred
                }
            ),
            onClick = { onClick(!showingInferred) },
        )
    }

    @Stable
    class AddUniqueErrorState<T, R : Comparable<R>>(
        private val items: SnapshotStateList<T>,
        private val state: EntryForm2.SingleTextState,
        private val sortValue: ((T) -> R)?,
        private val scope: CoroutineScope,
        private val errorMessageText: String,
    ) {
        var errorMessage by mutableStateOf<String?>(null)
            private set

        fun addAndEnforceUnique(value: T) {
            // TODO: There must be a better way to do this
            val addSuccessful = Snapshot.withMutableSnapshot {
                val addSuccessful = if (sortValue == null) {
                    if (items.contains(value)) {
                        false
                    } else {
                        items.add(value)
                    }
                } else {
                    items.insertSorted(value, sortValue)
                }
                if (!addSuccessful) {
                    errorMessage = errorMessageText
                }
                // Still clear existing input so that if editor enters a duplicate,
                // they don't have to manually clear the text to move on
                state.value.clearText()
                addSuccessful
            }
            if (!addSuccessful) {
                scope.launch {
                    delay(2.seconds)
                    errorMessage = null
                }
            }
        }
    }

    /**
     * Workaround a potential concurrent modification bug:
     * https://issuetracker.google.com/issues/272334463
     *
     * Should be called inside [Snapshot.withMutableSnapshot]
     */
    private fun <T, R : Comparable<R>> SnapshotStateList<T>.insertSorted(
        value: T,
        sortValue: (T) -> R,
    ): Boolean {
        return try {
            val list = this.toList()
            if (list.contains(value)) return false
            val updated = (list + value).sortedBy(sortValue)
            val insertIndex = updated.indexOf(value)
            add(index = insertIndex, element = value)
            if (toList() != updated) {
                clear()
                addAll(updated)
            }
            true
        } catch (t: Throwable) {
            t.printStackTrace()
            true
        }
    }
}
