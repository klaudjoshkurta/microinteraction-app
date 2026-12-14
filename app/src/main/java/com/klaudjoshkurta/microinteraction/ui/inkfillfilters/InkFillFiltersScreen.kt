package com.klaudjoshkurta.microinteraction.ui.inkfillfilters

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.klaudjoshkurta.microinteraction.R
import kotlin.math.*

private val Ink = Color(0xFF101012)
private val Paper = Color(0xFFF6F5F3)
private const val CountWidth = 122f
private const val ChipWidth = 92f
private const val Gap = 16f
private const val BarWidth = CountWidth + 2 * (ChipWidth + Gap)

@Composable
internal fun InkFillFiltersScreen() {
    var cycling by rememberSaveable { mutableStateOf(false) }
    var tennis by rememberSaveable { mutableStateOf(false) }
    var tennisFirst by rememberSaveable { mutableStateOf(false) }
    val count = when {
        cycling && tennis -> 11
        cycling -> 17
        tennis -> 16
        else -> 24
    }
    val selected = (if (cycling) 1 else 0) + (if (tennis) 1 else 0)
    val motion = MaterialTheme.motionScheme
    val fill by animateFloatAsState(selected.toFloat(), tween(520), label = "Ink front")
    val order by animateFloatAsState(
        if (tennisFirst) 1f else 0f, motion.slowSpatialSpec(), label = "Chip order",
    )
    val rolling by animateFloatAsState(count.toFloat(), tween(480), label = "Result count")
    val labels = listOf(stringResource(R.string.filters_cycling), stringResource(R.string.filters_tennis))
    val results = stringResource(R.string.filters_results)
    val summary = stringResource(R.string.filters_count, count)
    val sources = remember { List(2) { MutableInteractionSource() } }
    val cyclingPressed by sources[0].collectIsPressedAsState()
    val tennisPressed by sources[1].collectIsPressedAsState()
    val press by animateFloatAsState(
        when {
            cyclingPressed -> 1f
            tennisPressed -> -1f
            else -> 0f
        }, motion.fastSpatialSpec(), label = "Chip press",
    )
    val measurer = rememberTextMeasurer()
    val style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.4).sp)
    val names = labels.map { measurer.measure(it, style) }
    val suffix = measurer.measure(results, style)
    val numbers = remember(measurer, style) {
        (11..24).associateWith { measurer.measure(it.toString(), style.copy(fontWeight = FontWeight.Bold)) }
    }
    val unit = with(LocalDensity.current) { 1.sp.toDp() }
    val px = with(LocalDensity.current) { unit.toPx() }
    val first = fill.coerceIn(0f, 1f)
    val second = (fill - 1).coerceIn(0f, 1f)
    val left = Gap * fill / 2
    val start = left + CountWidth + Gap * (1 - first)
    val spacing = ChipWidth + Gap * (1 - second)
    val positions = listOf(start + spacing * order, start + spacing * (1 - order))
    Surface(color = Paper, modifier = Modifier.fillMaxSize()) {
        Box(
            Modifier.navigationBarsPadding().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.width(unit * BarWidth).height(maxOf(48.dp, unit * 52f))) {
                Canvas(Modifier.fillMaxSize()) {
                    val middle = size.height / 2
                    val radius = 22 * px
                    val base = (left + CountWidth) * px
                    val edge = base + fill * ChipWidth * px
                    val ink = inkShape(left * px, middle, radius, edge, fill)
                    fun label(text: TextLayoutResult, x: Float, color: Color, y: Float = middle) {
                        drawText(text, color, Offset(x - text.size.width / 2f, y - text.size.height / 2f))
                    }
                    val overlap = (1 - abs(2 * order - 1)).coerceAtLeast(0f)
                    fun chip(index: Int, inverted: Boolean) {
                        val x = (positions[index] + ChipWidth / 2) * px
                        val direction = if (index == 0) 1 else -1
                        val y = middle + direction * overlap * 5 * px
                        if (!inverted) {
                            val squeeze = (press * direction).coerceAtLeast(0f)
                            val half = (if (index == 0) 45 else 40) * px
                            val h = (20 - squeeze * 2) * px
                            val bounds = Rect(x - half, y - h, x + half, y + h)
                            rotate(direction * (squeeze * 4 + overlap * 5), Offset(x, y)) {
                                drawRoundRect(Paper, bounds.topLeft, bounds.size, CornerRadius(h))
                                drawRoundRect(Ink, bounds.topLeft, bounds.size, CornerRadius(h), style = Stroke(1.8f * px))
                            }
                        }
                        label(names[index], x, if (inverted) Color.White else Ink, y)
                    }
                    chip(0, false)
                    chip(1, false)
                    drawPath(ink, Ink)
                    clipPath(ink) {
                        chip(0, true)
                        chip(1, true)
                    }
                    label(suffix, (left + 78) * px, Color(0xFF88888F))
                    val number = floor(rolling).toInt()
                    clipRect(top = middle - 11 * px, bottom = middle + 11 * px) {
                        for (n in number..min(24, number + 1)) {
                            label(numbers.getValue(n), (left + 28) * px, Color.White, middle + (rolling - n) * 23 * px)
                        }
                    }
                    drawLine(Color.White.copy(alpha = first * .25f),
                        Offset(base - 4 * px, middle - 11 * px), Offset(base - 4 * px, middle + 11 * px), px)
                }
                Spacer(Modifier.offset(x = unit * left).width(unit * CountWidth).fillMaxHeight()
                    .semantics { contentDescription = summary; liveRegion = LiveRegionMode.Polite })
                labels.forEachIndexed { index, name ->
                    val checked = if (index == 0) cycling else tennis
                    Spacer(
                        Modifier.offset(x = unit * positions[index]).width(unit * ChipWidth).fillMaxHeight()
                            .semantics { contentDescription = name }
                            .toggleable(checked, sources[index], indication = null, role = Role.Checkbox) {
                                if (index == 0) cycling = it else tennis = it
                                if (cycling != tennis) tennisFirst = tennis
                            },
                    )
                }
            }
        }
    }
}

// Mirror the two edges around the centerline. A narrow neck follows the moving ink front.
private fun inkShape(left: Float, y: Float, r: Float, right: Float, fill: Float): Path {
    val end = right - r
    val path = Path()
    val pinch = sin(PI * (fill % 1f)).toFloat()
    val neck = r * .76f * pinch
    val bulge = r * .28f * pinch
    val join = end - r * .65f
    path.moveTo(left + r, y - r)
    path.lineTo(end - 2 * r, y - r)
    path.cubicTo(end - r, y - r, join - r * .4f, y - r + neck, join, y - r + neck)
    path.cubicTo(join + r * .3f, y - r + neck, end, y - r + bulge, end + bulge, y - r + bulge)
    path.arcTo(Rect(end - r + 2 * bulge, y - r + bulge, right, y + r - bulge), -90f, 180f, false)
    path.cubicTo(end, y + r - bulge, join + r * .3f, y + r - neck, join, y + r - neck)
    path.cubicTo(join - r * .4f, y + r - neck, end - r, y + r, end - 2 * r, y + r)
    path.lineTo(left + r, y + r)
    path.arcTo(Rect(left, y - r, left + 2 * r, y + r), 90f, 180f, false)
    path.close()
    return path
}
