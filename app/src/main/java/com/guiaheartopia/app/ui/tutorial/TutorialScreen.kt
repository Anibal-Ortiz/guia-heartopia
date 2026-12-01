package com.guiaheartopia.app.ui.tutorial

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.ui.components.AdFreeStatusChip
import com.guiaheartopia.app.ui.components.PixelButton
import com.guiaheartopia.app.ui.components.PixelCard
import com.guiaheartopia.app.ui.components.PremiumStatusChip

private data class TutorialStep(
    val title: String,
    val subtitle: String,
    val bullets: List<String>,
    val isFirst: Boolean = false,
)

private val steps = listOf(
    TutorialStep(
        title = "Sin ads y Premium",
        subtitle = "Dos botones diferentes; no son lo mismo.",
        isFirst = true,
        bullets = listOf(
            "Sin ads: ver un vídeo recompensado da 3 horas sin anuncios. Con tope de 12 horas; puedes añadir 3 horas más cuando queden 9 horas o menos.",
            "Sin ads quita banner y avisos entre pantallas; no es una suscripción permanente.",
            "Premium: ver un vídeo recompensado da 3 horas de alarmas. Con tope de 12 horas.",
            "Premium desbloquea alarmas de siembra y cultivo, y comunidad cuando está disponible; no es lo mismo que Sin ads.",
        ),
    ),
    TutorialStep(
        title = "Inicio",
        subtitle = "Tu resumen diario.",
        bullets = listOf(
            "Saludo, fecha, avatar, clima de hoy y hora del juego.",
            "Cápsulas de temporada y recursos del día.",
            "Cultivos en curso, colección y accesos rápidos.",
            "Si falta información, la app dice que no hay datos; no inventa.",
        ),
    ),
    TutorialStep(
        title = "Guía",
        subtitle = "Catálogo rápido.",
        bullets = listOf(
            "Busca peces, aves, insectos y fauna.",
            "Filtra por disponible ahora, horario, clima, lugar y nivel.",
            "Conseguido y certificado son marcas separadas.",
            "Algunas entradas no son certificables.",
            "Aviso de próxima franja disponible si la app puede calcularla.",
        ),
    ),
    TutorialStep(
        title = "Aficiones + Calendario",
        subtitle = "Lo que cultivas y cuándo.",
        bullets = listOf(
            "Huerto: siembras, flores, cultivos, precios y recetas conectadas.",
            "Cocina: recetas e ingredientes; conseguido y certificado.",
            "Oficios: cocina, siembra, pesca, aves e insectos, con nivel personal.",
            "Calendario: mes, país, zona, clima, eventos, Fluorita y Liuliu.",
            "Tramos del juego: noche, amanecer, día y atardecer; servidor UTC−5.",
        ),
    ),
    TutorialStep(
        title = "Comunidad + Ajustes",
        subtitle = "Comparte y ajusta lo básico.",
        bullets = listOf(
            "Comunidad crea imágenes propias; no oficiales; puede requerir Premium.",
            "Ajustes: país/zona, tema, anuncios, avisos, respaldo, privacidad y contenido.",
            "Contenido público se actualiza con verificación; sin datos no se rellena.",
            "Respaldo manual para mover progreso si quieres.",
            "Todo lo principal queda en el dispositivo.",
        ),
    ),
)

@Composable
fun TutorialScreen(
    onFinish: () -> Unit,
    onSkip: () -> Unit,
    onRepeat: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val durationMillis = if (reduceMotion) 0 else 420
    var page by rememberSaveable { mutableIntStateOf(0) }
    var visible by remember(page) { mutableStateOf(false) }

    LaunchedEffect(page) {
        visible = false
        visible = true
    }

    val safePage = page.coerceIn(0, steps.lastIndex)
    val step = steps[safePage]
    val progress = (safePage + 1).toFloat() / steps.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Tutorial rápido",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
            PixelButton(
                text = "Saltar",
                onClick = onSkip,
                outlined = true,
                modifier = Modifier.testTag("tutorial_skip"),
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Paso ${safePage + 1} de ${steps.size}",
            style = MaterialTheme.typography.labelMedium,
        )

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(durationMillis)),
            exit = fadeOut(animationSpec = tween(durationMillis)),
        ) {
            PixelCard(Modifier.fillMaxWidth()) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = step.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                if (step.isFirst) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdFreeStatusChip(untilMillis = 0L, onWatchAdFree = {})
                        PremiumStatusChip(untilMillis = 0L, onWatchAlarmAd = {})
                    }
                    Spacer(Modifier.height(10.dp))
                }
                step.bullets.forEach { bullet ->
                    Text(
                        text = "• $bullet",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 3.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelButton(
                text = "Anterior",
                onClick = { page = (page - 1).coerceAtLeast(0) },
                outlined = true,
                enabled = safePage > 0,
                modifier = Modifier.weight(1f),
            )
            PixelButton(
                text = "Repetir",
                onClick = {
                    page = 0
                    onRepeat()
                },
                outlined = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tutorial_repeat"),
            )
            PixelButton(
                text = if (safePage == steps.lastIndex) "Empezar" else "Siguiente",
                onClick = {
                    if (safePage == steps.lastIndex) onFinish() else page = safePage + 1
                },
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = "No se muestran anuncios dentro del tutorial.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
