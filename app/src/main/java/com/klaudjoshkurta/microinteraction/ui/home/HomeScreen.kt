package com.klaudjoshkurta.microinteraction.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.microinteraction.R

internal data class HomeItem(
    @StringRes val title: Int,
    @StringRes val hint: Int,
    val icon: ImageVector,
)

@Composable
internal fun HomeScreen(
    entries: List<HomeItem>,
    onInteractionClick: (HomeItem) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Box(
        Modifier.fillMaxSize().safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            item {
                Column(Modifier.padding(start = 4.dp, bottom = 20.dp)) {
                    Text(
                        stringResource(R.string.home_title),
                        style = type.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        pluralStringResource(R.plurals.home_count, entries.size, entries.size),
                        modifier = Modifier.padding(top = 4.dp),
                        style = type.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            if (entries.isEmpty()) {
                item { Text(stringResource(R.string.home_empty)) }
            }
            itemsIndexed(entries, key = { _, entry -> entry.title }) { index, entry ->
                val top = if (index == 0) 24.dp else 6.dp
                val bottom = if (index == entries.lastIndex) 24.dp else 6.dp
                val badge = when (index % 3) {
                    0 -> colors.primaryContainer
                    1 -> colors.tertiaryContainer
                    else -> colors.secondaryContainer
                }
                Surface(
                    onClick = { onInteractionClick(entry) },
                    shape = RoundedCornerShape(top, top, bottom, bottom),
                    color = colors.surfaceContainer,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(shape = CircleShape, color = badge) {
                            Icon(entry.icon, null, Modifier.padding(12.dp).size(24.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(stringResource(entry.title), style = type.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(entry.hint), style = type.bodyMedium, color = colors.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = colors.outline)
                    }
                }
            }
        }
    }
}
