package com.klaudjoshkurta.microinteraction.ui.peel

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.microinteraction.R
import kotlinx.coroutines.launch

private const val Threshold = .6f

@Composable
internal fun PeelScreen() {
    val notes = stringArrayResource(R.array.peel_notes)
    var removed by rememberSaveable { mutableStateOf(listOf<Int>()) }
    val papers = listOf(Color(0xFFFFE598), Color(0xFFBDE8D6), Color(0xFFDCD2FF))
    Column(
        Modifier.safeDrawingPadding().fillMaxSize().verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(Modifier.widthIn(max = 440.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                stringResource(if (removed.size == notes.size) R.string.peel_empty else R.string.peel_instruction),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            notes.forEachIndexed { index, note ->
                if (index !in removed) key(index) {
                    PeelNote(note, papers[index], Modifier) {
                        removed = removed + index
                    }
                }
            }
            Box(Modifier.height(48.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (removed.isNotEmpty()) {
                    TextButton(onClick = { removed = removed.dropLast(1) }) {
                        Text(stringResource(R.string.peel_undo))
                    }
                }
            }
        }
    }
}

@Composable
private fun PeelNote(note: String, paper: Color, modifier: Modifier, onDelete: () -> Unit) {
    var width by remember { mutableIntStateOf(1) }
    var progress by remember { mutableFloatStateOf(0f) }
    var settling by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val delete = stringResource(R.string.peel_delete)
    fun settle(commit: Boolean) {
        if (settling) return
        settling = true
        scope.launch {
            animate(
                initialValue = progress,
                targetValue = if (commit) 1.3f else 0f,
                animationSpec = if (commit) tween(230) else spring(stiffness = 420f),
            ) { value, _ -> progress = value.coerceAtLeast(0f) }
            if (commit) onDelete() else settling = false
        }
    }
    fun pull(delta: Float) {
        val next = (progress - delta / width).coerceIn(0f, 1f)
        if (next >= Threshold && progress < Threshold) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        progress = next
    }
    Box(
        modifier.fillMaxWidth().onSizeChanged { width = it.width }
            .clip(RoundedCornerShape(16.dp)).background(Color(0xFFC52F46))
            .semantics(mergeDescendants = true) {
                customActions = listOf(CustomAccessibilityAction(delete) { settle(true); true })
            }
            .pointerInput(settling) {
                if (!settling) detectHorizontalDragGestures(
                    onDragEnd = { settle(progress >= Threshold) },
                    onDragCancel = { settle(false) },
                ) { _, delta -> pull(delta) }
            },
    ) {
        Icon(Icons.Rounded.Delete, null, Modifier.align(AbsoluteAlignment.CenterRight).padding(end = 24.dp),
            tint = Color.White)
        Text(
            note,
            modifier = Modifier.fillMaxWidth().foldPaper(paper) { progress }
                .padding(start = 22.dp, end = 44.dp, top = 32.dp, bottom = 32.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF29262F),
        )
    }
}

private fun Modifier.foldPaper(paper: Color, progress: () -> Float) = drawWithContent {
    val p = progress()
    val w = size.width
    val h = size.height
    val corner = 32.dp.toPx()
    // The crease starts at 45 degrees and straightens as the paper lifts.
    val top = w * (1 - p) - corner
    val slope = 1f / (1 + 16 * p)
    val bottom = top + slope * h
    val flap = corner + p * w * .28f
    val front = Path().apply {
        lineTo(top, 0f)
        lineTo(bottom, h)
        lineTo(0f, h)
        close()
    }
    clipPath(front) {
        drawRect(paper)
        this@drawWithContent.drawContent()
    }
    // Reflect the top edge across the crease to form the underside.
    val rise = 2 * slope / (1 + slope * slope)
    val dx = flap * (1 - slope * slope) / (1 + slope * slope)
    val fold = Path().apply {
        moveTo(top, 0f)
        lineTo(top - dx, flap * rise)
        lineTo(bottom - dx, h + flap * rise)
        lineTo(bottom, h)
        close()
    }
    val edge = Offset(top, 0f)
    val normal = Offset(-1f, slope) * (flap / (1 + slope * slope))
    val shadow = (4 + 12 * p).dp.toPx()
    for (i in 8 downTo 1) {
        val shift = shadow * i / 8
        drawContext.canvas.save()
        drawContext.canvas.translate(-shift, shift * .5f)
        drawPath(fold, Color.Black.copy(alpha = .035f))
        drawContext.canvas.restore()
    }
    drawPath(fold, Brush.linearGradient(
        listOf(lerp(paper, Color.Black, .23f), paper, lerp(paper, Color.White, .72f)),
        edge, edge + normal,
    ))
}
