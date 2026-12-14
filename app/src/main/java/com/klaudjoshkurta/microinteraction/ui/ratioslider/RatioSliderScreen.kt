package com.klaudjoshkurta.microinteraction.ui.ratioslider

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.microinteraction.R
import kotlin.math.abs
import kotlin.math.roundToInt

private val Cream = Color(0xFFFFFCF8)
private val Espresso = Color(0xFF482410)
private val Charcoal = Color(0xFF29292E)

@Composable
internal fun RatioSliderScreen() {
    var coffee by rememberSaveable { mutableFloatStateOf(.37f) }
    val percent = (coffee * 100).roundToInt()
    val label = stringResource(R.string.ratio_control)
    val value = stringResource(R.string.ratio_value, percent, 100 - percent)
    val coffeeName = stringResource(R.string.ratio_coffee)
    val milkName = stringResource(R.string.ratio_milk)
    val motion = MaterialTheme.motionScheme
    val intensity by animateFloatAsState(
        ((coffee - .4f) * 5).coerceIn(0f, 1f), motion.fastEffectsSpec(), label = "Blend intensity",
    )

    Box(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding().padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(Modifier.widthIn(max = 612.dp).fillMaxWidth()) {
            val density = LocalDensity.current
            val width = constraints.maxWidth.toFloat()
            val unit = width / 612f
            val measurer = rememberTextMeasurer()
            val fontSize = with(density) { minOf(15.sp.toPx(), width / 16).toSp() }
            val style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = fontSize)
            val bold = style.copy(fontWeight = FontWeight.Bold)
            val left = measurer.measure("$coffeeName ", style)
            val right = measurer.measure(" $milkName", style)
            val numberWidth = measurer.measure("88%", bold).size.width
            // Reserve enough room for both digits even when the displayed value has only one.
            val margin = 12 * unit
            val threshold = maxOf(width * .30f, maxOf(left.size.width, right.size.width) + numberWidth + 3 * margin)
            val outside = width * minOf(coffee, 1 - coffee) < threshold
            val lift by animateFloatAsState(
                if (outside) 1f else 0f, motion.defaultSpatialSpec(), label = "Lift blend labels",
            )
            val coffeeValue = measurer.measure("$percent%", bold)
            val milkValue = measurer.measure("${100 - percent}%", bold)
            val barHeight = maxOf(80 * unit, left.size.height * 2.2f)
            val touchHeight = with(density) { maxOf(72.dp, barHeight.toDp()) }

            Canvas(
                Modifier.fillMaxWidth().height(touchHeight)
                    .semantics {
                        contentDescription = label
                        stateDescription = value
                        setProgress { requested ->
                            val next = requested.roundToInt().coerceIn(0, 100) / 100f
                            (next != coffee).also { coffee = next }
                        }
                    }
                    .progressSemantics(percent.toFloat(), 0f..100f, 99)
                    .onKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                        val step = when (event.key) {
                            Key.DirectionLeft -> -1
                            Key.DirectionRight -> 1
                            else -> return@onKeyEvent false
                        }
                        coffee = (percent + step).coerceIn(0, 100) / 100f
                        true
                    }
                    .focusable()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            val track = size.width.toFloat()
                            val distance = down.position.x - coffee * track
                            val grip = if (abs(distance) <= 12.dp.toPx()) distance else 0f
                            coffee = ((down.position.x - grip) / track).coerceIn(0f, 1f)
                            while (true) {
                                val point = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                coffee = ((point.position.x - grip) / track).coerceIn(0f, 1f)
                                point.consume()
                                if (!point.pressed) break
                            }
                        }
                    },
            ) {
                val height = barHeight * (1f - .62f * lift)
                val bottom = center.y + barHeight / 2
                val top = bottom - height
                val handle = 6 * unit
                val split = (size.width * coffee).coerceIn(handle / 2, size.width - handle / 2)
                val rounding = CornerRadius(10 * unit)
                fun bar(x: Float, span: Float, color: Color) {
                    if (span > 0) drawRoundRect(color, Offset(x, top), Size(span, height), rounding)
                }
                bar(0f, split - margin, lerp(Color(0xFFF6DFC9), Color(0xFFEAB88C), intensity))
                bar(split + margin, size.width - split - margin, lerp(Color(0xFFDCDDE2), Color(0xFFEDEDF0), intensity))
                drawRoundRect(
                    Charcoal, Offset(split - handle / 2, top + height * .1f),
                    Size(handle, height * .8f), CornerRadius(handle / 2),
                )

                val y = center.y - barHeight * .27f * lift
                fun caption(text: TextLayoutResult, x: Float, color: Color) {
                    drawText(text, color, Offset(x, y - text.size.height / 2f))
                }
                caption(left, margin, Color(0xFF723A18))
                caption(coffeeValue, margin + left.size.width, Espresso)
                val milkX = size.width - margin - right.size.width
                caption(milkValue, milkX - milkValue.size.width, Charcoal)
                caption(right, milkX, Color(0xFF55555D))
            }
        }
    }
}
