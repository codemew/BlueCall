package com.codemew.bluecall.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.data.GlassStyle
import com.codemew.bluecall.data.ThemeSettings
import com.codemew.bluecall.data.ThemeStyle

val CallGreen = Color(0xFF22C55E)
val HangUpRed = Color(0xFFEF4444)

/**
 * Everything the glass, surface and background components need to know about
 * the current look: the style, its colours, and the motion setting.
 *
 * @param card the fill of cards and buttons in styles that aren't glass.
 * @param edge the outline of cards in styles that have one (Paper, Mono, Neon, AMOLED).
 * @param accent the glow of Neon and the accent of the backgrounds.
 */
@Immutable
data class BlueCallLook(
    val dark: Boolean,
    val liquid: List<Color>,
    val glass: GlassStyle,
    /** The user's "Animated backgrounds" setting (Battery Saver is checked separately). */
    val motion: Boolean,
    val spec: StyleSpec = Styles.spec(ThemeStyle.LIQUID_GLASS),
    val card: Color = Color.Unspecified,
    val edge: Color = Color.Unspecified,
    val accent: Color = Color.Unspecified,
)

val LocalBlueCallLook = staticCompositionLocalOf {
    BlueCallLook(dark = false, liquid = Palettes.presets.first().liquid, glass = GlassStyle.FROSTED, motion = true)
}

/**
 * BlueCall's theme: the chosen style and palette (or the phone's own colours),
 * light or dark mode, and glass strength. Switching style or palette morphs
 * every colour smoothly.
 *
 * @param forceDark always dark, used by the call screen for white text over vivid colours.
 */
@Composable
fun BlueCallTheme(
    theme: ThemeSettings = ThemeSettings(),
    forceDark: Boolean = false,
    content: @Composable () -> Unit,
) {
    val spec = Styles.spec(theme.style)
    val dark = Styles.isDark(spec, theme.mode, isSystemInDarkTheme(), forceDark)
    val context = LocalContext.current
    val id = Palettes.resolveId(theme.palette)
    val (scheme, liquid) = remember(id, theme.customHue, dark, spec, context) {
        val (base, liquid) = when (id) {
            Palettes.DYNAMIC -> {
                val s = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                s to Palettes.liquidFrom(listOf(s.primary, s.tertiary, s.secondary, s.primaryContainer))
            }

            Palettes.CUSTOM -> {
                val p = Palettes.custom(theme.customHue)
                SchemeGenerator.scheme(p.seed, dark) to p.liquid
            }

            else -> {
                val p = Palettes.preset(id) ?: Palettes.presets.first()
                SchemeGenerator.scheme(p.seed, dark) to p.liquid
            }
        }
        Styles.adjust(base, spec, dark) to liquid
    }
    val animatedLiquid = liquid.map { animateColorAsState(it, morph, label = "liquid").value }
    val colors = scheme.animated()
    val look = BlueCallLook(
        dark = dark,
        liquid = animatedLiquid,
        glass = theme.glass,
        motion = theme.animatedBackgrounds && spec.animates,
        spec = spec,
        card = animateColorAsState(cardColor(spec, colors, dark), morph, label = "card").value,
        edge = animateColorAsState(edgeColor(spec, colors, dark), morph, label = "edge").value,
        accent = colors.primary,
    )
    CompositionLocalProvider(LocalBlueCallLook provides look) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}

/** The fill of a neutral card in each style. */
internal fun cardColor(spec: StyleSpec, c: ColorScheme, dark: Boolean): Color = when (spec.surface) {
    SurfaceKind.GLASS -> Color.Unspecified
    SurfaceKind.ELEVATED -> if (dark) c.surfaceContainerHigh else c.surfaceContainerLowest
    SurfaceKind.FILLED -> c.primaryContainer
    SurfaceKind.PAPER -> c.surface
    SurfaceKind.OUTLINED -> if (dark) c.surfaceContainer else c.surfaceContainerLowest
    SurfaceKind.NEON -> c.surfaceContainerLow.copy(alpha = 0.72f)
    SurfaceKind.BLACK -> Color.Black
}

internal fun edgeColor(spec: StyleSpec, c: ColorScheme, dark: Boolean): Color = when (spec.surface) {
    SurfaceKind.PAPER -> c.outlineVariant
    SurfaceKind.OUTLINED -> if (dark) c.outline else c.outlineVariant
    SurfaceKind.NEON -> c.primary
    SurfaceKind.BLACK -> c.primary.copy(alpha = 0.55f)
    else -> Color.Unspecified
}

/** A card shape with the current style's corner radius. */
@Composable
fun cardShape(): RoundedCornerShape = RoundedCornerShape(LocalBlueCallLook.current.spec.cornerDp.dp)

private val morph: AnimationSpec<Color> = tween(durationMillis = 450)

/** Animates the colour roles BlueCall uses, so palette and mode changes cross-fade. */
@Composable
private fun ColorScheme.animated(): ColorScheme {
    @Composable
    fun a(c: Color) = animateColorAsState(c, morph, label = "scheme").value
    return copy(
        primary = a(primary),
        onPrimary = a(onPrimary),
        primaryContainer = a(primaryContainer),
        onPrimaryContainer = a(onPrimaryContainer),
        secondary = a(secondary),
        onSecondary = a(onSecondary),
        secondaryContainer = a(secondaryContainer),
        onSecondaryContainer = a(onSecondaryContainer),
        tertiary = a(tertiary),
        onTertiary = a(onTertiary),
        tertiaryContainer = a(tertiaryContainer),
        onTertiaryContainer = a(onTertiaryContainer),
        background = a(background),
        onBackground = a(onBackground),
        surface = a(surface),
        onSurface = a(onSurface),
        surfaceVariant = a(surfaceVariant),
        onSurfaceVariant = a(onSurfaceVariant),
        outline = a(outline),
        outlineVariant = a(outlineVariant),
        surfaceContainer = a(surfaceContainer),
        surfaceContainerHigh = a(surfaceContainerHigh),
        surfaceContainerHighest = a(surfaceContainerHighest),
        error = a(error),
        errorContainer = a(errorContainer),
        onErrorContainer = a(onErrorContainer),
    )
}
