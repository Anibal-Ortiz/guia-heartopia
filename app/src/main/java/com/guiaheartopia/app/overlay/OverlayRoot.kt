package com.guiaheartopia.app.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.guiaheartopia.app.ui.theme.Line
import com.guiaheartopia.app.ui.theme.Muted
import com.guiaheartopia.app.ui.theme.Paper

/** Raíz del overlay: contenedor full-screen con contadores sobrepuestos + handle lateral + panel modal. */
@Composable
fun OverlayRoot(
    counters: List<CounterInfo>,
    onCounterValueChanged: (String, Long) -> Unit,
    onCounterRemoved: (String) -> Unit,
    onAddCounter: (CounterType) -> Unit,
    onHandleClick: () -> Unit,
    isPanelExpanded: Boolean,
    onPanelExpandedChange: (Boolean) -> Unit,
    onSavePosition: (String, Float, Float) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopEnd,
    ) {
        // Renderiza cada contador visible (sin posicionamiento absoluto por ahora)
        counters.filter { it.visible }.forEach { counter ->
            when (counter.type) {
                CounterType.CLICK -> ClickCounterView(
                    counter = counter,
                    onValueChange = { onCounterValueChanged(counter.id, it) },
                    onRemove = { onCounterRemoved(counter.id) },
                )
                CounterType.TIMER -> TimerCounterView(
                    counter = counter,
                    onTick = { onCounterValueChanged(counter.id, counter.value + 1000) },
                    onToggle = { },
                    onReset = { onCounterValueChanged(counter.id, 0) },
                    onToggleDirection = { },
                    onRemove = { onCounterRemoved(counter.id) },
                )
            }
        }

        // Handle lateral (siempre visible, arriba a la derecha)
        FloatingHandle(
            onClick = onHandleClick,
            isExpanded = isPanelExpanded,
        )

        // Panel expandido (modal sobrepuesto)
        if (isPanelExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center,
            ) {
                FloatingPanel(
                    counters = counters,
                    onCounterClicked = { id -> },
                    onAddCounter = onAddCounter,
                    onRemoveCounter = onCounterRemoved,
                    onClose = { onPanelExpandedChange(false) },
                )
            }
        }
    }
}

/** Burbuja lateral (handle) del overlay. */
@Composable
private fun FloatingHandle(
    onClick: () -> Unit,
    isExpanded: Boolean,
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(top = 80.dp, end = 20.dp),
    ) {
        Text(
            text = if (isExpanded) "✕" else "●",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

/** Panel expandido con lista de contadores. */
@Composable
private fun FloatingPanel(
    counters: List<CounterInfo>,
    onCounterClicked: (String) -> Unit,
    onAddCounter: (CounterType) -> Unit,
    onRemoveCounter: (String) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .size(240.dp)
            .background(Paper, RoundedCornerShape(12.dp))
            .border(1.dp, Line, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Contadores",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = Ink,
            )
            Text(
                text = "✕",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = Muted,
                modifier = Modifier.clickable(onClick = onClose),
            )
        }

        Spacer(modifier = Modifier.size(12.dp))

        val visibleCounters = counters.filter { it.visible }
        if (visibleCounters.isEmpty()) {
            Text(
                text = "Sin contadores",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp),
            )
        } else {
            visibleCounters.forEach { counter ->
                CounterItem(
                    counter = counter,
                    onClick = { onCounterClicked(counter.id) },
                    onRemove = { onRemoveCounter(counter.id) },
                )
            }
        }

        Spacer(modifier = Modifier.size(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
        ) {
            Text(
                text = "+ Agregar",
                style = MaterialTheme.typography.labelMedium.copy(color = GreenDark, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                modifier = Modifier
                    .padding(vertical = 6.dp, horizontal = 12.dp)
                    .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .clickable(onClick = { /* se maneja desde el padre */ }),
            )
        }
    }
}

/** Item individual de contador dentro del panel. */
@Composable
private fun CounterItem(
    counter: CounterInfo,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = counter.label.ifEmpty { when (counter.type) {
                CounterType.CLICK -> "Clics"
                CounterType.TIMER -> "Tiempo"
            } },
            style = MaterialTheme.typography.bodySmall,
            color = Ink,
        )
        Text(
            text = counter.value.toString(),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
            color = GreenDark,
        )
        Text(
            text = "🗑",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.clickable(onClick = onRemove),
        )
    }
}
