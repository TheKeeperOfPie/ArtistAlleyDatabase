package com.thekeeperofpie.artistalleydatabase.alley.models

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.TableMin
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class StampRallyEntryDiff(
    val id: String,
    val images: ListDiff<DatabaseImage>?,
    val fandom: String?,
    val tables: ListDiff<String>?,
    val startTables: ListDiff<String>?,
    val endTables: ListDiff<String>?,
    val links: ListDiff<String>?,
    val tableMin: TableMin?,
    val prize: String?,
    val prizeLimit: Long?,
    val prizeMerch: ListDiff<SerializedMerch>?,
    val series: ListDiff<SerializedSeries>?,
    val merch: ListDiff<SerializedMerch>?,
    val notes: String?,
    val deleted: Boolean,
    val timestamp: Instant,
)
