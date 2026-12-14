package com.klaudjoshkurta.microinteraction.ui.signaturepad

import android.view.MotionEvent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.microinteraction.R

private val Ink = Color(0xFF242426)
private val Mist = Color(0xFFF3F3F6)
private val Muted = Color(0xFF92929C)

@Composable
internal fun SignaturePadScreen() {
    val strokes = remember { mutableStateListOf<InkStroke>() }
    var open by remember { mutableStateOf(false) }
    val done = !open && strokes.isNotEmpty()
    val motion = MaterialTheme.motionScheme
    val expansion by animateFloatAsState(
        if (open) 1f else 0f, motion.slowSpatialSpec(), label = "Pad expansion",
    )
    val reveal = expansion.coerceIn(0f, 1f)
    // Let the frame open before revealing the header and ink at their natural size.
    val fade = ((reveal - 0.3f) / 0.7f).coerceIn(0f, 1f)
    val visibility = fade * fade * (3f - 2f * fade)
    val completion by animateFloatAsState(
        if (done) 1f else 0f, motion.slowEffectsSpec(), label = "Signing confirmation",
    )
    val drawLabel = stringResource(R.string.signature_draw)
    Box(
        Modifier.fillMaxSize().background(Color(0xFFFCFCFC)).navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                .size(width = 336.dp, height = 400.dp),
        ) {
            val inset = 10.dp * expansion
            val frameWidth = 158.dp + (maxWidth - 158.dp) * expansion
            if (open || reveal > 0f) {
                // Grow from the resting pill around its center. Keep the ink canvas fixed.
                val frameHeight = 52.dp + (maxHeight - 52.dp) * expansion
                val headerOffset = (maxHeight - frameHeight) / 2
                Box(
                    Modifier.align(Alignment.Center)
                        .requiredSize(frameWidth, frameHeight)
                        .testTag("SignatureFrame")
                        .drawWithCache {
                            val border = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())),
                            )
                            onDrawBehind {
                                drawRoundRect(
                                    color = Color(0xFFDEDEE6),
                                    alpha = reveal,
                                    cornerRadius = CornerRadius(28.dp.toPx()),
                                    style = border,
                                )
                            }
                        },
                )
                Column(
                    Modifier.fillMaxSize()
                        .then(if (open) Modifier else Modifier.clearAndSetSemantics {}),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        Modifier.width(frameWidth).offset(y = headerOffset)
                            .alpha(visibility).padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { strokes.clear() }, enabled = open) {
                            Icon(Icons.Rounded.Refresh, stringResource(R.string.signature_clear), tint = Muted)
                        }
                        Text(stringResource(R.string.signature_sign), color = Color(0xFF73737D), fontSize = 14.sp)
                        IconButton(onClick = {
                            strokes.clear()
                            open = false
                        }, enabled = open) {
                            Icon(Icons.Rounded.Cancel, stringResource(R.string.signature_close), tint = Muted)
                        }
                    }
                    DrawingArea(
                        strokes,
                        Modifier.fillMaxSize().alpha(visibility).padding(bottom = 60.dp)
                            .padding(horizontal = 10.dp)
                            .clipToBounds().semantics { contentDescription = drawLabel },
                    )
                }
            }

            // The main pill moves from the center to the foot of the pad.
            Row(
                Modifier.align(BiasAlignment(0f, expansion))
                    .offset(y = -inset),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val canFinish = strokes.isNotEmpty()
                val action = when {
                    open -> R.string.signature_finish
                    done -> R.string.signature_done
                    else -> R.string.signature_start
                }
                val pillWidth = frameWidth - inset * 2 + 6.dp * completion * (1 - reveal)
                val pill = Modifier.width(pillWidth)
                    .height(52.dp).clip(CircleShape).background(lerp(Mist, Ink, completion))
                Box(
                    modifier = if (done) pill else pill.clickable(
                        enabled = !open || canFinish,
                        role = Role.Button,
                    ) { open = !open },
                    contentAlignment = Alignment.Center,
                ) {
                    Crossfade(action, animationSpec = motion.defaultEffectsSpec(), label = "Signing action") { label ->
                        val signed = label == R.string.signature_done
                        val tint = if (signed) Color.White else Ink
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (signed) Icons.Rounded.CheckCircle else Icons.Rounded.Draw,
                                null, Modifier.size(24.dp), tint = tint,
                            )
                            Text(stringResource(label), color = tint, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                if (completion > 0f) {
                    val editReveal = completion * (1 - reveal)
                    Box(Modifier.width((60 * editReveal).dp), contentAlignment = Alignment.CenterEnd) {
                        IconButton(
                            onClick = { open = true },
                            enabled = done,
                            modifier = Modifier.requiredSize(52.dp).graphicsLayer {
                                scaleX = editReveal
                                scaleY = editReveal
                                alpha = editReveal
                            }.background(Mist, CircleShape),
                        ) {
                            Icon(Icons.Rounded.Edit, stringResource(R.string.signature_edit), tint = Ink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun DrawingArea(strokes: MutableList<InkStroke>, modifier: Modifier) {
    var active by remember { mutableStateOf<InkStroke?>(null) }
    val pen = with(LocalDensity.current) {
        remember(density) { Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round) }
    }
    Box(modifier.pointerInteropFilter { event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                active = InkStroke(event.getPointerId(0), Offset(event.x, event.y))
            }
            MotionEvent.ACTION_CANCEL -> active = null
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP -> {
                val stroke = active ?: return@pointerInteropFilter true
                val index = event.findPointerIndex(stroke.pointerId)
                if (index < 0) return@pointerInteropFilter true
                // Include every batched sample and the lift position, even without a MOVE.
                for (i in 0 until event.historySize) {
                    stroke.append(Offset(event.getHistoricalX(index, i), event.getHistoricalY(index, i)))
                }
                stroke.append(Offset(event.getX(index), event.getY(index)))
                if (event.actionMasked != MotionEvent.ACTION_MOVE && event.actionIndex == index) {
                    strokes.add(stroke)
                    active = null
                }
            }
        }
        true
    }) {
        // Keep completed ink in its own display list while the tip moves.
        Canvas(Modifier.matchParentSize().graphicsLayer()) {
            strokes.forEach { it.draw(this, pen) }
        }
        Canvas(Modifier.matchParentSize()) {
            active?.draw(this, pen)
        }
    }
}

private class InkStroke(val pointerId: Int, start: Offset) {
    private val path = Path().apply { moveTo(start.x, start.y) }
    private var midpoint = start
    private var tip by mutableStateOf(start)
    private var hasLine = false

    fun append(point: Offset) {
        val previous = tip
        if (previous == point) return
        midpoint = (previous + point) / 2f
        path.quadraticTo(previous.x, previous.y, midpoint.x, midpoint.y)
        hasLine = true
        tip = point
    }

    fun draw(scope: DrawScope, pen: Stroke) = with(scope) {
        val end = tip
        if (hasLine) {
            drawPath(path, Ink, style = pen)
            // Draw the live tail all the way to the pen without waiting for another sample.
            drawLine(Ink, midpoint, end, strokeWidth = pen.width, cap = StrokeCap.Round)
        } else {
            drawCircle(Ink, pen.width / 2, end)
        }
    }
}
