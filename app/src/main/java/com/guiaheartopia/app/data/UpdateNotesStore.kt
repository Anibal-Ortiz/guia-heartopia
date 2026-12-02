package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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
    const val CURRENT_VERSION_CODE = 62

    private val KEY_LAST_RUN = intPreferencesKey("last_run_version_code")
    private val KEY_SEEN_VERSION = intPreferencesKey("seen_version_code")

    /**
     * Emite true solo si se cumplen las tres condiciones:
     * - [lastRun] > 0: la app ya se había ejecutado antes (descarta instalación nueva).
     * - [lastRun] < [currentVersionCode]: es una actualización, no la misma versión.
     * - [seen] < [currentVersionCode]: las notas de esta versión aún no se han mostrado.
     */
    fun observe(context: Context, currentVersionCode: Int): Flow<Boolean> =
        context.applicationContext.updateNotesStore.data.map { prefs ->
            val lastRun = prefs[KEY_LAST_RUN] ?: 0
            val seen = prefs[KEY_SEEN_VERSION] ?: 0
            lastRun > 0 && lastRun < currentVersionCode && seen < currentVersionCode
        }

    /** Registra la versión que acaba de ejecutarse (se llama en cada lanzamiento). */
    suspend fun markRun(context: Context, versionCode: Int) {
        context.applicationContext.updateNotesStore.edit { prefs ->
            prefs[KEY_LAST_RUN] = versionCode
        }
    }

    /** Marca las notas de esta versión como vistas. */
    suspend fun setSeen(context: Context, versionCode: Int) {
        context.applicationContext.updateNotesStore.edit { prefs ->
            prefs[KEY_SEEN_VERSION] = versionCode
        }
    }
}
