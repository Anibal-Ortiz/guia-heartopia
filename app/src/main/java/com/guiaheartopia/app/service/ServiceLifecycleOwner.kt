package com.guiaheartopia.app.service

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry

/**
 * `LifecycleOwner` mínimo para servicios que crean `ComposeView` fuera de una `Activity`.
 *
 * Sin esto, `ComposeView` lanza `IllegalStateException: ViewTreeLifecycleOwner not found`
 * al intentar crear el recomposer lifecycle-aware.
 */
class ServiceLifecycleOwner : LifecycleOwner {

    private val registry = LifecycleRegistry(this)

    override val lifecycle: Lifecycle
        get() = registry

    init {
        registry.currentState = Lifecycle.State.CREATED
    }

    fun resume() {
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun pause() {
        registry.currentState = Lifecycle.State.STARTED
    }

    fun stop() {
        registry.currentState = Lifecycle.State.CREATED
    }

    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
    }
}
