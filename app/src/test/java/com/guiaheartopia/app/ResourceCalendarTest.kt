package com.guiaheartopia.app

import com.guiaheartopia.app.domain.CreatureMark
import com.guiaheartopia.app.domain.DayCertainty
import com.guiaheartopia.app.domain.Habitat
import com.guiaheartopia.app.domain.ResourceCalendar
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ResourceCalendarTest {
    @Test
    fun novemberSixthAgreesOnPlotEight() {
        val day = ResourceCalendar.on(LocalDate.of(2026, 11, 6))
        assertEquals("8", day.liuliu)
        assertEquals("8", day.flurita)
        assertEquals(DayCertainty.PUBLICADO, day.certainty)
        assertEquals(1, day.sources)
    }

    @Test
    fun decemberAndLaterFollowTheFiftyDayLoop() {
        val december = ResourceCalendar.on(LocalDate.of(2026, 12, 1))
        assertEquals("7", december.liuliu)
        assertEquals("6", december.flurita)
        assertEquals(DayCertainty.PUBLICADO, december.certainty)

        val january = LocalDate.of(2026, 1, 15)
        val first = ResourceCalendar.on(january)
        assertEquals("8", first.liuliu)
        assertEquals("5", first.flurita)
        assertEquals(first.liuliu, ResourceCalendar.on(january.plusDays(50)).liuliu)
    }

    @Test
    fun habitatTintFollowsThePlaceBeforeTheLevel() {
        assertEquals(Habitat.MAR, CreatureMark.habitat(listOf("Mar antiguo"), 9))
        assertEquals(Habitat.BOSQUE, CreatureMark.habitat(listOf("Bosque de roble espiritual"), 1))
        assertEquals(Habitat.NIVEL, CreatureMark.habitat(emptyList(), 2))
    }
}
