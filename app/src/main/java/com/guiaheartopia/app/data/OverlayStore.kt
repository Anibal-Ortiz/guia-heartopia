package com.guiaheartopia.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.guiaheartopia.app.overlay.OverlayConfig
import com.guiaheartopia.app.overlay.OverlayConfigCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.overlayStore by preferencesDataStore(name = "guia_overlay")

/**
 * Persistencia del overlay flotante («Ayuda de tiempo»): interruptor general, botones
 * configurados (temporizadores y contadores de clics), sus posiciones y la del tirador.
 * La comparten el servicio del overlay y la pantalla de Ajustes de la app.
 */
object OverlayStore {

    /** Si el overlay está habilitado (interruptor de Ajustes de la app). */
    private val KEY_ENABLED = booleanPreferencesKey("overlay_enabled")

    /** Configuración v2 en JSON (ver [OverlayConfig]). */
    private val KEY_CONFIG = stringPreferencesKey("overlay_config_v2")

    /** Formato antiguo (contadores v1); se borra al guardar la configuración nueva. */
    private val KEY_LEGACY_COUNTERS = stringPreferencesKey("overlay_counters")

    private val Context.prefs
        get() = applicationContext.overlayStore

    fun observeEnabled(context: Context): Flow<Boolean> =
        context.prefs.data.map { it[KEY_ENABLED] ?: false }.distinctUntilChanged()

    suspend fun setEnabled(context: Context, enabled: Boolean) {
        context.prefs.edit { it[KEY_ENABLED] = enabled }
    }

    fun observeConfig(context: Context): Flow<OverlayConfig> =
        context.prefs.data.map { OverlayConfigCodec.decode(it[KEY_CONFIG]) }.distinctUntilChanged()

    /** Cambio atómico: lee, transforma y guarda en una sola transacción (no se pierden clics). */
    suspend fun updateConfig(context: Context, transform: (OverlayConfig) -> OverlayConfig) {
        context.prefs.edit { prefs ->
            val current = OverlayConfigCodec.decode(prefs[KEY_CONFIG])
            prefs[KEY_CONFIG] = OverlayConfigCodec.encode(transform(current))
            prefs.remove(KEY_LEGACY_COUNTERS)
        }
    }
}
