package com.guiaheartopia.app.data

import com.guiaheartopia.app.domain.GameEvent
import com.guiaheartopia.app.domain.resourceSpotLabel

/**
 * Solo entra aquí lo que se puede citar. Si dos fuentes no coinciden, el campo queda pendiente.
 *
 * Comidas: coinciden Polygon, Dexerto y heartopia.noobgo.com (inglés).
 * El nombre en español de cada comida es una glosa, no un texto oficial del cliente.
 * Los comederos no coinciden entre Polygon, Dexerto, heartopiawiki.com y heartopiawiki.org.
 *
 * fluorita / Liuliu: Tidebell publica el ciclo diario de 50 días para todo 2026 y
 * se repite en adelante. Tidebell llama al recurso «Roaming Oak» y «Fluorite Mine».
 * No hay ficha oficial en español que unifique «Liuliu» con el roble, así que el
 * lugar se muestra y el nombre se deja como en la petición.
 */
object VerifiedCatalog {
    const val EXTRACTED = "2026-11-06"
    const val FOOD_SOURCES =
        "Polygon (polygon.com/heartopia-guide-animal-trough-locations-favorite-foods-list), " +
            "Dexerto (dexerto.com/wikis/heartopia/all-animals-favorite-foods-trough-locations) " +
            "y heartopia.noobgo.com/animals. Consultados en noviembre 2026."

    const val SPOT_SOURCES =
        "Liuliu y fluorita: Tidebell (tidebell.com/oak-and-fluorite), " +
            "ciclo diario de 50 días publicado en el repositorio de contenido. " +
            "Consultado el 18 de diciembre de 2026."

    val events: List<GameEvent> = emptyList()

    fun spotLabel(raw: String): String = resourceSpotLabel(raw)
}
