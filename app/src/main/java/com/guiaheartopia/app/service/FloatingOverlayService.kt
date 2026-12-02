package com.guiaheartopia.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.setViewTreeLifecycleOwner
import com.guiaheartopia.app.MainActivity
import com.guiaheartopia.app.R
import com.guiaheartopia.app.data.CounterType
import com.guiaheartopia.app.data.OverlayStore
import com.guiaheartopia.app.data.CounterInfo
import com.guiaheartopia.app.overlay.OverlayRoot
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

/**
 * Foreground Service que mantiene el overlay flotante persistente (Game Dashboard style).
 * Sobrevive al cierre de la app. El handle lateral está siempre visible y el panel se expande al tocarlo.
 */
class FloatingOverlayService : Service() {

    private val scope = CoroutineScope(Job() + Dispatchers.Main.immediate)
    private val lifecycleOwner = ServiceLifecycleOwner()

    private lateinit var windowManager: WindowManager
    private lateinit var composeView: ComposeView

    private var handleParams: WindowManager.LayoutParams? = null
    private var panelParams: WindowManager.LayoutParams? = null

    private var isPanelExpanded = false
    private var handleView: View? = null
    private var panelView: View? = null

    private var overlayEnabled = false
    private var counters: List<CounterInfo> = emptyList()

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        buildComposeView()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            OVERLAY_NOTIFICATION_ID,
            buildNotification()
        )

        scope.launch {
            OverlayStore.observeEnabled(this@FloatingOverlayService).collect { enabled ->
                overlayEnabled = enabled
                if (enabled) {
                    ensureOverlayVisible()
                } else {
                    removeOverlay()
                }
            }
        }

        scope.launch {
            OverlayStore.observeCounters(this@FloatingOverlayService).collect { list ->
                counters = list
                recomposeOverlay()
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        removeOverlay()
        lifecycleOwner.destroy()
        scope.coroutineContext[Job]?.cancel()
        super.onDestroy()
    }

    private fun buildComposeView() {
        composeView = ComposeView(this)
        // ComposeView en un Service no tiene ViewTreeLifecycleOwner por defecto.
        // Sin esto, `setContent` lanza IllegalStateException: ViewTreeLifecycleOwner not found.
        composeView.setViewTreeLifecycleOwner(lifecycleOwner)
        lifecycleOwner.resume()
    }

    private fun recomposeOverlay() {
        composeView.setContent {
            OverlayRoot(
                counters = counters,
                onCounterValueChanged = { id, newValue ->
                    scope.launch {
                        val updated = counters.map {
                            if (it.id == id) it.copy(value = newValue) else it
                        }
                        OverlayStore.saveCounters(this@FloatingOverlayService, updated)
                    }
                },
                onCounterRemoved = { id ->
                    scope.launch {
                        OverlayStore.removeCounter(this@FloatingOverlayService, id)
                    }
                },
                onAddCounter = { type ->
                    scope.launch {
                        val newCounter = CounterInfo(
                            id = java.util.UUID.randomUUID().toString(),
                            type = type,
                            value = 0,
                            timerRunning = false,
                            timerCountDown = false,
                            positionX = 0f,
                            positionY = 0f,
                            visible = true,
                            label = when (type) {
                                CounterType.CLICK -> "Clics"
                                CounterType.TIMER -> "Tiempo"
                            }
                        )
                        OverlayStore.addCounter(this@FloatingOverlayService, newCounter)
                    }
                },
                onHandleClick = {
                    isPanelExpanded = !isPanelExpanded
                    ensureOverlayVisible()
                },
                isPanelExpanded = isPanelExpanded,
                onPanelExpandedChange = { isPanelExpanded = it },
                onSavePosition = { id, x, y ->
                    scope.launch {
                        val updated = counters.map {
                            if (it.id == id) it.copy(positionX = x, positionY = y) else it
                        }
                        OverlayStore.saveCounters(this@FloatingOverlayService, updated)
                    }
                },
            )
        }
    }

    private fun ensureOverlayVisible() {
        if (!overlayEnabled) return
        addHandleView()
        if (isPanelExpanded) {
            addPanelView()
        } else {
            removePanelView()
        }
    }

    private fun removeOverlay() {
        removePanelView()
        removeHandleView()
    }

    private fun addHandleView() {
        if (handleView != null) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
        params.x = 0
        params.y = 0
        params.width = dpToPx(56f)
        params.height = dpToPx(56f)

        handleView = composeView
        windowManager.addView(handleView!!, params)
        handleParams = params
    }

    private fun removeHandleView() {
        handleView?.let { windowManager.removeView(it) }
        handleView = null
        handleParams = null
    }

    private fun addPanelView() {
        if (panelView != null) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
        params.x = -280
        params.y = 0
        params.width = dpToPx(260f)
        params.height = dpToPx(420f)

        panelView = composeView
        windowManager.addView(panelView!!, params)
        panelParams = params
    }

    private fun removePanelView() {
        panelView?.let { windowManager.removeView(it) }
        panelView = null
        panelParams = null
    }

    private fun dpToPx(dp: Float): Int {
        val metrics = resources.displayMetrics
        return (dp * metrics.density + 0.5f).toInt()
    }

    private fun buildNotification(): Notification {
        val channelId = "overlay_service_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Overlay flotante",
                android.app.NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "Mantiene los contadores flotantes activos"
            (getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager)
                .createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return Notification.Builder(this, channelId)
            .setContentTitle("Overlay activo")
            .setContentText("Los contadores flotantes están visibles")
            .setSmallIcon(R.drawable.ic_overlay_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(Notification.PRIORITY_LOW)
            .build()
    }

    companion object {
        private const val OVERLAY_NOTIFICATION_ID = 1001
    }
}
