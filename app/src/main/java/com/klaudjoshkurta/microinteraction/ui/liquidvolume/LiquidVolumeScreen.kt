package com.klaudjoshkurta.microinteraction.ui.liquidvolume

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.*

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.microinteraction.R
import kotlin.math.roundToInt

@Composable
internal fun LiquidVolumeScreen() {
    var level by rememberSaveable { mutableFloatStateOf(.65f) }
    // A faster drag opens a larger gap. Overshoot reverses the wave on release.
    val follower = animateFloatAsState(
        level, spring(dampingRatio = .24f, stiffness = 160f, visibilityThreshold = .0005f),
        label = "Water inertia",
    )
    val percent = (level * 100).roundToInt()
    val label = stringResource(R.string.volume_label)
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(R.string.volume_value, percent),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clearAndSetSemantics {},
        )
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.weight(1f, fill = false).height(360.dp).width(124.dp)
                .clip(CircleShape).background(Color(0xFFE4ECFC))
                .semantics {
                    contentDescription = label
                    progressBarRangeInfo = ProgressBarRangeInfo(level, 0f..1f)
                    setProgress { value ->
                        val next = value.coerceIn(0f, 1f)
                        if (next == level) false else {
                            level = next
                            true
                        }
                    }
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        var change = down
                        while (change.pressed && !change.isConsumed) {
                            level = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                            change.consume()
                            change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        }
                    }
                }
                .drawWithContent {
                    val w = size.width
                    val h = size.height
                    val y = h * (1f - level)
                    val limit = minOf(w * .23f, y, h - y)
                    val wave = ((level - follower.value) * h).coerceIn(-limit, limit)
                    fun water(bend: Float) = Path().apply {
                        moveTo(0f, y - bend)
                        cubicTo(w * .42f, y - bend, w * .58f, y + bend, w, y + bend)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(water(-wave * .7f), Color(0x885FCBFF))
                    val surface = water(wave)
                    drawPath(surface, Brush.verticalGradient(
                        listOf(Color(0xFF66E3FF), Color(0xFF619EFF), Color(0xFF897AFF)),
                        startY = y - limit, endY = h + 1f,
                    ))
                    drawContent()
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Icon(
                when (percent) {
                    0 -> Icons.AutoMirrored.Rounded.VolumeOff
                    in 1..49 -> Icons.AutoMirrored.Rounded.VolumeDown
                    else -> Icons.AutoMirrored.Rounded.VolumeUp
                },
                null, Modifier.padding(bottom = 32.dp).size(36.dp),
                tint = Color(0xFF14224B),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.volume_hint), style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant)
    }
}
