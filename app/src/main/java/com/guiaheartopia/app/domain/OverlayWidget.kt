package com.guiaheartopia.app.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Tipo de temporizador de un recuadro flotante. */
@Serializable
enum class TimerMode {
    COUNT_DOWN,
    COUNT_UP,
}

/**
 * Recuadro superpuesto.
 *
 * Se persiste la ubicación y configuración inicial, pero no el valor runtime:
 * al iniciar una nueva sesión `count`, `accumulatedMillis`, `startedAtMillis`
 * y `running` vuelven a cero.
 */
@Serializable
sealed interface OverlayWidget {
    val id: String
    val x: Int
    val y: Int

    fun withPosition(x: Int, y: Int): OverlayWidget
}

@Serializable
@SerialName("counter")
data class CounterWidget(
    override val id: String,
    override val x: Int,
    override val y: Int,
    val initialCount: Int = 0,
    val count: Int = initialCount,
) : OverlayWidget {
    override fun withPosition(x: Int, y: Int): OverlayWidget = copy(x = x, y = y)
}

@Serializable
@SerialName("timer")
data class TimerWidget(
    override val id: String,
    override val x: Int,
    override val y: Int,
    val mode: TimerMode = TimerMode.COUNT_DOWN,
    val durationMillis: Long = 60_000L,
    val accumulatedMillis: Long = 0L,
    val startedAtMillis: Long? = null,
    val running: Boolean = false,
) : OverlayWidget {
    override fun withPosition(x: Int, y: Int): OverlayWidget = copy(x = x, y = y)
}

/** Vuelve el widget a su valor inicial conservando ubicación, tipo y configuración. */
fun resetOverlayRuntime(widget: OverlayWidget): OverlayWidget = when (widget) {
    is CounterWidget -> widget.copy(count = widget.initialCount)
    is TimerWidget -> widget.copy(
        accumulatedMillis = 0L,
        startedAtMillis = null,
        running = false,
    )
}
