package com.revisordiosas.app.floating

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.revisordiosas.app.MainActivity
import com.revisordiosas.app.R
import com.revisordiosas.app.data.AppState
import com.revisordiosas.app.data.TrackerActions
import com.revisordiosas.app.data.TrackerRepository
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.currentFragments
import com.revisordiosas.app.model.stats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Widget flotante real: una ventana TYPE_APPLICATION_OVERLAY pequeña, arrastrable
 * y colapsable que se superpone al juego sin ocupar la pantalla.
 *
 * Reutiliza la misma carrera y las mismas acciones que la app y el widget de
 * inicio. El panel se puede arrastrar desde la cabecera, colapsar a un rombo
 * (58 dp) y cerrar; la posición se recuerda entre sesiones.
 */
class FloatingWidgetService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var windowManager: WindowManager
    private lateinit var repo: TrackerRepository
    private lateinit var prefs: SharedPreferences
    private lateinit var panelView: View
    private lateinit var bubbleView: View
    private lateinit var dragArea: View
    private lateinit var bubbleTurn: TextView

    private var panelParams: WindowManager.LayoutParams? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelAdded = false
    private var bubbleAdded = false
    private var currentState = AppState()
    private var feedback: String? = null
    private var feedbackJob: Job? = null
    private var screenWidth = 0
    private var screenHeight = 0
    private var touchSlop = 0
    private var panelScale = 1f
    private var translucent = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        repo = TrackerRepository.get(this)
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        FloatingSettings.init(applicationContext)
        touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        refreshScreenSize()
        val appearance = FloatingSettings.state.value
        panelScale = effectiveScale(appearance.size)
        translucent = appearance.translucent

        bubbleView = LayoutInflater.from(this).inflate(R.layout.floating_bubble, null)
        bubbleTurn = bubbleView.findViewById(R.id.txt_bubble_turn)
        bindBubbleTouch()

        createPanelView()

        _running.value = true
        scope.launch {
            repo.state.collect { state ->
                currentState = state
                render()
            }
        }
        scope.launch {
            FloatingSettings.state.collect { settings ->
                val newScale = effectiveScale(settings.size)
                val scaleChanged = abs(newScale - panelScale) > 0.001f
                val transparencyChanged = settings.translucent != translucent
                panelScale = newScale
                translucent = settings.translucent
                if (scaleChanged) {
                    rebuildPanel()
                } else if (transparencyChanged) {
                    applyTranslucency()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopFloating()
            return START_NOT_STICKY
        }
        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        if (!Settings.canDrawOverlays(this)) {
            stopFloating()
            return START_NOT_STICKY
        }
        ensureOverlay()
        return START_NOT_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshScreenSize()
        val newScale = effectiveScale(FloatingSettings.state.value.size)
        if (abs(newScale - panelScale) > 0.001f) {
            panelScale = newScale
            rebuildPanel()
        } else if (panelAdded) {
            panelParams?.let { params ->
                params.width = panelWidthPx()
                params.x = clampX(params.x, panelView.width)
                params.y = clampY(params.y, panelView.height)
                runCatching { windowManager.updateViewLayout(panelView, params) }
            }
        }
        if (bubbleAdded) {
            bubbleParams?.let { params ->
                params.x = clampX(params.x, bubbleView.width)
                params.y = clampY(params.y, bubbleView.height)
                runCatching { windowManager.updateViewLayout(bubbleView, params) }
            }
        }
    }

    override fun onDestroy() {
        feedbackJob?.cancel()
        removePanel()
        removeBubble()
        scope.cancel()
        _running.value = false
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ---------------------------------------------------------------- overlay

    private fun ensureOverlay() {
        if (!panelAdded && !bubbleAdded) showPanel()
    }

    private fun showPanel() {
        if (!Settings.canDrawOverlays(this)) return
        if (panelAdded) return
        removeBubble()
        val params = panelParams ?: newPanelParams().also { panelParams = it }
        params.width = panelWidthPx()
        params.x = clampX(params.x, panelView.width)
        params.y = clampY(params.y, panelView.height)
        try {
            windowManager.addView(panelView, params)
            panelAdded = true
            panelView.post {
                if (panelAdded) {
                    params.x = clampX(params.x, panelView.width)
                    params.y = clampY(params.y, panelView.height)
                    runCatching { windowManager.updateViewLayout(panelView, params) }
                }
            }
            render()
        } catch (_: Exception) {
            panelAdded = false
            stopSelf()
        }
    }

    private fun removePanel() {
        if (!panelAdded) return
        runCatching { windowManager.removeView(panelView) }
        panelAdded = false
    }

    private fun showBubble() {
        if (!Settings.canDrawOverlays(this)) return
        if (bubbleAdded) return
        removePanel()
        val params = bubbleParams ?: newBubbleParams().also { bubbleParams = it }
        params.x = clampX(params.x, bubbleView.width)
        params.y = clampY(params.y, bubbleView.height)
        try {
            windowManager.addView(bubbleView, params)
            bubbleAdded = true
            bubbleView.post {
                if (bubbleAdded) {
                    params.x = clampX(params.x, bubbleView.width)
                    params.y = clampY(params.y, bubbleView.height)
                    runCatching { windowManager.updateViewLayout(bubbleView, params) }
                }
            }
            render()
        } catch (_: Exception) {
            bubbleAdded = false
            stopSelf()
        }
    }

    private fun removeBubble() {
        if (!bubbleAdded) return
        runCatching { windowManager.removeView(bubbleView) }
        bubbleAdded = false
    }

    private fun newPanelParams(): WindowManager.LayoutParams {
        val params = WindowManager.LayoutParams(
            panelWidthPx(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = prefs.getInt(KEY_PANEL_X, dp(10))
        params.y = prefs.getInt(KEY_PANEL_Y, dp(120))
        return params
    }

    private fun newBubbleParams(): WindowManager.LayoutParams {
        val params = WindowManager.LayoutParams(
            dp(58),
            dp(58),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = prefs.getInt(KEY_BUBBLE_X, dp(12))
        params.y = prefs.getInt(KEY_BUBBLE_Y, dp(140))
        return params
    }

    private fun effectiveScale(size: FloatingSize): Float {
        val baseWidth = dp(320).coerceAtLeast(1)
        val maxWidth = (screenWidth - dp(24)).coerceAtLeast(dp(200))
        return size.scale
            .coerceAtMost(maxWidth.toFloat() / baseWidth.toFloat())
            .coerceAtLeast(0.55f)
    }

    private fun panelWidthPx(): Int = (dp(320) * panelScale).roundToInt()

    /**
     * Contexto con la densidad multiplicada por [scale] para inflar el panel:
     * así se escalan a la vez anchos, altos, paddings y textos (sp/dp) sin
     * duplicar layouts. La burbuja se infla con la densidad normal (58 dp fijos).
     */
    private fun scaledContext(scale: Float): Context {
        if (abs(scale - 1f) < 0.001f) return this
        val config = Configuration(resources.configuration)
        config.densityDpi = (config.densityDpi * scale).roundToInt().coerceAtLeast(72)
        return createConfigurationContext(config)
    }

    private fun createPanelView() {
        panelView = LayoutInflater.from(scaledContext(panelScale)).inflate(R.layout.floating_panel, null)
        dragArea = panelView.findViewById(R.id.floating_drag_area)
        bindPanelActions()
        bindPanelDrag()
        render()
    }

    /** Recrea el panel con la nueva escala conservando posición y estado. */
    private fun rebuildPanel() {
        val wasAdded = panelAdded
        removePanel()
        createPanelView()
        panelParams?.let { it.width = panelWidthPx() }
        if (wasAdded) showPanel()
    }

    private fun refreshScreenSize() {
        val metrics = resources.displayMetrics
        screenWidth = metrics.widthPixels
        screenHeight = metrics.heightPixels
    }

    private fun clampX(x: Int, viewWidth: Int): Int {
        val maxX = max(0, screenWidth - (if (viewWidth > 0) viewWidth else dp(240)))
        return x.coerceIn(0, maxX)
    }

    private fun clampY(y: Int, viewHeight: Int): Int {
        val maxY = max(0, screenHeight - (if (viewHeight > 0) viewHeight else dp(160)))
        return y.coerceIn(0, maxY)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    // ------------------------------------------------------------------ views

    private fun bindPanelActions() {
        panelView.findViewById<View>(R.id.btn_start).setOnClickListener {
            runAction { TrackerActions.startNewRun(repo) }
        }
        panelView.findViewById<View>(R.id.btn_next).setOnClickListener {
            runAction { TrackerActions.nextTurn(repo) }
        }
        panelView.findViewById<View>(R.id.btn_double_training).setOnClickListener {
            runAction { TrackerActions.toggleDouble(repo, DoubleSource.TRAINING) }
        }
        panelView.findViewById<View>(R.id.btn_double_race).setOnClickListener {
            runAction { TrackerActions.toggleDouble(repo, DoubleSource.RACE) }
        }
        panelView.findViewById<View>(R.id.btn_goddess_blue).setOnClickListener {
            runAction { TrackerActions.toggleGoddess(repo, Goddess.BLUE) }
        }
        panelView.findViewById<View>(R.id.btn_goddess_red).setOnClickListener {
            runAction { TrackerActions.toggleGoddess(repo, Goddess.RED) }
        }
        panelView.findViewById<View>(R.id.btn_goddess_yellow).setOnClickListener {
            runAction { TrackerActions.toggleGoddess(repo, Goddess.YELLOW) }
        }
        panelView.findViewById<View>(R.id.btn_ready).setOnClickListener {
            runAction { TrackerActions.readyInfo(repo) }
        }
        panelView.findViewById<View>(R.id.btn_collapse).setOnClickListener {
            savePanelPosition()
            collapseToBubble()
        }
        panelView.findViewById<View>(R.id.btn_close).setOnClickListener {
            stopFloating()
        }
    }

    private fun runAction(block: () -> String) {
        showFeedback(block())
    }

    private fun collapseToBubble() {
        val current = panelParams
        if (current != null) {
            val params = bubbleParams ?: newBubbleParams().also { bubbleParams = it }
            params.x = clampX(current.x, dp(58))
            params.y = clampY(current.y, dp(58))
            prefs.edit().putInt(KEY_BUBBLE_X, params.x).putInt(KEY_BUBBLE_Y, params.y).apply()
        }
        removePanel()
        showBubble()
    }

    private fun expandFromBubble() {
        removeBubble()
        showPanel()
    }

    private fun bindPanelDrag() {
        var initialX = 0
        var initialY = 0
        var downRawX = 0f
        var downRawY = 0f
        var moved = false
        dragArea.setOnTouchListener { _, event ->
            val params = panelParams ?: return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (abs(dx) > 0 || abs(dy) > 0) moved = true
                    params.x = clampX(initialX + dx, panelView.width)
                    params.y = clampY(initialY + dy, panelView.height)
                    if (panelAdded) runCatching { windowManager.updateViewLayout(panelView, params) }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (moved) savePanelPosition()
                    true
                }

                else -> false
            }
        }
    }

    private fun bindBubbleTouch() {
        var initialX = 0
        var initialY = 0
        var downRawX = 0f
        var downRawY = 0f
        var moved = false
        bubbleView.setOnTouchListener { _, event ->
            val params = bubbleParams ?: return@setOnTouchListener true
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (!moved && (abs(dx) > touchSlop || abs(dy) > touchSlop)) moved = true
                    if (moved) {
                        params.x = clampX(initialX + dx, bubbleView.width)
                        params.y = clampY(initialY + dy, bubbleView.height)
                        if (bubbleAdded) runCatching { windowManager.updateViewLayout(bubbleView, params) }
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (moved) {
                        prefs.edit().putInt(KEY_BUBBLE_X, params.x).putInt(KEY_BUBBLE_Y, params.y).apply()
                    } else {
                        expandFromBubble()
                    }
                    true
                }

                MotionEvent.ACTION_CANCEL -> true
                else -> false
            }
        }
    }

    private fun savePanelPosition() {
        val params = panelParams ?: return
        prefs.edit().putInt(KEY_PANEL_X, params.x).putInt(KEY_PANEL_Y, params.y).apply()
    }

    // ---------------------------------------------------------------- render

    private fun showFeedback(message: String) {
        feedback = message
        feedbackJob?.cancel()
        feedbackJob = scope.launch {
            delay(FEEDBACK_MS)
            if (feedback == message) {
                feedback = null
                render()
            }
        }
        render()
    }

    private fun render() {
        val current = currentState.current
        val marks = current?.currentMarks
        val info = current?.currentFragments()
        val turnText = when {
            current == null -> "Sin carrera"
            current.isAtFinal -> "Final · ${Grandmasters.TOTAL_TURNS} / ${Grandmasters.TOTAL_TURNS}"
            else -> "Turno ${current.turn} / ${Grandmasters.TOTAL_TURNS}"
        }
        val summary = when {
            feedback != null -> feedback ?: ""
            current == null -> "78 turnos · 3 diosas · pulsa Iniciar"
            else -> {
                val stats = current.stats()
                "Rombos ${info?.after ?: 0}/8 · x2 ${stats.doubleTurns} · Diosas ${stats.goddessActivations} · Listas ${stats.readyUnusedTurns}"
            }
        }
        val text = getColor(R.color.widget_text)
        val muted = getColor(R.color.widget_muted)
        val gold = getColor(R.color.widget_gold)
        val dark = getColor(R.color.widget_dark_text)
        val disabled = getColor(R.color.widget_disabled_text)

        panelView.findViewById<TextView>(R.id.txt_turn).text = turnText
        panelView.findViewById<TextView>(R.id.txt_turn).setTextColor(text)
        panelView.findViewById<TextView>(R.id.txt_feedback).text = summary
        panelView.findViewById<TextView>(R.id.txt_feedback).setTextColor(if (feedback != null) gold else muted)

        styleButton(
            R.id.btn_start,
            label = getString(R.string.widget_start),
            background = R.drawable.widget_btn_primary,
            textColor = text,
        )
        styleButton(
            R.id.btn_next,
            label = if (current?.isAtFinal == true) "Final" else getString(R.string.widget_next),
            background = if (current != null && !current.isAtFinal) R.drawable.widget_btn_accent else R.drawable.widget_btn_disabled,
            textColor = if (current != null && !current.isAtFinal) text else disabled,
        )
        val canDouble = current != null && info?.canDouble == true
        styleButton(
            R.id.btn_double_training,
            label = getString(R.string.widget_double_training),
            background = when {
                marks?.doubleSource == DoubleSource.TRAINING -> R.drawable.widget_btn_gold
                !canDouble -> R.drawable.widget_btn_disabled
                else -> R.drawable.widget_btn_bg
            },
            textColor = when {
                marks?.doubleSource == DoubleSource.TRAINING -> dark
                !canDouble -> disabled
                else -> text
            },
        )
        styleButton(
            R.id.btn_double_race,
            label = getString(R.string.widget_double_race),
            background = when {
                marks?.doubleSource == DoubleSource.RACE -> R.drawable.widget_btn_gold
                !canDouble -> R.drawable.widget_btn_disabled
                else -> R.drawable.widget_btn_bg
            },
            textColor = when {
                marks?.doubleSource == DoubleSource.RACE -> dark
                !canDouble -> disabled
                else -> text
            },
        )
        val canActivate = current != null && info?.canActivate == true
        styleGoddessButton(
            R.id.btn_goddess_blue, Goddess.BLUE, R.string.widget_goddess_blue, R.drawable.widget_btn_blue,
            marks?.goddess, current != null, canActivate, text, dark, disabled,
        )
        styleGoddessButton(
            R.id.btn_goddess_red, Goddess.RED, R.string.widget_goddess_red, R.drawable.widget_btn_red,
            marks?.goddess, current != null, canActivate, text, dark, disabled,
        )
        styleGoddessButton(
            R.id.btn_goddess_yellow, Goddess.YELLOW, R.string.widget_goddess_yellow, R.drawable.widget_btn_yellow,
            marks?.goddess, current != null, canActivate, text, dark, disabled,
        )
        val readyActive = info?.waiting == true
        styleButton(
            R.id.btn_ready,
            label = getString(R.string.widget_ready),
            background = if (readyActive) R.drawable.widget_btn_teal else R.drawable.widget_btn_disabled,
            textColor = if (readyActive) dark else disabled,
        )

        bubbleTurn.text = current?.turn?.toString() ?: "–"
        bubbleView.contentDescription = when {
            current == null -> "Abrir widget flotante · sin carrera"
            else -> "Abrir widget flotante · turno ${current.turn} de 78"
        }
        applyTranslucency()
    }

    /**
     * Modo translúcido: el fondo del panel y los fondos de los botones bajan su
     * opacidad para dejar ver el juego, mientras el texto sigue nítido. Se
     * reaplica tras cada render porque los estilos cambian los backgrounds.
     */
    private fun applyTranslucency() {
        val panelBgAlpha = if (translucent) 150 else 255
        val controlAlpha = if (translucent) 205 else 255
        setBackgroundAlpha(panelView, panelBgAlpha)
        intArrayOf(
            R.id.btn_start, R.id.btn_next, R.id.btn_double_training, R.id.btn_double_race,
            R.id.btn_goddess_blue, R.id.btn_goddess_red, R.id.btn_goddess_yellow, R.id.btn_ready,
            R.id.btn_collapse, R.id.btn_close,
        ).forEach { id -> panelView.findViewById<View>(id)?.let { setBackgroundAlpha(it, controlAlpha) } }
        setBackgroundAlpha(bubbleView, if (translucent) 215 else 255)
    }

    private fun setBackgroundAlpha(view: View, alpha: Int) {
        val drawable = view.background ?: return
        val mutated = drawable.mutate()
        mutated.alpha = alpha
        if (mutated !== drawable) view.background = mutated
    }

    private fun styleGoddessButton(
        id: Int,
        goddess: Goddess,
        labelRes: Int,
        activeBackground: Int,
        activeGoddess: Goddess?,
        hasRun: Boolean,
        canActivate: Boolean,
        textColor: Int,
        darkText: Int,
        disabledText: Int,
    ) {
        val active = activeGoddess == goddess
        val available = hasRun && canActivate
        styleButton(
            id,
            label = getString(labelRes),
            background = when {
                active -> activeBackground
                !available -> R.drawable.widget_btn_disabled
                else -> R.drawable.widget_btn_bg
            },
            textColor = when {
                active -> darkText
                !available -> disabledText
                else -> textColor
            },
        )
    }

    private fun styleButton(id: Int, label: String, background: Int, textColor: Int) {
        val view = panelView.findViewById<TextView>(id)
        view.text = label
        view.setBackgroundResource(background)
        view.setTextColor(textColor)
    }

    // ----------------------------------------------------------- notification

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.floating_notification_channel),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.floating_notification_text)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            20,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stop = PendingIntent.getService(
            this,
            21,
            Intent(this, FloatingWidgetService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.floating_notification_title))
            .setContentText(getString(R.string.floating_notification_text))
            .setContentIntent(openApp)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, getString(R.string.floating_notification_stop), stop)
            .build()
    }

    private fun stopFloating() {
        feedbackJob?.cancel()
        removePanel()
        removeBubble()
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    companion object {
        const val ACTION_STOP = "com.revisordiosas.app.action.STOP_FLOATING"

        private const val CHANNEL_ID = "revisora_floating"
        private const val NOTIFICATION_ID = 4101
        private const val PREFS_NAME = "revisora_floating"
        private const val KEY_PANEL_X = "panel_x"
        private const val KEY_PANEL_Y = "panel_y"
        private const val KEY_BUBBLE_X = "bubble_x"
        private const val KEY_BUBBLE_Y = "bubble_y"
        private const val FEEDBACK_MS = 2_800L

        private val _running = MutableStateFlow(false)
        val running: StateFlow<Boolean> = _running.asStateFlow()

        fun start(context: Context) {
            val app = context.applicationContext
            ContextCompat.startForegroundService(app, Intent(app, FloatingWidgetService::class.java))
        }

        fun stop(context: Context) {
            val app = context.applicationContext
            app.stopService(Intent(app, FloatingWidgetService::class.java))
        }
    }
}
