package com.example.ui.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Pinch
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CustomGesture
import com.example.model.GesturePoint
import com.example.model.IosSettingsState
import com.example.ui.theme.IosBlueDark
import com.example.ui.theme.IosTealDark
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AssistiveTouchOverlay(
    state: IosSettingsState,
    systemServiceRunning: Boolean = false,
    lockedGestureState: LockedGestureAnchorState = remember { LockedGestureAnchorState() },
    onActionTriggered: (String) -> Unit,
    onArmCustomGesture: (CustomGesture?) -> Unit,
    onCreateNewGesture: () -> Unit,
    onHint: (String, String) -> Unit
) {
    if (!state.assistiveTouchEnabled && state.replayingGesture == null) return

    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val buttonSizeDp = 58.dp
    val buttonSizePx = with(density) { buttonSizeDp.toPx() }
    val marginPx = with(density) { 12.dp.toPx() }

    var menuExpanded by remember { mutableStateOf(false) }
    var showingCustomSubmenu by remember { mutableStateOf(false) }
    var isActive by remember { mutableStateOf(false) }

    val animatedAlpha by animateFloatAsState(
        targetValue = if (isActive || menuExpanded || state.armedCustomGesture != null) 0.96f
        else state.assistiveIdleOpacity.coerceIn(0.15f, 1.0f),
        animationSpec = tween(260),
        label = "assistiveOpacity"
    )

    LaunchedEffect(isActive, menuExpanded) {
        if (isActive && !menuExpanded) {
            delay(2400)
            isActive = false
        }
    }

    fun handleTrigger(configuredAction: String, triggerLabel: String) {
        isActive = true
        // If a custom gesture is currently armed, tapping AssistiveTouch disarms it (exact iOS behavior)
        if (state.armedCustomGesture != null && configuredAction == "Open Menu") {
            onArmCustomGesture(null)
            return
        }
        when (configuredAction) {
            "Open Menu" -> {
                showingCustomSubmenu = false
                menuExpanded = true
            }
            "None" -> {
                if (state.armedCustomGesture != null) {
                    onArmCustomGesture(null)
                } else {
                    onHint(
                        "$triggerLabel is set to None",
                        "Double-Tap or Long Press to Open Menu"
                    )
                }
            }
            else -> onActionTriggered(configuredAction)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }

        val posX = remember { Animatable(marginPx) }
        val posY = remember { Animatable((maxHeightPx * 0.24f).coerceAtLeast(180f)) }

        LaunchedEffect(maxWidthPx, maxHeightPx) {
            val clampedX = posX.value.coerceIn(marginPx, (maxWidthPx - buttonSizePx - marginPx).coerceAtLeast(marginPx))
            val clampedY = posY.value.coerceIn(120f, (maxHeightPx - buttonSizePx - 120f).coerceAtLeast(120f))
            posX.snapTo(clampedX)
            posY.snapTo(clampedY)
        }

        // 1. One-shot simultaneous multi-touch replay (when tapping a saved gesture row in settings)
        state.replayingGesture?.let { gesture ->
            SimultaneousGestureReplayOverlay(gesture = gesture)
        }

        // If the real system-wide AccessibilityService is already running over all apps,
        // skip rendering the duplicate in-app floating button and radial menu!
        if (systemServiceRunning || !state.assistiveTouchEnabled) {
            return@BoxWithConstraints
        }

        // 2. Armed Custom Gesture placement reticle (ONLY rendered while unlocked;
        //    once locked, ZERO overlay sits over the spot so buttons underneath stay 100% natively touchable!)
        val armed = state.armedCustomGesture
        LaunchedEffect(armed?.id, maxWidthPx, maxHeightPx) {
            lockedGestureState.syncWithArmedGesture(
                gesture = armed,
                containerWidthPx = maxWidthPx,
                containerHeightPx = maxHeightPx,
                marginPx = with(density) { 38.dp.toPx() }
            )
        }
        if (armed != null && !lockedGestureState.isLocked) {
            ArmedGesturePlacementReticle(
                gesture = armed,
                lockedState = lockedGestureState,
                containerWidthPx = maxWidthPx,
                containerHeightPx = maxHeightPx
            )
        }

        // 3. Expanded Radial Menu Scrim + Glass Panel
        AnimatedVisibility(
            visible = menuExpanded,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        menuExpanded = false
                        showingCustomSubmenu = false
                    },
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = menuExpanded,
                    enter = scaleIn(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)) + fadeIn(),
                    exit = scaleOut(tween(140)) + fadeOut()
                ) {
                    AssistiveRadialMenu(
                        icons = state.assistiveTopLevelIcons,
                        customGestures = state.customGestures,
                        showingCustomSubmenu = showingCustomSubmenu,
                        onOpenCustomSubmenu = { showingCustomSubmenu = true },
                        onBackFromCustom = { showingCustomSubmenu = false },
                        onSelectAction = { action ->
                            menuExpanded = false
                            showingCustomSubmenu = false
                            onActionTriggered(action)
                        },
                        onSelectGesture = { gesture ->
                            menuExpanded = false
                            showingCustomSubmenu = false
                            onArmCustomGesture(gesture)
                        },
                        onCreateNewGesture = {
                            menuExpanded = false
                            showingCustomSubmenu = false
                            onCreateNewGesture()
                        }
                    )
                }
            }
        }

        // 4. Draggable Floating AssistiveTouch Button
        if (!menuExpanded) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(posX.value.roundToInt(), posY.value.roundToInt()) }
                    .size(buttonSizeDp)
                    .alpha(animatedAlpha)
                    .shadow(8.dp, RoundedCornerShape(15.dp))
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xE6222224))
                    .border(
                        width = if (state.armedCustomGesture != null) 1.5.dp else 0.75.dp,
                        color = if (state.armedCustomGesture != null) IosBlueDark else Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(15.dp)
                    )
                    .testTag("assistive_touch_floating_button")
                    .pointerInput(
                        state.assistiveSingleTapAction,
                        state.assistiveDoubleTapAction,
                        state.assistiveLongPressAction,
                        state.armedCustomGesture
                    ) {
                        detectTapGestures(
                            onTap = { handleTrigger(state.assistiveSingleTapAction, "Single-Tap") },
                            onDoubleTap = { handleTrigger(state.assistiveDoubleTapAction, "Double-Tap") },
                            onLongPress = { handleTrigger(state.assistiveLongPressAction, "Long Press") }
                        )
                    }
                    .pointerInput(maxWidthPx, maxHeightPx) {
                        detectDragGestures(
                            onDragStart = { isActive = true },
                            onDragEnd = {
                                scope.launch {
                                    val midX = maxWidthPx / 2f
                                    val targetX = if (posX.value + buttonSizePx / 2f < midX) {
                                        marginPx
                                    } else {
                                        (maxWidthPx - buttonSizePx - marginPx).coerceAtLeast(marginPx)
                                    }
                                    posX.animateTo(
                                        targetValue = targetX,
                                        animationSpec = spring(
                                            dampingRatio = 0.72f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    val newX = (posX.value + dragAmount.x)
                                        .coerceIn(marginPx, (maxWidthPx - buttonSizePx - marginPx).coerceAtLeast(marginPx))
                                    val newY = (posY.value + dragAmount.y)
                                        .coerceIn(90f, (maxHeightPx - buttonSizePx - 90f).coerceAtLeast(90f))
                                    posX.snapTo(newX)
                                    posY.snapTo(newY)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.armedCustomGesture != null) IosBlueDark
                                    else Color.White.copy(alpha = 0.88f)
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Non-blocking controller for in-app locked custom gestures:
 * - While unlocked: [ArmedGesturePlacementReticle] lets the user drag and tap-to-lock.
 * - Immediately upon locking: the reticle is completely removed from composition (ZERO blocking layer!),
 *   leaving every button/switch/row underneath 100% natively touchable at all times.
 * - A passive root-level [PointerEventPass.Initial] observer detects touches within the locked
 *   coordinate radius without consuming them, waits ~10ms so the native button click registers cleanly,
 *   then injects genuine [InputDevice.SOURCE_TOUCHSCREEN] smooth Bezier drag events onto [localView].
 */
class LockedGestureAnchorState {
    var gestureId by mutableStateOf<String?>(null)
        private set
    var anchorX by mutableStateOf(0f)
    var anchorY by mutableStateOf(0f)
    var isLocked by mutableStateOf(false)

    @Volatile
    var isInjectingSynthetic: Boolean = false
        private set

    fun syncWithArmedGesture(
        gesture: CustomGesture?,
        containerWidthPx: Float,
        containerHeightPx: Float,
        marginPx: Float
    ) {
        if (gesture == null) {
            gestureId = null
            isLocked = false
            return
        }
        if (gestureId != gesture.id && containerWidthPx > 0f && containerHeightPx > 0f) {
            gestureId = gesture.id
            isLocked = false
            val starts = gesture.strokes.mapNotNull { it.firstOrNull() }
            val cx = if (starts.isEmpty()) 0.5f else starts.map { it.xNorm }.average().toFloat()
            val cy = if (starts.isEmpty()) 0.55f else starts.map { it.yNorm }.average().toFloat()
            anchorX = (cx * containerWidthPx).coerceIn(marginPx, (containerWidthPx - marginPx).coerceAtLeast(marginPx))
            anchorY = (cy * containerHeightPx).coerceIn(marginPx, (containerHeightPx - marginPx).coerceAtLeast(marginPx))
        }
    }

    fun lockAtCurrentPosition() {
        isLocked = true
    }

    fun dispatchRecordedGestureInApp(
        gesture: CustomGesture,
        localView: View,
        originX: Float,
        originY: Float,
        scope: CoroutineScope
    ) {
        if (isInjectingSynthetic) return
        val activeStrokes = gesture.strokes.filter { it.isNotEmpty() }
        if (activeStrokes.isEmpty()) return

        val hasDragStroke = activeStrokes.any { s ->
            s.size >= 2 && hypot(s.last().xNorm - s.first().xNorm, s.last().yNorm - s.first().yNorm) > 0.015f
        }
        // If user recorded only a stationary tap, the real unblocked native tap ALREADY clicked the button!
        if (!hasDragStroke) return

        val starts = activeStrokes.mapNotNull { it.firstOrNull() }
        val startCx = if (starts.isEmpty()) 0.5f else starts.map { it.xNorm }.average().toFloat()
        val startCy = if (starts.isEmpty()) 0.55f else starts.map { it.yNorm }.average().toFloat()

        isInjectingSynthetic = true
        scope.launch {
            try {
                // Imperceptible 10ms micro-delay so the underlying native button press finishes cleanly first
                delay(10L)

                val wF = localView.width.coerceAtLeast(1).toFloat()
                val hF = localView.height.coerceAtLeast(1).toFloat()
                val safeOriginX = originX.coerceIn(2f, wF - 2f)
                val safeOriginY = originY.coerceIn(2f, hF - 2f)
                val deltaX = (safeOriginX / wF) - startCx
                val deltaY = (safeOriginY / hF) - startCy

                val count = activeStrokes.size
                val props = Array(count) { idx ->
                    MotionEvent.PointerProperties().apply {
                        id = idx
                        toolType = MotionEvent.TOOL_TYPE_FINGER
                    }
                }
                val coords = Array(count) { idx ->
                    val firstPt = activeStrokes[idx].first()
                    MotionEvent.PointerCoords().apply {
                        x = ((firstPt.xNorm + deltaX) * wF).coerceIn(2f, wF - 2f)
                        y = ((firstPt.yNorm + deltaY) * hF).coerceIn(2f, hF - 2f)
                        pressure = 1f
                        size = 1f
                    }
                }

                val downTime = SystemClock.uptimeMillis()
                val firstDown = MotionEvent.obtain(
                    downTime, downTime, MotionEvent.ACTION_DOWN,
                    1, arrayOf(props[0]), arrayOf(coords[0]),
                    0, 0, 1f, 1f, 0, 0,
                    InputDevice.SOURCE_TOUCHSCREEN, 0
                )
                localView.dispatchTouchEvent(firstDown)
                firstDown.recycle()

                for (p in 1 until count) {
                    val pDown = MotionEvent.obtain(
                        downTime, SystemClock.uptimeMillis(),
                        MotionEvent.ACTION_POINTER_DOWN or (p shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                        p + 1, props.copyOf(p + 1), coords.copyOf(p + 1),
                        0, 0, 1f, 1f, 0, 0,
                        InputDevice.SOURCE_TOUCHSCREEN, 0
                    )
                    localView.dispatchTouchEvent(pDown)
                    pDown.recycle()
                }

                val rawDur = activeStrokes.maxOfOrNull { it.lastOrNull()?.timeMs ?: 300L }?.coerceAtLeast(60L) ?: 300L
                val totalDur = (rawDur * 0.20f).toLong().coerceIn(85L, 120L)
                val steps = 12
                val stepDelay = (totalDur / steps).coerceAtLeast(7L)

                for (step in 1..steps) {
                    delay(stepDelay)
                    val frac = step.toFloat() / steps.toFloat()
                    for (idx in 0 until count) {
                        val sampled = sampleStrokeAt(activeStrokes[idx], frac * rawDur)
                        coords[idx].x = ((sampled.currentPoint.xNorm + deltaX) * wF).coerceIn(2f, wF - 2f)
                        coords[idx].y = ((sampled.currentPoint.yNorm + deltaY) * hF).coerceIn(2f, hF - 2f)
                    }
                    val moveEv = MotionEvent.obtain(
                        downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                        count, props, coords,
                        0, 0, 1f, 1f, 0, 0,
                        InputDevice.SOURCE_TOUCHSCREEN, 0
                    )
                    localView.dispatchTouchEvent(moveEv)
                    moveEv.recycle()
                }

                for (p in count - 1 downTo 1) {
                    val pUp = MotionEvent.obtain(
                        downTime, SystemClock.uptimeMillis(),
                        MotionEvent.ACTION_POINTER_UP or (p shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                        p + 1, props.copyOf(p + 1), coords.copyOf(p + 1),
                        0, 0, 1f, 1f, 0, 0,
                        InputDevice.SOURCE_TOUCHSCREEN, 0
                    )
                    localView.dispatchTouchEvent(pUp)
                    pUp.recycle()
                }

                val lastUp = MotionEvent.obtain(
                    downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP,
                    1, arrayOf(props[0]), arrayOf(coords[0]),
                    0, 0, 1f, 1f, 0, 0,
                    InputDevice.SOURCE_TOUCHSCREEN, 0
                )
                localView.dispatchTouchEvent(lastUp)
                lastUp.recycle()

                withFrameNanos { }
            } finally {
                isInjectingSynthetic = false
            }
        }
    }
}

/**
 * Passive root-level modifier that listens for touches within the locked gesture coordinate
 * WITHOUT consuming or blocking any pointer events, so every underlying button/control stays
 * 100% natively touchable while also triggering the recorded gesture path after a 10ms micro-delay.
 */
fun Modifier.passiveLockedGestureObserver(
    armedGesture: CustomGesture?,
    systemServiceRunning: Boolean,
    lockedState: LockedGestureAnchorState,
    localView: View,
    scope: CoroutineScope
): Modifier {
    if (systemServiceRunning || armedGesture == null || !lockedState.isLocked) {
        return this
    }
    return this.pointerInput(armedGesture.id, lockedState.isLocked, lockedState.anchorX, lockedState.anchorY) {
        val hitRadiusPx = 48.dp.toPx()
        awaitEachGesture {
            // Observe on Initial pass and NEVER call consume() so underlying buttons receive 100% real native touches!
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (lockedState.isInjectingSynthetic) return@awaitEachGesture

            val downPos = down.position
            val dist = hypot(downPos.x - lockedState.anchorX, downPos.y - lockedState.anchorY)
            if (dist > hitRadiusPx) return@awaitEachGesture

            // Passively wait for finger release without consuming ANY event
            var releasePos = downPos
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                releasePos = change.position
                if (!change.pressed) break
            }

            // Trigger recorded drag/swipe 10ms after release while native tap already fired underneath
            if (!lockedState.isInjectingSynthetic) {
                lockedState.dispatchRecordedGestureInApp(
                    gesture = armedGesture,
                    localView = localView,
                    originX = releasePos.x,
                    originY = releasePos.y,
                    scope = scope
                )
            }
        }
    }
}

/**
 * Compact draggable target reticle shown ONLY while positioning the custom gesture.
 * Tapping it locks the coordinate and removes this reticle completely from composition (zero blocking layer).
 */
@Composable
private fun ArmedGesturePlacementReticle(
    gesture: CustomGesture,
    lockedState: LockedGestureAnchorState,
    containerWidthPx: Float,
    containerHeightPx: Float
) {
    val density = LocalDensity.current
    val targetSizeDp = 76.dp
    val targetSizePx = with(density) { targetSizeDp.toPx() }

    val swipeAngle = remember(gesture.id, gesture.strokes) {
        val s = gesture.strokes.firstOrNull()
        if (s != null && s.size >= 2) {
            val dx = s.last().xNorm - s.first().xNorm
            val dy = s.last().yNorm - s.first().yNorm
            if (hypot(dx, dy) > 0.03f) atan2(dy, dx) else null
        } else null
    }

    val leftPx = (lockedState.anchorX - targetSizePx / 2f).roundToInt()
    val topPx = (lockedState.anchorY - targetSizePx / 2f).roundToInt()

    Box(
        modifier = Modifier
            .offset { IntOffset(leftPx, topPx) }
            .size(targetSizeDp)
            .pointerInput(gesture.id, containerWidthPx, containerHeightPx) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    lockedState.anchorX = (lockedState.anchorX + dragAmount.x).coerceIn(
                        targetSizePx / 2f,
                        (containerWidthPx - targetSizePx / 2f).coerceAtLeast(targetSizePx / 2f)
                    )
                    lockedState.anchorY = (lockedState.anchorY + dragAmount.y).coerceIn(
                        targetSizePx / 2f,
                        (containerHeightPx - targetSizePx / 2f).coerceAtLeast(targetSizePx / 2f)
                    )
                }
            }
            .pointerInput(gesture.id) {
                detectTapGestures {
                    // Lock coordinate & immediately unmount this reticle so ZERO blocking layer remains!
                    lockedState.lockAtCurrentPosition()
                }
            }
            .testTag("armed_custom_gesture_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f - 4.dp.toPx()
            val r = 23.dp.toPx()
            drawCircle(color = IosBlueDark.copy(alpha = 0.28f), radius = r + 6.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = Color(0xBE1C1C20), radius = r, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF32D7FF), radius = r, center = Offset(cx, cy), style = Stroke(width = 2.4.dp.toPx()))
            drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = Offset(cx, cy))

            swipeAngle?.let { ang ->
                val len = 14.dp.toPx()
                val ex = cx + cos(ang) * len
                val ey = cy + sin(ang) * len
                drawLine(Color(0xFF32D7FF), Offset(cx, cy), Offset(ex, ey), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        Text(
            text = "Tap to Lock",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun AssistiveRadialMenu(
    icons: List<String>,
    customGestures: List<CustomGesture>,
    showingCustomSubmenu: Boolean,
    onOpenCustomSubmenu: () -> Unit,
    onBackFromCustom: () -> Unit,
    onSelectAction: (String) -> Unit,
    onSelectGesture: (CustomGesture) -> Unit,
    onCreateNewGesture: () -> Unit
) {
    val panelSize = 296.dp
    val radiusDp = 96.dp

    Box(
        modifier = Modifier
            .size(panelSize)
            .shadow(24.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xEB1E1E22))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(32.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("assistive_radial_menu"),
        contentAlignment = Alignment.Center
    ) {
        if (!showingCustomSubmenu) {
            val count = icons.size.coerceAtLeast(1)
            icons.forEachIndexed { idx, label ->
                val angleRad = (-PI / 2.0) + (2.0 * PI * idx / count)
                val xOff = (cos(angleRad) * radiusDp.value).dp
                val yOff = (sin(angleRad) * radiusDp.value).dp

                Column(
                    modifier = Modifier
                        .offset(x = xOff, y = yOff)
                        .width(86.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (label == "Custom") onOpenCustomSubmenu()
                            else onSelectAction(label)
                        }
                        .padding(vertical = 4.dp)
                        .testTag("assistive_menu_item_${label.lowercase().replace(" ", "_")}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = assistiveIconFor(label),
                            contentDescription = label,
                            tint = if (label == "Siri") Color(0xFF9E7BFF) else Color.White,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            // Exact iOS 3x3 Custom Submenu Grid matching video frame 00:31!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                // Row 1: Pinch and Rotate | Long Press | Double-Tap
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CustomSubmenuCell("Pinch and\nRotate", Icons.Rounded.Pinch) {
                        onSelectAction("Pinch and Rotate")
                    }
                    CustomSubmenuCell("Long Press", Icons.Rounded.TouchApp) {
                        onSelectAction("Long Press")
                    }
                    CustomSubmenuCell("Double-Tap", Icons.Rounded.RadioButtonChecked) {
                        onSelectAction("Double-Tap")
                    }
                }

                // Row 2: Hold and Drag | Back Arrow | First Custom Gesture
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomSubmenuCell("Hold and\nDrag", Icons.Rounded.PanToolAlt) {
                        onSelectAction("Hold and Drag")
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(onClick = onBackFromCustom)
                            .testTag("assistive_custom_back"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    val g0 = customGestures.getOrNull(0)
                    if (g0 != null) {
                        CustomSubmenuCell(g0.name, Icons.Rounded.Star, tint = Color.White) {
                            onSelectGesture(g0)
                        }
                    } else {
                        CustomSubmenuCell("New", Icons.Rounded.AddBox) { onCreateNewGesture() }
                    }
                }

                // Row 3: Custom Gesture 2, 3, or [+] Create New slots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (slot in 1..3) {
                        val g = customGestures.getOrNull(slot)
                        if (g != null) {
                            CustomSubmenuCell(g.name, Icons.Rounded.Star, tint = Color.White) {
                                onSelectGesture(g)
                            }
                        } else {
                            CustomSubmenuCell("", Icons.Rounded.AddBox, tint = Color.White.copy(alpha = 0.72f)) {
                                onCreateNewGesture()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomSubmenuCell(
    label: String,
    icon: ImageVector,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label.ifBlank { "Add Custom Gesture" },
            tint = tint,
            modifier = Modifier.size(30.dp)
        )
        if (label.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Simultaneous multi-touch replay when tapping a saved gesture directly in AssistiveTouch settings.
 */
@Composable
private fun SimultaneousGestureReplayOverlay(gesture: CustomGesture) {
    val progress = remember(gesture.id) { Animatable(0f) }
    val (rawMaxMs, animDurationMs) = remember(gesture.id, gesture.strokes) {
        computeGestureDurationMs(gesture.strokes)
    }

    LaunchedEffect(gesture.id) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(animDurationMs, easing = LinearEasing))
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val elapsedMs = progress.value * rawMaxMs
        gesture.strokes.forEach { stroke ->
            if (stroke.isEmpty()) return@forEach
            val sampled = sampleStrokeAt(stroke, elapsedMs)
            if (sampled.visiblePoints.size > 1) {
                drawGestureStroke(
                    stroke = sampled.visiblePoints,
                    brush = Brush.linearGradient(listOf(IosBlueDark, IosTealDark)),
                    strokeWidthPx = 28.dp.toPx()
                )
            }
            val tip = Offset(
                sampled.currentPoint.xNorm * size.width,
                sampled.currentPoint.yNorm * size.height
            )
            drawCircle(
                color = IosBlueDark.copy(alpha = 0.35f),
                radius = 28.dp.toPx(),
                center = tip
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = 18.dp.toPx(),
                center = tip
            )
        }
    }
}

fun assistiveIconFor(action: String): ImageVector = when (action) {
    "Notification Centre" -> Icons.Rounded.Notifications
    "Custom" -> Icons.Rounded.Star
    "Device" -> Icons.Rounded.PhoneIphone
    "Home" -> Icons.Rounded.RadioButtonChecked
    "Control Centre" -> Icons.Rounded.Tune
    "Siri" -> Icons.Rounded.AutoAwesome
    "Screenshot" -> Icons.Rounded.CameraAlt
    "Lock Screen" -> Icons.Rounded.Lock
    else -> Icons.Rounded.RadioButtonChecked
}
