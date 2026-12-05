package com.thekeeperofpie.artistalleydatabase.alley.user

import androidx.appstate.transform.transform
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.UriHandler
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineScope

@AssistedInject
class AlleyAuthUseCase(
    @Assisted val scope: CoroutineScope,
    val userAuth: AlleyUserAuth,
) {
    val state by transform(State(false, false), scope) {
        val needsPassword = when (userAuth.passwordState) {
            AlleyUserPasswordState.NOT_NEEDED,
            AlleyUserPasswordState.CORRECT,
            null,
                -> false
            AlleyUserPasswordState.MISSING,
            AlleyUserPasswordState.MISMATCH,
                -> true
        }
        State(isLoggedIn = userAuth.isLoggedIn, needsPassword = needsPassword)
    }

    fun onEvent(uriHandler: UriHandler, loginUrl: () -> String, event: Event) {
        when (event) {
            Event.Login -> userAuth.startAuth(uriHandler, loginUrl())
            is Event.SubmitPassword -> userAuth.submitPassword(event.password)
        }
    }

    data class State(
        val isLoggedIn: Boolean,
        val needsPassword: Boolean,
    ) {
        val showHeader get() = !isLoggedIn || needsPassword
    }

    sealed interface Event {
        data object Login : Event
        data class SubmitPassword(val password: String) : Event
    }
}
