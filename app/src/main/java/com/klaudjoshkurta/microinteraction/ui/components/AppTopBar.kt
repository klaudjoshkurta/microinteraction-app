package com.klaudjoshkurta.microinteraction.ui.components

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.microinteraction.R

internal data class InteractionSourceCredit(@StringRes val label: Int, val url: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppTopBar(
    title: String,
    description: String,
    implementationNotes: List<String>,
    onBack: () -> Unit,
    source: InteractionSourceCredit? = null,
) {
    var showInfo by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val about = stringResource(R.string.interaction_info, title)
    CenterAlignedTopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.navigate_back))
            }
        },
        actions = {
            IconButton(onClick = {
                focus.clearFocus()
                showInfo = true
            }) {
                Icon(Icons.Outlined.Info, about)
            }
        },
    )
    if (showInfo) {
        val handler = LocalUriHandler.current
        val context = LocalContext.current
        fun openLink(url: String) {
            try {
                handler.openUri(url)
            } catch (_: IllegalArgumentException) {
                Toast.makeText(context, R.string.link_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
        val linkStyles = TextLinkStyles(
            style = SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
            ),
        )
        ModalBottomSheet(
            onDismissRequest = { showInfo = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(about, style = MaterialTheme.typography.headlineSmall)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                Text(
                    stringResource(R.string.interaction_implementation),
                    style = MaterialTheme.typography.titleMedium,
                )
                implementationNotes.forEach { note ->
                    Text(
                        AnnotatedString.fromHtml(
                            htmlString = note,
                            linkStyles = linkStyles,
                            linkInteractionListener = { link ->
                                if (link is LinkAnnotation.Url) openLink(link.url)
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (source != null) {
                    HorizontalDivider()
                    Text(stringResource(R.string.interaction_source), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { openLink(source.url) }) {
                        Text(stringResource(source.label))
                        Spacer(Modifier.size(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
