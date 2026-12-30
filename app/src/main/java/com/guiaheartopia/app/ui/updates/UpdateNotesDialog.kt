package com.guiaheartopia.app.ui.updates

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
    62 -> "Bienvenido a la versión 2.0.2 de WikiFan Heartopia: llega el overlay flotante. Actívalo en Inicio, " +
        "toca la pestaña del borde izquierdo y crea temporizadores (regresivos o progresivos) y contadores de " +
        "clics que puedes mover por la pantalla mientras juegas."
    63 -> "Bienvenido a la versión 2.0.3 de WikiFan Heartopia: llega el overlay flotante. Actívalo en Inicio, " +
        "toca la pestaña del borde izquierdo y crea temporizadores (regresivos o progresivos) y contadores de " +
        "clics que puedes mover por la pantalla mientras juegas."
    65 -> "Bienvenido a la versión 2.0.5 de WikiFan Heartopia: llega el modo evento. Actívalo en Inicio " +
        "cuando haya una temporada vigente para ver solo lo de esa temporada, con sus alarmas y accesos " +
        "directos; en tema oscuro las diez cabeceras estrenan ilustraciones nocturnas. En Ajustes → " +
        "Recordatorios ahora eliges Pesca, Aves, Insectos y Shows: las actividades especiales y los shows " +
        "—como el Show de Atara a las 19:10, con aviso 15 min antes— se actualizan desde el contenido publicado."
    67 -> "Bienvenido a la versión 2.0.7 de WikiFan Heartopia: llega la actualización de contenido del 24 de " +
        "diciembre (nuevas criaturas, cultivos, flores y recetas) y vuelve a funcionar el filtro de " +
        "«Temporadas pasadas» en la guía de criaturas."
    68 -> "Bienvenido a la versión 2.0.8 de WikiFan Heartopia: vuelve a mostrarse Huerto → Siembras con " +
        "todos los cultivos de temporada (incluido el brócoli) y las recetas ya enseñan las imágenes de sus " +
        "ingredientes, con el nombre como respaldo si falta algún dibujo."
    else -> "Novedades de la versión $versionCode de WikiFan Heartopia."
}

/**
 * Diálogo de notas de actualización: título y mensaje en un `PixelCard`, con Inryukan
 * debajo y fuera de la tarjeta (completo, sin halo blanco), y el botón "Entendido" dentro.
 *
 * Es independiente del tutorial interactivo (`TutorialOverlay`): aparece una vez por versión
 * actualizada y no se mezcla con `tutorialActive`. No modifica los assets compartidos
 * con el tutorial.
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
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
        // Fuera de la tarjeta, debajo y centrado: copia sin halo blanco para que se vea limpio
        // sobre el fondo oscurecido.
        Spacer(Modifier.height(8.dp))
        Image(
            painter = painterResource(R.drawable.inryukan_celebra_limpio),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(150.dp),
        )
        }
    }
}
