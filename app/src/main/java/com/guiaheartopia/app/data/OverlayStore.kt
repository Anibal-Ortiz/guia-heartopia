package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val Context.overlayStore by preferencesDataStore(name = "guia_overlay")

/**
 * Estado de los contadores del overlay flotante.
 * Solo existe dentro del overlay; la app principal no lee este estado.
 */
object OverlayStore {

    /** Si el overlay está habilitado (toggle desde Ajustes de la app). */
    private val KEY_ENABLED = booleanPreferencesKey("overlay_enabled")

    /** Serialización JSON de la lista de contadores activos. */
    private val KEY_COUNTERS = stringPreferencesKey("overlay_counters")

    private val mutex = Mutex()

    private val Context.prefs
        get() = applicationContext.overlayStore

    /** Emite true si el overlay está habilitado. */
    fun observeEnabled(context: Context): Flow<Boolean> =
        context.prefs.data.map { prefs ->
            prefs[KEY_ENABLED] ?: false
        }

    /** Activa o desactiva el overlay. */
    suspend fun setEnabled(context: Context, enabled: Boolean) {
        context.prefs.edit { prefs ->
            prefs[KEY_ENABLED] = enabled
        }
    }

    /** Emite la lista actual de contadores. */
    fun observeCounters(context: Context): Flow<List<CounterInfo>> =
        context.prefs.data.map { prefs ->
            val json = prefs[KEY_COUNTERS] ?: ""
            if (json.isBlank()) emptyList() else Json.decodeFromString<List<CounterInfo>>(json)
        }

    /** Guarda la lista completa de contadores. */
    suspend fun saveCounters(context: Context, counters: List<CounterInfo>) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val json = Json.encodeToString<List<CounterInfo>>(counters)
                context.prefs.edit { prefs ->
                    prefs[KEY_COUNTERS] = json
                }
            }
        }
    }

    /** Actualiza un solo contador por id (valor, posición, etc.). */
    suspend fun updateCounter(context: Context, id: String, update: (CounterInfo) -> CounterInfo) {
        val current: List<CounterInfo> = observeCounters(context).first()
        val updated = current.map {
            if (it.id == id) update(it) else it
        }
        saveCounters(context, updated)
    }

    /** Agrega un nuevo contador a la lista. */
    suspend fun addCounter(context: Context, counter: CounterInfo) {
        val current: List<CounterInfo> = observeCounters(context).first()
        val updated = current + counter
        saveCounters(context, updated)
    }

    /** Elimina un contador por id (ocultar permanente). */
    suspend fun removeCounter(context: Context, id: String) {
        val current: List<CounterInfo> = observeCounters(context).first()
        val updated = current.filter { it.id != id }
        saveCounters(context, updated)
    }
}

@Serializable
data class CounterInfo(
    val id: String,
    val type: CounterType,
    var value: Long = 0,
    var timerRunning: Boolean = false,
    var timerCountDown: Boolean = false,
    var positionX: Float = 0f,
    var positionY: Float = 0f,
    var visible: Boolean = true,
    var label: String = ""
) {
    constructor() : this(id = java.util.UUID.randomUUID().toString(), type = CounterType.CLICK)
}

enum class CounterType { CLICK, TIMER }
