package com.thekeeperofpie.artistalleydatabase.alley.series

import androidx.compose.runtime.produceState
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.SeriesId
import com.thekeeperofpie.artistalleydatabase.utils_app_state.ApplicationTransformScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.uuid.Uuid

@SingleIn(AppScope::class)
@Inject
class SeriesEntryCache(
    transformScope: ApplicationTransformScope,
    private val seriesEntryDao: SeriesEntryDao,
) {
    val series by transformScope.transform {
        produceState(emptyMap()) {
            value = seriesEntryDao.getSeriesTitles().associateBy { it.id }
        }.value
    }
    val seriesById by transformScope.transform {
        produceState(emptyMap()) {
            value = seriesEntryDao.getSeriesTitles()
                .associateBy { SeriesId(Uuid.parse(it.uuid), it.id) }
        }.value
    }
}
