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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.domain.CounterWidget
import com.guiaheartopia.app.domain.OverlayWidget
import com.guiaheartopia.app.domain.TimerMode
import com.guiaheartopia.app.domain.TimerWidget
import com.guiaheartopia.app.ui.theme.GuiaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

/** Fuente manuscrita de la app, igual a la de las capturas. */
private fun overlayCaveat(weight: Int) = Font(
    R.font.caveat,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

private val OverlayHand = FontFamily(
    overlayCaveat(500),
    overlayCaveat(700),
)
private val OverlayJakarta = FontFamily(
    Font(
        R.font.plus_jakarta_sans,
        weight = FontWeight.W500,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
)

/** Colores tomados de las capturas. */
private object OverlayColors {
    val navy = Color(0xFF1E1E2F)
    val navyElevated = Color(0xFF22223A)
    val teal = Color(0xFF6B9E9C)
    val tealBright = Color(0xFF7FB3B0)
    val purple = Color(0xFF7B5FBF)
    val cyan = Color(0xFF5AC8FA)
    val white = Color(0xFFFFFFFF)
    val gray = Color(0xFF9A9AA8)
    val darkText = Color(0xFF161622)
    val handle = Color(0xFF6B9E9C)
}

@Composable
fun OverlayTheme(content: @Composable () -> Unit) {
    GuiaTheme(darkTheme = true, content = content)
}

/** Estilo de título manuscrito. */
@Composable
private fun HandTitle(text: String, fontSize: androidx.compose.ui.unit.TextUnit = 38.sp) {
    Text(
        text = text,
        fontFamily = OverlayHand,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize,
        color = OverlayColors.white,
    )
}

/** Botón grande tipo pastilla, como el de las capturas. */
@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color = OverlayColors.teal,
    contentColor: Color = OverlayColors.darkText,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Text(text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun EdgeHandle(controller: OverlayController) {
    var dragTotal by remember { mutableStateOf(0f) }
    Box(
        modifier = Modifier
            .width(10.dp)
            .height(96.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(OverlayColors.navy.copy(alpha = 0.9f))
            .border(1.dp, OverlayColors.teal.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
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
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(12.dp, 2.dp)
                        .background(OverlayColors.teal)
                        .clip(RoundedCornerShape(1.dp)),
                )
            }
        }
    }
}

/** Panel principal: solo "Ayuda de tiempo". */
@Composable
fun OverlayMenu(controller: OverlayController) {
    Column(
        modifier = Modifier
            .width(360.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(OverlayColors.navy)
            .border(1.dp, OverlayColors.navyElevated, RoundedCornerShape(28.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        HandTitle("Ayuda de tiempo")
        PillButton(
            text = "Ayuda de tiempo",
            onClick = { controller.openHelpTime() },
        )
        TextButton(
            onClick = { controller.closeAll() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Cerrar", fontSize = 22.sp, color = OverlayColors.gray)
        }
    }
}

/** Pantalla "Temporizador flotante": toggle, lista y botón +. */
@Composable
fun HelpTimeScreen(controller: OverlayController) {
    Column(
        modifier = Modifier
            .width(360.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(OverlayColors.navy)
            .border(1.dp, OverlayColors.navyElevated, RoundedCornerShape(28.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                HandTitle("Temporizador flotante", fontSize = 34.sp)
            }
            Switch(
                checked = controller.timerFloatingEnabled,
                onCheckedChange = { controller.setTimerFloating(it) },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = OverlayColors.teal,
                    uncheckedTrackColor = OverlayColors.navyElevated,
                    checkedThumbColor = OverlayColors.darkText,
                    uncheckedThumbColor = OverlayColors.gray,
                ),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val widgetList = controller.widgets.toList()
            if (widgetList.isEmpty()) {
                Text(
                    text = "No hay temporizadores",
                    fontSize = 22.sp,
                    color = OverlayColors.gray,
                    fontFamily = OverlayJakarta,
                )
            } else {
                widgetList.forEach { widget ->
                    WidgetListRow(controller = controller, widget = widget)
                }
            }
        }
        PillButton(
            text = "+",
            onClick = { controller.startAddWidget() },
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(
            onClick = { controller.backToMenu() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Atrás", fontSize = 22.sp, color = OverlayColors.gray)
        }
    }
}

@Composable
private fun WidgetListRow(controller: OverlayController, widget: OverlayWidget) {
    val label = when (widget) {
        is CounterWidget -> "Cuenta"
        is TimerWidget -> "Temporizador"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OverlayColors.navyElevated)
            .clickable { controller.selectWidget(widget.id) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("⏱", fontSize = 24.sp, color = OverlayColors.cyan)
        Text(
            text = label,
            fontSize = 18.sp,
            color = OverlayColors.white,
            fontFamily = OverlayJakarta,
            modifier = Modifier.weight(1f),
        )
        Text("→", fontSize = 20.sp, color = OverlayColors.gray)
    }
}

/** Pantalla agregar/editar: regresiva/progresiva, minutos/segundos, Aplicar/Cancelar. */
@Composable
fun AddEditWidgetScreen(controller: OverlayController) {
    val editingId = controller.editingWidgetId
    val existing = editingId?.let { controller.widgetById(it) } as? TimerWidget
    val isEditing = existing != null

    var mode by remember(editingId) { mutableStateOf(existing?.mode ?: TimerMode.COUNT_DOWN) }
    var minutesText by remember(editingId, existing?.durationMillis) {
        mutableStateOf(((existing?.durationMillis ?: 60_000L) / 60_000L).toString())
    }
    var secondsText by remember(editingId, existing?.durationMillis) {
        mutableStateOf(((existing?.durationMillis ?: 60_000L) % 60_000L / 1_000L).toString())
    }

    Column(
        modifier = Modifier
            .width(420.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(OverlayColors.navy)
            .border(1.dp, OverlayColors.navyElevated, RoundedCornerShape(28.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            text = if (isEditing) "Editar temporizador" else "Agregar temporizador",
            fontSize = 26.sp,
            color = OverlayColors.white,
            fontFamily = OverlayJakarta,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ModeChip(
                selected = mode == TimerMode.COUNT_DOWN,
                label = "Cuenta regresiva",
                onClick = { mode = TimerMode.COUNT_DOWN },
                modifier = Modifier.weight(1f),
            )
            ModeChip(
                selected = mode == TimerMode.COUNT_UP,
                label = "Cuenta progresiva",
                onClick = { mode = TimerMode.COUNT_UP },
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            NumberField(
                label = "Minutos",
                value = minutesText,
                onValueChange = { minutesText = it.filter(Char::isDigit).take(4) },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                label = "Segundos",
                value = secondsText,
                onValueChange = { secondsText = it.filter(Char::isDigit).take(2) },
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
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
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OverlayColors.purple,
                    contentColor = OverlayColors.white,
                ),
            ) {
                Text("Aplicar", fontSize = 20.sp)
            }
            TextButton(
                onClick = { controller.cancelAddWidget() },
                modifier = Modifier.weight(1f),
            ) {
                Text("Cancelar", fontSize = 20.sp, color = OverlayColors.gray)
            }
        }
        if (isEditing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    onClick = { controller.resetTimer(editingId!!); controller.finishAddWidget() },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Reiniciar", color = OverlayColors.gray)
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
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.height(84.dp),
        label = { Text(label, color = OverlayColors.gray, fontFamily = OverlayJakarta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OverlayColors.gray,
            unfocusedBorderColor = OverlayColors.gray,
            focusedTextColor = OverlayColors.white,
            unfocusedTextColor = OverlayColors.white,
            cursorColor = OverlayColors.white,
            focusedLabelColor = OverlayColors.gray,
            unfocusedLabelColor = OverlayColors.gray,
        ),
    )
}

@Composable
private fun ModeChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) OverlayColors.cyan else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            fontSize = 20.sp,
            color = if (selected) OverlayColors.darkText else OverlayColors.gray,
            fontFamily = OverlayJakarta,
        )
    }
}

/** Widget flotante: cuadrado oscuro con ícono de reloj y tiempo grande. */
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
    value: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(110.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(OverlayColors.navy)
            .border(2.dp, OverlayColors.navyElevated, RoundedCornerShape(24.dp))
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("⏱", fontSize = 30.sp, color = OverlayColors.cyan)
            Text(
                text = value,
                fontSize = 26.sp,
                color = OverlayColors.white,
                fontFamily = OverlayJakarta,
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
