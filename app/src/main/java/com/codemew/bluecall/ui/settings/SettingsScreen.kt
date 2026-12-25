package com.codemew.bluecall.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.AppIcons
import com.codemew.bluecall.audio.EffectAvailability
import com.codemew.bluecall.data.AppSettings
import com.codemew.bluecall.data.GlassStyle
import com.codemew.bluecall.data.NoiseSettings
import com.codemew.bluecall.data.ThemeMode
import com.codemew.bluecall.data.ThemeStyle
import com.codemew.bluecall.ui.Avatar
import com.codemew.bluecall.ui.adaptive.LocalFold
import com.codemew.bluecall.ui.adaptive.PaneLayouts
import com.codemew.bluecall.ui.adaptive.Split
import com.codemew.bluecall.ui.adaptive.TwoPanes
import com.codemew.bluecall.ui.glass.GlassIconButton
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.theme.Palettes
import com.codemew.bluecall.ui.theme.Styles

/** The pages of Settings, in the order they're listed. */
enum class SettingsPage(val title: String) {
    APPEARANCE("Appearance"),
    APP_ICON("App icon"),
    CALLS("Calls"),
    SOUND("Sound & noise"),
    BATTERY("Battery"),
    PRIVACY("Privacy & data"),
    ABOUT("About"),
}

/** What Settings shows. */
data class SettingsUi(
    val settings: AppSettings,
    val deviceName: String,
    val availability: EffectAvailability,
    val batteryUnrestricted: Boolean,
    val isSamsung: Boolean,
    val wifiCallingSupported: Boolean,
    val systemCallingSupported: Boolean,
    val versionText: String,
)

class SettingsActions(
    val onBack: () -> Unit,
    val onName: (String) -> Unit,
    val onNoise: (NoiseSettings) -> Unit,
    val onUltraLowLatency: (Boolean) -> Unit,
    val onAutoOffline: (Int) -> Unit,
    val onAllowBattery: () -> Unit,
    val onSamsungBattery: () -> Unit,
    val onStyle: (ThemeStyle) -> Unit,
    val onPalette: (String) -> Unit,
    val onLook: (ThemeStyle, String) -> Unit,
    val onThemeMode: (ThemeMode) -> Unit,
    val onCustomHue: (Float) -> Unit,
    val onGlassStyle: (GlassStyle) -> Unit,
    val onAnimatedBackgrounds: (Boolean) -> Unit,
    val onWifiCalling: (Boolean) -> Unit,
    val onSystemCalling: (Boolean) -> Unit,
    val onSaveCallHistory: (Boolean) -> Unit,
    val onClearRecents: () -> Unit,
    val onResetPhoneId: () -> Unit,
    val onAppIcon: (String) -> Unit,
    val onReplayTour: () -> Unit,
)

/**
 * Settings: a list of sections, each opening its own page. On wide windows
 * (Fold main screen, book posture) the list stays on the left with the open
 * page on the right.
 *
 * @param page the open page, or null for the list (one-pane windows only).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    ui: SettingsUi,
    page: SettingsPage?,
    onPage: (SettingsPage?) -> Unit,
    actions: SettingsActions,
) {
    val window = LocalWindowInfo.current.containerSize
    val layout = with(LocalDensity.current) {
        PaneLayouts.settings(window.width.toDp().value, window.height.toDp().value, LocalFold.current)
    }
    val twoPanes = layout.split == Split.SIDE_BY_SIDE
    BackHandler(enabled = page != null && !twoPanes) { onPage(null) }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            TopAppBar(
                title = {
                    AnimatedContent(
                        targetState = if (twoPanes) null else page,
                        transitionSpec = { fadeIn().togetherWith(fadeOut()) },
                        label = "title",
                    ) { shown -> Text(shown?.title ?: "Settings", fontWeight = FontWeight.SemiBold) }
                },
                navigationIcon = {
                    GlassIconButton(
                        onClick = { if (page != null && !twoPanes) onPage(null) else actions.onBack() },
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.padding(start = 12.dp),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
            )
        },
    ) { padding ->
        if (twoPanes) {
            val open = page ?: SettingsPage.APPEARANCE
            TwoPanes(
                layout,
                first = { insets ->
                    SettingsColumn(padding, insets.only(WindowInsetsSides.Start), Modifier.fillMaxSize(), end = 8.dp) {
                        SettingsList(ui, open, onOpen = onPage, actions)
                    }
                },
                second = { insets ->
                    AnimatedContent(open, transitionSpec = { fadeIn().togetherWith(fadeOut()) }, label = "page") { shown ->
                        SettingsColumn(padding, insets.only(WindowInsetsSides.End), Modifier.fillMaxSize(), start = 8.dp) {
                            SettingsPageContent(shown, ui, actions)
                        }
                    }
                },
            )
        } else {
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    val forward = targetState != null
                    val spec = spring<IntOffset>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                    (slideInHorizontally(spec) { w -> if (forward) w / 3 else -w / 3 } + fadeIn())
                        .togetherWith(slideOutHorizontally(spec) { w -> if (forward) -w / 3 else w / 3 } + fadeOut())
                },
                label = "settingsPage",
            ) { shown ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    SettingsColumn(
                        padding,
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                        Modifier.fillMaxHeight().widthIn(max = layout.maxContentWidth.dp).fillMaxWidth(),
                    ) {
                        if (shown == null) SettingsList(ui, null, onOpen = onPage, actions) else SettingsPageContent(shown, ui, actions)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPageContent(page: SettingsPage, ui: SettingsUi, actions: SettingsActions) {
    when (page) {
        SettingsPage.APPEARANCE -> AppearancePage(ui.settings, actions)
        SettingsPage.APP_ICON -> AppIconPage(ui.settings.appIcon, actions)
        SettingsPage.CALLS -> CallsPage(ui, actions)
        SettingsPage.SOUND -> SoundPage(ui, actions)
        SettingsPage.BATTERY -> BatteryPage(ui, actions)
        SettingsPage.PRIVACY -> PrivacyPage(ui, actions)
        SettingsPage.ABOUT -> AboutPage(ui, actions)
    }
}

/** Your name at the top, then every section with a summary of what's set. */
@Composable
private fun SettingsList(ui: SettingsUi, selected: SettingsPage?, onOpen: (SettingsPage) -> Unit, actions: SettingsActions) {
    val s = ui.settings
    val name = s.displayName.trim().ifEmpty { ui.deviceName }
    GlassSurface(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(name, 56.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "How nearby phones see you",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            NameField(s.displayName, ui.deviceName, actions.onName)
        }
    }

    val noiseOn = with(s.noise) { listOf(echoCancellation, noiseSuppression, autoGain, aiNoiseReduction, lowCutFilter).count { it } }
    SettingsGroup {
        SettingsRow(
            Icons.Filled.Palette, "Appearance",
            "${Styles.spec(s.theme.style).name} · ${Palettes.displayName(Palettes.resolveId(s.theme.palette))}",
            selected == SettingsPage.APPEARANCE,
        ) { onOpen(SettingsPage.APPEARANCE) }
        SettingsRow(Icons.Filled.Apps, "App icon", AppIcons.byId(s.appIcon).name, selected == SettingsPage.APP_ICON) {
            onOpen(SettingsPage.APP_ICON)
        }
    }
    SettingsGroup {
        SettingsRow(
            Icons.Filled.Call, "Calls",
            buildList {
                add(if (s.wifiCalling && ui.wifiCallingSupported) "Bluetooth and Wi-Fi" else "Bluetooth")
                if (s.systemCalling && ui.systemCallingSupported) add("system calling")
                if (s.ultraLowLatency) add("ultra-low latency")
            }.joinToString(" · "),
            selected == SettingsPage.CALLS,
        ) { onOpen(SettingsPage.CALLS) }
        SettingsRow(Icons.Filled.GraphicEq, "Sound & noise", "$noiseOn of 5 noise filters on", selected == SettingsPage.SOUND) {
            onOpen(SettingsPage.SOUND)
        }
        SettingsRow(
            Icons.Filled.BatteryChargingFull, "Battery",
            if (s.autoOfflineMinutes == 0) "Stays on until you exit" else "Goes offline after ${s.autoOfflineMinutes} min idle",
            selected == SettingsPage.BATTERY,
        ) { onOpen(SettingsPage.BATTERY) }
    }
    SettingsGroup {
        SettingsRow(
            Icons.Filled.Shield, "Privacy & data",
            if (s.saveCallHistory) "Recent calls kept on this phone" else "Recent calls aren't saved",
            selected == SettingsPage.PRIVACY,
        ) { onOpen(SettingsPage.PRIVACY) }
        SettingsRow(Icons.Filled.Info, "About", ui.versionText.substringBefore(" ·"), selected == SettingsPage.ABOUT) {
            onOpen(SettingsPage.ABOUT)
        }
    }
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    GlassSurface(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 6.dp), content = content)
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, summary: String, selected: Boolean, onClick: () -> Unit) {
    val highlight = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(highlight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One scrolling column of settings cards, below the top bar. */
@Composable
internal fun SettingsColumn(
    padding: PaddingValues,
    insets: WindowInsets,
    modifier: Modifier,
    start: Dp = 16.dp,
    end: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .padding(top = padding.calculateTopPadding())
            .windowInsetsPadding(insets)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = start, end = end, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
internal fun CardTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(8.dp))
}

@Composable
internal fun Label(text: String) {
    Spacer(Modifier.height(14.dp))
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
}

@Composable
internal fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun NameField(saved: String, deviceName: String, onSave: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(saved) }
    LaunchedEffect(saved) { text = saved }
    val focus = LocalFocusManager.current
    val changed = text.trim() != saved.trim()
    OutlinedTextField(
        value = text,
        onValueChange = { text = it.take(AppSettings.MAX_DISPLAY_NAME) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Your name") },
        placeholder = { Text(deviceName) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            onSave(text.trim())
            focus.clearFocus()
        }),
        trailingIcon = {
            if (changed) {
                TextButton(onClick = {
                    onSave(text.trim())
                    focus.clearFocus()
                }) { Text("Save") }
            }
        },
        supportingText = { Text("Leave empty to use “$deviceName”. Bluetooth shows the first 13 characters.") },
    )
}
