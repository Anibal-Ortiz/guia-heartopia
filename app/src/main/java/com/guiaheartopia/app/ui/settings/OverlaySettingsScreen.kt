package com.guiaheartopia.app.ui.settings

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.ui.components.PixelCard
import com.guiaheartopia.app.ui.theme.GreenDark

/**
 * Pantalla de configuración del overlay flotante.
 * Permite activar/desactivar el overlay persistente y solicita el permiso de sistema.
 */
@Composable
fun OverlaySettingsScreen(
    activity: Activity,
    onBack: () -> Unit,
    overlayEnabled: Boolean,
    onOverlayEnabledChange: (Boolean) -> Unit,
) {
    var permissionRequested by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        PixelCard(
            modifier = Modifier.fillMaxWidth(),
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Overlay flotante",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                )
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = overlayEnabled,
                    onCheckedChange = { newValue ->
                        if (newValue && !Settings.canDrawOverlays(activity)) {
                            permissionRequested = true
                        }
                        onOverlayEnabledChange(newValue)
                    },
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = if (overlayEnabled) {
                    "Activo: los contadores flotantes están visibles sobre otras apps."
                } else {
                    "Inactivo: no se muestran contadores flotantes."
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(modifier = Modifier.size(16.dp))

        Text(
            text = "Cómo usar",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = "• Activa el toggle para mostrar una burbuja flotante en el lateral.\n" +
                "• Toca la burbuja para expandir el panel de contadores.\n" +
                "• Agrega contadores de clicks o tiempo y arrástralos por la pantalla.\n" +
                "• Mantén presionado un contador para ocultarlo.\n" +
                "• El overlay permanece activo aunque cierres la app.",
            style = MaterialTheme.typography.bodySmall,
        )

        Spacer(modifier = Modifier.size(16.dp))

        if (!Settings.canDrawOverlays(activity)) {
            TextButton(
                onClick = {
                    permissionRequested = true
                },
            ) {
                Text(
                    text = "Conceder permiso 'Mostrar sobre otras apps'",
                )
            }
        }

        Spacer(modifier = Modifier.size(16.dp))

        TextButton(
            onClick = onBack,
        ) {
            Text(text = "Volver")
        }
    }

    LaunchedEffect(permissionRequested) {
        if (permissionRequested) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                data = android.net.Uri.parse("package:${activity.packageName}")
            }
            activity.startActivity(intent)
        }
    }
}
