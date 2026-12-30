import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
internal data class SeriesDiff(
    val date: LocalDate,
    val seriesIds: Map<String, SeriesId>,
)
