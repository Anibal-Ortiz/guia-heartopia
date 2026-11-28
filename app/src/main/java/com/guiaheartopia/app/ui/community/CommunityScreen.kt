package com.guiaheartopia.app.ui.community

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.data.SkyCatalog
import com.guiaheartopia.app.domain.Countries
import com.guiaheartopia.app.domain.DexSchedule
import com.guiaheartopia.app.domain.ResourceCalendar
import com.guiaheartopia.app.domain.SkyKind
import com.guiaheartopia.app.domain.SkyWeatherGameDay
import com.guiaheartopia.app.domain.climateDisplay
import com.guiaheartopia.app.ui.components.PickerField
import com.guiaheartopia.app.ui.contentRevision
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

/** Sección Comunidad: genera infografía PNG propia para WhatsApp/redes, sin assets del juego. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    countryId: String,
    zoneId: String,
    regionKey: String = "",
    onRegion: (String, String, String) -> Unit,
    onBack: () -> Unit = {},
    savedCommunityName: String? = null,
    onSaveCommunityName: (String) -> Unit = {},
    monthlySpecialDays: Map<Int, String>? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    val revision = contentRevision()

    val country = Countries.byId(countryId)
    val chosenZone = Countries.zone(country.id, zoneId, regionKey)
    val safeZone = chosenZone.zoneId
    val zone: ZoneId = DexSchedule.zoneOf(safeZone)

    val sky = remember(revision, safeZone) { SkyCatalog.load(context, safeZone) }

    var selectedModeName by rememberSaveable { mutableStateOf(CommunityCardMode.DAILY.name) }
    val selectedMode = CommunityCardMode.valueOf(selectedModeName)

    var communityName by rememberSaveable(savedCommunityName) {
        mutableStateOf((savedCommunityName ?: CommunityNameStore.load(context)).take(CommunityNameStore.MAX_NAME_LENGTH))
    }

    var monthToken by rememberSaveable { mutableStateOf(YearMonth.now(zone).toString()) }
    var selectedToken by rememberSaveable { mutableStateOf<String?>(null) }

    val today = LocalDate.now(zone)
    val selected = selectedToken?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: today
    val month = runCatching { YearMonth.parse(monthToken) }.getOrElse { YearMonth.from(selected) }
    val dateText = remember(selected) {
        val formatter = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "ES"))
        selected.format(formatter).replaceFirstChar { it.uppercase() }
    }

    val resource = remember(selected) { ResourceCalendar.on(selected) }
    val selectedWeather = remember(selected, safeZone, sky, zone) {
        weatherThemeFromSky(sky, selected, zone)
    }

    val generatedMonthlySpecialDays = remember(month, safeZone, sky, today) {
        buildMonthlySpecialDays(month, zone, sky)
    }
    val specialDays = monthlySpecialDays ?: generatedMonthlySpecialDays

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Comunidad", fontWeight = FontWeight.Bold) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Genera una imagen PNG propia para tu comunidad. No usa logotipos oficiales ni assets del juego.",
                style = MaterialTheme.typography.bodySmall,
            )

            PickerField(
                label = "País",
                value = country.name,
                options = Countries.all.map { it.id to it.name },
                onPick = { id ->
                    val next = Countries.byId(id).zones.first()
                    onRegion(id, next.zoneId, next.key)
                },
            )
            PickerField(
                label = if (country.zones.size > 1) "Estado o región" else "Zona horaria",
                value = chosenZone.label,
                options = country.zones.map { it.key to it.label },
                onPick = { key ->
                    val next = country.zones.first { it.key == key }
                    onRegion(country.id, next.zoneId, next.key)
                },
            )

            // Selector de plantilla
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                CommunityCardMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = selectedMode == mode,
                        onClick = { selectedModeName = mode.name },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = CommunityCardMode.entries.size),
                    ) {
                        Text(mode.label)
                    }
                }
            }

            // Campo para el nombre de la comunidad. Síncrono en memoria; persiste localmente.
            OutlinedTextField(
                value = communityName,
                onValueChange = { input ->
                    val clean = input.take(CommunityNameStore.MAX_NAME_LENGTH)
                    communityName = clean
                    CommunityNameStore.save(context, clean)
                    onSaveCommunityName(clean)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre de tu comunidad (opcional)") },
                placeholder = { Text("Ej. Adultos Chiquitos") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )

            if (selectedMode == CommunityCardMode.DAILY) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { selectedToken = selected.minusDays(1).toString() }) { Text("Día anterior") }
                    TextButton(onClick = { selectedToken = selected.plusDays(1).toString() }) { Text("Día siguiente") }
                    TextButton(onClick = { selectedToken = today.toString(); monthToken = YearMonth.from(today).toString() }) { Text("Volver a hoy") }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { monthToken = month.minusMonths(1).toString() }) { Text("Mes anterior") }
                    Text(
                        remember(month) { CommunityCalendarGridTitle(month) },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(onClick = { monthToken = month.plusMonths(1).toString() }) { Text("Mes siguiente") }
                }
            }

            // Lienzo capturable en alta nitidez (proporción 4:5 ideal para WhatsApp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 5f)
                    .clip(RoundedCornerShape(28.dp))
                    .drawWithContent {
                        graphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(graphicsLayer)
                    },
            ) {
                when (selectedMode) {
                    CommunityCardMode.DAILY -> DailyReportCard(
                        dateText = dateText,
                        weather = selectedWeather,
                        spots = listOf(resourceLabel(resource.liuliu), resourceLabel(resource.flurita)),
                        communityName = communityName,
                    )
                    CommunityCardMode.MONTHLY -> MonthlyCalendarCard(
                        yearMonth = month,
                        specialDays = specialDays,
                        communityName = communityName,
                        today = today,
                    )
                }
            }

            var isExporting by remember { mutableStateOf(false) }
            Button(
                onClick = {
                    if (!isExporting) {
                        isExporting = true
                        scope.launch {
                            try {
                                val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                shareBitmapAsPng(context, bitmap, communityName)
                            } finally {
                                isExporting = false
                            }
                        }
                    }
                },
                enabled = !isExporting,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = if (isExporting) "Generando imagen..." else "Compartir imagen en comunidad",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }

            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
            // No padding inferior adicional: el banner AdMob vive en bottomBar del Scaffold raíz (AGENTS).
        }
    }
}

enum class CommunityCardMode(val label: String) {
    DAILY("Reporte del Día"),
    MONTHLY("Calendario Mensual"),
}

enum class WeatherTheme(
    val label: String,
    val emoji: String,
    val gradient: List<Color>,
    val accent: Color,
    val backgroundRes: Int?,
) {
    SUNNY(
        label = "Soleado",
        emoji = "☀️",
        gradient = listOf(Color(0xFF6EC6FF), Color(0xFFA8E6CF), Color(0xFFFFF3B0)),
        accent = Color(0xFF2E7D32),
        backgroundRes = R.drawable.despejado,
    ),
    RAINY(
        label = "Lluvia",
        emoji = "🌧️",
        gradient = listOf(Color(0xFF4A6FA5), Color(0xFF7FA6C9), Color(0xFFD6E6F2)),
        accent = Color(0xFF1E4E79),
        backgroundRes = R.drawable.lluvia,
    ),
    RAINBOW(
        label = "Arcoíris",
        emoji = "🌈",
        gradient = listOf(Color(0xFFFF9A9E), Color(0xFFFAD0C4), Color(0xFFA1C4FD)),
        accent = Color(0xFF6A3093),
        backgroundRes = R.drawable.arcoiris,
    ),
    SNOW(
        label = "Nieve",
        emoji = "❄️",
        gradient = listOf(Color(0xFFE7F2FA), Color(0xFFFFFFFF), Color(0xFFD6E6F2)),
        accent = Color(0xFF3F6F8F),
        backgroundRes = R.drawable.nieve,
    ),
    METEOR(
        label = "Meteoritos",
        emoji = "☄️",
        gradient = listOf(Color(0xFF2C3A4A), Color(0xFF1E293B), Color(0xFF0F172A)),
        accent = Color(0xFFFAD0C4),
        backgroundRes = R.drawable.meteoritos,
    ),
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun CommunityNameText(name: String, accent: Color, modifier: Modifier = Modifier) {
    if (name.isBlank()) return
    Text(
        text = name,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 44.dp),
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.headlineMedium.copy(
            brush = Brush.horizontalGradient(
                listOf(accent, Color(0xFFF72585), Color(0xFFFFD166), accent),
            ),
            fontWeight = FontWeight.Black,
        ),
    )
}

@Composable
private fun SpotNumberBox(text: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.62f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = Color(0xFF1F2937),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WeatherInfoPill(dateText: String, weather: WeatherTheme, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.54f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
    ) {
        Text(
            text = "$dateText · ${weather.emoji} ${weather.label}",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color(0xFF1F2937),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DailyReportCard(
    dateText: String,
    weather: WeatherTheme,
    spots: List<String>,
    communityName: String,
) {
    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(weather.gradient))) {
        val backgroundRes = weather.backgroundRes
        if (backgroundRes != null) {
            Image(
                painter = painterResource(id = backgroundRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.12f)))
        }

        WeatherInfoPill(
            dateText = dateText,
            weather = weather,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
        )

        CommunityNameText(
            name = communityName,
            accent = weather.accent,
            modifier = Modifier.align(Alignment.TopCenter).padding(vertical = 8.dp),
        )

        spots.getOrNull(0)?.let { liuliu ->
            SpotNumberBox(
                text = liuliu,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 150.dp, top = 36.dp),
            )
        }
        spots.getOrNull(1)?.let { fluorita ->
            SpotNumberBox(
                text = fluorita,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 72.dp, bottom = 158.dp),
            )
        }
    }
}

@Composable
private fun MonthlyCalendarCard(
    yearMonth: YearMonth,
    specialDays: Map<Int, String>,
    communityName: String,
    today: LocalDate,
) {
    val monthTitle = remember(yearMonth) { CommunityCalendarGridTitle(yearMonth) }
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOffset = yearMonth.atDay(1).dayOfWeek.value - 1
    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
    val accent = Color(0xFF5E35B1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE0C3FC), Color(0xFF8EC5FC), Color(0xFFE0F7FA))))
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(color = Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "CALENDARIO DE CLIMA Y EVENTOS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    letterSpacing = 1.sp,
                )
                Text(text = monthTitle, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F2937))
            }
        }

        CommunityNameText(
            name = communityName,
            accent = accent,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        Surface(color = Color.White.copy(alpha = 0.92f), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("L", "M", "X", "J", "V", "S", "D").forEach { label ->
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = accent,
                        )
                    }
                }
                for (row in 0 until totalCells / 7) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (col in 0 until 7) {
                            val index = row * 7 + col
                            val dayNumber = index - firstDayOffset + 1
                            val inMonth = dayNumber in 1..daysInMonth
                            val date = if (inMonth) yearMonth.atDay(dayNumber) else null
                            val isToday = date == today
                            Surface(
                                modifier = Modifier.weight(1f).aspectRatio(1f),
                                color = when {
                                    !inMonth -> Color.Transparent
                                    isToday -> accent.copy(alpha = 0.18f)
                                    else -> Color.White
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = if (inMonth) BorderStroke(if (isToday) 1.2.dp else 0.5.dp, accent.copy(alpha = if (isToday) 0.8f else 0.18f)) else null,
                            ) {
                                if (inMonth) {
                                    Column(modifier = Modifier.padding(3.dp)) {
                                        Text(
                                            text = dayNumber.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = if (isToday) FontWeight.Black else FontWeight.Medium,
                                            color = Color(0xFF1F2937),
                                        )
                                        specialDays[dayNumber]?.let { icons ->
                                            Text(
                                                text = icons,
                                                fontSize = 8.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Clip,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    }
}

private fun resourceLabel(raw: String?): String = when {
    raw == null -> ResourceCalendar.label(null)
    raw.toIntOrNull() != null -> raw.toInt().coerceIn(1, 12).toString().padStart(2, '0')
    else -> ResourceCalendar.label(raw)
}

private fun CommunityCalendarGridTitle(month: YearMonth): String {
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "ES"))
    return month.atDay(1).format(formatter).replaceFirstChar { it.uppercase() }
}

private fun weatherThemeFromSky(sky: com.guiaheartopia.app.data.SkyTable, date: LocalDate, zone: ZoneId): WeatherTheme {
    val kind = SkyWeatherGameDay.frameClimatesForGameDay(sky, date, zone)
        .firstOrNull()?.kind?.climateDisplay() ?: SkyKind.DESPEJADO
    return when (kind) {
        SkyKind.LLUVIA -> WeatherTheme.RAINY
        SkyKind.ARCOIRIS -> WeatherTheme.RAINBOW
        SkyKind.NIEVE -> WeatherTheme.SNOW
        SkyKind.METEORO -> WeatherTheme.METEOR
        else -> WeatherTheme.SUNNY
    }
}

private fun buildMonthlySpecialDays(
    month: YearMonth,
    zone: ZoneId,
    sky: com.guiaheartopia.app.data.SkyTable,
): Map<Int, String> = buildMap {
    for (day in 1..month.lengthOfMonth()) {
        val date = month.atDay(day)
        val resource = ResourceCalendar.on(date)
        val icons = mutableListOf<String>()
        if (resource.liuliu != null) icons += "🌳"
        if (resource.flurita != null) icons += "💎"
        SkyWeatherGameDay.frameClimatesForGameDay(sky, date, zone)
            .map { it.kind.climateDisplay() }
            .filter { it != SkyKind.SIN_DATOS && it != SkyKind.DESPEJADO }
            .map { it.emoji }
            .distinct()
            .forEach { icons += it }
        if (icons.isNotEmpty()) put(day, icons.distinct().joinToString(""))
    }
}
