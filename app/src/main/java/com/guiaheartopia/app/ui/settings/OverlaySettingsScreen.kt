package com.guiaheartopia.app.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guiaheartopia.app.data.OverlayStore
import com.guiaheartopia.app.overlay.OverlayColors
import com.guiaheartopia.app.overlay.OverlayConfigCodec
import com.guiaheartopia.app.overlay.TimeHelpContent
import com.guiaheartopia.app.overlay.TimeHelpState
import com.guiaheartopia.app.ui.components.PixelCard
import com.guiaheartopia.app.ui.theme.CardLine
import com.guiaheartopia.app.ui.theme.Paper
import kotlinx.coroutines.launch

/** Abre la pantalla del sistema para conceder «Mostrar sobre otras apps». */
fun openOverlayPermission(context: Context) {
    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

/**
 * Tarjeta de Ajustes del overlay flotante: interruptor general, permiso y la misma
 * «Ayuda de tiempo» del panel flotante (temporizadores y contadores) para configurarla desde la app.
 */
@Composable
fun OverlaySettingsCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val overlayEnabled by OverlayStore.observeEnabled(context).collectAsStateWithLifecycle(initialValue = false)
    val config by OverlayStore.observeConfig(context).collectAsStateWithLifecycle(initialValue = OverlayConfigCodec.default())
    var hasPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleResumeEffect(Unit) {
        hasPermission = Settings.canDrawOverlays(context)
        onPauseOrDispose { }
    }
    val timeHelp = remember { TimeHelpState() }

    PixelCard(container = Paper, borderColor = CardLine) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Overlay flotante", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Un tirador en el borde izquierdo abre un panel sobre el juego con temporizadores " +
                        "y contadores de clics que puedes mover por la pantalla.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Switch(
                checked = overlayEnabled,
                onCheckedChange = { newValue ->
                    if (newValue && !Settings.canDrawOverlays(context)) openOverlayPermission(context)
                    scope.launch { OverlayStore.setEnabled(context, newValue) }
                },
                colors = SwitchDefaults.colors(
                    // No verde: neutro, igual que otros módulos
                    checkedThumbColor = MaterialTheme.colorScheme.onSurface,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    checkedBorderColor = MaterialTheme.colorScheme.outline,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
        }
        if (overlayEnabled && !hasPermission) {
            Text(
                "Falta el permiso «Mostrar sobre otras apps». Sin él, el overlay no puede aparecer.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            TextButton(onClick = { openOverlayPermission(context) }) { Text("Conceder permiso") }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(OverlayColors.PanelSolid)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            TimeHelpContent(
                state = timeHelp,
                config = config,
                onUpdate = { transform -> scope.launch { OverlayStore.updateConfig(context, transform) } },
                onExit = null,
                scrollable = false,
            )
        }
    }
}

/** Ruta `settings/overlay`: la misma tarjeta a pantalla completa. */
@Composable
fun OverlaySettingsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OverlaySettingsCard()
        TextButton(onClick = onBack) { Text("Volver") }
    }
}
