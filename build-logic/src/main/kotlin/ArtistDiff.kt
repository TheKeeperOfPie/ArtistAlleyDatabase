import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DatabaseImage
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

// Diffs only capture additions, since removals aren't useful enough to surface to the user
@Serializable
internal data class ArtistDiff(
    val artistId: Uuid,
    val date: LocalDate,
    val booth: String? = null,
    val name: String,
    val seriesInferred: Set<SeriesId>? = null,
    val seriesConfirmed: Set<SeriesId>? = null,
    val merchInferred: Set<MerchId>? = null,
    val merchConfirmed: Set<MerchId>? = null,
    val isBrandNew: Boolean = false,
    val images: List<DatabaseImage>?,
)
