package com.guiaheartopia.app

import com.guiaheartopia.app.data.DexEntry
import com.guiaheartopia.app.domain.ActiveCrop
import com.guiaheartopia.app.domain.CreatureWindowAlarm
import com.guiaheartopia.app.domain.EventAlarmKind
import com.guiaheartopia.app.domain.EventMode
import com.guiaheartopia.app.domain.EventSeason
import com.guiaheartopia.app.domain.FlorEntry
import com.guiaheartopia.app.domain.RecetaEntry
import com.guiaheartopia.app.domain.ReminderPlan
import com.guiaheartopia.app.domain.ReminderPrefs
import com.guiaheartopia.app.domain.RemoteEvent
import com.guiaheartopia.app.domain.SiembraEntry
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventModeTest {
    private val server = ZoneId.of("Etc/GMT+5")

    private val eventsJson = """
        {"zonaFuente":"Etc/GMT+5","eventos":[
          {"id":"mlp-viaje","tipo":"temporada","nombre":"Viaje de la amistad",
           "inicio":"2026-11-14T06:00","fin":"2026-12-28T05:59"},
          {"id":"gestion-fantastica","tipo":"temporada","nombre":"Temporada de Gestión Fantástica",
           "inicio":"2026-12-12T06:00","fin":"2027-01-30T05:59"},
          {"id":"futura","tipo":"temporada","nombre":"Temporada futura",
           "inicio":"2027-02-01T06:00","fin":"2027-03-01T05:59"},
          {"id":"pesca","tipo":"aficion","categoria":"pesca","nombre":"Pesca marina"}
        ]}
    """.trimIndent()

    private val season = EventSeason(
        id = "gestion-fantastica",
        name = "Temporada de Gestión Fantástica",
        remaining = "Quedan 42 días",
        endLabel = "30 ene 2027, 05:59",
        startedAtMillis = 1L,
    )

    @Test
    fun currentSeasonPicksMostRecentlyStartedActiveSeason() {
        val doc = ReminderPlan.parseEvents(eventsJson)
        val now = ZonedDateTime.of(2026, 12, 19, 12, 0, 0, 0, server)
        val chosen = EventMode.currentSeason(doc, server, now)
        assertNotNull(chosen)
        assertEquals("gestion-fantastica", chosen!!.id)
        assertEquals("Temporada de Gestión Fantástica", chosen.name)
        assertTrue(chosen.remaining.orEmpty().startsWith("Quedan"))
        assertTrue(chosen.endLabel.orEmpty().contains("2027"))
        assertTrue(chosen.startedAtMillis > 0L)
    }

    @Test
    fun currentSeasonIsNullWhenNoSeasonIsActive() {
        val doc = ReminderPlan.parseEvents(eventsJson)
        val beforeAll = ZonedDateTime.of(2026, 1, 1, 12, 0, 0, 0, server)
        val afterAll = ZonedDateTime.of(2027, 3, 2, 12, 0, 0, 0, server)
        assertNull(EventMode.currentSeason(doc, server, beforeAll))
        assertNull(EventMode.currentSeason(doc, server, afterAll))
        assertNull(EventMode.currentSeason(null, server, beforeAll))
    }

    @Test
    fun matchesTagComparesIdOrNameIgnoringCaseAccentsAndBaseHobbies() {
        assertTrue(EventMode.matchesTag("Temporada de Gestion Fantastica", season))
        assertTrue(EventMode.matchesTag("GESTION-FANTASTICA", season))
        assertFalse(EventMode.matchesTag("Viaje de la amistad", season))
        assertFalse(EventMode.matchesTag("Pesca marina", season))
        assertFalse(EventMode.matchesTag("", season))
        assertFalse(EventMode.matchesTag(null, season))
        assertFalse(EventMode.matchesTag("Gestión Fantástica", null))
    }

    @Test
    fun filtersCreaturesFlowersAndRecipesBySeasonTag() {
        val creatures = listOf(
            DexEntry(id = "c1", category = "Peces", name = "Pez evento", event = season.name),
            DexEntry(id = "c2", category = "Peces", name = "Pez base", event = "Pesca marina"),
            DexEntry(id = "c3", category = "Pájaros", name = "Ave evento", event = "gestion-fantastica"),
            DexEntry(id = "c4", category = "Insectos", name = "Bicho sin evento"),
        )
        assertEquals(listOf("c1", "c3"), EventMode.creatures(creatures, season).map { it.id })

        val siembras = listOf(
            SiembraEntry(id = "s1", nombre = "Jacinto de agua", evento = season.name),
            SiembraEntry(id = "s2", nombre = "Tomate"),
        )
        assertEquals(listOf("s1"), EventMode.siembras(siembras, season).map { it.id })

        val flores = listOf(
            FlorEntry(id = "f1", nombre = "Flor evento", evento = season.name),
            FlorEntry(id = "f2", nombre = "Rosa"),
        )
        assertEquals(listOf("f1"), EventMode.flores(flores, season).map { it.id })

        val recetas = listOf(
            RecetaEntry(id = "r1", nombre = "Plato evento", evento = season.name),
            RecetaEntry(id = "r2", nombre = "Plato del viaje", evento = "Viaje de la amistad"),
            RecetaEntry(id = "r3", nombre = "Plato base"),
        )
        assertEquals(listOf("r1"), EventMode.recetas(recetas, season).map { it.id })

        assertTrue(EventMode.creatures(creatures, null).isEmpty())
        assertTrue(EventMode.siembras(siembras, null).isEmpty())
        assertTrue(EventMode.flores(flores, null).isEmpty())
        assertTrue(EventMode.recetas(recetas, null).isEmpty())
    }

    @Test
    fun activeCropsOnlyIncludeSeasonSiembras() {
        val siembras = listOf(
            SiembraEntry(id = "s1", nombre = "Jacinto de agua", evento = season.name),
            SiembraEntry(id = "s2", nombre = "Tomate"),
        )
        val crops = listOf(
            ActiveCrop(id = "c1", siembraId = "s1", nombre = "Jacinto de agua", plantedAtEpochMilli = 1L, readyAtEpochMilli = 2L),
            ActiveCrop(id = "c2", siembraId = "s2", nombre = "Tomate", plantedAtEpochMilli = 1L, readyAtEpochMilli = 2L),
        )
        assertEquals(listOf("c1"), EventMode.activeCrops(crops, siembras, season).map { it.id })
        assertTrue(EventMode.activeCrops(crops, siembras, null).isEmpty())
    }

    @Test
    fun eventBelongsToSeasonMatchesOwnSeasonAndReferencedTemporada() {
        val own = RemoteEvent(id = "gestion-fantastica", nombre = "Temporada de Gestión Fantástica")
        val sub = RemoteEvent(id = "sub-evento", nombre = "Sub evento", temporadaId = "gestion-fantastica")
        val other = RemoteEvent(id = "mlp-viaje", nombre = "Viaje de la amistad", temporadaId = "mlp-viaje")
        assertTrue(EventMode.eventBelongsToSeason(own, season))
        assertTrue(EventMode.eventBelongsToSeason(sub, season))
        assertFalse(EventMode.eventBelongsToSeason(other, season))
    }

    @Test
    fun alarmBoardKeepsSeasonActivitiesGroupedByCategoryAndRespectsPrefs() {
        val doc = ReminderPlan.parseEvents(
            """
            {"zonaFuente":"Etc/GMT+5","eventos":[
              {"id":"gestion-fantastica","tipo":"temporada","nombre":"Temporada de Gestión Fantástica",
               "inicio":"2026-12-19T06:00","fin":"2027-01-30T05:59"},
              {"id":"pesca-altamar","tipo":"aficion","categoria":"pesca","nombre":"Pesca marina",
               "repeticion":"diaria","horas":["12:00"]},
              {"id":"peces-multicolores","tipo":"aficion","temporadaId":"gestion-fantastica","categoria":"pesca",
               "nombre":"Evento de peces multicolores","repeticion":"diaria","horas":["18:00"],
               "avisoMinAntes":15,"inicio":"2026-12-19T06:00","fin":"2027-01-30T05:00"},
              {"id":"show-apertura","tipo":"aficion","temporadaId":"gestion-fantastica","categoria":"show",
               "nombre":"Concierto de apertura","repeticion":"diaria","horas":["19:10"],
               "avisoMinAntes":15,"inicio":"2026-12-19T06:00","fin":"2026-12-26T06:00",
               "tituloAviso":"Show de Atara","textoAviso":"En {min} min: concierto de apertura"}
            ]}
            """.trimIndent(),
        )
        val now = ZonedDateTime.of(2026, 12, 19, 17, 0, 0, 0, server)
        val prefs = ReminderPrefs(eventsEnabled = true, pescaEnabled = true, showEnabled = true)
        val board = EventMode.alarmBoard(
            document = doc,
            season = season,
            prefs = prefs,
            zone = server,
            now = now,
            within = Duration.ofHours(3),
        )
        assertTrue(board.noticesEnabled)
        assertEquals(listOf("pesca", "show"), board.notices.map { it.category })
        assertEquals(
            listOf("Evento de peces multicolores", "Show de Atara"),
            board.notices.map { it.title },
        )
        assertEquals(
            listOf("En 15 min: Evento de peces multicolores", "En 15 min: concierto de apertura"),
            board.notices.map { it.detail },
        )
        assertTrue(board.notices.none { it.title == "Pesca marina" })

        val showOff = EventMode.alarmBoard(
            document = doc,
            season = season,
            prefs = prefs.copy(showEnabled = false),
            zone = server,
            now = now,
            within = Duration.ofHours(3),
        )
        assertEquals(listOf("pesca"), showOff.notices.map { it.category })

        val eventsOff = EventMode.alarmBoard(
            document = doc,
            season = season,
            prefs = ReminderPrefs(eventsEnabled = false, pescaEnabled = true, showEnabled = true),
            zone = server,
            now = now,
            within = Duration.ofHours(3),
        )
        assertFalse(eventsOff.noticesEnabled)
        assertTrue(eventsOff.notices.isEmpty())
    }

    @Test
    fun alarmBoardIncludesPersonalSeasonCropsAndCreatureAlarms() {
        val now = ZonedDateTime.of(2026, 12, 19, 12, 0, 0, 0, server)
        val nowMillis = now.toInstant().toEpochMilli()
        val doc = ReminderPlan.parseEvents("""{"zonaFuente":"Etc/GMT+5","eventos":[]}""")
        val siembras = listOf(
            SiembraEntry(id = "jacinto", nombre = "Jacinto de agua", evento = season.name),
            SiembraEntry(id = "tomate", nombre = "Tomate"),
        )
        val crops = listOf(
            ActiveCrop(
                id = "c1",
                siembraId = "jacinto",
                nombre = "Jacinto de agua",
                plantedAtEpochMilli = nowMillis - 1_000,
                readyAtEpochMilli = nowMillis + 3_600_000,
            ),
            ActiveCrop(
                id = "c2",
                siembraId = "tomate",
                nombre = "Tomate",
                plantedAtEpochMilli = nowMillis - 1_000,
                readyAtEpochMilli = nowMillis + 2_000_000,
            ),
        )
        val creatures = listOf(
            DexEntry(id = "ins1", category = "Insectos", name = "Bicho", event = season.name),
            DexEntry(id = "pez1", category = "Peces", name = "Pez", event = "Pesca marina"),
        )
        val alarms = listOf(
            CreatureWindowAlarm(creatureId = "ins1", creatureName = "Bicho", fireAtEpochMilli = nowMillis + 1_800_000),
            CreatureWindowAlarm(creatureId = "pez1", creatureName = "Pez", fireAtEpochMilli = nowMillis + 900_000),
        )
        val board = EventMode.alarmBoard(
            document = doc,
            season = season,
            prefs = ReminderPrefs(eventsEnabled = false),
            zone = server,
            now = now,
            activeCrops = crops,
            siembras = siembras,
            creatureAlarms = alarms,
            creatures = creatures,
        )
        assertEquals(listOf("criatura:ins1", "cultivo:c1"), board.personal.map { it.id })
        assertEquals(listOf(EventAlarmKind.CREATURE, EventAlarmKind.CROP), board.personal.map { it.kind })
        assertTrue(board.notices.isEmpty())
    }
}
