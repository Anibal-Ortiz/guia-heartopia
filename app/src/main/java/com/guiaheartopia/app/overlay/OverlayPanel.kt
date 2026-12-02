package com.guiaheartopia.app.overlay

import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

// ---------------------------------------------------------------------------------------------
// Registro de herramientas del panel: para sumar una opción nueva basta con agregarla aquí.
// ---------------------------------------------------------------------------------------------

/** Una casilla del menú principal del panel. */
data class OverlayTool(
    val id: String,
    val label: String,
    val icon: OverlayIcon,
)

const val TOOL_TIME_HELP = "ayuda_tiempo"

val OverlayTools: List<OverlayTool> = listOf(
    OverlayTool(TOOL_TIME_HELP, "Ayuda de tiempo", OverlayIcon.TIMER),
)

/** Navegación interna de «Ayuda de tiempo» (lista, selector de tipo, editor y modo borrar). */
class TimeHelpState {
    var editingId by mutableStateOf<String?>(null)
    var choosing by mutableStateOf(false)
    var deleteMode by mutableStateOf(false)

    /** Retrocede un nivel; devuelve false si ya estaba en la lista. */
    fun back(): Boolean {
        when {
            editingId != null -> editingId = null
            choosing -> choosing = false
            deleteMode -> deleteMode = false
            else -> return false
        }
        return true
    }
}

/** Navegación del panel flotante: menú principal → herramienta → subpantallas. */
class PanelNav {
    var toolId by mutableStateOf<String?>(null)
    val timeHelp = TimeHelpState()

    fun back(): Boolean {
        if (toolId == TOOL_TIME_HELP && timeHelp.back()) return true
        if (toolId != null) {
            toolId = null
            return true
        }
        return false
    }
}

// ---------------------------------------------------------------------------------------------
// Panel flotante
// ---------------------------------------------------------------------------------------------

@Composable
fun OverlayPanel(
    nav: PanelNav,
    config: OverlayConfig,
    onUpdate: ((OverlayConfig) -> OverlayConfig) -> Unit,
    onClose: () -> Unit,
    onStopOverlay: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OverlayColors.Scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Compacto, como el panel del gestor de juegos: ~63 % del ancho, entre 250 y 320 dp.
            val panelWidth = (maxWidth * 0.63f).coerceIn(250.dp, 320.dp).coerceAtMost(maxWidth - 16.dp)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
                    .width(panelWidth)
                    .heightIn(max = maxHeight * 0.86f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(OverlayColors.Panel)
                    .border(1.dp, OverlayColors.Divider, RoundedCornerShape(22.dp))
                    // Consume los toques para que no cierren el panel.
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                when (nav.toolId) {
                    TOOL_TIME_HELP -> TimeHelpContent(
                        state = nav.timeHelp,
                        config = config,
                        onUpdate = onUpdate,
                        onExit = { nav.toolId = null },
                    )
                    else -> PanelHome(onOpen = { nav.toolId = it }, onClose = onClose, onStopOverlay = onStopOverlay)
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.PanelHome(onOpen: (String) -> Unit, onClose: () -> Unit, onStopOverlay: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "WIKIFAN",
            color = OverlayColors.Coral,
            fontFamily = TechTitleFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.weight(1f))
        IconButtonSmall(OverlayIcon.CLOSE, "Cerrar panel", onClose)
    }
    StatusLine()
    Spacer(Modifier.height(10.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OverlayTools.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { tool -> ToolTile(tool) { onOpen(tool.id) } }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onStopOverlay)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OverlayGlyph(OverlayIcon.POWER, OverlayColors.TextMuted, 16.dp)
        Spacer(Modifier.width(10.dp))
        Text("Apagar overlay", color = OverlayColors.TextMuted, fontSize = 12.sp)
    }
}

/** Hora y batería, como la línea de estado del gestor de juegos. */
@Composable
private fun StatusLine() {
    val context = LocalContext.current
    var line by remember { mutableStateOf(statusText(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            line = statusText(context)
            delay(15_000)
        }
    }
    Text(line, color = OverlayColors.TextMuted, fontFamily = TechFamily, fontSize = 12.sp)
}

private fun statusText(context: Context): String {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    val battery = runCatching {
        (context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }.getOrDefault(-1)
    return if (battery in 0..100) "$time  ·  Batería $battery%" else time
}

@Composable
private fun ToolTile(tool: OverlayTool, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .size(width = 80.dp, height = 74.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(OverlayColors.Tile)
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        OverlayGlyph(tool.icon, OverlayColors.Cyan, 24.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            tool.label,
            color = OverlayColors.Text,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 14.sp,
        )
    }
}

@Composable
private fun IconButtonSmall(icon: OverlayIcon, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        OverlayGlyph(icon, OverlayColors.Text, 20.dp)
    }
}

@Composable
private fun ScreenHeader(title: String, onBack: (() -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        if (onBack != null) {
            IconButtonSmall(OverlayIcon.BACK, "Volver", onBack)
            Spacer(Modifier.width(4.dp))
        }
        Text(title, color = OverlayColors.Text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------------------------------------------
// «Ayuda de tiempo»: lista de temporizadores y contadores + editores. Se usa en el panel
// flotante y también dentro de la app (Ajustes), con el mismo aspecto.
// ---------------------------------------------------------------------------------------------

@Composable
fun TimeHelpContent(
    state: TimeHelpState,
    config: OverlayConfig,
    onUpdate: ((OverlayConfig) -> OverlayConfig) -> Unit,
    onExit: (() -> Unit)?,
    scrollable: Boolean = true,
) {
    val editing = state.editingId?.let { id -> config.items.firstOrNull { it.id == id } }
    // Un botón recién agregado tarda un instante en llegar desde DataStore: mientras, se ve la lista.
    val body: @Composable () -> Unit = {
        when {
            editing?.kind == OverlayKind.TIMER -> TimerEditor(
                item = editing,
                onSave = { updated -> onUpdate { it.updateItem(updated.id) { updated } } },
                onDelete = { onUpdate { it.removeItem(editing.id) } },
                onBack = { state.editingId = null },
            )
            editing?.kind == OverlayKind.CLICK -> ClickEditor(
                item = editing,
                onSave = { updated -> onUpdate { it.updateItem(updated.id) { updated } } },
                onDelete = { onUpdate { it.removeItem(editing.id) } },
                onBack = { state.editingId = null },
            )
            else -> TimeHelpList(state, config, onUpdate, onExit)
        }
    }
    if (scrollable) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) { body() }
    } else {
        Column(Modifier.fillMaxWidth()) { body() }
    }
}

@Composable
private fun TimeHelpList(
    state: TimeHelpState,
    config: OverlayConfig,
    onUpdate: ((OverlayConfig) -> OverlayConfig) -> Unit,
    onExit: (() -> Unit)?,
) {
    ScreenHeader("Ayuda de tiempo", onExit)
    Spacer(Modifier.height(8.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OverlayColors.Card)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Temporizador flotante", color = OverlayColors.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = config.floatingEnabled,
                onCheckedChange = { checked -> onUpdate { it.copy(floatingEnabled = checked) } },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = OverlayColors.Cyan,
                    checkedBorderColor = OverlayColors.Cyan,
                    uncheckedThumbColor = OverlayColors.TextMuted,
                    uncheckedTrackColor = OverlayColors.Tile,
                    uncheckedBorderColor = OverlayColors.TextFaint,
                ),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Cuando se habilita, el temporizador flotante se mostrará durante el juego.",
            color = OverlayColors.TextMuted,
            fontSize = 11.sp,
            lineHeight = 14.sp,
        )
    }
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Temporizadores y contadores", color = OverlayColors.TextMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
        if (state.deleteMode) {
            Text(
                "Listo",
                color = OverlayColors.Cyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { state.deleteMode = false }.padding(6.dp),
            )
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        config.items.forEach { item ->
            ItemSlot(
                item = item,
                deleteMode = state.deleteMode,
                onClick = { if (!state.deleteMode) state.editingId = item.id },
                onLongClick = { state.deleteMode = true },
                onDelete = { onUpdate { it.removeItem(item.id) } },
            )
        }
        if (config.canAdd() && !state.deleteMode) {
            AddSlot(selected = state.choosing) { state.choosing = !state.choosing }
        }
    }
    if (state.choosing) {
        Spacer(Modifier.height(12.dp))
        Text("¿Qué quieres agregar?", color = OverlayColors.Text, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceButton("Temporizador", OverlayIcon.TIMER, Modifier.weight(1f)) {
                val id = UUID.randomUUID().toString()
                onUpdate { it.addItem(OverlayKind.TIMER, id) }
                state.choosing = false
                state.editingId = id
            }
            ChoiceButton("Contador de clics", OverlayIcon.TAP, Modifier.weight(1f)) {
                val id = UUID.randomUUID().toString()
                onUpdate { it.addItem(OverlayKind.CLICK, id) }
                state.choosing = false
                state.editingId = id
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        when {
            state.deleteMode -> "Toca la × de un botón para eliminarlo."
            config.items.isEmpty() -> "Presiona «+» para agregar un temporizador o un contador de clics."
            else -> "Presiona un temporizador para editar sus preferencias. Mantenlo presionado para eliminar."
        },
        color = OverlayColors.TextMuted,
        fontSize = 11.sp,
        lineHeight = 15.sp,
    )
    if (!config.canAdd()) {
        Spacer(Modifier.height(6.dp))
        Text("Máximo $MAX_OVERLAY_ITEMS botones.", color = OverlayColors.TextFaint, fontSize = 12.sp)
    }
    Spacer(Modifier.height(10.dp))
    Text(
        "En pantalla: toca un temporizador para iniciarlo o pausarlo y mantenlo presionado para reiniciarlo. " +
            "Toca un contador para sumar 1 y mantenlo presionado para volver a cero. Arrástralos donde quieras.",
        color = OverlayColors.TextFaint,
        fontSize = 10.sp,
        lineHeight = 13.sp,
    )
}

@Composable
private fun ItemSlot(
    item: OverlayItem,
    deleteMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Box(modifier = Modifier.size(width = 62.dp, height = 70.dp)) {
        Column(
            modifier = Modifier
                .padding(top = 5.dp, end = 5.dp)
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(OverlayColors.Tile)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                when {
                    item.kind == OverlayKind.CLICK -> SlotValue(item.clicks.toString())
                    !item.countDown -> OverlayGlyph(OverlayIcon.UP, OverlayColors.Cyan, 20.dp)
                    item.durationSec < 1000 -> SlotValue(item.durationSec.toString())
                    else -> SlotValue(TimerMath.format(item.durationSec.toLong()))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                item.displayName(),
                color = OverlayColors.TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (deleteMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(OverlayColors.Coral)
                    .clickable(onClick = onDelete)
                    .semantics { contentDescription = "Eliminar ${item.displayName()}" },
                contentAlignment = Alignment.Center,
            ) {
                OverlayGlyph(OverlayIcon.CLOSE, Color.White, 16.dp)
            }
        }
    }
}

@Composable
private fun SlotValue(text: String) {
    Text(
        text,
        color = OverlayColors.Cyan,
        fontFamily = TechTitleFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (text.length <= 3) 17.sp else 12.sp,
        maxLines = 1,
    )
}

@Composable
private fun AddSlot(selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(top = 5.dp, end = 5.dp)
            .size(width = 57.dp, height = 65.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) OverlayColors.TileActive else OverlayColors.Tile)
            .border(1.dp, if (selected) OverlayColors.Coral else OverlayColors.Divider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Agregar" },
        contentAlignment = Alignment.Center,
    ) {
        OverlayGlyph(OverlayIcon.PLUS, if (selected) OverlayColors.Coral else OverlayColors.Text, 24.dp)
    }
}

@Composable
private fun ChoiceButton(label: String, icon: OverlayIcon, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(OverlayColors.Tile)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OverlayGlyph(icon, OverlayColors.Cyan, 18.dp)
        Spacer(Modifier.width(6.dp))
        Text(label, color = OverlayColors.Text, fontSize = 12.sp, maxLines = 2, lineHeight = 16.sp)
    }
}

// ---------------------------------------------------------------------------------------------
// Editores
// ---------------------------------------------------------------------------------------------

@Composable
private fun NameField(name: String, placeholder: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OverlayColors.Card)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) {
            if (name.isEmpty()) Text(placeholder, color = OverlayColors.TextFaint, fontSize = 14.sp)
            BasicTextField(
                value = name,
                onValueChange = { onChange(it.take(MAX_NAME_LENGTH)) },
                singleLine = true,
                textStyle = TextStyle(color = OverlayColors.Text, fontSize = 14.sp),
                cursorBrush = SolidColor(OverlayColors.Cyan),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Nombre" },
            )
        }
        Spacer(Modifier.width(8.dp))
        OverlayGlyph(OverlayIcon.PENCIL, OverlayColors.TextMuted, 16.dp)
    }
}

@Composable
private fun PrimaryButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (enabled) OverlayColors.Coral else OverlayColors.Tile)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (enabled) Color.White else OverlayColors.TextFaint, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DeleteButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(23.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("Eliminar", color = OverlayColors.Coral, fontSize = 13.sp)
    }
}

@Composable
private fun TimerEditor(
    item: OverlayItem,
    onSave: (OverlayItem) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var countDown by remember(item.id) { mutableStateOf(item.countDown) }
    var minutes by remember(item.id) { mutableIntStateOf(item.durationSec / 60) }
    var seconds by remember(item.id) { mutableIntStateOf(item.durationSec % 60) }
    val total = minutes * 60 + seconds
    val valid = !countDown || total > 0
    fun draft() = item.copy(name = name.trim(), countDown = countDown, durationSec = if (valid) total else item.durationSec)

    ScreenHeader("Editar temporizador") { onSave(draft()); onBack() }
    Spacer(Modifier.height(8.dp))
    NameField(name, DEFAULT_TIMER_NAME) { name = it }
    Spacer(Modifier.height(8.dp))
    Segmented(
        options = listOf("Cuenta regresiva", "Cuenta progresiva"),
        selected = if (countDown) 0 else 1,
        onSelect = { countDown = it == 0 },
    )
    Spacer(Modifier.height(8.dp))
    if (countDown) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("minutos", color = OverlayColors.TextMuted, fontSize = 11.sp)
                WheelPicker(value = minutes, count = 60, onValueChange = { minutes = it }, modifier = Modifier.width(80.dp))
            }
            Text(":", color = OverlayColors.Text, fontSize = 22.sp, modifier = Modifier.align(Alignment.CenterVertically).offset(y = 6.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("segundos", color = OverlayColors.TextMuted, fontSize = 11.sp)
                WheelPicker(value = seconds, count = 60, onValueChange = { seconds = it }, modifier = Modifier.width(80.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            if (valid) "Total: $total segundos" else "Elige al menos 1 segundo",
            color = if (valid) OverlayColors.TextMuted else OverlayColors.Coral,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    } else {
        Text(
            "La cuenta progresiva parte en 00:00 y sube hasta que la pauses o la reinicies.",
            color = OverlayColors.TextMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
    }
    Spacer(Modifier.height(10.dp))
    PrimaryButton("Listo", enabled = valid) { onSave(draft()); onBack() }
    Spacer(Modifier.height(4.dp))
    DeleteButton { onDelete(); onBack() }
}

@Composable
private fun ClickEditor(
    item: OverlayItem,
    onSave: (OverlayItem) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    ScreenHeader("Editar contador") { onSave(item.copy(name = name.trim())); onBack() }
    Spacer(Modifier.height(8.dp))
    NameField(name, DEFAULT_CLICK_NAME) { name = it }
    Spacer(Modifier.height(10.dp))
    Text("Clics", color = OverlayColors.TextMuted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    Text(
        item.clicks.toString(),
        color = OverlayColors.Cyan,
        fontFamily = TechTitleFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(8.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            "Poner en cero",
            color = OverlayColors.Text,
            fontSize = 13.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(OverlayColors.Tile)
                .clickable { onSave(item.copy(name = name.trim(), clicks = 0)) }
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
    Spacer(Modifier.height(10.dp))
    PrimaryButton("Listo") { onSave(item.copy(name = name.trim())); onBack() }
    Spacer(Modifier.height(4.dp))
    DeleteButton { onDelete(); onBack() }
}

@Composable
private fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(OverlayColors.Tile)
            .padding(3.dp),
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) OverlayColors.Cyan else Color.Transparent)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (isSelected) OverlayColors.PanelSolid else OverlayColors.TextMuted,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Rueda de selección 00–59 con el valor central resaltado y los vecinos atenuados. */
@Composable
private fun WheelPicker(value: Int, count: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val itemHeight = 36.dp
    val state = rememberLazyListState(initialFirstVisibleItemIndex = value.coerceIn(0, count - 1))
    val fling = rememberSnapFlingBehavior(lazyListState = state, snapPosition = SnapPosition.Center)
    val scope = rememberCoroutineScope()
    val centered by remember {
        derivedStateOf {
            val info = state.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - center) }?.index ?: value
        }
    }
    LaunchedEffect(centered) { if (centered != value) onValueChange(centered) }
    Box(modifier = modifier.height(itemHeight * 3), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(OverlayColors.Tile),
        )
        LazyColumn(
            state = state,
            flingBehavior = fling,
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(count) { index ->
                val distance = abs(index - centered)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable(interactionSource = null, indication = null) {
                            scope.launch { state.animateScrollToItem(index) }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        index.toString().padStart(2, '0'),
                        color = if (distance == 0) OverlayColors.Cyan else OverlayColors.TextMuted,
                        fontFamily = TechTitleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (distance == 0) 22.sp else 15.sp,
                        modifier = Modifier.alpha(if (distance == 0) 1f else 0.45f),
                    )
                }
            }
        }
    }
}
