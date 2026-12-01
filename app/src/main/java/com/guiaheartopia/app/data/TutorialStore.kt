package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tutorialStore by preferencesDataStore(name = "guia_tutorial")

/** Estado del tutorial rápido; no contiene datos de perfil. */
object TutorialStore {
    private val KEY_SEEN = booleanPreferencesKey("seen")

    fun observe(context: Context): Flow<Boolean> =
        context.applicationContext.tutorialStore.data.map { prefs ->
            prefs[KEY_SEEN] ?: false
        }

    suspend fun setSeen(context: Context, seen: Boolean) {
        context.applicationContext.tutorialStore.edit { prefs ->
            prefs[KEY_SEEN] = seen
        }
    }
}
