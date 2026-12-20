package com.guiaheartopia.app

import com.guiaheartopia.app.ui.components.eventDarkHeaderFor
import com.guiaheartopia.app.ui.components.eventHeaderFor
import com.guiaheartopia.app.ui.theme.DarkPalette
import com.guiaheartopia.app.ui.theme.EventDarkPalette
import com.guiaheartopia.app.ui.theme.EventPalette
import com.guiaheartopia.app.ui.theme.LightPalette
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventThemeTest {
    @Test
    fun eventPalettesAreFlaggedForThemeScopes() {
        assertTrue(EventPalette.isEvent)
        assertFalse(EventPalette.isDarkTheme)
        assertTrue(EventDarkPalette.isEvent)
        assertTrue(EventDarkPalette.isDarkTheme)
    }

    @Test
    fun basePalettesStayUnchangedAndFlagDarkTheme() {
        assertFalse(LightPalette.isEvent)
        assertFalse(LightPalette.isDarkTheme)
        assertFalse(DarkPalette.isEvent)
        assertTrue(DarkPalette.isDarkTheme)
    }

    @Test
    fun eventPaletteRecolorsPrimaryAndPanels() {
        assertNotEquals(LightPalette.green, EventPalette.green)
        assertNotEquals(LightPalette.paper, EventPalette.paper)
        assertNotEquals(LightPalette.line, EventPalette.line)
        assertNotEquals(DarkPalette.green, EventDarkPalette.green)
        assertNotEquals(DarkPalette.cream, EventDarkPalette.cream)
    }

    @Test
    fun everyScreenHeaderHasAnEventIllustration() {
        val pairs = listOf(
            Triple(R.drawable.header_inicio, R.drawable.header_evento_inicio, R.drawable.header_evento_inicio_dark),
            Triple(R.drawable.header_aficiones, R.drawable.header_evento_aficiones, R.drawable.header_evento_aficiones_dark),
            Triple(R.drawable.header_guia, R.drawable.header_evento_guia, R.drawable.header_evento_guia_dark),
            Triple(R.drawable.header_huerto, R.drawable.header_evento_huerto, R.drawable.header_evento_huerto_dark),
            Triple(R.drawable.header_cocina, R.drawable.header_evento_cocina, R.drawable.header_evento_cocina_dark),
            Triple(R.drawable.header_clima, R.drawable.header_evento_clima, R.drawable.header_evento_clima_dark),
            Triple(R.drawable.header_ajustes, R.drawable.header_evento_ajustes, R.drawable.header_evento_ajustes_dark),
            Triple(R.drawable.header_codigos, R.drawable.header_evento_codigos, R.drawable.header_evento_codigos_dark),
            Triple(R.drawable.header_comunidad, R.drawable.header_evento_comunidad, R.drawable.header_evento_comunidad_dark),
            Triple(R.drawable.header_niveles, R.drawable.header_evento_niveles, R.drawable.header_evento_niveles_dark),
        )
        pairs.forEach { (normal, event, dark) ->
            assertTrue(eventHeaderFor(normal) == event)
            assertTrue(eventDarkHeaderFor(normal) == dark)
        }
        assertTrue(eventHeaderFor(R.drawable.ramita_1) == null)
        assertTrue(eventDarkHeaderFor(R.drawable.ramita_1) == null)
    }
}
