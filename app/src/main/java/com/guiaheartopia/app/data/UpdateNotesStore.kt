package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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

private val Context.updateNotesStore by preferencesDataStore(name = "guia_update_notes")

/**
 * Estado de las notas de actualización; no contiene datos de perfil.
 *
 * El diálogo solo aparece cuando hay una actualización real: la app ya estaba instalada con
 * una versión anterior y ahora se ejecuta con una versión nueva. En una instalación limpia no
 * se muestra nada.
 */
object UpdateNotesStore {
    /** Código de versión para el que están preparadas las notas actuales. */
    const val CURRENT_VERSION_CODE = 63

    private val KEY_LAST_RUN = intPreferencesKey("last_run_version_code")
    private val KEY_SEEN_VERSION = intPreferencesKey("seen_version_code")

    private val mutex = Mutex()

    private val Context.prefs
        get() = applicationContext.updateNotesStore

    /**
     * Emite true solo si se deben mostrar las notas de actualización:
     * - [lastRun] > 0: la app ya se había ejecutado antes (descarta instalación nueva).
     * - [lastRun] < [currentVersionCode]: es una actualización, no la misma versión.
     * - [seen] < [currentVersionCode]: las notas de esta versión aún no se han mostrado.
     */
    fun observeShouldShow(context: Context, currentVersionCode: Int): Flow<Boolean> =
        context.prefs.data.map { prefs ->
            val lastRun = prefs[KEY_LAST_RUN] ?: 0
            val seen = prefs[KEY_SEEN_VERSION] ?: 0
            lastRun > 0 && lastRun < currentVersionCode && seen < currentVersionCode
        }

    /** Emite true si las notas de la versión actual ya se mostraron. */
    fun observeSeen(context: Context, currentVersionCode: Int): Flow<Boolean> =
        context.prefs.data.map { prefs ->
            val seen = prefs[KEY_SEEN_VERSION] ?: 0
            seen >= currentVersionCode
        }

    /**
     * Calcula UNA VEZ si se deben mostrar las notas, leyendo el estado actual
     * (versión anterior + vista) ANTES de registrar la ejecución con [markRun].
     *
     * Necesario porque [markRun] escribe `lastRun = currentVersionCode`; derivarlo
     * reactivamente de una Flow haría que `lastRun < currentVersionCode` deje de cumplirse.
     */
    suspend fun shouldShow(context: Context, currentVersionCode: Int): Boolean {
        val prefs = context.prefs.data.first()
        val lastRun = prefs[KEY_LAST_RUN] ?: 0
        val seen = prefs[KEY_SEEN_VERSION] ?: 0
        return lastRun > 0 && lastRun < currentVersionCode && seen < currentVersionCode
    }

    /** Registra la versión que acaba de ejecutarse (se llama en cada lanzamiento). */
    suspend fun markRun(context: Context, versionCode: Int) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                context.prefs.edit { prefs ->
                    prefs[KEY_LAST_RUN] = versionCode
                }
            }
        }
    }

    /** Marca las notas de esta versión como vistas. */
    suspend fun setSeen(context: Context, versionCode: Int) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                context.prefs.edit { prefs ->
                    prefs[KEY_SEEN_VERSION] = versionCode
                }
            }
        }
    }

    /** Resetea el estado para volver a mostrar el mensaje de actualización una vez. */
    suspend fun reset(context: Context) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                context.prefs.edit { prefs ->
                    prefs.remove(KEY_LAST_RUN)
                    prefs.remove(KEY_SEEN_VERSION)
                }
            }
        }
    }
}
