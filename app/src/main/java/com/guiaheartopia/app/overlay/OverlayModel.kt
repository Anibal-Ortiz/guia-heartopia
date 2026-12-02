package com.guiaheartopia.app.overlay

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Tipo de botón flotante. */
@Serializable
enum class OverlayKind { TIMER, CLICK }

/**
 * Un botón flotante configurable: temporizador (regresivo o progresivo) o contador de clics.
 * `x`/`y` son píxeles de pantalla; `-1` significa «todavía sin posición» (se coloca solo).
 */
@Serializable
data class OverlayItem(
    val id: String,
    val kind: OverlayKind = OverlayKind.TIMER,
    val name: String = DEFAULT_TIMER_NAME,
    val countDown: Boolean = true,
    val durationSec: Int = 60,
    val clicks: Long = 0,
    val x: Int = -1,
    val y: Int = -1,
)

/** Configuración completa del overlay, guardada como JSON en DataStore. */
@Serializable
data class OverlayConfig(
    /** Interruptor «Temporizador flotante»: muestra u oculta los botones flotantes. */
    val floatingEnabled: Boolean = true,
    val items: List<OverlayItem> = emptyList(),
    /** Posición vertical del tirador del borde izquierdo, en píxeles; `-1` = por defecto. */
    val handleY: Int = -1,
)

const val DEFAULT_TIMER_NAME = "Cuenta"
const val DEFAULT_CLICK_NAME = "Clics"
const val MAX_OVERLAY_ITEMS = 8
const val MAX_DURATION_SEC = 59 * 60 + 59
const val MAX_NAME_LENGTH = 14

object OverlayConfigCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun default(): OverlayConfig = OverlayConfig(
        floatingEnabled = true,
        items = listOf(OverlayItem(id = "t1", kind = OverlayKind.TIMER, name = DEFAULT_TIMER_NAME)),
    )

    fun decode(text: String?): OverlayConfig {
        if (text.isNullOrBlank()) return default()
        return runCatching { json.decodeFromString(OverlayConfig.serializer(), text) }
            .getOrElse { default() }
            .sanitized()
    }

    fun encode(config: OverlayConfig): String =
        json.encodeToString(OverlayConfig.serializer(), config.sanitized())
}

/** Limita valores fuera de rango (datos viejos o manipulados) sin perder la configuración. */
fun OverlayConfig.sanitized(): OverlayConfig = copy(
    items = items.distinctBy { it.id }.take(MAX_OVERLAY_ITEMS).map { item ->
        item.copy(
            name = item.name.take(MAX_NAME_LENGTH),
            durationSec = item.durationSec.coerceIn(0, MAX_DURATION_SEC),
            clicks = item.clicks.coerceAtLeast(0),
        )
    },
)

fun OverlayConfig.canAdd(): Boolean = items.size < MAX_OVERLAY_ITEMS

fun OverlayConfig.addItem(kind: OverlayKind, id: String): OverlayConfig {
    if (!canAdd()) return this
    val item = when (kind) {
        OverlayKind.TIMER -> OverlayItem(id = id, kind = kind, name = DEFAULT_TIMER_NAME)
        OverlayKind.CLICK -> OverlayItem(id = id, kind = kind, name = DEFAULT_CLICK_NAME, countDown = false, durationSec = 0)
    }
    return copy(items = items + item)
}

fun OverlayConfig.removeItem(id: String): OverlayConfig = copy(items = items.filterNot { it.id == id })

fun OverlayConfig.updateItem(id: String, transform: (OverlayItem) -> OverlayItem): OverlayConfig =
    copy(items = items.map { if (it.id == id) transform(it) else it })

/** Nombre visible: si el usuario lo dejó vacío se usa el nombre por defecto del tipo. */
fun OverlayItem.displayName(): String = name.trim().ifEmpty {
    if (kind == OverlayKind.CLICK) DEFAULT_CLICK_NAME else DEFAULT_TIMER_NAME
}

/** Estado en memoria de un temporizador (no se guarda: al reiniciar el servicio parte en cero). */
data class TimerRun(
    val running: Boolean = false,
    val startedAt: Long = 0L,
    val accumulatedMs: Long = 0L,
    val finished: Boolean = false,
    val alertUntil: Long = 0L,
)

object TimerMath {
    fun elapsedMs(run: TimerRun, now: Long): Long =
        run.accumulatedMs + if (run.running) (now - run.startedAt).coerceAtLeast(0) else 0

    /** Segundos a mostrar: restantes (redondeo hacia arriba) en regresiva, transcurridos en progresiva. */
    fun displaySeconds(item: OverlayItem, run: TimerRun, now: Long): Long {
        val elapsed = elapsedMs(run, now)
        return if (item.countDown) {
            val remaining = item.durationSec * 1000L - elapsed
            if (remaining <= 0) 0 else (remaining + 999) / 1000
        } else {
            elapsed / 1000
        }
    }

    fun isExpired(item: OverlayItem, run: TimerRun, now: Long): Boolean =
        item.kind == OverlayKind.TIMER && item.countDown && run.running &&
            elapsedMs(run, now) >= item.durationSec * 1000L

    fun isIdle(run: TimerRun): Boolean = !run.running && run.accumulatedMs == 0L && !run.finished

    /** Toque: inicia, pausa o reanuda; si ya terminó, vuelve a empezar desde cero. */
    fun toggle(run: TimerRun, now: Long): TimerRun = when {
        run.finished -> TimerRun(running = true, startedAt = now)
        run.running -> run.copy(running = false, accumulatedMs = elapsedMs(run, now))
        else -> run.copy(running = true, startedAt = now)
    }

    fun finish(item: OverlayItem, now: Long, alertMs: Long = 3000L): TimerRun = TimerRun(
        running = false,
        accumulatedMs = item.durationSec * 1000L,
        finished = true,
        alertUntil = now + alertMs,
    )

    fun format(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0)
        val minutes = s / 60
        val seconds = s % 60
        return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }
}

/** Mantiene un punto dentro de la pantalla para que un botón nunca quede fuera de vista. */
fun clampPosition(x: Int, y: Int, viewW: Int, viewH: Int, screenW: Int, screenH: Int): Pair<Int, Int> {
    val maxX = (screenW - viewW).coerceAtLeast(0)
    val maxY = (screenH - viewH).coerceAtLeast(0)
    return x.coerceIn(0, maxX) to y.coerceIn(0, maxY)
}
