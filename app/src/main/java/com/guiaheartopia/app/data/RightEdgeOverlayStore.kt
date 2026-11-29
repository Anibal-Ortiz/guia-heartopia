package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.guiaheartopia.app.domain.OverlayWidget
import com.guiaheartopia.app.domain.resetOverlayRuntime
import kotlinx.coroutines.flow.first
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val Context.rightEdgeOverlayStore by preferencesDataStore(name = "right_edge_overlay")

/** Persistencia local del layout de recuadros; no sincroniza con contenido remoto. */
object RightEdgeOverlayStore {
    private val KEY_WIDGETS = stringPreferencesKey("widgets")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** Carga layout y reinicia valores de sesión. */
    suspend fun load(context: Context): List<OverlayWidget> {
        val raw = context.applicationContext.rightEdgeOverlayStore.data
            .first()[KEY_WIDGETS].orEmpty()
        return runCatching {
            json.decodeFromString(ListSerializer(OverlayWidget.serializer()), raw)
                .map(::resetOverlayRuntime)
        }.getOrDefault(emptyList())
    }

    /** Guarda cantidad, tipo, ubicación y configuración inicial; resetea runtime al guardar. */
    suspend fun save(context: Context, widgets: List<OverlayWidget>) {
        val sanitized = widgets.map(::resetOverlayRuntime)
        context.applicationContext.rightEdgeOverlayStore.edit { prefs ->
            prefs[KEY_WIDGETS] = json.encodeToString(ListSerializer(OverlayWidget.serializer()), sanitized)
        }
    }

}
