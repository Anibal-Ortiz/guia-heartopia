package com.guiaheartopia.app.data

import android.content.Context
import com.guiaheartopia.app.domain.ResourceCalendar
import java.io.File
import java.time.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class ResourceFile(
    val reviewedOn: String = "",
    val cycleOrigin: String = "",
    val cycleDays: Int = 0,
    val days: List<ResourceSpotFile> = emptyList(),
)

@Serializable
private data class ResourceSpotFile(
    val liuliu: String = "",
    val fluorita: String = "",
)

/**
 * Único origen de Liuliu y fluorita: el archivo publicado
 * `calendar/liuliu-fluorita.json` del repositorio de contenido.
 *
 * Igual que [SkyCatalog] con el clima: sin contenido descargado devuelve
 * [ResourceCalendar.EMPTY] y la interfaz muestra «Sin datos». No hay días
 * incrustados en la aplicación.
 */
object ResourceCatalog {
    private const val PATH = "calendar/liuliu-fluorita.json"
    private val json = Json { ignoreUnknownKeys = true }
    private val cached = ContentCache.Slot<ResourceCalendar>()

    fun load(context: Context): ResourceCalendar =
        cached.get(ContentCache.key(context)) { loadUncached(context) }

    /** Fuerza una recarga en la próxima lectura. */
    fun invalidate() = cached.clear()

    private fun loadUncached(context: Context): ResourceCalendar {
        val raw = runCatching {
            File(AndroidContentStore.liveDir(context), "files/$PATH").readText()
        }.getOrNull() ?: return ResourceCalendar.EMPTY
        return fromJson(raw)
    }

    /** Un archivo corrupto o incompleto devuelve un ciclo vacío sin lanzar. */
    fun fromJson(raw: String): ResourceCalendar = runCatching {
        val file = json.decodeFromString(ResourceFile.serializer(), raw)
        val origin = LocalDate.parse(file.cycleOrigin)
        require(file.days.isNotEmpty())
        require(file.cycleDays == 0 || file.cycleDays == file.days.size)
        val spots = file.days.map { day ->
            require(day.liuliu.isNotBlank() && day.fluorita.isNotBlank())
            day.liuliu.trim() to day.fluorita.trim()
        }
        ResourceCalendar(origin, spots)
    }.getOrDefault(ResourceCalendar.EMPTY)
}
