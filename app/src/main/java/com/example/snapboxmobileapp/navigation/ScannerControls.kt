package com.example.snapboxmobileapp.navigation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snapboxmobileapp.R
import com.example.snapboxmobileapp.ui.theme.Accent
import com.example.snapboxmobileapp.ui.theme.Border
import com.example.snapboxmobileapp.ui.theme.SurfaceColor
import com.example.snapboxmobileapp.ui.theme.TextPrimary
import kotlin.math.roundToInt
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.AnimatedVisibility

@Composable
fun ModeSelector(
    selected: ScannerMode,
    onSelect: (ScannerMode) -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = 1.5f   // 1f = original size, 2f = two times larger
) {
    val modes = ScannerMode.entries
    val trackHeight = 190.dp * scale
    val trackWidth = 36.dp * scale
    val inset = 20.dp * scale
    val handleSize = 30.dp * scale
    val pillHeight = 26.dp * scale
    val step = (trackHeight - inset * 2) / (modes.size - 1)

    val density = LocalDensity.current
    val insetPx = with(density) { inset.toPx() }
    val stepPx = with(density) { step.toPx() }

    val currentSelected by rememberUpdatedState(selected)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val haptics = LocalHapticFeedback.current
    var dragging by remember { mutableStateOf(false) }

    fun pick(y: Float) {
        val i = ((y - insetPx) / stepPx).roundToInt().coerceIn(0, modes.lastIndex)
        if (modes[i] != currentSelected) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            currentOnSelect(modes[i])
        }
    }

    val handleY by animateDpAsState(
        targetValue = inset + step * selected.ordinal - handleSize / 2,
        label = "handleY"
    )

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp * scale)) {
        // Labels: one pill when idle, all five while dragging
        Box(Modifier.height(trackHeight)) {
            modes.forEachIndexed { i, mode ->
                androidx.compose.animation.AnimatedVisibility(
                    visible = dragging,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(250)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(y = inset + step * i - pillHeight / 2)
                ) {
                    ModePill(
                        mode = mode,
                        highlighted = mode == selected,
                        scale = scale
                    )
                }
            }
        }

        // Track + handle
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.35f))
                .drawBehind {
                    val x = size.width / 2
                    drawLine(
                        color = Color.White.copy(alpha = 0.8f),
                        start = Offset(x, insetPx),
                        end = Offset(x, size.height - insetPx),
                        strokeWidth = (2.dp * scale).toPx()
                    )
                    repeat(modes.size) { i ->
                        drawCircle(Color.White, (3.dp * scale).toPx(), Offset(x, insetPx + stepPx * i))
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragging = true; pick(it.y) },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false }
                    ) { change, _ -> pick(change.position.y) }
                }
                .pointerInput(Unit) { detectTapGestures { pick(it.y) } }
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = handleY)
                    .size(handleSize),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(22.dp * scale)
                        .rotate(45f)
                        .background(Accent, RoundedCornerShape(6.dp * scale))
                )
                Icon(
                    painter = painterResource(selected.icon),
                    contentDescription = selected.label,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp * scale)
                )
            }
        }
    }
}

@Composable
private fun ModePill(
    mode: ScannerMode,
    highlighted: Boolean,
    scale: Float,
    modifier: Modifier = Modifier
) {
    val fg = if (highlighted) Color.White else TextPrimary
    Row(
        modifier = modifier
            .height(26.dp * scale)
            .background(if (highlighted) Accent else SurfaceColor, RoundedCornerShape(50))
            .padding(horizontal = 10.dp * scale),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp * scale)
    ) {
        Icon(
            painterResource(mode.icon),
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(12.dp * scale)
        )
        Text(mode.label, color = fg, fontSize = 10.sp * scale, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun TorchButton(on: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(if (on) Accent else Border)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_torch),
            contentDescription = "Torch",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}