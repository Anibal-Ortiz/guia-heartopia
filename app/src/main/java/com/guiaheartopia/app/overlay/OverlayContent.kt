package com.guiaheartopia.app.overlay

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guiaheartopia.app.domain.CounterWidget
import com.guiaheartopia.app.domain.OverlayWidget
import com.guiaheartopia.app.domain.TimerMode
import com.guiaheartopia.app.domain.TimerWidget
import com.guiaheartopia.app.ui.theme.GuiaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@Composable
fun OverlayTheme(content: @Composable () -> Unit) {
    GuiaTheme(darkTheme = isSystemInDarkTheme(), content = content)
}

@Composable
fun EdgeHandle(controller: OverlayController) {
    var dragTotal by remember { mutableStateOf(0f) }
    Box(
        modifier = Modifier
            .width(8.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f))
            .alpha(0.55f)
            .clickable { controller.toggleExpanded() }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onDragEnd = { dragTotal = 0f },
                    onHorizontalDrag = { _, amount ->
                        dragTotal += amount
                        if (dragTotal < -48f) {
                            controller.open()
                            dragTotal = 0f
                        } else if (dragTotal > 48f) {
                            controller.close()
                            dragTotal = 0f
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
        content = {},
    )
}

@Composable
fun OverlayMenu(controller: OverlayController) {
    Column(
        modifier = Modifier
            .width(260.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Opciones",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Button(onClick = { controller.addCounter() }, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar contador")
        }
        Button(onClick = { controller.addTimer() }, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar temporizador")
        }
        TextButton(onClick = { controller.resetAllRuntime() }, modifier = Modifier.fillMaxWidth()) {
            Text("Reiniciar valores")
        }
        TextButton(onClick = { controller.close() }, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar")
        }
        TextButton(onClick = { controller.stopService() }, modifier = Modifier.fillMaxWidth()) {
            Text("Detener overlay")
        }
    }
}

@Composable
fun WidgetContent(controller: OverlayController, id: String) {
    val widget = controller.widgetById(id) ?: return
    OverlayTheme {
        when (widget) {
            is CounterWidget -> TinyCounter(controller, widget)
            is TimerWidget -> TinyTimer(controller, widget)
        }
    }
}

@Composable
private fun TinyCounter(controller: OverlayController, widget: CounterWidget) {
    TinyBox(
        id = widget.id,
        controller = controller,
        text = widget.count.toString(),
        onClick = { controller.incrementCounter(widget.id) },
        onLongClick = { controller.removeWidget(widget.id) },
    )
}

@Composable
private fun TinyTimer(controller: OverlayController, widget: TimerWidget) {
    var tick by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(widget.running, widget.id) {
        while (isActive) {
            delay(250L)
            tick = System.currentTimeMillis()
        }
    }
    val now = tick
    val elapsed = widget.accumulatedMillis +
        if (widget.running) {
            widget.startedAtMillis?.let { (now - it).coerceAtLeast(0L) } ?: 0L
        } else {
            0L
        }
    val displayMillis = when (widget.mode) {
        TimerMode.COUNT_DOWN -> (widget.durationMillis - elapsed).coerceAtLeast(0L)
        TimerMode.COUNT_UP -> elapsed
    }
    LaunchedEffect(displayMillis, widget.running, widget.mode, widget.id) {
        if (widget.mode == TimerMode.COUNT_DOWN && widget.running && displayMillis <= 0L) {
            controller.completeCountdown(widget.id)
        }
    }
    TinyBox(
        id = widget.id,
        controller = controller,
        text = formatMillis(displayMillis),
        onClick = { controller.toggleTimer(widget.id) },
        onLongClick = { controller.openTimerEditor(widget.id) },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TinyBox(
    id: String,
    controller: OverlayController,
    text: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 20.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Transparent)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
                shape = RoundedCornerShape(4.dp),
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .pointerInput(id) {
                detectDragGestures(
                    onDrag = { _, amount ->
                        controller.moveWidget(id, amount.x.roundToInt(), amount.y.roundToInt())
                    },
                    onDragEnd = { controller.persist() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
fun TimerEditor(controller: OverlayController, id: String) {
    val widget = controller.widgetById(id) as? TimerWidget ?: return
    var minutesText by remember(id, widget.durationMillis) {
        mutableStateOf((widget.durationMillis / 60_000L).toString())
    }
    var secondsText by remember(id, widget.durationMillis) {
        mutableStateOf(((widget.durationMillis % 60_000L) / 1_000L).toString())
    }
    var mode by remember(id, widget.mode) { mutableStateOf(widget.mode) }

    OverlayTheme {
        Column(
            modifier = Modifier
                .width(280.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Temporizador", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter(Char::isDigit).take(4) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Min") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = secondsText,
                    onValueChange = { secondsText = it.filter(Char::isDigit).take(2) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Seg") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { mode = TimerMode.COUNT_DOWN }, modifier = Modifier.weight(1f)) {
                    Text("Regresiva")
                }
                Button(onClick = { mode = TimerMode.COUNT_UP }, modifier = Modifier.weight(1f)) {
                    Text("Ascendente")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val minutes = minutesText.toLongOrNull() ?: 0L
                        val seconds = secondsText.toLongOrNull() ?: 0L
                        val duration = ((minutes * 60L) + seconds).coerceAtLeast(1L) * 1_000L
                        controller.applyTimerDuration(id, duration, mode)
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Aplicar") }
                TextButton(onClick = { controller.cancelTimerEditor() }, modifier = Modifier.weight(1f)) {
                    Text("Cancelar")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { controller.resetTimer(id) }, modifier = Modifier.weight(1f)) {
                    Text("Reiniciar")
                }
                TextButton(onClick = { controller.removeWidget(id) }, modifier = Modifier.weight(1f)) {
                    Text("Eliminar")
                }
            }
        }
    }
}

private fun formatMillis(millis: Long): String {
    val totalSeconds = (millis / 1_000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
