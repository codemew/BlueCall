package com.codemew.bluecall.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.glass.LocalMotionAllowed
import com.codemew.bluecall.ui.theme.CallGreen
import com.codemew.bluecall.ui.theme.HangUpRed
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A track with a round knob in the middle: drag it right to answer, left to
 * decline. Let go short of either end and it springs back. TalkBack gets
 * Answer and Decline actions instead.
 */
@Composable
fun SwipeToAnswer(onAnswer: () -> Unit, onDecline: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
        "Swipe right to answer, left to decline",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(12.dp))
    // Answer is always on the right, as on phone call screens, whatever the language direction.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(TRACK_HEIGHT)
                .semantics {
                    contentDescription = "Incoming call. Swipe right to answer, left to decline."
                    customActions = listOf(
                        CustomAccessibilityAction("Answer") { onAnswer(); true },
                        CustomAccessibilityAction("Decline") { onDecline(); true },
                    )
                },
        ) {
            val density = LocalDensity.current
            val knobPx = with(density) { KNOB.toPx() }
            val inset = with(density) { 6.dp.toPx() }
            val travel = ((constraints.maxWidth - knobPx) / 2f - inset).coerceAtLeast(1f)
            val offset = remember { Animatable(0f) }
            var decided by remember { mutableStateOf(false) }
            val progress = (offset.value / travel).coerceIn(-1f, 1f)
            val nudge = if (LocalMotionAllowed.current && !decided && offset.value == 0f) nudge() else 0f

            GlassSurface(Modifier.fillMaxSize(), shape = RoundedCornerShape(50)) {
                Row(Modifier.fillMaxSize().padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CallEnd, contentDescription = null, tint = HangUpRed.copy(alpha = 0.5f + 0.5f * (-progress).coerceAtLeast(0f)))
                    Spacer(Modifier.width(6.dp))
                    Chevrons(Icons.AutoMirrored.Filled.KeyboardArrowLeft, (0.6f - abs(progress)).coerceAtLeast(0f))
                    Spacer(Modifier.weight(1f))
                    Chevrons(Icons.AutoMirrored.Filled.KeyboardArrowRight, (0.6f - abs(progress)).coerceAtLeast(0f))
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.Call, contentDescription = null, tint = CallGreen.copy(alpha = 0.5f + 0.5f * progress.coerceAtLeast(0f)))
                }
            }

            val knobColor = when {
                progress > 0f -> lerp(Color.White, CallGreen, progress)
                progress < 0f -> lerp(Color.White, HangUpRed, -progress)
                else -> Color.White
            }
            Box(
                Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset((offset.value + nudge * travel * 0.08f).roundToInt(), 0) }
                    .size(KNOB)
                    .draggable(
                        enabled = !decided,
                        orientation = Orientation.Horizontal,
                        state = rememberDraggableState { delta ->
                            scope.launch { offset.snapTo((offset.value + delta).coerceIn(-travel, travel)) }
                        },
                        onDragStopped = { velocity ->
                            val answer = offset.value > travel * THRESHOLD || velocity > FLING
                            val decline = offset.value < -travel * THRESHOLD || velocity < -FLING
                            when {
                                answer -> {
                                    decided = true
                                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                                    offset.animateTo(travel, spring(stiffness = 600f))
                                    onAnswer()
                                }

                                decline -> {
                                    decided = true
                                    haptics.performHapticFeedback(HapticFeedbackType.Reject)
                                    offset.animateTo(-travel, spring(stiffness = 600f))
                                    onDecline()
                                }

                                else -> offset.animateTo(0f, spring(dampingRatio = 0.6f))
                            }
                        },
                    ),
            ) {
                GlassSurface(Modifier.fillMaxSize(), shape = CircleShape, tint = knobColor) {
                    Icon(
                        if (progress < 0f) Icons.Filled.CallEnd else Icons.Filled.Call,
                        contentDescription = null,
                        tint = if (progress == 0f) CallGreen else Color.White,
                        modifier = Modifier.size(30.dp).align(Alignment.Center).graphicsLayer { rotationZ = progress * 135f },
                    )
                }
            }
        }
    }
    }
}

/** Two arrows pointing the way to drag. */
@Composable
private fun Chevrons(icon: ImageVector, alpha: Float) {
    Row {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha * 0.5f), modifier = Modifier.size(20.dp))
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha), modifier = Modifier.size(20.dp))
    }
}

/** A gentle side-to-side nudge that hints the knob can be dragged. */
@Composable
private fun nudge(): Float {
    val transition = rememberInfiniteTransition(label = "nudge")
    val value by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "nudgeValue",
    )
    return value
}

private val TRACK_HEIGHT = 84.dp
private val KNOB = 72.dp
private const val THRESHOLD = 0.7f
private const val FLING = 2_500f
