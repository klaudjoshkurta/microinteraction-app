package com.klaudjoshkurta.microinteraction.ui.scribblechecklist

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.microinteraction.R

private val Blue = Color(0xFF0866FA)

@Composable
internal fun ScribbleChecklistScreen() {
    val shape = RoundedCornerShape(22.dp)
    Box(
        Modifier.fillMaxSize().background(Color(0xFFF6F6F6)).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.width(292.dp).clip(shape).background(Color(0xFFDAE8FC))
                .border(2.dp, Color.White, shape).padding(vertical = 2.dp),
        ) {
            stringArrayResource(R.array.checklist_tasks).forEachIndexed { index, task ->
                if (index > 0) {
                    HorizontalDivider(Modifier.padding(start = 54.dp), color = Color(0xFFD0DFF5))
                }
                TaskRow(task)
            }
        }
    }
}

@Composable
private fun TaskRow(task: String) {
    var checked by rememberSaveable { mutableStateOf(false) }
    val target = if (checked) 1f else 0f
    val fill by animateFloatAsState(target, MaterialTheme.motionScheme.fastEffectsSpec(), label = "Box fill")
    val tick by animateFloatAsState(target, MaterialTheme.motionScheme.slowEffectsSpec(), label = "Check mark")
    val ink by animateFloatAsState(
        target, tween(if (checked) 730 else 420, easing = FastOutSlowInEasing), label = "Scribble",
    )
    Row(
        Modifier.fillMaxWidth().heightIn(min = 72.dp)
            .toggleable(checked, role = Role.Checkbox, onValueChange = { checked = it })
            .padding(start = 26.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Spacer(Modifier.size(24.dp).drawWithCache {
            val radius = CornerRadius(7.dp.toPx())
            val outline = Stroke(2.dp.toPx())
            val mark = InkPath(Path().apply {
                moveTo(size.width * .29f, size.height * .51f)
                lineTo(size.width * .45f, size.height * .67f)
                lineTo(size.width * .71f, size.height * .37f)
            }, 2.4.dp.toPx())
            onDrawBehind {
                drawRoundRect(Blue, cornerRadius = radius, alpha = fill)
                drawRoundRect(Blue, cornerRadius = radius, style = outline)
                mark.paint(this, Color.White, tick)
            }
        })
        var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
        Text(
            text = task,
            color = Blue,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            letterSpacing = (-0.3).sp,
            lineHeight = 22.sp,
            onTextLayout = { layout = it },
            modifier = Modifier.drawWithCache {
                val paths = layout?.let { text ->
                    List(text.lineCount) { line ->
                        InkPath(scribble(text, line), 3.dp.toPx())
                    }
                }.orEmpty()
                onDrawWithContent {
                    drawContent()
                    paths.forEachIndexed { index, path ->
                        path.paint(this, Blue, (ink * paths.size - index).coerceIn(0f, 1f))
                    }
                }
            },
        )
    }
}

// Size each pass to the actual line, including the emoji, even when text wraps.
private fun scribble(text: TextLayoutResult, line: Int): Path {
    val left = text.getLineLeft(line)
    val width = text.getLineRight(line) - left
    val top = text.getLineTop(line)
    val height = text.getLineBottom(line) - top
    fun x(fraction: Float) = left + fraction * width
    fun y(fraction: Float) = top + fraction * height
    return Path().apply {
        moveTo(x(0f), y(.45f))
        cubicTo(x(.24f), y(.06f), x(.42f), y(-.12f), x(.25f), y(.51f))
        cubicTo(x(.02f), y(1.34f), x(.68f), y(-.26f), x(.62f), y(.31f))
        cubicTo(x(.59f), y(.8f), x(.45f), y(1.25f), x(1f), y(.43f))
    }
}

private class InkPath(path: Path, width: Float) {
    private val measure = PathMeasure().apply { setPath(path, false) }
    private val segment = Path()
    private val pen = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun paint(scope: DrawScope, color: Color, progress: Float) {
        if (progress <= 0f) return
        segment.reset()
        measure.getSegment(0f, measure.length * progress, segment, true)
        scope.drawPath(segment, color, style = pen)
    }
}
