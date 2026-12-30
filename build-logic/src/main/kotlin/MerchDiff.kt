import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
internal data class MerchDiff(
    val date: LocalDate,
    val merchIds: Map<String, MerchId>,
)
