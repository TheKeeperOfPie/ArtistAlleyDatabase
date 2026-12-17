package com.thekeeperofpie.artistalleydatabase.utils_app_state

import androidx.lifecycle.SavedStateHandle
import com.thekeeperofpie.artistalleydatabase.utils.kotlin.ApplicationScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

typealias ApplicationTransformScope = AutomaticTransformScope

@ContributesTo(AppScope::class)
interface ApplicationTransformScopeProvider {

    // TODO: Provide a SavedStateRegistry?
    @SingleIn(AppScope::class)
    @Provides
    fun provideApplicationTransformScope(scope: ApplicationScope): ApplicationTransformScope =
        AutomaticTransformScope(scope, SavedStateHandle(), "app")
}
