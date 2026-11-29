package com.codemew.bluecall.ui.adaptive

/**
 * A fold or hinge crossing the window, in dp from the window's top-left corner.
 * [start] and [end] are along the axis the fold splits: x for a vertical fold,
 * y for a horizontal one.
 *
 * [separates] is true when the fold divides the window into two areas: the phone
 * is half open (Flex Mode, tabletop or book), or the hinge is a physical gap.
 * A Galaxy Fold opened flat reports its fold as not separating.
 */
data class Fold(
    val vertical: Boolean,
    val separates: Boolean,
    val start: Float,
    val end: Float,
)

enum class Split {
    /** One pane filling the window. */
    NONE,

    /** Two panes next to each other (wide windows, or book posture). */
    SIDE_BY_SIDE,

    /** Two panes above each other: Flex Mode / tabletop, with the fold across the middle. */
    TOP_BOTTOM,
}

/**
 * How a screen arranges itself in its window.
 *
 * @param first the extent of the first pane along the split axis, in dp (0 when not split).
 * @param gap space between the panes, in dp: the width of the hinge, or 0.
 * @param maxContentWidth single-pane content is centred and kept at most this wide.
 * @param compactHeight the window is short (landscape cover screen, small pop-up view):
 *   use smaller artwork and let content scroll.
 * @param atFold the split follows a physical fold, so nothing may straddle it.
 */
data class PaneLayout(
    val split: Split,
    val first: Float = 0f,
    val gap: Float = 0f,
    val maxContentWidth: Float = Float.POSITIVE_INFINITY,
    val compactHeight: Boolean = false,
    val atFold: Boolean = false,
)

/**
 * Pure layout rules for every window BlueCall can be shown in: phone screens,
 * Galaxy Z Fold cover and main screens (Fold 8 with its 4:3 main screen, and
 * Fold 8 Ultra with its 21:9 cover and near-square main screen), split screen,
 * pop-up view, and the half-folded postures.
 *
 * Sizes are window sizes in dp. Breakpoints follow Android's window size classes:
 * medium from 600 dp wide, expanded from 840 dp, compact height below 480 dp.
 */
object PaneLayouts {
    const val MEDIUM_WIDTH = 600f
    const val EXPANDED_WIDTH = 840f
    const val COMPACT_HEIGHT = 480f

    /** Single-pane content wider than this gets hard to read; it's centred instead. */
    const val READABLE_WIDTH = 640f

    /** Smallest pane worth splitting into. */
    private const val MIN_PANE = 280f

    /** Home: status on one side, nearby phones on the other. */
    fun home(width: Float, height: Float, fold: Fold?): PaneLayout {
        foldSplit(width, height, fold)?.let { return it }
        if (width >= EXPANDED_WIDTH) {
            return PaneLayout(
                Split.SIDE_BY_SIDE,
                first = (width * 0.42f).coerceIn(320f, 440f),
                compactHeight = height < COMPACT_HEIGHT,
            )
        }
        return PaneLayout(Split.NONE, maxContentWidth = READABLE_WIDTH, compactHeight = height < COMPACT_HEIGHT)
    }

    /**
     * Call screen: who you're talking to on one side, the controls on the other.
     * Half-folded flat on a table, the person is shown above the fold and the
     * controls below it (Flex Mode).
     */
    fun call(width: Float, height: Float, fold: Fold?): PaneLayout {
        foldSplit(width, height, fold)?.let { return it }
        val landscape = width >= height * 1.05f
        if ((width >= MEDIUM_WIDTH && landscape) || (height < COMPACT_HEIGHT && width >= 2 * MIN_PANE)) {
            return PaneLayout(Split.SIDE_BY_SIDE, first = width / 2f, compactHeight = height < COMPACT_HEIGHT)
        }
        return PaneLayout(Split.NONE, maxContentWidth = READABLE_WIDTH, compactHeight = height < 600f)
    }

    /** Settings: two columns of cards on wide windows; one centred column otherwise. */
    fun settings(width: Float, height: Float, fold: Fold?): PaneLayout {
        val atFold = foldSplit(width, height, fold)
        if (atFold != null && atFold.split == Split.SIDE_BY_SIDE) return atFold
        // Half-folded on a table, a long scrolling list reads best as one column.
        if (width >= EXPANDED_WIDTH && atFold == null) {
            return PaneLayout(Split.SIDE_BY_SIDE, first = (width - 16f) / 2f, gap = 16f)
        }
        return PaneLayout(Split.NONE, maxContentWidth = READABLE_WIDTH, compactHeight = height < COMPACT_HEIGHT)
    }

    /** Splits at a separating fold, if the window is big enough on both sides of it. */
    private fun foldSplit(width: Float, height: Float, fold: Fold?): PaneLayout? {
        if (fold == null || !fold.separates) return null
        val extent = if (fold.vertical) width else height
        val first = fold.start.coerceAtLeast(0f)
        val gap = (fold.end - fold.start).coerceAtLeast(0f)
        val second = extent - first - gap
        if (first < MIN_PANE || second < MIN_PANE) return null
        return PaneLayout(
            split = if (fold.vertical) Split.SIDE_BY_SIDE else Split.TOP_BOTTOM,
            first = first,
            gap = gap,
            compactHeight = !fold.vertical || height < COMPACT_HEIGHT,
            atFold = true,
        )
    }
}
