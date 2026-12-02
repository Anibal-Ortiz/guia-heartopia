package com.guiaheartopia.app.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.R

/** Paleta del panel flotante (estilo «gestor de juegos»: azul noche, coral y cian). */
object OverlayColors {
    val Panel = Color(0xF00E1A20)
    val PanelSolid = Color(0xFF0E1A20)
    val Card = Color(0xFF13222B)
    val Tile = Color(0xFF1C2A33)
    val TileActive = Color(0xFF2A1C22)
    val Coral = Color(0xFFE5484D)
    val Cyan = Color(0xFF3EC6E0)
    val Text = Color(0xFFE6ECEF)
    val TextMuted = Color(0xFF8A9BA5)
    val TextFaint = Color(0xFF4F616B)
    val Divider = Color(0xFF26363F)
    val Floating = Color(0xB03A2A5C)
    val FloatingBorder = Color(0x40FFFFFF)
    val Handle = Color(0xE61B2A4A)
    val HandleBorder = Color(0x66FFFFFF)
    val Scrim = Color(0x55000000)
}

/** Tipografía cuadrada para títulos y cifras (Titillium, ya incluida en la app con licencia OFL). */
val TechTitleFamily = FontFamily(Font(R.font.titillium_bold, FontWeight.Bold))

val TechFamily = FontFamily(Font(R.font.titillium_bold, FontWeight.Bold))

/** Íconos dibujados a mano (la app no incluye la librería de íconos de Material). */
enum class OverlayIcon { BACK, PENCIL, PLUS, TIMER, PLAY, PAUSE, REPLAY, CLOSE, POWER, TAP, UP }

@Composable
fun OverlayGlyph(icon: OverlayIcon, color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) { drawGlyph(icon, color) }
}

private fun DrawScope.drawGlyph(icon: OverlayIcon, color: Color) {
    val w = size.width
    val s = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun p(x: Float, y: Float) = Offset(x * w, y * w)
    when (icon) {
        OverlayIcon.BACK -> {
            drawLine(color, p(0.2f, 0.5f), p(0.82f, 0.5f), s.width, StrokeCap.Round)
            drawPath(Path().apply { moveTo(0.48f * w, 0.22f * w); lineTo(0.2f * w, 0.5f * w); lineTo(0.48f * w, 0.78f * w) }, color, style = s)
        }
        OverlayIcon.PENCIL -> {
            drawPath(Path().apply {
                moveTo(0.2f * w, 0.8f * w); lineTo(0.24f * w, 0.62f * w); lineTo(0.66f * w, 0.2f * w)
                lineTo(0.8f * w, 0.34f * w); lineTo(0.38f * w, 0.76f * w); close()
            }, color, style = s)
        }
        OverlayIcon.PLUS -> {
            drawLine(color, p(0.5f, 0.2f), p(0.5f, 0.8f), s.width, StrokeCap.Round)
            drawLine(color, p(0.2f, 0.5f), p(0.8f, 0.5f), s.width, StrokeCap.Round)
        }
        OverlayIcon.TIMER -> {
            drawCircle(color, radius = w * 0.32f, center = p(0.5f, 0.56f), style = s)
            drawLine(color, p(0.5f, 0.56f), p(0.5f, 0.38f), s.width, StrokeCap.Round)
            drawLine(color, p(0.5f, 0.56f), p(0.63f, 0.64f), s.width, StrokeCap.Round)
            drawLine(color, p(0.4f, 0.1f), p(0.6f, 0.1f), s.width, StrokeCap.Round)
        }
        OverlayIcon.PLAY -> drawPath(Path().apply {
            moveTo(0.32f * w, 0.2f * w); lineTo(0.8f * w, 0.5f * w); lineTo(0.32f * w, 0.8f * w); close()
        }, color)
        OverlayIcon.PAUSE -> {
            drawRect(color, topLeft = p(0.28f, 0.22f), size = Size(0.14f * w, 0.56f * w))
            drawRect(color, topLeft = p(0.58f, 0.22f), size = Size(0.14f * w, 0.56f * w))
        }
        OverlayIcon.REPLAY -> {
            drawArc(color, startAngle = -60f, sweepAngle = 300f, useCenter = false,
                topLeft = p(0.2f, 0.2f), size = Size(0.6f * w, 0.6f * w), style = s)
            drawPath(Path().apply { moveTo(0.62f * w, 0.12f * w); lineTo(0.68f * w, 0.26f * w); lineTo(0.52f * w, 0.3f * w) }, color, style = s)
            drawPath(Path().apply { moveTo(0.44f * w, 0.38f * w); lineTo(0.62f * w, 0.5f * w); lineTo(0.44f * w, 0.62f * w); close() }, color)
        }
        OverlayIcon.CLOSE -> {
            drawLine(color, p(0.26f, 0.26f), p(0.74f, 0.74f), s.width, StrokeCap.Round)
            drawLine(color, p(0.74f, 0.26f), p(0.26f, 0.74f), s.width, StrokeCap.Round)
        }
        OverlayIcon.POWER -> {
            drawArc(color, startAngle = -50f, sweepAngle = 280f, useCenter = false,
                topLeft = p(0.2f, 0.22f), size = Size(0.6f * w, 0.6f * w), style = s)
            drawLine(color, p(0.5f, 0.14f), p(0.5f, 0.48f), s.width, StrokeCap.Round)
        }
        OverlayIcon.TAP -> {
            drawCircle(color, radius = w * 0.12f, center = p(0.5f, 0.4f))
            drawCircle(color, radius = w * 0.28f, center = p(0.5f, 0.4f), style = s)
            drawLine(color, p(0.5f, 0.52f), p(0.5f, 0.88f), s.width, StrokeCap.Round)
        }
        OverlayIcon.UP -> {
            drawLine(color, p(0.5f, 0.82f), p(0.5f, 0.2f), s.width, StrokeCap.Round)
            drawPath(Path().apply { moveTo(0.24f * w, 0.44f * w); lineTo(0.5f * w, 0.18f * w); lineTo(0.76f * w, 0.44f * w) }, color, style = s)
        }
    }
}
