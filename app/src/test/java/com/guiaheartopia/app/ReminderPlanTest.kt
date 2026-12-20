package com.guiaheartopia.app

import com.guiaheartopia.app.domain.ReminderPlan
import com.guiaheartopia.app.domain.ReminderPrefs
import com.guiaheartopia.app.domain.SeasonTags
import com.guiaheartopia.app.domain.SkyDay
import com.guiaheartopia.app.domain.SkyKind
import com.guiaheartopia.app.domain.SkySlot
import com.guiaheartopia.app.domain.SkyStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderPlanTest {
    private val santiago = ZoneId.of("America/Santiago")
    private val server = ZoneId.of("Etc/GMT+5")

    @Test
    fun rainWarnsThirtyMinutesBeforeInChileLocalTime() {
        val day = sky(
            slot(10, 12, SkyKind.LLUVIA, "lluvia"),
            slot(14, 16, SkyKind.DESPEJADO, "despejado"),
        )
        val now = ZonedDateTime.of(2026, 6, 2, 8, 0, 0, 0, santiago)
        val notices = ReminderPlan.weatherNotices(listOf(day), santiago, now)
        assertEquals(1, notices.size)
        assertEquals("En 30 min: Lluvia (10:00)", notices[0].body)
        assertEquals(9, notices[0].fireAt.hour)
        assertEquals(30, notices[0].fireAt.minute)
        val serverStart = ReminderPlan.serverRange(
            day.date,
            day.slots.first(),
            santiago,
            santiago,
        ).first
        assertEquals(serverStart.minusMinutes(30).toInstant(), notices[0].fireAt.toInstant())
    }

    @Test
    fun nubladoDoesNotSchedule() {
        val day = sky(slot(10, 12, SkyKind.NUBLADO, "nublado"))
        val now = ZonedDateTime.of(2026, 6, 2, 8, 0, 0, 0, santiago)
        assertTrue(ReminderPlan.weatherNotices(listOf(day), santiago, now).isEmpty())
    }

    @Test
    fun arcoirisAndMeteoritosScheduleAlerts() {
        val day = sky(
            slot(18, 19, SkyKind.ARCOIRIS, "arcoiris"),
            slot(20, 21, SkyKind.METEORO, "meteoro"),
        )
        val now = ZonedDateTime.of(2026, 6, 2, 12, 0, 0, 0, santiago)
        val notices = ReminderPlan.weatherNotices(listOf(day), santiago, now).sortedBy { it.fireAt.toInstant() }
        assertEquals(2, notices.size)
        assertEquals("En 30 min: Arcoíris (18:00)", notices[0].body)
        assertEquals("En 30 min: Lluvia de meteoritos (20:00)", notices[1].body)
    }

    @Test
    fun adjacentRainBandsBecomeOneNotice() {
        val day = sky(
            slot(10, 12, SkyKind.LLUVIA, "lluvia"),
            slot(12, 14, SkyKind.LLUVIA, "lluvia"),
        )
        val now = ZonedDateTime.of(2026, 6, 2, 8, 0, 0, 0, santiago)
        val notices = ReminderPlan.weatherNotices(listOf(day), santiago, now)
        assertEquals(listOf("En 30 min: Lluvia (10:00)"), notices.map { it.body })
    }

    @Test
    fun serverNoonLandsAnHourEarlierInSantiagoAfterTheAprilChange() {
        val before = ReminderPlan.serverToUser(LocalDateTime.of(2026, 4, 4, 12, 0), server, santiago)
        val after = ReminderPlan.serverToUser(LocalDateTime.of(2026, 4, 6, 12, 0), server, santiago)
        assertEquals(14, before.hour)
        assertEquals(13, after.hour)
        assertEquals(santiago, before.zone)
        assertEquals(santiago, after.zone)
    }

    @Test
    fun hobbyEventStaysInsideItsWindow() {
        val raw = """
            {"zonaFuente":"Etc/GMT+5","servidor":"America","eventos":[
              {"id":"pesca-altamar","tipo":"aficion","categoria":"pesca","nombre":"Pesca de altamar",
               "repeticion":"diaria","horas":["12:00"],"inicio":"2026-04-04T00:00","fin":"2026-04-04T12:00","avisoMinAntes":15}
            ]}
        """.trimIndent()
        val prefs = ReminderPrefs(pescaEnabled = true, eventsEnabled = true)
        val now = ZonedDateTime.of(2026, 4, 4, 8, 0, 0, 0, santiago)
        val notices = ReminderPlan.eventNotices(ReminderPlan.parseEvents(raw), prefs, santiago, now)
        assertEquals(1, notices.size)
        assertEquals("En 15 min: Pesca de altamar", notices[0].body)
        assertEquals(13, notices[0].fireAt.hour)
        assertEquals(45, notices[0].fireAt.minute)
        val later = ZonedDateTime.of(2026, 4, 5, 8, 0, 0, 0, santiago)
        assertTrue(ReminderPlan.eventNotices(ReminderPlan.parseEvents(raw), prefs, santiago, later).isEmpty())
    }

    @Test
    fun seasonsNeverScheduleStartOrEndNotices() {
        val raw = """
            {"zonaFuente":"Etc/GMT+5","eventos":[
              {"id":"halloween-noche-grimkin","tipo":"temporada","categoria":"temporada",
               "nombre":"Noche grimkin","inicio":"2026-10-30T06:00","fin":"2026-11-16T05:59"}
            ]}
        """.trimIndent()
        val doc = ReminderPlan.parseEvents(raw)
        val end = ReminderPlan.serverToUser(LocalDateTime.of(2026, 11, 16, 5, 59), server, santiago)
        val now = end.minusHours(30)
        val prefs = ReminderPrefs(
            eventsEnabled = true,
            pescaEnabled = true,
            avesEnabled = true,
            insectosEnabled = true,
            showEnabled = true,
        )
        assertTrue(ReminderPlan.eventNotices(doc, prefs, santiago, now).isEmpty())
        val active = ReminderPlan.activeSeasons(doc, santiago, now)
        assertEquals("Noche grimkin", active.single().name)
        assertEquals("Quedan 1 día y 6 h", active.single().remaining)
    }

    @Test
    fun seasonalShowUsesCustomTextsAndShowToggle() {
        val raw = """
            {"zonaFuente":"Etc/GMT+5","eventos":[
              {"id":"gestion-fantastica","tipo":"temporada","nombre":"Temporada de Gestión Fantástica",
               "inicio":"2026-12-19T06:00","fin":"2027-01-30T05:59"},
              {"id":"show-fin-de-semana","tipo":"aficion","temporadaId":"gestion-fantastica","categoria":"show",
               "nombre":"Concierto de fin de semana","repeticion":"semanal","dias":["sab","dom"],
               "horas":["19:10"],"duracionMin":50,"avisoMinAntes":15,
               "inicio":"2026-12-26T06:00","fin":"2027-01-25T06:00",
               "tituloAviso":"Show de Atara","textoAviso":"En {min} min: concierto de fin de semana"}
            ]}
        """.trimIndent()
        val doc = ReminderPlan.parseEvents(raw)
        val now = ZonedDateTime.of(2026, 12, 26, 12, 0, 0, 0, server)
        val prefs = ReminderPrefs(eventsEnabled = true, showEnabled = true)
        val notices = ReminderPlan.eventNotices(doc, prefs, server, now)
        assertEquals(2, notices.size)
        assertEquals("Show de Atara", notices[0].title)
        assertEquals("En 15 min: concierto de fin de semana", notices[0].body)
        assertEquals("show", notices[0].category)
        assertEquals(
            ZonedDateTime.of(2026, 12, 26, 18, 55, 0, 0, server).toInstant(),
            notices[0].fireAt.toInstant(),
        )
        assertEquals(
            ZonedDateTime.of(2026, 12, 27, 18, 55, 0, 0, server).toInstant(),
            notices[1].fireAt.toInstant(),
        )
        assertTrue(ReminderPlan.eventNotices(doc, prefs.copy(showEnabled = false), server, now).isEmpty())
        // Antes de que empiece la ventana del fin de semana no suena.
        val before = ZonedDateTime.of(2026, 12, 24, 12, 0, 0, 0, server)
        assertTrue(ReminderPlan.eventNotices(doc, prefs, server, before).isEmpty())
    }

    @Test
    fun seasonalActivityOnlyFiresInsideItsSeasonAndOwnWindow() {
        fun fixture(seasonId: String = "gestion-fantastica"): String = """
            {"zonaFuente":"Etc/GMT+5","eventos":[
              {"id":"gestion-fantastica","tipo":"temporada","nombre":"Temporada de Gestión Fantástica",
               "inicio":"2026-12-19T06:00","fin":"2026-12-28T06:00"},
              {"id":"peces-multicolores","tipo":"aficion","temporadaId":"$seasonId","categoria":"pesca",
               "nombre":"Evento de peces multicolores","repeticion":"diaria","horas":["18:00"],
               "duracionMin":30,"avisoMinAntes":15,
               "inicio":"2026-12-26T06:00","fin":"2027-01-30T05:00"}
            ]}
        """.trimIndent()

        val doc = ReminderPlan.parseEvents(fixture())
        val prefs = ReminderPrefs(eventsEnabled = true, pescaEnabled = true)
        val now = ZonedDateTime.of(2026, 12, 26, 17, 0, 0, 0, server)
        val notices = ReminderPlan.eventNotices(doc, prefs, server, now)
        assertEquals(2, notices.size)
        assertEquals("Evento de peces multicolores", notices[0].title)
        assertEquals("En 15 min: Evento de peces multicolores", notices[0].body)
        assertEquals("pesca", notices[0].category)
        assertEquals(
            ZonedDateTime.of(2026, 12, 26, 17, 45, 0, 0, server).toInstant(),
            notices[0].fireAt.toInstant(),
        )
        assertTrue(ReminderPlan.eventNotices(doc, prefs.copy(pescaEnabled = false), server, now).isEmpty())
        // Antes de la ventana propia (26 dic 06:00) todavía no hay aviso.
        val beforeWindow = ZonedDateTime.of(2026, 12, 24, 12, 0, 0, 0, server)
        assertTrue(ReminderPlan.eventNotices(doc, prefs, server, beforeWindow).isEmpty())
        // La temporada acaba antes que la actividad: no se programa nada después.
        val afterSeason = ZonedDateTime.of(2026, 12, 28, 17, 0, 0, 0, server)
        assertTrue(ReminderPlan.eventNotices(doc, prefs, server, afterSeason).isEmpty())
        // Una referencia a una temporada inexistente no programa nada.
        val missingSeason = ReminderPlan.parseEvents(fixture(seasonId = "no-existe"))
        assertTrue(ReminderPlan.eventNotices(missingSeason, prefs, server, now).isEmpty())
    }

    @Test
    fun upcomingSeasonIsVisibleBeforeItStartsWithoutBeingActive() {
        val raw = """
            {"zonaFuente":"Etc/GMT+5","eventos":[
              {"id":"gestion-fantastica","tipo":"temporada","categoria":"temporada",
               "nombre":"Temporada de Gestión Fantástica",
               "inicio":"2026-12-12T06:00","fin":"2027-01-30T05:59"}
            ]}
        """.trimIndent()
        val doc = ReminderPlan.parseEvents(raw)
        val now = ZonedDateTime.of(2026, 11, 30, 12, 0, 0, 0, santiago)
        assertTrue(ReminderPlan.activeSeasons(doc, santiago, now).isEmpty())
        val upcoming = ReminderPlan.upcomingSeasons(doc, santiago, now).single()
        assertEquals("gestion-fantastica", upcoming.id)
        assertEquals("Temporada de Gestión Fantástica", upcoming.name)
        assertEquals("12 dic", upcoming.startText)
        val keys = SeasonTags.activeKeys(doc, santiago, now)
        assertFalse(SeasonTags.isPast("Temporada de Gestión Fantástica", keys))
    }

    @Test
    fun missingOrBrokenEventsFileSchedulesNothing() {
        val now = ZonedDateTime.of(2026, 6, 2, 8, 0, 0, 0, santiago)
        val prefs = ReminderPrefs(pescaEnabled = true, showEnabled = true)
        assertNull(ReminderPlan.parseEvents(null))
        assertNull(ReminderPlan.parseEvents("{"))
        assertTrue(ReminderPlan.eventNotices(null, prefs, santiago, now).isEmpty())
        assertTrue(ReminderPlan.activeSeasons(null, santiago, now).isEmpty())
    }

    private fun sky(vararg slots: SkySlot) = SkyDay(LocalDate.of(2026, 6, 2), slots.toList())

    private fun slot(from: Int, to: Int, kind: SkyKind, rawKind: String = "") = SkySlot(
        start = LocalTime.of(from, 0),
        end = LocalTime.of(to, 0),
        kind = kind,
        status = SkyStatus.ACUERDO,
        rawKind = rawKind,
    )
}
