package com.klaudjoshkurta.microinteraction

import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.filters.SdkSuppress
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@SdkSuppress(minSdkVersion = 26)
class SignaturePadTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun frameExpandsOnAllFourSidesOfTheButton() {
        compose.onNodeWithText("Signature Pad").performClick()
        val start = compose.onNodeWithText("Start Signing")
        val button = start.fetchSemanticsNode().boundsInWindow
        compose.mainClock.autoAdvance = false
        start.performClick()
        compose.mainClock.advanceTimeBy(120)
        val frame = compose.onNodeWithTag("SignatureFrame")
        val midway = frame.fetchSemanticsNode().boundsInWindow
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        val expanded = frame.fetchSemanticsNode().boundsInWindow
        val finish = compose.onNodeWithText("Finish Signing").fetchSemanticsNode().boundsInWindow
        val inset = with(compose.density) { 10.dp.toPx() }
        assertTrue(kotlin.math.abs(finish.left - expanded.left - inset) <= 1f)
        assertTrue(kotlin.math.abs(expanded.right - finish.right - inset) <= 1f)
        for ((inner, outer) in listOf(button to midway, midway to expanded)) {
            assertTrue(outer.left < inner.left && outer.right > inner.right)
            assertTrue(outer.top < inner.top && outer.bottom > inner.bottom)
            assertTrue((outer.center - inner.center).getDistance() <= 2f)
        }
    }

    @Test
    fun rapidStrokesIncludeLiftAndBatchedSamplesAfterReopening() {
        compose.onNodeWithText("Signature Pad").performClick()
        compose.onNodeWithText("Start Signing").performClick()
        val pad = compose.onNodeWithContentDescription("Draw your signature here")
        compose.waitForIdle()
        val bounds = pad.fetchSemanticsNode().boundsInWindow
        // Dispatch in a single frame, without relying on the emulator's swipe timing.
        compose.runOnIdle {
            val start = SystemClock.uptimeMillis()
            fun send(action: Int, x: Float, y: Float, time: Long, batch: Boolean = false) {
                val event = MotionEvent.obtain(
                    start, start + time, action,
                    bounds.left + bounds.width * x, bounds.top + bounds.height * y, 0,
                )
                event.source = InputDevice.SOURCE_TOUCHSCREEN
                if (batch) {
                    event.addBatch(start + time + 1, bounds.center.x, bounds.center.y, 1f, 1f, 0)
                }
                compose.activity.dispatchTouchEvent(event)
                event.recycle()
            }
            send(MotionEvent.ACTION_DOWN, .1f, .2f, 0)
            send(MotionEvent.ACTION_UP, .9f, .2f, 1)
            send(MotionEvent.ACTION_DOWN, .1f, .5f, 2)
            send(MotionEvent.ACTION_MOVE, .3f, .9f, 3, batch = true)
            send(MotionEvent.ACTION_UP, .9f, .5f, 5)
        }
        fun checkInk() {
            compose.waitForIdle()
            val pixels = pad.captureToImage().toPixelMap()
            fun dark(x: Float, y: Float) =
                pixels[(pixels.width * x).toInt(), (pixels.height * y).toInt()].luminance() < .4f
            assertTrue("Lift without a move", dark(.9f, .2f))
            assertTrue("Final segment", dark(.9f, .5f))
            assertTrue("Batched curve", (0 until pixels.height).any { dark(.3f, it.toFloat() / pixels.height) && it > pixels.height * .65f })
        }
        checkInk()
        compose.onNodeWithText("Finish Signing").performClick()
        compose.onNodeWithContentDescription("Edit signature").performClick()
        checkInk()
        compose.onNodeWithContentDescription("Clear signature").performClick()
        compose.onNodeWithText("Finish Signing").assertIsNotEnabled()
    }
}
