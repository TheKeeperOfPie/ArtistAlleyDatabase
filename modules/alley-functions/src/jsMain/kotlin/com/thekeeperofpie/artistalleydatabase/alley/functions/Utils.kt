package com.thekeeperofpie.artistalleydatabase.alley.functions

import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistBackendEntry
import com.thekeeperofpie.artistalleydatabase.alley.models.StampRallyBackendEntry
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import kotlinx.serialization.json.Json
import org.w3c.fetch.Headers
import org.w3c.fetch.Response
import org.w3c.fetch.ResponseInit

internal object Utils {

    val unauthorizedResponse
        get() = Response(null, ResponseInit(status = 403))

    inline fun <reified T> jsonResponse(value: T, status: Short = 200) = Response(
        body = Json.encodeToString(value),
        init = ResponseInit(status = status, headers = Headers().apply {
            set("Content-Type", "application/json")
        })
    )

    fun literalJsonResponse(value: String) = Response(
        body = value,
        init = ResponseInit(status = 200, headers = Headers().apply {
            set("Content-Type", "application/json")
        })
    )
}

fun com.thekeeperofpie.artistalleydatabase.alley.backend.`data`.ArtistBackendEntry.toArtistBackendEntry() =
    ArtistBackendEntry(
        dataYear = dataYear,
        id = id,
        status = status ?: ArtistStatus.UNKNOWN,
        booth = booth,
        name = name,
        summary = summary,
        socialLinks = socialLinks,
        storeLinks = storeLinks,
        portfolioLinks = portfolioLinks,
        catalogLinks = catalogLinks,
        notes = notes,
        commissions = commissions,
        seriesInferred = seriesInferred,
        seriesConfirmed = seriesConfirmed,
        merchInferred = merchInferred,
        merchConfirmed = merchConfirmed,
        images = images,
        profileImage = profileImage,
        tempImages = tempImages.orEmpty(),
        editorNotes = editorNotes,
        lastEditor = lastEditor,
        lastEditTime = lastEditTime,
        verifiedArtist = verifiedArtist,
    )
fun ArtistBackendEntry.toArtistBackendEntry() =
    com.thekeeperofpie.artistalleydatabase.alley.backend.`data`.ArtistBackendEntry(
        dataYear = dataYear,
        id = id,
        status = status ?: ArtistStatus.UNKNOWN,
        booth = booth,
        name = name,
        summary = summary,
        socialLinks = socialLinks,
        storeLinks = storeLinks,
        portfolioLinks = portfolioLinks,
        catalogLinks = catalogLinks,
        notes = notes,
        commissions = commissions,
        seriesInferred = seriesInferred,
        seriesConfirmed = seriesConfirmed,
        merchInferred = merchInferred,
        merchConfirmed = merchConfirmed,
        images = images,
        profileImage = profileImage,
        tempImages = tempImages.orEmpty(),
        editorNotes = editorNotes,
        lastEditor = lastEditor,
        lastEditTime = lastEditTime,
        verifiedArtist = verifiedArtist,
    )

fun com.thekeeperofpie.artistalleydatabase.alley.backend.data.StampRallyBackendEntry.toStampRallyBackendEntry() =
    StampRallyBackendEntry(
        dataYear = dataYear,
        id = id,
        fandom = fandom,
        tables = tables,
        links = links,
        tableMin = tableMin,
        totalCost = totalCost,
        prize = prize,
        prizeLimit = prizeLimit,
        prizeMerch = prizeMerch.orEmpty(),
        startTables = startTables.orEmpty(),
        endTables = endTables.orEmpty(),
        series = series,
        merch = merch,
        notes = notes,
        images = images,
        editorNotes = editorNotes,
        lastEditor = lastEditor,
        lastEditTime = lastEditTime,
    )

fun StampRallyBackendEntry.toStampRallyBackendEntry() =
    com.thekeeperofpie.artistalleydatabase.alley.backend.data.StampRallyBackendEntry(
        dataYear = dataYear,
        id = id,
        fandom = fandom,
        tables = tables,
        links = links,
        tableMin = tableMin,
        totalCost = totalCost,
        prize = prize,
        prizeLimit = prizeLimit,
        prizeMerch = prizeMerch.orEmpty(),
        startTables = startTables.orEmpty(),
        endTables = endTables.orEmpty(),
        series = series,
        merch = merch,
        notes = notes,
        images = images,
        editorNotes = editorNotes,
        lastEditor = lastEditor,
        lastEditTime = lastEditTime,
    )