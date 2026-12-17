package com.klaudjoshkurta.microinteraction.ui.zipper

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.microinteraction.R

private const val Teeth = 32
private const val Travel = .72f

@Composable
internal fun ZipperScreen() {
    var on by rememberSaveable { mutableStateOf(false) }
    var drag by remember { mutableStateOf<Float?>(null) }
    val position by animateFloatAsState(
        targetValue = drag ?: if (on) 1f else 0f,
        animationSpec = if (drag != null) snap() else spring(.68f, 340f),
        label = "Zipper pull",
    )
    val haptic = LocalHapticFeedback.current
    val title = stringResource(R.string.zipper_title)
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(if ((drag ?: position) >= .5f) R.string.zipper_on else R.string.zipper_off),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {},
        )
        Spacer(Modifier.height(20.dp))
        Canvas(
            Modifier.weight(1f, fill = false).height(400.dp).width(212.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Color(0xFF101A29))
                .semantics { contentDescription = title }
                .toggleable(on, role = Role.Switch) { on = it }
                .pointerInput(haptic) {
                    detectVerticalDragGestures(
                        onDragStart = { drag = position.coerceIn(0f, 1f) },
                        onDragCancel = { drag = null },
                        onDragEnd = {
                            on = (drag ?: position) >= .5f
                            drag = null
                        },
                    ) { _, delta ->
                        val old = drag ?: position
                        val next = (old - delta / (size.height * Travel)).coerceIn(0f, 1f)
                        if ((old * Teeth + .5f).toInt() != (next * Teeth + .5f).toInt()) {
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                        }
                        drag = next
                    }
                },
        ) {
            drawZipper(drag ?: position)
        }
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.zipper_hint), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun DrawScope.drawZipper(progress: Float) {
    val cx = center.x
    val travel = size.height * Travel
    val top = size.height * .1f
    val pull = top + travel * (1f - progress)
    val pitch = travel / Teeth
    val unit = minOf(size.width / 212f, size.height / 400f)
    val fabric = lerp(Color(0xFF43506B), Color(0xFF137969), progress.coerceIn(0f, 1f))
    val metal = Brush.horizontalGradient(
        listOf(Color(0xFF8898AC), Color.White, Color(0xFFBBCCDA), Color(0xFFF6FBFF), Color(0xFF899AAF)),
        cx - 22 * unit, cx + 22 * unit,
    )
    // Smoothly separate the two tapes above the slider.
    fun gap(y: Float): Float {
        val t = ((pull - y) / travel).coerceIn(0f, 1f)
        return 48 * unit * t * t * (3 - 2 * t)
    }
    for (side in listOf(-1, 1)) {
        fun edge(y: Float) = cx + side * (gap(y) + 10 * unit)
        val outer = cx + side * cx
        val tape = Path().apply {
            moveTo(outer, 0f)
            for (i in 0..64) {
                val y = size.height * i / 64
                lineTo(edge(y), y)
            }
            lineTo(outer, size.height)
            close()
        }
        drawPath(tape, fabric)
        for (i in 0..38) {
            val y = size.height * i / 38
            drawLine(Color.White.copy(alpha = .38f),
                Offset(edge(y) + side * 13 * unit, y),
                Offset(edge(y + pitch / 2) + side * 13 * unit, y + pitch / 2),
                1.4f * unit, StrokeCap.Round)
        }
    }
    for (i in 0 until Teeth) {
        val y = top + (i + .5f) * pitch
        val side = if (i % 2 == 0) -1 else 1
        val x = cx + side * (gap(y) + 5 * unit)
        drawRoundRect(metal, Offset(x - 9 * unit, y - pitch * .39f),
            Size(18 * unit, pitch * .78f), CornerRadius(2 * unit))
    }
    fun plate(width: Float, height: Float, offset: Float, radius: Float, brush: Brush) {
        drawRoundRect(brush, Offset(cx - width * unit / 2, pull + offset * unit),
            Size(width * unit, height * unit), CornerRadius(radius * unit))
    }
    val shadow = SolidColor(Color(0x66061022))
    plate(50f, 49f, -19f, 16f, shadow)
    plate(46f, 46f, -23f, 14f, metal)
    plate(30f, 60f, 0f, 10f, shadow)
    plate(28f, 58f, -3f, 9f, metal)
    plate(16f, 24f, 23f, 5f, SolidColor(Color(0xFF233349)))
    plate(12f, 24f, -15f, 6f, shadow)
    plate(8f, 21f, -15f, 4f, SolidColor(Color.White))
}
