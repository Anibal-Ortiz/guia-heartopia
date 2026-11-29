package com.guiaheartopia.app.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.guiaheartopia.app.data.RightEdgeOverlayStore
import com.guiaheartopia.app.domain.CounterWidget
import com.guiaheartopia.app.domain.OverlayWidget
import com.guiaheartopia.app.domain.TimerMode
import com.guiaheartopia.app.domain.TimerWidget
import com.guiaheartopia.app.domain.resetOverlayRuntime
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class OverlayController(
    context: Context,
    private val serviceContext: Service,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val windowManager = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val density = appContext.resources.displayMetrics.density

    val widgets = mutableStateListOf<OverlayWidget>()

    /** Panel principal abierto (menú con "Ayuda de tiempo"). */
    var menuOpen by mutableStateOf(false)
        private set
    /** Pantalla "Ayuda de tiempo" abierta. */
    var helpTimeOpen by mutableStateOf(false)
        private set
    /** Pantalla de agregar/editar widget abierta. */
    var addEditOpen by mutableStateOf(false)
        private set
    /** Widget que se está editando (null si es agregar nuevo). */
    var editingWidgetId by mutableStateOf<String?>(null)
        private set
    /** Toggle "Temporizador flotante". */
    var timerFloatingEnabled by mutableStateOf(true)
        private set

    private var started = false
    private var handleView: ComposeView? = null
    private var menuView: ComposeView? = null
    private var helpView: ComposeView? = null
    private var editorView: ComposeView? = null
    private val widgetViews = mutableMapOf<String, ComposeView>()
    private val lifecycleOwners = mutableMapOf<String, OverlayLifecycleOwner>()

    fun start() {
        if (started) return
        if (!Settings.canDrawOverlays(appContext)) return
        started = true
        menuOpen = false
        helpTimeOpen = false
        addEditOpen = false
        editingWidgetId = null
        timerFloatingEnabled = true
        scope.launch {
            val saved = RightEdgeOverlayStore.load(appContext)
            widgets.clear()
            widgets.addAll(saved)
            addHandle()
            render()
        }
    }

    fun destroy() {
        started = false
        menuOpen = false
        helpTimeOpen = false
        addEditOpen = false
        editingWidgetId = null
        removeOverlay(handleView, HANDLE_KEY)
        handleView = null
        removeOverlay(menuView, MENU_KEY)
        menuView = null
        removeOverlay(helpView, HELP_KEY)
        helpView = null
        removeOverlay(editorView, EDITOR_KEY)
        editorView = null
        widgetViews.keys.toList().forEach { id -> removeWidgetView(id) }
        widgetViews.clear()
        lifecycleOwners.clear()
        scope.cancel()
    }

    fun showHelpTime() {
        menuOpen = true
        helpTimeOpen = false
        addEditOpen = false
        editingWidgetId = null
        renderMenu()
        renderHelpTime()
        renderEditor()
    }

    fun openHelpTime() {
        menuOpen = false
        helpTimeOpen = true
        addEditOpen = false
        editingWidgetId = null
        renderMenu()
        renderHelpTime()
        renderEditor()
    }

    fun backToMenu() {
        menuOpen = true
        helpTimeOpen = false
        addEditOpen = false
        editingWidgetId = null
        renderMenu()
        renderHelpTime()
        renderEditor()
    }

    fun closeAll() {
        menuOpen = false
        helpTimeOpen = false
        addEditOpen = false
        editingWidgetId = null
        renderMenu()
        renderHelpTime()
        renderEditor()
    }

    fun startAddWidget() {
        editingWidgetId = null
        addEditOpen = true
        renderEditor()
    }

    fun finishAddWidget() {
        addEditOpen = false
        editingWidgetId = null
        renderEditor()
        renderHelpTime()
    }

    fun cancelAddWidget() {
        addEditOpen = false
        editingWidgetId = null
        renderEditor()
        renderHelpTime()
    }

    fun selectWidget(id: String) {
        editingWidgetId = id
        addEditOpen = true
        renderEditor()
    }

    fun setTimerFloating(enabled: Boolean) {
        timerFloatingEnabled = enabled
        renderHelpTime()
        renderWidgets()
        persist()
    }

    fun widgetById(id: String): OverlayWidget? = widgets.firstOrNull { it.id == id }

    fun addTimer(durationMillis: Long, mode: TimerMode) {
        val widget = TimerWidget(
            id = UUID.randomUUID().toString(),
            x = dp(16),
            y = dp(40 + widgets.size * 28),
            mode = mode,
            durationMillis = durationMillis.coerceAtLeast(1_000L),
        )
        widgets.add(widget)
        renderHelpTime()
        renderWidgets()
        persist()
    }

    fun incrementCounter(id: String) {
        val index = widgets.indexOfFirst { it.id == id }
        if (index < 0) return
        val widget = widgets[index] as? CounterWidget ?: return
        widgets[index] = widget.copy(count = widget.count + 1)
        persist()
    }

    fun toggleTimer(id: String) {
        val index = widgets.indexOfFirst { it.id == id }
        if (index < 0) return
        val widget = widgets[index] as? TimerWidget ?: return
        val now = System.currentTimeMillis()
        val updated = if (widget.running) {
            val startedAt = widget.startedAtMillis ?: now
            widget.copy(
                accumulatedMillis = widget.accumulatedMillis + (now - startedAt).coerceAtLeast(0L),
                startedAtMillis = null,
                running = false,
            )
        } else {
            widget.copy(startedAtMillis = now, running = true)
        }
        widgets[index] = normalizeTimer(updated, now)
        persist()
    }

    fun completeCountdown(id: String) {
        val index = widgets.indexOfFirst { it.id == id }
        if (index < 0) return
        val widget = widgets[index] as? TimerWidget ?: return
        if (widget.mode != TimerMode.COUNT_DOWN || !widget.running) return
        widgets[index] = widget.copy(
            accumulatedMillis = widget.durationMillis,
            startedAtMillis = null,
            running = false,
        )
        persist()
    }

    fun resetTimer(id: String) {
        val index = widgets.indexOfFirst { it.id == id }
        if (index < 0) return
        val widget = widgets[index] as? TimerWidget ?: return
        widgets[index] = widget.copy(accumulatedMillis = 0L, startedAtMillis = null, running = false)
        persist()
    }

    fun applyTimerDuration(id: String, durationMillis: Long, mode: TimerMode) {
        val index = widgets.indexOfFirst { it.id == id }
        if (index < 0) return
        val widget = widgets[index] as? TimerWidget ?: return
        widgets[index] = widget.copy(
            mode = mode,
            durationMillis = durationMillis.coerceAtLeast(1_000L),
            accumulatedMillis = 0L,
            startedAtMillis = null,
            running = false,
        )
        finishAddWidget()
    }

    fun removeWidget(id: String) {
        val index = widgets.indexOfFirst { it.id == id }
        if (index >= 0) widgets.removeAt(index)
        if (editingWidgetId == id) {
            editingWidgetId = null
            addEditOpen = false
        }
        removeWidgetView(id)
        renderHelpTime()
        renderWidgets()
        persist()
    }

    fun moveWidget(id: String, dx: Int, dy: Int) {
        val index = widgets.indexOfFirst { it.id == id }
        if (index < 0) return
        val widget = widgets[index]
        val updated = widget.withPosition(widget.x + dx, widget.y + dy)
        widgets[index] = updated
        updateWidgetViewLayout(updated)
    }

    fun persist() {
        val snapshot = widgets.toList()
        scope.launch {
            RightEdgeOverlayStore.save(appContext, snapshot)
        }
    }

    fun stopService() {
        appContext.stopService(Intent(appContext, OverlayService::class.java))
        serviceContext.stopSelf()
    }

    private fun render() {
        renderMenu()
        renderHelpTime()
        renderWidgets()
        renderEditor()
    }

    private fun renderMenu() {
        if (menuOpen && !helpTimeOpen && !addEditOpen) {
            if (menuView == null) {
                val view = createComposeView(
                    key = MENU_KEY,
                    width = dp(280),
                    height = WindowManager.LayoutParams.WRAP_CONTENT,
                    gravity = Gravity.END or Gravity.TOP,
                    x = 0,
                    y = dp(8),
                    flags = baseFlags(),
                )
                menuView = view
                view.setContent { OverlayTheme { OverlayMenu(this) } }
            }
        } else {
            removeOverlay(menuView, MENU_KEY)
            menuView = null
        }
    }

    private fun renderHelpTime() {
        if (helpTimeOpen && !addEditOpen) {
            if (helpView == null) {
                val view = createComposeView(
                    key = HELP_KEY,
                    width = dp(320),
                    height = WindowManager.LayoutParams.WRAP_CONTENT,
                    gravity = Gravity.CENTER,
                    x = 0,
                    y = 0,
                    flags = baseFlags(),
                )
                helpView = view
                view.setContent { OverlayTheme { HelpTimeScreen(this) } }
            }
        } else {
            removeOverlay(helpView, HELP_KEY)
            helpView = null
        }
    }

    private fun renderWidgets() {
        val ids = widgets.map { it.id }.toSet()
        widgetViews.keys.toList()
            .filterNot { it in ids }
            .forEach { id -> removeWidgetView(id) }

        widgets.forEach { widget ->
            val view = widgetViews[widget.id]
            if (view == null) {
                val created = createComposeView(
                    key = widgetKey(widget.id),
                    width = WindowManager.LayoutParams.WRAP_CONTENT,
                    height = WindowManager.LayoutParams.WRAP_CONTENT,
                    gravity = Gravity.TOP or Gravity.START,
                    x = widget.x,
                    y = widget.y,
                    flags = baseFlags(),
                )
                widgetViews[widget.id] = created
                created.setContent { WidgetContent(this, widget.id) }
            } else {
                updateWidgetViewLayout(widget)
            }
        }
    }

    private fun renderEditor() {
        if (!addEditOpen) {
            removeOverlay(editorView, EDITOR_KEY)
            editorView = null
            return
        }
        if (editorView == null) {
            val view = createComposeView(
                key = EDITOR_KEY,
                width = dp(300),
                height = WindowManager.LayoutParams.WRAP_CONTENT,
                gravity = Gravity.CENTER,
                x = 0,
                y = 0,
                flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            )
            editorView = view
            view.setContent { AddEditWidgetScreen(this) }
        } else {
            editorView?.setContent { AddEditWidgetScreen(this) }
        }
    }

    private fun addHandle() {
        if (handleView != null) return
        val view = createComposeView(
            key = HANDLE_KEY,
            width = dp(10),
            height = dp(96),
            gravity = Gravity.START or Gravity.CENTER_VERTICAL,
            x = 0,
            y = 0,
            flags = baseFlags(),
        )
        handleView = view
        view.setContent { OverlayTheme { EdgeHandle(this) } }
    }

    private fun createComposeView(
        key: String,
        width: Int,
        height: Int,
        gravity: Int,
        x: Int,
        y: Int,
        flags: Int,
    ): ComposeView {
        val view = ComposeView(appContext)
        view.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        val owner = OverlayLifecycleOwner()
        owner.onCreate()
        view.setViewTreeLifecycleOwner(owner)
        view.setViewTreeViewModelStoreOwner(owner)
        view.setViewTreeSavedStateRegistryOwner(owner)
        lifecycleOwners[key] = owner

        val params = WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT,
        )
        params.gravity = gravity
        params.x = x
        params.y = y
        windowManager.addView(view, params)
        return view
    }

    private fun updateWidgetViewLayout(widget: OverlayWidget) {
        val view = widgetViews[widget.id] ?: return
        val params = view.layoutParams as? WindowManager.LayoutParams ?: return
        params.x = widget.x
        params.y = widget.y
        windowManager.updateViewLayout(view, params)
    }

    private fun removeWidgetView(id: String) {
        val view = widgetViews.remove(id) ?: return
        removeOverlay(view, widgetKey(id))
    }

    private fun removeOverlay(view: View?, key: String) {
        if (view != null) {
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
                // La vista puede no estar añadida si el sistema la quitó.
            }
        }
        lifecycleOwners.remove(key)?.onDestroy()
    }

    private fun normalizeTimer(widget: TimerWidget, now: Long): TimerWidget {
        if (widget.mode == TimerMode.COUNT_DOWN && widget.running) {
            val elapsed = widget.accumulatedMillis +
                widget.startedAtMillis?.let { (now - it).coerceAtLeast(0L) }.orZero()
            if (elapsed >= widget.durationMillis) {
                return widget.copy(
                    accumulatedMillis = widget.durationMillis,
                    startedAtMillis = null,
                    running = false,
                )
            }
        }
        return widget
    }

    private fun Long?.orZero(): Long = this ?: 0L

    private fun baseFlags(): Int =
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

    private fun dp(value: Int): Int = (value * density).roundToInt()

    private fun widgetKey(id: String): String = "widget:$id"

    private companion object {
        const val HANDLE_KEY = "handle"
        const val MENU_KEY = "menu"
        const val HELP_KEY = "help_time"
        const val EDITOR_KEY = "widget_editor"
    }
}
