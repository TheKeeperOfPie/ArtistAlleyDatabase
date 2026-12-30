package com.thekeeperofpie.artistalleydatabase.alley.merch

import androidx.compose.runtime.produceState
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.MerchId
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.ApplicationScope
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_app_state.ApplicationTransformScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlin.uuid.Uuid

@SingleIn(AppScope::class)
@Inject
class MerchCache(
    private val appScope: ApplicationScope,
    private val merchEntryDao: MerchEntryDao,
    private val dispatchers: CustomDispatchers,
    transformScope: ApplicationTransformScope,
) {
    val flows = DataYear.entries.associateWith(::merch)

    val allMerch = flowFromSuspend { merchEntryDao.getMerch().associateBy { it.name } }
        .stateIn(appScope, SharingStarted.WhileSubscribed(), emptyMap())

    val merchTitles by transformScope.transform {
        produceState(emptyMap()) {
            value = merchEntryDao.getMerch()
                .associate {
                    val id = MerchId(Uuid.parse(it.uuid), it.name)
                    id to MerchTitle(id, it.name)
                }
        }.value
    }

    fun merchTags(dataYear: DataYear) = flows[dataYear]!!

    private fun merch(dataYear: DataYear) =
        flowFromSuspend { merchEntryDao.getMerchEntries(dataYear) }
            .mapLatest(::MerchTagData)
            .flowOn(dispatchers.io)
            .stateIn(appScope, SharingStarted.Lazily, MerchTagData(emptyList()))
}
