package com.codemew.bluecall.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.codemew.bluecall.data.ThemeMode
import com.codemew.bluecall.data.ThemeStyle

/** What sits behind everything. */
enum class BackgroundKind {
    /** Flowing liquid colours (AGSL shader). */
    LIQUID,

    /** Soft blobs of the palette's colours drifting slowly. */
    AURORA,

    /** A calm background with a faint tonal gradient. */
    TONAL,

    /** Large bold colour shapes. */
    SHAPES,

    /** Warm paper with a fine grain. */
    PAPER,

    /** A greyscale gradient. */
    MONO,

    /** Near-black with dim coloured haze and a faint grid. */
    NEON,

    /** Pure black. */
    BLACK,
}

/** What cards and buttons are made of. */
enum class SurfaceKind {
    /** Frosted glass that blurs the background. */
    GLASS,

    /** Flat cards with a soft shadow. */
    ELEVATED,

    /** Solid colour containers. */
    FILLED,

    /** Paper cards: soft shadow and a hairline edge. */
    PAPER,

    /** Grey cards with a crisp outline. */
    OUTLINED,

    /** Dark cards with a glowing coloured outline. */
    NEON,

    /** Black cards with a thin accent outline. */
    BLACK,
}

/**
 * Everything a style decides, apart from colour (which comes from the palette).
 *
 * @param cornerDp corner radius of cards.
 * @param forcesDark the style only exists in dark mode.
 * @param animates the background moves (only while visible, motion is allowed and
 *   Battery Saver is off).
 */
data class StyleSpec(
    val style: ThemeStyle,
    val name: String,
    val tagline: String,
    val background: BackgroundKind,
    val surface: SurfaceKind,
    val cornerDp: Float,
    val glows: Boolean = false,
    val forcesDark: Boolean = false,
    val animates: Boolean = false,
) {
    /** "Glass strength" (Clear / Frosted / Solid) applies. */
    val isGlass: Boolean get() = surface == SurfaceKind.GLASS
}

/**
 * The eight styles, and how each adjusts the palette's colour scheme. Pure, so
 * the forced modes and the contrast of every style × palette are unit-tested.
 */
object Styles {
    val all: List<StyleSpec> = listOf(
        StyleSpec(
            ThemeStyle.LIQUID_GLASS, "Liquid Glass", "Frosted glass over flowing liquid colours",
            BackgroundKind.LIQUID, SurfaceKind.GLASS, cornerDp = 26f, animates = true,
        ),
        StyleSpec(
            ThemeStyle.AURORA, "Aurora", "Glass over soft, drifting light",
            BackgroundKind.AURORA, SurfaceKind.GLASS, cornerDp = 28f, animates = true,
        ),
        StyleSpec(
            ThemeStyle.MINIMAL, "Minimal", "Calm, flat and clean",
            BackgroundKind.TONAL, SurfaceKind.ELEVATED, cornerDp = 20f,
        ),
        StyleSpec(
            ThemeStyle.BOLD, "Bold", "Big shapes and solid colour",
            BackgroundKind.SHAPES, SurfaceKind.FILLED, cornerDp = 32f,
        ),
        StyleSpec(
            ThemeStyle.PAPER, "Paper", "Warm paper with soft shadows",
            BackgroundKind.PAPER, SurfaceKind.PAPER, cornerDp = 14f,
        ),
        StyleSpec(
            ThemeStyle.MONO, "Mono", "Greyscale with a single accent",
            BackgroundKind.MONO, SurfaceKind.OUTLINED, cornerDp = 12f,
        ),
        StyleSpec(
            ThemeStyle.NEON, "Neon", "Glowing outlines in the dark",
            BackgroundKind.NEON, SurfaceKind.NEON, cornerDp = 18f, glows = true, forcesDark = true,
        ),
        StyleSpec(
            ThemeStyle.AMOLED, "AMOLED Black", "Pure black: easiest on an OLED battery",
            BackgroundKind.BLACK, SurfaceKind.BLACK, cornerDp = 18f, forcesDark = true,
        ),
    )

    fun spec(style: ThemeStyle): StyleSpec = all.first { it.style == style }

    /** Light or dark for this style: the user's mode, unless the style (or the caller) forces dark. */
    fun isDark(spec: StyleSpec, mode: ThemeMode, systemDark: Boolean, forceDark: Boolean = false): Boolean =
        forceDark || spec.forcesDark || when (mode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    /** The palette's scheme, adjusted to the style: paper tones, greyscale, true black and so on. */
    fun adjust(scheme: ColorScheme, spec: StyleSpec, dark: Boolean): ColorScheme = when (spec.style) {
        ThemeStyle.PAPER -> scheme.withNeutrals(SchemeGenerator.Palette(PAPER_HUE, PAPER_CHROMA), dark, paper = true)
        ThemeStyle.MONO -> scheme.withNeutrals(SchemeGenerator.Palette(0.0, 0.0), dark, paper = false).withGreyAccents(dark)
        ThemeStyle.AMOLED -> scheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0A),
            surfaceContainer = Color(0xFF101010),
            surfaceContainerHigh = Color(0xFF161616),
            surfaceContainerHighest = Color(0xFF1C1C1C),
            surfaceVariant = Color(0xFF1C1C1C),
        )

        ThemeStyle.NEON -> {
            val hue = SchemeGenerator.toOklch(scheme.primary.toArgb()).h
            val night = SchemeGenerator.Palette(hue, 0.03)
            scheme.copy(
                background = night[4],
                surface = night[4],
                surfaceDim = night[4],
                surfaceContainerLowest = night[2],
                surfaceContainerLow = night[6],
                surfaceContainer = night[9],
                surfaceContainerHigh = night[13],
                surfaceContainerHighest = night[17],
            )
        }

        else -> scheme
    }

    /** Replaces background and surface roles with tones of [neutral]. */
    private fun ColorScheme.withNeutrals(neutral: SchemeGenerator.Palette, dark: Boolean, paper: Boolean): ColorScheme =
        if (!dark) {
            copy(
                background = neutral[if (paper) 95 else 97],
                surface = neutral[98],
                surfaceBright = neutral[99],
                surfaceDim = neutral[88],
                surfaceContainerLowest = neutral[100],
                surfaceContainerLow = neutral[96],
                surfaceContainer = neutral[94],
                surfaceContainerHigh = neutral[92],
                surfaceContainerHighest = neutral[90],
                surfaceVariant = neutral[90],
                onSurfaceVariant = neutral[30],
                outline = neutral[50],
                outlineVariant = neutral[80],
                inverseSurface = neutral[20],
                inverseOnSurface = neutral[95],
            )
        } else {
            copy(
                background = neutral[if (paper) 9 else 6],
                surface = neutral[if (paper) 12 else 8],
                surfaceBright = neutral[24],
                surfaceDim = neutral[6],
                surfaceContainerLowest = neutral[4],
                surfaceContainerLow = neutral[11],
                surfaceContainer = neutral[14],
                surfaceContainerHigh = neutral[18],
                surfaceContainerHighest = neutral[23],
                surfaceVariant = neutral[30],
                onSurfaceVariant = neutral[80],
                outline = neutral[60],
                outlineVariant = neutral[30],
                inverseSurface = neutral[90],
                inverseOnSurface = neutral[20],
            )
        }

    /** Mono keeps only the primary colour; the other accents become grey. */
    private fun ColorScheme.withGreyAccents(dark: Boolean): ColorScheme {
        val grey = SchemeGenerator.Palette(0.0, 0.0)
        return if (!dark) {
            copy(
                secondary = grey[40], onSecondary = grey[100], secondaryContainer = grey[90], onSecondaryContainer = grey[10],
                tertiary = grey[30], onTertiary = grey[100], tertiaryContainer = grey[90], onTertiaryContainer = grey[10],
                onSurface = grey[10], onBackground = grey[10],
            )
        } else {
            copy(
                secondary = grey[80], onSecondary = grey[20], secondaryContainer = grey[30], onSecondaryContainer = grey[90],
                tertiary = grey[85], onTertiary = grey[20], tertiaryContainer = grey[30], onTertiaryContainer = grey[90],
                onSurface = grey[92], onBackground = grey[92],
            )
        }
    }

    private const val PAPER_HUE = 75.0
    private const val PAPER_CHROMA = 0.018
}
