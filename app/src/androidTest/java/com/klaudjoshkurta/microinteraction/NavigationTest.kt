package com.klaudjoshkurta.microinteraction

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun toolbarAndSystemBackReturnToTheLibrary() {
        val back = compose.onNodeWithContentDescription("Back")
        val duration = compose.onNodeWithText("Duration Editor")
        duration.performClick()
        back.assertIsDisplayed().performClick()
        back.assertDoesNotExist()
        duration.assertIsDisplayed()

        val ratio = compose.onNodeWithText("Ratio Slider")
        ratio.performScrollTo().performClick()
        compose.onNodeWithContentDescription("Coffee and milk ratio").assertIsDisplayed()
        pressBack()
        back.assertDoesNotExist()
        ratio.assertIsDisplayed()
    }
}
