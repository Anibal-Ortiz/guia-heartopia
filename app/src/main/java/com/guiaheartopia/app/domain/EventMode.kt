package com.guiaheartopia.app.domain

import com.guiaheartopia.app.data.DexEntry
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Temporada que filtra el modo evento: la vigente que empezó más recientemente. */
data class EventSeason(
    val id: String,
    val name: String,
    val remaining: String?,
    val endLabel: String?,
    val startedAtMillis: Long,
)

enum class EventAlarmKind { EVENT, CROP, CREATURE }

data class EventAlarm(
    val id: String,
    val title: String,
    val detail: String,
    val atMillis: Long?,
    val kind: EventAlarmKind,
    /** pesca, aves, insectos o show para las alarmas de actividades del evento. */
    val category: String = "",
)

data class EventAlarmBoard(
    val notices: List<EventAlarm>,
    val personal: List<EventAlarm>,
    val noticesEnabled: Boolean,
)

/**
 * Modo solo de evento: acota alarmas y aficiones a la temporada vigente.
 *
 * En eventos.json puede haber varias temporadas solapadas (fases, expo, etc.). La
 * temporada vigente es la activa cuyo inicio es más reciente; así hoy filtra
 * «Temporada de Gestión Fantástica» y no las temporadas anteriores que siguen abiertas.
 */
object EventMode {
    private val endFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("es"))

    fun currentSeason(
        document: EventosDocument?,
        user: ZoneId,
        now: ZonedDateTime,
    ): EventSeason? {
        val active = ReminderPlan.activeSeasons(document, user, now)
        // maxByOrNull conserva el primer elemento en caso de empate (orden del JSON).
        val chosen = active.maxByOrNull {
            it.startedAt?.toInstant()?.toEpochMilli() ?: Long.MIN_VALUE
        } ?: return null
        return EventSeason(
            id = chosen.id,
            name = chosen.name,
            remaining = chosen.remaining,
            endLabel = chosen.endsAt?.format(endFormatter),
            startedAtMillis = chosen.startedAt?.toInstant()?.toEpochMilli() ?: Long.MIN_VALUE,
        )
    }

    /** Compara una etiqueta de contenido (`event`/`evento`) con el id o nombre de la temporada. */
    fun matchesTag(tag: String?, season: EventSeason?): Boolean {
        if (season == null) return false
        val value = TextMatch.fold(tag?.trim().orEmpty())
        if (value.isEmpty()) return false
        return value == TextMatch.fold(season.id.trim()) || value == TextMatch.fold(season.name.trim())
    }

    fun creatures(entries: List<DexEntry>, season: EventSeason?): List<DexEntry> =
        if (season == null) emptyList() else entries.filter { matchesTag(it.event, season) }

    fun siembras(entries: List<SiembraEntry>, season: EventSeason?): List<SiembraEntry> =
        if (season == null) emptyList() else entries.filter { matchesTag(it.evento, season) }

    fun flores(entries: List<FlorEntry>, season: EventSeason?): List<FlorEntry> =
        if (season == null) emptyList() else entries.filter { matchesTag(it.evento, season) }

    fun recetas(entries: List<RecetaEntry>, season: EventSeason?): List<RecetaEntry> =
        if (season == null) emptyList() else entries.filter { matchesTag(it.evento, season) }

    /** Cultivos activos cuya siembra pertenece a la temporada vigente. */
    fun activeCrops(
        crops: List<ActiveCrop>,
        siembras: List<SiembraEntry>,
        season: EventSeason?,
    ): List<ActiveCrop> {
        if (season == null) return emptyList()
        val ids = siembras
            .filter { matchesTag(it.evento, season) }
            .map { it.id }
            .toSet()
        return crops.filter { it.siembraId in ids }
    }

    /** Un evento del calendario pertenece a la temporada si es ella misma o la referencia. */
    fun eventBelongsToSeason(event: RemoteEvent, season: EventSeason): Boolean =
        matchesTag(event.temporadaId, season) ||
            matchesTag(event.id, season) ||
            matchesTag(event.nombre, season)

    private fun noticeMatchesEvent(noticeId: String, eventId: String): Boolean =
        noticeId.startsWith("aficion-${ReminderIds.slug(eventId)}-")

    /**
     * Alarmas visibles del evento: avisos reales de eventos.json (según las preferencias
     * del usuario) más las alarmas personales de cultivos y criaturas de la temporada.
     */
    fun alarmBoard(
        document: EventosDocument?,
        season: EventSeason,
        prefs: ReminderPrefs,
        zone: ZoneId,
        now: ZonedDateTime,
        activeCrops: List<ActiveCrop> = emptyList(),
        siembras: List<SiembraEntry> = emptyList(),
        creatureAlarms: List<CreatureWindowAlarm> = emptyList(),
        creatures: List<DexEntry> = emptyList(),
        within: Duration = ReminderPlan.horizon,
    ): EventAlarmBoard {
        val seasonEventIds = document?.eventos.orEmpty()
            .filter { eventBelongsToSeason(it, season) }
            .map { it.id }
            .filter { it.isNotBlank() }
        val notices = ReminderPlan.eventNotices(document, prefs, zone, now, within)
            .filter { notice -> seasonEventIds.any { id -> noticeMatchesEvent(notice.id, id) } }
            .sortedBy { it.fireAt.toInstant() }
            .map { notice ->
                EventAlarm(
                    id = notice.id,
                    title = notice.title,
                    detail = notice.body,
                    atMillis = notice.fireAt.toInstant().toEpochMilli(),
                    kind = EventAlarmKind.EVENT,
                    category = notice.category,
                )
            }

        val nowMillis = now.toInstant().toEpochMilli()
        val siembraById = siembras.associateBy { it.id }
        val cropAlarms = activeCrops.mapNotNull { crop ->
            val siembra = siembraById[crop.siembraId] ?: return@mapNotNull null
            if (!matchesTag(siembra.evento, season)) return@mapNotNull null
            if (crop.readyAtEpochMilli <= nowMillis) return@mapNotNull null
            val readyAt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(crop.readyAtEpochMilli), zone)
            EventAlarm(
                id = "cultivo:${crop.id}",
                title = "Cosecha: ${crop.nombre}",
                detail = ReminderPlan.remaining(now, readyAt),
                atMillis = crop.readyAtEpochMilli,
                kind = EventAlarmKind.CROP,
            )
        }
        val creatureById = creatures.associateBy { it.id }
        val creatureWindowAlarms = creatureAlarms.mapNotNull { alarm ->
            if (alarm.fireAtEpochMilli <= nowMillis) return@mapNotNull null
            val creature = creatureById[alarm.creatureId] ?: return@mapNotNull null
            if (!matchesTag(creature.event, season)) return@mapNotNull null
            val fireAt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(alarm.fireAtEpochMilli), zone)
            EventAlarm(
                id = "criatura:${alarm.creatureId}",
                title = "Criatura: ${alarm.creatureName}",
                detail = ReminderPlan.remaining(now, fireAt),
                atMillis = alarm.fireAtEpochMilli,
                kind = EventAlarmKind.CREATURE,
            )
        }
        return EventAlarmBoard(
            notices = notices,
            personal = (cropAlarms + creatureWindowAlarms).sortedBy { it.atMillis ?: Long.MAX_VALUE },
            noticesEnabled = prefs.eventsEnabled,
        )
    }
}
