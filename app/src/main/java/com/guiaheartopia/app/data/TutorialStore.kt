package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tutorialStore by preferencesDataStore(name = "guia_tutorial")

/**
 * Cómo debe abrirse el tutorial al arrancar la app.
 */
enum class TutorialStart {
    /** El tutorial de esta versión ya se vio: no hay que mostrar nada. */
    None,

    /** Instalación nueva (nunca vio el tutorial): se muestra el tutorial completo. */
    Full,

    /** Ya había visto una versión anterior: mini tutorial solo con lo nuevo. */
    News,
}

/**
 * Estado del tutorial interactivo; no contiene datos de perfil.
 *
 * Se guarda la versión vista y no un simple booleano: al estrenar un tutorial
 * nuevo, quien ya tenía la app instalada ve solo el mini tutorial de novedades,
 * mientras que una instalación nueva ve el tutorial completo.
 */
object TutorialStore {
    /** Versión del tutorial que se muestra al instalar o actualizar. */
    const val CURRENT_VERSION = 3

    private val KEY_VERSION = intPreferencesKey("version")

    /** Decide cómo abrir el tutorial según la versión ya vista (0 = nunca vista). */
    fun startFor(versionSeen: Int): TutorialStart = when {
        versionSeen <= 0 -> TutorialStart.Full
        versionSeen < CURRENT_VERSION -> TutorialStart.News
        else -> TutorialStart.None
    }

    fun observeStart(context: Context): Flow<TutorialStart> =
        context.applicationContext.tutorialStore.data.map { prefs ->
            startFor(prefs[KEY_VERSION] ?: 0)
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
