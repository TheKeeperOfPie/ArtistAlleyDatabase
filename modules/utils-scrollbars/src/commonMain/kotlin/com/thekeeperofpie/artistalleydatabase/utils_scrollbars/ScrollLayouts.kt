package com.thekeeperofpie.artistalleydatabase.utils_scrollbars

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.composeunstyled.ScrollbarState

@Composable
fun VerticalScrollableWithBar(
    scrollbarState: ScrollbarState,
    modifier: Modifier = Modifier,
    content: @Composable (horizontalContentPadding: Dp) -> Unit,
) {
    BoxWithConstraints(modifier = modifier) {
        // TODO: Merge with :modules:utils-compose DisplayConstants
        val horizontalContentPadding = if (maxWidth > 1200.dp) {
            (maxWidth - 1200.dp) / 2
        } else {
            0.dp
        }
        val windowSizeClass = remember(maxWidth) {
            WindowSizeClass.calculateFromSize(DpSize(maxWidth, 0.dp))
        }
        val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
        if (isExpanded) {
            Row {
                Box(modifier = Modifier.weight(1f)) {
                    content(horizontalContentPadding)
                }
                PrimaryVerticalScrollbar(scrollbarState = scrollbarState)
            }
        } else {
            content(horizontalContentPadding)
            PrimaryVerticalScrollbar(
                scrollbarState = scrollbarState,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}
