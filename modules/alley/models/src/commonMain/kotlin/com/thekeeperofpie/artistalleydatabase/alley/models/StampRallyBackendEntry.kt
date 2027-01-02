package com.thekeeperofpie.artistalleydatabase.alley.models

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TableMin
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class StampRallyBackendEntry(
    val dataYear: DataYear,
    val id: String,
    val fandom: String,
    val tables: List<String>,
    val startTables: Set<String>,
    val endTables: Set<String>,
    val links: List<String>,
    val tableMin: TableMin?,
    val totalCost: Long?,
    val prize: String?,
    val prizeLimit: Long?,
    val prizeMerch: Set<SerializedMerch>,
    val series: Set<SerializedSeries>,
    val merch: Set<SerializedMerch>,
    val notes: String?,
    val images: List<DatabaseImage>,
    val editorNotes: String?,
    val lastEditor: String?,
    val lastEditTime: Instant?,
) {
    companion object {

        const val MAX_STAMP_RALLIES = 10

        // Need to ignore metadata for equality
        fun hasChanged(before: StampRallyBackendEntry?, after: StampRallyBackendEntry) =
            before?.copy(
                images = before.images.map {
                    it.copy(
                        width = null,
                        height = null,
                        color = null,
                    )
                },
                lastEditTime = null,
                lastEditor = null,
            ) != after.copy(
                images = after.images.map {
                    it.copy(
                        width = null,
                        height = null,
                        color = null,
                    )
                },
                lastEditTime = null,
                lastEditor = null,
            )

        fun empty(year: DataYear, id: String) = StampRallyBackendEntry(
            dataYear = year,
            id = id,
            fandom = "",
            tables = emptyList(),
            startTables = emptySet(),
            endTables = emptySet(),
            links = emptyList(),
            tableMin = null,
            totalCost = null,
            prize = null,
            prizeLimit = null,
            prizeMerch = emptySet(),
            series = emptySet(),
            merch = emptySet(),
            notes = null,
            images = emptyList(),
            editorNotes = null,
            lastEditor = null,
            lastEditTime = null,
        )
    }
}

fun StampRallyBackendEntry.toStampRallySummary() = StampRallySummary(
    id = id,
    fandom = fandom,
    hostTable = tables.firstOrNull().orEmpty(),
    tables = tables,
    series = series,
)
