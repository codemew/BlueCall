package com.codemew.bluecall.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PalettesTest {

    @Test
    fun idsAreUniqueAndIncludeDynamicAndCustom() {
        val ids = Palettes.choiceIds
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(Palettes.DYNAMIC, ids.first())
        assertEquals(Palettes.CUSTOM, ids.last())
        assertTrue("many colour choices", ids.size >= 14)
        assertTrue("at least 40 named palettes", Palettes.presets.size >= 40)
    }

    @Test
    fun theOriginalPalettesStillResolve() {
        val original = listOf(
            "ocean", "aurora", "sunset", "lavender", "rose", "forest",
            "mint", "citrus", "ember", "coral", "midnight", "graphite",
        )
        original.forEach { assertEquals(it, Palettes.resolveId(it)) }
    }

    @Test
    fun everyGroupHasPalettesAndNamesAreUnique() {
        PaletteGroup.entries.forEach { assertTrue(it.label, Palettes.inGroup(it).size >= 4) }
        assertEquals(Palettes.presets.size, Palettes.presets.map { it.name }.toSet().size)
        Palettes.featured.forEach { assertEquals(it, Palettes.resolveId(it)) }
    }

    @Test
    fun everyPaletteHasFourLiquidColours() {
        Palettes.presets.forEach { assertEquals(it.id, 4, it.liquid.size) }
        assertEquals(4, Palettes.custom(123f).liquid.size)
    }

    @Test
    fun unknownIdFallsBackToPhoneColours() {
        assertEquals(Palettes.DYNAMIC, Palettes.resolveId("no-such-theme"))
        assertEquals("ocean", Palettes.resolveId("ocean"))
        assertEquals(Palettes.CUSTOM, Palettes.resolveId(Palettes.CUSTOM))
    }

    @Test
    fun customHueChangesTheColours() {
        assertTrue(Palettes.custom(10f).seed != Palettes.custom(200f).seed)
    }
}
