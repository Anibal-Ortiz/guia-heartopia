package com.guiaheartopia.app.data

import android.content.Context

/** Desplazamiento de un elemento de la tarjeta como fracción de ancho/alto. */
data class CardOffset(val x: Float, val y: Float)

/** Posiciones elegidas a mano para los textos y cápsulas de las tarjetas de comunidad. */
object CommunityLayoutStore {
    private const val PREFS = "community_layout"

    fun load(context: Context, key: String): CardOffset? {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, null)
            ?: return null
        val parts = raw.split(',')
        if (parts.size != 2) return null
        return try {
            CardOffset(parts[0].toFloat(), parts[1].toFloat())
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun save(context: Context, key: String, offset: CardOffset) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(key, "${offset.x},${offset.y}")
            .apply()
    }
}
