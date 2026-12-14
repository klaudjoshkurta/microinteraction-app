package com.klaudjoshkurta.microinteraction.ui.datescrubber

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.microinteraction.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val Coral = Color(0xFFF74450)
private val Mist = Color(0xFFF6F4F7)
private val Grey = Color(0xFF828086)

@Composable
internal fun DateScrubberScreen() {
    var position by rememberSaveable { mutableFloatStateOf(0f) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var lean by remember { mutableFloatStateOf(0f) }
    var glide by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val spacing = with(LocalDensity.current) { 11.dp.toPx() }
    val motion = MaterialTheme.motionScheme
    val day = position.roundToInt()
    val formatter = remember { SimpleDateFormat("EEE • MMM dd", Locale.ENGLISH) }
    val date = remember(day, expanded) {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, day)
        formatter.format(calendar.time)
    }

    fun settle(target: Int, close: Boolean = false) {
        glide?.cancel()
        lean = 0f
        glide = scope.launch {
            animate(position, target.toFloat(), animationSpec = motion.slowEffectsSpec()) { value, _ ->
                position = value
            }
            position = target.toFloat()
            if (close) expanded = false
        }
    }

    val target = if (expanded) 1f else 0f
    val growth by animateFloatAsState(target, motion.defaultSpatialSpec(), label = "Date pill")
    val fade by animateFloatAsState(target, motion.fastEffectsSpec(), label = "Date text")
    val wave by animateFloatAsState(lean, motion.fastSpatialSpec(), label = "Ruler wave")
    val previous = stringResource(R.string.scrubber_previous)
    val next = stringResource(R.string.scrubber_next)
    val openLabel = stringResource(R.string.scrubber_open)
    val closeLabel = stringResource(R.string.scrubber_close)

    Box(
        Modifier.fillMaxSize().background(Color.White).safeDrawingPadding(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(bottom = 16.dp)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        position -= delta / spacing
                        lean = (delta / spacing).coerceIn(-1f, 1f)
                    },
                    onDragStarted = {
                        glide?.cancel()
                        expanded = true
                    },
                    onDragStopped = { velocity ->
                        val extra = (velocity / spacing * .075f).coerceIn(-30f, 30f)
                        settle((position - extra).roundToInt())
                    },
                ),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TodayShortcut(Modifier.weight(1f), expanded && day > 0, true) { settle(0, true) }
                Box(
                    Modifier.width((74 + 50 * growth).dp).height(50.dp)
                        .semantics {
                            customActions = listOf(
                                CustomAccessibilityAction(previous) {
                                    expanded = true
                                    settle(day - 1)
                                    true
                                },
                                CustomAccessibilityAction(next) {
                                    expanded = true
                                    settle(day + 1)
                                    true
                                },
                            )
                        }
                        .clickable(
                            role = Role.Button,
                            onClickLabel = if (expanded) closeLabel else openLabel,
                            interactionSource = null,
                            indication = null,
                        ) {
                            if (expanded) settle(0, true) else expanded = true
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.fillMaxWidth().height((50 - 16 * growth).dp)
                            .clip(CircleShape).background(lerp(Mist, Coral, fade)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Add, if (expanded) null else openLabel,
                            Modifier.size(26.dp).graphicsLayer {
                                alpha = 1 - fade
                                rotationZ = 45 * fade
                            }, tint = Grey)
                        if (expanded || fade > 0f) {
                            Text(
                                date, color = Color.White, fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp, maxLines = 1,
                                modifier = Modifier.requiredWidth(116.dp).graphicsLayer {
                                    alpha = fade
                                    translationY = (1 - fade) * size.height
                                },
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
                TodayShortcut(Modifier.weight(1f), expanded && day < 0, false) { settle(0, true) }
            }
            Canvas(Modifier.fillMaxWidth().height(48.dp)) {
                val bottom = size.height - 8.dp.toPx()
                val half = ceil(center.x / spacing).toInt()
                val fraction = position - day
                for (i in -half..half) {
                    val distance = i - fraction
                    val x = center.x + distance * spacing
                    val strength = exp(-((distance - wave * 3) / 3.6f).pow(2))
                    val height = (1 + strength * 17).dp.toPx()
                    drawLine(
                        Grey.copy(alpha = .14f + strength * .43f),
                        Offset(x, bottom), Offset(x, bottom - height),
                        strokeWidth = (2 + strength * 1.5f).dp.toPx(), cap = StrokeCap.Round,
                    )
                }
                drawLine(Coral, Offset(center.x, bottom), Offset(center.x, bottom - 23.dp.toPx()),
                    strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun TodayShortcut(modifier: Modifier, visible: Boolean, left: Boolean, onClick: () -> Unit) {
    val alpha by animateFloatAsState(
        if (visible) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "Today shortcut",
    )
    Box(modifier, contentAlignment = Alignment.Center) {
        if (visible || alpha > 0f) {
            Row(
                Modifier.graphicsLayer {
                    this.alpha = alpha
                    translationX = (if (left) 1 else -1) * (1 - alpha) * 12.dp.toPx()
                }.clip(CircleShape).background(Mist)
                    .clickable(enabled = visible, role = Role.Button, onClick = onClick)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (left) Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(15.dp), tint = Grey)
                Text(stringResource(R.string.scrubber_today), color = Grey, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1)
                if (!left) Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(15.dp), tint = Grey)
            }
        }
    }
}
