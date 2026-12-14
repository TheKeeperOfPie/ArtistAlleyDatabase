package com.thekeeperofpie.artistalleydatabase.alley.user.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import artistalleydatabase.modules.alley.user.generated.resources.Res
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_password_action
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_password_action_cancel
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_password_action_submit
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_password_explanation_text
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_password_explanation_title
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_password_placeholder
import artistalleydatabase.modules.alley.user.generated.resources.alley_user_password_prompt
import com.composeunstyled.rememberScrollbarState
import com.thekeeperofpie.artistalleydatabase.utils_compose.text.PasswordTextField
import com.thekeeperofpie.artistalleydatabase.utils_scrollbars.PrimaryVerticalScrollbar
import org.jetbrains.compose.resources.stringResource

@Composable
fun AlleyUserPasswordHeader(onSubmitPassword: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                stringResource(Res.string.alley_user_password_prompt),
                modifier = Modifier.weight(1f)
            )

            var showPasswordPrompt by rememberSaveable { mutableStateOf(false) }
            FilledTonalButton(
                onClick = { showPasswordPrompt = true },
                content = { Text(stringResource(Res.string.alley_user_password_action)) },
            )

            if (showPasswordPrompt) {
                PasswordPrompt(
                    onDismiss = { showPasswordPrompt = false },
                    onSubmitPassword = onSubmitPassword,
                )
            }
        }
    }
}

@Composable
private fun PasswordPrompt(onDismiss: () -> Unit, onSubmitPassword: (String) -> Unit) {
    val password = rememberTextFieldState()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.alley_user_password_explanation_title)) },
        text = {
            Box {
                val scrollState = rememberScrollState()
                var columnHeight by remember { mutableIntStateOf(0) }
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .onSizeChanged { columnHeight = it.height }
                ) {
                    Text(stringResource(Res.string.alley_user_password_explanation_text))
                    PasswordTextField(
                        state = password,
                        placeholder = {
                            Text(stringResource(Res.string.alley_user_password_placeholder))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                PrimaryVerticalScrollbar(
                    scrollbarState = rememberScrollbarState(scrollState),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .height(with(LocalDensity.current) { columnHeight.toDp() })
                )
            }
        },
        confirmButton = {
            val enabled by remember { computedStateOf { password.text.isNotEmpty() } }
            TextButton(
                enabled = enabled,
                onClick = {
                    onSubmitPassword(password.text.toString())
                    onDismiss()
                }
            ) {
                Text(stringResource(Res.string.alley_user_password_action_submit))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.alley_user_password_action_cancel))
            }
        },
    )
}
