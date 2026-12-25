package com.codemew.bluecall.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PhoneLocked
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.data.AppSettings
import com.codemew.bluecall.data.ThemeStyle
import com.codemew.bluecall.ui.Avatar
import com.codemew.bluecall.ui.PulseRings
import com.codemew.bluecall.ui.glass.GlassButton
import com.codemew.bluecall.ui.glass.GlassCard
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.settings.NameField
import com.codemew.bluecall.ui.settings.PaletteSwatch
import com.codemew.bluecall.ui.settings.StyleTile
import com.codemew.bluecall.ui.theme.CallGreen
import com.codemew.bluecall.ui.theme.LocalBlueCallLook
import com.codemew.bluecall.ui.theme.Palettes
import com.codemew.bluecall.ui.theme.Styles

/** What the welcome tour shows. */
data class OnboardingUi(
    val settings: AppSettings,
    val deviceName: String,
    val permissionsGranted: Boolean,
    /** A required permission was refused for good: only the app's settings page can grant it. */
    val permissionsBlocked: Boolean,
    val notificationsAllowed: Boolean,
    val fullScreenAllowed: Boolean,
    val batteryUnrestricted: Boolean,
    val isSamsung: Boolean,
)

class OnboardingActions(
    val onRequestPermissions: () -> Unit,
    val onOpenAppSettings: () -> Unit,
    val onName: (String) -> Unit,
    val onLook: (ThemeStyle, String) -> Unit,
    val onAllowNotifications: () -> Unit,
    val onAllowFullScreen: () -> Unit,
    val onAllowBattery: () -> Unit,
    val onSamsungBattery: () -> Unit,
    val onFinish: () -> Unit,
)

private enum class Step { WELCOME, PERMISSIONS, NAME, LOOK, REACHABLE, DONE }

/**
 * The welcome tour: what BlueCall is, why it needs each permission, your name,
 * a look you like, and how to stay reachable. Every step after permissions
 * can be skipped, and everything can be changed later in Settings.
 */
@Composable
fun OnboardingScreen(ui: OnboardingUi, actions: OnboardingActions) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val step = Step.entries[stepIndex]
    fun go(to: Step) {
        stepIndex = to.ordinal
    }

    // Once the permissions are granted, move on by itself.
    LaunchedEffect(ui.permissionsGranted, step) {
        if (step == Step.PERMISSIONS && ui.permissionsGranted) go(Step.NAME)
    }

    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.fillMaxHeight().widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            StepDots(step)
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val spec = spring<IntOffset>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                    (slideInHorizontally(spec) { w -> if (forward) w / 3 else -w / 3 } + fadeIn())
                        .togetherWith(slideOutHorizontally(spec) { w -> if (forward) -w / 3 else w / 3 } + fadeOut())
                },
                modifier = Modifier.weight(1f),
                label = "step",
            ) { shown ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    when (shown) {
                        Step.WELCOME -> WelcomeStep()
                        Step.PERMISSIONS -> PermissionsStep(ui)
                        Step.NAME -> NameStep(ui, actions)
                        Step.LOOK -> LookStep(ui, actions)
                        Step.REACHABLE -> ReachableStep(ui, actions)
                        Step.DONE -> DoneStep(ui)
                    }
                }
            }
            NavigationBar(
                step = step,
                ui = ui,
                onBack = { if (step.ordinal > 0) go(Step.entries[step.ordinal - 1]) },
                onNext = {
                    when (step) {
                        Step.PERMISSIONS -> when {
                            ui.permissionsGranted -> go(Step.NAME)
                            ui.permissionsBlocked -> actions.onOpenAppSettings()
                            else -> actions.onRequestPermissions()
                        }

                        Step.DONE -> actions.onFinish()
                        else -> go(Step.entries[step.ordinal + 1])
                    }
                },
            )
        }
    }
}

@Composable
private fun StepDots(step: Step) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Step.entries.forEach { s ->
            val active = s == step
            val width by animateDpAsState(if (active) 26.dp else 8.dp, spring(dampingRatio = 0.7f), label = "dot")
            val color by animateColorAsState(
                if (s.ordinal <= step.ordinal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                label = "dotColor",
            )
            Box(Modifier.padding(horizontal = 4.dp).size(width, 8.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun NavigationBar(step: Step, ui: OnboardingUi, onBack: () -> Unit, onNext: () -> Unit) {
    val next = when (step) {
        Step.WELCOME -> "Get started"
        Step.PERMISSIONS -> when {
            ui.permissionsGranted -> "Next"
            ui.permissionsBlocked -> "Open app settings"
            else -> "Allow"
        }

        Step.REACHABLE -> "Next"
        Step.DONE -> "Start calling"
        else -> "Next"
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        if (step != Step.WELCOME && step != Step.DONE) {
            TextButton(onClick = onBack) { Text("Back") }
        } else {
            Spacer(Modifier.width(1.dp))
        }
        Spacer(Modifier.weight(1f))
        GlassButton(
            onClick = onNext,
            tint = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            haptic = HapticFeedbackType.Confirm,
        ) {
            Text(next, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun ColumnScope.Headline(title: String, body: String) {
    Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
    Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ColumnScope.WelcomeStep() {
    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
        PulseRings(MaterialTheme.colorScheme.primary, Modifier.size(220.dp), rings = 3, periodMs = 3200)
        GlassSurface(Modifier.size(104.dp), shape = CircleShape) {
            Icon(
                Icons.Filled.PhoneInTalk,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp).align(Alignment.Center),
            )
        }
    }
    Headline(
        "Welcome to BlueCall",
        "Talk to phones near you over Bluetooth or direct Wi-Fi. No internet, SIM, account or pairing.",
    )
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Point(Icons.Filled.Bluetooth, "Phone to phone", "Open BlueCall on both phones and they find each other.")
            Point(Icons.Filled.Wifi, "Clear, quick calls", "Low-delay audio with noise cancellation on by default.")
            Point(Icons.Filled.BatteryChargingFull, "Easy on battery", "When you exit, nothing of BlueCall keeps running.")
        }
    }
}

@Composable
private fun ColumnScope.PermissionsStep(ui: OnboardingUi) {
    Headline("A few permissions", "BlueCall asks only for what calls need. You'll see Android's prompts next.")
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Point(
                Icons.Filled.Sensors,
                "Nearby devices",
                "To find, be found by and connect to phones with BlueCall open. Your location is never used.",
                done = ui.permissionsGranted,
            )
            Point(Icons.Filled.Mic, "Microphone", "For your voice, only while a call is in progress.", done = ui.permissionsGranted)
            Point(Icons.Filled.Notifications, "Notifications", "To ring for incoming calls, also on the lock screen.", done = ui.notificationsAllowed)
        }
    }
    if (ui.permissionsBlocked) {
        Text(
            "Android won't ask again. Turn on Nearby devices and Microphone in BlueCall's app settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun ColumnScope.NameStep(ui: OnboardingUi, actions: OnboardingActions) {
    Headline("What should others see?", "This is the name nearby phones show for you.")
    val name = ui.settings.displayName.trim().ifEmpty { ui.deviceName }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { Avatar(name, 96.dp) }
    GlassCard { NameField(ui.settings.displayName, ui.deviceName, actions.onName) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.LookStep(ui: OnboardingUi, actions: OnboardingActions) {
    val theme = ui.settings.theme
    Headline("Pick a look", "Eight styles and ${Palettes.presets.size + 2} colour palettes. Change them any time in Settings.")
    GlassCard {
        Text("Style", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 2.dp)) {
            items(Styles.all, key = { it.style.name }) { spec ->
                StyleTile(spec, theme, selected = spec.style == theme.style) {
                    actions.onLook(spec.style, Palettes.resolveId(theme.palette))
                }
            }
        }
    }
    GlassCard {
        Text("Colours", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        val context = LocalContext.current
        val dark = LocalBlueCallLook.current.dark
        val dynamic = remember(dark) {
            val s = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            Palettes.liquidFrom(listOf(s.primary, s.tertiary, s.secondary, s.primaryContainer))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Palettes.featured.forEach { id ->
                PaletteSwatch(
                    Palettes.displayName(id),
                    if (id == Palettes.DYNAMIC) dynamic else Palettes.preset(id)?.liquid ?: dynamic,
                    selected = Palettes.resolveId(theme.palette) == id,
                ) { actions.onLook(theme.style, id) }
            }
        }
    }
}

@Composable
private fun ColumnScope.ReachableStep(ui: OnboardingUi, actions: OnboardingActions) {
    Headline("Stay reachable", "Optional, but it makes sure calls ring even when the phone is locked.")
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Setup(Icons.Filled.Notifications, "Ring for calls", "Allow notifications.", ui.notificationsAllowed, actions.onAllowNotifications)
            Setup(Icons.Filled.PhoneLocked, "Calls on the lock screen", "Show incoming calls full screen.", ui.fullScreenAllowed, actions.onAllowFullScreen)
            Setup(
                Icons.Filled.BatteryChargingFull,
                "Not paused in the background",
                if (ui.isSamsung) "Set battery to Unrestricted. Samsung also has Never sleeping apps." else "Set battery to Unrestricted.",
                ui.batteryUnrestricted,
                actions.onAllowBattery,
            )
            if (ui.isSamsung) TextButton(onClick = actions.onSamsungBattery) { Text("Samsung: Never sleeping apps") }
        }
    }
    Text(
        "These only matter while BlueCall is open. After you exit, nothing of it runs.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ColumnScope.DoneStep(ui: OnboardingUi) {
    val name = ui.settings.displayName.trim().ifEmpty { ui.deviceName }
    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
        PulseRings(CallGreen, Modifier.size(200.dp), rings = 2, periodMs = 2600)
        Avatar(name, 96.dp)
    }
    Text(
        "You're all set",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        "Nearby phones with BlueCall open will see you as “$name”. Ask a friend to open BlueCall too, then tap their name to call.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Point(icon: ImageVector, title: String, body: String, done: Boolean = false) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (done) Icon(Icons.Filled.CheckCircle, contentDescription = "Granted", tint = CallGreen)
    }
}

@Composable
private fun Setup(icon: ImageVector, title: String, body: String, done: Boolean, onAllow: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        if (done) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Done", tint = CallGreen)
        } else {
            GlassButton(onClick = onAllow, tint = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                Text("Allow")
            }
        }
    }
}
