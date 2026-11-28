package com.guiaheartopia.app.ui.community

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.data.SkyCatalog
import com.guiaheartopia.app.domain.DexSchedule
import com.guiaheartopia.app.domain.ResourceCalendar
import com.guiaheartopia.app.domain.SkyKind
import com.guiaheartopia.app.domain.SkyWeatherGameDay
import com.guiaheartopia.app.domain.climateDisplay
import com.guiaheartopia.app.ui.contentRevision
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

/** Sección Comunidad: genera infografía PNG propia para WhatsApp/redes, sin assets del juego. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    zoneId: String,
    onBack: () -> Unit = {},
    savedCommunityName: String? = null,
    onSaveCommunityName: (String) -> Unit = {},
    monthlySpecialDays: Map<Int, String>? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    val revision = contentRevision()

    val safeZone = zoneId
    val zone: ZoneId = DexSchedule.zoneOf(safeZone)

    val sky = remember(revision, safeZone) { SkyCatalog.load(context, safeZone) }

    var selectedModeName by rememberSaveable { mutableStateOf(CommunityCardMode.DAILY.name) }
    val selectedMode = CommunityCardMode.valueOf(selectedModeName)

    var communityName by rememberSaveable(savedCommunityName) {
        mutableStateOf((savedCommunityName ?: CommunityNameStore.load(context)).take(CommunityNameStore.MAX_NAME_LENGTH))
    }

    var selectedOffset by rememberSaveable { mutableStateOf(0) }

    val today = LocalDate.now(zone)
    val selected = if (selectedOffset == 1) today.plusDays(1) else today
    val month = YearMonth.from(selected)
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

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { selectedOffset = 0 }, enabled = selectedOffset != 0) { Text("Hoy") }
                TextButton(onClick = { selectedOffset = 1 }, enabled = selectedOffset != 1) { Text("Mañana") }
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
                        spots = listOf(
                            "Árbol de liuliu" to resourceLabel(resource.liuliu),
                            "Cristal de fluorita" to resourceLabel(resource.flurita),
                        ),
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

private data class CountryClock(val flag: String, val name: String, val zoneId: String)

private data class CountryClockRow(val flag: String, val name: String, val time: String)

private val COUNTRY_CLOCKS = listOf(
    CountryClock("🇲🇽", "México", "America/Mexico_City"),
    CountryClock("🇬🇹", "Guatemala", "America/Guatemala"),
    CountryClock("🇸🇻", "El Salvador", "America/El_Salvador"),
    CountryClock("🇭🇳", "Honduras", "America/Tegucigalpa"),
    CountryClock("🇳🇮", "Nicaragua", "America/Managua"),
    CountryClock("🇨🇷", "Costa Rica", "America/Costa_Rica"),
    CountryClock("🇵🇦", "Panamá", "America/Panama"),
    CountryClock("🇨🇺", "Cuba", "America/Havana"),
    CountryClock("🇩🇴", "R. Dominicana", "America/Santo_Domingo"),
    CountryClock("🇵🇷", "Puerto Rico", "America/Puerto_Rico"),
    CountryClock("🇨🇴", "Colombia", "America/Bogota"),
    CountryClock("🇻🇪", "Venezuela", "America/Caracas"),
    CountryClock("🇪🇨", "Ecuador", "America/Guayaquil"),
    CountryClock("🇵🇪", "Perú", "America/Lima"),
    CountryClock("🇧🇴", "Bolivia", "America/La_Paz"),
    CountryClock("🇵🇾", "Paraguay", "America/Asuncion"),
    CountryClock("🇦🇷", "Argentina", "America/Argentina/Buenos_Aires"),
    CountryClock("🇺🇾", "Uruguay", "America/Montevideo"),
    CountryClock("🇨🇱", "Chile", "America/Santiago"),
    CountryClock("🇧🇷", "Brasil", "America/Sao_Paulo"),
    CountryClock("🇪🇸", "España", "Europe/Madrid"),
)

@Composable
private fun CountryTimeLegend(modifier: Modifier = Modifier) {
    val clockFormat = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val rows = remember(clockFormat) {
        COUNTRY_CLOCKS.map { entry ->
            val zone = runCatching { ZoneId.of(entry.zoneId) }.getOrElse { DexSchedule.zoneOf(entry.zoneId) }
            CountryClockRow(entry.flag, entry.name, LocalTime.now(zone).format(clockFormat))
        }
    }
    val columns = rows.chunked((rows.size + 2) / 3)
    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.42f),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            columns.forEach { column ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    column.forEach { row ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${row.flag} ${row.name}",
                                modifier = Modifier.weight(1f),
                                fontFamily = CommunityFont,
                                fontSize = 6.sp,
                                color = Color(0xFFFFF3C4),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = row.time,
                                fontSize = 6.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFF3C4),
                            )
                        }
                    }
                }
            }
        }
    }
}

private val CommunityFont = FontFamily(Font(R.font.nunito))

@OptIn(ExperimentalTextApi::class)
@Composable
private fun OutlinedTitleText(
    text: String,
    fill: Color,
    outline: Color,
    fontSizeSp: Int,
    modifier: Modifier = Modifier,
    maxLines: Int = 2,
) {
    val style = TextStyle(
        fontFamily = CommunityFont,
        fontWeight = FontWeight.Black,
        fontSize = fontSizeSp.sp,
        textAlign = TextAlign.Center,
    )
    val outlineOffsets = listOf(
        -3.dp to 0.dp, 3.dp to 0.dp, 0.dp to -3.dp, 0.dp to 3.dp,
        -3.dp to -3.dp, 3.dp to -3.dp, -3.dp to 3.dp, 3.dp to 3.dp,
        -2.dp to -3.dp, 2.dp to -3.dp, -2.dp to 3.dp, 2.dp to 3.dp,
        -3.dp to -2.dp, 3.dp to -2.dp, -3.dp to 2.dp, 3.dp to 2.dp,
    )
    Box(modifier = modifier) {
        outlineOffsets.forEach { (dx, dy) ->
            Text(
                text = text,
                style = style.copy(color = outline),
                modifier = Modifier.offset(x = dx, y = dy),
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = text,
            style = style.copy(color = fill),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun CommunityNameText(name: String, modifier: Modifier = Modifier) {
    if (name.isBlank()) return
    OutlinedTitleText(
        text = name,
        fill = Color(0xFFFFF3C4),
        outline = Color(0xFF5B3A29),
        fontSizeSp = 22,
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp),
    )
}

@Composable
private fun ResourceCallout(name: String, place: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = Color(0xFFFFF3C4),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, Color(0xFF8A5A2B)),
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = name,
                fontFamily = CommunityFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = Color(0xFF5B3A29),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                color = Color(0xFFF2B233),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF8A5A2B)),
            ) {
                Text(
                    text = place,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    fontFamily = CommunityFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = Color(0xFF5B3A29),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun WeatherBadge(weather: WeatherTheme, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = Color(0xFFFFF3C4).copy(alpha = 0.94f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, Color(0xFF8A5A2B)),
        shadowElevation = 2.dp,
    ) {
        Text(
            text = "${weather.label} ${weather.emoji}",
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            fontFamily = CommunityFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = Color(0xFF5B3A29),
        )
    }
}

@Composable
private fun DailyReportCard(
    dateText: String,
    weather: WeatherTheme,
    spots: List<Pair<String, String>>,
    communityName: String,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(weather.gradient))) {
        val backgroundRes = weather.backgroundRes
        if (backgroundRes != null) {
            Image(
                painter = painterResource(id = backgroundRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.10f)))
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val brown = Color(0xFF5B3A29)
            val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
            val dashed = Stroke(width = 3.dp.toPx(), pathEffect = dash)
            val solidWidth = 3.dp.toPx()

            val liuliuEnd = androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height * 0.50f)
            val liuliuPath = Path().apply {
                moveTo(size.width * 0.56f, size.height * 0.36f)
                quadraticBezierTo(size.width * 0.50f, size.height * 0.43f, liuliuEnd.x, liuliuEnd.y)
            }
            drawPath(liuliuPath, brown, style = dashed)
            drawLine(brown, liuliuEnd, liuliuEnd.copy(x = liuliuEnd.x - 14f, y = liuliuEnd.y - 8f), strokeWidth = solidWidth)
            drawLine(brown, liuliuEnd, liuliuEnd.copy(x = liuliuEnd.x - 6f, y = liuliuEnd.y - 16f), strokeWidth = solidWidth)

            val fluoritaEnd = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.78f)
            val fluoritaPath = Path().apply {
                moveTo(size.width * 0.60f, size.height * 0.66f)
                quadraticBezierTo(size.width * 0.72f, size.height * 0.70f, fluoritaEnd.x, fluoritaEnd.y)
            }
            drawPath(fluoritaPath, brown, style = dashed)
            drawLine(brown, fluoritaEnd, fluoritaEnd.copy(x = fluoritaEnd.x + 12f, y = fluoritaEnd.y - 12f), strokeWidth = solidWidth)
            drawLine(brown, fluoritaEnd, fluoritaEnd.copy(x = fluoritaEnd.x + 2f, y = fluoritaEnd.y - 18f), strokeWidth = solidWidth)
        }

        // Posiciones calculadas como fracción de la tarjeta, copiadas de la referencia.
        OutlinedTitleText(
            text = "REPORTE DIARIO · HEARTOPIA",
            fill = Color(0xFFFFF3C4),
            outline = Color(0xFF5B3A29),
            fontSizeSp = 18,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 56.dp)
                .offset(y = maxHeight * 0.035f),
        )
        OutlinedTitleText(
            text = dateText,
            fill = Color(0xFFFFF3C4),
            outline = Color(0xFF5B3A29),
            fontSizeSp = 23,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 48.dp)
                .offset(y = maxHeight * 0.095f),
        )
        WeatherBadge(
            weather = weather,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = -maxWidth * 0.015f, y = maxHeight * 0.015f),
        )
        CommunityNameText(
            name = communityName,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .offset(y = maxHeight * 0.205f),
        )

        spots.getOrNull(0)?.let { (name, place) ->
            ResourceCallout(
                name = name,
                place = place,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(maxWidth * 0.42f)
                    .offset(x = maxWidth * 0.40f, y = maxHeight * 0.285f),
            )
        }
        spots.getOrNull(1)?.let { (name, place) ->
            ResourceCallout(
                name = name,
                place = place,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(maxWidth * 0.42f)
                    .offset(x = maxWidth * 0.52f, y = maxHeight * 0.59f),
            )
        }

        CountryTimeLegend(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 26.dp),
        )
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
    raw.toIntOrNull() != null -> "(Parcela ${raw.toInt().coerceIn(1, 12).toString().padStart(2, '0')})"
    else -> "(${ResourceCalendar.label(raw)})"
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
