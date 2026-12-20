package com.guiaheartopia.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.ui.theme.BannerSubtitle
import com.guiaheartopia.app.ui.theme.CardLine
import com.guiaheartopia.app.ui.theme.CardPaper
import com.guiaheartopia.app.ui.theme.Cream
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.LocalAppPalette
import com.guiaheartopia.app.ui.theme.artworkColorFilter

fun watercolorFor(category: String): Int? = when (category) {
    "Peces" -> R.drawable.acuarela_peces
    "Pájaros", "Aves" -> R.drawable.acuarela_aves
    "Insectos" -> R.drawable.acuarela_insectos
    "Fauna" -> R.drawable.acuarela_fauna
    else -> null
}

fun washiFor(category: String?): Int = when (category) {
    "Peces", "Pesca" -> R.drawable.washi_teal
    "Pájaros", "Aves", "Fauna", "Cocina", "Observación de aves" -> R.drawable.washi_rosa
    "Insectos", "Siembra", "Captura de insectos" -> R.drawable.washi_verde
    else -> R.drawable.washi_kraft
}

@Composable
fun NotebookCard(
    category: String? = null,
    modifier: Modifier = Modifier,
    container: Color = CardPaper,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    elevation: Dp = 0.dp,
    borderColor: Color = CardLine,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, top = 12.dp)
                .shadow(elevation, shape)
                .background(container, shape)
                .border(1.dp, borderColor, shape)
                .padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            content = content,
        )
        Image(
            painter = painterResource(washiFor(category)),
            contentDescription = null,
            colorFilter = artworkColorFilter(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-10).dp, y = 2.dp)
                .width(84.dp)
                .rotate(-30f),
            contentScale = ContentScale.FillWidth,
        )
    }
}

@Composable
fun Modifier.bleed(horizontal: Dp): Modifier = layout { measurable, constraints ->
    val extra = horizontal.roundToPx()
    val width = (constraints.maxWidth + extra * 2).coerceAtLeast(0)
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) {
        placeable.place(-extra, 0)
    }
}

@Composable
fun SectionBanner(
    image: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    bleed: Dp = 16.dp,
    compact: Boolean = false,
    onBack: (() -> Unit)? = null,
    imageOffsetY: Dp = 0.dp,
    imageScale: Float = 2.6f,
) {
    Box(
        modifier
            .bleed(bleed)
            .heightIn(min = if (compact) 92.dp else 132.dp)
            .background(Cream),
    ) {
        // Imagen al DOBLE de tamaño: escalada ×2 desde la esquina inferior derecha.
        // Sin clip: la imagen puede sobresalir hacia arriba sin recortarse.
        Box(Modifier.matchParentSize()) {
            Image(
                painter = painterResource(headerForTheme(image)),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(y = imageOffsetY)
                    .fillMaxHeight()
                    .fillMaxWidth(if (compact) 0.62f else 0.7f)
                    .graphicsLayer {
                        scaleX = imageScale
                        scaleY = imageScale
                        // Escalado mayor para que, aunque se baje con imageOffsetY,
                        // la imagen siga sobresaliendo por encima del banner.
                        transformOrigin = TransformOrigin(1f, 1f) // ancla abajo-derecha
                    },
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomEnd,
            )
        }
        EventBannerOverlay(Modifier.matchParentSize())
        Column(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth(if (compact) 0.72f else 0.78f)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Cream,
                            Cream.copy(alpha = 0.95f),
                            Cream.copy(alpha = 0f),
                        ),
                    ),
                )
                .padding(
                    start = 16.dp,
                    top = if (compact) 6.dp else 8.dp,
                    end = 12.dp,
                    bottom = if (compact) 10.dp else 16.dp,
                ),
        ) {
            // Botón Atrás integrado en la cabecera (sin fila propia)
            if (onBack != null) {
                TextButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("Atrás", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                title,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                color = Ink,
                softWrap = true,
            )
            Text(
                subtitle,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                color = BannerSubtitle,
                softWrap = true,
            )
        }
    }
}

/** Versión de [SectionBanner] que recibe un [Painter], útil para imágenes cargadas desde el repositorio compartido vía Coil. */
@Composable
fun SectionBanner(
    painter: Painter,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    bleed: Dp = 16.dp,
    compact: Boolean = false,
    onBack: (() -> Unit)? = null,
    imageOffsetY: Dp = 0.dp,
    imageScale: Float = 2.6f,
) {
    Box(
        modifier
            .bleed(bleed)
            .heightIn(min = if (compact) 92.dp else 132.dp)
            .background(Cream),
    ) {
        Box(Modifier.matchParentSize()) {
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(y = imageOffsetY)
                    .fillMaxHeight()
                    .fillMaxWidth(if (compact) 0.62f else 0.7f)
                    .graphicsLayer {
                        scaleX = imageScale
                        scaleY = imageScale
                        transformOrigin = TransformOrigin(1f, 1f)
                    },
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomEnd,
            )
        }
        EventBannerOverlay(Modifier.matchParentSize())
        Column(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth(if (compact) 0.72f else 0.78f)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Cream,
                            Cream.copy(alpha = 0.95f),
                            Cream.copy(alpha = 0f),
                        ),
                    ),
                )
                .padding(
                    start = 16.dp,
                    top = if (compact) 6.dp else 8.dp,
                    end = 12.dp,
                    bottom = if (compact) 10.dp else 16.dp,
                ),
        ) {
            // Botón Atrás integrado en la cabecera (sin fila propia)
            if (onBack != null) {
                TextButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("Atrás", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                title,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                color = Ink,
                softWrap = true,
            )
            Text(
                subtitle,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                color = BannerSubtitle,
                softWrap = true,
            )
        }
    }
}

/** Cabecera ilustrada del modo evento equivalente a una cabecera normal, o null si no tiene. */
fun eventHeaderFor(light: Int): Int? = when (light) {
    R.drawable.header_inicio -> R.drawable.header_evento_inicio
    R.drawable.header_aficiones -> R.drawable.header_evento_aficiones
    R.drawable.header_clima -> R.drawable.header_evento_clima
    R.drawable.header_guia -> R.drawable.header_evento_guia
    R.drawable.header_ajustes -> R.drawable.header_evento_ajustes
    R.drawable.header_cocina -> R.drawable.header_evento_cocina
    R.drawable.header_codigos -> R.drawable.header_evento_codigos
    R.drawable.header_comunidad -> R.drawable.header_evento_comunidad
    R.drawable.header_huerto -> R.drawable.header_evento_huerto
    R.drawable.header_niveles -> R.drawable.header_evento_niveles
    else -> null
}

/** Variante nocturna de la cabecera del modo evento, para tema oscuro. */
fun eventDarkHeaderFor(light: Int): Int? = when (light) {
    R.drawable.header_inicio -> R.drawable.header_evento_inicio_dark
    R.drawable.header_aficiones -> R.drawable.header_evento_aficiones_dark
    R.drawable.header_clima -> R.drawable.header_evento_clima_dark
    R.drawable.header_guia -> R.drawable.header_evento_guia_dark
    R.drawable.header_ajustes -> R.drawable.header_evento_ajustes_dark
    R.drawable.header_cocina -> R.drawable.header_evento_cocina_dark
    R.drawable.header_codigos -> R.drawable.header_evento_codigos_dark
    R.drawable.header_comunidad -> R.drawable.header_evento_comunidad_dark
    R.drawable.header_huerto -> R.drawable.header_evento_huerto_dark
    R.drawable.header_niveles -> R.drawable.header_evento_niveles_dark
    else -> null
}

/**
 * En modo evento usa las ilustraciones de la temporada, con su versión nocturna
 * propia cuando el tema es oscuro. En modo oscuro normal usa las cabeceras con
 * el papel recortado (transparente), para que el dibujo se apoye directamente
 * sobre el fondo oscuro en vez de arrastrar su rectángulo crema original.
 */
@Composable
fun headerForTheme(light: Int): Int {
    val palette = LocalAppPalette.current
    if (palette.isEvent) {
        val event = eventHeaderFor(light) ?: return light
        return if (palette.isDarkTheme) eventDarkHeaderFor(light) ?: event else event
    }
    if (!palette.isDarkTheme) return light
    return when (light) {
        R.drawable.header_inicio -> R.drawable.header_inicio_dark
        R.drawable.header_aficiones -> R.drawable.header_aficiones_dark
        R.drawable.header_clima -> R.drawable.header_clima_dark
        R.drawable.header_guia -> R.drawable.header_guia_dark
        R.drawable.header_ajustes -> R.drawable.header_ajustes_dark
        R.drawable.header_cocina -> R.drawable.header_cocina_dark
        R.drawable.header_codigos -> R.drawable.header_codigos_dark
        R.drawable.header_comunidad -> R.drawable.header_comunidad_dark
        R.drawable.header_huerto -> R.drawable.header_huerto_dark
        R.drawable.header_niveles -> R.drawable.header_niveles_dark
        else -> light
    }
}

@Composable
fun TwigDivider(index: Int, modifier: Modifier = Modifier) {
    if (LocalAppPalette.current.isEvent) {
        EventDivider(modifier)
        return
    }
    Image(
        painter = painterResource(if (index % 2 == 0) R.drawable.ramita_1 else R.drawable.ramita_2),
        contentDescription = "Separador",
        colorFilter = artworkColorFilter(),
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp),
        contentScale = ContentScale.FillWidth,
    )
}
