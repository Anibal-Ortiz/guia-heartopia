package com.guiaheartopia.app.ui.community

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.data.SkyCatalog
import com.guiaheartopia.app.domain.DexSchedule
import com.guiaheartopia.app.domain.RedeemCode
import com.guiaheartopia.app.domain.RedeemCodes
import com.guiaheartopia.app.domain.ResourceCalendar
import com.guiaheartopia.app.domain.SkyKind
import com.guiaheartopia.app.domain.SkyWeatherGameDay
import com.guiaheartopia.app.domain.climateDisplay
import com.guiaheartopia.app.ui.components.SectionBanner
import com.guiaheartopia.app.ui.contentRevision
import com.guiaheartopia.app.ui.theme.Green
import com.guiaheartopia.app.ui.theme.Honey
import com.guiaheartopia.app.ui.theme.HoneySoft
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.Line
import com.guiaheartopia.app.ui.theme.Orange
import com.guiaheartopia.app.ui.theme.Paper
import com.guiaheartopia.app.ui.theme.PaperSubtle
import com.guiaheartopia.app.ui.weather.ClimateSkyBar
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.launch

/** Sección Comunidad: genera infografía PNG propia para WhatsApp/redes, sin assets del juego. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    zoneId: String,
    onBack: () -> Unit = {},
    savedCommunityName: String? = null,
    onSaveCommunityName: (String) -> Unit = {},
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

    var titleFontChoice by rememberSaveable { mutableStateOf(CommunityFontChoice.NUNTO.name) }
    var titleSizeDelta by rememberSaveable("community_title_size_v2") { mutableIntStateOf(3) }
    var titleOutlineDp by rememberSaveable("community_title_outline_dp_v2") { mutableIntStateOf(4) }
    var titleOutlineChoice by rememberSaveable("community_title_outline_v2") { mutableStateOf(CommunityOutlineChoice.SIMPLE.name) }
    var titleShadowChoice by rememberSaveable { mutableStateOf(CommunityShadowChoice.NONE.name) }
    val titleSettings = CommunityTextSettings(
        font = CommunityFontChoice.valueOf(titleFontChoice),
        sizeDelta = titleSizeDelta,
        outlineDp = titleOutlineDp,
        outline = CommunityOutlineChoice.valueOf(titleOutlineChoice),
        shadow = CommunityShadowChoice.valueOf(titleShadowChoice),
    )

    var spotFontChoice by rememberSaveable { mutableStateOf(CommunityFontChoice.NUNTO.name) }
    var spotSizeDelta by rememberSaveable("community_spot_size_v2") { mutableIntStateOf(-1) }
    var spotOutlineDp by rememberSaveable { mutableIntStateOf(2) }
    var spotOutlineChoice by rememberSaveable { mutableStateOf(CommunityOutlineChoice.SIMPLE.name) }
    var spotShadowChoice by rememberSaveable { mutableStateOf(CommunityShadowChoice.NONE.name) }
    val spotSettings = CommunityTextSettings(
        font = CommunityFontChoice.valueOf(spotFontChoice),
        sizeDelta = spotSizeDelta,
        outlineDp = spotOutlineDp,
        outline = CommunityOutlineChoice.valueOf(spotOutlineChoice),
        shadow = CommunityShadowChoice.valueOf(spotShadowChoice),
    )

    var customPanel by rememberSaveable { mutableStateOf("") }

    val communityBackgrounds = remember {
        listOf(
            R.drawable.calendario_prado,
            R.drawable.calendario_ventana,
            R.drawable.calendario_noche,
            R.drawable.fondo_arcoiris,
            R.drawable.fondo_lectura,
            R.drawable.fondo_balcon,
        )
    }
    var communityBackground by rememberSaveable { mutableIntStateOf(Random.nextInt(communityBackgrounds.size)) }

    var selectedOffset by rememberSaveable { mutableStateOf(0) }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }

    val today = LocalDate.now(zone)
    val selected = if (selectedOffset == 1) today.plusDays(1) else today
    val month = YearMonth.from(today).plusMonths(monthOffset.toLong())
    val dateText = remember(selected) {
        val formatter = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "ES"))
        selected.format(formatter).replaceFirstChar { it.uppercase() }.let(::capitalizeSpanishMonths)
    }

    val resource = remember(selected) { ResourceCalendar.on(selected) }
    val selectedWeather = remember(selected, safeZone, sky, zone) {
        weatherThemeFromSky(sky, selected, zone)
    }

    // Mismos días de evento que el Calendario (punto naranja en la celda).
    val eventsDoc = remember(revision) {
        val raw = com.guiaheartopia.app.data.AndroidContentLibrary(context)
            .effectiveBytes("calendar/eventos.json")
            ?.decodeToString()
        com.guiaheartopia.app.domain.ReminderPlan.parseEvents(raw)
    }
    val eventDays = remember(eventsDoc, zone) {
        com.guiaheartopia.app.domain.ReminderPlan.eventCalendarDays(eventsDoc, zone)
    }

    // Mismos códigos vigentes que la pestaña Códigos, leídos del contenido publicado.
    val codes = remember(revision) {
        val raw = com.guiaheartopia.app.data.AndroidContentLibrary(context)
            .effectiveBytes(RedeemCodes.PATH)
            ?.decodeToString()
        RedeemCodes.parse(raw)
    }
    val activeCodes = remember(codes, today) { RedeemCodes.active(codes, today) }
    val newestThreeCodes = remember(activeCodes) {
        activeCodes
            .sortedByDescending { RedeemCodes.parseDate(it.fechaInicio) ?: LocalDate.MIN }
            .take(3)
    }

    Scaffold(
        topBar = {},
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(modifier = Modifier.graphicsLayer { clip = false }) {
                SectionBanner(
                    image = R.drawable.header_comunidad,
                    title = "Comunidad",
                    subtitle = "Crea y comparte imágenes para tu comunidad",
                    imageOffsetY = 96.dp,
                    imageScale = 2.2f,
                )
            }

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
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = Color(0xFFF4D27A),
                            activeContentColor = Color(0xFF4A3311),
                            inactiveContainerColor = Color(0xFFFFF7DC),
                            inactiveContentColor = Color(0xFF4A3311),
                            activeBorderColor = Color(0xFF9A6E18),
                            inactiveBorderColor = Color(0xFFD9CBB0),
                        ),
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

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = customPanel == "title",
                    onClick = { customPanel = if (customPanel == "title") "" else "title" },
                    label = { Text("Personalizar título") },
                    modifier = Modifier.weight(1f),
                )
                if (selectedMode == CommunityCardMode.DAILY) {
                    FilterChip(
                        selected = customPanel == "spot",
                        onClick = { customPanel = if (customPanel == "spot") "" else "spot" },
                        label = { Text("Personalizar Liuliu/Fluorita") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (customPanel == "title") {
                TextStyleControls(
                    fontChoice = titleFontChoice,
                    onFontChoice = { titleFontChoice = it },
                    sizeDelta = titleSizeDelta,
                    onSizeDelta = { titleSizeDelta = it },
                    outlineDp = titleOutlineDp,
                    onOutlineDp = { titleOutlineDp = it },
                    outlineChoice = titleOutlineChoice,
                    onOutlineChoice = { titleOutlineChoice = it },
                    shadowChoice = titleShadowChoice,
                    onShadowChoice = { titleShadowChoice = it },
                )
            }
            if (customPanel == "spot" && selectedMode == CommunityCardMode.DAILY) {
                TextStyleControls(
                    fontChoice = spotFontChoice,
                    onFontChoice = { spotFontChoice = it },
                    sizeDelta = spotSizeDelta,
                    onSizeDelta = { spotSizeDelta = it },
                    outlineDp = spotOutlineDp,
                    onOutlineDp = { spotOutlineDp = it },
                    outlineChoice = spotOutlineChoice,
                    onOutlineChoice = { spotOutlineChoice = it },
                    shadowChoice = spotShadowChoice,
                    onShadowChoice = { spotShadowChoice = it },
                )
            }

            if (selectedMode == CommunityCardMode.DAILY) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { selectedOffset = 0 }, enabled = selectedOffset != 0) { Text("Hoy") }
                    TextButton(onClick = { selectedOffset = 1 }, enabled = selectedOffset != 1) { Text("Mañana") }
                }
            } else if (selectedMode == CommunityCardMode.MONTHLY) {
                // Mismo selector de mes que la pestaña Calendario.
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { monthOffset -= 1 }) { Text("Mes anterior") }
                    Text(
                        text = month
                            .format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale("es", "ES")))
                            .replaceFirstChar { it.uppercase() },
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(onClick = { monthOffset += 1 }) { Text("Mes siguiente") }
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
                        spots = listOf(
                            "Árbol de liuliu" to resourceLabel(resource.liuliu),
                            "Cristal de fluorita" to resourceLabel(resource.flurita),
                        ),
                        communityName = communityName,
                        titleSettings = titleSettings,
                        spotSettings = spotSettings,
                    )
                    CommunityCardMode.MONTHLY -> MonthlyCalendarCard(
                        yearMonth = month,
                        communityName = communityName,
                        today = today,
                        titleSettings = titleSettings,
                        sky = sky,
                        zone = zone,
                        eventDays = eventDays,
                        backgroundRes = communityBackgrounds[communityBackground],
                    )
                    CommunityCardMode.CODES -> CodesCard(
                        activeCodes = activeCodes,
                        communityName = communityName,
                        titleSettings = titleSettings,
                        backgroundRes = communityBackgrounds[communityBackground],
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
                                if (selectedMode == CommunityCardMode.MONTHLY || selectedMode == CommunityCardMode.CODES) {
                                    // Cada envío usa un fondo distinto elegido al azar.
                                    communityBackground = (communityBackground + 1 + Random.nextInt(communityBackgrounds.lastIndex)) % communityBackgrounds.size
                                    withFrameNanos { }
                                    withFrameNanos { }
                                }
                                val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                shareBitmapAsPng(
                                    context = context,
                                    bitmap = bitmap,
                                    communityName = communityName,
                                    extraText = when (selectedMode) {
                                        CommunityCardMode.DAILY -> buildSpecialWeatherShareText(sky, selected, dateText, zone)
                                        CommunityCardMode.MONTHLY -> buildMonthlyShareText(month, communityName)
                                        CommunityCardMode.CODES -> buildCodesShareText(communityName, activeCodes)
                                    },
                                )
                                if (selectedMode == CommunityCardMode.CODES && newestThreeCodes.isNotEmpty()) {
                                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText(
                                            "Códigos Heartopia",
                                            newestThreeCodes.joinToString("\n") { it.code },
                                        ),
                                    )
                                    Toast.makeText(
                                        context,
                                        "Últimos ${newestThreeCodes.size} códigos copiados",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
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
    DAILY("Diario"),
    MONTHLY("Calendario"),
    CODES("Códigos"),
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

private fun capitalizeSpanishMonths(value: String): String {
    val months = listOf(
        "enero" to "Enero", "febrero" to "Febrero", "marzo" to "Marzo",
        "abril" to "Abril", "mayo" to "Mayo", "junio" to "Junio",
        "julio" to "Julio", "agosto" to "Agosto", "septiembre" to "Septiembre",
        "octubre" to "Octubre", "noviembre" to "Noviembre", "diciembre" to "Diciembre",
    )
    return months.fold(value) { acc, (lower, upper) -> acc.replace(" $lower", " $upper") }
}

private val CouponCream = Color(0xFFFFF7DC)
private val CouponGold = Color(0xFFF4D27A)
private val CouponGoldDeep = Color(0xFFD9A73F)
private val CouponInk = Color(0xFF4A3311)

private fun couponBrush() = Brush.linearGradient(
    listOf(CouponCream, CouponGold, CouponGoldDeep, CouponGold),
)

/** Billete dorado con dientes de sierra, igual que en la pestaña Códigos. */
private val TicketShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val teeth = 8
    val step = h / teeth
    val depth = w * 0.012f
    moveTo(0f, 0f)
    lineTo(w, 0f)
    for (i in 0 until teeth) {
        val y = step * i
        lineTo(w - depth, y + step / 2)
        lineTo(w, y + step)
    }
    lineTo(0f, h)
    for (i in teeth - 1 downTo 0) {
        val y = step * i
        lineTo(depth, y + step / 2)
        lineTo(0f, y)
    }
    close()
}

@Composable
private fun CodesCard(
    activeCodes: List<RedeemCode>,
    communityName: String,
    titleSettings: CommunityTextSettings,
    backgroundRes: Int,
) {
    val context = LocalContext.current
    val accent = Color(0xFF9A6E18)
    val ink = CouponInk
    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(painterResource(backgroundRes), contentScale = ContentScale.Crop)
            // El pie de la imagen ya lleva la marca: no lo tapamos.
            .padding(bottom = 24.dp)
            .background(Color.White.copy(alpha = 0.42f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "CÓDIGOS VIGENTES",
            fontSize = 11.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ink,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
        )
        CommunityNameText(
            name = communityName,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            settings = titleSettings,
            maxLines = 1,
        )
        Text(
            text = "Canjea antes de la fecha de vencimiento",
            fontSize = 8.sp,
            lineHeight = 9.sp,
            color = ink,
        )
        Surface(
            color = Color(0xFFFFF9E8),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, accent),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (activeCodes.isEmpty()) {
                    Text(
                        text = "Sin códigos vigentes por ahora",
                        fontSize = 11.sp,
                        color = ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    activeCodes.take(6).forEach { item ->
                        // Mismo billete dorado que en Códigos; tocarlo copia ese código.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TicketShape)
                                .background(couponBrush())
                                .border(1.dp, accent, TicketShape)
                                .clickable {
                                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                                    clipboard.setPrimaryClip(ClipData.newPlainText("código", item.code))
                                    Toast.makeText(context, "Código copiado", Toast.LENGTH_SHORT).show()
                                },
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = item.code,
                                        modifier = Modifier.weight(1f),
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 11.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(ink)
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                    ) {
                                        Text(text = "VIGENTE", fontSize = 6.5.sp, color = CouponCream)
                                    }
                                }
                                Text(
                                    text = listOfNotNull(
                                        item.recompensa.takeIf { it.isNotBlank() },
                                        item.fechaVencimiento?.let { "Vence $it" },
                                    ).joinToString(" · "),
                                    fontSize = 7.5.sp,
                                    lineHeight = 8.5.sp,
                                    color = ink.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (activeCodes.size > 6) {
                        Text(
                            text = "+${activeCodes.size - 6} más en la app",
                            fontSize = 8.sp,
                            color = ink,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        Text(
            text = "Toca un boleto para copiarlo · al compartir se copian los 3 más recientes",
            fontSize = 7.sp,
            lineHeight = 8.sp,
            color = ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun buildCodesShareText(communityName: String, activeCodes: List<RedeemCode>): String {
    val name = communityName.trim()
    val header = buildString {
        append("🎟️ Códigos vigentes para Heartopia")
        if (name.isNotEmpty()) append(" · Comunidad: $name")
    }
    if (activeCodes.isEmpty()) return "$header\nSin códigos vigentes por ahora."
    return (listOf(header) + activeCodes.map { it.code }).joinToString("\n")
}

/** Mensaje propio del calendario mensual: sin horarios de clima ni texto del reporte diario. */
private fun buildMonthlyShareText(month: YearMonth, communityName: String): String {
    val title = CommunityCalendarGridTitle(month)
    val name = communityName.trim()
    return buildList {
        add("📅 Calendario de clima y eventos · $title")
        if (name.isNotEmpty()) add("Comunidad: $name")
        add("Clima por franjas, días de Liuliu 🌳 y Fluorita 💎, y eventos del mes.")
    }.joinToString("\n")
}

private fun buildSpecialWeatherShareText(
    sky: com.guiaheartopia.app.data.SkyTable,
    date: LocalDate,
    dateText: String,
    originZone: ZoneId,
): String {
    val clock = DateTimeFormatter.ofPattern("HH:mm")
    // Mismo origen que el módulo "Clima de hoy" de Inicio: compactLinesForGameDay
    // omite despejado y une franjas consecutivas del mismo clima.
    val frames = SkyWeatherGameDay.frameClimatesForGameDay(sky, date, originZone)
        .mapNotNull { span ->
            val kind = span.kind.climateDisplay()
            if (kind == SkyKind.DESPEJADO || kind == SkyKind.SIN_DATOS) null else span.copy(kind = kind)
        }
    val special = ArrayList<SkyWeatherGameDay.GameClimateSpan>(frames)
    var index = 0
    while (index < special.size - 1) {
        val current = special[index]
        val next = special[index + 1]
        if (current.kind == next.kind && current.end == next.start) {
            special[index] = current.copy(end = next.end)
            special.removeAt(index + 1)
        } else {
            index++
        }
    }

    val lines = COUNTRY_CLOCKS.map { entry ->
        val zone = runCatching { ZoneId.of(entry.zoneId) }.getOrElse { DexSchedule.zoneOf(entry.zoneId) }
        val ranges = special.map { span ->
            val start = span.start.withZoneSameInstant(zone).toLocalTime().format(clock)
            val end = span.end.withZoneSameInstant(zone).toLocalTime().format(clock)
            "${span.kind.emoji} ${span.kind.label} $start–$end"
        }
        "${entry.flag} ${entry.name}: ${if (ranges.isEmpty()) "Sin climas especiales" else ranges.joinToString(" · ")}"
    }
    return "Horarios de climas especiales · $dateText\n" + lines.joinToString("\n")
}

private enum class CommunityFontChoice(val label: String, val family: FontFamily) {
    NUNTO("Nunito", FontFamily(Font(R.font.nunito, weight = FontWeight.Black))),
    JAKARTA("Jakarta", FontFamily(Font(R.font.plus_jakarta_sans, weight = FontWeight.Black))),
    CAVEAT("Caveat", FontFamily(Font(R.font.caveat, weight = FontWeight.Bold))),
    PIXEL("Pixel", FontFamily(Font(R.font.pixelify_sans, weight = FontWeight.Bold))),
}

private enum class CommunityOutlineChoice(val label: String) {
    NONE("Sin contorno"),
    SIMPLE("Contorno simple"),
    CLOUD("Contorno nube"),
}

private enum class CommunityShadowChoice(val label: String) {
    NONE("Sin sombra"),
    SOFT("Sombra suave"),
    HARD("Sombra dura"),
}

private data class CommunityTextSettings(
    val font: CommunityFontChoice,
    val sizeDelta: Int,
    val outlineDp: Int,
    val outline: CommunityOutlineChoice,
    val shadow: CommunityShadowChoice,
)

@Composable
private fun TextStyleControls(
    fontChoice: String,
    onFontChoice: (String) -> Unit,
    sizeDelta: Int,
    onSizeDelta: (Int) -> Unit,
    outlineDp: Int,
    onOutlineDp: (Int) -> Unit,
    outlineChoice: String,
    onOutlineChoice: (String) -> Unit,
    shadowChoice: String,
    onShadowChoice: (String) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CommunityFontChoice.entries.forEach { choice ->
            FilterChip(
                selected = fontChoice == choice.name,
                onClick = { onFontChoice(choice.name) },
                label = { Text(choice.label) },
                modifier = Modifier.weight(1f),
            )
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CommunityOutlineChoice.entries.forEach { choice ->
            FilterChip(
                selected = outlineChoice == choice.name,
                onClick = { onOutlineChoice(choice.name) },
                label = { Text(choice.label) },
                modifier = Modifier.weight(1f),
            )
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CommunityShadowChoice.entries.forEach { choice ->
            FilterChip(
                selected = shadowChoice == choice.name,
                onClick = { onShadowChoice(choice.name) },
                label = { Text(choice.label) },
                modifier = Modifier.weight(1f),
            )
        }
    }
    Text("Tamaño: $sizeDelta sp", style = MaterialTheme.typography.bodySmall)
    Slider(
        value = sizeDelta.toFloat(), valueRange = -6f..6f, steps = 12,
        onValueChange = { onSizeDelta(it.roundToInt()) },
    )
    Text("Contorno: $outlineDp dp", style = MaterialTheme.typography.bodySmall)
    Slider(
        value = outlineDp.toFloat(), valueRange = 0f..16f, steps = 16,
        onValueChange = { onOutlineDp(it.roundToInt()) },
    )
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun OutlinedTitleText(
    text: String,
    fill: Color,
    outline: Color,
    baseFontSizeSp: Int,
    modifier: Modifier = Modifier,
    maxLines: Int = 2,
    settings: CommunityTextSettings,
) {
    val outlinePx = LocalDensity.current.run { settings.outlineDp.dp.toPx() }
    val widePx = LocalDensity.current.run { (settings.outlineDp + 4).dp.toPx() }
    val thinPx = LocalDensity.current.run { 2.dp.toPx() }
    val shadow = when (settings.shadow) {
        CommunityShadowChoice.NONE -> null
        CommunityShadowChoice.SOFT -> Shadow(color = Color.Black.copy(alpha = 0.35f), offset = Offset(2f, 2f), blurRadius = 8f)
        CommunityShadowChoice.HARD -> Shadow(color = Color.Black.copy(alpha = 0.5f), offset = Offset(3f, 3f), blurRadius = 0f)
    }
    val style = TextStyle(
        fontFamily = settings.font.family,
        fontWeight = FontWeight.Black,
        fontSize = (baseFontSizeSp + settings.sizeDelta).coerceAtLeast(8).sp,
        letterSpacing = 1.sp,
        fontSynthesis = FontSynthesis.All,
        textAlign = TextAlign.Center,
        shadow = shadow,
    )
    Box(modifier = modifier) {
        when (settings.outline) {
            CommunityOutlineChoice.NONE -> Unit
            CommunityOutlineChoice.SIMPLE -> Text(
                text = text,
                style = style.copy(color = outline, drawStyle = Stroke(width = outlinePx, join = StrokeJoin.Round)),
                maxLines = maxLines, overflow = TextOverflow.Ellipsis,
            )
            CommunityOutlineChoice.CLOUD -> {
                Text(
                    text = text,
                    style = style.copy(color = outline, drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)),
                    maxLines = maxLines, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = text,
                    style = style.copy(color = Color.White, drawStyle = Stroke(width = outlinePx.coerceAtLeast(4f), join = StrokeJoin.Round)),
                    maxLines = maxLines, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = text,
                    style = style.copy(color = outline, drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)),
                    maxLines = maxLines, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(text = text, style = style.copy(color = fill), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun CommunityNameText(
    name: String,
    modifier: Modifier = Modifier,
    settings: CommunityTextSettings,
    maxLines: Int = 2,
) {
    if (name.isBlank()) return
    OutlinedTitleText(
        text = name,
        fill = Color(0xFF8EC5FF),
        outline = Color(0xFF5B3A29),
        baseFontSizeSp = 22,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        maxLines = maxLines,
        settings = settings,
    )
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun ResourceCallout(
    name: String,
    place: String,
    modifier: Modifier,
    settings: CommunityTextSettings,
) {
    val outlinePx = LocalDensity.current.run { (settings.outlineDp / 2f).dp.toPx() }
    val shadow = when (settings.shadow) {
        CommunityShadowChoice.NONE -> null
        CommunityShadowChoice.SOFT -> Shadow(color = Color.Black.copy(alpha = 0.25f), offset = Offset(1f, 1f), blurRadius = 4f)
        CommunityShadowChoice.HARD -> Shadow(color = Color.Black.copy(alpha = 0.35f), offset = Offset(2f, 2f), blurRadius = 0f)
    }
    // Misma tipografía para todo el callout: nombre + cápsula de parcela.
    val labelStyle = TextStyle(
        fontFamily = settings.font.family,
        fontWeight = FontWeight.Black,
        fontSize = (13 + settings.sizeDelta).coerceAtLeast(8).sp,
        fontSynthesis = FontSynthesis.All,
        shadow = shadow,
        drawStyle = if (settings.outline == CommunityOutlineChoice.NONE) null else Stroke(width = outlinePx, join = StrokeJoin.Round),
    )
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
                modifier = Modifier.weight(1f, fill = false),
                style = labelStyle,
                color = Color(0xFF5B3A29),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(4.dp))
            Surface(
                color = Color(0xFFF2B233),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF8A5A2B)),
            ) {
                Text(
                    text = place,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = labelStyle,
                    color = Color(0xFF5B3A29),
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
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
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontFamily = CommunityFontChoice.NUNTO.family,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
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
    titleSettings: CommunityTextSettings,
    spotSettings: CommunityTextSettings,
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
            text = "REPORTE DIARIO",
            fill = Color(0xFF9FD8E8),
            outline = Color(0xFF5B3A29),
            baseFontSizeSp = 22,
            maxLines = 1,
            settings = titleSettings,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = maxHeight * 0.035f),
        )
        OutlinedTitleText(
            text = dateText,
            fill = Color(0xFFFFF3C4),
            outline = Color(0xFF5B3A29),
            baseFontSizeSp = 20,
            maxLines = 1,
            settings = titleSettings,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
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
            settings = titleSettings,
        )

        spots.getOrNull(0)?.let { (name, place) ->
            ResourceCallout(
                name = name,
                place = place,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(maxWidth * 0.54f)
                    .offset(x = maxWidth * 0.36f, y = maxHeight * 0.285f),
                settings = spotSettings,
            )
        }
        spots.getOrNull(1)?.let { (name, place) ->
            ResourceCallout(
                name = name,
                place = place,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(maxWidth * 0.54f)
                    .offset(x = maxWidth * 0.46f, y = maxHeight * 0.575f),
                settings = spotSettings,
            )
        }

    }
}

@Composable
private fun MonthlyCalendarCard(
    yearMonth: YearMonth,
    communityName: String,
    today: LocalDate,
    titleSettings: CommunityTextSettings,
    sky: com.guiaheartopia.app.data.SkyTable,
    zone: ZoneId,
    eventDays: Set<LocalDate>,
    backgroundRes: Int,
) {
    val monthTitle = remember(yearMonth) { CommunityCalendarGridTitle(yearMonth) }
    val dayInfo = remember(yearMonth) { buildMonthlySpecialDays(yearMonth) }
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOffset = yearMonth.atDay(1).dayOfWeek.value - 1
    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(painterResource(backgroundRes), contentScale = ContentScale.Crop)
            // La franja inferior de la imagen ya lleva el pie de WikiFan: no la tapamos.
            .padding(bottom = 24.dp)
            .background(Color.White.copy(alpha = 0.55f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "CALENDARIO DE CLIMA Y EVENTOS",
            fontSize = 8.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Ink,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
        )
        Text(
            text = monthTitle,
            fontSize = 19.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Black,
            color = Ink,
            textAlign = TextAlign.Center,
        )

        CommunityNameText(
            name = communityName,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            settings = titleSettings,
            maxLines = 1,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PaperSubtle)
                .padding(vertical = 3.dp),
        ) {
            listOf("L", "M", "X", "J", "V", "S", "D").forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                )
            }
        }

        // Misma rejilla que el Calendario: número, barra de clima, Liuliu y Fluorita.
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            for (row in 0 until totalCells / 7) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    for (col in 0 until 7) {
                        val dayNumber = row * 7 + col - firstDayOffset + 1
                        if (dayNumber !in 1..daysInMonth) {
                            Spacer(Modifier.weight(1f).fillMaxHeight())
                            continue
                        }
                        val date = yearMonth.atDay(dayNumber)
                        val isToday = date == today
                        val hasEvent = date in eventDays
                        val info = dayInfo[dayNumber]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    BorderStroke(
                                        if (isToday) 2.dp else 1.dp,
                                        when {
                                            isToday -> Honey
                                            hasEvent -> Orange
                                            else -> Line
                                        },
                                    ),
                                    RoundedCornerShape(8.dp),
                                )
                                .background(if (isToday) HoneySoft else Paper)
                                .padding(horizontal = 1.dp, vertical = 1.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 9.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = if (isToday) FontWeight.Black else FontWeight.Medium,
                                        color = Ink,
                                        maxLines = 1,
                                    )
                                    if (hasEvent) {
                                        Text(
                                            text = "●",
                                            modifier = Modifier.align(Alignment.TopEnd),
                                            fontSize = 6.sp,
                                            lineHeight = 7.sp,
                                            color = Orange,
                                        )
                                    }
                                }
                                ClimateSkyBar(
                                    sky = sky,
                                    localDate = date,
                                    zone = zone,
                                    modifier = Modifier.fillMaxWidth().height(11.dp),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    info?.liuliu?.let { plot ->
                                        Text(
                                            text = "🌳$plot",
                                            color = Green,
                                            fontSize = 8.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                        )
                                    }
                                    info?.flurita?.let { plot ->
                                        Text(
                                            text = "💎$plot",
                                            color = Orange,
                                            fontSize = 8.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = if (dayInfo.isEmpty()) {
                "Sin datos de Liuliu/Fluorita para este mes"
            } else {
                "🌳 Liuliu · 💎 Fluorita · B bosque · R ruinas"
            },
            fontSize = 7.sp,
            lineHeight = 8.sp,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Barra: ☀️ despejado · 🌧️ lluvia · 🌈 arcoíris · ❄️ nieve · ☄️ meteoritos",
            fontSize = 6.5.sp,
            lineHeight = 7.5.sp,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private data class MonthlyDayInfo(
    val liuliu: String?,
    val flurita: String?,
)

private fun resourceLabel(raw: String?): String = when {
    raw == null -> ResourceCalendar.label(null)
    raw.toIntOrNull() != null -> "(Parcela ${raw.toInt().coerceIn(1, 12).toString().padStart(2, '0')})"
    else -> "(${ResourceCalendar.label(raw)})"
}

private fun shortCalendarPlot(raw: String?): String = when (raw) {
    null -> "·"
    "Bosque" -> "B"
    "Ruinas" -> "R"
    else -> raw
}

private fun CommunityCalendarGridTitle(month: YearMonth): String {
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "ES"))
    return month.atDay(1).format(formatter).replaceFirstChar { it.uppercase() }
}

private fun weatherThemeFromSky(sky: com.guiaheartopia.app.data.SkyTable, date: LocalDate, zone: ZoneId): WeatherTheme {
    val kinds = SkyWeatherGameDay.frameClimatesForGameDay(sky, date, zone)
        .map { it.kind.climateDisplay() }
        .toSet()
    return when {
        SkyKind.ARCOIRIS in kinds -> WeatherTheme.RAINBOW
        SkyKind.METEORO in kinds -> WeatherTheme.METEOR
        SkyKind.NIEVE in kinds -> WeatherTheme.SNOW
        SkyKind.LLUVIA in kinds -> WeatherTheme.RAINY
        else -> WeatherTheme.SUNNY
    }
}

private fun buildMonthlySpecialDays(
    month: YearMonth,
): Map<Int, MonthlyDayInfo> = buildMap {
    for (day in 1..month.lengthOfMonth()) {
        val resource = ResourceCalendar.on(month.atDay(day))
        val liuliu = resource.liuliu?.let(::shortCalendarPlot)
        val flurita = resource.flurita?.let(::shortCalendarPlot)
        if (liuliu != null || flurita != null) {
            put(day, MonthlyDayInfo(liuliu = liuliu, flurita = flurita))
        }
    }
}
