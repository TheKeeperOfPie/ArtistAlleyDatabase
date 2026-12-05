package com.thekeeperofpie.artistalleydatabase.alley.user.ui

import androidx.compose.runtime.Composable
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyAuthUseCase

@Composable
fun AlleyAuthHeader(state: AlleyAuthUseCase.State, onEvent: (AlleyAuthUseCase.Event) -> Unit) {
    if (!state.isLoggedIn) {
        AlleyUserDiscordLoginHeader(onClick = { onEvent(AlleyAuthUseCase.Event.Login) })
    } else if (state.needsPassword) {
        AlleyUserPasswordHeader(
            onSubmitPassword = { onEvent(AlleyAuthUseCase.Event.SubmitPassword(it)) },
        )
    }
}
