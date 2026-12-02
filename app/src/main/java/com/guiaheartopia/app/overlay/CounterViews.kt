package com.guiaheartopia.app.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.data.CounterInfo
import com.guiaheartopia.app.data.CounterType
import com.guiaheartopia.app.ui.theme.GreenDark
import com.guiaheartopia.app.ui.theme.Ink

/** Contador de clicks: cuadrado negro semi-transparente, número grande, tap = +1. */
@Composable
fun ClickCounterView(
    counter: CounterInfo,
    onValueChange: (Long) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = { onValueChange(counter.value + 1) }),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = counter.value.toString(),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = Color.White,
            )
            Text(
                text = counter.label.ifEmpty { "Clics" },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = Color.White.copy(alpha = 0.8f),
            )
        }
    }
}

/** Contador de tiempo: cuadrado negro, play/pause, reset, ±1s, cuenta arriba/abajo. */
@Composable
fun TimerCounterView(
    counter: CounterInfo,
    onTick: () -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onToggleDirection: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showControlsState = remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(96.dp)
            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = { showControlsState.value = !showControlsState.value }),
    ) {
        val showControls = showControlsState.value
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = formatMs(counter.value),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = Color.White,
            )

            if (showControls) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(84.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onToggle,
                            contentDescription = if (counter.timerRunning) "Pausar" else "Reproducir",
                        ) {
                            Text(
                                text = if (counter.timerRunning) "⏸" else "▶",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        IconButton(
                            onClick = onReset,
                            contentDescription = "Reset",
                        ) {
                            Text(text = "↺", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(
                            onClick = onToggleDirection,
                            contentDescription = if (counter.timerCountDown) "Cuenta arriba" else "Cuenta atrás",
                        ) {
                            Text(
                                text = if (counter.timerCountDown) "↑" else "↓",
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}

@Composable
private fun IconButton(onClick: () -> Unit, contentDescription: String, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        content()
    }
}
