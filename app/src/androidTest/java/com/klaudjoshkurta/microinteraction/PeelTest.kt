package com.klaudjoshkurta.microinteraction

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class PeelTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun shortPullReturnsAndFullPullCanBeUndone() {
        compose.onNodeWithText("Peel to Delete").performScrollTo().performClick()
        val note = compose.onNodeWithText("Pick up flowers")
        note.performTouchInput { swipeLeft(startX = width * .92f, endX = width * .5f) }
        note.assertIsDisplayed()
        compose.onNodeWithText("Undo").assertDoesNotExist()
        note.performTouchInput { swipeLeft() }
        note.assertDoesNotExist()
        compose.onNodeWithText("Undo").performClick()
        note.assertIsDisplayed()
    }
}
