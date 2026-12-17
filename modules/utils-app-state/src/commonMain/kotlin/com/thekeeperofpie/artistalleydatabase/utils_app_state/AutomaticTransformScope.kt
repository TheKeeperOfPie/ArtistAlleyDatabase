package com.thekeeperofpie.artistalleydatabase.utils_app_state

import androidx.appstate.transform.DisposableState
import androidx.appstate.transform.RunnableTransformScope
import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty

class AutomaticTransformScope(
    scope: CoroutineScope,
    private val savedStateHandle: SavedStateHandle,
    private val savedStateKey: String,
) {
    private val transformScope = RunnableTransformScope()

    private val transforms = mutableListOf<DisposableState<*>>()

    init {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                transformScope.run()
            } finally {
                transforms.forEach {
                    val _ = runCatching { it.dispose() }
                }
            }
        }
    }

    fun <T> transform(onUpdate: @Composable () -> T) =
        PropertyDelegateProvider<Any, ReadOnlyProperty<Any, T>> { _, property ->
            val transform = transformScope.launchTransform(
                container = savedStateHandle.getOrCreateContainer("${savedStateKey}_${property.name}"),
                onUpdate = onUpdate,
            )
            transforms += transform
            ReadOnlyProperty { _, _ -> transform.value }
        }
}
