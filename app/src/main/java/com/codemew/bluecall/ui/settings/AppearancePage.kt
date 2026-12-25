package com.codemew.bluecall.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.data.AppSettings
import com.codemew.bluecall.data.GlassStyle
import com.codemew.bluecall.data.ThemeMode
import com.codemew.bluecall.data.ThemeSettings
import com.codemew.bluecall.ui.Avatar
import com.codemew.bluecall.ui.StatusDot
import com.codemew.bluecall.ui.ToggleRow
import com.codemew.bluecall.ui.glass.GlassBackdrop
import com.codemew.bluecall.ui.glass.GlassButton
import com.codemew.bluecall.ui.glass.GlassCard
import com.codemew.bluecall.ui.glass.GlassIconButton
import com.codemew.bluecall.ui.glass.GlassSegmentedRow
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.theme.BlueCallTheme
import com.codemew.bluecall.ui.theme.CallGreen
import com.codemew.bluecall.ui.theme.LocalBlueCallLook
import com.codemew.bluecall.ui.theme.PaletteGroup
import com.codemew.bluecall.ui.theme.Palettes
import com.codemew.bluecall.ui.theme.StyleSpec
import com.codemew.bluecall.ui.theme.Styles
import kotlinx.coroutines.delay

/**
 * The theme gallery: a live preview, the eight styles as small live tiles, the
 * palettes grouped by mood, light/dark, effects and "Surprise me". Everything
 * applies instantly and cross-fades.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppearancePage(settings: AppSettings, actions: SettingsActions) {
    val theme = settings.theme
    val spec = Styles.spec(theme.style)
    val selectedPalette = Palettes.resolveId(theme.palette)
    val context = LocalContext.current
    val dark = LocalBlueCallLook.current.dark
    val dynamicColors = remember(dark) {
        val s = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        Palettes.liquidFrom(listOf(s.primary, s.tertiary, s.secondary, s.primaryContainer))
    }
    // The hue slider updates instantly on screen and is saved once the finger pauses.
    var hue by remember { mutableFloatStateOf(theme.customHue) }
    val saveHue by rememberUpdatedState(actions.onCustomHue)
    LaunchedEffect(hue) {
        if (hue != theme.customHue) {
            delay(150)
            saveHue(hue)
        }
    }
    var group by rememberSaveable { mutableStateOf<String?>(null) }

    LivePreview(Modifier.fillMaxWidth().height(190.dp))

    GlassButton(
        onClick = {
            val style = Styles.all.filter { it.style != theme.style }.random().style
            val palette = Palettes.presets.filter { it.id != selectedPalette }.random().id
            actions.onLook(style, palette)
        },
        modifier = Modifier.fillMaxWidth(),
        tint = MaterialTheme.colorScheme.primary,
    ) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Surprise me")
    }

    GlassCard {
        CardTitle("Style")
        Hint("${spec.name}: ${spec.tagline}.")
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 2.dp)) {
            items(Styles.all, key = { it.style.name }) { s ->
                StyleTile(s, theme, selected = s.style == theme.style, onClick = { actions.onStyle(s.style) })
            }
        }
    }

    GlassCard {
        CardTitle("Colours")
        Hint("${Palettes.presets.size + 2} palettes. Each works with every style.")
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("All", group == null) { group = null }
            PaletteGroup.entries.forEach { g -> Chip(g.label, group == g.name) { group = g.name } }
        }
        Spacer(Modifier.height(14.dp))
        val ids = when (val g = PaletteGroup.entries.firstOrNull { it.name == group }) {
            null -> Palettes.choiceIds
            else -> Palettes.inGroup(g).map { it.id }
        }
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ids.forEach { id ->
                val colors = when (id) {
                    Palettes.DYNAMIC -> dynamicColors
                    Palettes.CUSTOM -> remember(hue) { Palettes.custom(hue).liquid }
                    else -> Palettes.preset(id)?.liquid ?: dynamicColors
                }
                PaletteSwatch(Palettes.displayName(id), colors, id == selectedPalette) { actions.onPalette(id) }
            }
        }
        AnimatedVisibility(
            visible = selectedPalette == Palettes.CUSTOM,
            enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut(),
        ) {
            Column {
                Label("Custom colour")
                HueSlider(hue, onHue = { hue = it })
            }
        }
    }

    GlassCard {
        CardTitle("Light & dark")
        val modes = ThemeMode.entries
        Box(Modifier.graphicsLayer { alpha = if (spec.forcesDark) 0.5f else 1f }) {
            GlassSegmentedRow(
                options = listOf("System", "Light", "Dark"),
                selected = if (spec.forcesDark) modes.indexOf(ThemeMode.DARK) else modes.indexOf(theme.mode),
                onSelect = { if (!spec.forcesDark) actions.onThemeMode(modes[it]) },
            )
        }
        if (spec.forcesDark) {
            Spacer(Modifier.height(8.dp))
            Hint("${spec.name} is always dark.")
        }
    }

    if (spec.isGlass || spec.animates) {
        GlassCard {
            CardTitle("Effects")
            if (spec.isGlass) {
                Label("Glass")
                val styles = GlassStyle.entries
                GlassSegmentedRow(
                    options = listOf("Clear", "Frosted", "Solid"),
                    selected = styles.indexOf(theme.glass),
                    onSelect = { actions.onGlassStyle(styles[it]) },
                )
            }
            if (spec.animates) {
                ToggleRow(
                    title = "Animated background",
                    subtitle = "The background moves gently while BlueCall is on screen. Pauses automatically in Battery Saver.",
                    checked = theme.animatedBackgrounds,
                    enabled = true,
                    onChange = actions.onAnimatedBackgrounds,
                )
            }
        }
    }
}

/** A miniature Home in the current look. */
@Composable
private fun LivePreview(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(28.dp)).border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(28.dp))) {
        GlassBackdrop(speed = 1f, resolutionScale = 0.4f, motion = false) {
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSurface(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusDot(CallGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Online", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.weight(1f))
                        Text("Preview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                GlassSurface(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar("Alex", 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Alex's Galaxy", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Nearby · Wi-Fi and Bluetooth",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        GlassIconButton(onClick = {}, icon = Icons.Filled.Bluetooth, contentDescription = null, size = 38.dp, haptic = null)
                        Spacer(Modifier.width(8.dp))
                        GlassIconButton(onClick = {}, icon = Icons.Filled.Wifi, contentDescription = null, size = 38.dp, tint = CallGreen, haptic = null)
                    }
                }
            }
        }
    }
}

/** One style, drawn small in the current palette. */
@Composable
internal fun StyleTile(spec: StyleSpec, theme: ThemeSettings, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.04f else 1f, spring(dampingRatio = 0.6f), label = "tile")
    val ring = MaterialTheme.colorScheme.primary
    Column(
        Modifier
            .width(104.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(104.dp, 136.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(22.dp))
                .border(if (selected) 3.dp else 1.dp, if (selected) ring else Color.White.copy(alpha = 0.3f), RoundedCornerShape(22.dp)),
        ) {
            BlueCallTheme(theme.copy(style = spec.style)) {
                GlassBackdrop(speed = 1f, resolutionScale = 0.3f, motion = false) {
                    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        GlassSurface(Modifier.fillMaxWidth().height(22.dp)) {}
                        GlassSurface(Modifier.fillMaxWidth().height(40.dp)) {
                            Row(Modifier.fillMaxSize().padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)))
                                Spacer(Modifier.weight(1f))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(CallGreen))
                            }
                        }
                        GlassSurface(Modifier.fillMaxWidth().height(22.dp)) {}
                    }
                }
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = selected,
                enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            ) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(ring), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            spec.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    GlassButton(
        onClick = onClick,
        tint = if (selected) MaterialTheme.colorScheme.primary else Color.Unspecified,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        haptic = null,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 0.dp))
    }
}

@Composable
internal fun PaletteSwatch(name: String, colors: List<Color>, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        if (selected) 1.08f else 1f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "swatch",
    )
    val ring = MaterialTheme.colorScheme.onSurface
    Column(
        Modifier
            .width(64.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(Brush.sweepGradient(colors + colors.first()))
                    .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.40f), Color.Transparent)))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) ring else Color.White.copy(alpha = 0.5f),
                        shape = CircleShape,
                    ),
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = selected,
                enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(name, style = MaterialTheme.typography.labelSmall, maxLines = 1, textAlign = TextAlign.Center)
    }
}

/** A rainbow track with a glass thumb; tap or drag to pick any hue. */
@Composable
private fun HueSlider(hue: Float, onHue: (Float) -> Unit) {
    val rainbow = remember { Brush.horizontalGradient((0..6).map { Color.hsv((it * 60f) % 360f, 0.85f, 0.95f) }) }
    BoxWithConstraints(Modifier.fillMaxWidth().height(44.dp)) {
        val thumb = 34.dp
        val trackWidth = maxWidth
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        fun hueAt(x: Float) = (x / widthPx * 360f).coerceIn(0f, 360f)
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(widthPx) { detectTapGestures { onHue(hueAt(it.x)) } }
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onHue(hueAt(change.position.x))
                    }
                },
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(rainbow)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
            )
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (trackWidth - thumb) * (hue / 360f))
                    .size(thumb)
                    .clip(CircleShape)
                    .background(Color.hsv(hue.coerceIn(0f, 359.9f), 0.85f, 0.95f))
                    .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)))
                    .border(3.dp, Color.White, CircleShape),
            )
        }
    }
}
