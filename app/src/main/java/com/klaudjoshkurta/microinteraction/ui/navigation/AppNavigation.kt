package com.klaudjoshkurta.microinteraction.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.microinteraction.R
import com.klaudjoshkurta.microinteraction.ui.durationeditor.DurationEditorScreen
import com.klaudjoshkurta.microinteraction.ui.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
private data object Home : NavKey

private data class Interaction(
    val key: NavKey,
    @StringRes val title: Int,
    val screen: @Composable () -> Unit,
)

@Serializable
private data object DurationEditor : NavKey

private val interactions = listOf(
    Interaction(DurationEditor, R.string.duration_title) { DurationEditorScreen() },
)

@Composable
internal fun AppNavigation() {
    val backStack = rememberNavBackStack(Home)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Home> {
                HomeScreen(
                    titles = interactions.map { it.title },
                    onInteractionClick = { index -> backStack.add(interactions[index].key) },
                )
            }
            interactions.forEach { interaction ->
                entry(interaction.key) { interaction.screen() }
            }
        },
    )
}
