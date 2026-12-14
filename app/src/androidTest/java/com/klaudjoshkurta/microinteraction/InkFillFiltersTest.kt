package com.klaudjoshkurta.microinteraction

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InkFillFiltersTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun selectedFiltersStayBesideTheCount() {
        compose.onNodeWithText("Ink Fill Filters").performClick()
        val cycling = compose.onNodeWithContentDescription("Cycling")
        val tennis = compose.onNodeWithContentDescription("Tennis")
        fun verify(count: Int, first: SemanticsNodeInteraction, second: SemanticsNodeInteraction) {
            compose.onNodeWithContentDescription("$count results").assertIsDisplayed()
            val left = first.fetchSemanticsNode().boundsInWindow
            val right = second.fetchSemanticsNode().boundsInWindow
            assertTrue(left.center.x < right.center.x)
        }
        verify(24, cycling, tennis)
        tennis.performClick()
        tennis.assertIsOn()
        verify(16, tennis, cycling)
        cycling.performClick()
        verify(11, tennis, cycling)
        tennis.performClick()
        tennis.assertIsOff()
        cycling.assertIsOn()
        verify(17, cycling, tennis)
        cycling.performClick()
        verify(24, cycling, tennis)
    }
}
