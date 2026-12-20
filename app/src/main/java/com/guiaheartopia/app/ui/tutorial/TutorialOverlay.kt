package com.guiaheartopia.app.ui.tutorial

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.ui.components.PixelButton
import com.guiaheartopia.app.ui.components.PixelCard
import com.guiaheartopia.app.ui.theme.Green
import com.guiaheartopia.app.ui.theme.GreenDark
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.Line
import com.guiaheartopia.app.ui.theme.Muted
import com.guiaheartopia.app.ui.theme.Paper
import com.guiaheartopia.app.ui.theme.Yellow
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Elementos reales de la app que el tutorial puede resaltar. */
enum class TutorialAnchor {
    ThemeToggle,
    AdFreeChip,
    PremiumChip,
    NavAficiones,
    NavComunidad,
    SettingsButton,
    GuideTabs,
    GuideSearch,
    HuertoAlarm,
    CodesCard,
    CommunityModes,
    CommunityShare,
    OverlayCard,
    EventModeEntry,
    ReminderShows,
}

/**
 * Guarda la posición de cada ancla en coordenadas de la raíz.
 * La escribe cada elemento con [tutorialTarget] y la lee el overlay.
 */
@Stable
class TutorialRegistry {
    val bounds = mutableStateMapOf<TutorialAnchor, Rect>()

    /** Ancla que explica el paso actual; las pantallas la usan para colocarse. */
    var requested by mutableStateOf<TutorialAnchor?>(null)

    fun update(anchor: TutorialAnchor, rect: Rect) {
        if (bounds[anchor] != rect) bounds[anchor] = rect
    }

    fun clear(anchor: TutorialAnchor) {
        bounds.remove(anchor)
    }
}

val LocalTutorialRegistry = compositionLocalOf<TutorialRegistry?> { null }

/**
 * Registra un elemento como foco del tutorial.
 * Se usa en la cadena de modifiers del propio botón.
 */
@Composable
fun Modifier.tutorialTarget(anchor: TutorialAnchor): Modifier {
    val registry = LocalTutorialRegistry.current ?: return this
    DisposableEffect(registry, anchor) {
        onDispose { registry.clear(anchor) }
    }
    return this.onGloballyPositioned { coordinates ->
        registry.update(anchor, coordinates.boundsInRoot())
    }
}

private enum class InryukanPose(
    @param:DrawableRes val res: Int,
    /** Centro horizontal del dedo dentro del dibujo, de 0 a 1. */
    val pointX: Float = 0.5f,
) {
    Saluda(R.drawable.inryukan_saluda),
    Apunta(R.drawable.inryukan_apunta, pointX = 0.154f),
    Explica(R.drawable.inryukan_explica),
    Ok(R.drawable.inryukan_ok),
    Asoma(R.drawable.inryukan_asoma, pointX = 0.41f),
    Sorpresa(R.drawable.inryukan_sorpresa),
    /** Copia sin el halo blanco del sticker: se ve limpia fuera de la tarjeta. */
    Celebra(R.drawable.inryukan_celebra_limpio),
}

private data class TutorialStep(
    val anchor: TutorialAnchor?,
    val pose: InryukanPose,
    val title: String,
    val message: String,
    val cta: String,
    /** Ruta que debe mostrar la app mientras se explica este paso. */
    val route: String = "home",
    /** Si el hueco deja pasar los toques al elemento real. */
    val interactive: Boolean = true,
)

/** Rectángulo real del ancla y su hueco expandido en la raíz. */
private data class TutorialFocus(val target: Rect, val hole: Rect)

private fun tutorialSteps(showAdSteps: Boolean): List<TutorialStep> = buildList {
    add(
        TutorialStep(
            anchor = null,
            pose = InryukanPose.Saluda,
            title = "¡Hola! Soy Inryukan",
            message = "Soy el guía de WikiFan. En un minuto te enseño dónde está cada cosa, " +
                "sin salir de la app. ¿Empezamos?",
            cta = "¡Vamos!",
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.ThemeToggle,
            pose = InryukanPose.Apunta,
            title = "Claro u oscuro",
            message = "Este botón cambia el tema: claro, oscuro o el del sistema. " +
                "Tócalo y verás el cambio al instante.",
            cta = "Siguiente",
        ),
    )
    if (showAdSteps) {
        add(
            TutorialStep(
                anchor = TutorialAnchor.AdFreeChip,
                pose = InryukanPose.Explica,
                title = "Sin anuncios por 3 h",
                message = "El botón «Sin ads · 3h» abre un vídeo. Al terminarlo, quita el banner " +
                    "y los anuncios entre pantallas durante 3 h. Puedes sumar hasta 12 h.",
                cta = "Entendido",
            ),
        )
        add(
            TutorialStep(
                anchor = TutorialAnchor.PremiumChip,
                pose = InryukanPose.Sorpresa,
                title = "Premium no es lo mismo",
                message = "«Premium · 3h» también es un vídeo, pero da 3 h de alarmas de siembra " +
                    "y cultivo, y desbloquea Comunidad mientras está activo. No quita los anuncios.",
                cta = "Entendido",
            ),
        )
    }
    add(
        TutorialStep(
            anchor = TutorialAnchor.NavAficiones,
            pose = InryukanPose.Asoma,
            title = "Todo a un toque",
            message = "Abajo tienes Inicio, Aficiones, Códigos, Calendario y Comunidad. " +
                "En Aficiones viven Naturaleza, Huerto, Cocina y Niveles.",
            cta = "Siguiente",
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.GuideTabs,
            route = "guide/categoria/Insectos",
            pose = InryukanPose.Explica,
            title = "Bichos y mucho más",
            message = "Para encontrar un bicho, escribe su nombre en «Buscar animal...» o abre el " +
                "filtro y elige clima, lugar o nivel. Peces, pájaros y fauna se buscan igual; " +
                "Huerto y Cocina también.",
            cta = "Siguiente",
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.GuideSearch,
            route = "guide/categoria/Insectos",
            pose = InryukanPose.Apunta,
            title = "Busca y filtra un bicho",
            message = "Escribe aquí su nombre (por ejemplo «mariposa») y la lista se filtra al " +
                "instante. Con «Filtros» afinas por clima, lugar o nivel.",
            cta = "Siguiente",
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.HuertoAlarm,
            route = "huerto",
            pose = InryukanPose.Apunta,
            title = "Alarmas de huerto",
            message = "La campana de cada cultivo programa un aviso para cuando esté listo. " +
                "Las alarmas se activan con Premium · 3h o con la licencia Pro.",
            cta = "Siguiente",
            interactive = false,
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.CodesCard,
            route = "codigos",
            pose = InryukanPose.Apunta,
            title = "Códigos listos para copiar",
            message = "Cada boleto dorado es un código con su recompensa y fecha. Toca el botón " +
                "de copiar para llevarlo al portapapeles y marca el check cuando lo canjees.",
            cta = "Siguiente",
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.CommunityModes,
            route = "comunidad",
            pose = InryukanPose.Explica,
            title = "Tu comunidad",
            message = "Elige plantilla Diario, Calendario o Códigos, pon el nombre de tu comunidad " +
                "y personaliza el título. La vista previa se actualiza al instante.",
            cta = "Siguiente",
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.CommunityShare,
            route = "comunidad",
            pose = InryukanPose.Apunta,
            title = "Compartir la imagen",
            message = "Pulsa aquí y la app genera un PNG listo para WhatsApp o tus redes. " +
                "Necesita Premium activo o la licencia Pro.",
            cta = "Siguiente",
            interactive = false,
        ),
    )
    add(
        TutorialStep(
            anchor = TutorialAnchor.SettingsButton,
            pose = InryukanPose.Ok,
            title = "Hazla tuya",
            message = "En Ajustes eliges país y zona, tema, avisos, respaldo y privacidad. " +
                "También puedes repetir este tutorial cuando quieras.",
            cta = "Siguiente",
        ),
    )
    addAll(overlayTutorialSteps())
    addAll(eventTutorialSteps())
    add(
        TutorialStep(
            anchor = null,
            pose = InryukanPose.Celebra,
            title = "¡Listo!",
            message = "Ya sabes dónde está todo. Si algo no queda claro, vuelve a Ajustes → " +
                "Repetir tutorial. ¡Disfruta Heartopia!",
            cta = "¡A jugar!",
        ),
    )
}

/**
 * Pasos que explican el overlay flotante. Se usan al final del tutorial principal
 * (junto con los pasos de las novedades, ver [eventTutorialSteps]).
 */
private fun overlayTutorialSteps(): List<TutorialStep> = listOf(
    TutorialStep(
        anchor = TutorialAnchor.OverlayCard,
        pose = InryukanPose.Apunta,
        title = "Overlay flotante",
        message = "En Inicio, este botón muestra u oculta el overlay. La primera vez te pedirá el permiso " +
            "«Mostrar sobre otras apps»: concédelo y vuelve a la app.",
        cta = "Siguiente",
        interactive = false,
    ),
    TutorialStep(
        anchor = null,
        pose = InryukanPose.Explica,
        title = "La pestaña del borde",
        message = "Con el overlay activo verás una pestaña azul marino en el borde izquierdo. " +
            "Tócala para abrir el panel y arrástrala hacia arriba o abajo si te estorba. " +
            "Ahí eliges «Ayuda de tiempo».",
        cta = "Siguiente",
    ),
    TutorialStep(
        anchor = null,
        pose = InryukanPose.Ok,
        title = "Agrega botones",
        message = "Toca «+» y elige «Temporizador» o «Contador de clics». El temporizador puede ser " +
            "regresivo (cuenta hasta cero y vibra) o progresivo (sube desde 00:00). " +
            "Ponle nombre y duración, y pulsa «Listo».",
        cta = "Siguiente",
    ),
    TutorialStep(
        anchor = null,
        pose = InryukanPose.Sorpresa,
        title = "Úsalos jugando",
        message = "Cada botón flota sobre el juego y lo arrastras donde quieras. Un toque inicia o pausa " +
            "el temporizador, o suma 1 al contador. Mantenerlo presionado lo reinicia.",
        cta = "Siguiente",
    ),
    TutorialStep(
        anchor = null,
        pose = InryukanPose.Explica,
        title = "Quitar y ocultar",
        message = "Para borrar un botón, mantén presionado su cuadro en «Ayuda de tiempo» y toca la ×. " +
            "Para ocultar todo el overlay, vuelve a Inicio y pulsa «Ocultar overlay».",
        cta = "Siguiente",
    ),
)

/**
 * Pasos que explican las novedades de esta versión: modo evento, alarmas de temporada
 * y shows, y cabeceras oscuras. Se usan al final del tutorial principal y, solos, tras
 * las notas de actualización (ver [newsOnlySteps] y `newsOnly`).
 */
private fun eventTutorialSteps(): List<TutorialStep> = listOf(
    TutorialStep(
        anchor = TutorialAnchor.EventModeEntry,
        pose = InryukanPose.Apunta,
        title = "Modo evento",
        message = "Cuando hay una temporada vigente, este botón de Inicio activa el modo evento: " +
            "la app se centra en lo de esa temporada, muestra sus alarmas y accesos directos y cambia " +
            "el tema. Tócalo de nuevo o pulsa «← Salir» para volver al modo normal.",
        cta = "Siguiente",
        interactive = false,
    ),
    TutorialStep(
        anchor = TutorialAnchor.ReminderShows,
        route = "settings/recordatorios",
        pose = InryukanPose.Apunta,
        title = "Alarmas de temporada y shows",
        message = "En Ajustes → Recordatorios eliges Pesca, Aves, Insectos y Shows, además de Clima " +
            "y Avisos de eventos. Las actividades especiales de la temporada y los shows —como el Show " +
            "de Atara a las 19:10, con aviso 15 min antes— llegan del archivo de eventos; las alarmas " +
            "de siempre siguen todo el año.",
        cta = "Siguiente",
        interactive = false,
    ),
    TutorialStep(
        anchor = null,
        pose = InryukanPose.Sorpresa,
        title = "Cabeceras oscuras",
        message = "Si usas tema oscuro, en modo evento las diez secciones estrenan su propia " +
            "ilustración nocturna: Inicio, Aficiones, Guía, Huerto, Cocina, Clima, Ajustes, Códigos, " +
            "Comunidad y Niveles. El botón de tema de arriba alterna claro, oscuro y sistema.",
        cta = "Siguiente",
    ),
)

/** Cierre del tutorial corto de novedades, el que sigue a las notas de actualización. */
private fun newsOnlySteps(): List<TutorialStep> = eventTutorialSteps() + TutorialStep(
    anchor = null,
    pose = InryukanPose.Celebra,
    title = "¡A jugar!",
    message = "Puedes repetir esta explicación cuando quieras desde Ajustes → Repetir notas de actualización.",
    cta = "¡Entendido!",
)

/**
 * Tutorial interactivo sobre la app real: oscurece el fondo, deja un hueco
 * pulsable en el botón explicado y pega a Inryukan a ese botón para que lo señale.
 */
@Composable
fun TutorialOverlay(
    registry: TutorialRegistry,
    showAdSteps: Boolean,
    onNavigate: (String) -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    /** Solo los pasos de las novedades (secuencia posterior a las notas de actualización). */
    newsOnly: Boolean = false,
) {
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    val steps = remember(showAdSteps, newsOnly) {
        if (newsOnly) newsOnlySteps() else tutorialSteps(showAdSteps)
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    val safeIndex = index.coerceIn(0, steps.lastIndex)
    val step = steps[safeIndex]

    fun advance() {
        if (safeIndex >= steps.lastIndex) onFinish() else index = safeIndex + 1
    }

    fun goBack() {
        if (safeIndex == 0) onSkip() else index = safeIndex - 1
    }

    // Cada paso coloca la app en su pantalla y avisa a las pantallas profundas
    // de qué elemento va a resaltarse (para desplazarse hasta él si hace falta).
    LaunchedEffect(safeIndex) {
        registry.requested = step.anchor
        onNavigate(step.route)
    }

    BackHandler { goBack() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("tutorial_overlay"),
    ) {
        val density = LocalDensity.current
        val screenWidthPx = constraints.maxWidth.toFloat()
        val screenHeightPx = constraints.maxHeight.toFloat()
        val holePadPx = with(density) { 8.dp.toPx() }
        val focus = step.anchor?.let { registry.bounds[it] }?.let { rect ->
            TutorialFocus(
                target = rect,
                hole = clampRect(
                    rect = Rect(
                        left = rect.left - holePadPx,
                        top = rect.top - holePadPx,
                        right = rect.right + holePadPx,
                        bottom = rect.bottom + holePadPx,
                    ),
                    width = screenWidthPx,
                    height = screenHeightPx,
                ),
            )
        }
        val hole = focus?.hole
        val characterHeight = characterHeight(maxHeight, step.pose)

        TutorialScrim(hole = hole, reduceMotion = reduceMotion)
        StepBurst(
            center = hole?.center ?: Offset(screenWidthPx / 2f, screenHeightPx * 0.34f),
            stepKey = safeIndex,
            reduceMotion = reduceMotion,
        )

        if (hole == null) {
            TouchBlocker(Modifier.fillMaxSize())
        } else {
            val top = with(density) { hole.top.toDp() }
            val bottom = with(density) {
                (screenHeightPx - hole.bottom).coerceAtLeast(0f).toDp()
            }
            val left = with(density) { hole.left.coerceAtLeast(0f).toDp() }
            val right = with(density) {
                (screenWidthPx - hole.right.coerceAtLeast(0f)).coerceAtLeast(0f).toDp()
            }
            val holeHeight = with(density) { hole.height.coerceAtLeast(0f).toDp() }
            val holeRight = with(density) {
                hole.right.coerceIn(0f, screenWidthPx).toDp()
            }
            TouchBlocker(
                Modifier
                    .fillMaxWidth()
                    .height(top)
                    .align(Alignment.TopStart),
            )
            TouchBlocker(
                Modifier
                    .fillMaxWidth()
                    .height(bottom)
                    .align(Alignment.BottomStart),
            )
            TouchBlocker(
                Modifier
                    .offset(y = top)
                    .width(left)
                    .height(holeHeight)
                    .align(Alignment.TopStart),
            )
            TouchBlocker(
                Modifier
                    .offset(x = holeRight, y = top)
                    .width(right)
                    .height(holeHeight)
                    .align(Alignment.TopStart),
            )
            if (!step.interactive) {
                // Pasos de demostración: el hueco se ve, pero no dispara la acción real.
                TouchBlocker(
                    Modifier
                        .offset(x = left, y = top)
                        .width(with(density) { hole.width.toDp() })
                        .height(holeHeight)
                        .align(Alignment.TopStart),
                )
            }
        }

        if (focus == null) {
            // Pasos sin foco: burbuja centrada con Inryukan encima.
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // La despedida usa la misma presentación que las notas de actualización:
                // la tarjeta con el texto y, debajo y fuera de ella, Inryukan completo y sin halo.
                val belowCard = step.pose == InryukanPose.Celebra
                if (!belowCard) {
                    Character(
                        pose = step.pose,
                        height = characterHeight,
                        alignment = Alignment.TopCenter,
                        stepKey = safeIndex,
                        reduceMotion = reduceMotion,
                    )
                }
                TutorialBubble(
                    step = step,
                    index = safeIndex,
                    total = steps.size,
                    stepKey = safeIndex,
                    reduceMotion = reduceMotion,
                    onNext = ::advance,
                    onSkip = onSkip,
                    modifier = if (belowCard) Modifier else Modifier.offset(y = (-12).dp),
                )
                if (belowCard) {
                    Spacer(Modifier.height(8.dp))
                    Character(
                        pose = step.pose,
                        height = characterHeight,
                        alignment = Alignment.TopCenter,
                        stepKey = safeIndex,
                        reduceMotion = reduceMotion,
                    )
                }
            }
        } else {
            // Con foco, Inryukan y la burbuja forman un solo bloque pegado
            // al elemento resaltado para que el dedo apunte a él.
            val spaceAbove = focus.hole.top
            val spaceBelow = screenHeightPx - focus.hole.bottom
            val focusAtTop = spaceBelow >= spaceAbove
            val horizontalInset = 16.dp
            val gapPx = with(density) { 2.dp.toPx() }
            val groupOffset = if (focusAtTop) {
                with(density) { (focus.hole.bottom + gapPx).toDp() }
            } else {
                with(density) { -(screenHeightPx - focus.hole.top + gapPx).toDp() }
            }
            Column(
                modifier = Modifier
                    .align(if (focusAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                    .offset(y = groupOffset)
                    .padding(horizontal = horizontalInset)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (focusAtTop) {
                    AnchoredCharacter(
                        pose = step.pose,
                        height = characterHeight,
                        target = focus.target,
                        screenWidth = screenWidthPx,
                        horizontalInset = horizontalInset,
                        stepKey = safeIndex,
                        reduceMotion = reduceMotion,
                    )
                    TutorialBubble(
                        step = step,
                        index = safeIndex,
                        total = steps.size,
                        stepKey = safeIndex,
                        reduceMotion = reduceMotion,
                        onNext = ::advance,
                        onSkip = onSkip,
                        modifier = Modifier.offset(y = (-12).dp),
                    )
                } else {
                    TutorialBubble(
                        step = step,
                        index = safeIndex,
                        total = steps.size,
                        stepKey = safeIndex,
                        reduceMotion = reduceMotion,
                        onNext = ::advance,
                        onSkip = onSkip,
                        modifier = Modifier.offset(y = 12.dp),
                    )
                    AnchoredCharacter(
                        pose = step.pose,
                        height = characterHeight,
                        target = focus.target,
                        screenWidth = screenWidthPx,
                        horizontalInset = horizontalInset,
                        stepKey = safeIndex,
                        reduceMotion = reduceMotion,
                    )
                }
            }
        }
    }
}

/**
 * Dibuja a Inryukan dentro del bloque del tutorial, alineando su dedo con el
 * centro del botón resaltado y sin salirse de los márgenes de la burbuja.
 */
@Composable
private fun AnchoredCharacter(
    pose: InryukanPose,
    height: Dp,
    target: Rect,
    screenWidth: Float,
    horizontalInset: Dp,
    stepKey: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val painter = painterResource(pose.res)
    Box(modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val intrinsic = painter.intrinsicSize
        val ratio = if (intrinsic.height.isFinite() && intrinsic.height > 0f) {
            intrinsic.width / intrinsic.height
        } else {
            0.9f
        }
        val heightPx = with(density) { height.toPx() }
        val widthPx = heightPx * ratio
        val insetPx = with(density) { horizontalInset.toPx() }
        val availableWidth = (screenWidth - 2 * insetPx).coerceAtLeast(widthPx)
        val maxLeft = (availableWidth - widthPx).coerceAtLeast(0f)
        val left = (target.center.x - insetPx - widthPx * pose.pointX)
            .coerceIn(0f, maxLeft)
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier
                .offset { IntOffset(left.roundToInt(), 0) }
                .hopOnStep(stepKey, reduceMotion)
                .height(height),
        )
    }
}

@Composable
private fun TutorialScrim(hole: Rect?, reduceMotion: Boolean) {
    val accent = Yellow
    // El estado de la animación se lee dentro del Canvas: el pulso solo
    // invalida el dibujo y no recompone la burbuja en cada fotograma.
    val pulse = if (hole != null && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "tutorialPulse")
        transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1_100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "tutorialPulseValue",
        )
    } else {
        null
    }
    Canvas(Modifier.fillMaxSize()) {
        val scrim = Color.Black.copy(alpha = 0.45f)
        if (hole == null) {
            drawRect(scrim)
            return@Canvas
        }
        val pulseValue = pulse?.value ?: 1f
        val radius = 18.dp.toPx()
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(0f, 0f, size.width, size.height))
            addRoundRect(
                RoundRect(
                    left = hole.left,
                    top = hole.top,
                    right = hole.right,
                    bottom = hole.bottom,
                    topLeftCornerRadius = CornerRadius(radius),
                    topRightCornerRadius = CornerRadius(radius),
                    bottomRightCornerRadius = CornerRadius(radius),
                    bottomLeftCornerRadius = CornerRadius(radius),
                ),
            )
        }
        drawPath(path = path, color = scrim)
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.30f),
            topLeft = hole.topLeft,
            size = hole.size,
            cornerRadius = CornerRadius(radius),
            style = Stroke(width = 9.dp.toPx()),
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.55f + 0.35f * pulseValue),
            topLeft = hole.topLeft,
            size = hole.size,
            cornerRadius = CornerRadius(radius),
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

@Composable
private fun TouchBlocker(modifier: Modifier) {
    Box(
        modifier = modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    event.changes.forEach { it.consume() }
                }
            }
        },
    )
}

@Composable
private fun Character(
    pose: InryukanPose,
    height: Dp,
    alignment: Alignment,
    stepKey: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopStart,
    ) {
        Image(
            painter = painterResource(pose.res),
            contentDescription = null,
            modifier = Modifier
                .align(alignment)
                .hopOnStep(stepKey, reduceMotion)
                .height(height),
        )
    }
}

@Composable
private fun TutorialBubble(
    step: TutorialStep,
    index: Int,
    total: Int,
    stepKey: Int,
    reduceMotion: Boolean,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val duration = if (reduceMotion) 0 else 220
    PixelCard(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .popOnStep(stepKey, reduceMotion),
        container = Paper,
        shape = RoundedCornerShape(18.dp),
        borderColor = Line,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(GreenDark, CircleShape),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Inryukan",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = GreenDark,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "· guía",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${index + 1} / $total",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
            Spacer(Modifier.height(8.dp))
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(duration)) +
                        slideInVertically(animationSpec = tween(duration)) { it / 5 }) togetherWith
                        (fadeOut(animationSpec = tween(duration / 2)) +
                            slideOutVertically(animationSpec = tween(duration / 2)) { -it / 5 })
                },
                label = "tutorialText",
            ) { current ->
                Column {
                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = current.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (index < total - 1) {
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("tutorial_skip"),
                    ) {
                        Text(
                            text = "Saltar",
                            style = MaterialTheme.typography.labelMedium,
                            color = Muted,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                PixelButton(
                    text = step.cta,
                    onClick = onNext,
                    modifier = Modifier.testTag("tutorial_next"),
                )
            }
        }
    }
}

/**
 * Salto de entrada de Inryukan en cada paso: aparece desde abajo, crece y se
 * pasa un poco de escala (efecto de acercarse a la pantalla) antes de asentarse.
 * Después queda un balanceo muy leve para que el dibujo no parezca congelado.
 */
@Composable
private fun Modifier.hopOnStep(stepKey: Int, reduceMotion: Boolean): Modifier {
    if (reduceMotion) return this
    val hop = remember { Animatable(1f) }
    LaunchedEffect(stepKey) {
        hop.snapTo(0f)
        hop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 360f))
    }
    val idle = rememberInfiniteTransition(label = "inryukanIdle")
    val bob by idle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "inryukanBob",
    )
    return graphicsLayer {
        val progress = hop.value
        val entrance = 1f - progress
        translationY = entrance * 88.dp.toPx() + bob * 2.dp.toPx()
        val scale = 0.68f + 0.32f * progress
        scaleX = scale
        scaleY = scale
        rotationZ = entrance * -4.5f
        alpha = progress.coerceIn(0f, 1f)
        transformOrigin = TransformOrigin(0.5f, 1f)
    }
}

/** La burbuja nace con un pequeño rebote para acompañar el salto del personaje. */
@Composable
private fun Modifier.popOnStep(stepKey: Int, reduceMotion: Boolean): Modifier {
    if (reduceMotion) return this
    val pop = remember { Animatable(1f) }
    LaunchedEffect(stepKey) {
        pop.snapTo(0.9f)
        pop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 480f))
    }
    return graphicsLayer {
        scaleX = pop.value
        scaleY = pop.value
        alpha = ((pop.value - 0.9f) / 0.1f).coerceIn(0f, 1f)
        transformOrigin = TransformOrigin(0.5f, 0.5f)
    }
}

/** Chispas que salen del hueco al cambiar de paso. Se dibujan bajo la burbuja. */
@Composable
private fun StepBurst(center: Offset, stepKey: Int, reduceMotion: Boolean) {
    if (reduceMotion) return
    val sparkle = Yellow
    val leaf = Green
    val burst = remember { Animatable(1f) }
    LaunchedEffect(stepKey) {
        burst.snapTo(0f)
        burst.animateTo(1f, tween(850, easing = LinearOutSlowInEasing))
    }
    Canvas(Modifier.fillMaxSize()) {
        val progress = burst.value
        if (progress >= 1f) return@Canvas
        val alpha = (1f - progress).coerceIn(0f, 1f)
        drawCircle(
            color = sparkle.copy(alpha = 0.45f * alpha),
            radius = 18.dp.toPx() + 76.dp.toPx() * progress,
            center = center,
            style = Stroke(width = 2.5.dp.toPx()),
        )
        repeat(10) { index ->
            val angle = (index * (2 * Math.PI / 10) + 0.25).toFloat()
            val distance = 26.dp.toPx() + 120.dp.toPx() * progress
            drawCircle(
                color = (if (index % 2 == 0) sparkle else leaf).copy(alpha = alpha),
                radius = 4.5.dp.toPx() * (1f - progress) + 1.dp.toPx(),
                center = center + Offset(cos(angle) * distance, sin(angle) * distance),
            )
        }
    }
}

private fun characterHeight(maxHeight: Dp, pose: InryukanPose): Dp = when {
    maxHeight < 480.dp -> 92.dp
    maxHeight < 640.dp -> 118.dp
    pose == InryukanPose.Asoma -> 118.dp
    pose == InryukanPose.Celebra -> 158.dp
    else -> 142.dp
}

private fun clampRect(rect: Rect, width: Float, height: Float): Rect {
    val left = rect.left.coerceIn(0f, width)
    val top = rect.top.coerceIn(0f, height)
    val right = rect.right.coerceIn(left, width)
    val bottom = rect.bottom.coerceIn(top, height)
    return Rect(left, top, right, bottom)
}
