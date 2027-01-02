package com.thekeeperofpie.artistalleydatabase.alley.models

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TableMin
import kotlinx.serialization.Serializable
import kotlin.time.Clock
import kotlin.time.Instant

@Serializable
data class StampRallyHistoryEntry(
    val fandom: String?,
    val tables: List<String>?,
    val startTables: Set<String>?,
    val endTables: Set<String>?,
    val links: List<String>?,
    val tableMin: TableMin?,
    val totalCost: Long?,
    val prize: String?,
    val prizeLimit: Long?,
    val prizeMerch: Set<SerializedMerch>?,
    val series: Set<SerializedSeries>?,
    val merch: Set<SerializedMerch>?,
    val notes: String?,
    val images: List<DatabaseImage>?,
    val editorNotes: String?,
    val lastEditor: String?,
    val timestamp: Instant,
    val formTimestamp: Instant?,
) {
    companion object {
        fun create(
            before: StampRallyBackendEntry?,
            after: StampRallyBackendEntry,
            formTimestamp: Instant?,
        ) = StampRallyHistoryEntry(
            fandom = after.fandom.takeIf { it != before?.fandom },
            tables = after.tables.takeIf { it != before?.tables },
            startTables = after.startTables.takeIf { it != before?.startTables },
            endTables = after.endTables.takeIf { it != before?.endTables },
            links = after.links.takeIf { it != before?.links },
            tableMin = after.tableMin.takeIf { it != before?.tableMin },
            totalCost = after.totalCost.takeIf { it != before?.totalCost },
            prize = after.prize.takeIf { it != before?.prize },
            prizeLimit = after.prizeLimit.takeIf { it != before?.prizeLimit },
            prizeMerch = after.prizeMerch.takeIf { it != before?.prizeMerch },
            series = after.series.takeIf { it != before?.series },
            merch = after.merch.takeIf { it != before?.merch },
            notes = after.notes.takeIf { it != before?.notes },
            images = after.images.takeIf { it != before?.images },
            editorNotes = after.editorNotes.takeIf { it != before?.editorNotes },
            lastEditor = after.lastEditor,
            timestamp = after.lastEditTime ?: Clock.System.now(),
            formTimestamp = formTimestamp,
        )

        fun rebuild(
            dataYear: DataYear,
            stampRallyId: String,
            list: List<StampRallyHistoryEntry>,
        ): StampRallyBackendEntry {
            var fandom: String? = null
            var tables: List<String>? = null
            var startTables: Set<String>? = null
            var endTables: Set<String>? = null
            var links: List<String>? = null
            var tableMin: TableMin? = null
            var totalCost: Long? = null
            var prize: String? = null
            var prizeLimit: Long? = null
            var prizeMerch: Set<SerializedMerch>? = null
            var series: Set<SerializedSeries>? = null
            var merch: Set<SerializedMerch>? = null
            var notes: String? = null
            var images: List<DatabaseImage>? = null
            var editorNotes: String? = null
            var lastEditor: String? = null

            list.forEach {
                fandom = fandom ?: it.fandom
                tables = tables ?: it.tables
                startTables = startTables ?: it.startTables
                endTables = endTables ?: it.endTables
                links = links ?: it.links
                tableMin = tableMin ?: it.tableMin
                totalCost = totalCost ?: it.totalCost
                prize = prize ?: it.prize
                prizeLimit = prizeLimit ?: it.prizeLimit
                prizeMerch = prizeMerch ?: it.prizeMerch
                series = series ?: it.series
                merch = merch ?: it.merch
                notes = notes ?: it.notes
                images = images ?: it.images
                editorNotes = editorNotes ?: it.editorNotes
                lastEditor = lastEditor ?: it.lastEditor
            }

            return StampRallyBackendEntry(
                dataYear = dataYear,
                id = stampRallyId,
                fandom = fandom.orEmpty(),
                tables = tables.orEmpty(),
                startTables = startTables.orEmpty(),
                endTables = endTables.orEmpty(),
                links = links.orEmpty(),
                tableMin = tableMin,
                totalCost = totalCost,
                prize = prize,
                prizeLimit = prizeLimit,
                prizeMerch = prizeMerch.orEmpty(),
                series = series.orEmpty(),
                merch = merch.orEmpty(),
                notes = notes,
                images = images.orEmpty(),
                editorNotes = editorNotes,
                lastEditor = lastEditor,
                lastEditTime = Clock.System.now(),
            )
        }

        fun applyOver(initial: StampRallyBackendEntry, entry: StampRallyHistoryEntry) =
            initial.copy(
                fandom = entry.fandom ?: initial.fandom,
                tables = entry.tables ?: initial.tables,
                startTables = entry.startTables ?: initial.startTables,
                endTables = entry.endTables ?: initial.endTables,
                links = entry.links ?: initial.links,
                tableMin = entry.tableMin ?: initial.tableMin,
                totalCost = entry.totalCost ?: initial.totalCost,
                prize = entry.prize ?: initial.prize,
                prizeLimit = entry.prizeLimit ?: initial.prizeLimit,
                prizeMerch = entry.prizeMerch ?: initial.prizeMerch,
                series = entry.series ?: initial.series,
                notes = entry.notes ?: initial.notes,
                images = entry.images ?: initial.images,
                editorNotes = entry.editorNotes ?: initial.editorNotes,
                lastEditor = null,
                lastEditTime = Clock.System.now(),
            )
    }
}
