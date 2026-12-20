package com.guiaheartopia.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guiaheartopia.app.data.AficionesCatalog
import com.guiaheartopia.app.data.AndroidContentLibrary
import com.guiaheartopia.app.data.CreatureCatalog
import com.guiaheartopia.app.domain.ActiveCrop
import com.guiaheartopia.app.domain.CreatureWindowAlarm
import com.guiaheartopia.app.domain.DexSchedule
import com.guiaheartopia.app.domain.EventAlarm
import com.guiaheartopia.app.domain.EventAlarmKind
import com.guiaheartopia.app.domain.EventMode
import com.guiaheartopia.app.domain.EventSeason
import com.guiaheartopia.app.domain.ReminderPlan
import com.guiaheartopia.app.domain.ReminderPrefs
import com.guiaheartopia.app.ui.contentRevision
import com.guiaheartopia.app.ui.theme.Green
import com.guiaheartopia.app.ui.theme.GreenDark
import com.guiaheartopia.app.ui.theme.Honey
import com.guiaheartopia.app.ui.theme.HoneySoft
import com.guiaheartopia.app.ui.theme.HoneyTint
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.LocalAppPalette
import com.guiaheartopia.app.ui.theme.Muted
import com.guiaheartopia.app.ui.theme.Paper
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val AlarmTimeFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.forLanguageTag("es"))

/** Franja fija bajo la cabecera mientras el modo evento está activo, con salida clara. */
@Composable
fun EventModeStrip(
    seasonName: String,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(palette.honeySoft, palette.lilac, palette.purpleTint)))
            .clickable(onClick = onExit)
            .semantics {
                role = Role.Button
                contentDescription = "Modo evento activo: $seasonName. Salir y volver al modo normal"
            }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .heightIn(min = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "✨ Modo evento · $seasonName",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(palette.green)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "← Salir",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

/**
 * Fondo mágico del modo evento: tiñe el papel con lavanda y oro y reparte estrellas
 * de cuatro puntas. Se dibuja detrás del Scaffold transparente para no tapar contenido.
 */
@Composable
fun EventModeBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    val purple = palette.purple
    val honey = palette.honey
    val dark = palette.isDarkTheme
    Canvas(modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    purple.copy(alpha = if (dark) 0.14f else 0.09f),
                    Color.Transparent,
                    honey.copy(alpha = if (dark) 0.08f else 0.11f),
                ),
            ),
        )
        BackdropStars.forEachIndexed { index, (fx, fy, scale) ->
            val color = if (index % 3 == 0) honey else purple
            drawSparkle(
                center = Offset(size.width * fx, size.height * fy),
                radius = size.minDimension * 0.014f * scale,
                color = color.copy(alpha = if (dark) 0.30f else 0.20f),
            )
        }
    }
}

/**
 * Velo de evento sobre las ilustraciones de cabecera: brillo dorado, destellos y un
 * filete lavanda-oro. En tema oscuro las cabeceras del evento ya tienen su propia
 * versión nocturna, así que solo se añade un brillo suave sin oscurecer el dibujo.
 */
@Composable
fun EventBannerOverlay(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    if (!palette.isEvent) return
    val purple = palette.purple
    val honey = palette.honey
    val dark = palette.isDarkTheme
    Canvas(modifier) {
        if (dark) {
            // Las ilustraciones oscuras del evento ya traen su fondo nocturno: se
            // integran con un brillo lavanda tenue y un leve pie oscuro, sin velo
            // que las apague ni rectángulo claro que delate el papel.
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(purple.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.84f, size.height * 0.32f),
                    radius = size.width * 0.46f,
                ),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.72f to Color.Transparent,
                    1f to palette.dark.copy(alpha = 0.30f),
                ),
            )
        } else {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(honey.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.86f, size.height * 0.34f),
                    radius = size.width * 0.52f,
                ),
            )
        }
        BannerStars.forEachIndexed { index, (fx, fy, scale) ->
            val color = if (index % 2 == 0) honey else purple
            drawSparkle(
                center = Offset(size.width * fx, size.height * fy),
                radius = size.width * 0.012f * scale,
                color = color.copy(alpha = if (dark) 0.62f else 0.50f),
            )
        }
        val lineHeight = 2.dp.toPx()
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    purple.copy(alpha = 0f),
                    purple.copy(alpha = 0.75f),
                    honey.copy(alpha = 0.95f),
                    purple.copy(alpha = 0.75f),
                    honey.copy(alpha = 0f),
                ),
            ),
            topLeft = Offset(0f, size.height - lineHeight),
            size = Size(size.width, lineHeight),
        )
    }
}

/** Separador de ramita sustituido por una línea lavanda-oro con estrella en modo evento. */
@Composable
fun EventDivider(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    Canvas(modifier.fillMaxWidth().height(32.dp)) {
        val cy = size.height / 2f
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    palette.purple.copy(alpha = 0.35f),
                    palette.honey.copy(alpha = 0.9f),
                    palette.purple.copy(alpha = 0.35f),
                    Color.Transparent,
                ),
            ),
            topLeft = Offset(0f, cy - 0.75.dp.toPx()),
            size = Size(size.width, 1.5.dp.toPx()),
        )
        val cx = size.width / 2f
        drawSparkle(Offset(cx, cy), 8.dp.toPx(), palette.honey)
        drawSparkle(Offset(cx - 28.dp.toPx(), cy), 4.dp.toPx(), palette.purple.copy(alpha = 0.8f))
        drawSparkle(Offset(cx + 28.dp.toPx(), cy), 4.dp.toPx(), palette.purple.copy(alpha = 0.8f))
    }
}

private val BackdropStars = listOf(
    Triple(0.07f, 0.13f, 1.0f),
    Triple(0.18f, 0.24f, 0.55f),
    Triple(0.91f, 0.10f, 0.8f),
    Triple(0.82f, 0.27f, 0.5f),
    Triple(0.12f, 0.62f, 0.6f),
    Triple(0.93f, 0.55f, 0.9f),
    Triple(0.24f, 0.84f, 0.55f),
    Triple(0.78f, 0.90f, 0.7f),
)

private val BannerStars = listOf(
    Triple(0.72f, 0.20f, 0.9f),
    Triple(0.80f, 0.36f, 1.3f),
    Triple(0.86f, 0.58f, 0.7f),
    Triple(0.87f, 0.79f, 1.0f),
    Triple(0.69f, 0.80f, 0.6f),
    Triple(0.97f, 0.48f, 0.75f),
)

private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    if (radius <= 0f) return
    val inner = radius * 0.24f
    val path = Path()
    for (i in 0 until 8) {
        val angle = (Math.PI * i / 4.0 - Math.PI / 2.0).toFloat()
        val r = if (i % 2 == 0) radius else inner
        val x = center.x + kotlin.math.cos(angle) * r
        val y = center.y + kotlin.math.sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

/** Botón de entrada al modo evento en Inicio. Queda desactivado sin temporada vigente. */
@Composable
fun EventModeEntryButton(
    season: EventSeason?,
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = season != null || active
    val label = when {
        active -> "🎉 Modo evento activo · Salir"
        season != null -> "🎉 Modo evento"
        else -> "Sin temporada vigente"
    }
    PixelButton(
        text = label,
        onClick = onToggle,
        enabled = enabled,
        container = if (active) Green else Honey,
        contentColor = if (active) Color.White else Ink,
        outlined = active,
        modifier = modifier,
    )
}

/** Chip equivalente de entrada al modo evento en Aficiones. */
@Composable
fun EventModeChip(
    season: EventSeason?,
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = season != null || active
    val label = when {
        active -> "✨ Salir del evento"
        season != null -> "🎉 Modo evento"
        else -> "Sin temporada vigente"
    }
    FilterChip(
        selected = active,
        onClick = onToggle,
        enabled = enabled,
        modifier = modifier,
        label = {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = HoneySoft,
            selectedLabelColor = Ink,
        ),
    )
}

/** Resumen de la temporada vigente en Inicio y Calendario, con salida explícita. */
@Composable
fun EventSeasonSummaryCard(
    season: EventSeason,
    modifier: Modifier = Modifier,
    onExit: (() -> Unit)? = null,
) {
    PixelCard(
        modifier = modifier.fillMaxWidth(),
        container = HoneySoft,
        borderColor = HoneyTint,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(HoneyTint),
                contentAlignment = Alignment.Center,
            ) {
                Text("✨", fontSize = 22.sp)
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    "Temporada vigente",
                    style = MaterialTheme.typography.labelMedium,
                    color = Muted,
                )
                Text(
                    season.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Ink,
                )
                season.remaining?.let { remaining ->
                    Text(
                        remaining,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = GreenDark,
                    )
                }
                season.endLabel?.let { end ->
                    Text(
                        "Hasta $end",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
        }
        if (onExit != null) {
            Spacer(Modifier.height(10.dp))
            PixelButton(
                text = "← Volver al modo normal",
                onClick = onExit,
                container = Green,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Accesos filtrados de Inicio a las aficiones con contenido de la temporada vigente. */
@Composable
fun EventModeHomeAccesses(
    creaturesCount: Int,
    siembrasCount: Int,
    floresCount: Int,
    recetasCount: Int,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "Aficiones del evento",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = Ink,
        )
        EventAccessCard(
            emoji = "🦋",
            title = "Naturaleza",
            subtitle = countLabel(creaturesCount, "criatura del evento", "criaturas del evento"),
            onClick = { onOpen("guide") },
        )
        EventAccessCard(
            emoji = "🌱",
            title = "Huerto",
            subtitle = "${countLabel(siembrasCount, "siembra", "siembras")} · " +
                countLabel(floresCount, "flor", "flores"),
            onClick = { onOpen("huerto") },
        )
        EventAccessCard(
            emoji = "🍳",
            title = "Cocina",
            subtitle = countLabel(recetasCount, "receta del evento", "recetas del evento"),
            onClick = { onOpen("cocina") },
        )
    }
}

@Composable
private fun EventAccessCard(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    PixelCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$title: $subtitle" },
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(HoneySoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, fontSize = 21.sp)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Ink,
                )
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            Text("→", style = MaterialTheme.typography.titleMedium, color = GreenDark)
        }
    }
}

private fun countLabel(count: Int, singular: String, plural: String): String =
    if (count == 1) "1 $singular" else "$count $plural"

/** Panel de alarmas del evento: actividades de la temporada y alarmas personales. */
@Composable
fun EventAlarmPanel(
    season: EventSeason,
    zoneId: String,
    prefs: ReminderPrefs,
    activeCrops: List<ActiveCrop> = emptyList(),
    creatureAlarms: List<CreatureWindowAlarm> = emptyList(),
    onOpenReminders: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val revision = contentRevision()
    val nowInstant = rememberMinuteTick()
    val zone = remember(zoneId) { DexSchedule.zoneOf(zoneId) }
    val eventsDoc = remember(revision) {
        val raw = AndroidContentLibrary(context).effectiveBytes("calendar/eventos.json")?.decodeToString()
        ReminderPlan.parseEvents(raw)
    }
    val siembras = remember(revision) { AficionesCatalog.load(context).siembras }
    val creatures = remember(revision) { CreatureCatalog.load(context) }
    val board = remember(
        eventsDoc,
        season,
        prefs,
        zone,
        nowInstant,
        activeCrops,
        siembras,
        creatureAlarms,
        creatures,
    ) {
        EventMode.alarmBoard(
            document = eventsDoc,
            season = season,
            prefs = prefs,
            zone = zone,
            now = ZonedDateTime.ofInstant(nowInstant, zone),
            activeCrops = activeCrops,
            siembras = siembras,
            creatureAlarms = creatureAlarms,
            creatures = creatures,
        )
    }

    val noticeGroups = remember(board.notices) { groupAlarmsByCategory(board.notices) }

    PixelCard(modifier = modifier.fillMaxWidth(), container = Paper) {
        Text(
            "🔔 Alarmas del evento",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = Ink,
        )
        if (!board.noticesEnabled) {
            Text(
                "Los avisos de eventos están apagados.",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink,
            )
            Text(
                "Activa «Avisos de eventos» en Ajustes → Recordatorios.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            PixelButton(
                text = "Abrir Ajustes → Recordatorios",
                onClick = onOpenReminders,
                outlined = true,
                container = Green,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        noticeGroups.forEach { (category, alarms) ->
            Text(
                alarmCategoryLabel(category),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Muted,
            )
            alarms.forEach { alarm -> EventAlarmRow(alarm, zone) }
        }
        if (board.personal.isNotEmpty()) {
            Text(
                "Tus alarmas del evento",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Muted,
            )
            board.personal.forEach { alarm -> EventAlarmRow(alarm, zone) }
        }
        if (board.noticesEnabled && board.notices.isEmpty() && board.personal.isEmpty()) {
            Text(
                "No hay alarmas próximas de este evento.",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink,
            )
            Text(
                "Activa Pesca, Aves, Insectos o Shows en Ajustes → Recordatorios.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
    }
}

private fun normalizedAlarmCategory(raw: String): String = when (raw.trim().lowercase(Locale.ROOT)) {
    "pesca" -> "pesca"
    "aves" -> "aves"
    "insectos", "bichos" -> "insectos"
    "show", "shows" -> "show"
    else -> raw.trim().lowercase(Locale.ROOT).ifBlank { "otras" }
}

private fun groupAlarmsByCategory(notices: List<EventAlarm>): List<Pair<String, List<EventAlarm>>> {
    val order = listOf("pesca", "aves", "insectos", "show")
    val buckets = LinkedHashMap<String, MutableList<EventAlarm>>()
    order.forEach { buckets[it] = ArrayList() }
    notices.forEach { alarm ->
        buckets.getOrPut(normalizedAlarmCategory(alarm.category)) { ArrayList() }.add(alarm)
    }
    return buckets.filterValues { it.isNotEmpty() }.map { it.key to it.value }
}

private fun alarmCategoryLabel(category: String): String = when (category) {
    "pesca" -> "🐟 Pesca"
    "aves" -> "🐦 Aves"
    "insectos" -> "🦋 Bichos"
    "show" -> "🎭 Shows"
    else -> "⏰ Actividades"
}

private fun alarmCategoryIcon(category: String): String = when (normalizedAlarmCategory(category)) {
    "pesca" -> "🐟"
    "aves" -> "🐦"
    "insectos" -> "🦋"
    "show" -> "🎭"
    else -> "⏰"
}

@Composable
private fun EventAlarmRow(alarm: EventAlarm, zone: ZoneId) {
    val icon = when (alarm.kind) {
        EventAlarmKind.EVENT -> alarmCategoryIcon(alarm.category)
        EventAlarmKind.CROP -> "🌱"
        EventAlarmKind.CREATURE -> "🦋"
    }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(icon, fontSize = 16.sp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                alarm.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = Ink,
            )
            Text(alarm.detail, style = MaterialTheme.typography.bodySmall, color = Muted)
            alarm.atMillis?.let { millis ->
                val moment = Instant.ofEpochMilli(millis).atZone(zone).format(AlarmTimeFormat)
                Text(
                    if (alarm.kind == EventAlarmKind.EVENT) "Aviso: $moment" else "A las $moment",
                    style = MaterialTheme.typography.labelSmall,
                    color = GreenDark,
                )
            }
        }
    }
}
