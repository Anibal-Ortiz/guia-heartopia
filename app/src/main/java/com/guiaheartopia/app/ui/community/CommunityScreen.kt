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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.ui.graphics.painter.Painter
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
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
import com.guiaheartopia.app.ui.components.headerForTheme
import com.guiaheartopia.app.ui.components.rememberPremiumFlash
import com.guiaheartopia.app.data.AndroidContentStore
import com.guiaheartopia.app.ui.contentRevision
import coil3.compose.rememberAsyncImagePainter
import com.guiaheartopia.app.ui.tutorial.LocalTutorialRegistry
import com.guiaheartopia.app.ui.tutorial.TutorialAnchor
import com.guiaheartopia.app.ui.tutorial.tutorialTarget
import com.guiaheartopia.app.ui.theme.Green
import com.guiaheartopia.app.ui.theme.Honey
import com.guiaheartopia.app.ui.theme.HoneySoft
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.Line
import com.guiaheartopia.app.ui.theme.LocalAppPalette
import com.guiaheartopia.app.ui.theme.Orange
import com.guiaheartopia.app.ui.theme.Paper
import com.guiaheartopia.app.ui.theme.PaperSubtle
import com.guiaheartopia.app.ui.weather.ClimateSkyBar
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Sección Comunidad: genera infografía PNG propia para WhatsApp/redes, sin assets del juego. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    zoneId: String,
    onBack: () -> Unit = {},
    savedCommunityName: String? = null,
    onSaveCommunityName: (String) -> Unit = {},
    shareUnlocked: Boolean = false,
    shareHighlight: Boolean = false,
    onPremiumHint: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    val revision = contentRevision()
    val pageScroll = rememberScrollState()

    // Cabecera leída del repositorio compartido (overlay local) vía Coil; si no existe,
    // se cae al drawable local.
    val communityPalette = LocalAppPalette.current
    val headerPath = CommunityImagePaths.headerFor(communityPalette.isDarkTheme)
    // En modo evento manda la cabecera temática local, no la del repositorio compartido.
    val headerPainter: Painter? = if (!communityPalette.isEvent && CommunityImagePaths.exists(context, headerPath)) {
        rememberAsyncImagePainter(model = AndroidContentStore.overlayFile(context, headerPath))
    } else {
        null
    }
    // El tutorial recorre la pantalla: arriba para elegir plantilla y abajo para
    // enseñar el botón de compartir sin que quede fuera de la vista.
    val tutorialRegistry = LocalTutorialRegistry.current
    LaunchedEffect(tutorialRegistry?.requested) {
        when (tutorialRegistry?.requested) {
            TutorialAnchor.CommunityShare -> {
                val max = snapshotFlow { pageScroll.maxValue }.first { it > 0 }
                pageScroll.animateScrollTo(max)
            }
            TutorialAnchor.CommunityModes -> pageScroll.animateScrollTo(0)
            else -> Unit
        }
    }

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
        font = choiceOrNull(titleFontChoice, CommunityFontChoice.entries.toTypedArray()) ?: CommunityFontChoice.NUNTO,
        sizeDelta = titleSizeDelta,
        outlineDp = titleOutlineDp,
        outline = choiceOrNull(titleOutlineChoice, CommunityOutlineChoice.entries.toTypedArray()) ?: CommunityOutlineChoice.SIMPLE,
        shadow = choiceOrNull(titleShadowChoice, CommunityShadowChoice.entries.toTypedArray()) ?: CommunityShadowChoice.NONE,
    )

    var spotFontChoice by rememberSaveable { mutableStateOf(CommunityFontChoice.NUNTO.name) }
    var spotSizeDelta by rememberSaveable("community_spot_size_v2") { mutableIntStateOf(-1) }
    var spotOutlineDp by rememberSaveable { mutableIntStateOf(2) }
    var spotOutlineChoice by rememberSaveable { mutableStateOf(CommunityOutlineChoice.SIMPLE.name) }
    var spotShadowChoice by rememberSaveable { mutableStateOf(CommunityShadowChoice.NONE.name) }
    val spotSettings = CommunityTextSettings(
        font = choiceOrNull(spotFontChoice, CommunityFontChoice.entries.toTypedArray()) ?: CommunityFontChoice.NUNTO,
        sizeDelta = spotSizeDelta,
        outlineDp = spotOutlineDp,
        outline = choiceOrNull(spotOutlineChoice, CommunityOutlineChoice.entries.toTypedArray()) ?: CommunityOutlineChoice.SIMPLE,
        shadow = choiceOrNull(spotShadowChoice, CommunityShadowChoice.entries.toTypedArray()) ?: CommunityShadowChoice.NONE,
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

    val communityBackgroundPath = CommunityImagePaths.backgrounds.getOrNull(communityBackground)
    val communityBackgroundPainter: Painter? = if (communityBackgroundPath != null) {
        rememberCommunityBackground(communityBackgroundPath)
    } else {
        null
    }

    var selectedOffset by rememberSaveable { mutableStateOf(0) }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }

    val today = LocalDate.now(zone)
    val selected = if (selectedOffset == 1) today.plusDays(1) else today
    val month = YearMonth.from(today).plusMonths(monthOffset.toLong())
    val dateText = remember(selected) {
        val formatter = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "ES"))
        selected.format(formatter).replaceFirstChar { it.uppercase() }.let(::capitalizeSpanishMonths)
    }

    val resources = remember(revision) {
        com.guiaheartopia.app.data.ResourceCatalog.load(context)
    }
    val resource = remember(selected, resources) { resources.on(selected) }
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

    // El usuario elige si la plantilla Códigos muestra todos los vigentes o solo el más reciente.
    var codesScope by rememberSaveable { mutableStateOf(CommunityCodesScope.ALL.name) }
    val codesForDisplay = remember(activeCodes, codesScope) {
        when (CommunityCodesScope.valueOf(codesScope)) {
            CommunityCodesScope.ALL -> activeCodes
            CommunityCodesScope.LAST -> activeCodes
                .sortedByDescending { RedeemCodes.parseDate(it.fechaInicio) ?: LocalDate.MIN }
                .take(1)
        }
    }

    Scaffold(
        topBar = {},
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(pageScroll)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(modifier = Modifier.graphicsLayer { clip = false }) {
                SectionBanner(
                    painter = headerPainter ?: painterResource(headerForTheme(R.drawable.header_comunidad)),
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
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .tutorialTarget(TutorialAnchor.CommunityModes),
            ) {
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

            // Cuando la plantilla es Códigos, elige mostrar todos los vigentes o solo el más reciente.
            if (selectedMode == CommunityCardMode.CODES) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CommunityCodesScope.entries.forEachIndexed { index, scope ->
                        SegmentedButton(
                            selected = CommunityCodesScope.valueOf(codesScope) == scope,
                            onClick = { codesScope = scope.name },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = CommunityCodesScope.entries.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = Color(0xFFF4D27A),
                                activeContentColor = Color(0xFF4A3311),
                                inactiveContainerColor = Color(0xFFFFF7DC),
                                inactiveContentColor = Color(0xFF4A3311),
                                activeBorderColor = Color(0xFF9A6E18),
                                inactiveBorderColor = Color(0xFFD9CBB0),
                            ),
                        ) {
                            Text(scope.label)
                        }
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
                        background = communityBackgroundPainter ?: painterResource(communityBackgrounds[communityBackground]),
                    )
                    CommunityCardMode.CODES -> CodesCard(
                        activeCodes = codesForDisplay,
                        communityName = communityName,
                        titleSettings = titleSettings,
                        background = communityBackgroundPainter ?: painterResource(communityBackgrounds[communityBackground]),
                    )
                }
            }

            var isExporting by remember { mutableStateOf(false) }
            val shareBase = MaterialTheme.colorScheme.primary
            val shareFlash = rememberPremiumFlash(shareHighlight, shareBase, shareBase)
            Button(
                onClick = {
                    if (!shareUnlocked) {
                        Toast.makeText(
                            context,
                            "Debes ver un vídeo Premium  para compartir imágenes en comunidad",
                            Toast.LENGTH_SHORT,
                        ).show()
                        onPremiumHint()
                    } else if (!isExporting) {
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
                                        CommunityCardMode.CODES -> buildCodesShareText(communityName, codesForDisplay)
                                    },
                                )
                                if (selectedMode == CommunityCardMode.CODES && codesForDisplay.isNotEmpty()) {
                                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText(
                                            "Códigos Heartopia",
                                            codesForDisplay.joinToString("\n") { it.code },
                                        ),
                                    )
                                    Toast.makeText(
                                        context,
                                        if (codesForDisplay.size == 1) "Último código copiado"
                                        else "${codesForDisplay.size} códigos copiados",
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .tutorialTarget(TutorialAnchor.CommunityShare)
                    .background(shareFlash.brush, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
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

enum class CommunityCodesScope(val label: String) {
    ALL("Todos los códigos"),
    LAST("Solo el último"),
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
private fun rememberCommunityBackground(relativePath: String): Painter? {
    val context = LocalContext.current
    val file = AndroidContentStore.overlayFile(context, relativePath) ?: return null
    return if (file.isFile) {
        rememberAsyncImagePainter(model = file)
    } else {
        null
    }
}

@Composable
private fun CodesCard(
    activeCodes: List<RedeemCode>,
    communityName: String,
    titleSettings: CommunityTextSettings,
    background: Painter,
) {
    val context = LocalContext.current
    val accent = Color(0xFF9A6E18)
    val ink = CouponInk
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = background,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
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
        DraggableCardItem(key = "codes-community") {
            CommunityNameText(
                name = communityName,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                settings = titleSettings,
                maxLines = 1,
            )
        }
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
                    activeCodes.forEach { item ->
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

                }
            }
        }
        Text(
            text = "Toca un boleto para copiarlo · al compartir se copian los códigos mostrados",
            fontSize = 7.sp,
            lineHeight = 8.sp,
            color = ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    }
}

private fun buildCodesShareText(communityName: String, activeCodes: List<RedeemCode>): String {
    val name = communityName.trim()
    val header = buildString {
        append("🎟️ Códigos vigentes para Heartopia")
        if (name.isNotEmpty()) append(" · Comunidad: $name")
    }
    if (activeCodes.isEmpty()) return "$header\nSin códigos vigentes por ahora."
    // Cuando hay un solo código, el mensaje es solo el código para que se pueda copiar directamente.
    if (activeCodes.size == 1) return activeCodes.first().code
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

    // Si el día está soleado (sin climas especiales) no se muestra la tabla de países.
    if (special.isEmpty()) {
        return "Horarios de climas especiales · $dateText\nSin climas especiales hoy."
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
    SISTEMA("Sistema", FontFamily.SansSerif),
    SERIF("Serif", FontFamily.Serif),
    MONO("Monoespacio", FontFamily.Monospace),
    CURSIVA("Cursiva", FontFamily.Cursive),
    ABEEZEE("ABeeZee", FontFamily(Font(R.font.abeezee))),
    ABRIL("Abril Fatface", FontFamily(Font(R.font.abril_fatface))),
    ANTON("Anton", FontFamily(Font(R.font.anton))),
    BANGERS("Bangers", FontFamily(Font(R.font.bangers))),
    BEBAS("Bebas Neue", FontFamily(Font(R.font.bebas_neue))),
    CHELSEA("Chelsea Market", FontFamily(Font(R.font.chelsea_market))),
    FUGAZ("Fugaz One", FontFamily(Font(R.font.fugaz_one))),
    GLORIA("Gloria Hallelujah", FontFamily(Font(R.font.gloria_hallelujah))),
    INDIE("Indie Flower", FontFamily(Font(R.font.indie_flower))),
    LATO("Lato Black", FontFamily(Font(R.font.lato_black))),
    LOBSTER("Lobster", FontFamily(Font(R.font.lobster))),
    PACIFICO("Pacifico", FontFamily(Font(R.font.pacifico))),
    PRESS("Press Start 2P", FontFamily(Font(R.font.press_start_2p))),
    SHADOWS("Shadows Into Light", FontFamily(Font(R.font.shadows_into_light))),
    SPACE("Space Mono", FontFamily(Font(R.font.space_mono))),
    TITILLIUM("Titillium", FontFamily(Font(R.font.titillium_bold))),
    VT323("VT323", FontFamily(Font(R.font.vt323))),
    ACTOR("Actor", FontFamily(Font(R.font.actor))),
    ARQUITECTA("Arquitecta", FontFamily(Font(R.font.architects_daughter))),
    BONBON("Bonbon", FontFamily(Font(R.font.bonbon))),
    CAVEAT_BRUSH("Caveat Brush", FontFamily(Font(R.font.caveat_brush))),
    COMIC_NEUE("Comic Neue", FontFamily(Font(R.font.comic_neue))),
    COVERED("Covered", FontFamily(Font(R.font.covered_by_your_grace))),
    HANDLEE("Handlee", FontFamily(Font(R.font.handlee))),
    HOLTWOOD("Holtwood", FontFamily(Font(R.font.holtwood_one))),
    ITALIANNO("Italianno", FontFamily(Font(R.font.italianno))),
    MARCK("Marck Script", FontFamily(Font(R.font.marck_script))),
    NOTHING("Nothing You Could Do", FontFamily(Font(R.font.nothing_you_could_do))),
    PATRICK("Patrick Hand", FontFamily(Font(R.font.patrick_hand))),
    PERALTA("Peralta", FontFamily(Font(R.font.peralta))),
    RANCHERS("Ranchers", FontFamily(Font(R.font.ranchers))),
    SARINA("Sarina", FontFamily(Font(R.font.sarina))),
    SEDGWICK("Sedgwick Ave", FontFamily(Font(R.font.sedgwick_ave))),
    SHRIKHAND("Shrikhand", FontFamily(Font(R.font.shrikhand))),
    SUE_ELLEN("Sue Ellen", FontFamily(Font(R.font.sue_ellen_francisco))),
    TANGERINE("Tangerine", FontFamily(Font(R.font.tangerine))),
    YES_EVA("Yeseva One", FontFamily(Font(R.font.yeseva_one))),
}

private enum class CommunityOutlineChoice(val label: String) {
    NONE("Sin contorno"),
    SIMPLE("Contorno simple"),
    GRUESO("Contorno grueso"),
    FUEGO("🔥 Fuego"),
    AGUA("💧 Agua"),
    HIELO("❄️ Hielo"),
    RAYO("⚡ Rayo"),
    ARCOIRIS("🌈 Arcoíris"),
    BURBUJAS("🫧 Burbujas"),
    ESTRELLAS("✨ Estrellas"),
    NEON("💡 Neón"),
    FANTASMA("👻 Fantasma"),
    ORO("🏅 Oro"),
    MENTA("🌿 Menta"),
    CORAZONES("💖 Corazones"),
    GALAXIA("🌌 Galaxia"),
    TROPICAL("🍍 Tropical"),
    FLORES("🌸 Flores"),
    ROBOT("🤖 Robot"),
    VINO("🍷 Vino"),
    LIMA("🍋 Lima"),
    VOLCAN("🌋 Volcán"),
    BOSQUE("🌲 Bosque"),
    LAVANDA("💜 Lavanda"),
    MELON("🍉 Melón"),
    CARAMELO("🍯 Caramelo"),
    CHOCOLATE("🍫 Chocolate"),
    FRESA("🍓 Fresa"),
    UVA("🍇 Uva"),
    COCO("🥥 Coco"),
    PLATA("🥈 Plata"),
    BRONCE("🥉 Bronce"),
    DIAMANTE("💎 Diamante"),
    COMETA("☄️ Cometa"),
    LUNA("🌙 Luna"),
    SOL("☀️ Sol"),
    TIGRE("🐯 Tigre"),
    CEBRA("🦓 Cebra"),
    MAGICO("🪄 Mágico"),
}

private enum class CommunityShadowChoice(val label: String) {
    NONE("Sin sombra"),
    SOFT("Sombra suave"),
    HARD("Sombra dura"),
    DEEP("Sombra profunda"),
    LONG("Sombra larga"),
    COLOR("Sombra de color"),
    EMBOSS("Sombra relieve"),
}

private fun <T : Enum<T>> choiceOrNull(name: String, values: Array<T>): T? =
    values.firstOrNull { it.name == name }

private data class CommunityTextSettings(
    val font: CommunityFontChoice,
    val sizeDelta: Int,
    val outlineDp: Int,
    val outline: CommunityOutlineChoice,
    val shadow: CommunityShadowChoice,
)

@Composable
private fun TextChoicePicker(
    label: String,
    value: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { onExpandedChange(true) },
            modifier = Modifier.fillMaxWidth().height(40.dp),
            contentPadding = PaddingValues(horizontal = 6.dp),
        ) {
            Text(
                "$label: $value",
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
            )
            Text("▾", style = MaterialTheme.typography.bodySmall)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier.heightIn(max = 480.dp),
        ) {
            DropdownMenuItem(
                enabled = false,
                text = {
                    Text(
                        "${options.size} opciones · desliza para ver más",
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                onClick = {},
            )
            options.forEach { (key, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelect(key)
                        onExpandedChange(false)
                    },
                )
            }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        OutlinedButton(
            onClick = onMinus,
            modifier = Modifier.height(36.dp),
            contentPadding = PaddingValues(0.dp),
        ) { Text("−", style = MaterialTheme.typography.bodySmall) }
        Text(
            "$label: $value",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall,
        )
        OutlinedButton(
            onClick = onPlus,
            modifier = Modifier.height(36.dp),
            contentPadding = PaddingValues(0.dp),
        ) { Text("+", style = MaterialTheme.typography.bodySmall) }
    }
}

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
    var fontExpanded by remember { mutableStateOf(false) }
    var outlineExpanded by remember { mutableStateOf(false) }
    var shadowExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TextChoicePicker(
            label = "Fuente",
            value = CommunityFontChoice.entries.firstOrNull { it.name == fontChoice }?.label ?: fontChoice,
            expanded = fontExpanded,
            onExpandedChange = { fontExpanded = it },
            options = CommunityFontChoice.entries.map { it.name to it.label },
            onSelect = onFontChoice,
            modifier = Modifier.weight(1f),
        )
        TextChoicePicker(
            label = "Contorno",
            value = CommunityOutlineChoice.entries.firstOrNull { it.name == outlineChoice }?.label ?: outlineChoice,
            expanded = outlineExpanded,
            onExpandedChange = { outlineExpanded = it },
            options = CommunityOutlineChoice.entries.map { it.name to it.label },
            onSelect = onOutlineChoice,
            modifier = Modifier.weight(1f),
        )
        TextChoicePicker(
            label = "Sombra",
            value = CommunityShadowChoice.entries.firstOrNull { it.name == shadowChoice }?.label ?: shadowChoice,
            expanded = shadowExpanded,
            onExpandedChange = { shadowExpanded = it },
            options = CommunityShadowChoice.entries.map { it.name to it.label },
            onSelect = onShadowChoice,
            modifier = Modifier.weight(1f),
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        StepperRow(
            label = "Tamaño",
            value = "$sizeDelta sp",
            onMinus = { onSizeDelta((sizeDelta - 1).coerceAtLeast(-6)) },
            onPlus = { onSizeDelta((sizeDelta + 1).coerceAtMost(6)) },
            modifier = Modifier.weight(1f),
        )
        StepperRow(
            label = "Grosor",
            value = "$outlineDp dp",
            onMinus = { onOutlineDp((outlineDp - 1).coerceAtLeast(0)) },
            onPlus = { onOutlineDp((outlineDp + 1).coerceAtMost(16)) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun OutlineLayers(
    text: String,
    base: TextStyle,
    outer: Color,
    mid: Color,
    inner: Color,
    wide: Float,
    thin: Float,
    glow: Float,
    maxLines: Int,
    dashed: Boolean = false,
    shadow: Shadow? = null,
) {
    Text(
        text,
        style = base.copy(
            color = outer.copy(alpha = 0.38f),
            shadow = shadow,
            drawStyle = Stroke(width = glow, join = StrokeJoin.Round),
        ),
        maxLines = maxLines, overflow = TextOverflow.Ellipsis,
    )
    Text(
        text,
        style = base.copy(
            color = mid,
            drawStyle = Stroke(
                width = wide,
                join = StrokeJoin.Round,
                pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(wide * 0.7f, wide * 0.5f), 0f) else null,
            ),
        ),
        maxLines = maxLines, overflow = TextOverflow.Ellipsis,
    )
    Text(
        text,
        style = base.copy(color = inner, drawStyle = Stroke(width = thin, join = StrokeJoin.Round)),
        maxLines = maxLines, overflow = TextOverflow.Ellipsis,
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
    val glowPx = LocalDensity.current.run { (settings.outlineDp + 8).dp.toPx() }
    val thinPx = LocalDensity.current.run { 2.dp.toPx() }
    val shadow = when (settings.shadow) {
        CommunityShadowChoice.NONE -> null
        CommunityShadowChoice.SOFT -> Shadow(color = Color.Black.copy(alpha = 0.35f), offset = Offset(2f, 2f), blurRadius = 8f)
        CommunityShadowChoice.HARD -> Shadow(color = Color.Black.copy(alpha = 0.5f), offset = Offset(3f, 3f), blurRadius = 0f)
        CommunityShadowChoice.DEEP -> Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(4f, 4f), blurRadius = 4f)
        CommunityShadowChoice.LONG -> Shadow(color = Color.Black.copy(alpha = 0.45f), offset = Offset(6f, 3f), blurRadius = 2f)
        CommunityShadowChoice.COLOR -> Shadow(color = Color(0xFF7B61FF).copy(alpha = 0.45f), offset = Offset(3f, 3f), blurRadius = 6f)
        CommunityShadowChoice.EMBOSS -> Shadow(color = Color.White.copy(alpha = 0.6f), offset = Offset(-2f, -2f), blurRadius = 0f)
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
        val dash = PathEffect.dashPathEffect(floatArrayOf(widePx * 0.7f, widePx * 0.5f), 0f)
        val sparkle = PathEffect.dashPathEffect(floatArrayOf(thinPx * 2f, thinPx * 3f), 0f)
        when (settings.outline) {
            CommunityOutlineChoice.NONE -> Unit
            CommunityOutlineChoice.SIMPLE -> Text(
                text = text,
                style = style.copy(color = outline, drawStyle = Stroke(width = outlinePx, join = StrokeJoin.Round)),
                maxLines = maxLines, overflow = TextOverflow.Ellipsis,
            )
            CommunityOutlineChoice.GRUESO -> Text(
                text = text,
                style = style.copy(color = outline, drawStyle = Stroke(width = (outlinePx * 1.8f).coerceAtLeast(1f), join = StrokeJoin.Round)),
                maxLines = maxLines, overflow = TextOverflow.Ellipsis,
            )
            CommunityOutlineChoice.FUEGO -> {
                Text(text, style = style.copy(color = Color(0xFFFF7043).copy(alpha = 0.4f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFE53935), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFFFCA28), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.AGUA -> {
                Text(text, style = style.copy(color = Color(0xFF0288D1).copy(alpha = 0.35f), shadow = Shadow(Color(0xFF0288D1).copy(alpha = 0.4f), Offset.Zero, 10f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFF0277BD), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFB3E5FC), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.HIELO -> {
                Text(text, style = style.copy(color = Color.White.copy(alpha = 0.55f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFF90CAF9), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color.White, drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.RAYO -> {
                Text(text, style = style.copy(color = Color(0xFFFFD54F).copy(alpha = 0.45f), shadow = Shadow(Color(0xFFFFEB3B).copy(alpha = 0.6f), Offset.Zero, 12f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFF9A825), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFFFF8E1), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.ARCOIRIS -> {
                Text(text, modifier = Modifier.offset((-2).dp, (-2).dp), style = style.copy(color = Color(0xFFE53935), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, modifier = Modifier.offset(2.dp, (-2).dp), style = style.copy(color = Color(0xFFFB8C00), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, modifier = Modifier.offset((-2).dp, 2.dp), style = style.copy(color = Color(0xFF43A047), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, modifier = Modifier.offset(2.dp, 2.dp), style = style.copy(color = Color(0xFF1E88E5), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color.White, drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.BURBUJAS -> {
                Text(text, style = style.copy(color = outline, drawStyle = Stroke(width = widePx, join = StrokeJoin.Round, pathEffect = dash)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color.White, drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.ESTRELLAS -> {
                Text(text, style = style.copy(color = Color(0xFFFFD700).copy(alpha = 0.35f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFFFC107), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round, pathEffect = sparkle)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color.White, drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.NEON -> {
                Text(text, style = style.copy(color = outline.copy(alpha = 0.35f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = outline, drawStyle = Stroke(width = outlinePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.FANTASMA -> {
                Text(text, style = style.copy(color = Color.White.copy(alpha = 0.3f), shadow = Shadow(Color.White.copy(alpha = 0.5f), Offset.Zero, 14f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color.White.copy(alpha = 0.75f), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.ORO -> {
                Text(text, style = style.copy(color = Color(0xFFFFB300).copy(alpha = 0.35f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFF57F17), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFFFE082), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.MENTA -> {
                Text(text, style = style.copy(color = Color(0xFF26A69A).copy(alpha = 0.35f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFF00897B), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFB2DFDB), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.CORAZONES -> {
                Text(text, style = style.copy(color = Color(0xFFEC407A).copy(alpha = 0.35f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFD81B60), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round, pathEffect = dash)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFF8BBD0), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.GALAXIA -> {
                Text(text, style = style.copy(color = Color(0xFF7B1FA2).copy(alpha = 0.45f), shadow = Shadow(Color(0xFFAB47BC).copy(alpha = 0.6f), Offset.Zero, 14f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFF512DA8), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFE1BEE7), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round, pathEffect = sparkle)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.TROPICAL -> {
                Text(text, style = style.copy(color = Color(0xFF66BB6A).copy(alpha = 0.4f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFF2E7D32), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFFFEE58), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.FLORES -> {
                Text(text, style = style.copy(color = Color(0xFFF48FB1).copy(alpha = 0.4f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFAD1457), drawStyle = Stroke(width = widePx, join = StrokeJoin.Round, pathEffect = dash)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color.White, drawStyle = Stroke(width = thinPx, join = StrokeJoin.Round)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.ROBOT -> {
                Text(text, style = style.copy(color = Color(0xFF607D8B).copy(alpha = 0.4f), drawStyle = Stroke(width = glowPx, join = StrokeJoin.Bevel)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFF37474F), drawStyle = Stroke(width = widePx, join = StrokeJoin.Bevel)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Text(text, style = style.copy(color = Color(0xFFCFD8DC), drawStyle = Stroke(width = thinPx, join = StrokeJoin.Bevel)), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            }
            CommunityOutlineChoice.VINO -> OutlineLayers(text, style, Color(0xFF880E4F), Color(0xFFAD1457), Color(0xFFFFCDD2), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.LIMA -> OutlineLayers(text, style, Color(0xFFAFB42B), Color(0xFF827717), Color(0xFFF0F4C3), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.VOLCAN -> OutlineLayers(text, style, Color(0xFFBF360C), Color(0xFFD84315), Color(0xFFFFCCBC), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.BOSQUE -> OutlineLayers(text, style, Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFFC8E6C9), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.LAVANDA -> OutlineLayers(text, style, Color(0xFF5E35B1), Color(0xFF7E57C2), Color(0xFFEDE7F6), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.MELON -> OutlineLayers(text, style, Color(0xFFD81B60), Color(0xFFF06292), Color(0xFFAED581), widePx, thinPx, glowPx, maxLines, dashed = true)
            CommunityOutlineChoice.CARAMELO -> OutlineLayers(text, style, Color(0xFFFF8F00), Color(0xFFEF6C00), Color(0xFFFFE0B2), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.CHOCOLATE -> OutlineLayers(text, style, Color(0xFF4E342E), Color(0xFF6D4C41), Color(0xFFD7CCC8), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.FRESA -> OutlineLayers(text, style, Color(0xFFC2185B), Color(0xFFEC407A), Color(0xFFFFCDD2), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.UVA -> OutlineLayers(text, style, Color(0xFF4527A0), Color(0xFF5E35B1), Color(0xFFD1C4E9), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.COCO -> OutlineLayers(text, style, Color(0xFF6D4C41), Color(0xFF8D6E63), Color(0xFFFFF3E0), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.PLATA -> OutlineLayers(text, style, Color(0xFF607D8B), Color(0xFF90A4AE), Color(0xFFECEFF1), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.BRONCE -> OutlineLayers(text, style, Color(0xFF8D6E63), Color(0xFFA1887F), Color(0xFFFFE0B2), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.DIAMANTE -> OutlineLayers(text, style, Color(0xFF0097A7), Color(0xFF00ACC1), Color(0xFFE0F7FA), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.COMETA -> OutlineLayers(text, style, Color(0xFF3949AB), Color(0xFF5C6BC0), Color(0xFFFFF59D), widePx, thinPx, glowPx, maxLines, shadow = Shadow(Color(0xFFFFEB3B).copy(alpha = 0.6f), Offset.Zero, 12f))
            CommunityOutlineChoice.LUNA -> OutlineLayers(text, style, Color(0xFFFFA726), Color(0xFFFFCA28), Color(0xFFFFF8E1), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.SOL -> OutlineLayers(text, style, Color(0xFFF57C00), Color(0xFFFF8F00), Color(0xFFFFF176), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.TIGRE -> OutlineLayers(text, style, Color(0xFFE65100), Color(0xFFF57C00), Color(0xFF212121), widePx, thinPx, glowPx, maxLines)
            CommunityOutlineChoice.CEBRA -> OutlineLayers(text, style, Color(0xFF212121), Color(0xFF424242), Color.White, widePx, thinPx, glowPx, maxLines, dashed = true)
            CommunityOutlineChoice.MAGICO -> OutlineLayers(text, style, Color(0xFF7B1FA2), Color(0xFFEC407A), Color(0xFFF3E5F5), widePx, thinPx, glowPx, maxLines, shadow = Shadow(Color(0xFFAB47BC).copy(alpha = 0.5f), Offset.Zero, 14f))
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
        CommunityShadowChoice.DEEP -> Shadow(color = Color.Black.copy(alpha = 0.5f), offset = Offset(3f, 3f), blurRadius = 4f)
        CommunityShadowChoice.LONG -> Shadow(color = Color.Black.copy(alpha = 0.4f), offset = Offset(4f, 2f), blurRadius = 2f)
        CommunityShadowChoice.COLOR -> Shadow(color = Color(0xFF7B61FF).copy(alpha = 0.4f), offset = Offset(2f, 2f), blurRadius = 6f)
        CommunityShadowChoice.EMBOSS -> Shadow(color = Color.White.copy(alpha = 0.6f), offset = Offset(-1f, -1f), blurRadius = 0f)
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

        // Guías eliminadas a petición del usuario.

        // Posiciones calculadas como fracción de la tarjeta, copiadas de la referencia.
        DraggableCardItem(
            key = "daily-title",
            initial = DpOffset(0.dp, maxHeight * 0.035f),
        ) {
            OutlinedTitleText(
                text = "REPORTE DIARIO",
                fill = Color(0xFF9FD8E8),
                outline = Color(0xFF5B3A29),
                baseFontSizeSp = 22,
                maxLines = 1,
                settings = titleSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
        }
        DraggableCardItem(
            key = "daily-date",
            initial = DpOffset(0.dp, maxHeight * 0.095f),
        ) {
            OutlinedTitleText(
                text = dateText,
                fill = Color(0xFFFFF3C4),
                outline = Color(0xFF5B3A29),
                baseFontSizeSp = 20,
                maxLines = 1,
                settings = titleSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
        }
        WeatherBadge(
            weather = weather,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = -maxWidth * 0.015f, y = maxHeight * 0.015f),
        )
        DraggableCardItem(
            key = "daily-community",
            initial = DpOffset(0.dp, maxHeight * 0.205f),
        ) {
            CommunityNameText(
                name = communityName,
                modifier = Modifier.fillMaxWidth(),
                settings = titleSettings,
            )
        }

        spots.getOrNull(0)?.let { (name, place) ->
            DraggableCardItem(
                key = "daily-liuliu",
                initial = DpOffset(maxWidth * 0.36f, maxHeight * 0.285f),
            ) {
                ResourceCallout(
                    name = name,
                    place = place,
                    modifier = Modifier.width(maxWidth * 0.54f),
                    settings = spotSettings,
                )
            }
        }
        spots.getOrNull(1)?.let { (name, place) ->
            DraggableCardItem(
                key = "daily-fluorita",
                initial = DpOffset(maxWidth * 0.46f, maxHeight * 0.575f),
            ) {
                ResourceCallout(
                    name = name,
                    place = place,
                    modifier = Modifier.width(maxWidth * 0.54f),
                    settings = spotSettings,
                )
            }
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
    background: Painter,
) {
    val monthTitle = remember(yearMonth) { CommunityCalendarGridTitle(yearMonth) }
    val monthContext = androidx.compose.ui.platform.LocalContext.current
    val monthRevision = com.guiaheartopia.app.ui.contentRevision()
    val monthResources = remember(monthRevision) {
        com.guiaheartopia.app.data.ResourceCatalog.load(monthContext)
    }
    val dayInfo = remember(yearMonth, monthResources) { buildMonthlySpecialDays(yearMonth, monthResources) }
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOffset = yearMonth.atDay(1).dayOfWeek.value - 1
    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = background,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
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

        DraggableCardItem(key = "monthly-community") {
            CommunityNameText(
                name = communityName,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                settings = titleSettings,
                maxLines = 1,
            )
        }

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
}

private data class MonthlyDayInfo(
    val liuliu: String?,
    val flurita: String?,
)

private fun resourceLabel(raw: String?): String = when {
    raw == null -> com.guiaheartopia.app.domain.resourceSpotLabel(null)
    raw.toIntOrNull() != null -> "(Parcela ${raw.toInt().coerceIn(1, 12).toString().padStart(2, '0')})"
    else -> "(${com.guiaheartopia.app.domain.resourceSpotLabel(raw)})"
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
    resources: ResourceCalendar,
): Map<Int, MonthlyDayInfo> = buildMap {
    for (day in 1..month.lengthOfMonth()) {
        val resource = resources.on(month.atDay(day))
        val liuliu = resource.liuliu?.let(::shortCalendarPlot)
        val flurita = resource.flurita?.let(::shortCalendarPlot)
        if (liuliu != null || flurita != null) {
            put(day, MonthlyDayInfo(liuliu = liuliu, flurita = flurita))
        }
    }
}
