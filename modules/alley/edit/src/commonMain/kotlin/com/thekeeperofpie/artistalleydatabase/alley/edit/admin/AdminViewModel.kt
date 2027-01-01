package com.thekeeperofpie.artistalleydatabase.alley.edit.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hoc081098.flowext.flowFromSuspend
import com.thekeeperofpie.artistalleydatabase.alley.database.ArtistAlleyDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.AlleyEditDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.AlleyEditRemoteDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.AlleyFormRemoteDatabase
import com.thekeeperofpie.artistalleydatabase.alley.edit.data.DebugTestData
import com.thekeeperofpie.artistalleydatabase.alley.edit.remote.RemoteDataDiffer
import com.thekeeperofpie.artistalleydatabase.alley.models.ArtistRemoteEntry
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.utils.ExclusiveProgressJob
import com.thekeeperofpie.artistalleydatabase.utils.buildconfig.BuildConfig
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils.launch
import com.thekeeperofpie.artistalleydatabase.utils_compose.stateInForCompose
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@AssistedInject
class AdminViewModel(
    private val buildConfig: BuildConfig,
    private val database: AlleyEditDatabase,
    private val alleyDatabase: ArtistAlleyDatabase,
    private val editRemoteDatabase: AlleyEditRemoteDatabase,
    private val formRemoteDatabase: AlleyFormRemoteDatabase,
    dispatchers: CustomDispatchers,
    remoteDataDiffer: RemoteDataDiffer,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val createJob = ExclusiveProgressJob(viewModelScope, ::createDatabases)
    private val deleteFakeArtistDataJob =
        ExclusiveProgressJob(viewModelScope, ::deleteFakeArtistData)
    val fakeArtistFormLink = flowFromSuspend { database.fakeArtistFormLink() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    private val remoteSyncFile = MutableStateFlow<PlatformFile?>(null)
    internal val remoteSyncDiff = remoteSyncFile
        .mapLatest {
            if (it == null) {
                emptyList()
            } else {
                remoteDataDiffer.calculateDiff(DataYear.LATEST, it)
            }
        }
        .flowOn(dispatchers.io)
        .stateInForCompose(emptyList())

    internal fun onClickCreate() = createJob.launch()
    internal fun onClickClearFakeArtistData() = deleteFakeArtistDataJob.launch()

    internal fun onRemoteSyncFileChosen(file: PlatformFile?) {
        this.remoteSyncFile.value = file
    }

    internal fun submitRemoteDiff(diff: List<ArtistRemoteEntry>) {
        viewModelScope.launch {
            database.submitRemoteArtistData(DataYear.LATEST, diff)
            remoteSyncFile.value = null
        }
    }

    private suspend fun createDatabases() {
        database.databaseCreate()
        if (buildConfig.isDebug) {
            DebugTestData.initialize(
                alleyDatabase = alleyDatabase,
                editRemoteDatabase = editRemoteDatabase,
                formRemoteDatabase = formRemoteDatabase,
            )
        }
    }

    private suspend fun deleteFakeArtistData() = database.deleteFakeArtistData()

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(savedStateHandle: SavedStateHandle): AdminViewModel
    }
}
