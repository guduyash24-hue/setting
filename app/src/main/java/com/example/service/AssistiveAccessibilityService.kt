package com.example.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.animation.DecelerateInterpolator
import com.example.MainActivity
import com.example.data.AssistiveConfigStore
import com.example.data.PersistedAssistiveConfig
import com.example.model.CustomGesture
import com.example.model.IosSettingsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Genuine Android AccessibilityService providing:
 * 1. System-wide iOS AssistiveTouch floating button (smooth drag + edge snap).
 * 2. Smooth radial quick-action menu + 3x3 Custom Gestures submenu with vector icons.
 * 3. Real Android Global Actions (Home, Notifications, Quick Settings, Lock Screen, Screenshot).
 * 4. Exact iOS Custom Gesture workflow across ANY app or game:
 *    Select Gesture -> Draggable Target Indicator -> Tap Indicator to Lock & Auto-Hide (100% Invisible)
 *    -> Synchronous window removal on tap + 10ms micro-delay -> Pass-through click on underlying button
 *    + fast smooth quadratic-Bezier replay of exact recorded path & direction.
 */
class AssistiveAccessibilityService : AccessibilityService() {

    companion object {
        const val EXTRA_OPEN_NEW_GESTURE = "extra_open_new_gesture"

        private val _isRunningFlow = MutableStateFlow(false)
        val isRunningFlow: StateFlow<Boolean> = _isRunningFlow.asStateFlow()

        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        var instance: AssistiveAccessibilityService? = null
            private set
    }

    private lateinit var wm: WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var config: PersistedAssistiveConfig = defaultPersistedConfig()

    private var buttonView: AssistiveButtonView? = null
    private var buttonParams: WindowManager.LayoutParams? = null
    private var snapAnimator: ValueAnimator? = null

    private var menuView: AssistiveMenuOverlayView? = null

    private var targetView: GestureTargetView? = null
    private var targetParams: WindowManager.LayoutParams? = null
    private var targetAttached: Boolean = false
    private var targetSizePxCached: Int = 0
    private var armedGesture: CustomGesture? = null
    private var isTargetLocked: Boolean = false
    private var lockedAnchorX: Float = 0f
    private var lockedAnchorY: Float = 0f
    private var isDispatchingGesture: Boolean = false
    private var physicalFingerDown: Boolean = false
    private var gestureTriggeredForCurrentTouch: Boolean = false
    private var lastTouchRawX: Float = 0f
    private var lastTouchRawY: Float = 0f
    private var dispatchStartUptimeMs: Long = 0L
    private var retryCountForCurrentTap: Int = 0
    private var dispatchDelayRunnable: Runnable? = null
    private var holdFallbackRunnable: Runnable? = null
    private var dispatchSafetyRunnable: Runnable? = null

    private val idleDimRunnable = Runnable {
        buttonView?.animate()?.alpha(config.idleOpacity)?.setDuration(240)?.start()
    }

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        mainHandler.post {
            reloadConfig()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true
        _isRunningFlow.value = true
        instance = this
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        AssistiveConfigStore.prefs(this).registerOnSharedPreferenceChangeListener(prefListener)
        reloadConfig()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        mainHandler.post {
            clampButtonToScreen(animate = false)
            clampTargetToScreen()
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isRunning = false
        _isRunningFlow.value = false
        instance = null
        mainHandler.removeCallbacksAndMessages(null)
        removeAllOverlays()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        _isRunningFlow.value = false
        instance = null
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            AssistiveConfigStore.prefs(this).unregisterOnSharedPreferenceChangeListener(prefListener)
        }
        removeAllOverlays()
    }

    private fun defaultPersistedConfig(): PersistedAssistiveConfig {
        val defaults = IosSettingsState()
        return PersistedAssistiveConfig(
            enabled = defaults.assistiveTouchEnabled,
            idleOpacity = defaults.assistiveIdleOpacity,
            singleTapAction = defaults.assistiveSingleTapAction,
            doubleTapAction = defaults.assistiveDoubleTapAction,
            longPressAction = defaults.assistiveLongPressAction,
            topLevelIcons = defaults.assistiveTopLevelIcons,
            customGestures = defaults.customGestures
        )
    }

    private fun reloadConfig() {
        config = AssistiveConfigStore.load(this, defaultPersistedConfig())
        if (config.enabled) {
            ensureButtonOverlay()
            buttonView?.updateState(armedGesture != null)
            scheduleIdleDim()
        } else {
            removeAllOverlays()
        }
    }

    private fun screenSize(): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            if (bounds.width() > 0 && bounds.height() > 0) {
                return bounds.width().coerceAtLeast(320) to bounds.height().coerceAtLeast(320)
            }
        }
        val realMetrics = android.util.DisplayMetrics()
        @Suppress("DEPRECATION")
        runCatching { wm.defaultDisplay?.getRealMetrics(realMetrics) }
        if (realMetrics.widthPixels > 0 && realMetrics.heightPixels > 0) {
            return realMetrics.widthPixels.coerceAtLeast(320) to realMetrics.heightPixels.coerceAtLeast(320)
        }
        val dm = resources.displayMetrics
        return dm.widthPixels.coerceAtLeast(320) to dm.heightPixels.coerceAtLeast(320)
    }

    private fun dp(value: Float): Int = (value * resources.displayMetrics.density).roundToInt()

    private fun ensureButtonOverlay() {
        if (buttonView != null) return
        val sizePx = dp(58f)
        val (_, sh) = screenSize()
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(12f)
            y = (sh * 0.28f).toInt()
        }

        val view = AssistiveButtonView(this)
        view.alpha = config.idleOpacity
        view.setOnTouchListener(ButtonTouchHandler(params))
        runCatching {
            wm.addView(view, params)
            buttonView = view
            buttonParams = params
        }
    }

    private fun bringButtonToFront() {
        val bv = buttonView ?: return
        val bp = buttonParams ?: return
        runCatching {
            wm.removeView(bv)
            wm.addView(bv, bp)
        }
    }

    private fun clampButtonToScreen(animate: Boolean = true) {
        val view = buttonView ?: return
        val params = buttonParams ?: return
        val (sw, sh) = screenSize()
        val margin = dp(12f)
        val sizePx = params.width
        val targetX = if (params.x + sizePx / 2 < sw / 2) margin else (sw - sizePx - margin).coerceAtLeast(margin)
        val targetY = params.y.coerceIn(dp(48f), (sh - sizePx - dp(48f)).coerceAtLeast(dp(48f)))
        params.y = targetY

        if (!animate) {
            params.x = targetX
            runCatching { wm.updateViewLayout(view, params) }
            return
        }

        val startX = params.x
        snapAnimator?.cancel()
        snapAnimator = ValueAnimator.ofInt(startX, targetX).apply {
            duration = 200L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                params.x = anim.animatedValue as Int
                runCatching { wm.updateViewLayout(view, params) }
            }
            start()
        }
    }

    private fun clampTargetToScreen() {
        val view = targetView ?: return
        val params = targetParams ?: return
        if (isDispatchingGesture || !targetAttached) return
        val (sw, sh) = screenSize()
        val sizePx = params.width.coerceAtLeast(targetSizePxCached)
        params.x = params.x.coerceIn(0, (sw - sizePx).coerceAtLeast(0))
        params.y = params.y.coerceIn(0, (sh - sizePx).coerceAtLeast(0))
        if (isTargetLocked) {
            lockedAnchorX = params.x + sizePx / 2f
            lockedAnchorY = params.y + sizePx / 2f
        }
        runCatching { wm.updateViewLayout(view, params) }
    }

    private fun scheduleIdleDim() {
        mainHandler.removeCallbacks(idleDimRunnable)
        if (menuView == null && armedGesture == null) {
            mainHandler.postDelayed(idleDimRunnable, 2200L)
        }
    }

    private fun wakeButton() {
        mainHandler.removeCallbacks(idleDimRunnable)
        buttonView?.animate()?.alpha(0.96f)?.setDuration(110)?.start()
    }

    private fun showMenuOverlay() {
        if (menuView != null) return
        buttonView?.visibility = View.GONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        val view = AssistiveMenuOverlayView(
            context = this,
            topIcons = config.topLevelIcons,
            customGestures = config.customGestures,
            onDismiss = { dismissMenuOverlay() },
            onAction = { action ->
                dismissMenuOverlay()
                executeSystemAction(action)
            },
            onSelectGesture = { gesture ->
                dismissMenuOverlay()
                armSystemGesture(gesture)
            },
            onCreateNewGesture = {
                dismissMenuOverlay()
                runCatching {
                    val intent = Intent(this, MainActivity::class.java).apply {
                        putExtra(EXTRA_OPEN_NEW_GESTURE, true)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    startActivity(intent)
                }
            }
        )
        runCatching {
            wm.addView(view, params)
            menuView = view
            view.playEnterAnimation()
        }
    }

    private fun dismissMenuOverlay() {
        menuView?.let { runCatching { wm.removeView(it) } }
        menuView = null
        buttonView?.visibility = View.VISIBLE
        scheduleIdleDim()
    }

    /**
     * Spawns the draggable Gesture Target Indicator over the current app/screen.
     * Step 1: Visible & Draggable anywhere on screen.
     * Step 2: Tapping the indicator locks it to that exact coordinate and hides it completely (invisible).
     * Step 3: Tapping that locked invisible spot executes the exact recorded path ultra-fast & invisibly.
     */
    fun armSystemGesture(gesture: CustomGesture?) {
        dispatchDelayRunnable?.let { mainHandler.removeCallbacks(it) }
        dispatchDelayRunnable = null
        holdFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        holdFallbackRunnable = null
        dispatchSafetyRunnable?.let { mainHandler.removeCallbacks(it) }
        dispatchSafetyRunnable = null
        isDispatchingGesture = false
        physicalFingerDown = false
        gestureTriggeredForCurrentTouch = false
        retryCountForCurrentTap = 0
        isTargetLocked = false

        targetView?.let { tv ->
            if (targetAttached) {
                runCatching { wm.removeViewImmediate(tv) }
            }
        }
        targetAttached = false
        targetView = null
        targetParams = null
        armedGesture = gesture
        buttonView?.updateState(gesture != null)

        if (gesture == null) {
            scheduleIdleDim()
            return
        }

        val targetSizePx = dp(68f)
        targetSizePxCached = targetSizePx
        val (sw, sh) = screenSize()

        val starts = gesture.strokes.mapNotNull { it.firstOrNull() }
        val startCx = if (starts.isNotEmpty()) starts.map { it.xNorm }.average().toFloat() else 0.5f
        val startCy = if (starts.isNotEmpty()) starts.map { it.yNorm }.average().toFloat() else 0.55f

        val initX = (startCx * sw - targetSizePx / 2f).roundToInt()
            .coerceIn(dp(8f), (sw - targetSizePx - dp(8f)).coerceAtLeast(dp(8f)))
        val initY = (startCy * sh - targetSizePx / 2f).roundToInt()
            .coerceIn(dp(48f), (sh - targetSizePx - dp(48f)).coerceAtLeast(dp(48f)))

        val params = WindowManager.LayoutParams(
            targetSizePx,
            targetSizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initX
            y = initY
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val view = GestureTargetView(this, gesture, params)
        runCatching {
            wm.addView(view, params)
            targetView = view
            targetParams = params
            targetAttached = true
            bringButtonToFront()
        }
    }

    /**
     * Synchronously detaches the locked trigger window via WindowManager.removeViewImmediate() so
     * InputDispatcher immediately routes ALL injected touches straight to the underlying UI button
     * or game Fire button (zero blocking window exists during execution), then dispatches after
     * a 10ms micro-delay.
     */
    private fun scheduleLockedGestureDispatch(
        gesture: CustomGesture,
        tapX: Float,
        tapY: Float,
        includePassThroughTap: Boolean,
        microDelayMs: Long = 10L
    ) {
        val view = targetView ?: return
        val params = targetParams ?: return
        if (isDispatchingGesture) return

        isDispatchingGesture = true

        // Synchronously remove trigger window so NOTHING sits above the Fire button / UI underneath!
        if (targetAttached) {
            runCatching { wm.removeViewImmediate(view) }
            targetAttached = false
        }

        val safety = Runnable { restoreLockedTarget() }
        dispatchSafetyRunnable?.let { mainHandler.removeCallbacks(it) }
        dispatchSafetyRunnable = safety
        mainHandler.postDelayed(safety, microDelayMs + 480L)

        dispatchDelayRunnable?.let { mainHandler.removeCallbacks(it) }
        val fireRunnable = Runnable {
            dispatchDelayRunnable = null
            if (!isTargetLocked || armedGesture == null) {
                restoreLockedTarget()
                return@Runnable
            }
            dispatchLockedGestureNow(
                gesture = gesture,
                originX = tapX,
                originY = tapY,
                includePassThroughTap = includePassThroughTap
            )
        }
        dispatchDelayRunnable = fireRunnable
        mainHandler.postDelayed(fireRunnable, microDelayMs)
    }

    private fun restoreLockedTarget() {
        dispatchDelayRunnable?.let { mainHandler.removeCallbacks(it) }
        dispatchDelayRunnable = null
        dispatchSafetyRunnable?.let { mainHandler.removeCallbacks(it) }
        dispatchSafetyRunnable = null

        val tp = targetParams
        val tv = targetView
        if (tp != null && tv != null && armedGesture != null) {
            tv.alpha = if (isTargetLocked) 0f else 1f
            tv.visibility = View.VISIBLE
            if (!targetAttached) {
                runCatching {
                    wm.addView(tv, tp)
                    targetAttached = true
                }
            } else {
                runCatching { wm.updateViewLayout(tv, tp) }
            }
        }
        isDispatchingGesture = false
    }

    private fun dispatchLockedGestureNow(
        gesture: CustomGesture,
        originX: Float,
        originY: Float,
        includePassThroughTap: Boolean
    ) {
        val (sw, sh) = screenSize()
        val wF = sw.toFloat()
        val hF = sh.toFloat()

        val starts = gesture.strokes.mapNotNull { it.firstOrNull() }
        if (starts.isEmpty()) {
            restoreLockedTarget()
            return
        }
        val cx = starts.map { it.xNorm }.average().toFloat()
        val cy = starts.map { it.yNorm }.average().toFloat()
        val safeOriginX = originX.coerceIn(2f, wF - 2f)
        val safeOriginY = originY.coerceIn(2f, hF - 2f)
        val deltaX = (safeOriginX / wF) - cx
        val deltaY = (safeOriginY / hF) - cy

        val maxStrokes = GestureDescription.getMaxStrokeCount().coerceAtLeast(1)
        val builder = GestureDescription.Builder()
        var addedCount = 0
        var totalGestureEndMs = 0L

        val hasDragStroke = gesture.strokes.any { s ->
            s.size >= 2 && hypot(s.last().xNorm - s.first().xNorm, s.last().yNorm - s.first().yNorm) > 0.015f
        }
        val shouldAddPassThroughTap = includePassThroughTap && hasDragStroke && maxStrokes > 1
        val maxRecordedStrokes = if (shouldAddPassThroughTap) maxStrokes - 1 else maxStrokes

        // 1. Crisp 45ms pass-through tap directly at (safeOriginX, safeOriginY) so the underlying
        //    button / game Fire button presses cleanly, followed 10ms later by the recorded drag.
        val recordedStartOffsetMs = if (shouldAddPassThroughTap) {
            val tapPath = Path().apply {
                moveTo(safeOriginX, safeOriginY)
                lineTo((safeOriginX + 1f).coerceAtMost(wF - 2f), safeOriginY)
            }
            val tapDur = 45L
            builder.addStroke(GestureDescription.StrokeDescription(tapPath, 0L, tapDur))
            addedCount++
            totalGestureEndMs = tapDur
            55L
        } else {
            0L
        }

        // 2. Recorded gesture path(s) anchored directly at (safeOriginX, safeOriginY) with smooth Bezier curves
        for (stroke in gesture.strokes.take(maxRecordedStrokes)) {
            if (stroke.isEmpty()) continue

            val mapped = ArrayList<Pair<Float, Float>>(stroke.size)
            for (i in stroke.indices) {
                val pt = stroke[i]
                val px = ((pt.xNorm + deltaX) * wF).coerceIn(2f, wF - 2f)
                val py = ((pt.yNorm + deltaY) * hF).coerceIn(2f, hF - 2f)
                if (i == 0 || i == stroke.lastIndex) {
                    mapped.add(px to py)
                } else {
                    val prev = mapped.last()
                    if (hypot(px - prev.first, py - prev.second) >= 4f) {
                        mapped.add(px to py)
                    }
                }
            }

            if (mapped.isEmpty()) continue
            val totalDist = if (mapped.size > 1) {
                var d = 0f
                for (i in 0 until mapped.lastIndex) {
                    d += hypot(mapped[i + 1].first - mapped[i].first, mapped[i + 1].second - mapped[i].second)
                }
                d
            } else 0f

            val path = Path()
            val strokeDuration: Long

            if (mapped.size == 1 || totalDist < 8f) {
                val (sx, sy) = mapped.first()
                path.moveTo(sx, sy)
                path.lineTo((sx + 1.5f).coerceAtMost(wF - 2f), sy)
                strokeDuration = 45L
            } else {
                path.moveTo(mapped[0].first, mapped[0].second)
                if (mapped.size == 2) {
                    path.lineTo(mapped[1].first, mapped[1].second)
                } else {
                    for (i in 1 until mapped.lastIndex) {
                        val curr = mapped[i]
                        val next = mapped[i + 1]
                        val midX = (curr.first + next.first) * 0.5f
                        val midY = (curr.second + next.second) * 0.5f
                        path.quadTo(curr.first, curr.second, midX, midY)
                    }
                    val last = mapped.last()
                    path.lineTo(last.first, last.second)
                }
                val rawDuration = (stroke.lastOrNull()?.timeMs ?: 300L).coerceAtLeast(60L)
                strokeDuration = (rawDuration * 0.20f).toLong().coerceIn(85L, 125L)
            }

            val endMs = recordedStartOffsetMs + strokeDuration
            if (endMs > totalGestureEndMs) totalGestureEndMs = endMs
            builder.addStroke(GestureDescription.StrokeDescription(path, recordedStartOffsetMs, strokeDuration))
            addedCount++
        }

        if (addedCount == 0) {
            restoreLockedTarget()
            return
        }

        dispatchStartUptimeMs = SystemClock.uptimeMillis()

        val safety = Runnable { restoreLockedTarget() }
        dispatchSafetyRunnable?.let { mainHandler.removeCallbacks(it) }
        dispatchSafetyRunnable = safety
        mainHandler.postDelayed(safety, totalGestureEndMs + 140L)

        val built = builder.build()
        val ok = runCatching {
            dispatchGesture(
                built,
                object : GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        mainHandler.post { restoreLockedTarget() }
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        mainHandler.post {
                            if (retryCountForCurrentTap < 1 && isTargetLocked && armedGesture != null) {
                                retryCountForCurrentTap++
                                val elapsed = SystemClock.uptimeMillis() - dispatchStartUptimeMs
                                val needTap = includePassThroughTap && elapsed < 30L
                                mainHandler.postDelayed({
                                    if (isTargetLocked && armedGesture != null) {
                                        dispatchLockedGestureNow(
                                            gesture = gesture,
                                            originX = originX,
                                            originY = originY,
                                            includePassThroughTap = needTap
                                        )
                                    } else {
                                        restoreLockedTarget()
                                    }
                                }, 18L)
                            } else {
                                restoreLockedTarget()
                            }
                        }
                    }
                },
                mainHandler
            )
        }.getOrDefault(false)

        if (!ok) {
            restoreLockedTarget()
        }
    }

    fun executeSystemAction(action: String) {
        when (action) {
            "None" -> Unit
            "Open Menu" -> showMenuOverlay()
            "Home" -> performGlobalAction(GLOBAL_ACTION_HOME)
            "Notification Centre" -> performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
            "Control Centre" -> performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)
            "Device" -> performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)
            "Screenshot" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
                }
            }
            "Lock Screen" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
                }
            }
            "Siri" -> {
                runCatching {
                    val intent = Intent(Intent.ACTION_VOICE_COMMAND).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    startActivity(intent)
                }
            }
            "Double-Tap" -> dispatchQuickBuiltIn("Double-Tap")
            "Long Press" -> dispatchQuickBuiltIn("Long Press")
            "Pinch and Rotate" -> dispatchQuickBuiltIn("Pinch")
        }
    }

    private fun dispatchQuickBuiltIn(kind: String) {
        val (sw, sh) = screenSize()
        val cx = sw * 0.5f
        val cy = sh * 0.5f
        val builder = GestureDescription.Builder()
        when (kind) {
            "Double-Tap" -> {
                val p1 = Path().apply { moveTo(cx, cy); lineTo(cx + 1f, cy) }
                val p2 = Path().apply { moveTo(cx, cy); lineTo(cx + 1f, cy) }
                builder.addStroke(GestureDescription.StrokeDescription(p1, 0L, 35L))
                builder.addStroke(GestureDescription.StrokeDescription(p2, 95L, 35L))
            }
            "Long Press" -> {
                val p = Path().apply { moveTo(cx, cy); lineTo(cx + 1f, cy) }
                builder.addStroke(GestureDescription.StrokeDescription(p, 0L, 520L))
            }
            else -> {
                val offset = dp(65f).toFloat()
                val p1 = Path().apply { moveTo(cx - offset, cy); lineTo(cx - offset * 0.35f, cy) }
                val p2 = Path().apply { moveTo(cx + offset, cy); lineTo(cx + offset * 0.35f, cy) }
                builder.addStroke(GestureDescription.StrokeDescription(p1, 0L, 180L))
                builder.addStroke(GestureDescription.StrokeDescription(p2, 0L, 180L))
            }
        }
        runCatching { dispatchGesture(builder.build(), null, mainHandler) }
    }

    private fun handleTrigger(configuredAction: String) {
        if (armedGesture != null && (configuredAction == "Open Menu" || configuredAction == "None")) {
            armSystemGesture(null)
            return
        }
        executeSystemAction(configuredAction)
    }

    private fun removeAllOverlays() {
        snapAnimator?.cancel()
        dismissMenuOverlay()
        armSystemGesture(null)
        buttonView?.let { runCatching { wm.removeView(it) } }
        buttonView = null
        buttonParams = null
    }

    private inner class ButtonTouchHandler(
        private val params: WindowManager.LayoutParams
    ) : View.OnTouchListener {
        private var startX = 0
        private var startY = 0
        private var touchDownX = 0f
        private var touchDownY = 0f
        private var dragging = false
        private var longPressFired = false
        private var lastTapMs = 0L
        private val touchSlop = ViewConfiguration.get(this@AssistiveAccessibilityService).scaledTouchSlop
        private val doubleTapTimeout = ViewConfiguration.getDoubleTapTimeout().toLong()

        private val singleTapRunnable = Runnable {
            handleTrigger(config.singleTapAction)
        }
        private val longPressRunnable = Runnable {
            if (!dragging) {
                longPressFired = true
                mainHandler.removeCallbacks(singleTapRunnable)
                handleTrigger(config.longPressAction)
            }
        }

        override fun onTouch(v: View, event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    snapAnimator?.cancel()
                    wakeButton()
                    startX = params.x
                    startY = params.y
                    touchDownX = event.rawX
                    touchDownY = event.rawY
                    dragging = false
                    longPressFired = false
                    mainHandler.postDelayed(longPressRunnable, 440L)
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - touchDownX
                    val dy = event.rawY - touchDownY
                    if (!dragging && hypot(dx, dy) > touchSlop) {
                        dragging = true
                        mainHandler.removeCallbacks(longPressRunnable)
                        mainHandler.removeCallbacks(singleTapRunnable)
                    }
                    if (dragging) {
                        val (sw, sh) = screenSize()
                        params.x = (startX + dx.toInt()).coerceIn(0, (sw - params.width).coerceAtLeast(0))
                        params.y = (startY + dy.toInt()).coerceIn(dp(24f), (sh - params.height - dp(24f)).coerceAtLeast(dp(24f)))
                        runCatching { wm.updateViewLayout(v, params) }
                    }
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    mainHandler.removeCallbacks(longPressRunnable)
                    if (dragging) {
                        clampButtonToScreen(animate = true)
                        scheduleIdleDim()
                    } else if (!longPressFired) {
                        val now = System.currentTimeMillis()
                        if (now - lastTapMs <= doubleTapTimeout && config.doubleTapAction != "None") {
                            mainHandler.removeCallbacks(singleTapRunnable)
                            lastTapMs = 0L
                            handleTrigger(config.doubleTapAction)
                        } else {
                            lastTapMs = now
                            if (config.doubleTapAction == "None") {
                                handleTrigger(config.singleTapAction)
                            } else {
                                mainHandler.postDelayed(singleTapRunnable, doubleTapTimeout)
                            }
                        }
                        scheduleIdleDim()
                    }
                    return true
                }
            }
            return false
        }
    }

    /**
     * Compact Floating Target Indicator for Custom Gestures:
     * - While unlocked: visible glowing target reticle with direction indicator; drag anywhere to position;
     *   tap directly to LOCK & AUTO-HIDE (turns 100% completely invisible).
     * - While locked: draws ZERO pixels (alpha = 0f), sits invisibly at that exact spot in the background,
     *   and fires the recorded gesture ultra-fast & invisibly on every tap!
     */
    private inner class GestureTargetView(
        context: Context,
        private val gesture: CustomGesture,
        private val params: WindowManager.LayoutParams
    ) : View(context) {

        private var startX = 0
        private var startY = 0
        private var downRawX = 0f
        private var downRawY = 0f
        private var dragging = false
        private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

        private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(64, 10, 132, 255) }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(190, 28, 28, 32) }
        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2.4f).toFloat()
            color = Color.parseColor("#32D7FF")
        }
        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2.2f).toFloat()
            strokeCap = Paint.Cap.ROUND
            color = Color.parseColor("#32D7FF")
        }
        private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = dp(9.5f).toFloat()
            typeface = Typeface.DEFAULT_BOLD
        }

        private val swipeAngle: Float? = run {
            val s = gesture.strokes.firstOrNull()
            if (s != null && s.size >= 2) {
                val dx = s.last().xNorm - s.first().xNorm
                val dy = s.last().yNorm - s.first().yNorm
                if (hypot(dx, dy) > 0.03f) atan2(dy, dx) else null
            } else null
        }

        override fun onDraw(canvas: Canvas) {
            // Immediately 100% invisible when locked
            if (isTargetLocked) return

            val cx = width / 2f
            val cy = height / 2f - dp(4f)
            val r = dp(23f).toFloat()

            canvas.drawCircle(cx, cy, r + dp(6f), haloPaint)
            canvas.drawCircle(cx, cy, r, fillPaint)
            canvas.drawCircle(cx, cy, r, ringPaint)
            canvas.drawCircle(cx, cy, dp(5.5f).toFloat(), dotPaint)

            // Draw subtle arrow indicating recorded swipe direction
            swipeAngle?.let { ang ->
                val aLen = dp(14f).toFloat()
                val ex = cx + cos(ang) * aLen
                val ey = cy + sin(ang) * aLen
                canvas.drawLine(cx, cy, ex, ey, arrowPaint)
                val headLen = dp(5.5f).toFloat()
                val a1 = ang + 2.45f
                val a2 = ang - 2.45f
                canvas.drawLine(ex, ey, ex + cos(a1) * headLen, ey + sin(a1) * headLen, arrowPaint)
                canvas.drawLine(ex, ey, ex + cos(a2) * headLen, ey + sin(a2) * headLen, arrowPaint)
            }

            canvas.drawText("Tap to Lock", cx, height - dp(4f).toFloat(), hintPaint)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (isTargetLocked) {
                return when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        if (isDispatchingGesture) return false
                        physicalFingerDown = true
                        gestureTriggeredForCurrentTouch = false
                        retryCountForCurrentTap = 0
                        lastTouchRawX = event.rawX
                        lastTouchRawY = event.rawY
                        holdFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
                        val holdTrigger = Runnable {
                            holdFallbackRunnable = null
                            if (isTargetLocked && physicalFingerDown && !gestureTriggeredForCurrentTouch && !isDispatchingGesture) {
                                gestureTriggeredForCurrentTouch = true
                                scheduleLockedGestureDispatch(
                                    gesture = gesture,
                                    tapX = lastTouchRawX,
                                    tapY = lastTouchRawY,
                                    includePassThroughTap = true,
                                    microDelayMs = 10L
                                )
                            }
                        }
                        holdFallbackRunnable = holdTrigger
                        mainHandler.postDelayed(holdTrigger, 110L)
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        lastTouchRawX = event.rawX
                        lastTouchRawY = event.rawY
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        physicalFingerDown = false
                        holdFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
                        holdFallbackRunnable = null
                        if (!gestureTriggeredForCurrentTouch && !isDispatchingGesture) {
                            gestureTriggeredForCurrentTouch = true
                            scheduleLockedGestureDispatch(
                                gesture = gesture,
                                tapX = lastTouchRawX,
                                tapY = lastTouchRawY,
                                includePassThroughTap = true,
                                microDelayMs = 10L
                            )
                        }
                        true
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        physicalFingerDown = false
                        holdFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
                        holdFallbackRunnable = null
                        true
                    }
                    else -> true
                }
            }

            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    dragging = false
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downRawX
                    val dy = event.rawY - downRawY
                    if (!dragging && hypot(dx, dy) > touchSlop) {
                        dragging = true
                    }
                    if (dragging) {
                        val (sw, sh) = screenSize()
                        params.x = (startX + dx.toInt()).coerceIn(0, (sw - params.width).coerceAtLeast(0))
                        params.y = (startY + dy.toInt()).coerceIn(0, (sh - params.height).coerceAtLeast(0))
                        runCatching { wm.updateViewLayout(this, params) }
                    }
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragging) {
                        // Tap directly on indicator -> LOCK & AUTO-HIDE (turns 100% invisible!)
                        lockedAnchorX = event.rawX
                        lockedAnchorY = event.rawY
                        isTargetLocked = true
                        alpha = 0f
                        invalidate()
                    }
                    return true
                }
            }
            return true
        }
    }

    /** Authentic dark-glass floating iOS AssistiveTouch button View */
    private inner class AssistiveButtonView(context: Context) : View(context) {
        private var isArmed = false
        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(232, 30, 30, 34) }
        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1.2f).toFloat()
            color = Color.argb(46, 255, 255, 255)
        }
        private val ring1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(46, 255, 255, 255) }
        private val ring2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(74, 255, 255, 255) }
        private val core = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(230, 255, 255, 255) }
        private val rect = RectF()

        fun updateState(armed: Boolean) {
            isArmed = armed
            borderPaint.color = if (armed) Color.parseColor("#0A84FF") else Color.argb(46, 255, 255, 255)
            core.color = if (armed) Color.parseColor("#0A84FF") else Color.argb(230, 255, 255, 255)
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            val w = width.toFloat()
            val radius = dp(15f).toFloat()
            rect.set(dp(1f).toFloat(), dp(1f).toFloat(), w - dp(1f), height.toFloat() - dp(1f))
            canvas.drawRoundRect(rect, radius, radius, bgPaint)
            canvas.drawRoundRect(rect, radius, radius, borderPaint)

            val cx = w / 2f
            val cy = height / 2f
            canvas.drawCircle(cx, cy, w * 0.37f, ring1)
            canvas.drawCircle(cx, cy, w * 0.28f, ring2)
            canvas.drawCircle(cx, cy, w * 0.20f, core)
        }
    }

    /** System-wide iOS Radial Menu & 3x3 Custom Gestures Submenu with crisp vector icons */
    private inner class AssistiveMenuOverlayView(
        context: Context,
        private val topIcons: List<String>,
        private val customGestures: List<CustomGesture>,
        private val onDismiss: () -> Unit,
        private val onAction: (String) -> Unit,
        private val onSelectGesture: (CustomGesture) -> Unit,
        private val onCreateNewGesture: () -> Unit
    ) : View(context) {

        private var inCustomMode = false
        private var animFraction = 0f

        private val scrimPaint = Paint().apply { color = Color.argb(76, 0, 0, 0) }
        private val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(240, 26, 26, 30) }
        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1f).toFloat()
            color = Color.argb(42, 255, 255, 255)
        }
        private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(34, 255, 255, 255) }
        private val starCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(68, 10, 132, 255) }
        private val iconStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = dp(2f).toFloat()
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        private val iconFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = dp(10.5f).toFloat()
        }

        private val hitTargets = mutableListOf<HitTarget>()
        private val panelRect = RectF()

        fun playEnterAnimation() {
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 160L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    animFraction = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        override fun onDraw(canvas: Canvas) {
            hitTargets.clear()
            scrimPaint.alpha = (76 * animFraction).roundToInt()
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)

            val panelSize = minOf(width, height).coerceAtMost(dp(296f)).toFloat()
            val left = (width - panelSize) / 2f
            val top = (height - panelSize) / 2f
            panelRect.set(left, top, left + panelSize, top + panelSize)

            val scale = 0.84f + 0.16f * animFraction
            canvas.save()
            canvas.scale(scale, scale, panelRect.centerX(), panelRect.centerY())

            val corner = dp(32f).toFloat()
            panelPaint.alpha = (240 * animFraction).roundToInt()
            canvas.drawRoundRect(panelRect, corner, corner, panelPaint)
            canvas.drawRoundRect(panelRect, corner, corner, borderPaint)

            val centerX = panelRect.centerX()
            val centerY = panelRect.centerY()

            if (!inCustomMode) {
                val radius = panelSize * 0.32f
                val count = topIcons.size.coerceAtLeast(1)
                topIcons.forEachIndexed { idx, label ->
                    val angle = (-PI / 2.0) + (2.0 * PI * idx / count)
                    val cx = centerX + (cos(angle) * radius).toFloat()
                    val cy = centerY + (sin(angle) * radius).toFloat()
                    val iconCy = cy - dp(6f)
                    val itemR = dp(23f).toFloat()

                    canvas.drawCircle(cx, iconCy, itemR, circlePaint)
                    drawVectorIcon(canvas, label, cx, iconCy, dp(10.5f).toFloat())
                    val shortLabel = if (label.length > 14) label.take(12) + "…" else label
                    canvas.drawText(shortLabel, cx, iconCy + itemR + dp(13f), labelPaint)

                    hitTargets.add(HitTarget(cx, cy, dp(38f).toFloat()) {
                        if (label == "Custom") {
                            inCustomMode = true
                            invalidate()
                        } else {
                            onAction(label)
                        }
                    })
                }
            } else {
                // Exact 3x3 Custom Gestures Submenu
                val step = panelSize / 3f
                fun cellCenter(row: Int, col: Int): Pair<Float, Float> =
                    (panelRect.left + step * (col + 0.5f)) to (panelRect.top + step * (row + 0.5f))

                // Row 1: Quick built-in gestures
                val topRow = listOf(
                    0 to "Pinch & Rotate" to "Pinch and Rotate",
                    1 to "Long Press" to "Long Press",
                    2 to "Double-Tap" to "Double-Tap"
                )
                topRow.forEach { (colPair, actionName) ->
                    val (col, labelText) = colPair
                    val (cx, cy) = cellCenter(0, col)
                    val iconCy = cy - dp(6f)
                    canvas.drawCircle(cx, iconCy, dp(22f).toFloat(), circlePaint)
                    drawVectorIcon(canvas, actionName, cx, iconCy, dp(9.5f).toFloat())
                    canvas.drawText(labelText, cx, iconCy + dp(33f), labelPaint)
                    hitTargets.add(HitTarget(cx, cy, dp(36f).toFloat()) { onAction(actionName) })
                }

                // Row 2 Col 1: Center Back Arrow
                val (bx, by) = cellCenter(1, 1)
                canvas.drawCircle(bx, by, dp(25f).toFloat(), circlePaint)
                drawBackArrow(canvas, bx, by, dp(10f).toFloat())
                hitTargets.add(HitTarget(bx, by, dp(36f).toFloat()) {
                    inCustomMode = false
                    invalidate()
                })

                // Remaining 5 slots: Saved Custom Gestures + '+' Add slot
                val gestureSlots = listOf(
                    1 to 0, 1 to 2,
                    2 to 0, 2 to 1, 2 to 2
                )
                gestureSlots.forEachIndexed { idx, (r, c) ->
                    val (cx, cy) = cellCenter(r, c)
                    val iconCy = cy - dp(6f)
                    val g = customGestures.getOrNull(idx)
                    if (g != null) {
                        canvas.drawCircle(cx, iconCy, dp(23f).toFloat(), starCirclePaint)
                        drawStarIcon(canvas, cx, iconCy, dp(10.5f).toFloat())
                        canvas.drawText(g.name.take(11), cx, iconCy + dp(34f), labelPaint)
                        hitTargets.add(HitTarget(cx, cy, dp(38f).toFloat()) { onSelectGesture(g) })
                    } else if (idx == customGestures.size) {
                        canvas.drawCircle(cx, iconCy, dp(22f).toFloat(), circlePaint)
                        drawPlusIcon(canvas, cx, iconCy, dp(9f).toFloat())
                        canvas.drawText("New", cx, iconCy + dp(33f), labelPaint)
                        hitTargets.add(HitTarget(cx, cy, dp(36f).toFloat()) { onCreateNewGesture() })
                    }
                }
            }

            canvas.restore()
        }

        private fun drawVectorIcon(canvas: Canvas, label: String, cx: Float, cy: Float, r: Float) {
            when (label) {
                "Home" -> {
                    canvas.drawCircle(cx, cy, r, iconStroke)
                    canvas.drawCircle(cx, cy, r * 0.45f, iconFill)
                }
                "Custom" -> drawStarIcon(canvas, cx, cy, r * 1.1f)
                "Notification Centre" -> {
                    val p = Path().apply {
                        moveTo(cx - r * 0.65f, cy + r * 0.45f)
                        lineTo(cx + r * 0.65f, cy + r * 0.45f)
                        lineTo(cx + r * 0.45f, cy - r * 0.2f)
                        cubicTo(cx + r * 0.45f, cy - r * 0.9f, cx - r * 0.45f, cy - r * 0.9f, cx - r * 0.45f, cy - r * 0.2f)
                        close()
                    }
                    canvas.drawPath(p, iconStroke)
                    canvas.drawCircle(cx, cy + r * 0.72f, dp(1.8f).toFloat(), iconFill)
                }
                "Control Centre" -> {
                    val s = r * 0.78f
                    canvas.drawLine(cx - s, cy - s * 0.45f, cx + s, cy - s * 0.45f, iconStroke)
                    canvas.drawLine(cx - s, cy + s * 0.45f, cx + s, cy + s * 0.45f, iconStroke)
                    canvas.drawCircle(cx + s * 0.35f, cy - s * 0.45f, dp(2.6f).toFloat(), iconFill)
                    canvas.drawCircle(cx - s * 0.35f, cy + s * 0.45f, dp(2.6f).toFloat(), iconFill)
                }
                "Device" -> {
                    val rw = r * 0.62f
                    val rh = r * 0.95f
                    canvas.drawRoundRect(cx - rw, cy - rh, cx + rw, cy + rh, dp(3f).toFloat(), dp(3f).toFloat(), iconStroke)
                }
                "Screenshot" -> {
                    val rw = r * 0.92f
                    val rh = r * 0.68f
                    canvas.drawRoundRect(cx - rw, cy - rh, cx + rw, cy + rh, dp(2.5f).toFloat(), dp(2.5f).toFloat(), iconStroke)
                    canvas.drawCircle(cx, cy, r * 0.32f, iconStroke)
                }
                "Lock Screen" -> {
                    val rw = r * 0.68f
                    val rh = r * 0.52f
                    canvas.drawRoundRect(cx - rw, cy - rh * 0.2f, cx + rw, cy + rh * 1.25f, dp(2.5f).toFloat(), dp(2.5f).toFloat(), iconStroke)
                    canvas.drawArc(cx - r * 0.42f, cy - r * 0.95f, cx + r * 0.42f, cy - r * 0.05f, 180f, 180f, false, iconStroke)
                }
                "Siri" -> {
                    iconStroke.color = Color.parseColor("#B69CFF")
                    canvas.drawCircle(cx, cy, r * 0.85f, iconStroke)
                    canvas.drawCircle(cx, cy, r * 0.36f, iconStroke)
                    iconStroke.color = Color.WHITE
                }
                "Double-Tap" -> {
                    canvas.drawCircle(cx, cy, r * 0.88f, iconStroke)
                    canvas.drawCircle(cx, cy, r * 0.44f, iconFill)
                }
                "Long Press" -> {
                    canvas.drawCircle(cx, cy, r * 0.8f, iconStroke)
                    canvas.drawCircle(cx, cy, r * 0.25f, iconFill)
                }
                else -> {
                    canvas.drawCircle(cx - r * 0.35f, cy, dp(3f).toFloat(), iconFill)
                    canvas.drawCircle(cx + r * 0.35f, cy, dp(3f).toFloat(), iconFill)
                }
            }
        }

        private fun drawStarIcon(canvas: Canvas, cx: Float, cy: Float, r: Float) {
            val path = Path()
            val inner = r * 0.44f
            for (i in 0 until 10) {
                val rad = if (i % 2 == 0) r else inner
                val ang = -PI / 2.0 + i * PI / 5.0
                val px = cx + (cos(ang) * rad).toFloat()
                val py = cy + (sin(ang) * rad).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            canvas.drawPath(path, iconFill)
        }

        private fun drawBackArrow(canvas: Canvas, cx: Float, cy: Float, r: Float) {
            canvas.drawLine(cx - r, cy, cx + r, cy, iconStroke)
            canvas.drawLine(cx - r, cy, cx - r * 0.3f, cy - r * 0.65f, iconStroke)
            canvas.drawLine(cx - r, cy, cx - r * 0.3f, cy + r * 0.65f, iconStroke)
        }

        private fun drawPlusIcon(canvas: Canvas, cx: Float, cy: Float, r: Float) {
            canvas.drawLine(cx - r, cy, cx + r, cy, iconStroke)
            canvas.drawLine(cx, cy - r, cx, cy + r, iconStroke)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_UP) {
                val x = event.x
                val y = event.y
                for (target in hitTargets) {
                    if (hypot(x - target.cx, y - target.cy) <= target.radius) {
                        target.onClick()
                        return true
                    }
                }
                if (!panelRect.contains(x, y)) {
                    onDismiss()
                }
                return true
            }
            return true
        }
    }
}

private data class HitTarget(val cx: Float, val cy: Float, val radius: Float, val onClick: () -> Unit)
