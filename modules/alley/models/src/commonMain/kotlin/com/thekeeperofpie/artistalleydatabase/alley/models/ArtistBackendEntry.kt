package com.thekeeperofpie.artistalleydatabase.alley.models

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedMerch
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SerializedSeries
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class ArtistBackendEntry(
    val id: Uuid,
    val dataYear: DataYear,
    val status: ArtistStatus?,
    val booth: String?,
    val name: String,
    val summary: String?,
    val socialLinks: List<String>,
    val storeLinks: List<String>,
    val portfolioLinks: List<String>,
    val catalogLinks: List<String>,
    val notes: String?,
    val commissions: List<String>,
    val seriesInferred: Set<SerializedSeries>,
    val seriesConfirmed: Set<SerializedSeries>,
    val merchInferred: Set<SerializedMerch>,
    val merchConfirmed: Set<SerializedMerch>,
    val images: List<DatabaseImage>,
    val tempImages: List<DatabaseImage>?,
    val profileImage: DatabaseImage?,
    val editorNotes: String?,
    val lastEditor: String?,
    val lastEditTime: Instant?,
    val verifiedArtist: Boolean,
) {
    companion object {

        // Need to ignore metadata for equality
        fun hasChanged(before: ArtistBackendEntry?, after: ArtistBackendEntry?) =
            before?.copy(
                images = before.images.map {
                    it.copy(
                        width = null,
                        height = null,
                        color = null,
                    )
                },
                profileImage = before.profileImage?.copy(width = null, height = null, color = null),
                verifiedArtist = false,
                lastEditTime = null,
                lastEditor = null,
            ) != after?.copy(
                images = after.images.map {
                    it.copy(
                        width = null,
                        height = null,
                        color = null,
                    )
                },
                profileImage = after.profileImage?.copy(width = null, height = null, color = null),
                verifiedArtist = false,
                lastEditTime = null,
                lastEditor = null,
            )
    }
}

val ArtistBackendEntry.isAdult: Boolean
    get() = when (dataYear) {
        DataYear.ANIME_EXPO_2026 -> booth?.let(Booth::fromStringOrNull)?.letters in setOf("U", "V")
        DataYear.ANIME_EXPO_2023,
        DataYear.ANIME_EXPO_2024,
        DataYear.ANIME_EXPO_2025,
        DataYear.ANIME_NYC_2024,
        DataYear.ANIME_NYC_2025,
        DataYear.ANIME_NYC_2026 -> false
    }

fun ArtistBackendEntry.toArtistSummary() = ArtistSummary(
    status = status ?: ArtistStatus.UNKNOWN,
    id = id,
    booth = booth,
    name = name,
    socialLinks = socialLinks,
    storeLinks = storeLinks,
    portfolioLinks = portfolioLinks,
    catalogLinks = catalogLinks,
    seriesInferred = seriesInferred,
    seriesConfirmed = seriesConfirmed,
    merchInferred = merchInferred,
    merchConfirmed = merchConfirmed,
    images = images,
)