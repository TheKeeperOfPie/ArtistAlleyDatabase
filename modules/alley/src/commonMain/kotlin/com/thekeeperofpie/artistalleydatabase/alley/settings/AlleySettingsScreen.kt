package com.thekeeperofpie.artistalleydatabase.alley.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.createSavedStateHandle
import artistalleydatabase.modules.alley.generated.resources.Res
import artistalleydatabase.modules.alley.generated.resources.alley_author_link
import artistalleydatabase.modules.alley.generated.resources.alley_server_link
import artistalleydatabase.modules.alley.generated.resources.alley_settings_about_libraries
import artistalleydatabase.modules.alley.generated.resources.alley_settings_clear_action
import artistalleydatabase.modules.alley.generated.resources.alley_settings_clear_confirm
import artistalleydatabase.modules.alley.generated.resources.alley_settings_clear_local_data
import artistalleydatabase.modules.alley.generated.resources.alley_settings_clear_local_data_explanation
import artistalleydatabase.modules.alley.generated.resources.alley_settings_clear_local_data_summary
import artistalleydatabase.modules.alley.generated.resources.alley_settings_delete_account
import artistalleydatabase.modules.alley.generated.resources.alley_settings_delete_account_action
import artistalleydatabase.modules.alley.generated.resources.alley_settings_delete_account_explanation
import artistalleydatabase.modules.alley.generated.resources.alley_settings_delete_account_summary
import artistalleydatabase.modules.alley.generated.resources.alley_settings_dialog_cancel
import artistalleydatabase.modules.alley.generated.resources.alley_settings_export
import artistalleydatabase.modules.alley.generated.resources.alley_settings_export_summary
import artistalleydatabase.modules.alley.generated.resources.alley_settings_import
import artistalleydatabase.modules.alley.generated.resources.alley_settings_import_file
import artistalleydatabase.modules.alley.generated.resources.alley_settings_import_success
import artistalleydatabase.modules.alley.generated.resources.alley_settings_import_summary
import artistalleydatabase.modules.alley.generated.resources.alley_settings_log_out
import artistalleydatabase.modules.alley.generated.resources.alley_settings_log_out_action
import artistalleydatabase.modules.alley.generated.resources.alley_settings_log_out_explanation
import artistalleydatabase.modules.alley.generated.resources.alley_settings_log_out_summary
import artistalleydatabase.modules.alley.generated.resources.alley_settings_open_metrics
import artistalleydatabase.modules.alley.generated.resources.alley_sheet_link
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownPadding
import com.thekeeperofpie.artistalleydatabase.alley.PlatformSpecificConfig
import com.thekeeperofpie.artistalleydatabase.alley.fullName
import com.thekeeperofpie.artistalleydatabase.alley.models.Logo
import com.thekeeperofpie.artistalleydatabase.alley.secrets.BuildKonfig
import com.thekeeperofpie.artistalleydatabase.alley.ui.InfiniteProgressIndicator
import com.thekeeperofpie.artistalleydatabase.alley.ui.QuestionAnswer
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.Description
import com.thekeeperofpie.artistalleydatabase.icons.filled.FavoriteBorder
import com.thekeeperofpie.artistalleydatabase.icons.filled.Info
import com.thekeeperofpie.artistalleydatabase.settings.ui.SettingsScreen
import com.thekeeperofpie.artistalleydatabase.settings.ui.SettingsSection
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.DataYear
import com.thekeeperofpie.artistalleydatabase.utils_compose.DisplayConstants
import com.thekeeperofpie.artistalleydatabase.utils_compose.LoadingResult
import com.thekeeperofpie.artistalleydatabase.utils_compose.TooltipIconButton
import com.thekeeperofpie.artistalleydatabase.utils_compose.UpIconOption
import com.thekeeperofpie.artistalleydatabase.utils_compose.appendParagraph
import com.thekeeperofpie.artistalleydatabase.utils_preview.AlleyPreview
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

object AlleySettingsScreen {
    @Stable
    class State(
        val sections: List<SettingsSection>,
        val isLoggedIn: () -> Boolean,
    ) {
        var importState by mutableStateOf<LoadingResult<*>>(LoadingResult.empty<Unit>())
    }

    sealed interface Event {
        data class Import(val data: String) : Event
        data class ImportFile(val file: PlatformFile?) : Event
        data object ClearLocalData : Event
        data object DeleteAccount : Event
        data object LogOut : Event
    }
}

@Composable
internal fun AlleySettingsScreen(
    onNavigateBack: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenLibraries: () -> Unit,
    onOpenMetrics: () -> Unit,
    viewModel: AlleySettingsViewModel = assistedMetroViewModel<AlleySettingsViewModel, AlleySettingsViewModel.Factory> {
        create(it.createSavedStateHandle())
    },
) {
    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
        val state = viewModel.state
        SettingsScreen(
            sections = state.sections,
            upIconOption = UpIconOption.Back(onNavigateBack),
            automaticallyInsertDividers = false,
            modifier = Modifier.widthIn(max = DisplayConstants.MAX_CONTENT_WIDTH),
        ) {
            when (it.id) {
                "header" -> Header(onOpenLibraries = onOpenLibraries, onOpenMetrics = onOpenMetrics)
                "footer" -> Footer()
                "export" -> ExportSection(onOpenExport)
                "import" -> ImportSection(
                    state = { state.importState },
                    onResetState = { state.importState = LoadingResult.empty<Unit>() },
                    onClickImport = { viewModel.onEvent(AlleySettingsScreen.Event.Import(it)) },
                    onImportFile = { viewModel.onEvent(AlleySettingsScreen.Event.ImportFile(it)) },
                )
                "clear" -> ClearSection(
                    isLoggedIn = state.isLoggedIn,
                    onClearLocalData = { viewModel.onEvent(AlleySettingsScreen.Event.ClearLocalData) },
                    onLogOut = { viewModel.onEvent(AlleySettingsScreen.Event.LogOut) },
                    onDeleteAccount = { viewModel.onEvent(AlleySettingsScreen.Event.DeleteAccount) }
                )
                "faq" -> FaqSection(
                    onInstallClick = { PlatformSpecificConfig.requestInstall() },
                    onOpenExport = onOpenExport,
                )
                else -> throw IllegalArgumentException()
            }
        }
    }
}

@Composable
private fun Header(onOpenLibraries: () -> Unit, onOpenMetrics: () -> Unit) {
    OutlinedCard(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp).fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val markdownTypography = markdownTypography(
                text = MaterialTheme.typography.titleMedium,
                paragraph = MaterialTheme.typography.titleMedium,
                textLink = TextLinkStyles(
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                        color = MaterialTheme.colorScheme.primary,
                    ).toSpanStyle()
                ),
            )
            val markdownPadding = markdownPadding(
                list = 0.dp,
                listItemTop = 0.dp,
                listItemBottom = 2.dp,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Markdown(
                    content = """
                    Built by [${BuildKonfig.authorOneName}](${BuildKonfig.authorOneUrl}) and
                    [${BuildKonfig.authorTwoName}](${BuildKonfig.authorTwoUrl}) for the
                    [${BuildKonfig.serverName}](${BuildKonfig.serverUrl})
                """.trimIndent(),
                    typography = markdownTypography,
                    padding = markdownPadding,
                    modifier = Modifier.wrapContentHeight()
                )
                Markdown(
                    content = """
                    Anime NYC data provided by volunteers
                    - ${BuildKonfig.authorAnycOneName}
                    - ${BuildKonfig.authorAnycTwoName}
                    - [${BuildKonfig.authorAnycThreeName}](${BuildKonfig.authorAnycThreeUrl})
                """.trimIndent(),
                    typography = markdownTypography,
                    padding = markdownPadding,
                    modifier = Modifier.wrapContentHeight()
                )
                Markdown(
                    content = """
                    Merch icons created by
                    - [${BuildKonfig.merchIconArtistOne}](${BuildKonfig.merchIconArtistOneLink})
                    - [${BuildKonfig.merchIconArtistTwo}](${BuildKonfig.merchIconArtistTwoLink})
                    - [${BuildKonfig.merchIconArtistThree}](${BuildKonfig.merchIconArtistThreeLink})
                    - [${BuildKonfig.merchIconArtistFour}](${BuildKonfig.merchIconArtistFourLink})
                """.trimIndent(),
                    typography = markdownTypography,
                    padding = markdownPadding,
                    modifier = Modifier.wrapContentHeight()
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val uriHandler = LocalUriHandler.current
                Row {
                    TooltipIconButton(
                        icon = Logo.GITHUB.icon,
                        tooltipText = BuildKonfig.authorTwoUrl,
                        onClick = { uriHandler.openUri(BuildKonfig.authorTwoUrl) },
                        contentDescription = stringResource(Res.string.alley_author_link),
                    )

                    TooltipIconButton(
                        icon = Logo.DISCORD.icon,
                        tooltipText = BuildKonfig.serverUrl,
                        onClick = { uriHandler.openUri(BuildKonfig.serverUrl) },
                        contentDescription = stringResource(Res.string.alley_server_link),
                    )
                }

                Row {
                    TooltipIconButton(
                        icon = Icons.Default.Description,
                        tooltipText = BuildKonfig.sheetLink,
                        onClick = { uriHandler.openUri(BuildKonfig.sheetLink) },
                        contentDescription = stringResource(Res.string.alley_sheet_link),
                    )
                    val aboutLibraries = stringResource(Res.string.alley_settings_about_libraries)
                    TooltipIconButton(
                        icon = Icons.Default.Info,
                        tooltipText = aboutLibraries,
                        onClick = onOpenLibraries,
                        contentDescription = aboutLibraries,
                    )
                }

                FilledTonalButton(onClick = onOpenMetrics) {
                    Text(stringResource(Res.string.alley_settings_open_metrics))
                }
            }
        }
    }
}

@Composable
private fun Footer() {
    OutlinedCard(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp).fillMaxWidth()) {
        val colorScheme = MaterialTheme.colorScheme
        val typography = MaterialTheme.typography
        val text = remember(colorScheme, typography) {
            buildAnnotatedString {
                withStyle(typography.labelLarge.toSpanStyle()) {
                    append("Additional information")
                }

                append("\n\n")

                withStyle(typography.labelMedium.toSpanStyle()) {
                    append("Some ANYC data provided by ${BuildKonfig.authorAnycHistoricalOneName} who has since been removed from the project.")
                }

                append("\n\n")

                withStyle(typography.labelMedium.toSpanStyle()) {
                    append("Images are powered by ")
                    withStyle(SpanStyle(color = colorScheme.primary)) {
                        withLink(LinkAnnotation.Url("https://anilist.co")) {
                            append("AniList")
                        }
                    }
                    append(", ")
                    withStyle(SpanStyle(color = colorScheme.primary)) {
                        withLink(LinkAnnotation.Url("https://openlibrary.org")) {
                            append("Open Library")
                        }
                    }
                    append(", ")
                    withStyle(SpanStyle(color = colorScheme.primary)) {
                        withLink(LinkAnnotation.Url("https://store.steampowered.com")) {
                            append("Steam")
                        }
                    }
                    append(", ")
                    withStyle(SpanStyle(color = colorScheme.primary)) {
                        withLink(LinkAnnotation.Url("https://www.themoviedb.org")) {
                            append("TMDB")
                        }
                    }
                    append(", and ")
                    withStyle(SpanStyle(color = colorScheme.primary)) {
                        withLink(LinkAnnotation.Url("https://www.wikipedia.org")) {
                            append("Wikipedia")
                        }
                    }
                    append(".")
                }

                append("\n\n")

                withStyle(typography.labelSmall.toSpanStyle()) {
                    append("This product uses the TMDB API but is not endorsed or certified by TMDB.")
                }
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun ExportSection(onOpenExport: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.alley_settings_export),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.alley_settings_export_summary),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Button(onClick = onOpenExport) {
                Text(text = stringResource(Res.string.alley_settings_export))
            }
        }
    }
}

@Composable
private fun ImportSection(
    state: () -> LoadingResult<*>,
    onResetState: () -> Unit,
    onClickImport: (data: String) -> Unit,
    onImportFile: (PlatformFile?) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        var importData by rememberSaveable { mutableStateOf("") }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.alley_settings_import),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.alley_settings_import_summary),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            val launcher = rememberFilePickerLauncher(onResult = onImportFile)
            Button(onClick = launcher::launch) {
                Text(text = stringResource(Res.string.alley_settings_import_file))
            }

            val enabled by remember {
                derivedStateOf {
                    val state = state()
                    !state.loading && state.error == null && importData.isNotEmpty()
                }
            }
            Button(enabled = enabled, onClick = { onClickImport(importData) }) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = stringResource(Res.string.alley_settings_import))
                    if (state().loading) {
                        InfiniteProgressIndicator()
                    }
                }
            }
        }

        val state = state()
        val error = state.error
        val message = if (state.success) {
            stringResource(Res.string.alley_settings_import_success)
        } else {
            error?.let { "${it.messageText()} ${it.throwable?.message}" }
        }
        if (message != null) {
            Text(
                text = message,
                color = if (error == null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = importData,
            onValueChange = {
                if (state().error != null) {
                    onResetState()
                }
                importData = it
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ActionWithDialog(
    title: @Composable () -> Unit,
    summary: @Composable () -> Unit,
    explanation: @Composable () -> Unit,
    action: @Composable RowScope.() -> Unit,
    confirmLabel: @Composable RowScope.() -> Unit,
    onConfirm: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.weight(1f)) {
            ProvideTextStyle(MaterialTheme.typography.titleMedium, title)
            ProvideTextStyle(MaterialTheme.typography.bodyMedium, summary)
        }

        var showDialog by remember { mutableStateOf(false) }
        Button(onClick = { showDialog = true }, content = action)

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                text = explanation,
                confirmButton = {
                    Button(
                        onClick = {
                            onConfirm()
                            showDialog = false
                        },
                        content = confirmLabel,
                    )
                },
                dismissButton = {
                    Button(onClick = { showDialog = false }) {
                        Text(stringResource(Res.string.alley_settings_dialog_cancel))
                    }
                },
            )
        }
    }
}

@Composable
private fun ClearSection(
    isLoggedIn: () -> Boolean,
    onClearLocalData: () -> Unit,
    onLogOut: () -> Unit,
    onDeleteAccount: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (isLoggedIn()) {
            LoggedInSection(onLogOut = onLogOut, onDeleteAccount = onDeleteAccount)
        } else {
            ClearLocalDataSection(onClearLocalData)
        }
    }
}

@Composable
private fun ClearLocalDataSection(onClear: () -> Unit) {
    ActionWithDialog(
        title = { Text(stringResource(Res.string.alley_settings_clear_local_data)) },
        summary = { Text(stringResource(Res.string.alley_settings_clear_local_data_summary)) },
        action = { Text(stringResource(Res.string.alley_settings_clear_action)) },
        explanation = { Text(stringResource(Res.string.alley_settings_clear_local_data_explanation)) },
        confirmLabel = { Text(stringResource(Res.string.alley_settings_clear_confirm)) },
        onConfirm = onClear,
    )
}

@Composable
private fun LoggedInSection(
    onLogOut: () -> Unit,
    onDeleteAccount: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionWithDialog(
            title = { Text(stringResource(Res.string.alley_settings_log_out)) },
            summary = { Text(stringResource(Res.string.alley_settings_log_out_summary)) },
            action = { Text(stringResource(Res.string.alley_settings_log_out_action)) },
            explanation = { Text(stringResource(Res.string.alley_settings_log_out_explanation)) },
            confirmLabel = { Text(stringResource(Res.string.alley_settings_log_out_action)) },
            onConfirm = onLogOut,
        )

        HorizontalDivider()

        ActionWithDialog(
            title = { Text(stringResource(Res.string.alley_settings_delete_account)) },
            summary = { Text(stringResource(Res.string.alley_settings_delete_account_summary)) },
            action = { Text(stringResource(Res.string.alley_settings_delete_account_action)) },
            explanation = { Text(stringResource(Res.string.alley_settings_delete_account_explanation)) },
            confirmLabel = { Text(stringResource(Res.string.alley_settings_delete_account_action)) },
            onConfirm = onDeleteAccount,
        )
    }
}

@Composable
private fun FaqSection(onInstallClick: () -> Unit, onOpenExport: () -> Unit) {
    OutlinedCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
        Text(
            text = "FAQ",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        QuestionAnswer(
            "What is this?",
            "This site tracks artist alleys from conventions, offering a way to view " +
                    "artist catalogs and stamp rallies ahead of time."
        )

        HorizontalDivider()

        QuestionAnswer(
            question = "How do I use it?",
            answer = {
                appendParagraph("The Artists and Rallies tabs show the entries for the selected con.")
                appendParagraph("You can change the convention/year by clicking the header on each tab.")
                append("If you see an artist you're interested in, click the heart ")
                appendInlineContent("heart")
                append(" to add them to your favorites, which can be viewed in the center tab. This serves as a shopping list for when you're at con.")
            },
            inlineContent = remember {
                mapOf(
                    "heart" to InlineTextContent(
                        Placeholder(
                            width = 1.em,
                            height = 1.em,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        Icon(imageVector = Icons.Filled.FavoriteBorder, contentDescription = null)
                    }
                )
            },
        )

        HorizontalDivider()

        val animeExpo2023 = stringResource(DataYear.ANIME_EXPO_2023.fullName)
        val animeExpo2024 = stringResource(DataYear.ANIME_EXPO_2024.fullName)
        val animeExpo2025 = stringResource(DataYear.ANIME_EXPO_2025.fullName)
        val animeNyc2024 = stringResource(DataYear.ANIME_NYC_2024.fullName)
        val animeNyc2025 = stringResource(DataYear.ANIME_NYC_2025.fullName)
        val colorScheme = MaterialTheme.colorScheme
        // TODO: Add 2026
        QuestionAnswer(
            question = "Can I access the raw data?",
            answer = {
                appendParagraph("The backing database is a series of spreadsheets, which you can find here:")
                val array = arrayOf(
                    animeExpo2023 to BuildKonfig.sheetIdAnimeExpo2023,
                    animeExpo2024 to BuildKonfig.sheetIdAnimeExpo2024,
                    animeExpo2025 to BuildKonfig.sheetIdAnimeExpo2025,
                    animeNyc2024 to BuildKonfig.sheetIdAnimeNyc2024,
                    animeNyc2025 to BuildKonfig.sheetIdAnimeNyc2025,
                )
                array.forEachIndexed { index, (name, sheetId) ->
                    withStyle(SpanStyle(color = colorScheme.primary)) {
                        withLink(LinkAnnotation.Url("https://docs.google.com/spreadsheets/d/$sheetId/view")) {
                            append(name)
                        }
                    }
                    if (index != array.lastIndex) {
                        appendLine()
                    }
                }
            },
        )

        HorizontalDivider()

        if (PlatformSpecificConfig.installable) {
            QuestionAnswer(
                "Can I use this offline?",
                answer = {
                    append("This site can be ")
                    withStyle(
                        SpanStyle(
                            color = colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                        )
                    ) {
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "install",
                                linkInteractionListener = { onInstallClick() },
                            )
                        ) {
                            append("installed as an offline app")
                        }
                    }
                    appendParagraph(
                        ", allowing you to browse during a convention without an" +
                                " internet connection. This may not work on Apple devices, but" +
                                " should work on Android."
                    )
                    withStyle(
                        SpanStyle(
                            color = colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                        )
                    ) {
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "export",
                                linkInteractionListener = { onOpenExport() },
                            )
                        ) {
                            append("Export")
                        }
                    }
                    append(" your favorites to transfer them between desktop and mobile.")
                }
            )

            HorizontalDivider()
        }

        val latestConvention = stringResource(DataYear.LATEST.fullName)
        QuestionAnswer(
            question = "I'm a tabling artist and my info is missing or incorrect",
            answer = {
                append(
                    "If you're tabling at the latest convention ($latestConvention), see the " +
                            "\"Is this you?\" prompt at the bottom of your artist page."
                )
            }
        )

        HorizontalDivider()

        QuestionAnswer(
            question = "I have questions, comments, concerns, suggestions, or feedback",
            answer = {
                append("DM ")
                append(BuildKonfig.authorTwoUsername)
                append(" on Discord or visit us in the ")
                withStyle(SpanStyle(color = colorScheme.primary)) {
                    withLink(LinkAnnotation.Url(BuildKonfig.serverUrl)) {
                        append(BuildKonfig.serverChannel)
                    }
                }
                append(" channel.")
            }
        )

        HorizontalDivider()

        QuestionAnswer(
            question = "What about other conventions besides AX or ANYC?",
            answer = {
                append("We don't plan to tag any other conventions, but check out ")
                withStyle(SpanStyle(color = colorScheme.primary)) {
                    withLink(LinkAnnotation.Url(BuildKonfig.otherConventionsCrossLink)) {
                        append(BuildKonfig.otherConventionsCrossLink)
                    }
                }
                append(" which is another unaffiliated site that tags conventions.")
            }
        )

        HorizontalDivider()

        QuestionAnswer(
            question = "I need to file a takedown request",
            answer = {
                append("Submit the form at ")
                withStyle(SpanStyle(color = colorScheme.primary)) {
                    withLink(LinkAnnotation.Url(BuildKonfig.takedownFormLink)) {
                        append(BuildKonfig.takedownFormLink)
                    }
                }
            }
        )
    }
}

@AlleyPreview
@Composable
private fun HeaderPreview() {
    Header(onOpenLibraries = {}, onOpenMetrics = {})
}

@AlleyPreview
@Composable
private fun FooterPreview() {
    Footer()
}

@AlleyPreview
@Composable
private fun ExportPreview() {
    ExportSection(onOpenExport = {})
}

@AlleyPreview
@Composable
private fun ImportPreview() {
    var state by remember { mutableStateOf(LoadingResult.empty<Unit>()) }
    val scope = rememberCoroutineScope()
    ImportSection(
        state = { state },
        onResetState = { state = LoadingResult.empty() },
        onClickImport = {
            scope.launch {
                state = LoadingResult.loading()
                delay(2.seconds)
                state = LoadingResult.error("Failed to import")
            }
        },
        onImportFile = {},
    )
}

@AlleyPreview
@Composable
private fun ClearLoggedOutPreview() {
    ClearSection(isLoggedIn = { false }, onClearLocalData = {}, onLogOut = {}, onDeleteAccount = {})
}

@AlleyPreview
@Composable
private fun ClearLoggedInPreview() {
    ClearSection(isLoggedIn = { true }, onClearLocalData = {}, onLogOut = {}, onDeleteAccount = {})
}

@AlleyPreview
@Composable
private fun FaqPreview() {
    FaqSection(onInstallClick = {}, onOpenExport = {})
}
