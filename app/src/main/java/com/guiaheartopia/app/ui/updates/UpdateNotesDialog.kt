package com.guiaheartopia.app.ui.updates

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.ui.components.PixelButton
import com.guiaheartopia.app.ui.components.PixelCard
import com.guiaheartopia.app.ui.theme.GreenDark
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.Line
import com.guiaheartopia.app.ui.theme.Muted
import com.guiaheartopia.app.ui.theme.Paper

/** Texto de las notas de la versión que muestra el diálogo de bienvenida a cada update. */
fun updateNotesFor(versionCode: Int): String = when (versionCode) {
    62 -> "Bienvenido a la versión 2.0.1 de WikiFan Heartopia: ahora se permite enviar todos los " +
        "códigos o solo uno en el update, y la Comunidad comparte imágenes con el clima listo para compartir."
    63 -> "Bienvenido a la versión 2.0.2 de WikiFan Heartopia: el overlay flotante es nuevo. Toca el borde " +
        "izquierdo para abrir el panel y crea temporizadores (regresivos o progresivos) y contadores de clics " +
        "que puedes mover por la pantalla mientras juegas."
    else -> "Novedades de la versión $versionCode de WikiFan Heartopia."
}

/**
 * Diálogo de notas de actualización: contenido en un `PixelCard` a la izquierda e **Inryukan
 * a la derecha** (sobre el fondo, como en el tutorial), con botón de cierre "Entendido".
 *
 * Es independiente del tutorial interactivo (`TutorialOverlay`): aparece una vez por versión
 * actualizada y no se mezcla con `tutorialActive`.
 */
@Composable
fun UpdateNotesDialog(
    versionName: String,
    notes: String,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Cuadro blanco a la izquierda: título, notas, botón
            Box(modifier = Modifier.weight(1f)) {
                PixelCard(
                    modifier = Modifier.fillMaxWidth(),
                    container = Paper,
                    shape = RoundedCornerShape(18.dp),
                    borderColor = Line,
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(GreenDark, CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Inryukan",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = GreenDark,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(text = "· guía", style = MaterialTheme.typography.labelSmall, color = Muted)
                            Spacer(Modifier.weight(1f))
                            Text(text = "v$versionName", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "¡Actualización $versionName!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Ink,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ink,
                        )
                        Spacer(Modifier.height(16.dp))
                        PixelButton(
                            text = "Entendido",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            // Inryukan a la derecha, sobre el fondo (no arriba del anuncio ni dentro del cuadro)
            Image(
                painter = painterResource(R.drawable.inryukan_celebra),
                contentDescription = null,
                // Recortar espacio blanco fuera de la figura (lado izquierdo) sin tocar el asset
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.height(160.dp),
            )
        }
    }
}
