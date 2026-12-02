package com.guiaheartopia.app.service

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner

/**
 * `LifecycleOwner` + `SavedStateRegistryOwner` + `ViewModelStoreOwner` mínimo para servicios
 * que crean `ComposeView` fuera de una `Activity`.
 *
 * Sin `ViewTreeLifecycleOwner`, `setContent` lanza `IllegalStateException:
 * ViewTreeLifecycleOwner not found`. Con solo ese, ahora lanza `Composed into the View which
 * doesn't propagate ViewTreeSavedStateRegistryOwner!`. Por eso se proveen también
 * `ViewTreeSavedStateRegistryOwner` y `ViewTreeViewModelStoreOwner`.
 */
class ServiceLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    private val registry = LifecycleRegistry(this)

    override val lifecycle: Lifecycle
        get() = registry

    private val savedStateController = SavedStateRegistryController.create(this)

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    private val store = ViewModelStore()

    override val viewModelStore: ViewModelStore
        get() = store

    init {
        savedStateController.performRestore(null)
        registry.currentState = Lifecycle.State.CREATED
    }

    fun resume() {
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
        viewModelStore.clear()
    }
}
