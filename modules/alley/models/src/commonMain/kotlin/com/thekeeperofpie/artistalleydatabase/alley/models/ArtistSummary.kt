package com.thekeeperofpie.artistalleydatabase.alley.models

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class ArtistSummary(
    val status: ArtistStatus,
    val id: Uuid,
    val booth: String?,
    val name: String,
    val socialLinks: List<String>,
    val storeLinks: List<String>,
    val portfolioLinks: List<String>,
    val catalogLinks: List<String>,
    val seriesInferred: Set<SerializedSeries>,
    val seriesConfirmed: Set<SerializedSeries>,
    val merchInferred: Set<SerializedMerch>,
    val merchConfirmed: Set<SerializedMerch>,
    val images: List<DatabaseImage>,
)
