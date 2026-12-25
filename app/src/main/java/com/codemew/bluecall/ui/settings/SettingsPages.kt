package com.codemew.bluecall.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.AppIcons
import com.codemew.bluecall.R
import com.codemew.bluecall.data.AppSettings
import com.codemew.bluecall.ui.NoiseToggles
import com.codemew.bluecall.ui.ToggleRow
import com.codemew.bluecall.ui.glass.GlassButton
import com.codemew.bluecall.ui.glass.GlassCard
import com.codemew.bluecall.ui.glass.GlassSegmentedRow
import com.codemew.bluecall.ui.theme.CallGreen
import com.codemew.bluecall.ui.theme.HangUpRed
import kotlinx.coroutines.delay

@Composable
internal fun CallsPage(ui: SettingsUi, actions: SettingsActions) {
    val s = ui.settings
    GlassCard {
        CardTitle("Connections")
        ToggleRow(
            title = "Wi-Fi calling",
            subtitle = if (ui.wifiCallingSupported) {
                "Call nearby phones over direct Wi-Fi (Wi-Fi Aware) as well as Bluetooth. No router needed. " +
                    "Uses a little more battery while BlueCall is open."
            } else {
                "This phone doesn't support Wi-Fi Aware, so calls use Bluetooth."
            },
            checked = s.wifiCalling,
            enabled = ui.wifiCallingSupported,
            onChange = actions.onWifiCalling,
        )
        ToggleRow(
            title = "Use system calling",
            subtitle = if (ui.systemCallingSupported) {
                "Calls show up like phone calls, so earphones, car kits and watches can answer, hang up and " +
                    "take the audio as soon as they connect. Applies from the next call."
            } else {
                "This phone doesn't have Android's calling system; BlueCall routes audio itself."
            },
            checked = s.systemCalling,
            enabled = ui.systemCallingSupported,
            onChange = actions.onSystemCalling,
        )
    }
    GlassCard {
        CardTitle("Call quality")
        ToggleRow(
            title = "Ultra-low latency",
            subtitle = "10 ms audio frames: about 10 ms less delay for slightly more battery. Applies from the next call.",
            checked = s.ultraLowLatency,
            enabled = true,
            onChange = actions.onUltraLowLatency,
        )
    }
}

@Composable
internal fun SoundPage(ui: SettingsUi, actions: SettingsActions) {
    GlassCard {
        CardTitle("Noise cancellation")
        Hint("Each one can be turned off on its own. Changes apply instantly, even during a call.")
        NoiseToggles(ui.settings.noise, ui.availability, actions.onNoise)
    }
}

@Composable
internal fun BatteryPage(ui: SettingsUi, actions: SettingsActions) {
    GlassCard {
        CardTitle("Go offline when idle")
        val choices = AppSettings.AUTO_OFFLINE_CHOICES
        GlassSegmentedRow(
            options = choices.map { if (it == 0) "Never" else "$it min" },
            selected = choices.indexOf(ui.settings.autoOfflineMinutes).coerceAtLeast(0),
            onSelect = { actions.onAutoOffline(choices[it]) },
        )
        Spacer(Modifier.height(10.dp))
        Hint(
            "If no call happens for this long while BlueCall is in the background, it shuts down completely. " +
                "It never wakes your phone to do this; it checks the next time the phone wakes up anyway.",
        )
    }
    GlassCard {
        CardTitle("Ring while locked")
        if (ui.batteryUnrestricted) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CallGreen)
                Spacer(Modifier.width(8.dp))
                Text("Battery use: Unrestricted. Calls ring while locked.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            GlassButton(onClick = actions.onAllowBattery, modifier = Modifier.fillMaxWidth(), tint = MaterialTheme.colorScheme.primary) {
                Text("Let BlueCall ring while the phone is locked")
            }
        }
        if (ui.isSamsung) {
            TextButton(onClick = actions.onSamsungBattery) { Text("Samsung: add BlueCall to Never sleeping apps") }
        }
        Hint("These settings only matter while BlueCall is open. After Exit nothing of BlueCall runs at all.")
    }
}

@Composable
internal fun PrivacyPage(ui: SettingsUi, actions: SettingsActions) {
    GlassCard {
        CardTitle("Recent calls")
        ToggleRow(
            title = "Save recent calls",
            subtitle = "Shows who you called and who called you on the home screen, with one-tap call back. " +
                "Kept only on this phone, never shared.",
            checked = ui.settings.saveCallHistory,
            enabled = true,
            onChange = actions.onSaveCallHistory,
        )
        Spacer(Modifier.height(6.dp))
        ConfirmButton("Clear recent calls", "Tap again to clear", actions.onClearRecents)
        Spacer(Modifier.height(6.dp))
        Hint("Favourites are kept when you clear recent calls.")
    }
    GlassCard {
        CardTitle("Phone ID")
        Hint(
            "Nearby phones recognise yours by a random ID, shown to them with your name while BlueCall is open, " +
                "so your recent calls and favourites find each other. A new ID makes this phone look new to everyone. " +
                "It takes effect the next time BlueCall starts.",
        )
        Spacer(Modifier.height(10.dp))
        ConfirmButton("Reset phone ID", "Tap again to reset", actions.onResetPhoneId)
    }
}

/** A button that asks for a second tap within a few seconds before doing something that can't be undone. */
@Composable
private fun ConfirmButton(label: String, confirmLabel: String, onConfirm: () -> Unit) {
    var armed by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(armed, done) {
        if (armed || done) {
            delay(4_000)
            armed = false
            done = false
        }
    }
    GlassButton(
        onClick = {
            if (armed) {
                onConfirm()
                armed = false
                done = true
            } else {
                armed = true
            }
        },
        modifier = Modifier.fillMaxWidth(),
        tint = if (armed) HangUpRed else Color.Unspecified,
    ) {
        Text(if (done) "Done" else if (armed) confirmLabel else label)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppIconPage(selected: String, actions: SettingsActions) {
    GlassCard {
        CardTitle("App icon")
        Hint("Every icon also follows your phone's themed icons, if you use them.")
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AppIcons.all.forEach { icon ->
                val isSelected = icon.id == AppIcons.byId(selected).id
                Column(
                    Modifier
                        .width(76.dp)
                        .selectable(
                            selected = isSelected,
                            onClick = { actions.onAppIcon(icon.id) },
                            role = Role.RadioButton,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.linearGradient(icon.colors))
                            .border(
                                if (isSelected) 3.dp else 1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.35f),
                                RoundedCornerShape(22.dp),
                            ),
                    ) {
                        Image(
                            painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(icon.glyph),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        icon.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Hint(
            "Your home screen can take a few seconds to show the new icon. If BlueCall disappears from your home " +
                "screen, add it again from the apps list.",
        )
    }
}

@Composable
internal fun AboutPage(ui: SettingsUi, actions: SettingsActions) {
    GlassCard {
        CardTitle("BlueCall")
        Text(ui.versionText, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Hint("Calls between nearby phones over Bluetooth or direct Wi-Fi. No internet, SIM or account.")
        Spacer(Modifier.height(12.dp))
        GlassButton(onClick = actions.onReplayTour, modifier = Modifier.fillMaxWidth()) { Text("Show the welcome tour again") }
    }
    GlassCard {
        CardTitle("Open-source software")
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "libopus — BSD-3-Clause",
                "RNNoise — BSD-3-Clause",
                "Haze — Apache 2.0",
                "Jetpack Compose, Telecom and WindowManager — Apache 2.0",
                "Material icons — Apache 2.0",
            ).forEach { Hint(it) }
        }
    }
}
