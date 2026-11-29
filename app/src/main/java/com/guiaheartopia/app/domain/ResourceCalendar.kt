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

object ResourceCalendar {
    /**
     * Ciclo diario de 50 días publicado por Tidebell (índice 0 = 1 ene 2026).
     * El par es Liuliu y luego fluorita; "Bosque" es el bosque de robles y
     * "Ruinas" el lugar de la fluorita. El mismo ciclo se repite en adelante,
     * así que sirve para cualquier mes, no solo noviembre.
     */
    private val cycle: List<Pair<String, String>> = listOf(
        "Bosque" to "2",
        "8" to "4",
        "1" to "5",
        "12" to "4",
        "2" to "8",
        "8" to "4",
        "4" to "1",
        "8" to "Ruinas",
        "6" to "8",
        "8" to "8",
        "12" to "6",
        "10" to "2",
        "7" to "2",
        "12" to "Ruinas",
        "8" to "5",
        "6" to "11",
        "11" to "11",
        "2" to "2",
        "9" to "12",
        "3" to "4",
        "6" to "11",
        "2" to "7",
        "11" to "9",
        "Bosque" to "4",
        "Bosque" to "4",
        "11" to "7",
        "9" to "5",
        "10" to "3",
        "3" to "7",
        "6" to "7",
        "9" to "1",
        "4" to "5",
        "10" to "9",
        "Bosque" to "11",
        "7" to "6",
        "6" to "2",
        "11" to "2",
        "2" to "3",
        "12" to "12",
        "4" to "11",
        "12" to "Ruinas",
        "Bosque" to "8",
        "2" to "5",
        "1" to "4",
        "10" to "11",
        "5" to "Ruinas",
        "10" to "8",
        "4" to "8",
        "7" to "2",
        "3" to "2",
    )

    private val cycleOriginEpochDay = LocalDate.of(2026, 1, 1).toEpochDay()

    /** Noviembre 2026: misma tabla de siempre, ahora derivada del ciclo. */
    val novemberSpots: List<Pair<String, String>> =
        (1..30).map { spotOn(LocalDate.of(2026, 11, it)) }

    fun on(date: LocalDate): ResourceDay {
        val (liuliu, flurita) = spotOn(date)
        return ResourceDay(
            liuliu = liuliu,
            flurita = flurita,
            certainty = DayCertainty.PUBLICADO,
            sources = 1,
        )
    }

    fun label(raw: String?): String = when (raw) {
        null -> "Sin datos"
        "Bosque" -> "Bosque de robles"
        "Ruinas" -> "Ruinas"
        else -> "Parcela $raw"
    }

    private fun spotOn(date: LocalDate): Pair<String, String> {
        val index = Math.floorMod(date.toEpochDay() - cycleOriginEpochDay, cycle.size.toLong()).toInt()
        return cycle[index]
    }
}
