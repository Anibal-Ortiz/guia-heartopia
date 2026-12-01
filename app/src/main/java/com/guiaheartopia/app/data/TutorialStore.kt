package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tutorialStore by preferencesDataStore(name = "guia_tutorial")

/**
 * Estado del tutorial interactivo; no contiene datos de perfil.
 *
 * Se guarda la versión vista y no un simple booleano: al estrenar un tutorial
 * nuevo basta con subir [CURRENT_VERSION] para que todos lo vean una vez.
 */
object TutorialStore {
    /** Versión del tutorial que se muestra al instalar o actualizar. */
    const val CURRENT_VERSION = 2

    private val KEY_VERSION = intPreferencesKey("version")

    fun observe(context: Context): Flow<Boolean> =
        context.applicationContext.tutorialStore.data.map { prefs ->
            (prefs[KEY_VERSION] ?: 0) >= CURRENT_VERSION
        }

    suspend fun setSeen(context: Context, seen: Boolean) {
        context.applicationContext.tutorialStore.edit { prefs ->
            if (seen) {
                prefs[KEY_VERSION] = CURRENT_VERSION
            } else {
                prefs.remove(KEY_VERSION)
            }
        }
    }
}
