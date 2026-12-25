package com.codemew.bluecall.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.min
import com.codemew.bluecall.ui.adaptive.LocalFold
import com.codemew.bluecall.ui.adaptive.PaneLayouts
import com.codemew.bluecall.ui.adaptive.Split
import com.codemew.bluecall.ui.adaptive.TwoPanes
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.audio.EffectAvailability
import com.codemew.bluecall.audio.AudioRoute
import com.codemew.bluecall.audio.RouteType
import com.codemew.bluecall.audio.isHeadset
import com.codemew.bluecall.call.Transport
import com.codemew.bluecall.call.CallState
import com.codemew.bluecall.call.peer
import com.codemew.bluecall.data.NoiseSettings
import com.codemew.bluecall.service.CallUiState
import com.codemew.bluecall.service.LinkQuality
import com.codemew.bluecall.ui.glass.GlassBackdrop
import com.codemew.bluecall.ui.glass.GlassButton
import com.codemew.bluecall.ui.glass.GlassIconButton
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.glass.GlassToggleButton
import com.codemew.bluecall.ui.glass.LocalMotionAllowed
import com.codemew.bluecall.ui.theme.CallGreen
import com.codemew.bluecall.ui.theme.HangUpRed

class CallActions(
    val onAnswer: () -> Unit,
    val onDecline: () -> Unit,
    val onHangUp: () -> Unit,
    val onMute: () -> Unit,
    val onSpeaker: () -> Unit,
    val onRoute: (AudioRoute) -> Unit,
    val onNoise: (NoiseSettings) -> Unit,
    val onResume: () -> Unit,
)

private enum class Panel { NONE, NOISE, ROUTES }

private enum class Controls { INCOMING, IN_CALL, ENDED }

private val gentle = spring<Float>(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)

/**
 * The call screen: liquid colours flowing at full speed and full resolution
 * behind glass controls. Ringing shows pulsing halos around the avatar.
 */
@Composable
fun CallScreen(
    state: CallState,
    ui: CallUiState,
    noise: NoiseSettings,
    availability: EffectAvailability,
    actions: CallActions,
    inPictureInPicture: Boolean = false,
    onPipSource: (android.graphics.Rect) -> Unit = {},
) {
    if (inPictureInPicture) {
        PipCallContent(state, ui)
        return
    }
    var panel by remember { mutableStateOf(Panel.NONE) }
    val window = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val windowWidth = with(density) { window.width.toDp().value }
    val windowHeight = with(density) { window.height.toDp().value }
    val layout = PaneLayouts.call(windowWidth, windowHeight, LocalFold.current)

    GlassBackdrop(speed = 1f, resolutionScale = 1f, scrim = 0.24f) {
        // A very short single-pane window (small pop-up view): no avatar, smaller buttons,
        // so Hang up stays on screen without scrolling.
        val tiny = layout.split == Split.NONE && windowHeight < TINY_HEIGHT
        val header: @Composable (compact: Boolean) -> Unit = { compact ->
            CallHeader(state, ui, actions, compact, onPipSource, showAvatar = !tiny)
        }
        val controls: @Composable () -> Unit = {
            CallControls(state, ui, actions, onNoise = { panel = Panel.NOISE }, onRoutes = { panel = Panel.ROUTES }, small = tiny)
        }
        when (layout.split) {
            Split.NONE -> Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                val column = Modifier
                    .fillMaxHeight()
                    .widthIn(max = layout.maxContentWidth.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                if (layout.compactHeight) {
                    // Short windows (pop-up view, small split screen): smaller artwork, and scroll if needed.
                    Column(
                        column.verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(12.dp))
                        header(true)
                        Spacer(Modifier.height(24.dp))
                        controls()
                        Spacer(Modifier.height(16.dp))
                    }
                } else {
                    Column(column, horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(20.dp))
                        header(false)
                        Spacer(Modifier.weight(1f))
                        controls()
                        Spacer(Modifier.height(28.dp))
                    }
                }
            }

            // Wide windows and book posture: the person on one side, the controls on the other.
            // Flex Mode on a table: the person above the fold, the controls below it.
            Split.SIDE_BY_SIDE, Split.TOP_BOTTOM -> TwoPanes(
                layout,
                first = { insets ->
                    Box(
                        Modifier.fillMaxSize().windowInsetsPadding(insets).verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) { header(layout.compactHeight) }
                    }
                },
                second = { insets ->
                    Box(
                        Modifier.fillMaxSize().windowInsetsPadding(insets).padding(horizontal = 20.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.widthIn(max = 480.dp)) { controls() }
                    }
                },
            )
        }

        // Panels stay on the controls' side of the fold, and below it in Flex Mode.
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val panelPlacement = when (layout.split) {
            Split.NONE -> Modifier.align(Alignment.BottomCenter).widthIn(max = PANEL_MAX_WIDTH)
            Split.SIDE_BY_SIDE -> {
                val second = if (rtl && layout.atFold) layout.first else windowWidth - layout.first - layout.gap
                Modifier.align(Alignment.BottomEnd).width(min(second.dp, PANEL_MAX_WIDTH))
            }
            Split.TOP_BOTTOM -> Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = PANEL_MAX_WIDTH)
                .heightIn(max = (windowHeight - layout.first - layout.gap).dp)
        }
        GlassPanel(visible = panel == Panel.NOISE, onDismiss = { panel = Panel.NONE }, modifier = panelPlacement) {
            Text("Noise cancellation", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            NoiseToggles(noise, availability, actions.onNoise)
        }
        GlassPanel(visible = panel == Panel.ROUTES, onDismiss = { panel = Panel.NONE }, modifier = panelPlacement) {
            Text("Audio output", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ui.routes.forEach { route ->
                    val selected = route.id == ui.route?.id
                    GlassButton(
                        onClick = {
                            actions.onRoute(route)
                            panel = Panel.NONE
                        },
                        modifier = Modifier.fillMaxWidth(),
                        tint = if (selected) MaterialTheme.colorScheme.primary else Color.Unspecified,
                    ) {
                        Icon(routeIcon(route.type), contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text(route.name, modifier = Modifier.weight(1f))
                        if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected")
                    }
                }
            }
        }
    }
}

private val PANEL_MAX_WIDTH = 560.dp

/** Below this height (dp) a single-pane call screen drops the avatar and shrinks its buttons. */
private const val TINY_HEIGHT = 520f

/** Which radio, who, and how the call is going. [compact] for short windows and Flex Mode. */
@Composable
private fun CallHeader(
    state: CallState,
    ui: CallUiState,
    actions: CallActions,
    compact: Boolean,
    onPipSource: (android.graphics.Rect) -> Unit,
    showAvatar: Boolean = true,
) {
    val peer = state.peer
    val ringing = state is CallState.Incoming || state is CallState.Ringing || state is CallState.Dialing
    StateChip(state, ui)
    if (showAvatar) {
        Spacer(Modifier.height(if (compact) 14.dp else 36.dp))
        AvatarWithHalo(
            peer?.name ?: "",
            ringing,
            if (compact) 84.dp else 124.dp,
            muted = ui.muted && state is CallState.Active,
            modifier =
            // Where picture-in-picture grows from: a 3:4 area around the avatar, matching its window.
            Modifier.onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInWindow()
                val halfWidth = bounds.width / 2f
                val halfHeight = halfWidth * 4f / 3f
                onPipSource(
                    android.graphics.Rect(
                        (bounds.center.x - halfWidth).roundToInt(),
                        (bounds.center.y - halfHeight).roundToInt(),
                        (bounds.center.x + halfWidth).roundToInt(),
                        (bounds.center.y + halfHeight).roundToInt(),
                    ),
                )
            },
        )
    }
    Spacer(Modifier.height(if (!showAvatar) 12.dp else if (compact) 10.dp else 18.dp))
    Text(
        peer?.name ?: "Call ended",
        style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(if (compact) 4.dp else 8.dp))
    StatusLine(state, ui)
    AnimatedVisibility(ui.canResume && state is CallState.Active, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
        GlassButton(
            onClick = actions.onResume,
            modifier = Modifier.padding(top = 14.dp),
            tint = CallGreen,
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Resume call")
        }
    }
}

/** Answer/decline while ringing, or the in-call buttons. */
@Composable
private fun CallControls(
    state: CallState,
    ui: CallUiState,
    actions: CallActions,
    onNoise: () -> Unit,
    onRoutes: () -> Unit,
    small: Boolean = false,
) {
    val controls = when (state) {
        is CallState.Incoming -> Controls.INCOMING
        is CallState.Dialing, is CallState.Ringing, is CallState.Active -> Controls.IN_CALL
        else -> Controls.ENDED
    }
    AnimatedContent(
        targetState = controls,
        transitionSpec = {
            (slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it / 2 } + fadeIn(gentle))
                .togetherWith(slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it / 3 } + fadeOut())
        },
        label = "controls",
    ) { kind ->
        when (kind) {
            Controls.INCOMING -> IncomingControls(actions, small)
            Controls.IN_CALL -> InCallControls(
                active = state is CallState.Active,
                ui = ui,
                actions = actions,
                onNoise = onNoise,
                onRoutes = onRoutes,
                small = small,
            )

            Controls.ENDED -> Spacer(Modifier.height(if (small) 100.dp else 140.dp).fillMaxWidth())
        }
    }
}

/**
 * The call in its picture-in-picture window: who, and the timer. The window's
 * own buttons mute and hang up. The liquid stays still here to save battery.
 */
@Composable
private fun PipCallContent(state: CallState, ui: CallUiState) {
    val peer = state.peer
    GlassBackdrop(speed = 1f, resolutionScale = 0.5f, scrim = 0.30f, motion = false) {
        Column(
            Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Avatar(peer?.name ?: "", 52.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                peer?.name ?: "Call ended",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            val status = when (state) {
                is CallState.Dialing -> "Connecting…"
                is CallState.Ringing -> "Ringing…"
                is CallState.Incoming -> "Incoming call"
                is CallState.Active -> if (ui.onHold) "On hold" else formatDuration(rememberTickingNow() - state.connectedAtMs)
                else -> "Call ended"
            }
            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (ui.muted) {
                Spacer(Modifier.height(4.dp))
                Icon(Icons.Filled.MicOff, contentDescription = "Muted", modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** The call's state at a glance: a coloured chip saying what's happening and over which radio. */
@Composable
private fun StateChip(state: CallState, ui: CallUiState) {
    val peer = state.peer
    val transport = if (peer?.transport == Transport.WIFI) "Wi-Fi" else "Bluetooth"
    val (label, color) = when {
        state is CallState.Dialing -> "Connecting · $transport" to Amber
        state is CallState.Ringing -> "Ringing · $transport" to RingBlue
        state is CallState.Incoming -> "Incoming · $transport" to RingBlue
        state is CallState.Active && (ui.onHold || ui.peerOnHold) -> "On hold" to HoldGrey
        state is CallState.Active -> "Connected · $transport" to CallGreen
        else -> "Call ended" to HoldGrey
    }
    val pulsing = (state is CallState.Ringing || state is CallState.Incoming || state is CallState.Dialing) && LocalMotionAllowed.current
    val dotAlpha = if (pulsing) breathing(0.35f, 700) else 1f
    val animated by animateColorAsState(color, label = "chip")
    GlassSurface(shape = RoundedCornerShape(50)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).graphicsLayer { alpha = dotAlpha }.clip(CircleShape).background(animated))
            Spacer(Modifier.width(8.dp))
            Icon(if (peer?.transport == Transport.WIFI) Icons.Filled.Wifi else Icons.Filled.Bluetooth, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            AnimatedContent(label, transitionSpec = { fadeIn(gentle).togetherWith(fadeOut(gentle)) }, label = "chipText") { text ->
                Text(text, style = MaterialTheme.typography.labelLarge)
            }
            if (state is CallState.Active && ui.linkQuality != LinkQuality.UNKNOWN) {
                Spacer(Modifier.width(10.dp))
                SignalBars(
                    when (ui.linkQuality) {
                        LinkQuality.EXCELLENT -> 4
                        LinkQuality.GOOD -> 3
                        else -> 1
                    },
                )
            }
        }
    }
}

private val Amber = Color(0xFFF59E0B)
private val RingBlue = Color(0xFF60A5FA)
private val HoldGrey = Color(0xFF9CA3AF)

@Composable
private fun AvatarWithHalo(name: String, ringing: Boolean, size: Dp, modifier: Modifier = Modifier, muted: Boolean = false) {
    // Breathe only while ringing (and motion is allowed), so nothing ticks during a call.
    val breath = if (ringing && LocalMotionAllowed.current) breathing(1.05f, 1400) else 1f
    Box(modifier.size(size * 1.7f), contentAlignment = Alignment.Center) {
        AnimatedVisibility(ringing, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.matchParentSize()) {
            PulseRings(Color.White, Modifier.fillMaxSize(), rings = 3, periodMs = 2600)
        }
        Box {
            Avatar(
                name,
                size,
                Modifier.graphicsLayer {
                    scaleX = breath
                    scaleY = breath
                },
            )
            // A clear "you're muted" badge on the avatar.
            AnimatedVisibility(
                muted,
                enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier.align(Alignment.BottomEnd),
            ) {
                Box(
                    Modifier.size(size * 0.32f).clip(CircleShape).background(HangUpRed),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.MicOff, contentDescription = "You're muted", tint = Color.White, modifier = Modifier.size(size * 0.18f))
                }
            }
        }
    }
}

@Composable
private fun StatusLine(state: CallState, ui: CallUiState) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn(gentle).togetherWith(fadeOut(gentle)) },
        contentKey = { it::class },
        label = "status",
    ) { shown ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when (shown) {
                is CallState.Dialing -> Text("Connecting…", color = muted)
                is CallState.Ringing -> Text("Ringing…", color = muted)
                is CallState.Incoming -> Text("Incoming call", color = muted)
                is CallState.Active -> {
                    val now = rememberTickingNow()
                    Text(formatDuration(now - shown.connectedAtMs), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    val details = buildList {
                        ui.latencyMs?.let { add("≈ $it ms delay") }
                        if (ui.linkQuality == LinkQuality.POOR) add("Weak link: move closer")
                    }
                    if (details.isNotEmpty()) {
                        Text(details.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = muted)
                    }
                    val notes = buildList {
                        if (ui.onHold) add(if (ui.canResume) "On hold" else "On hold. Another call is using audio")
                        if (ui.peerOnHold) add("The other phone put you on hold")
                        if (ui.peerMuted) add("The other person is muted")
                        ui.error?.let { add(it) }
                    }
                    notes.forEach {
                        Spacer(Modifier.height(4.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                }

                else -> Text("Call ended", color = muted)
            }
        }
    }
}

@Composable
private fun breathing(to: Float, periodMs: Int): Float {
    val transition = rememberInfiniteTransition(label = "breath")
    val value by transition.animateFloat(
        initialValue = 1f,
        targetValue = to,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathValue",
    )
    return value
}

/**
 * Answering: swipe right to answer, left to decline, so a phone in a pocket
 * doesn't answer by itself. Tiny windows keep two plain buttons.
 */
@Composable
private fun IncomingControls(actions: CallActions, small: Boolean) {
    if (!small) {
        SwipeToAnswer(onAnswer = actions.onAnswer, onDecline = actions.onDecline, modifier = Modifier.padding(vertical = 24.dp))
        return
    }
    val glow = if (LocalMotionAllowed.current) breathing(1.08f, 900) else 1f
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
        RoundAction(Icons.Filled.CallEnd, "Decline", HangUpRed, actions.onDecline, small)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                PulseRings(CallGreen, Modifier.matchParentSize(), rings = 2, periodMs = 1800)
                GlassIconButton(
                    onClick = actions.onAnswer,
                    icon = Icons.Filled.Call,
                    contentDescription = "Answer",
                    size = 62.dp,
                    tint = CallGreen,
                    haptic = HapticFeedbackType.Confirm,
                    modifier = Modifier.graphicsLayer {
                        scaleX = glow
                        scaleY = glow
                    },
                )
            }
            Text("Answer", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun InCallControls(
    active: Boolean,
    ui: CallUiState,
    actions: CallActions,
    onNoise: () -> Unit,
    onRoutes: () -> Unit,
    small: Boolean,
) {
    val toggleSize = if (small) 56.dp else 68.dp
    val hasExternal = ui.routes.any { it.type.isHeadset }
    val routeLabel = when (ui.route?.type) {
        RouteType.SPEAKER -> "Speaker"
        RouteType.BLUETOOTH -> ui.route.name
        RouteType.WIRED -> "Headset"
        else -> if (hasExternal) "Phone" else "Speaker"
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            GlassToggleButton(
                checked = ui.muted,
                onClick = actions.onMute,
                icon = if (ui.muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                label = if (ui.muted) "Unmute" else "Mute",
                size = toggleSize,
                enabled = active,
            )
            GlassToggleButton(
                checked = ui.route?.type == RouteType.SPEAKER,
                onClick = { if (hasExternal) onRoutes() else actions.onSpeaker() },
                icon = ui.route?.type?.let(::routeIcon) ?: Icons.AutoMirrored.Filled.VolumeUp,
                label = routeLabel,
                size = toggleSize,
            )
            GlassToggleButton(checked = false, onClick = onNoise, icon = Icons.Filled.GraphicEq, label = "Noise", size = toggleSize)
        }
        Spacer(Modifier.height(if (small) 10.dp else 30.dp))
        RoundAction(Icons.Filled.CallEnd, "Hang up", HangUpRed, actions.onHangUp, small)
    }
}

@Composable
private fun RoundAction(icon: ImageVector, label: String, color: Color, onClick: () -> Unit, small: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(if (small) 76.dp else 120.dp), contentAlignment = Alignment.Center) {
            GlassIconButton(
                onClick = onClick,
                icon = icon,
                contentDescription = label,
                size = if (small) 62.dp else 78.dp,
                tint = color,
                haptic = HapticFeedbackType.Reject,
            )
        }
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

/** An in-window glass sheet (so it can blur the liquid behind it), with a tap-outside scrim. */
@Composable
private fun BoxScope.GlassPanel(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(enabled = visible, onBack = onDismiss)
    AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.matchParentSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.30f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
    }
    AnimatedVisibility(
        visible,
        enter = slideInVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
        exit = slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it } + fadeOut(),
        modifier = modifier,
    ) {
        GlassSurface(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(12.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            shape = RoundedCornerShape(32.dp),
        ) {
            Column(
                Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                content = content,
            )
        }
    }
}

private fun routeIcon(type: RouteType): ImageVector = when (type) {
    RouteType.EARPIECE -> Icons.Filled.PhoneAndroid
    RouteType.SPEAKER -> Icons.AutoMirrored.Filled.VolumeUp
    RouteType.BLUETOOTH -> Icons.Filled.Bluetooth
    RouteType.WIRED -> Icons.Filled.Headset
}
