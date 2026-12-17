package com.klaudjoshkurta.microinteraction

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class LiquidVolumeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun tapDragAndAccessibleAdjustmentChangeTheLevel() {
        compose.onNodeWithText("Liquid Volume").performScrollTo().performClick()
        val slider = compose.onNodeWithContentDescription("Simulated volume")
        slider.performTouchInput { click(center) }
        slider.assertRangeInfoEquals(androidx.compose.ui.semantics.ProgressBarRangeInfo(.5f, 0f..1f))
        slider.performTouchInput { swipe(center, topCenter) }
        slider.assertRangeInfoEquals(androidx.compose.ui.semantics.ProgressBarRangeInfo(1f, 0f..1f))
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
        slider.assertRangeInfoEquals(androidx.compose.ui.semantics.ProgressBarRangeInfo(0f, 0f..1f))
    }
}
