package com.codemew.bluecall

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.ui.graphics.Color

/** One launcher icon to choose from. [colors] are its background, for the preview in Settings. */
data class AppIcon(val id: String, val name: String, val alias: String, val colors: List<Color>, val glyph: Color = Color.White)

/**
 * The launcher icons. Each is an `<activity-alias>` of [MainActivity] in the
 * manifest; exactly one is enabled. All of them have a monochrome layer, so
 * Android's themed icons work with every one.
 */
object AppIcons {
    val all: List<AppIcon> = listOf(
        AppIcon("classic", "Classic", ".LauncherClassic", listOf(Color(0xFF1565C0), Color(0xFF1565C0))),
        AppIcon("midnight", "Midnight", ".LauncherMidnight", listOf(Color(0xFF0B1026), Color(0xFF1E1B6E), Color(0xFF3A0CA3))),
        AppIcon("sunset", "Sunset", ".LauncherSunset", listOf(Color(0xFFFF8A3D), Color(0xFFE8175D), Color(0xFF5B2A86))),
        AppIcon("mint", "Mint", ".LauncherMint", listOf(Color(0xFF00897B), Color(0xFF26A69A), Color(0xFF26C6DA))),
        AppIcon("mono", "Mono", ".LauncherMono", listOf(Color(0xFF2B2B2E), Color(0xFF0E0E10))),
        AppIcon("neon", "Neon", ".LauncherNeon", listOf(Color(0xFF0A0A16), Color(0xFF1A0B2E)), glyph = Color(0xFF2CF5FF)),
    )

    fun byId(id: String): AppIcon = all.firstOrNull { it.id == id } ?: all.first()

    /**
     * Shows [id]'s icon in the launcher and hides the others. The new one is
     * enabled first, so BlueCall is never without a launcher entry. Launchers can
     * take a few seconds to catch up, and some move or remove a home-screen shortcut.
     */
    fun apply(context: Context, id: String) {
        val chosen = byId(id)
        val pm = context.packageManager
        fun set(icon: AppIcon, enabled: Boolean) {
            val state = if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            val component = ComponentName(context.packageName, context.packageName + icon.alias)
            runCatching { pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP) }
                .onFailure { Log.w("AppIcons", "couldn't switch ${icon.id}", it) }
        }
        set(chosen, true)
        all.filter { it != chosen }.forEach { set(it, false) }
    }
}
