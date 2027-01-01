package com.thekeeperofpie.artistalleydatabase.alley.models

import com.thekeeperofpie.artistalleydatabase.shared.alley.data.ArtistStatus
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

interface ArtistDatabaseEntry {
    val year: DataYear
    val id: String
    val status: ArtistStatus
    val booth: String?
    val name: String
    val summary: String?
    val socialLinks: List<String>
    val storeLinks: List<String>
    val portfolioLinks: List<String>
    val catalogLinks: List<String>
    val driveLink: String?
    val notes: String?
    val commissions: List<String>
    val seriesInferred: List<String>
    val seriesInferredIds: List<SeriesId>
    val seriesConfirmed: List<String>
    val seriesConfirmedIds: List<SeriesId>
    val merchInferred: List<String>
    val merchInferredIds: List<MerchId>
    val merchConfirmed: List<String>
    val merchConfirmedIds: List<MerchId>
    val images: List<DatabaseImage>
    val fallbackImages: List<DatabaseImage>
    val fallbackImageYear: DataYear?
    val profileImage: DatabaseImage?
    val tempImages: List<DatabaseImage>
    val embeds: Map<String, DatabaseImage>
    val editorNotes: String?
    val lastEditor: String?
    val lastEditTime: Instant?
    val verifiedArtist: Boolean
    val newArtist: Boolean

    @Serializable
    data class Impl(
        override val year: DataYear,
        override val id: String,
        override val status: ArtistStatus,
        override val booth: String?,
        override val name: String,
        override val summary: String?,
        override val socialLinks: List<String>,
        override val storeLinks: List<String>,
        override val portfolioLinks: List<String>,
        override val catalogLinks: List<String>,
        override val driveLink: String?,
        override val notes: String?,
        override val commissions: List<String>,
        override val seriesInferred: List<String>,
        override val seriesInferredIds: List<SeriesId>,
        override val seriesConfirmed: List<String>,
        override val seriesConfirmedIds: List<SeriesId>,
        override val merchInferred: List<String>,
        override val merchInferredIds: List<MerchId>,
        override val merchConfirmed: List<String>,
        override val merchConfirmedIds: List<MerchId>,
        val _images: List<DatabaseImage>,
        override val fallbackImageYear: DataYear?,
        override val profileImage: DatabaseImage?,
        override val tempImages: List<DatabaseImage>,
        override val embeds: Map<String, DatabaseImage>,
        override val editorNotes: String?,
        override val lastEditor: String?,
        override val lastEditTime: Instant?,
        override val verifiedArtist: Boolean,
        override val newArtist: Boolean,
    ) : ArtistDatabaseEntry {
        override val images: List<DatabaseImage>
            get() = _images.takeIf { fallbackImageYear == null }.orEmpty()
        override val fallbackImages: List<DatabaseImage>
            get() = _images.takeIf { fallbackImageYear != null }.orEmpty()

    }

    companion object {

        // Need to ignore metadata for equality
        fun hasChanged(before: Impl?, after: Impl?) =
            before?.copy(
                embeds = emptyMap(),
                _images = before._images.map {
                    it.copy(
                        width = null,
                        height = null,
                        color = null,
                    )
                },
                profileImage = before.profileImage?.copy(width = null, height = null, color = null),
                verifiedArtist = false,
                newArtist = false,
                lastEditTime = null,
                lastEditor = null,
            ) != after?.copy(
                embeds = emptyMap(),
                _images = after._images.map {
                    it.copy(
                        width = null,
                        height = null,
                        color = null,
                    )
                },
                profileImage = after.profileImage?.copy(width = null, height = null, color = null),
                verifiedArtist = false,
                newArtist = false,
                lastEditTime = null,
                lastEditor = null,
            )
    }
}

val ArtistDatabaseEntry.isAdult: Boolean
    get() = when (year) {
        DataYear.ANIME_EXPO_2026 -> booth?.let(Booth::fromStringOrNull)?.letters in setOf("U", "V")
        DataYear.ANIME_EXPO_2023,
        DataYear.ANIME_EXPO_2024,
        DataYear.ANIME_EXPO_2025,
        DataYear.ANIME_NYC_2024,
        DataYear.ANIME_NYC_2025,
        DataYear.ANIME_NYC_2026 -> false
    }

fun ArtistDatabaseEntry.toArtistSummary() = ArtistSummary(
    status = status,
    id = Uuid.parse(id),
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
