package com.thekeeperofpie.artistalleydatabase.alley.data

import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyDatabaseEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear

fun StampRallyEntry.toStampRallyDatabaseEntry() =
    StampRallyDatabaseEntry(
        year = dataYear,
        id = id,
        fandom = fandom,
        hostTable = tables.firstOrNull().orEmpty(),
        tables = tables,
        links = links,
        tableMin = tableMin,
        totalCost = totalCost,
        prize = prize,
        prizeLimit = prizeLimit,
        prizeMerch = prizeMerch.orEmpty(),
        prizeMerchIds = prizeMerchIds.orEmpty(),
        startTables = startTables.orEmpty(),
        endTables = endTables.orEmpty(),
        series = series,
        seriesIds = seriesIds,
        merch = merch,
        merchIds = merchIds,
        notes = notes,
        images = images,
        confirmed = links.isNotEmpty() || images.isNotEmpty(),
        editorNotes = editorNotes,
        lastEditor = lastEditor,
        lastEditTime = lastEditTime,
    )

// TODO: It should be possible to remove the DataYear parameter
fun StampRallyDatabaseEntry.toStampRallyEntry(dataYear: DataYear) =
    StampRallyEntry(
        id = id,
        dataYear = dataYear,
        fandom = fandom,
        tables = tables,
        links = links,
        tableMin = tableMin,
        totalCost = totalCost,
        prize = prize,
        prizeLimit = prizeLimit,
        prizeMerch = prizeMerch,
        prizeMerchIds = prizeMerchIds,
        startTables = startTables,
        endTables = endTables,
        series = series,
        seriesIds = seriesIds,
        merch = merch,
        merchIds = merchIds,
        notes = notes,
        images = images,
        editorNotes = editorNotes,
        lastEditor = lastEditor,
        lastEditTime = lastEditTime,
    )
