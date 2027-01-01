package com.thekeeperofpie.artistalleydatabase.alley.edit.rallies

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateSet
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistTable
import com.thekeeperofpie.artistalleydatabase.alley.edit.EntryEditMetadata
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormMergeBehavior
import com.thekeeperofpie.artistalleydatabase.alley.edit.form.FormUtils
import com.thekeeperofpie.artistalleydatabase.alley.edit.images.EditImage
import com.thekeeperofpie.artistalleydatabase.alley.links.LinkModel
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchInput
import com.thekeeperofpie.artistalleydatabase.alley.merch.merchInputs
import com.thekeeperofpie.artistalleydatabase.alley.merch.prizeMerchInputs
import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.SeriesInfo
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesInput
import com.thekeeperofpie.artistalleydatabase.alley.series.seriesInputs
import com.thekeeperofpie.artistalleydatabase.entry.EntryLockState
import com.thekeeperofpie.artistalleydatabase.entry.form.EntryForm2
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TableMin
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.ComposeSaver
import com.thekeeperofpie.artistalleydatabase.utils_compose.state.StateUtils
import kotlin.time.Clock

@Stable
class StampRallyFormState(
    val metadata: EntryEditMetadata = EntryEditMetadata(),
    val images: SnapshotStateList<EditImage> = SnapshotStateList(),
    val editorState: EditorState = EditorState(),
    val fandom: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val stateTables: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val tables: SnapshotStateList<ArtistTable> = SnapshotStateList(),
    val stateStartTables: EntryForm2.EmptyState = EntryForm2.EmptyState(),
    val startTables: SnapshotStateSet<String> = SnapshotStateSet(),
    val stateEndTables: EntryForm2.EmptyState = EntryForm2.EmptyState(),
    val endTables: SnapshotStateSet<String> = SnapshotStateSet(),
    val stateLinks: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val links: SnapshotStateList<LinkModel> = SnapshotStateList(),
    val tableMin: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val prize: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val prizeLimit: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val statePrizeMerch: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val prizeMerch: SnapshotStateList<MerchInput> = SnapshotStateList(),
    val stateSeries: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val series: SnapshotStateList<SeriesInput> = SnapshotStateList(),
    val stateMerch: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
    val merch: SnapshotStateList<MerchInput> = SnapshotStateList(),
    val notes: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
) {

    object Saver : ComposeSaver<StampRallyFormState, List<Any?>> {
        override fun SaverScope.save(value: StampRallyFormState) = listOf(
            with(EntryEditMetadata.Saver) { save(value.metadata) },
            with(StateUtils.snapshotListJsonSaver<EditImage>()) { save(value.images) },
            with(EditorState.Saver) { save(value.editorState) },
            with(EntryForm2.SingleTextState.Saver) { save(value.fandom) },
            with(EntryForm2.SingleTextState.Saver) { save(value.stateTables) },
            with(StateUtils.snapshotListJsonSaver<ArtistTable>()) { save(value.tables) },
            with(EntryForm2.EmptyState.Saver) { save(value.stateStartTables) },
            with(StateUtils.snapshotSetJsonSaver<String>()) { save(value.startTables) },
            with(EntryForm2.EmptyState.Saver) { save(value.stateEndTables) },
            with(StateUtils.snapshotSetJsonSaver<String>()) { save(value.endTables) },
            with(EntryForm2.SingleTextState.Saver) { save(value.stateLinks) },
            with(StateUtils.snapshotListJsonSaver<LinkModel>()) { save(value.links) },
            with(EntryForm2.SingleTextState.Saver) { save(value.tableMin) },
            with(EntryForm2.SingleTextState.Saver) { save(value.prize) },
            with(EntryForm2.SingleTextState.Saver) { save(value.prizeLimit) },
            with(EntryForm2.SingleTextState.Saver) { save(value.statePrizeMerch) },
            with(StateUtils.snapshotListJsonSaver<MerchInput>()) { save(value.prizeMerch) },
            with(EntryForm2.SingleTextState.Saver) { save(value.stateSeries) },
            with(StateUtils.snapshotListJsonSaver<SeriesInput>()) { save(value.series) },
            with(EntryForm2.SingleTextState.Saver) { save(value.stateMerch) },
            with(StateUtils.snapshotListJsonSaver<MerchInput>()) { save(value.merch) },
            with(EntryForm2.SingleTextState.Saver) { save(value.notes) },
        )

        @Suppress("UNCHECKED_CAST")
        override fun restore(value: List<Any?>) = StampRallyFormState(
            metadata = with(EntryEditMetadata.Saver) { restore(value[0] as List<Any?>) },
            images = with(StateUtils.snapshotListJsonSaver<EditImage>()) { restore(value[1] as String) },
            editorState = with(EditorState.Saver) { restore(value[2] as List<Any>) },
            fandom = with(EntryForm2.SingleTextState.Saver) { restore(value[3]!!) },
            stateTables = with(EntryForm2.SingleTextState.Saver) { restore(value[4]!!) },
            tables = with(StateUtils.snapshotListJsonSaver<ArtistTable>()) { restore(value[5] as String) },
            stateStartTables = with(EntryForm2.EmptyState.Saver) { restore(value[6]!!) },
            startTables = with(StateUtils.snapshotSetJsonSaver<String>()) { restore(value[7] as String) },
            stateEndTables = with(EntryForm2.EmptyState.Saver) { restore(value[8]!!) },
            endTables = with(StateUtils.snapshotSetJsonSaver<String>()) { restore(value[9] as String) },
            stateLinks = with(EntryForm2.SingleTextState.Saver) { restore(value[10]!!) },
            links = with(StateUtils.snapshotListJsonSaver<LinkModel>()) { restore(value[11] as String) },
            tableMin = with(EntryForm2.SingleTextState.Saver) { restore(value[12]!!) },
            prize = with(EntryForm2.SingleTextState.Saver) { restore(value[13]!!) },
            prizeLimit = with(EntryForm2.SingleTextState.Saver) { restore(value[14]!!) },
            statePrizeMerch = with(EntryForm2.SingleTextState.Saver) { restore(value[15]!!) },
            prizeMerch = with(StateUtils.snapshotListJsonSaver<MerchInput>()) { restore(value[16] as String) },
            stateSeries = with(EntryForm2.SingleTextState.Saver) { restore(value[17]!!) },
            series = with(StateUtils.snapshotListJsonSaver<SeriesInput>()) { restore(value[18] as String) },
            stateMerch = with(EntryForm2.SingleTextState.Saver) { restore(value[19]!!) },
            merch = with(StateUtils.snapshotListJsonSaver<MerchInput>()) { restore(value[20] as String) },
            notes = with(EntryForm2.SingleTextState.Saver) { restore(value[21]!!) },
        )
    }

    constructor(stampRallyId: String) : this() {
        editorState.id.value.setTextAndPlaceCursorAtEnd(stampRallyId)
    }

    fun applyDatabaseEntry(
        stampRally: StampRallyDatabaseEntry,
        seriesById: Map<SeriesId, SeriesInfo>,
        merchById: Map<MerchId, MerchInfo>,
        tablesByBooth: Map<String, ArtistTable>,
        mergeBehavior: FormMergeBehavior = FormMergeBehavior.IGNORE,
    ) = apply {
        editorState.applyValues(
            id = stampRally.id,
            editorNotes = stampRally.editorNotes,
            mergeBehavior = mergeBehavior,
        )

        FormUtils.applyValue(this.fandom, stampRally.fandom, mergeBehavior)

        val tables =
            stampRally.tables.map { tablesByBooth[it] ?: ArtistTable(booth = it, name = null) }
        FormUtils.applyValue(this.stateTables, this.tables, tables, mergeBehavior)
        FormUtils.applyValue(
            state = this.stateStartTables,
            set = this.startTables,
            value = stampRally.startTables,
            mergeBehavior = mergeBehavior,
        )
        FormUtils.applyValue(
            state = this.stateEndTables,
            set = this.endTables,
            value = stampRally.endTables,
            mergeBehavior = mergeBehavior,
        )

        FormUtils.applyValue(
            this.stateLinks,
            this.links,
            stampRally.links.map(LinkModel.Companion::parse).sortedBy { it.logo },
            mergeBehavior,
        )

        // TODO: Use dropdown UI
        FormUtils.applyValue(
            this.tableMin,
            stampRally.tableMin?.serializedValue?.toString(),
            mergeBehavior,
        )
        FormUtils.applyValue(this.prize, stampRally.prize, mergeBehavior)
        FormUtils.applyValue(this.prizeLimit, stampRally.prizeLimit?.toString(), mergeBehavior)

        val prizeMerch = stampRally.prizeMerchInputs(merchById)
        FormUtils.applyValue(this.statePrizeMerch, this.prizeMerch, prizeMerch, mergeBehavior)

        val series = stampRally.seriesInputs(seriesById)
        FormUtils.applyValue(this.stateSeries, this.series, series, mergeBehavior)

        val merch = stampRally.merchInputs(merchById)
        FormUtils.applyValue(this.stateMerch, this.merch, merch, mergeBehavior)

        FormUtils.applyValue(this.notes, stampRally.notes, mergeBehavior)

        metadata.lastEditor = stampRally.lastEditor
        metadata.lastEditTime = stampRally.lastEditTime
    }

    fun captureDatabaseEntry(dataYear: DataYear): Pair<List<EditImage>, StampRallyDatabaseEntry> {
        val (id, editorNotes) = editorState.captureValues()
        val links = links.toList().map { it.link }
            .plus(stateLinks.value.text.toString().takeIf { it.isNotBlank() })
            .filterNotNull()
            .distinct()
        val tableMin = tableMin.value.text.toString().toIntOrNull()?.let(TableMin::parseFromValue)
        val images = images.toList()
        val booths = tables.map { it.booth }
        return images to StampRallyDatabaseEntry(
            year = dataYear,
            id = id,
            fandom = fandom.value.text.toString(),
            hostTable = booths.firstOrNull().orEmpty(),
            tables = booths,
            links = links,
            tableMin = tableMin,
            totalCost = when (tableMin) {
                TableMin.Any -> null
                TableMin.Free -> 0
                TableMin.Other -> null
                TableMin.Paid -> null
                is TableMin.Price -> tableMin.usd * tables.size.toLong()
                null -> null
            },
            prize = prize.value.text.toString(),
            prizeLimit = prizeLimit.value.text.toString().toLongOrNull(),
            prizeMerch = prizeMerch.toList().map { it.name },
            prizeMerchIds = prizeMerch.filterIsInstance<MerchInput.Merch>().map { it.info.merchId },
            startTables = startTables.toMutableSet().apply { retainAll(booths) },
            endTables = endTables.toMutableSet().apply { retainAll(booths) },
            series = series.toList().map {
                when (it) {
                    is SeriesInput.Custom -> it.value
                    is SeriesInput.Series -> it.info.seriesId.legacyId
                }
            },
            seriesIds = series.filterIsInstance<SeriesInput.Series>().map { it.info.seriesId },
            merch = merch.toList().map { it.name },
            merchIds = merch.filterIsInstance<MerchInput.Merch>().map { it.info.merchId },
            notes = notes.value.text.toString(),
            images = emptyList(),
            confirmed = false, // TODO: Is tracking confirmed still useful?
            editorNotes = editorNotes,
            lastEditor = null, // This is filled on the backend
            lastEditTime = Clock.System.now(),
        )
    }

    @Stable
    class EditorState(
        val id: EntryForm2.SingleTextState = EntryForm2.SingleTextState(
            initialLockState = EntryLockState.LOCKED,
        ),

        // TODO: Remove this field entirely
        // Intentionally prefixed with "editor" to avoid confusion with regular notes field
        val editorNotes: EntryForm2.SingleTextState = EntryForm2.SingleTextState(),
        deleted: Boolean = false,
    ) {
        var deleted by mutableStateOf(deleted)

        fun applyValues(
            id: String,
            editorNotes: String?,
            mergeBehavior: FormMergeBehavior,
        ) {
            this.id.value.setTextAndPlaceCursorAtEnd(id)
            FormUtils.applyValue(this.editorNotes, editorNotes, mergeBehavior)
        }

        fun captureValues() = InternalDatabaseValues(
            id = id.value.text.toString(),
            editorNotes = editorNotes.value.text.toString(),
        )

        data class InternalDatabaseValues(
            val id: String,
            val editorNotes: String?,
        )

        object Saver : ComposeSaver<EditorState, List<Any>> {
            override fun SaverScope.save(value: EditorState) = listOf(
                with(EntryForm2.SingleTextState.Saver) { save(value.id) },
                with(EntryForm2.SingleTextState.Saver) { save(value.editorNotes) },
                value.deleted,
            )

            override fun restore(value: List<Any>) = EditorState(
                id = with(EntryForm2.SingleTextState.Saver) { restore(value[0]) },
                editorNotes = with(EntryForm2.SingleTextState.Saver) { restore(value[1]) },
                deleted = value[2] as Boolean,
            )
        }
    }
}
