package com.klaudjoshkurta.microinteraction.ui.durationeditor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.klaudjoshkurta.microinteraction.R
import kotlin.math.abs

private val Surface = Color(0xFFF3F3F6)
private val Ink = Color(0xFF090910)
private val Label = Color(0xFFAAAAB5)

@Composable
internal fun DurationEditorScreen() {
    var hours by rememberSaveable { mutableStateOf("2") }
    var minutes by rememberSaveable { mutableStateOf("30") }
    var editing by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(editing) {
        if (!editing) {
            withFrameNanos { }
            keyboard?.hide()
        }
    }

    fun confirm() {
        focus.clearFocus()
        hours = (hours.toIntOrNull() ?: 0).toString()
        minutes = (minutes.toIntOrNull() ?: 0).toString()
        editing = false
    }

    val target = if (editing) 1f else 0f
    val motion = MaterialTheme.motionScheme
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = motion.fastSpatialSpec(),
        label = "Duration expansion",
    )
    val iconProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = motion.fastEffectsSpec(),
        label = "Duration icon transition",
    )
    val seam = (12 * progress.coerceIn(0f, 1f)).dp
    val gap = (8 * progress.coerceAtLeast(0f)).dp
    // Keep each suffix close to its digits when folded, then align it to the trailing edge.
    val hourWidth = lerp(if (hours.length == 2) 56f else 46f, 90f, progress)
    val minuteWidth = lerp(if (minutes.length == 1) 65f else 74f, 90f, progress)

    Box(
        Modifier.fillMaxSize().background(Color(0xFFFCFCFC)).safeDrawingPadding().imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.width((hourWidth + minuteWidth + 48).dp + gap * 2).height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            DurationField(
                value = hours,
                onChange = { hours = it },
                unit = stringResource(R.string.duration_hours),
                editing = editing,
                minutes = false,
                actions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Next) }),
                expansion = progress,
                modifier = Modifier.weight(hourWidth)
                    .background(Surface, RoundedCornerShape(12.dp, seam, seam, 12.dp)),
            )
            DurationField(
                value = minutes,
                onChange = { minutes = it },
                unit = stringResource(R.string.duration_minutes),
                editing = editing,
                minutes = true,
                actions = KeyboardActions(onDone = { confirm() }),
                expansion = progress,
                modifier = Modifier.weight(minuteWidth)
                    .background(Surface, RoundedCornerShape(seam)),
            )
            IconButton(
                onClick = { if (editing) confirm() else editing = true },
                modifier = Modifier.size(48.dp)
                    .background(Surface, RoundedCornerShape(seam, 12.dp, 12.dp, seam)),
            ) {
                val check = iconProgress >= 0.5f
                val clarity = abs(2 * iconProgress - 1).coerceIn(0f, 1f)
                Icon(
                    imageVector = if (check) Icons.Rounded.Check else Icons.Rounded.Edit,
                    contentDescription = stringResource(
                        if (editing) R.string.duration_confirm else R.string.duration_edit
                    ),
                    tint = if (check) Ink else Color(0xFF83838E),
                    modifier = Modifier.size(20.dp)
                        .graphicsLayer {
                            alpha = 0.35f + 0.65f * clarity
                            scaleX = 0.85f + 0.15f * clarity
                            scaleY = scaleX
                        }
                        .blur((3 * (1 - clarity)).dp),
                )
            }
        }
    }
}

@Composable
private fun DurationField(
    value: String,
    onChange: (String) -> Unit,
    unit: String,
    editing: Boolean,
    minutes: Boolean,
    actions: KeyboardActions,
    expansion: Float,
    modifier: Modifier,
) {
    val style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink)
    var selection by remember { mutableStateOf(TextRange.Zero) }
    val interactions = remember { MutableInteractionSource() }
    // A tap can position the cursor after focus arrives, including on an already focused field.
    LaunchedEffect(interactions, editing, value) {
        if (editing) interactions.interactions.collect {
            if (it is PressInteraction.Release) selection = TextRange(0, value.length)
        }
    }
    BasicTextField(
        value = TextFieldValue(value, selection),
        interactionSource = interactions,
        onValueChange = { input ->
            val digits = input.text
            if (digits.length <= 2 && digits.all { it in '0'..'9' } &&
                (!minutes || digits.isEmpty() || digits.toInt() < 60)
            ) {
                selection = input.selection
                onChange(digits)
            }
        },
        enabled = editing,
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(Ink),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (minutes) ImeAction.Done else ImeAction.Next,
        ),
        keyboardActions = actions,
        modifier = modifier.fillMaxHeight()
            .onFocusChanged {
                selection = if (it.isFocused) TextRange(0, value.length) else TextRange.Zero
            }
            .semantics { contentDescription = unit },
        decorationBox = { input ->
            Row(
                Modifier.fillMaxSize().padding(
                    // Yield padding during the closing spring's undershoot so digits stay visible.
                    start = if (minutes) (5 + 8 * expansion).dp
                        else (13 + 36 * expansion.coerceAtMost(0f)).coerceAtLeast(0f).dp,
                    end = if (minutes) lerp(18f, 13f, expansion.coerceIn(0f, 1f)).dp
                        else (13 * expansion.coerceIn(0f, 1f)).dp,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { input() }
                Text(unit, style = style.copy(color = Label), maxLines = 1)
            }
        },
    )
}
