package com.guiaheartopia.app.ui.community

import android.content.Context
import com.guiaheartopia.app.data.AndroidContentStore

/** Rutas de las imágenes de la pestaña Comunidad dentro del overlay de contenido publicado. */
object CommunityImagePaths {
    fun headerFor(paletteDark: Boolean): String =
        if (paletteDark) "comunidad/header_comunidad_dark.jpg" else "comunidad/header_comunidad.jpg"

    val backgrounds = listOf(
        "comunidad/calendario_prado.jpg",
        "comunidad/calendario_ventana.jpg",
        "comunidad/calendario_noche.jpg",
        "comunidad/fondo_arcoiris.jpg",
        "comunidad/fondo_lectura.jpg",
        "comunidad/fondo_balcon.jpg",
    )

    /** Indica si una imagen ya fue sincronizada desde el repositorio compartido y existe localmente. */
    fun exists(context: Context, relativePath: String): Boolean =
        AndroidContentStore.overlayFile(context, relativePath)?.isFile == true
}
