package com.example

import android.content.Context
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.model.CustomGesture
import com.example.model.GesturePoint
import com.example.ui.overlay.LockedGestureAnchorState
import com.example.ui.overlay.passiveLockedGestureObserver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LockedGesturePassThroughTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class RecordingView(context: Context) : View(context) {
        data class RecordedEvent(val action: Int, val source: Int, val x: Float, val y: Float)
        val events = mutableListOf<RecordedEvent>()

        override fun dispatchTouchEvent(event: MotionEvent): Boolean {
            events.add(RecordedEvent(event.actionMasked, event.source, event.x, event.y))
            return true
        }
    }

    @Test
    fun tappingLockedSpot_clicksUnderlyingButton_andDispatchesUpwardSwipe() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val recordingView = RecordingView(context).apply {
            measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
            )
            layout(0, 0, 1080, 1920)
        }

        val upwardSwipe = CustomGesture(
            id = "test_upward",
            name = "Upward Swipe",
            strokes = listOf(
                listOf(
                    GesturePoint(xNorm = 0.5f, yNorm = 0.75f, timeMs = 0L),
                    GesturePoint(xNorm = 0.5f, yNorm = 0.50f, timeMs = 150L),
                    GesturePoint(xNorm = 0.5f, yNorm = 0.25f, timeMs = 300L)
                )
            )
        )

        val lockedState = LockedGestureAnchorState().apply {
            syncWithArmedGesture(upwardSwipe, 1080f, 1920f, 40f)
            anchorX = 120f
            anchorY = 120f
            lockAtCurrentPosition()
        }

        var underlyingButtonClicks = 0

        composeRule.setContent {
            val scope = rememberCoroutineScope()
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .passiveLockedGestureObserver(
                        armedGesture = upwardSwipe,
                        systemServiceRunning = false,
                        lockedState = lockedState,
                        localView = recordingView,
                        scope = scope
                    ),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { underlyingButtonClicks++ },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("underlying_fire_button")
                ) {
                    Text("Fire")
                }
            }
        }

        composeRule.waitForIdle()

        // Tap right on the locked spot (center of 240dp box == 120px at 1.0 density in Robolectric)
        composeRule.onNodeWithTag("underlying_fire_button").performClick()
        composeRule.waitForIdle()

        // 1. Underlying button MUST have received the native click immediately without blocking
        assertEquals("Underlying button must be natively clickable under locked gesture", 1, underlyingButtonClicks)

        // Advance compose clock / main thread to allow the 10ms micro-delay + 120ms gesture frames to finish
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        // 2. Recorded upward swipe gesture MUST have dispatched real SOURCE_TOUCHSCREEN events
        assertTrue("Expected ACTION_DOWN + MOVE + ACTION_UP events, got ${recordingView.events.size}", recordingView.events.size >= 4)
        assertEquals(MotionEvent.ACTION_DOWN, recordingView.events.first().action)
        assertEquals(MotionEvent.ACTION_UP, recordingView.events.last().action)
        assertTrue(
            "Every synthetic event must have InputDevice.SOURCE_TOUCHSCREEN",
            recordingView.events.all { it.source == InputDevice.SOURCE_TOUCHSCREEN }
        )
        assertTrue(
            "Upward swipe must move Y strictly upward (endY < startY): start=${recordingView.events.first().y}, end=${recordingView.events.last().y}",
            recordingView.events.last().y < recordingView.events.first().y
        )
    }
}
