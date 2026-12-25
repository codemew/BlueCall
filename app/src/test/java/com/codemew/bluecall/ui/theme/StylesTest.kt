package com.codemew.bluecall.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.codemew.bluecall.data.ThemeMode
import com.codemew.bluecall.data.ThemeStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class StylesTest {

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    @Test
    fun everyStyleIsDefinedOnce() {
        assertEquals(ThemeStyle.entries.toSet(), Styles.all.map { it.style }.toSet())
        assertEquals(ThemeStyle.entries.size, Styles.all.size)
        ThemeStyle.entries.forEach { assertEquals(it, Styles.spec(it).style) }
        assertEquals(Styles.all.size, Styles.all.map { it.name }.toSet().size)
    }

    @Test
    fun onlyNeonAndAmoledForceDark() {
        val forced = Styles.all.filter { it.forcesDark }.map { it.style }.toSet()
        assertEquals(setOf(ThemeStyle.NEON, ThemeStyle.AMOLED), forced)
        for (spec in Styles.all) {
            val light = Styles.isDark(spec, ThemeMode.LIGHT, systemDark = false)
            assertEquals(spec.name, spec.forcesDark, light)
            assertTrue(Styles.isDark(spec, ThemeMode.LIGHT, systemDark = false, forceDark = true))
            assertTrue(Styles.isDark(spec, ThemeMode.SYSTEM, systemDark = true))
        }
    }

    @Test
    fun onlyTheGlassStylesAnimate() {
        val animated = Styles.all.filter { it.animates }.map { it.style }.toSet()
        assertEquals(setOf(ThemeStyle.LIQUID_GLASS, ThemeStyle.AURORA), animated)
        assertEquals(animated, Styles.all.filter { it.isGlass }.map { it.style }.toSet())
        assertFalse(Styles.spec(ThemeStyle.AMOLED).animates)
    }

    @Test
    fun amoledIsTrueBlack() {
        val scheme = Styles.adjust(SchemeGenerator.scheme(Color(0xFF1E88E5), dark = true), Styles.spec(ThemeStyle.AMOLED), dark = true)
        assertEquals(Color.Black, scheme.background)
        assertEquals(Color.Black, scheme.surface)
    }

    @Test
    fun monoKeepsOnlyThePrimaryColour() {
        val spec = Styles.spec(ThemeStyle.MONO)
        val scheme = Styles.adjust(SchemeGenerator.scheme(Color(0xFFE91E63), dark = false), spec, dark = false)
        for (c in listOf(scheme.secondary, scheme.tertiary, scheme.surface, scheme.background, scheme.surfaceVariant)) {
            assertTrue("grey", SchemeGenerator.toOklch(c.toArgb()).c < 0.01)
        }
        assertTrue("accent kept", SchemeGenerator.toOklch(scheme.primary.toArgb()).c > 0.08)
    }

    @Test
    fun everyStyleAndPaletteStaysReadable() {
        val seeds = Palettes.presets.map { it.name to it.seed } + ("custom" to Palettes.custom(300f).seed)
        for (spec in Styles.all) {
            for ((name, seed) in seeds) {
                for (dark in listOf(false, true)) {
                    if (spec.forcesDark && !dark) continue
                    val s = Styles.adjust(SchemeGenerator.scheme(seed, dark), spec, dark)
                    val label = "${spec.name} / $name / ${if (dark) "dark" else "light"}"
                    assertTrue("$label text on background", contrast(s.onSurface, s.background) >= 7.0)
                    assertTrue("$label text on surface", contrast(s.onSurface, s.surface) >= 7.0)
                    assertTrue("$label secondary text", contrast(s.onSurfaceVariant, s.surface) >= 4.5)
                    assertTrue("$label primary", contrast(s.onPrimary, s.primary) >= 4.5)
                    assertTrue("$label primary container", contrast(s.onPrimaryContainer, s.primaryContainer) >= 4.5)
                    val card = cardColor(spec, s, dark)
                    if (card != Color.Unspecified) {
                        val solid = card.compositeOver(s.background)
                        assertTrue("$label text on cards", contrast(s.onSurface, solid) >= 4.5)
                        assertTrue("$label secondary text on cards", contrast(s.onSurfaceVariant, solid) >= 3.0)
                    }
                }
            }
        }
    }
}
