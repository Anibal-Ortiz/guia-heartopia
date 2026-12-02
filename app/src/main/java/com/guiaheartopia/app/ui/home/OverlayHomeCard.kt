package com.guiaheartopia.app.ui.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guiaheartopia.app.data.OverlayStore
import com.guiaheartopia.app.ui.components.PixelButton
import com.guiaheartopia.app.ui.components.PixelCard
import com.guiaheartopia.app.ui.theme.Muted
import com.guiaheartopia.app.ui.theme.Paper
import com.guiaheartopia.app.ui.tutorial.LocalTutorialRegistry
import com.guiaheartopia.app.ui.tutorial.TutorialAnchor
import com.guiaheartopia.app.ui.tutorial.tutorialTarget
import kotlinx.coroutines.launch

/**
 * Módulo del overlay flotante en Inicio: solo muestra u oculta el overlay.
 * Toda su configuración (temporizadores y contadores) se maneja desde la pestaña del borde izquierdo.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OverlayHomeCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val enabled by OverlayStore.observeEnabled(context).collectAsStateWithLifecycle(initialValue = false)
    // Si falta el permiso, se pide y se activa solo al volver con el permiso concedido.
    var pendingEnable by remember { mutableStateOf(false) }
    LifecycleResumeEffect(pendingEnable) {
        if (pendingEnable && Settings.canDrawOverlays(context)) {
            pendingEnable = false
            scope.launch { OverlayStore.setEnabled(context, true) }
        }
        onPauseOrDispose { }
    }

    // El tutorial trae esta tarjeta a la vista cuando la explica.
    val registry = LocalTutorialRegistry.current
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(registry?.requested) {
        if (registry?.requested == TutorialAnchor.OverlayCard) bringIntoView.bringIntoView()
    }

    PixelCard(
        modifier = modifier
            .bringIntoViewRequester(bringIntoView)
            .tutorialTarget(TutorialAnchor.OverlayCard)
            .testTag("overlay_card"),
        container = Paper,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Overlay flotante",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            )
            Text(
                "Temporizadores y contadores sobre el juego; se manejan desde la pestaña del borde izquierdo.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PixelButton(
                    text = if (enabled) "Ocultar overlay" else "Mostrar overlay",
                    onClick = {
                        if (enabled) {
                            scope.launch { OverlayStore.setEnabled(context, false) }
                        } else if (Settings.canDrawOverlays(context)) {
                            scope.launch { OverlayStore.setEnabled(context, true) }
                        } else {
                            pendingEnable = true
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}"),
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { context.startActivity(intent) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
