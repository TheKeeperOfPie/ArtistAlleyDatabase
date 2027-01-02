package com.thekeeperofpie.artistalleydatabase.alley.models

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class ArtistEntryDiff(
    val images: ListDiff<DatabaseImage>?,
    val profileImage: DatabaseImage?,
    val booth: String?,
    val name: String?,
    val summary: String?,
    val notes: String?,
    val socialLinks: ListDiff<String>?,
    val storeLinks: ListDiff<String>?,
    val portfolioLinks: ListDiff<String>?,
    val catalogLinks: ListDiff<String>?,
    val commissions: ListDiff<String>?,
    val seriesInferred: ListDiff<String>?,
    val seriesInferredIds: ListDiff<SeriesId>?,
    val seriesConfirmed: ListDiff<String>?,
    val seriesConfirmedIds: ListDiff<SeriesId>?,
    val merchInferred: ListDiff<String>?,
    val merchInferredIds: ListDiff<MerchId>?,
    val merchConfirmed: ListDiff<String>?,
    val merchConfirmedIds: ListDiff<MerchId>?,
    val formNotes: String,
    val timestamp: Instant,
)
