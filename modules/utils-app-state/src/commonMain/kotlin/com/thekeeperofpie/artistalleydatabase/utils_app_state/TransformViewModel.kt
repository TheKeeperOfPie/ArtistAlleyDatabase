package com.thekeeperofpie.artistalleydatabase.utils_app_state

import androidx.appstate.transform.DisposableState
import androidx.appstate.transform.RunnableTransformScope
import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty

abstract class TransformViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val transformScope = RunnableTransformScope()

    private val transforms = mutableListOf<DisposableState<*>>()

    init {
        viewModelScope.launch {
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
                container = savedStateHandle.getOrCreateContainer(TRANSFORM_KEY_PREFIX + property.name),
                onUpdate = onUpdate,
            )
            transforms += transform
            ReadOnlyProperty { _, _ -> transform.value }
        }

    companion object {
        private const val TRANSFORM_KEY_PREFIX =
            "com.thekeeperofpie.artistalleydatabase.utils_app_state.TransformViewModel_"
    }
}
