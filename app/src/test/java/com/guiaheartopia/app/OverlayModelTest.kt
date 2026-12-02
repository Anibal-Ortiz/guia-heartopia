package com.guiaheartopia.app

import com.guiaheartopia.app.overlay.MAX_OVERLAY_ITEMS
import com.guiaheartopia.app.overlay.OverlayConfig
import com.guiaheartopia.app.overlay.OverlayConfigCodec
import com.guiaheartopia.app.overlay.OverlayItem
import com.guiaheartopia.app.overlay.OverlayKind
import com.guiaheartopia.app.overlay.TimerMath
import com.guiaheartopia.app.overlay.TimerRun
import com.guiaheartopia.app.overlay.addItem
import com.guiaheartopia.app.overlay.clampPosition
import com.guiaheartopia.app.overlay.displayName
import com.guiaheartopia.app.overlay.removeItem
import com.guiaheartopia.app.overlay.updateItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayModelTest {

    @Test
    fun configuracionPorDefectoTraeUnTemporizadorDe60() {
        val cfg = OverlayConfigCodec.decode(null)
        assertTrue(cfg.floatingEnabled)
        assertEquals(1, cfg.items.size)
        assertEquals(60, cfg.items[0].durationSec)
        assertEquals("Cuenta", cfg.items[0].displayName())
    }

    @Test
    fun jsonIdaYVueltaConservaTodo() {
        val cfg = OverlayConfig(
            floatingEnabled = false,
            handleY = 420,
            items = listOf(
                OverlayItem("a", OverlayKind.TIMER, "Pesca", countDown = false, durationSec = 0, x = 10, y = 20),
                OverlayItem("b", OverlayKind.CLICK, "Peces", clicks = 7, x = 30, y = 40),
            ),
        )
        assertEquals(cfg, OverlayConfigCodec.decode(OverlayConfigCodec.encode(cfg)))
    }

    @Test
    fun jsonRotoVuelveALaConfiguracionPorDefecto() {
        assertEquals(OverlayConfigCodec.default(), OverlayConfigCodec.decode("{no es json"))
    }

    @Test
    fun agregarQuitarYEditar() {
        var cfg = OverlayConfig()
        cfg = cfg.addItem(OverlayKind.TIMER, "t").addItem(OverlayKind.CLICK, "c")
        assertEquals(listOf("Cuenta", "Clics"), cfg.items.map { it.displayName() })
        cfg = cfg.updateItem("c") { it.copy(clicks = it.clicks + 1) }
        assertEquals(1L, cfg.items.first { it.id == "c" }.clicks)
        cfg = cfg.removeItem("t")
        assertEquals(listOf("c"), cfg.items.map { it.id })
    }

    @Test
    fun noSePasaDelMaximo() {
        var cfg = OverlayConfig()
        repeat(MAX_OVERLAY_ITEMS + 3) { cfg = cfg.addItem(OverlayKind.CLICK, "id$it") }
        assertEquals(MAX_OVERLAY_ITEMS, cfg.items.size)
    }

    @Test
    fun cuentaRegresivaYProgresiva() {
        val regresiva = OverlayItem("r", durationSec = 60, countDown = true)
        val progresiva = OverlayItem("p", countDown = false)
        var run = TimerMath.toggle(TimerRun(), now = 1_000)
        assertEquals(60L, TimerMath.displaySeconds(regresiva, run, 1_000))
        assertEquals(59L, TimerMath.displaySeconds(regresiva, run, 2_500))
        assertEquals(1L, TimerMath.displaySeconds(progresiva, run, 2_500))
        // Pausa a los 10 s: el tiempo deja de correr.
        run = TimerMath.toggle(run, now = 11_000)
        assertEquals(50L, TimerMath.displaySeconds(regresiva, run, 99_000))
        assertFalse(TimerMath.isExpired(regresiva, run, 99_000))
        // Reanuda y vence.
        run = TimerMath.toggle(run, now = 20_000)
        assertTrue(TimerMath.isExpired(regresiva, run, 70_000))
        val finished = TimerMath.finish(regresiva, 70_000)
        assertEquals(0L, TimerMath.displaySeconds(regresiva, finished, 80_000))
        // Tocar uno terminado lo reinicia desde cero.
        val again = TimerMath.toggle(finished, 90_000)
        assertEquals(60L, TimerMath.displaySeconds(regresiva, again, 90_000))
        assertFalse(TimerMath.isExpired(progresiva, again, 10_000_000))
    }

    @Test
    fun formatoMinutosSegundos() {
        assertEquals("00:00", TimerMath.format(0))
        assertEquals("01:05", TimerMath.format(65))
        assertEquals("59:59", TimerMath.format(3599))
    }

    @Test
    fun posicionSiempreDentroDeLaPantalla() {
        assertEquals(0 to 0, clampPosition(-50, -10, 100, 100, 1080, 2400))
        assertEquals(980 to 2300, clampPosition(5000, 9000, 100, 100, 1080, 2400))
    }
}
