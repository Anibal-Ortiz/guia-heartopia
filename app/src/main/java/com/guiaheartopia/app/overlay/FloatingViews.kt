package com.guiaheartopia.app.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/**
 * Contenedor que maneja todo el toque de una ventana flotante con coordenadas de pantalla
 * (rawX/rawY), así arrastrar no tiembla aunque la ventana se mueva bajo el dedo.
 * El contenido Compose hijo solo dibuja.
 */
@SuppressLint("ViewConstructor")
class DraggableFrame(
    context: Context,
    private val verticalOnly: Boolean = false,
) : FrameLayout(context) {

    var onTap: () -> Unit = {}
    var onLongPress: () -> Unit = {}
    var onDragStart: () -> Unit = {}
    var onDragBy: (dx: Int, dy: Int) -> Unit = { _, _ -> }
    var onDragEnd: () -> Unit = {}

    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()
    private var downX = 0f
    private var downY = 0f
    private var dragging = false
    private var longPressed = false
    private val longPressRunnable = Runnable {
        if (!dragging) {
            longPressed = true
            onLongPress()
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean = true

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                dragging = false
                longPressed = false
                postDelayed(longPressRunnable, longPressTimeout)
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - downX
                val dy = event.rawY - downY
                if (!dragging && !longPressed && (abs(if (verticalOnly) 0f else dx) > slop || abs(dy) > slop)) {
                    dragging = true
                    removeCallbacks(longPressRunnable)
                    onDragStart()
                }
                if (dragging) onDragBy(if (verticalOnly) 0 else dx.toInt(), dy.toInt())
            }
            MotionEvent.ACTION_UP -> {
                removeCallbacks(longPressRunnable)
                when {
                    dragging -> onDragEnd()
                    !longPressed -> performClick()
                }
                dragging = false
            }
            MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(longPressRunnable)
                if (dragging) onDragEnd()
                dragging = false
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        onTap()
        return true
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(longPressRunnable)
        super.onDetachedFromWindow()
    }
}

/** Raíz del panel: entrega la tecla Atrás al servicio (no hay Activity que la reciba). */
@SuppressLint("ViewConstructor")
class PanelFrame(context: Context, private val onBack: () -> Unit) : FrameLayout(context) {
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_UP) onBack()
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}

/** Tirador fino y translúcido del borde izquierdo. */
@Composable
fun EdgeHandle() {
    Box(Modifier.size(width = 22.dp, height = 72.dp), contentAlignment = Alignment.CenterStart) {
        Box(
            Modifier
                .padding(start = 3.dp)
                .size(width = 6.dp, height = 64.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(OverlayColors.Handle)
                .border(0.5.dp, OverlayColors.HandleBorder, RoundedCornerShape(3.dp)),
        )
    }
}

/** Botón flotante cuadrado de un temporizador o contador. */
@Composable
fun FloatingItemButton(item: OverlayItem, run: TimerRun, now: Long) {
    val alerting = run.alertUntil > now
    val flash = if (alerting) {
        val transition = rememberInfiniteTransition(label = "alerta")
        transition.animateFloat(1f, 0.25f, infiniteRepeatable(tween(300), RepeatMode.Reverse), label = "parpadeo").value
    } else {
        1f
    }
    val border = when {
        alerting || (run.finished && item.countDown) -> OverlayColors.Coral
        run.running -> OverlayColors.Cyan
        else -> OverlayColors.FloatingBorder
    }
    Column(
        modifier = Modifier
            .size(68.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (alerting) OverlayColors.Coral.copy(alpha = 0.55f * flash + 0.2f) else OverlayColors.Floating)
            .border(1.5.dp, border, RoundedCornerShape(18.dp))
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (item.kind) {
            OverlayKind.CLICK -> {
                Text(
                    item.clicks.toString(),
                    color = Color.White,
                    fontFamily = TechTitleFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (item.clicks < 1000) 20.sp else 14.sp,
                    maxLines = 1,
                )
            }
            OverlayKind.TIMER -> {
                if (TimerMath.isIdle(run)) {
                    OverlayGlyph(if (item.countDown) OverlayIcon.REPLAY else OverlayIcon.PLAY, Color.White, 26.dp)
                } else {
                    val text = TimerMath.format(TimerMath.displaySeconds(item, run, now))
                    Text(
                        text,
                        color = when {
                            run.finished -> OverlayColors.Coral.copy(alpha = flash)
                            run.running -> OverlayColors.Cyan
                            else -> Color.White
                        },
                        fontFamily = TechTitleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        modifier = Modifier.alpha(if (alerting) flash.coerceAtLeast(0.6f) else 1f),
                    )
                    if (!run.running && !run.finished) {
                        Spacer(Modifier.height(1.dp))
                        OverlayGlyph(OverlayIcon.PAUSE, OverlayColors.TextMuted, 10.dp)
                    }
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            item.displayName(),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(60.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}
