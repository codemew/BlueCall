package com.codemew.bluecall.ui.adaptive

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo

/** The fold crossing this window, if any. Provided by each activity with [rememberFold]. */
val LocalFold = staticCompositionLocalOf<Fold?> { null }

/**
 * Follows the window's fold (Galaxy Z Fold hinge) through Jetpack WindowManager:
 * whether the phone is half open, and where the fold is. Updates arrive only
 * when the posture or window changes, and only while the activity is started.
 */
@Composable
fun rememberFold(): Fold? {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return null
    val layoutInfo = remember(activity) { WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity) }
    val info: WindowLayoutInfo? by layoutInfo.collectAsStateWithLifecycle(initialValue = null)
    val feature = info?.displayFeatures?.filterIsInstance<FoldingFeature>()?.firstOrNull() ?: return null
    val density = LocalDensity.current.density
    val vertical = feature.orientation == FoldingFeature.Orientation.VERTICAL
    val bounds = feature.bounds
    return Fold(
        vertical = vertical,
        separates = feature.isSeparating || feature.state == FoldingFeature.State.HALF_OPENED,
        start = (if (vertical) bounds.left else bounds.top) / density,
        end = (if (vertical) bounds.right else bounds.bottom) / density,
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Lays out two panes as [layout] says: side by side, or one above the other.
 * Each pane gets the system-bar and cutout insets for its own edges, so a pane
 * next to the fold isn't padded for a status bar that isn't there.
 *
 * Must fill the window: a fold's position is given in window coordinates.
 */
@Composable
fun TwoPanes(
    layout: PaneLayout,
    modifier: Modifier = Modifier,
    first: @Composable BoxScope.(insets: WindowInsets) -> Unit,
    second: @Composable BoxScope.(insets: WindowInsets) -> Unit,
) {
    val safe = WindowInsets.safeDrawing
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(modifier.fillMaxSize()) {
        when (layout.split) {
            Split.TOP_BOTTOM -> Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().height(layout.first.dp)) {
                    first(safe.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                }
                if (layout.gap > 0f) Spacer(Modifier.height(layout.gap.dp))
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    second(safe.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                }
            }

            else -> {
                // A fold's position is measured from the left; in right-to-left
                // layouts the first pane is on the right, so measure it from there.
                val firstWidth = if (rtl && layout.atFold) {
                    (maxWidth.value - layout.first - layout.gap).coerceAtLeast(0f)
                } else {
                    layout.first
                }
                Row(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxHeight().width(firstWidth.dp)) {
                        first(safe.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                    }
                    if (layout.gap > 0f) Spacer(Modifier.width(layout.gap.dp))
                    Box(Modifier.fillMaxHeight().weight(1f)) {
                        second(safe.only(WindowInsetsSides.Vertical + WindowInsetsSides.End))
                    }
                }
            }
        }
    }
}
