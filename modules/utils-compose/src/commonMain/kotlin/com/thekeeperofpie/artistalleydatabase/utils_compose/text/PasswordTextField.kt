package com.thekeeperofpie.artistalleydatabase.utils_compose.text

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import artistalleydatabase.modules.utils_compose.generated.resources.Res
import artistalleydatabase.modules.utils_compose.generated.resources.hide_password
import artistalleydatabase.modules.utils_compose.generated.resources.show_password
import com.thekeeperofpie.artistalleydatabase.icons.Icons
import com.thekeeperofpie.artistalleydatabase.icons.filled.Visibility
import com.thekeeperofpie.artistalleydatabase.icons.filled.VisibilityOff
import org.jetbrains.compose.resources.stringResource

@Composable
fun PasswordTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: @Composable (() -> Unit)? = null,
) {
    var passwordHidden by rememberSaveable { mutableStateOf(true) }
    SecureTextField(
        state = state,
        placeholder = placeholder,
        keyboardOptions =
            KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = if (passwordHidden) {
                    KeyboardType.Password
                } else {
                    KeyboardType.PasswordVisible
                },
            ),
        textObfuscationMode = if (passwordHidden) {
            TextObfuscationMode.System
        } else {
            TextObfuscationMode.Visible
        },
        trailingIcon = {
            val description = stringResource(
                if (passwordHidden) {
                    Res.string.show_password
                } else {
                    Res.string.hide_password
                }
            )
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above
                ),
                tooltip = { PlainTooltip { Text(description) } },
                state = rememberTooltipState(),
            ) {
                IconButton(onClick = { passwordHidden = !passwordHidden }) {
                    val visibilityIcon = if (passwordHidden) {
                        Icons.Filled.VisibilityOff
                    } else {
                        Icons.Filled.Visibility
                    }
                    Icon(imageVector = visibilityIcon, contentDescription = description)
                }
            }
        },
        modifier = modifier,
    )
}
