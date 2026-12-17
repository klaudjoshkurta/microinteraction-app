package com.klaudjoshkurta.microinteraction.ui.navigation

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.microinteraction.R
import com.klaudjoshkurta.microinteraction.ui.components.AppTopBar
import com.klaudjoshkurta.microinteraction.ui.components.InteractionSourceCredit
import com.klaudjoshkurta.microinteraction.ui.datescrubber.DateScrubberScreen
import com.klaudjoshkurta.microinteraction.ui.durationeditor.DurationEditorScreen
import com.klaudjoshkurta.microinteraction.ui.home.HomeScreen
import com.klaudjoshkurta.microinteraction.ui.home.HomeItem
import com.klaudjoshkurta.microinteraction.ui.inkfillfilters.InkFillFiltersScreen
import com.klaudjoshkurta.microinteraction.ui.ratioslider.RatioSliderScreen
import com.klaudjoshkurta.microinteraction.ui.scribblechecklist.ScribbleChecklistScreen
import com.klaudjoshkurta.microinteraction.ui.signaturepad.SignaturePadScreen
import com.klaudjoshkurta.microinteraction.ui.peel.PeelScreen
import com.klaudjoshkurta.microinteraction.ui.liquidvolume.LiquidVolumeScreen
import com.klaudjoshkurta.microinteraction.ui.zipper.ZipperScreen
import kotlinx.serialization.Serializable

@Serializable
private data object Home : NavKey

private data class Interaction(
    val key: NavKey,
    val homeItem: HomeItem,
    @StringRes val description: Int,
    @ArrayRes val implementationNotes: Int,
    val source: InteractionSourceCredit? = null,
    val screen: @Composable () -> Unit,
)

@Serializable
private data object DurationEditor : NavKey

@Serializable
private data object SignaturePad : NavKey

@Serializable
private data object ScribbleChecklist : NavKey

@Serializable
private data object InkFillFilters : NavKey

@Serializable
private data object DateScrubber : NavKey

@Serializable
private data object RatioSlider : NavKey

@Serializable
private data object Peel : NavKey

@Serializable
private data object LiquidVolume : NavKey

@Serializable
private data object Zipper : NavKey

private val interactions = listOf(
    Interaction(
        key = DurationEditor,
        homeItem = HomeItem(R.string.duration_title, R.string.duration_hint, Icons.Rounded.Schedule),
        description = R.string.duration_description,
        implementationNotes = R.array.duration_implementation,
        source = InteractionSourceCredit(
            label = R.string.duration_source,
            url = "https://gr.pinterest.com/pin/898397825676126262/",
        ),
    ) { DurationEditorScreen() },
    Interaction(
        key = SignaturePad,
        homeItem = HomeItem(R.string.signature_title, R.string.signature_hint, Icons.Rounded.Draw),
        description = R.string.signature_description,
        implementationNotes = R.array.signature_implementation,
        source = InteractionSourceCredit(
            label = R.string.signature_source,
            url = "https://gr.pinterest.com/pin/963559282796104897/",
        ),
    ) { SignaturePadScreen() },
    Interaction(
        key = ScribbleChecklist,
        homeItem = HomeItem(R.string.checklist_title, R.string.checklist_hint, Icons.Rounded.Checklist),
        description = R.string.checklist_description,
        implementationNotes = R.array.checklist_implementation,
        source = InteractionSourceCredit(
            label = R.string.checklist_source,
            url = "https://gr.pinterest.com/pin/858709853987094226/",
        ),
    ) { ScribbleChecklistScreen() },
    Interaction(
        key = InkFillFilters,
        homeItem = HomeItem(R.string.filters_title, R.string.filters_hint, Icons.Rounded.FilterAlt),
        description = R.string.filters_description,
        implementationNotes = R.array.filters_implementation,
        source = InteractionSourceCredit(
            label = R.string.filters_source,
            url = "https://x.com/soybonjour/status/2118757029833499003",
        ),
    ) { InkFillFiltersScreen() },
    Interaction(
        key = DateScrubber,
        homeItem = HomeItem(R.string.scrubber_title, R.string.scrubber_hint, Icons.Rounded.CalendarMonth),
        description = R.string.scrubber_description,
        implementationNotes = R.array.scrubber_implementation,
        source = InteractionSourceCredit(
            label = R.string.scrubber_source,
            url = "https://gr.pinterest.com/pin/297167275434321388/",
        ),
    ) { DateScrubberScreen() },
    Interaction(
        key = RatioSlider,
        homeItem = HomeItem(R.string.ratio_title, R.string.ratio_hint, Icons.Rounded.Coffee),
        description = R.string.ratio_description,
        implementationNotes = R.array.ratio_implementation,
        source = InteractionSourceCredit(
            label = R.string.ratio_source,
            url = "https://gr.pinterest.com/pin/1114781714047517638/",
        ),
    ) { RatioSliderScreen() },
    Interaction(
        key = Peel,
        homeItem = HomeItem(R.string.peel_title, R.string.peel_hint, Icons.Rounded.Layers),
        description = R.string.peel_description,
        implementationNotes = R.array.peel_implementation,
    ) { PeelScreen() },
    Interaction(
        key = LiquidVolume,
        homeItem = HomeItem(R.string.volume_title, R.string.volume_hint, Icons.AutoMirrored.Rounded.VolumeUp),
        description = R.string.volume_description,
        implementationNotes = R.array.volume_implementation,
    ) { LiquidVolumeScreen() },
    Interaction(
        key = Zipper,
        homeItem = HomeItem(R.string.zipper_title, R.string.zipper_hint, Icons.Rounded.Lock),
        description = R.string.zipper_description,
        implementationNotes = R.array.zipper_implementation,
    ) { ZipperScreen() },
)

private val destinations = interactions.associateBy { it.homeItem }

private fun screenTransition(direction: Int, returning: Boolean): ContentTransform {
    val slide = tween<IntOffset>(durationMillis = 320, easing = FastOutSlowInEasing)
    return if (returning) {
        // Keep the departing detail above Home throughout a back gesture.
        ContentTransform(
            targetContentEnter = slideInHorizontally(slide) { -direction * it / 4 },
            initialContentExit = slideOutHorizontally(slide) { direction * it },
            targetContentZIndex = -1f,
        )
    } else {
        slideInHorizontally(slide) { direction * it } togetherWith
            slideOutHorizontally(slide) { -direction * it / 4 }
    }
}

@Composable
internal fun AppNavigation() {
    val backStack = rememberNavBackStack(Home)
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    Surface(Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            transitionSpec = { screenTransition(direction, returning = false) },
            popTransitionSpec = { screenTransition(direction, returning = true) },
            predictivePopTransitionSpec = { screenTransition(direction, returning = true) },
            entryProvider = entryProvider {
                entry<Home> {
                    HomeScreen(
                        entries = destinations.keys.toList(),
                        onInteractionClick = { item ->
                            if (backStack.lastOrNull() == Home) backStack.add(destinations.getValue(item).key)
                        },
                    )
                }
                interactions.forEach { interaction ->
                    entry(interaction.key) {
                        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                            AppTopBar(
                                title = stringResource(interaction.homeItem.title),
                                description = stringResource(interaction.description),
                                implementationNotes = stringArrayResource(interaction.implementationNotes).asList(),
                                source = interaction.source,
                                onBack = {
                                    if (backStack.lastOrNull() == interaction.key) {
                                        backStack.removeLastOrNull()
                                    }
                                },
                            )
                            interaction.screen()
                        }
                    }
                }
            },
        )
    }
}
