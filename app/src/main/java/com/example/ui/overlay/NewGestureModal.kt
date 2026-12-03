package com.example.ui.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.GesturePoint
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosDialogTextField
import com.example.ui.theme.IosBlueDark
import com.example.ui.theme.IosTealDark
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal data class SampledStroke(
    val visiblePoints: List<GesturePoint>,
    val currentPoint: GesturePoint,
    val finished: Boolean
)

/**
 * Samples a single stroke at [elapsedMs] using linear interpolation so all strokes in a
 * multi-touch custom gesture move together simultaneously in lockstep, exactly like iOS.
 */
internal fun sampleStrokeAt(stroke: List<GesturePoint>, elapsedMs: Float): SampledStroke {
    if (stroke.isEmpty()) {
        val zero = GesturePoint(0.5f, 0.5f, 0L)
        return SampledStroke(emptyList(), zero, finished = true)
    }
    if (stroke.size == 1) {
        return SampledStroke(stroke, stroke.first(), finished = elapsedMs > 280f)
    }
    val first = stroke.first()
    val last = stroke.last()
    if (elapsedMs <= first.timeMs.toFloat()) {
        return SampledStroke(listOf(first), first, finished = false)
    }
    if (elapsedMs >= last.timeMs.toFloat()) {
        return SampledStroke(stroke, last, finished = true)
    }

    val visible = ArrayList<GesturePoint>(stroke.size)
    visible.add(first)
    for (i in 0 until stroke.lastIndex) {
        val a = stroke[i]
        val b = stroke[i + 1]
        if (elapsedMs >= b.timeMs.toFloat()) {
            visible.add(b)
        } else {
            val dt = (b.timeMs - a.timeMs).coerceAtLeast(1L).toFloat()
            val frac = ((elapsedMs - a.timeMs.toFloat()) / dt).coerceIn(0f, 1f)
            val interp = GesturePoint(
                xNorm = a.xNorm + (b.xNorm - a.xNorm) * frac,
                yNorm = a.yNorm + (b.yNorm - a.yNorm) * frac,
                timeMs = elapsedMs.toLong()
            )
            visible.add(interp)
            return SampledStroke(visible, interp, finished = false)
        }
    }
    return SampledStroke(stroke, last, finished = true)
}

internal fun computeGestureDurationMs(strokes: List<List<GesturePoint>>): Pair<Float, Int> {
    val rawMax = strokes.maxOfOrNull { it.lastOrNull()?.timeMs ?: 0L }?.toFloat()?.coerceAtLeast(1f) ?: 1f
    val animDurationMs = (rawMax * 0.45f).toInt().coerceIn(200, 1300)
    return rawMax to animDurationMs
}

@Composable
fun NewGestureModalSheet(
    visible: Boolean,
    recordedStrokes: List<List<GesturePoint>>,
    onAddStroke: (List<GesturePoint>) -> Unit,
    onClearStrokes: () -> Unit,
    onCancel: () -> Unit,
    onSaveGesture: (String, List<List<GesturePoint>>) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(280)),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(240))
    ) {
        NewGestureRecorderContent(
            recordedStrokes = recordedStrokes,
            onAddStroke = onAddStroke,
            onClearStrokes = onClearStrokes,
            onCancel = onCancel,
            onSaveGesture = onSaveGesture
        )
    }
}

@Composable
private fun NewGestureRecorderContent(
    recordedStrokes: List<List<GesturePoint>>,
    onAddStroke: (List<GesturePoint>) -> Unit,
    onClearStrokes: () -> Unit,
    onCancel: () -> Unit,
    onSaveGesture: (String, List<List<GesturePoint>>) -> Unit
) {
    val scope = rememberCoroutineScope()
    val activeStroke = remember { mutableStateListOf<GesturePoint>() }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var isDrawing by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var gestureName by remember { mutableStateOf("") }
    var strokeStartMs by remember { mutableLongStateOf(0L) }

    val progressAnim = remember { Animatable(0f) }
    var playJob by remember { mutableStateOf<Job?>(null) }

    val hasStrokes = recordedStrokes.isNotEmpty() || activeStroke.isNotEmpty()

    fun stopPlayback() {
        playJob?.cancel()
        isPlaying = false
    }

    fun startPlayback() {
        if (recordedStrokes.isEmpty()) return
        stopPlayback()
        isPlaying = true
        val (_, animDurationMs) = computeGestureDurationMs(recordedStrokes)
        playJob = scope.launch {
            progressAnim.snapTo(0f)
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = animDurationMs, easing = LinearEasing)
            )
            isPlaying = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("new_gesture_modal")
    ) {
        // iOS Sheet Header Bar: Cancel | New Gesture | Save
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141416))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.bodyLarge,
                color = IosBlueDark,
                modifier = Modifier
                    .clickable {
                        stopPlayback()
                        onCancel()
                    }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
                    .testTag("new_gesture_cancel")
            )
            Text(
                text = "New Gesture",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Text(
                text = "Save",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (hasStrokes) IosBlueDark else Color(0xFF48484A),
                modifier = Modifier
                    .clickable(enabled = hasStrokes) {
                        stopPlayback()
                        gestureName = ""
                        showNameDialog = true
                    }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
                    .testTag("new_gesture_save")
            )
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFF2C2C2E))

        // Interactive Multi-Touch Gesture Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF000000))
                .onSizeChanged { canvasSize = it }
                .testTag("new_gesture_canvas")
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (isPlaying) stopPlayback()
                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                        val pt = GesturePoint(
                            xNorm = (offset.x / w).coerceIn(0f, 1f),
                            yNorm = (offset.y / h).coerceIn(0f, 1f),
                            timeMs = 0L
                        )
                        onAddStroke(listOf(pt))
                        scope.launch {
                            progressAnim.animateTo(0.18f, tween(140))
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            if (isPlaying) stopPlayback()
                            isDrawing = true
                            // Every new stroke starts at t = 0L so all strokes combine into
                            // one simultaneous multi-touch gesture (exact iOS behavior!)
                            strokeStartMs = System.currentTimeMillis()
                            activeStroke.clear()
                            val w = canvasSize.width.coerceAtLeast(1).toFloat()
                            val h = canvasSize.height.coerceAtLeast(1).toFloat()
                            activeStroke.add(
                                GesturePoint(
                                    xNorm = (startOffset.x / w).coerceIn(0f, 1f),
                                    yNorm = (startOffset.y / h).coerceIn(0f, 1f),
                                    timeMs = 0L
                                )
                            )
                        },
                        onDragEnd = {
                            if (activeStroke.isNotEmpty()) {
                                val finished = activeStroke.toList()
                                activeStroke.clear()
                                onAddStroke(finished)
                                val maxDur = maxOf(
                                    recordedStrokes.maxOfOrNull { it.lastOrNull()?.timeMs ?: 0L } ?: 0L,
                                    finished.lastOrNull()?.timeMs ?: 0L
                                )
                                scope.launch {
                                    progressAnim.animateTo(
                                        (maxDur / 3000f).coerceIn(0.15f, 1f),
                                        tween(180)
                                    )
                                }
                            }
                            isDrawing = false
                        },
                        onDragCancel = {
                            if (activeStroke.isNotEmpty()) {
                                onAddStroke(activeStroke.toList())
                                activeStroke.clear()
                            }
                            isDrawing = false
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val w = canvasSize.width.coerceAtLeast(1).toFloat()
                            val h = canvasSize.height.coerceAtLeast(1).toFloat()
                            val pos = change.position
                            val elapsed = (System.currentTimeMillis() - strokeStartMs).coerceAtLeast(1L)
                            activeStroke.add(
                                GesturePoint(
                                    xNorm = (pos.x / w).coerceIn(0f, 1f),
                                    yNorm = (pos.y / h).coerceIn(0f, 1f),
                                    timeMs = elapsed
                                )
                            )
                            val fill = (elapsed / 3000f).coerceIn(0.06f, 1f)
                            scope.launch { progressAnim.snapTo(fill) }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (!hasStrokes) {
                Column(
                    modifier = Modifier.padding(horizontal = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tap or swipe to create a custom gesture.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF98989D),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "A sequence of gestures will be combined into one multiple-touch gesture.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF98989D),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Stroke & Simultaneous Multi-Touch Playback Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidthPx = 40.dp.toPx()

                if (!isPlaying) {
                    // Previously recorded strokes settle into iOS soft translucent white/gray
                    recordedStrokes.forEach { stroke ->
                        drawGestureStroke(
                            stroke = stroke,
                            brush = Brush.linearGradient(
                                listOf(Color(0xD8D4D4DA), Color(0xE6E5E5EA))
                            ),
                            strokeWidthPx = strokeWidthPx
                        )
                    }
                } else {
                    // Ghost trails of all recorded strokes
                    recordedStrokes.forEach { stroke ->
                        drawGestureStroke(
                            stroke = stroke,
                            brush = Brush.linearGradient(
                                listOf(Color(0x38D4D4DA), Color(0x38E5E5EA))
                            ),
                            strokeWidthPx = strokeWidthPx
                        )
                    }

                    // SIMULTANEOUS MULTI-TOUCH PLAYBACK: EVERY stroke advances together at elapsedMs!
                    val (rawMaxMs, _) = computeGestureDurationMs(recordedStrokes)
                    val elapsedMs = progressAnim.value * rawMaxMs

                    recordedStrokes.forEach { stroke ->
                        val sampled = sampleStrokeAt(stroke, elapsedMs)
                        if (sampled.visiblePoints.isNotEmpty()) {
                            drawGestureStroke(
                                stroke = sampled.visiblePoints,
                                brush = Brush.linearGradient(listOf(IosBlueDark, IosTealDark)),
                                strokeWidthPx = strokeWidthPx * 0.88f
                            )
                            val tip = Offset(
                                sampled.currentPoint.xNorm * size.width,
                                sampled.currentPoint.yNorm * size.height
                            )
                            // Authentic translucent white/blue touch circle moving simultaneously on every stroke
                            drawCircle(
                                color = Color.White.copy(alpha = 0.35f),
                                radius = 26.dp.toPx(),
                                center = tip
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.92f),
                                radius = 17.dp.toPx(),
                                center = tip
                            )
                        }
                    }
                }

                // Active stroke currently being drawn (luminous iOS blue)
                if (activeStroke.isNotEmpty()) {
                    drawGestureStroke(
                        stroke = activeStroke,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF1E88FF), Color(0xFF52C8FF))
                        ),
                        strokeWidthPx = strokeWidthPx
                    )
                    val head = activeStroke.last()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = 22.dp.toPx(),
                        center = Offset(head.xNorm * size.width, head.yNorm * size.height)
                    )
                }
            }
        }

        // Bottom Controls Bar: Progress Track + Play / Clear / Stop
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141416))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3A3A3C))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressAnim.value.coerceIn(0f, 1f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying || isDrawing) IosBlueDark else Color(0xFF8E8E93))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Play",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (recordedStrokes.isNotEmpty() && !isPlaying) IosBlueDark else Color(0xFF48484A),
                    modifier = Modifier
                        .clickable(enabled = recordedStrokes.isNotEmpty() && !isPlaying) {
                            startPlayback()
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("new_gesture_play")
                )

                if (hasStrokes) {
                    Text(
                        text = if (recordedStrokes.size > 1) "${recordedStrokes.size} points • Clear" else "Clear",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF8E8E93),
                        modifier = Modifier
                            .clickable {
                                stopPlayback()
                                activeStroke.clear()
                                onClearStrokes()
                                scope.launch { progressAnim.snapTo(0f) }
                            }
                            .padding(vertical = 6.dp, horizontal = 8.dp)
                            .testTag("new_gesture_clear")
                    )
                }

                Text(
                    text = "Stop",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isPlaying || isDrawing) IosBlueDark else Color(0xFF48484A),
                    modifier = Modifier
                        .clickable(enabled = isPlaying || isDrawing) {
                            stopPlayback()
                            isDrawing = false
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("new_gesture_stop")
                )
            }
        }
    }

    if (showNameDialog) {
        IosAlertDialog(
            title = "New Gesture",
            message = "Enter a name for this gesture.",
            confirmText = "Save",
            dismissText = "Cancel",
            onDismiss = { showNameDialog = false },
            onConfirm = {
                showNameDialog = false
                onSaveGesture(gestureName, recordedStrokes)
            },
            bodyContent = {
                IosDialogTextField(
                    value = gestureName,
                    onValueChange = { gestureName = it },
                    placeholder = "Gesture name"
                )
            }
        )
    }
}

internal fun DrawScope.drawGestureStroke(
    stroke: List<GesturePoint>,
    brush: Brush,
    strokeWidthPx: Float
) {
    if (stroke.isEmpty()) return
    if (stroke.size == 1) {
        val p = stroke.first()
        drawCircle(
            brush = brush,
            radius = strokeWidthPx * 0.55f,
            center = Offset(p.xNorm * size.width, p.yNorm * size.height)
        )
        return
    }
    val path = Path().apply {
        val x0 = stroke[0].xNorm * size.width
        val y0 = stroke[0].yNorm * size.height
        moveTo(x0, y0)
        if (stroke.size == 2) {
            lineTo(stroke[1].xNorm * size.width, stroke[1].yNorm * size.height)
        } else {
            for (i in 1 until stroke.lastIndex) {
                val cx = stroke[i].xNorm * size.width
                val cy = stroke[i].yNorm * size.height
                val nx = stroke[i + 1].xNorm * size.width
                val ny = stroke[i + 1].yNorm * size.height
                quadraticTo(cx, cy, (cx + nx) * 0.5f, (cy + ny) * 0.5f)
            }
            val last = stroke.last()
            lineTo(last.xNorm * size.width, last.yNorm * size.height)
        }
    }
    drawPath(
        path = path,
        brush = brush,
        style = Stroke(
            width = strokeWidthPx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
