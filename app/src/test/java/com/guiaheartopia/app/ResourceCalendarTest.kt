package com.guiaheartopia.app

import com.guiaheartopia.app.data.ResourceCatalog
import com.guiaheartopia.app.domain.CreatureMark
import com.guiaheartopia.app.domain.DayCertainty
import com.guiaheartopia.app.domain.Habitat
import com.guiaheartopia.app.domain.ResourceCalendar
import com.guiaheartopia.app.domain.resourceSpotLabel
import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResourceCalendarTest {
    private val resources: ResourceCalendar =
        ResourceCatalog.fromJson(File("src/test/resources/calendar/liuliu-fluorita.json").readText())

    @Test
    fun novemberSixthAgreesOnPlotEight() {
        val day = resources.on(LocalDate.of(2026, 11, 6))
        assertEquals("8", day.liuliu)
        assertEquals("8", day.flurita)
        assertEquals(DayCertainty.PUBLICADO, day.certainty)
        assertEquals(1, day.sources)
    }

    @Test
    fun decemberAndLaterFollowTheFiftyDayLoop() {
        val december = resources.on(LocalDate.of(2026, 12, 1))
        assertEquals("7", december.liuliu)
        assertEquals("6", december.flurita)
        assertEquals(DayCertainty.PUBLICADO, december.certainty)

        val january = LocalDate.of(2026, 1, 15)
        val first = resources.on(january)
        assertEquals("8", first.liuliu)
        assertEquals("5", first.flurita)
        assertEquals(first.liuliu, resources.on(january.plusDays(50)).liuliu)
    }

    @Test
    fun decemberEighteenthMatchesThePublishedCycle() {
        val day = resources.on(LocalDate.of(2026, 12, 18))
        assertEquals("3", day.liuliu)
        assertEquals("1", day.flurita)
    }

    @Test
    fun withoutContentThereIsNoData() {
        val empty = ResourceCatalog.fromJson("{}")
        assertTrue(empty.isEmpty)
        val day = empty.on(LocalDate.of(2026, 12, 18))
        assertNull(day.liuliu)
        assertNull(day.flurita)
        assertEquals(DayCertainty.SIN_DATOS, day.certainty)
        assertEquals(0, day.sources)
        assertEquals("Sin datos", resourceSpotLabel(day.liuliu))
        assertEquals(DayCertainty.SIN_DATOS, ResourceCatalog.fromJson("no es json").on(LocalDate.now()).certainty)
    }

    @Test
    fun habitatTintFollowsThePlaceBeforeTheLevel() {
        assertEquals(Habitat.MAR, CreatureMark.habitat(listOf("Mar antiguo"), 9))
        assertEquals(Habitat.BOSQUE, CreatureMark.habitat(listOf("Bosque de roble espiritual"), 1))
        assertEquals(Habitat.NIVEL, CreatureMark.habitat(emptyList(), 2))
    }
}
