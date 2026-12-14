package com.thekeeperofpie.artistalleydatabase.alley.edit.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composeunstyled.rememberScrollbarState
import com.thekeeperofpie.artistalleydatabase.utils_compose.currentWindowSizeClass
import com.thekeeperofpie.artistalleydatabase.utils_scrollbars.PrimaryVerticalScrollbar

@Composable
fun ScrollableSideBySide(
    showSecondary: () -> Boolean,
    primary: @Composable ColumnScope.() -> Unit,
    secondary: @Composable ColumnScope.() -> Unit,
    secondaryExpanded: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollStateOne = rememberScrollState()
    val scrollStateTwo = rememberScrollState()

    val primaryContent =
        remember { movableContentOf { columnScope: ColumnScope -> columnScope.primary() } }

    val secondaryContent =
        remember { movableContentOf { columnScope: ColumnScope -> columnScope.secondary() } }

    val secondaryExpandedContent =
        remember { movableContentOf { columnScope: ColumnScope -> columnScope.secondaryExpanded() } }

    val windowSizeClass = currentWindowSizeClass()
    val canShowExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
    if (!canShowExpanded) {
        Box(modifier = modifier) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().verticalScroll(scrollStateOne)
            ) {
                Column(modifier = Modifier.widthIn(max = 960.dp)) {
                    if (showSecondary()) {
                        secondaryContent(this)
                    }
                    primaryContent(this)
                    Spacer(Modifier.height(80.dp))
                }
            }

            PrimaryVerticalScrollbar(
                scrollbarState = rememberScrollbarState(scrollStateOne),
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
        return
    }

    Row(modifier = modifier) {
        Box(modifier = Modifier.weight(1f)) {
            Column(
                horizontalAlignment = if (showSecondary()) Alignment.End else Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().verticalScroll(scrollStateOne)
            ) {
                Column(modifier = Modifier.widthIn(max = 960.dp)) {
                    primaryContent(this)
                    Spacer(Modifier.height(80.dp))
                }
            }

            PrimaryVerticalScrollbar(
                scrollbarState = rememberScrollbarState(scrollStateOne),
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        if (showSecondary()) {
            Box(modifier = Modifier.weight(1f)) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.fillMaxWidth().verticalScroll(scrollStateTwo)
                ) {
                    Column(modifier = Modifier.widthIn(max = 960.dp)) {
                        secondaryExpandedContent(this)
                        Spacer(Modifier.height(80.dp))
                    }
                }

                PrimaryVerticalScrollbar(
                    scrollbarState = rememberScrollbarState(scrollStateTwo),
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}


@Composable
fun ScrollableColumn(content: @Composable ColumnScope.() -> Unit) {
    val scrollState = rememberScrollState()
    Box {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.widthIn(max = 960.dp).verticalScroll(scrollState)) {
                content()
                Spacer(Modifier.height(80.dp))
            }
        }

        PrimaryVerticalScrollbar(
            scrollbarState = rememberScrollbarState(scrollState),
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
fun LazyColumnSideBySide(
    showSecondary: () -> Boolean,
    primary: LazyListScope.() -> Unit,
    secondary: LazyListScope.() -> Unit,
    secondaryExpanded: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    listStateOne: LazyListState = rememberLazyListState(),
) {
    val windowSizeClass = currentWindowSizeClass()
    val canShowExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
    if (!canShowExpanded) {
        Box(modifier = modifier) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyColumn(state = listStateOne, modifier = Modifier.widthIn(max = 960.dp)) {
                    if (showSecondary()) {
                        secondary()
                    }
                    primary()
                    item("bottomSpacer") { Spacer(Modifier.height(80.dp)) }
                }
            }

            PrimaryVerticalScrollbar(
                scrollbarState = rememberScrollbarState(listStateOne),
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
        return
    }

    Row(modifier = modifier) {
        Box(modifier = Modifier.weight(1f)) {
            Column(
                horizontalAlignment = if (showSecondary()) Alignment.End else Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyColumn(state = listStateOne, modifier = Modifier.widthIn(max = 960.dp)) {
                    primary()
                    item("bottomSpacer") { Spacer(Modifier.height(80.dp)) }
                }
            }

            PrimaryVerticalScrollbar(
                scrollbarState = rememberScrollbarState(listStateOne),
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        if (showSecondary()) {
            Column(modifier = Modifier.weight(1f)) {
                secondaryExpanded()
            }
        }
    }
}
