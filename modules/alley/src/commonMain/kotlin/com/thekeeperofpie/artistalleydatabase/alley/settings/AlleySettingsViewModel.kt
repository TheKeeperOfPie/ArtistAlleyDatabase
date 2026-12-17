package com.thekeeperofpie.artistalleydatabase.alley.settings

import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import artistalleydatabase.modules.alley.generated.resources.Res
import artistalleydatabase.modules.alley.generated.resources.alley_import_failed
import artistalleydatabase.modules.alley.generated.resources.alley_settings_series_language
import artistalleydatabase.modules.alley.generated.resources.alley_settings_theme
import com.thekeeperofpie.artistalleydatabase.alley.database.AlleyExporter
import com.thekeeperofpie.artistalleydatabase.alley.database.ImportExportDao
import com.thekeeperofpie.artistalleydatabase.alley.tags.textWithExplanation
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyAuthUseCase
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyUserAuth
import com.thekeeperofpie.artistalleydatabase.alley.utils.AlleyUtils
import com.thekeeperofpie.artistalleydatabase.anilist.data.AniListLanguageOption
import com.thekeeperofpie.artistalleydatabase.inject.NavigatorScope
import com.thekeeperofpie.artistalleydatabase.settings.ui.SettingsSection
import com.thekeeperofpie.artistalleydatabase.utils.buildconfig.BuildConfig
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.CustomDispatchers
import com.thekeeperofpie.artistalleydatabase.utils_compose.AppThemeSetting
import com.thekeeperofpie.artistalleydatabase.utils_compose.LoadingResult
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.SHA512
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.io.Buffer
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.io.bytestring.toHexString
import kotlinx.io.writeString
import org.jetbrains.compose.resources.stringResource

@AssistedInject
class AlleySettingsViewModel(
    private val buildConfig: BuildConfig,
    private val dispatchers: CustomDispatchers,
    private val settings: ArtistAlleySettings,
    private val exporter: AlleyExporter,
    private val importExportDao: ImportExportDao,
    private val userAuth: AlleyUserAuth,
    authUseCaseFactory: AlleyAuthUseCase.Factory,
    @Assisted savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val themeSection = SettingsSection.Dropdown(
        labelTextRes = Res.string.alley_settings_theme,
        options = AppThemeSetting.entries.filter {
            when (it) {
                AppThemeSetting.AUTO,
                AppThemeSetting.LIGHT,
                AppThemeSetting.DARK,
                AppThemeSetting.BLACK,
                    -> true
                AppThemeSetting.MIKU -> settings.easterEggEnabled
            }
        },
        optionToText = { stringResource(it.textRes) },
        initialSelectedOption = settings.appTheme,
        onItemSelected = { settings.appTheme = it },
    )

    private val seriesLanguageSection = SettingsSection.Dropdown(
        labelTextRes = Res.string.alley_settings_series_language,
        options = AniListLanguageOption.entries,
        optionToText = { stringResource(it.textWithExplanation) },
        initialSelectedOption = settings.languageOption,
        onItemSelected = { settings.languageOption = it },
    )

    val state =
        AlleySettingsScreen.State(
            sections = listOf(
                SettingsSection.Placeholder("header"),
                themeSection,
                seriesLanguageSection,
                SettingsSection.Placeholder("export"),
                SettingsSection.HorizontalDivider("exportDivider", horizontalPadding = 16.dp),
                SettingsSection.Placeholder("import"),
                SettingsSection.HorizontalDivider("importDivider", horizontalPadding = 16.dp),
                SettingsSection.Placeholder("clear"),
                SettingsSection.Placeholder("faq"),
                SettingsSection.Placeholder("footer"),
                SettingsSection.Spacer("bottomSpacer", 80.dp),
            ),
            isLoggedIn = userAuth::isLoggedIn,
        )

    private var importJob: Job? = null

    private val authUseCase = authUseCaseFactory.create(viewModelScope, savedStateHandle)

    fun onEvent(event: AlleySettingsScreen.Event) = when (event) {
        is AlleySettingsScreen.Event.Import -> {
            val previousJob = importJob
            previousJob?.cancel()
            importJob = viewModelScope.launch(dispatchers.io) {
                state.importState = LoadingResult.loading<Unit>()
                try {
                    val hash = CryptographyProvider.Default.get(SHA512)
                        .hasher()
                        .hash(event.data.encodeToByteString())
                        .toHexString()
                    if (hash == "f944c691a9d2c3dc8de634e8c91ffb025d93aad2f050b94c8f2c39c7aac656cb5bb881d9600b18718120ca53f70227ae1db0d15eb93bff0927da1f6becd88b2b") {
                        settings.easterEggEnabled = true
                        settings.appTheme = AppThemeSetting.MIKU
                        state.importState = LoadingResult.success(Unit)
                        return@launch
                    }
                } catch (t: Throwable) {
                    currentCoroutineContext().ensureActive()
                    t.printStackTrace()
                }
                previousJob?.join()
                Buffer().use {
                    it.writeString(event.data.substringAfter("import="))
                    state.importState = exporter.import(it)
                }
            }
        }
        is AlleySettingsScreen.Event.ImportFile -> {
            val previousJob = importJob
            previousJob?.cancel()
            importJob = viewModelScope.launch(dispatchers.io) {
                state.importState = LoadingResult.loading<Unit>()
                previousJob?.join()
                val file = event.file
                if (file == null) {
                    state.importState = LoadingResult.error<Unit>(Res.string.alley_import_failed)
                } else {
                    Buffer().use {
                        it.write(file.readBytes())
                        state.importState = exporter.import(it)
                    }
                }
            }
        }
        AlleySettingsScreen.Event.ClearLocalData -> {
            // TODO: Progress indicator?
            viewModelScope.launch {
                importExportDao.deleteUserData()
            }
        }
        AlleySettingsScreen.Event.DeleteAccount -> authUseCase.onEvent(
            loginUrl = { AlleyUtils.discordLoginUrl(buildConfig.isDebug) },
            deleteAccountUrl = { AlleyUtils.discordDeleteAccountUrl(buildConfig.isDebug) },
            event = AlleyAuthUseCase.Event.DeleteAccount,
        )
        AlleySettingsScreen.Event.LogOut -> authUseCase.onEvent(
            loginUrl = { AlleyUtils.discordLoginUrl(buildConfig.isDebug) },
            deleteAccountUrl = { AlleyUtils.discordDeleteAccountUrl(buildConfig.isDebug) },
            event = AlleyAuthUseCase.Event.LogOut,
        )
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(NavigatorScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(savedStateHandle: SavedStateHandle): AlleySettingsViewModel
    }
}
