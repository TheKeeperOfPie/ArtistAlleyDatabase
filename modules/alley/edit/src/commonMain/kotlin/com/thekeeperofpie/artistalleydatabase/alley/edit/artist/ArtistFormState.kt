package com.thekeeperofpie.artistalleydatabase.alley.edit.artist

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.thekeeperofpie.artistalleydatabase.alley.edit.EntryEditMetadata
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormMergeBehavior
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormUtils
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.links.CommissionModel
import com.thekeeperofpie.artistalleydatabase.alley.links.LinkModel
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.entry.EntryLockState
import com.thekeeperofpie.artistalleydatabase.entry.form.EntryForm2
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.ComposeSaver
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.StateUtils
import kotlinx.serialization.Serializable
import kotlin.time.Clock
import kotlin.uuid.Uuid

@Stable
class ArtistFormState(
    val metadata: EntryEditMetadata = EntryEditMetadata(),
    profileImage: EditImage? = null,
    val images: SnapshotStateList<EditImage> = SnapshotStateList(),
    val editorState: EditorState = EditorState(),
    val info: InfoState = InfoState(),
    val links: LinksState = LinksState(),
    val series: SeriesState = SeriesState(),
    val merch: MerchState = MerchState(),
) {
    var profileImage by mutableStateOf(profileImage)

    object Saver : ComposeSaver<ArtistFormState, List<Any?>> {
        override fun SaverScope.save(value: ArtistFormState) = listOf(
            with(EntryEditMetadata.Saver) { save(value.metadata) },
            with(StateUtils.nullableJsonSaver<EditImage>()) { save(value.profileImage) },
            with(StateUtils.snapshotListJsonSaver<EditImage>()) { save(value.images) },
            with(EditorState.Saver) { save(value.editorState) },
            with(InfoState.Saver) { save(value.info) },
            with(LinksState.Saver) { save(value.links) },
            with(SeriesState.Saver) { save(value.series) },
            with(MerchState.Saver) { save(value.merch) },
        )

        @Suppress("UNCHECKED_CAST")
        override fun restore(value: List<Any?>) = ArtistFormState(
            metadata = with(EntryEditMetadata.Saver) { restore(value[0] as List<Any?>) },
            profileImage = with(StateUtils.nullableJsonSaver<EditImage>()) { restore(value[1] as String) },
            images = with(StateUtils.snapshotListJsonSaver<EditImage>()) { restore(value[2] as String) },
            editorState = with(EditorState.Saver) { restore(value[3] as List<Any>) },
            info = with(InfoState.Saver) { restore(value[4] as List<Any>) },
            links = with(LinksState.Saver) { restore(value[5] as List<Any>) },
            series = with(SeriesState.Saver) { restore(value[6] as List<Any?>) },
            merch = with(MerchState.Saver) { restore(value[7] as List<Any>) },
        )
    }

    constructor(artistId: Uuid) : this() {
        editorState.id.value.setTextAndPlaceCursorAtEnd(artistId.toString())
    }

    fun applyDatabaseEntry(
        artist: ArtistDatabaseEntry,
        seriesById: Map<SeriesId, SeriesInfo>,
        merchById: Map<MerchId, MerchInfo>,
        mergeBehavior: FormMergeBehavior = FormMergeBehavior.IGNORE,
    ) = apply {
        val status = artist.status
        editorState.applyValues(
            id = artist.id,
            status = status,
            editorNotes = artist.editorNotes,
            mergeBehavior = mergeBehavior,
        )

        info.applyValues(
            booth = artist.booth,
            name = artist.name,
            summary = artist.summary,
            notes = artist.notes,
            mergeBehavior = mergeBehavior,
        )

        links.applyRawValues(
            socialLinks = artist.socialLinks,
            storeLinks = artist.storeLinks,
            portfolioLinks = artist.portfolioLinks,
            catalogLinks = artist.catalogLinks,
            commissions = artist.commissions,
            mergeBehavior = mergeBehavior,
        )

        series.applyValues(
            inferred = artist.seriesInferred,
            inferredIds = artist.seriesInferredIds,
            confirmed = artist.seriesConfirmed,
            confirmedIds = artist.seriesConfirmedIds,
            seriesById = seriesById,
            mergeBehavior = mergeBehavior,
        )
        merch.applyValues(
            inferred = artist.merchInferred,
            inferredIds = artist.merchInferredIds,
            confirmed = artist.merchConfirmed,
            confirmedIds = artist.merchConfirmedIds,
            merchById = merchById,
            mergeBehavior = mergeBehavior,
        )

        metadata.lastEditor = artist.lastEditor
        metadata.lastEditTime = artist.lastEditTime
    }

    fun captureDatabaseEntry(
        dataYear: DataYear,
        verifiedArtist: Boolean,
    ): CapturedState {
        val (id, status, editorNotes) = editorState.captureValues()
        val (booth, name, summary, notes) = info.captureValues()
        val (socialLinks, storeLinks, portfolioLinks, catalogLinks, commissions) = links.captureValues()

        val (seriesInferred, seriesConfirmed) = series.captureValues()
        val (merchInferred, merchConfirmed) = merch.captureValues()

        val images = images.toList()
        return CapturedState(
            profileImage = profileImage,
            images = images,
            artist = ArtistDatabaseEntry.Impl(
                year = dataYear,
                id = id.toString(),
                status = status,
                booth = booth,
                name = name,
                summary = summary,
                socialLinks = socialLinks,
                storeLinks = storeLinks,
                portfolioLinks = portfolioLinks,
                catalogLinks = catalogLinks,
                driveLink = null,
                notes = notes,
                commissions = commissions,
                seriesInferred = seriesInferred.map {
                    when (it) {
                        is SeriesInput.Custom -> it.value
                        is SeriesInput.Series -> it.info.id
                    }
                },
                seriesInferredIds = seriesInferred.filterIsInstance<SeriesInput.Series>()
                    .map { it.info.seriesId },
                seriesConfirmed = seriesConfirmed.map {
                    when (it) {
                        is SeriesInput.Custom -> it.value
                        is SeriesInput.Series -> it.info.id
                    }
                },
                seriesConfirmedIds = seriesConfirmed.filterIsInstance<SeriesInput.Series>()
                    .map { it.info.seriesId },
                merchInferred = merchInferred.map {
                    when (it) {
                        is MerchInput.Custom -> it.value
                        is MerchInput.Merch -> it.info.name
                    }
                },
                merchInferredIds = merchInferred.filterIsInstance<MerchInput.Merch>()
                    .map { it.info.merchId },
                merchConfirmed = merchConfirmed.map {
                    when (it) {
                        is MerchInput.Custom -> it.value
                        is MerchInput.Merch -> it.info.name
                    }
                },
                merchConfirmedIds = merchConfirmed.filterIsInstance<MerchInput.Merch>()
                    .map { it.info.merchId },
                _images = emptyList(),
                fallbackImageYear = null,
                profileImage = null,
                tempImages = emptyList(),
                embeds = emptyMap(),
                editorNotes = editorNotes,
                lastEditor = null, // This is filled on the backend
                lastEditTime = Clock.System.now(),
                verifiedArtist = verifiedArtist,
                newArtist = false,
            )
        )
    }

    @Stable
    class EditorState(
        val id: EntryForm2.SingleTextState = EntryForm2.SingleTextState(
            initialLockState = EntryLockState.LOCKED,
        ),
        val status: EntryForm2.DropdownState = EntryForm2.DropdownState(),

        // TODO: Remove this field entirely
        // Intentionally prefixed with "editor" to avoid confusion with regular notes field
        val editorNotes: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    ) {
        fun applyValues(
            id: String,
            status: ArtistStatus,
            editorNotes: String?,
            mergeBehavior: FormMergeBehavior,
        ) {
            this.id.value.setTextAndPlaceCursorAtEnd(id)
            this.status.selectedIndex = ArtistStatus.entries.indexOf(status)
            FormUtils.applyValue(this.editorNotes, editorNotes, mergeBehavior)
        }

        fun captureValues() = InternalDatabaseValues(
            id = Uuid.parse(id.value.text.toString()),
            status = ArtistStatus.entries[status.selectedIndex],
            editorNotes = editorNotes.value.text.toString(),
        )

        data class InternalDatabaseValues(
            val id: Uuid,
            val status: ArtistStatus,
            val editorNotes: String?,
        )

        object Saver : ComposeSaver<EditorState, List<Any>> {
            override fun SaverScope.save(value: EditorState) = listOf(
                with(EntryForm2.SingleTextState.Saver) { save(value.id) },
                with(EntryForm2.DropdownState.Saver) { save(value.status) },
                with(EntryForm2.SingleTextState.Saver) { save(value.editorNotes) },
            )

            override fun restore(value: List<Any>) = EditorState(
                id = with(EntryForm2.SingleTextState.Saver) { restore(value[0]) },
                status = with(EntryForm2.DropdownState.Saver) { restore(value[1]) },
                editorNotes = with(EntryForm2.SingleTextState.Saver) { restore(value[2]) },
            )
        }
    }

    @Stable
    class InfoState(
        val booth: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val name: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val summary: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val notes: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    ) {
        fun applyValues(
            booth: String?,
            name: String,
            summary: String?,
            notes: String?,
            mergeBehavior: FormMergeBehavior,
        ) {
            FormUtils.applyValue(this.booth, booth, mergeBehavior)
            FormUtils.applyValue(this.name, name, mergeBehavior)
            FormUtils.applyValue(this.summary, summary, mergeBehavior)
            FormUtils.applyValue(this.notes, notes, mergeBehavior)
        }

        fun captureValues() = InfoDatabaseValues(
            booth = booth.value.text.toString(),
            name = name.value.text.toString(),
            summary = summary.value.text.toString(),
            notes = notes.value.text.toString(),
        )

        data class InfoDatabaseValues(
            val booth: String?,
            val name: String,
            val summary: String?,
            val notes: String?,
        )

        object Saver : ComposeSaver<InfoState, List<Any>> {
            override fun SaverScope.save(value: InfoState) = listOf(
                with(EntryForm2.SingleTextState.Saver) { save(value.booth) },
                with(EntryForm2.SingleTextState.Saver) { save(value.name) },
                with(EntryForm2.SingleTextState.Saver) { save(value.summary) },
                with(EntryForm2.SingleTextState.Saver) { save(value.notes) },
            )

            override fun restore(value: List<Any>) = InfoState(
                booth = with(EntryForm2.SingleTextState.Saver) { restore(value[0]) },
                name = with(EntryForm2.SingleTextState.Saver) { restore(value[1]) },
                summary = with(EntryForm2.SingleTextState.Saver) { restore(value[2]) },
                notes = with(EntryForm2.SingleTextState.Saver) { restore(value[3]) },
            )
        }
    }

    @Stable
    class LinksState(
        val stateSocialLinks: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val stateStoreLinks: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val statePortfolioLinks: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val stateCatalogLinks: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val stateCommissions: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val socialLinks: SnapshotStateList<LinkModel> = SnapshotStateList(),
        val storeLinks: SnapshotStateList<LinkModel> = SnapshotStateList(),
        val portfolioLinks: SnapshotStateList<LinkModel> = SnapshotStateList(),
        val catalogLinks: SnapshotStateList<LinkModel> = SnapshotStateList(),
        val commissions: SnapshotStateList<CommissionModel> = SnapshotStateList(),
    ) {
        fun applyValues(
            socialLinks: List<LinkModel>,
            storeLinks: List<LinkModel>,
            portfolioLinks: List<LinkModel>,
            catalogLinks: List<LinkModel>,
            commissions: List<CommissionModel>,
            mergeBehavior: FormMergeBehavior,
        ) {
            FormUtils.applyValue(stateSocialLinks, this.socialLinks, socialLinks, mergeBehavior)
            FormUtils.applyValue(stateStoreLinks, this.storeLinks, storeLinks, mergeBehavior)
            FormUtils.applyValue(
                statePortfolioLinks,
                this.portfolioLinks,
                portfolioLinks,
                mergeBehavior
            )
            FormUtils.applyValue(stateCatalogLinks, this.catalogLinks, catalogLinks, mergeBehavior)
            FormUtils.applyValue(stateCommissions, this.commissions, commissions, mergeBehavior)
        }

        fun applyRawValues(
            socialLinks: List<String>,
            storeLinks: List<String>,
            portfolioLinks: List<String>,
            catalogLinks: List<String>,
            commissions: List<String>,
            mergeBehavior: FormMergeBehavior,
        ) = applyValues(
            socialLinks = socialLinks.map(LinkModel.Companion::parse).sortedBy { it.logo },
            storeLinks = storeLinks.map(LinkModel.Companion::parse).sortedBy { it.logo },
            portfolioLinks = portfolioLinks.map(LinkModel.Companion::parse).sortedBy { it.logo },
            catalogLinks = catalogLinks.map(LinkModel.Companion::parse).sortedBy { it.logo },
            commissions = commissions.map(CommissionModel.Companion::parse),
            mergeBehavior = mergeBehavior,
        )

        fun captureValues(): LinksDatabaseValues {
            val socialLinks = socialLinks.toList().map { it.link }
                .plus(stateSocialLinks.value.text.toString().takeIf { it.isNotBlank() })
                .filterNotNull()
                .distinct()
            val storeLinks = storeLinks.toList().map { it.link }
                .plus(stateStoreLinks.value.text.toString().takeIf { it.isNotBlank() })
                .filterNotNull()
                .distinct()
            val portfolioLinks = portfolioLinks.toList().map { it.link }
                .plus(statePortfolioLinks.value.text.toString().takeIf { it.isNotBlank() })
                .filterNotNull()
                .distinct()
            val catalogLinks = catalogLinks.toList().map { it.link }
                .plus(stateCatalogLinks.value.text.toString().takeIf { it.isNotBlank() })
                .filterNotNull()
                .distinct()
            val commissions = commissions.toList().map { it.serializedValue }
                .plus(stateCommissions.value.text.toString().takeIf { it.isNotBlank() })
                .filterNotNull()
                .distinct()
            return LinksDatabaseValues(
                socialLinks = socialLinks,
                storeLinks = storeLinks,
                portfolioLinks = portfolioLinks,
                catalogLinks = catalogLinks,
                commissions = commissions,
            )
        }

        data class LinksDatabaseValues(
            val socialLinks: List<String>,
            val storeLinks: List<String>,
            val portfolioLinks: List<String>,
            val catalogLinks: List<String>,
            val commissions: List<String>,
        )

        object Saver : ComposeSaver<LinksState, List<Any>> {
            override fun SaverScope.save(value: LinksState) = listOf(
                with(EntryForm2.SingleTextState.Saver) { save(value.stateSocialLinks) },
                with(EntryForm2.SingleTextState.Saver) { save(value.stateStoreLinks) },
                with(EntryForm2.SingleTextState.Saver) { save(value.statePortfolioLinks) },
                with(EntryForm2.SingleTextState.Saver) { save(value.stateCatalogLinks) },
                with(EntryForm2.SingleTextState.Saver) { save(value.stateCommissions) },
                with(StateUtils.snapshotListJsonSaver<LinkModel>()) { save(value.socialLinks) },
                with(StateUtils.snapshotListJsonSaver<LinkModel>()) { save(value.storeLinks) },
                with(StateUtils.snapshotListJsonSaver<LinkModel>()) { save(value.portfolioLinks) },
                with(StateUtils.snapshotListJsonSaver<LinkModel>()) { save(value.catalogLinks) },
                with(StateUtils.snapshotListJsonSaver<CommissionModel>()) { save(value.commissions) },
            )

            override fun restore(value: List<Any>) = LinksState(
                stateSocialLinks = with(EntryForm2.SingleTextState.Saver) { restore(value[0]) },
                stateStoreLinks = with(EntryForm2.SingleTextState.Saver) { restore(value[1]) },
                statePortfolioLinks = with(EntryForm2.SingleTextState.Saver) { restore(value[2]) },
                stateCatalogLinks = with(EntryForm2.SingleTextState.Saver) { restore(value[3]) },
                stateCommissions = with(EntryForm2.SingleTextState.Saver) { restore(value[4]) },
                socialLinks = with(StateUtils.snapshotListJsonSaver<LinkModel>()) { restore(value[5] as String) },
                storeLinks = with(StateUtils.snapshotListJsonSaver<LinkModel>()) { restore(value[6] as String) },
                portfolioLinks = with(StateUtils.snapshotListJsonSaver<LinkModel>()) { restore(value[7] as String) },
                catalogLinks = with(StateUtils.snapshotListJsonSaver<LinkModel>()) { restore(value[8] as String) },
                commissions = with(StateUtils.snapshotListJsonSaver<CommissionModel>()) {
                    restore(value[9] as String)
                },
            )
        }
    }

    @Stable
    class SeriesState(
        val stateInferred: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val stateConfirmed: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val inferred: SnapshotStateList<SeriesInput> = SnapshotStateList(),
        val confirmed: SnapshotStateList<SeriesInput> = SnapshotStateList(),
    ) {
        fun applyValues(
            inferred: List<SeriesInput>,
            confirmed: List<SeriesInput>,
            mergeBehavior: FormMergeBehavior,
        ) {
            FormUtils.applyValue(this.stateInferred, this.inferred, inferred, mergeBehavior)
            FormUtils.applyValue(this.stateConfirmed, this.confirmed, confirmed, mergeBehavior)
        }


        fun applyValues(
            inferred: List<String>,
            inferredIds: List<SeriesId>,
            confirmed: List<String>,
            confirmedIds: List<SeriesId>,
            seriesById: Map<SeriesId, SeriesInfo>,
            mergeBehavior: FormMergeBehavior,
        ) {
            val inferredSeries = inferredIds.mapNotNull { seriesById[it] }.map(SeriesInput::Series)
            val inferredCustom = inferred.toMutableList().apply {
                removeAll { legacyId -> inferredSeries.any { series -> series.info.seriesId.legacyId == legacyId } }
            }.map(SeriesInput::Custom)
            val confirmedSeries = confirmedIds.mapNotNull { seriesById[it] }.map(SeriesInput::Series)
            val confirmedCustom = confirmed.toMutableList().apply {
                removeAll { legacyId -> confirmedSeries.any { series -> series.info.seriesId.legacyId == legacyId } }
            }.map(SeriesInput::Custom)
            applyValues(
                inferred = inferredSeries + inferredCustom,
                confirmed = confirmedSeries + confirmedCustom,
                mergeBehavior = mergeBehavior,
            )
        }

        fun captureValues(): Pair<List<SeriesInput>, List<SeriesInput>> =
            inferred.toList() to confirmed.toList()

        object Saver : ComposeSaver<SeriesState, List<Any?>> {
            override fun SaverScope.save(value: SeriesState) = listOf(
                with(EntryForm2.SingleTextState.Saver) { save(value.stateInferred) },
                with(EntryForm2.SingleTextState.Saver) { save(value.stateConfirmed) },
                with(StateUtils.snapshotListJsonSaver<SeriesInput>()) { save(value.inferred) },
                with(StateUtils.snapshotListJsonSaver<SeriesInput>()) { save(value.confirmed) },
            )

            override fun restore(value: List<Any?>) = SeriesState(
                stateInferred = with(EntryForm2.SingleTextState.Saver) { restore(value[0] as Any) },
                stateConfirmed = with(EntryForm2.SingleTextState.Saver) { restore(value[1] as Any) },
                inferred = with(StateUtils.snapshotListJsonSaver<SeriesInput>()) {
                    restore(value[2] as String)
                },
                confirmed = with(StateUtils.snapshotListJsonSaver<SeriesInput>()) {
                    restore(value[3] as String)
                },
            )
        }
    }

    @Stable
    class MerchState(
        val stateInferred: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val stateConfirmed: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        val inferred: SnapshotStateList<MerchInput> = SnapshotStateList(),
        val confirmed: SnapshotStateList<MerchInput> = SnapshotStateList(),
    ) {
        fun applyValues(
            inferred: List<MerchInput>,
            confirmed: List<MerchInput>,
            mergeBehavior: FormMergeBehavior,
        ) {
            FormUtils.applyValue(this.stateInferred, this.inferred, inferred, mergeBehavior)
            FormUtils.applyValue(this.stateConfirmed, this.confirmed, confirmed, mergeBehavior)
        }

        fun applyValues(
            inferred: List<String>,
            inferredIds: List<MerchId>,
            confirmed: List<String>,
            confirmedIds: List<MerchId>,
            merchById: Map<MerchId, MerchInfo>,
            mergeBehavior: FormMergeBehavior,
        ) {
            val inferredMerch = inferredIds.mapNotNull { merchById[it] }.map(MerchInput::Merch)
            val inferredCustom = inferred.toMutableList().apply {
                removeAll { legacyId -> inferredMerch.any { merch -> merch.info.merchId.legacyId == legacyId } }
            }.map(MerchInput::Custom)
            val confirmedMerch = confirmedIds.mapNotNull { merchById[it] }.map(MerchInput::Merch)
            val confirmedCustom = confirmed.toMutableList().apply {
                removeAll { legacyId -> confirmedMerch.any { merch -> merch.info.merchId.legacyId == legacyId } }
            }.map(MerchInput::Custom)
            applyValues(
                inferred = inferredMerch + inferredCustom,
                confirmed = confirmedMerch + confirmedCustom,
                mergeBehavior = mergeBehavior,
            )
        }

        fun captureValues(): Pair<List<MerchInput>, List<MerchInput>> =
            inferred.toList() to confirmed.toList()

        object Saver : ComposeSaver<MerchState, List<Any>> {
            override fun SaverScope.save(value: MerchState) = listOf(
                with(EntryForm2.SingleTextState.Saver) { save(value.stateInferred) },
                with(EntryForm2.SingleTextState.Saver) { save(value.stateConfirmed) },
                with(StateUtils.snapshotListJsonSaver<MerchInput>()) { save(value.inferred) },
                with(StateUtils.snapshotListJsonSaver<MerchInput>()) { save(value.confirmed) },
            )

            override fun restore(value: List<Any>) = MerchState(
                stateInferred = with(EntryForm2.SingleTextState.Saver) { restore(value[0]) },
                stateConfirmed = with(EntryForm2.SingleTextState.Saver) { restore(value[1]) },
                inferred = with(StateUtils.snapshotListJsonSaver<MerchInput>()) {
                    restore(value[2] as String)
                },
                confirmed = with(StateUtils.snapshotListJsonSaver<MerchInput>()) {
                    restore(value[3] as String)
                },
            )
        }
    }

    // Images separated out to be uploaded and finalized before being applied to the artist
    @Serializable
    data class CapturedState(
        val profileImage: EditImage?,
        val images: List<EditImage>,
        val artist: ArtistDatabaseEntry.Impl,
    )
}
