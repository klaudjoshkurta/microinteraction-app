package com.klaudjoshkurta.microinteraction

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ZipperTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun shortPullReturnsAndLongDragsSwitchBothWays() {
        compose.onNodeWithText("Zipper Toggle").performScrollTo().performClick()
        val zipper = compose.onNodeWithContentDescription("Zipper Toggle")
        zipper.assertIsOff().performTouchInput { swipeUp(startY = height * .8f, endY = height * .6f) }
        zipper.assertIsOff().performTouchInput { swipeUp() }
        zipper.assertIsOn().performTouchInput { swipeDown() }
        zipper.assertIsOff().performTouchInput { click() }
        zipper.assertIsOn()
    }
}
