package com.guiaheartopia.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.ServiceCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.guiaheartopia.app.MainActivity
import com.guiaheartopia.app.R
import com.guiaheartopia.app.data.OverlayStore
import com.guiaheartopia.app.overlay.DraggableFrame
import com.guiaheartopia.app.overlay.EdgeHandle
import com.guiaheartopia.app.overlay.FloatingItemButton
import com.guiaheartopia.app.overlay.OverlayConfig
import com.guiaheartopia.app.overlay.OverlayItem
import com.guiaheartopia.app.overlay.OverlayKind
import com.guiaheartopia.app.overlay.OverlayPanel
import com.guiaheartopia.app.overlay.PanelFrame
import com.guiaheartopia.app.overlay.PanelNav
import com.guiaheartopia.app.overlay.TimerMath
import com.guiaheartopia.app.overlay.TimerRun
import com.guiaheartopia.app.overlay.clampPosition
import com.guiaheartopia.app.overlay.updateItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Overlay flotante estilo «gestor de juegos»:
 * - un tirador fino en el borde izquierdo (se arrastra en vertical) abre el panel;
 * - el panel trae un menú de herramientas; hoy «Ayuda de tiempo» (temporizadores y contadores);
 * - cada temporizador o contador es una ventana pequeña propia que se arrastra libremente.
 *
 * Cada elemento es una ventana `WRAP_CONTENT` independiente: así el resto de la pantalla sigue
 * recibiendo los toques del juego (la versión anterior usaba una ventana a pantalla completa).
 */
class FloatingOverlayService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val owner = ServiceLifecycleOwner()
    private lateinit var windowManager: WindowManager

    private val config = MutableStateFlow<OverlayConfig?>(null)
    private val runs = MutableStateFlow<Map<String, TimerRun>>(emptyMap())
    private val now = MutableStateFlow(SystemClock.elapsedRealtime())

    private var handle: OverlayWindow? = null
    private var panel: PanelFrame? = null
    private val itemWindows = mutableMapOf<String, OverlayWindow>()
    private var lastItems: Map<String, OverlayItem> = emptyMap()
    private var collectorsStarted = false

    private class OverlayWindow(val frame: DraggableFrame, val params: WindowManager.LayoutParams) {
        var dragging = false
        var dragStartX = 0
        var dragStartY = 0
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        owner.resume()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!startAsForeground()) return START_NOT_STICKY
        if (intent?.action == ACTION_STOP) {
            scope.launch {
                OverlayStore.setEnabled(this@FloatingOverlayService, false)
                stopSelf()
            }
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!collectorsStarted) {
            collectorsStarted = true
            startCollectors()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        closePanel()
        itemWindows.values.forEach { safeRemove(it.frame) }
        itemWindows.clear()
        handle?.let { safeRemove(it.frame) }
        handle = null
        scope.cancel()
        owner.destroy()
        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Al girar la pantalla, se devuelve todo lo que haya quedado fuera de vista.
        handle?.let { clampAndUpdate(it) }
        itemWindows.values.forEach { clampAndUpdate(it) }
    }

    // -----------------------------------------------------------------------------------------

    private fun startCollectors() {
        scope.launch {
            OverlayStore.observeEnabled(this@FloatingOverlayService).collect { enabled ->
                if (!enabled) stopSelf()
            }
        }
        scope.launch {
            OverlayStore.observeConfig(this@FloatingOverlayService).collect { cfg ->
                config.value = cfg
                reconcile(cfg)
            }
        }
        scope.launch {
            runs.collectLatest { map ->
                while (true) {
                    val t = SystemClock.elapsedRealtime()
                    now.value = t
                    checkExpired(t)
                    if (map.values.none { it.running || it.alertUntil > t }) break
                    delay(TICK_MS)
                }
            }
        }
    }

    private fun startAsForeground(): Boolean = try {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(),
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0,
        )
        true
    } catch (e: Exception) {
        // Android puede negar el inicio en segundo plano (p. ej. al reiniciar el servicio).
        Log.w(TAG, "No se pudo iniciar el servicio en primer plano", e)
        stopSelf()
        false
    }

    private fun reconcile(cfg: OverlayConfig) {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        ensureHandle(cfg)

        // Si cambió el modo o la duración de un temporizador, su cuenta vuelve a cero.
        val changed = cfg.items.filter { item ->
            val old = lastItems[item.id]
            old != null && (old.kind != item.kind || old.countDown != item.countDown || old.durationSec != item.durationSec)
        }.map { it.id }.toSet()
        val ids = cfg.items.map { it.id }.toSet()
        lastItems = cfg.items.associateBy { it.id }
        val currentRuns = runs.value
        val cleaned = currentRuns.filterKeys { it in ids && it !in changed }
        if (cleaned.size != currentRuns.size) runs.value = cleaned

        val visible = if (cfg.floatingEnabled) cfg.items else emptyList()
        val visibleIds = visible.map { it.id }.toSet()
        (itemWindows.keys - visibleIds).forEach { id -> itemWindows.remove(id)?.let { safeRemove(it.frame) } }
        visible.forEachIndexed { index, item ->
            val existing = itemWindows[item.id]
            if (existing == null) {
                addItemWindow(item, index)
            } else if (!existing.dragging && item.x >= 0 && item.y >= 0 &&
                (existing.params.x != item.x || existing.params.y != item.y)
            ) {
                existing.params.x = item.x
                existing.params.y = item.y
                clampAndUpdate(existing)
            }
        }
    }

    // ----------------------------------- Tirador --------------------------------------------

    private fun ensureHandle(cfg: OverlayConfig) {
        val current = handle
        if (current != null) {
            if (!current.dragging && cfg.handleY >= 0 && current.params.y != cfg.handleY) {
                current.params.y = cfg.handleY
                clampAndUpdate(current)
            }
            return
        }
        val frame = DraggableFrame(this, verticalOnly = true)
        frame.contentDescription = "Abrir panel de WikiFan"
        frame.addView(composeChild { EdgeHandle() })
        val params = smallWindowParams().apply {
            x = 0
            y = if (cfg.handleY >= 0) cfg.handleY else screenHeight() / 3
        }
        val window = OverlayWindow(frame, params)
        wireDrag(window) { _, y -> persist { it.copy(handleY = y) } }
        frame.onTap = { openPanel() }
        if (addWindow(frame, params)) handle = window
    }

    // ----------------------------------- Botones --------------------------------------------

    private fun addItemWindow(item: OverlayItem, index: Int) {
        val id = item.id
        val frame = DraggableFrame(this)
        frame.contentDescription = item.name
        frame.addView(
            composeChild {
                val cfg by config.collectAsState()
                val runMap by runs.collectAsState()
                val t by now.collectAsState()
                val current = cfg?.items?.firstOrNull { it.id == id }
                if (current != null) FloatingItemButton(current, runMap[id] ?: TimerRun(), t)
            },
        )
        val size = dp(BUTTON_DP)
        val params = smallWindowParams().apply {
            if (item.x >= 0 && item.y >= 0) {
                x = item.x
                y = item.y
            } else {
                x = screenWidth() - size - dp(24)
                y = screenHeight() / 5 + index * (size + dp(12))
            }
        }
        val window = OverlayWindow(frame, params)
        wireDrag(window) { x, y -> persist { cfg -> cfg.updateItem(id) { it.copy(x = x, y = y) } } }
        frame.onTap = { onItemTap(id, frame) }
        frame.onLongPress = { onItemLongPress(id, frame) }
        if (addWindow(frame, params)) {
            itemWindows[id] = window
            clampAndUpdate(window)
        }
    }

    private fun onItemTap(id: String, view: View) {
        val item = config.value?.items?.firstOrNull { it.id == id } ?: return
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        when (item.kind) {
            OverlayKind.CLICK -> persist { cfg -> cfg.updateItem(id) { it.copy(clicks = it.clicks + 1) } }
            OverlayKind.TIMER -> {
                val t = SystemClock.elapsedRealtime()
                now.value = t
                runs.value = runs.value + (id to TimerMath.toggle(runs.value[id] ?: TimerRun(), t))
            }
        }
    }

    private fun onItemLongPress(id: String, view: View) {
        val item = config.value?.items?.firstOrNull { it.id == id } ?: return
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        when (item.kind) {
            OverlayKind.CLICK -> persist { cfg -> cfg.updateItem(id) { it.copy(clicks = 0) } }
            OverlayKind.TIMER -> {
                now.value = SystemClock.elapsedRealtime()
                runs.value = runs.value + (id to TimerRun())
            }
        }
    }

    private fun checkExpired(t: Long) {
        val items = config.value?.items ?: return
        var map = runs.value
        var fired = false
        items.forEach { item ->
            val run = map[item.id] ?: return@forEach
            if (TimerMath.isExpired(item, run, t)) {
                map = map + (item.id to TimerMath.finish(item, t))
                fired = true
            }
        }
        if (fired) {
            runs.value = map
            vibrateAlarm()
        }
    }

    private fun vibrateAlarm() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300, 150, 500), -1))
        } catch (e: Exception) {
            Log.w(TAG, "Sin vibración", e)
        }
    }

    // ------------------------------------ Panel ---------------------------------------------

    private fun openPanel() {
        if (panel != null) return
        val nav = PanelNav()
        val frame = PanelFrame(this) { if (!nav.back()) closePanel() }
        frame.addView(
            composeChild {
                val cfg by config.collectAsState()
                cfg?.let { current ->
                    OverlayPanel(
                        nav = nav,
                        config = current,
                        onUpdate = { transform -> persist(transform) },
                        onClose = { closePanel() },
                        onStopOverlay = {
                            closePanel()
                            scope.launch { OverlayStore.setEnabled(this@FloatingOverlayService, false) }
                        },
                    )
                }
            },
        )
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            @Suppress("DEPRECATION")
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }
        if (addWindow(frame, params)) {
            panel = frame
            handle?.frame?.visibility = View.GONE
        }
    }

    private fun closePanel() {
        panel?.let { safeRemove(it) }
        panel = null
        handle?.frame?.visibility = View.VISIBLE
    }

    // ----------------------------------- Utilidades -----------------------------------------

    private fun persist(transform: (OverlayConfig) -> OverlayConfig) {
        scope.launch { OverlayStore.updateConfig(this@FloatingOverlayService, transform) }
    }

    private fun wireDrag(window: OverlayWindow, onEnd: (Int, Int) -> Unit) {
        window.frame.onDragStart = {
            window.dragging = true
            window.dragStartX = window.params.x
            window.dragStartY = window.params.y
        }
        window.frame.onDragBy = { dx, dy ->
            window.params.x = window.dragStartX + dx
            window.params.y = window.dragStartY + dy
            clampAndUpdate(window)
        }
        window.frame.onDragEnd = {
            window.dragging = false
            onEnd(window.params.x, window.params.y)
        }
    }

    private fun clampAndUpdate(window: OverlayWindow) {
        val w = window.frame.width.takeIf { it > 0 } ?: dp(BUTTON_DP)
        val h = window.frame.height.takeIf { it > 0 } ?: dp(BUTTON_DP)
        val (x, y) = clampPosition(window.params.x, window.params.y, w, h, screenWidth(), screenHeight())
        window.params.x = x
        window.params.y = y
        if (window.frame.isAttachedToWindow) {
            try {
                windowManager.updateViewLayout(window.frame, window.params)
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "Ventana ya retirada", e)
            }
        }
    }

    private fun composeChild(content: @androidx.compose.runtime.Composable () -> Unit): ComposeView =
        ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent(content)
        }

    /** Agrega una ventana con los tres «view tree owners» que Compose necesita fuera de una Activity. */
    private fun addWindow(root: ViewGroup, params: WindowManager.LayoutParams): Boolean {
        root.setViewTreeLifecycleOwner(owner)
        root.setViewTreeSavedStateRegistryOwner(owner)
        root.setViewTreeViewModelStoreOwner(owner)
        return try {
            windowManager.addView(root, params)
            true
        } catch (e: Exception) {
            // Permiso retirado o token inválido: se apaga limpio en vez de cerrarse la app.
            Log.w(TAG, "No se pudo mostrar el overlay", e)
            stopSelf()
            false
        }
    }

    private fun safeRemove(view: View) {
        try {
            if (view.isAttachedToWindow) windowManager.removeViewImmediate(view)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Vista ya retirada", e)
        }
    }

    private fun smallWindowParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT,
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun screenWidth() = resources.displayMetrics.widthPixels
    private fun screenHeight() = resources.displayMetrics.heightPixels
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun buildNotification(): Notification {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Overlay flotante", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Mantiene visibles los temporizadores y contadores flotantes"
            },
        )
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stop = PendingIntent.getService(
            this,
            1,
            Intent(this, FloatingOverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Overlay de WikiFan activo")
            .setContentText("Toca el borde izquierdo de la pantalla para abrir el panel.")
            .setSmallIcon(R.drawable.ic_overlay_notification)
            .setContentIntent(open)
            .addAction(Notification.Action.Builder(null, "Apagar", stop).build())
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val TAG = "WikiFanOverlay"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "overlay_service_channel"
        private const val ACTION_STOP = "com.guiaheartopia.app.overlay.APAGAR"
        private const val BUTTON_DP = 68
        private const val TICK_MS = 200L

        /** Inicia el servicio solo si hay permiso para mostrarse sobre otras apps. */
        fun start(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            try {
                context.startForegroundService(Intent(context, FloatingOverlayService::class.java))
            } catch (e: Exception) {
                Log.w(TAG, "No se pudo iniciar el overlay", e)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingOverlayService::class.java))
        }
    }
}
