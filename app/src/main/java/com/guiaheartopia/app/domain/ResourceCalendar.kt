package com.guiaheartopia.app.domain

import java.time.LocalDate

enum class DayCertainty(val label: String) {
    PUBLICADO(""),
    SIN_DATOS("Sin datos"),
}

/**
 * Parcela o zona de Liuliu y de la fluorita.
 * [liuliu] y [flurita] usan el número de parcela, "Bosque" o "Ruinas".
 * El clima hora a hora no entra: no hay dos fuentes con la misma hora.
 */
data class ResourceDay(
    val liuliu: String?,
    val flurita: String?,
    val certainty: DayCertainty,
    val sources: Int,
)

/** Etiqueta larga de una parcela o zona publicada. */
fun resourceSpotLabel(raw: String?): String = when (raw) {
    null -> "Sin datos"
    "Bosque" -> "Bosque de robles"
    "Ruinas" -> "Ruinas"
    else -> "Parcela $raw"
}

/**
 * Ciclo publicado de Liuliu (roble) y fluorita: una lista de días que se repite
 * desde [origin]. Se construye con el contenido descargado
 * (`calendar/liuliu-fluorita.json`). Sin contenido queda [EMPTY] y la interfaz
 * muestra «Sin datos»: la aplicación no lleva días incrustados.
 */
class ResourceCalendar(
    origin: LocalDate,
    private val spots: List<Pair<String, String>>,
) {
    private val originEpochDay = origin.toEpochDay()

    val isEmpty: Boolean get() = spots.isEmpty()

    /** Par (Liuliu, fluorita) del día, o null si no hay contenido. */
    fun spotOn(date: LocalDate): Pair<String, String>? {
        if (spots.isEmpty()) return null
        val index = Math.floorMod(date.toEpochDay() - originEpochDay, spots.size.toLong()).toInt()
        return spots[index]
    }

    fun on(date: LocalDate): ResourceDay {
        val (liuliu, flurita) = spotOn(date)
            ?: return ResourceDay(null, null, DayCertainty.SIN_DATOS, 0)
        return ResourceDay(
            liuliu = liuliu,
            flurita = flurita,
            certainty = DayCertainty.PUBLICADO,
            sources = 1,
        )
    }

    companion object {
        /** Sin contenido descargado: ningún día se muestra como publicado. */
        val EMPTY: ResourceCalendar = ResourceCalendar(LocalDate.ofEpochDay(0), emptyList())
    }
}
