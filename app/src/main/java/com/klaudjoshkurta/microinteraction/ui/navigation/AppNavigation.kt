package com.klaudjoshkurta.microinteraction.ui.navigation

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.microinteraction.R
import com.klaudjoshkurta.microinteraction.ui.components.AppTopBar
import com.klaudjoshkurta.microinteraction.ui.components.InteractionSourceCredit
import com.klaudjoshkurta.microinteraction.ui.durationeditor.DurationEditorScreen
import com.klaudjoshkurta.microinteraction.ui.home.HomeScreen
import com.klaudjoshkurta.microinteraction.ui.signaturepad.SignaturePadScreen
import kotlinx.serialization.Serializable

@Serializable
private data object Home : NavKey

private data class Interaction(
    val key: NavKey,
    @StringRes val title: Int,
    @StringRes val description: Int,
    @ArrayRes val implementationNotes: Int,
    val source: InteractionSourceCredit? = null,
    val screen: @Composable () -> Unit,
)

@Serializable
private data object DurationEditor : NavKey

@Serializable
private data object SignaturePad : NavKey

private val interactions = listOf(
    Interaction(
        key = DurationEditor,
        title = R.string.duration_title,
        description = R.string.duration_description,
        implementationNotes = R.array.duration_implementation,
        source = InteractionSourceCredit(
            label = R.string.duration_source,
            url = "https://gr.pinterest.com/pin/898397825676126262/",
        ),
    ) { DurationEditorScreen() },
    Interaction(
        key = SignaturePad,
        title = R.string.signature_title,
        description = R.string.signature_description,
        implementationNotes = R.array.signature_implementation,
        source = InteractionSourceCredit(
            label = R.string.signature_source,
            url = "https://gr.pinterest.com/pin/963559282796104897/",
        ),
    ) { SignaturePadScreen() },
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
                entry(interaction.key) {
                    Column(Modifier.fillMaxSize()) {
                        AppTopBar(
                            title = stringResource(interaction.title),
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
