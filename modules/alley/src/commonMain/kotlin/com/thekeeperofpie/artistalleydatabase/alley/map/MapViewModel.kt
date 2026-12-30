package com.thekeeperofpie.artistalleydatabase.alley.map

import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.artist.ArtistEntryGridModel
import com.thekeeperofpie.artistalleydatabase.alley.database.BoothWithFavorite
import com.thekeeperofpie.artistalleydatabase.alley.database.UserEntryDao
import com.thekeeperofpie.artistalleydatabase.alley.images.AlleyImageUtils
import com.thekeeperofpie.artistalleydatabase.alley.merch.MerchCache
import com.thekeeperofpie.artistalleydatabase.alley.models.Booth
import com.thekeeperofpie.artistalleydatabase.alley.series.SeriesEntryCache
import com.thekeeperofpie.artistalleydatabase.alley.settings.ArtistAlleySettings
import com.thekeeperofpie.artistalleydatabase.alley.user.ArtistUserEntry
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_app_state.TransformViewModel
import com.thekeeperofpie.artistalleydatabase.utils_compose.LoadingResult
import com.thekeeperofpie.artistalleydatabase.utils_compose.getOrPut
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.random.Random

@AssistedInject
class MapViewModel(
    private val artistEntryDao: ArtistEntryDao,
    private val userEntryDao: UserEntryDao,
    private val settings: ArtistAlleySettings,
    private val merchCache: MerchCache,
    private val seriesEntryCache: SeriesEntryCache,
    @Assisted dataYear: () -> DataYear,
    @Assisted savedStateHandle: SavedStateHandle,
) : TransformViewModel(savedStateHandle) {
    val gridData by transform {
        val showOutdatedCatalogs = settings.showOutdatedCatalogs
        val showRandomCatalogImage = settings.showRandomCatalogImage
        val dataYear = dataYear()
        produceState(
            LoadingResult.loading(),
            showOutdatedCatalogs,
            showRandomCatalogImage,
            dataYear
        ) {
            // TODO: This is very inefficient to respond to favorites updates
            // TODO: Pass in DataYear
            userEntryDao.getBoothsWithFavorites(dataYear)
                .mapLatest { booths ->
                    when (dataYear) {
                        DataYear.ANIME_EXPO_2023,
                        DataYear.ANIME_EXPO_2024,
                        DataYear.ANIME_EXPO_2025,
                            -> mapBooths(
                            booths = booths,
                            showOutdatedCatalogs = showOutdatedCatalogs,
                            showRandomCatalogImage = showRandomCatalogImage,
                        )
                        DataYear.ANIME_EXPO_2026 -> mapAnimeExpo2026Booths(
                            booths = booths,
                            showOutdatedCatalogs = showOutdatedCatalogs,
                            showRandomCatalogImage = showRandomCatalogImage,
                        )
                        DataYear.ANIME_NYC_2024 -> mapAnimeNyc2024Booths(
                            booths = booths,
                            showOutdatedCatalogs = showOutdatedCatalogs,
                            showRandomCatalogImage = showRandomCatalogImage,
                        )
                        DataYear.ANIME_NYC_2025 -> mapAnimeNyc2025Booths(
                            booths = booths,
                            showOutdatedCatalogs = showOutdatedCatalogs,
                            showRandomCatalogImage = showRandomCatalogImage,
                        )
                        DataYear.ANIME_NYC_2026 -> mapAnimeNyc2026Booths(
                            booths = booths,
                            showOutdatedCatalogs = showOutdatedCatalogs,
                            showRandomCatalogImage = showRandomCatalogImage,
                        )
                    }
                }
                .mapLatest { tables ->
                    LoadingResult.success(
                        GridData(
                            maxX = tables.maxOfOrNull { it.gridX } ?: 0,
                            maxY = tables.maxOfOrNull { it.gridY } ?: 0,
                            tables = tables,
                        )
                    )
                }
                .collectLatest { value = it }
        }.value
    }
    private val randomSeed =
        savedStateHandle.getOrPut("randomSeed") { Random.nextInt().absoluteValue }
    private val mutationUpdates = MutableSharedFlow<ArtistUserEntry>(5, 5)

    val showOutdatedCatalogs get() = settings.showOutdatedCatalogs

    init {
        viewModelScope.launch(CustomDispatchers.IO) {
            mutationUpdates.collectLatest {
                userEntryDao.insertArtistUserEntry(it)
            }
        }
    }

    private fun mapBooths(
        booths: List<BoothWithFavorite>,
        showOutdatedCatalogs: Boolean,
        showRandomCatalogImage: Boolean,
    ): List<Table> {
        @Suppress("UNCHECKED_CAST")
        val letterToBooths = (booths.groupBy { it.booth?.take(1) }
            .filterKeys { it != null } as Map<String, List<BoothWithFavorite>>)
            .toList()
            .sortedBy { it.first }
        var currentIndex = 0
        return letterToBooths.mapIndexed { letterIndex, pair ->
            pair.second.groupBy { it.booth }
                .mapNotNull { [booth, artists] ->
                    booth?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val tableNumber = booth.filter { it.isDigit() }.toInt()
                    table(
                        booth = booth,
                        gridX = currentIndex,
                        // There's a physical gap not accounted for in the numbers between 41 and 42
                        gridY = if (tableNumber >= 42) tableNumber + 1 else tableNumber,
                        artists = artists,
                        showOutdatedCatalogs = showOutdatedCatalogs,
                        showRandomCatalogImage = showRandomCatalogImage,
                        section = Table.AnimeExpoSection.fromTableNumber(tableNumber),
                    )
                }.also {
                    currentIndex++
                    if (letterIndex == 11) {
                        // There's a large gap between the two halves of the map
                        currentIndex += 4
                    } else if (letterIndex % 2 == 0) {
                        // Skip an extra between every 2 tables
                        currentIndex++
                    }
                }
        }.flatten()
    }

    private fun table(
        booth: String,
        gridX: Int,
        gridY: Int,
        artists: List<BoothWithFavorite>,
        showOutdatedCatalogs: Boolean,
        showRandomCatalogImage: Boolean,
        section: Table.AnimeExpoSection? = null,
    ): Table {
        val primaryArtist =
            artists.firstOrNull { it.images.isNotEmpty() && it.fallbackImageYear == null }
                ?: artists.first()
        val primaryFallbackImageYear = primaryArtist.fallbackImageYear
        val images = if (primaryFallbackImageYear != null && showOutdatedCatalogs) {
            AlleyImageUtils.getArtistImages(
                year = primaryFallbackImageYear,
                images = primaryArtist.images,
            )
        } else {
            AlleyImageUtils.getArtistImagesWithEmbedFallback(
                year = primaryArtist.year,
                images = primaryArtist.images
                    .takeIf { primaryFallbackImageYear == null }
                    .orEmpty(),
                tempImages = primaryArtist.tempImages,
                embeds = primaryArtist.embeds,
            )
        }

        val imageIndex = if (showRandomCatalogImage) {
            images.indices.randomOrNull()
        } else {
            0
        }
        val hasNotes = artists.any { it.hasNotes }
        return if (artists.size == 1) {
            Table.Single(
                year = primaryArtist.year,
                artistId = primaryArtist.id,
                booth = booth,
                section = section,
                image = imageIndex?.let(images::getOrNull),
                imageIndex = imageIndex,
                favorite = primaryArtist.favorite,
                gridX = gridX,
                gridY = gridY,
                isFinalCatalog = primaryArtist.images.isNotEmpty() &&
                        primaryFallbackImageYear == null,
                hasNotes = hasNotes,
            )
        } else {
            Table.Shared(
                year = primaryArtist.year,
                artistIds = artists.map { it.id },
                booth = booth,
                section = section,
                image = imageIndex?.let(images::getOrNull),
                imageIndex = imageIndex,
                favorite = artists.any { it.favorite },
                gridX = gridX,
                gridY = gridY,
                isFinalCatalog = artists.any {
                    primaryArtist.images.isNotEmpty() && primaryFallbackImageYear == null
                },
                hasNotes = hasNotes,
            )
        }
    }

    private fun animeNyc2024IndexX(letter: Char, booth: Int): Int {
        val isEven = (booth % 2) == 0
        if (booth <= 4) {
            // These are irregular enough that they're just hardcoded
            return when (letter) {
                'A' -> -1 // This is okay because there are no odd As so this becomes 0 further down
                'B' -> 1
                'C' -> 5
                'D' -> 8
                'E' -> if (isEven) 11 else 10
                'F' -> 14
                'G' -> 16
                'H' -> 20
                'J' -> 25
                'K' -> 29
                'L' -> 31
                'M' -> 35
                'O' -> 40
                'P' -> 44
                'Q' -> 46
                'R' -> 50
                'T' -> 55
                'U' -> 59
                'V' -> 61
                else -> 0
            } + (if (isEven) 1 else 0)
        }

        val offset = when {
            booth <= 4 -> if (isEven) 0 else -1
            isEven -> 1
            else -> -1
        }
        return (letter - 'A') * 3 + offset - 1
    }

    private fun mapAnimeNyc2024Booths(
        booths: List<BoothWithFavorite>,
        showOutdatedCatalogs: Boolean,
        showRandomCatalogImage: Boolean,
    ): List<Table> {
        @Suppress("UNCHECKED_CAST")
        val letterToBooths = (booths.groupBy { it.booth?.take(1) }
            .filterKeys { it != null } as Map<String, List<BoothWithFavorite>>)
            .toList()
            .sortedBy { it.first }
        return letterToBooths.mapIndexed { _, pair ->
            pair.second.groupBy { it.booth }
                .mapNotNull { (booth, artists) ->
                    booth ?: return@mapNotNull null
                    val tableNumber = booth.filter { it.isDigit() }.toInt()
                    val letter = booth[0]
                    table(
                        booth = booth,
                        gridX = animeNyc2024IndexX(letter, tableNumber),
                        gridY = (tableNumber - 1) / 2 + (if (tableNumber > 4) 1 else 0) + 1,
                        artists = artists,
                        showOutdatedCatalogs = showOutdatedCatalogs,
                        showRandomCatalogImage = showRandomCatalogImage,
                    )
                }
        }.flatten()
    }

    private fun animeNyc2025IndexFrontX(letter: Char, booth: Int): Int? {
        if (booth > 4) return null
        val isEven = (booth % 2) == 0
        // These are irregular enough that they're just hardcoded
        return when (letter) {
            'A' -> -1 // This is okay because there are no odd As so this becomes 0 further down
            'B' -> 1
            'C' -> 5
            'E' -> 11
            'G' -> 16
            'H' -> 20
            'J' -> 26
            'L' -> 32
            'M' -> 34
            'N' -> 38
            'O' -> 40
            'P' -> 44
            'Q' -> 46
            'R' -> 49
            'S' -> 53
            'U' -> 59
            'W' -> 65
            else -> return null
        } + (if (isEven) 1 else 0)
    }

    private fun animeNyc2025IndexX(letter: Char, booth: Int): Int {
        val frontIndex = animeNyc2025IndexFrontX(letter, booth)
        if (frontIndex != null) return frontIndex
        val isEven = (booth % 2) == 0

        val offset = when {
            booth <= 4 -> if (isEven) 0 else -1
            isEven -> 1
            else -> -1
        }
        return (letter - 'A') * 3 + offset - 1
    }

    private fun mapAnimeNyc2025Booths(
        booths: List<BoothWithFavorite>,
        showOutdatedCatalogs: Boolean,
        showRandomCatalogImage: Boolean,
    ): List<Table> {
        @Suppress("UNCHECKED_CAST")
        val letterToBooths = (booths.groupBy { it.booth?.take(1) }
            .filterKeys { it != null } as Map<String, List<BoothWithFavorite>>)
            .toList()
            .sortedBy { it.first }
        return letterToBooths.mapIndexed { _, pair ->
            pair.second.groupBy { it.booth }
                .mapNotNull { (booth, artists) ->
                    booth ?: return@mapNotNull null
                    val tableNumber = booth.filter { it.isDigit() }.toInt()
                    val letter = booth[0]
                    table(
                        booth = booth,
                        gridX = animeNyc2025IndexX(letter, tableNumber),
                        gridY = (tableNumber - 1) / 2 + (if (tableNumber > 4) 1 else 0) +
                                (if (tableNumber > 16) 2 else 1),
                        artists = artists,
                        showOutdatedCatalogs = showOutdatedCatalogs,
                        showRandomCatalogImage = showRandomCatalogImage,
                    )
                }
        }.flatten()
    }

    private val animeNyc2026Booths =
        ('A'..'Z').map { it.toString() } + listOf("AA", "AB", "AC", "AD", "AE")

    private fun animeNyc2026IndexX(booth: Booth): Int {
        val isEven = (booth.number % 2) == 0

        val offset = when {
            booth.number <= 4 && (booth.letters == "AD" || booth.letters == "AE") ->
                if (isEven) 0 else -2
            isEven -> 1
            else -> -1
        }
        return animeNyc2026Booths.indexOf(booth.letters) * 3 + offset + 1
    }

    private fun mapAnimeNyc2026Booths(
        booths: List<BoothWithFavorite>,
        showOutdatedCatalogs: Boolean,
        showRandomCatalogImage: Boolean,
    ): List<Table> {
        @Suppress("UNCHECKED_CAST")
        val letterToBooths = (booths.groupBy { it.booth?.let(Booth::fromStringOrNull) }
            .filterKeys { it != null } as Map<Booth, List<BoothWithFavorite>>)
            .toList()
            .sortedBy { it.first }
        return letterToBooths.mapIndexed { _, pair ->
            pair.second.groupBy { it.booth?.let(Booth::fromStringOrNull) }
                .mapNotNull { (booth, artists) ->
                    booth ?: return@mapNotNull null
                    val tableNumber = booth.number
                    table(
                        booth = booth.toString(),
                        gridX = animeNyc2026IndexX(booth),
                        gridY = (tableNumber - 1) / 2 + (if (tableNumber > 4) 1 else 0) +
                                (if (tableNumber > 18) 2 else 1),
                        artists = artists,
                        showOutdatedCatalogs = showOutdatedCatalogs,
                        showRandomCatalogImage = showRandomCatalogImage,
                    )
                }
        }.flatten()
    }

    private fun animeExpo2026IndexX(letter: Char) = when (letter) {
        'A' -> 0
        'B' -> 2
        'C' -> 3
        'D' -> 5
        'E' -> 6
        'F' -> 8
        'G' -> 9
        'H' -> 11
        'I' -> 12
        'J' -> 14
        'K' -> 15
        'L' -> 17
        'M' -> 22
        'N' -> 24
        'O' -> 25
        'P' -> 27
        'Q' -> 28
        'R' -> 30
        'S' -> 31
        'T' -> 33
        'U' -> 34
        'V' -> 36
        else -> 37
    }

    private fun mapAnimeExpo2026Booths(
        booths: List<BoothWithFavorite>,
        showOutdatedCatalogs: Boolean,
        showRandomCatalogImage: Boolean,
    ): List<Table> {
        @Suppress("UNCHECKED_CAST")
        val letterToBooths = (booths.groupBy { it.booth?.take(1) }
            .filterKeys { it != null } as Map<String, List<BoothWithFavorite>>)
            .toList()
            .sortedBy { it.first }
        return letterToBooths.mapIndexed { _, pair ->
            pair.second.groupBy { it.booth }
                .mapNotNull { (booth, artists) ->
                    booth?.ifEmpty { null } ?: return@mapNotNull null
                    val tableNumber = booth.filter { it.isDigit() }.toInt()
                    val letter = booth[0]
                    table(
                        booth = booth,
                        gridX = animeExpo2026IndexX(letter),
                        gridY = tableNumber,
                        artists = artists,
                        showOutdatedCatalogs = showOutdatedCatalogs,
                        showRandomCatalogImage = showRandomCatalogImage,
                    )
                }
        }.flatten()
    }

    fun onFavoriteToggle(entry: ArtistEntryGridModel, favorite: Boolean) {
        mutationUpdates.tryEmit(entry.userEntry.copy(favorite = favorite))
    }

    fun onIgnoredToggle(entry: ArtistEntryGridModel, ignored: Boolean) {
        mutationUpdates.tryEmit(entry.userEntry.copy(ignored = ignored))
    }

    fun tableEntry(year: DataYear, artistId: String) =
        combine(
            artistEntryDao.getEntry(year, artistId)
                .filterNotNull(),
            snapshotFlow { seriesEntryCache.series },
            merchCache.allMerch,
            ::Triple,
        )
            .mapLatest { [entry, allSeries, allMerch] ->
                ArtistEntryGridModel.buildFromEntry(
                    randomSeed = randomSeed,
                    showOnlyConfirmedTags = false, // This shouldn't matter here
                    entry = entry,
                    allSeries = allSeries,
                    allMerch = allMerch,
                )
            }

    data class GridData(
        val maxX: Int,
        val maxY: Int,
        val tables: List<Table>,
    )

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(dataYear: () -> DataYear, savedStateHandle: SavedStateHandle): MapViewModel
    }
}
