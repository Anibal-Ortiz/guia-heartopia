package com.guiaheartopia.app.overlay

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@Composable
fun OverlayTheme(content: @Composable () -> Unit) {
    GuiaTheme(darkTheme = true, content = content)
}

/** Colores oscuros de la configuración del overlay, inspirados en las capturas. */
object OverlayColors {
    val surfaceDark = Color(0xFF0E0E1A)
    val cardDark = Color(0xFF1A1A2E)
    val cardElevated = Color(0xFF24243A)
    val borderDark = Color(0xFF2A2A40)
    val accentCyan = Color(0xFF00D4FF)
    val accentCyanDim = Color(0xFF00D4FF).copy(alpha = 0.15f)
    val textWhite = Color(0xFFFFFFFF)
    val textMuted = Color(0xFFA0A0B0)
    val iconGray = Color(0xFF6E6E80)
    val handleVisible = Color(0xFF00D4FF).copy(alpha = 0.35f)
}

@Composable
fun EdgeHandle(controller: OverlayController) {
    var dragTotal by remember { mutableStateOf(0f) }
    Box(
        modifier = Modifier
            .width(10.dp)
            .height(96.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(OverlayColors.cardDark.copy(alpha = 0.85f))
            .border(1.dp, OverlayColors.borderDark.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .alpha(0.90f)
            .clickable { controller.showHelpTime() }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onDragEnd = { dragTotal = 0f },
                    onHorizontalDrag = { _, amount ->
                        dragTotal += amount
                        if (dragTotal < -48f) {
                            controller.showHelpTime()
                            dragTotal = 0f
                        } else if (dragTotal > 48f) {
                            controller.closeAll()
                            dragTotal = 0f
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.size(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(12.dp, 2.dp)
                        .background(OverlayColors.accentCyan.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(1.dp)),
                )
            }
        }
    }
}

/** Panel de opciones: solo muestra "Ayuda de tiempo". */
@Composable
fun OverlayMenu(controller: OverlayController) {
    Column(
        modifier = Modifier
            .width(280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(OverlayColors.cardElevated)
            .border(1.dp, OverlayColors.borderDark, RoundedCornerShape(16.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Ayuda de tiempo",
            style = MaterialTheme.typography.titleMedium,
            color = OverlayColors.textWhite,
        )
        Button(
            onClick = { controller.openHelpTime() },
            modifier = Modifier.fillMaxWidth(),
            colors = Button.defaultButtonColors(
                containerColor = OverlayColors.accentCyan,
                contentColor = OverlayColors.surfaceDark,
            ),
        ) {
            Text("Ayuda de tiempo")
        }
        TextButton(
            onClick = { controller.closeAll() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Cerrar", color = OverlayColors.textMuted)
        }
    }
}

/** Pantalla "Ayuda de tiempo": toggle, lista de widgets y botón +. */
@Composable
fun HelpTimeScreen(controller: OverlayController) {
    Column(
        modifier = Modifier
            .width(320.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(OverlayColors.cardElevated)
            .border(1.dp, OverlayColors.borderDark, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spaceBetween,
        ) {
            Text(
                text = "Temporizador flotante",
                style = MaterialTheme.typography.titleMedium,
                color = OverlayColors.textWhite,
            )
            Switch(
                checked = controller.timerFloatingEnabled,
                onCheckedChange = { controller.setTimerFloating(it) },
                colors = Switch.defaultColors(
                    checkedColor = OverlayColors.accentCyan,
                    thumbColor = OverlayColors.textWhite,
                    trackColor = OverlayColors.borderDark,
                    checkedTrackColor = OverlayColors.accentCyan.copy(alpha = 0.3f),
                ),
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val widgetList = controller.widgets.filterIsInstance<CounterWidget>()
            if (widgetList.isEmpty()) {
                Text(
                    text = "No hay temporizadores",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OverlayColors.textMuted,
                )
            } else {
                widgetList.forEach { widget ->
                    WidgetListRow(
                        controller = controller,
                        widget = widget,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Button(
                onClick = { controller.startAddWidget() },
                modifier = Modifier.fillMaxWidth(),
                colors = Button.defaultButtonColors(
                    containerColor = OverlayColors.accentCyan,
                    contentColor = OverlayColors.surfaceDark,
                ),
            ) {
                Text("+")
            }
        }
        TextButton(
            onClick = { controller.backToMenu() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Atrás", color = OverlayColors.textMuted)
        }
    }
}

@Composable
private fun WidgetListRow(controller: OverlayController, widget: CounterWidget) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { controller.selectWidget(widget.id) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(OverlayColors.cardDark)
                .border(1.dp, OverlayColors.borderDark, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("⏱", fontSize = 24.sp, color = OverlayColors.accentCyan)
        }
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        ) {
            Text(
                text = "Cuenta",
                style = MaterialTheme.typography.bodyMedium,
                color = OverlayColors.textWhite,
            )
            Text(
                text = "${widget.count}",
                style = MaterialTheme.typography.labelMedium,
                color = OverlayColors.textMuted,
            )
        }
        Text(
            text = "\u2192",
            style = MaterialTheme.typography.bodyMedium,
            color = OverlayColors.iconGray,
        )
    }
}

/** Menú de agregar/editar: Cuenta regresiva, Cuenta progresiva, minutos/segundos. */
@Composable
fun AddEditWidgetScreen(controller: OverlayController) {
    val editingId = controller.editingWidgetId
    val existing = editingId?.let { controller.widgetById(it) } as? TimerWidget
    val isEditing = existing != null

    var mode by remember(editingId) { mutableStateOf(existing?.mode ?: TimerMode.COUNT_DOWN) }
    var minutesText by remember(editingId, existing?.durationMillis) {
        mutableStateOf((existing?.durationMillis ?: 60_000L / 60_000L).toString())
    }
    var secondsText by remember(editingId, existing?.durationMillis) {
        mutableStateOf(((existing?.durationMillis ?: 0L) % 60_000L / 1_000L).toString())
    }

    Column(
        modifier = Modifier
            .width(300.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(OverlayColors.cardElevated)
            .border(1.dp, OverlayColors.borderDark, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = if (isEditing) "Editar temporizador" else "Agregar temporizador",
            style = MaterialTheme.typography.titleMedium,
            color = OverlayColors.textWhite,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectionChip(
                selected = mode == TimerMode.COUNT_DOWN,
                label = "Cuenta regresiva",
                onClick = { mode = TimerMode.COUNT_DOWN },
            )
            SelectionChip(
                selected = mode == TimerMode.COUNT_UP,
                label = "Cuenta progresiva",
                onClick = { mode = TimerMode.COUNT_UP },
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = minutesText,
                onValueChange = { minutesText = it.filter(Char::isDigit).take(4) },
                modifier = Modifier.weight(1f),
                label = { Text("Minutos", color = OverlayColors.textMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = OverlayColors.accentCyan,
                    unfocusedBorderColor = OverlayColors.borderDark,
                    focusedLabelColor = OverlayColors.accentCyan,
                    unfocusedLabelColor = OverlayColors.textMuted,
                    cursorColor = OverlayColors.accentCyan,
                    textColor = OverlayColors.textWhite,
                ),
            )
            OutlinedTextField(
                value = secondsText,
                onValueChange = { secondsText = it.filter(Char::isDigit).take(2) },
                modifier = Modifier.weight(1f),
                label = { Text("Segundos", color = OverlayColors.textMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = OverlayColors.accentCyan,
                    unfocusedBorderColor = OverlayColors.borderDark,
                    focusedLabelColor = OverlayColors.accentCyan,
                    unfocusedLabelColor = OverlayColors.textMuted,
                    cursorColor = OverlayColors.accentCyan,
                    textColor = OverlayColors.textWhite,
                ),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    val minutes = minutesText.toLongOrNull() ?: 0L
                    val seconds = secondsText.toLongOrNull() ?: 0L
                    val duration = ((minutes * 60L) + seconds).coerceAtLeast(1L) * 1_000L
                    if (isEditing) {
                        controller.applyTimerDuration(editingId!!, duration, mode)
                    } else {
                        controller.addTimer(duration, mode)
                    }
                    controller.finishAddWidget()
                },
                modifier = Modifier.weight(1f),
                colors = Button.defaultButtonColors(
                    containerColor = OverlayColors.accentCyan,
                    contentColor = OverlayColors.surfaceDark,
                ),
            ) {
                Text("Aplicar")
            }
            TextButton(
                onClick = { controller.cancelAddWidget() },
                modifier = Modifier.weight(1f),
            ) {
                Text("Cancelar", color = OverlayColors.textMuted)
            }
        }
        if (isEditing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    onClick = { controller.resetTimer(editingId!!); controller.finishAddWidget() },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Reiniciar", color = OverlayColors.textMuted)
                }
                TextButton(
                    onClick = { controller.removeWidget(editingId!!); controller.finishAddWidget() },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Eliminar", color = Color(0xFFFF6B6B))
                }
            }
        }
    }
}

@Composable
private fun SelectionChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .size(56.dp, 32.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (selected) OverlayColors.accentCyan else OverlayColors.cardDark)
                .border(
                    1.dp,
                    if (selected) OverlayColors.accentCyan else OverlayColors.borderDark,
                    RoundedCornerShape(16.dp),
                ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) OverlayColors.surfaceDark else OverlayColors.textMuted,
        )
    }
}

/** Widget flotante: cuadrado oscuro, más visible, con ícono y texto "Cuenta". */
@Composable
fun WidgetContent(controller: OverlayController, id: String) {
    val widget = controller.widgetById(id) ?: return
    OverlayTheme {
        when (widget) {
            is CounterWidget -> FloatingCounter(controller, widget)
            is TimerWidget -> FloatingTimer(controller, widget)
        }
    }
}

@Composable
private fun FloatingCounter(controller: OverlayController, widget: CounterWidget) {
    FloatingBox(
        id = widget.id,
        controller = controller,
        label = "Cuenta",
        value = widget.count.toString(),
        onClick = { controller.incrementCounter(widget.id) },
        onLongClick = { controller.removeWidget(widget.id) },
    )
}

@Composable
private fun FloatingTimer(controller: OverlayController, widget: TimerWidget) {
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
    FloatingBox(
        id = widget.id,
        controller = controller,
        label = "Cuenta",
        value = formatMillis(displayMillis),
        onClick = { controller.toggleTimer(widget.id) },
        onLongClick = { controller.selectWidget(widget.id) },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FloatingBox(
    id: String,
    controller: OverlayController,
    label: String,
    value: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(92.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(OverlayColors.cardDark)
            .border(2.dp, OverlayColors.borderDark, RoundedCornerShape(20.dp))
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
        Column(
            modifier = Modifier.size(72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("⏱", fontSize = 20.sp, color = OverlayColors.accentCyan)
            }
            Text(
                text = value,
                fontSize = 14.sp,
                color = OverlayColors.textWhite,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = OverlayColors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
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
