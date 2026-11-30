package com.guiaheartopia.app.data

import android.content.Context

/** Cápsulas de temporada cerradas en Inicio. Siguen disponibles en Calendario. */
object SeasonCapsuleStore {
    private const val PREFS = "season_capsules"
    private const val KEY_DISMISSED = "dismissed"

    fun all(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_DISMISSED, emptySet<String>()) ?: emptySet()

    fun dismiss(context: Context, id: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_DISMISSED, emptySet<String>()) ?: emptySet()
        prefs.edit().putStringSet(KEY_DISMISSED, current + id).apply()
    }
}
