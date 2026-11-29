package com.codemew.bluecall.ui.adaptive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Window sizes in dp at Samsung's default display size (density 2.625):
 * - Galaxy Z Fold 8: cover 1248 × 1972 px (10:16) ≈ 475 × 751 dp; main 2448 × 1848 px (4:3) ≈ 933 × 704 dp.
 * - Galaxy Z Fold 8 Ultra: cover 1080 × 2520 px (21:9) ≈ 411 × 960 dp; main 2504 × 2256 px ≈ 954 × 859 dp.
 */
class PaneLayoutTest {
    private val fold8Cover = 475f to 751f
    private val fold8Main = 933f to 704f
    private val ultraCover = 411f to 960f
    private val ultraMain = 954f to 859f

    private fun home(size: Pair<Float, Float>, fold: Fold? = null) = PaneLayouts.home(size.first, size.second, fold)
    private fun call(size: Pair<Float, Float>, fold: Fold? = null) = PaneLayouts.call(size.first, size.second, fold)
    private fun settings(size: Pair<Float, Float>, fold: Fold? = null) = PaneLayouts.settings(size.first, size.second, fold)
    private fun Pair<Float, Float>.rotated() = second to first

    /** The fold of a fully opened main screen: reported, but not separating. */
    private fun flatFold(size: Pair<Float, Float>) = Fold(vertical = true, separates = false, start = size.first / 2, end = size.first / 2)

    /** Half open like a book: a vertical fold down the middle. */
    private fun bookFold(size: Pair<Float, Float>) = Fold(vertical = true, separates = true, start = size.first / 2, end = size.first / 2)

    /** Half open on a table (Flex Mode): a horizontal fold across the middle. */
    private fun tableFold(size: Pair<Float, Float>) = Fold(vertical = false, separates = true, start = size.second / 2, end = size.second / 2)

    @Test
    fun coverScreensUseOneColumn() {
        for (cover in listOf(fold8Cover, ultraCover)) {
            assertEquals(Split.NONE, home(cover).split)
            assertEquals(Split.NONE, call(cover).split)
            assertEquals(Split.NONE, settings(cover).split)
        }
    }

    @Test
    fun coverScreensInLandscapePutTheCallSideBySide() {
        // The 21:9 Ultra cover turned sideways is only 411 dp tall.
        for (cover in listOf(fold8Cover.rotated(), ultraCover.rotated())) {
            val c = call(cover)
            assertEquals(Split.SIDE_BY_SIDE, c.split)
            assertTrue(c.compactHeight)
            assertTrue(home(cover).compactHeight)
        }
        // Wide enough sideways for Home's two panes on the Ultra, not on the Fold 8.
        assertEquals(Split.SIDE_BY_SIDE, home(ultraCover.rotated()).split)
        assertEquals(Split.NONE, home(fold8Cover.rotated()).split)
    }

    @Test
    fun mainScreensSplitHomeAndSettingsIntoTwoPanes() {
        for (main in listOf(fold8Main, ultraMain, ultraMain.rotated())) {
            val h = home(main, flatFold(main))
            assertEquals("home on $main", Split.SIDE_BY_SIDE, h.split)
            assertTrue(h.first in 320f..440f)
            assertFalse("a flat fold isn't a split", h.atFold)
            assertEquals("settings on $main", Split.SIDE_BY_SIDE, settings(main, flatFold(main)).split)
        }
    }

    @Test
    fun fold8MainScreenInPortraitIsOneCentredColumn() {
        val portrait = fold8Main.rotated() // 704 × 933
        val h = home(portrait)
        assertEquals(Split.NONE, h.split)
        assertEquals(PaneLayouts.READABLE_WIDTH, h.maxContentWidth)
        assertEquals(Split.NONE, call(portrait).split)
    }

    @Test
    fun callIsSideBySideOnLandscapeMainScreens() {
        assertEquals(Split.SIDE_BY_SIDE, call(fold8Main).split)
        assertEquals(Split.SIDE_BY_SIDE, call(ultraMain).split)
        // Ultra's main screen held the other way is taller than wide: one column.
        assertEquals(Split.NONE, call(ultraMain.rotated()).split)
    }

    @Test
    fun bookPostureSplitsExactlyAtTheFold() {
        for (main in listOf(fold8Main, ultraMain)) {
            val fold = bookFold(main)
            for (layout in listOf(home(main, fold), call(main, fold), settings(main, fold))) {
                assertEquals(Split.SIDE_BY_SIDE, layout.split)
                assertEquals(main.first / 2, layout.first)
                assertTrue(layout.atFold)
            }
        }
    }

    @Test
    fun flexModeOnATablePutsTheCallAboveAndControlsBelow() {
        for (main in listOf(fold8Main.rotated(), ultraMain, ultraMain.rotated())) {
            val fold = tableFold(main)
            val c = call(main, fold)
            assertEquals(Split.TOP_BOTTOM, c.split)
            assertEquals(main.second / 2, c.first)
            assertTrue(c.atFold)
            assertEquals(Split.TOP_BOTTOM, home(main, fold).split)
            // Settings is a long list: one column, even in Flex Mode.
            assertEquals(Split.NONE, settings(main, fold).split)
        }
    }

    @Test
    fun aHingeWithAGapLeavesTheGapEmpty() {
        val fold = Fold(vertical = true, separates = true, start = 460f, end = 490f)
        val layout = call(950f to 700f, fold)
        assertEquals(460f, layout.first)
        assertEquals(30f, layout.gap)
    }

    @Test
    fun splitScreenHalvesAreSinglePane() {
        // Main screen split in two: each app gets about half.
        for (half in listOf(466f to 704f, 352f to 933f, 477f to 859f)) {
            assertEquals(Split.NONE, home(half).split)
            assertEquals(Split.NONE, settings(half).split)
            assertEquals(Split.NONE, call(half).split)
        }
    }

    @Test
    fun popUpViewWindowsStayUsable() {
        val small = 320f to 420f
        assertEquals(Split.NONE, call(small).split)
        assertTrue(call(small).compactHeight)
        assertEquals(Split.NONE, home(small).split)
        assertTrue(home(small).compactHeight)
        // A wide, short pop-up puts the call side by side.
        assertEquals(Split.SIDE_BY_SIDE, call(640f to 400f).split)
    }

    @Test
    fun aFoldTooCloseToAnEdgeIsIgnored() {
        // A pop-up window that only just overlaps the fold.
        val fold = Fold(vertical = true, separates = true, start = 60f, end = 60f)
        assertFalse(call(500f to 700f, fold).atFold)
        assertFalse(home(500f to 700f, fold).atFold)
    }

    @Test
    fun regularPhonesAreUnchanged() {
        val phone = 411f to 891f
        assertEquals(Split.NONE, home(phone).split)
        assertEquals(Split.NONE, call(phone).split)
        assertFalse(call(phone).compactHeight)
        assertEquals(Split.NONE, settings(phone).split)
    }
}
