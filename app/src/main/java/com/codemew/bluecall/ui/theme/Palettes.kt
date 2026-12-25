package com.codemew.bluecall.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/** Mood groups the palette picker filters by. */
enum class PaletteGroup(val label: String) {
    VIVID("Vivid"),
    PASTEL("Pastel"),
    NATURE("Nature"),
    NEON("Neon"),
    DEEP("Deep"),
    SEASONAL("Seasonal"),
}

/**
 * A colour theme: [seed] generates the app's Material colour scheme and
 * [liquid] are the four colours the backgrounds are painted with.
 */
data class LiquidPalette(
    val id: String,
    val name: String,
    val seed: Color,
    val liquid: List<Color>,
    val group: PaletteGroup = PaletteGroup.VIVID,
)

/**
 * Every colour palette. Each one works with every style (`ThemeStyle`). Ids are
 * stored in settings, so they never change; the first twelve are the original set.
 */
object Palettes {
    /** The phone's own colours (One UI / Material You, from the wallpaper). */
    const val DYNAMIC = "dynamic"

    /** Any hue the user picks. */
    const val CUSTOM = "custom"

    val presets: List<LiquidPalette> = listOf(
        // The original twelve.
        palette("ocean", "Ocean", PaletteGroup.VIVID, 0xFF1E88E5, 0xFF0A2463, 0xFF1E88E5, 0xFF00C2D1, 0xFF6C2BD9),
        palette("aurora", "Aurora", PaletteGroup.VIVID, 0xFF00BFA5, 0xFF00C9A7, 0xFF00B4D8, 0xFF7B2FF7, 0xFFF72585),
        palette("sunset", "Sunset", PaletteGroup.VIVID, 0xFFFF6D3A, 0xFFFF5E3A, 0xFFFFB627, 0xFFE8175D, 0xFF5B2A86),
        palette("lavender", "Lavender", PaletteGroup.PASTEL, 0xFF9575CD, 0xFF7F5AF0, 0xFFC3A6FF, 0xFFFF8FC7, 0xFF6EC1E4),
        palette("rose", "Rose", PaletteGroup.VIVID, 0xFFE91E63, 0xFFF72585, 0xFFFF8FAB, 0xFFB5179E, 0xFFFFB38A),
        palette("forest", "Forest", PaletteGroup.NATURE, 0xFF2E7D32, 0xFF1B4332, 0xFF40916C, 0xFF95D5B2, 0xFFD4A373),
        palette("mint", "Mint", PaletteGroup.PASTEL, 0xFF26A69A, 0xFF00BFA6, 0xFF64FFDA, 0xFF00B4D8, 0xFFB9FBC0),
        palette("citrus", "Citrus", PaletteGroup.VIVID, 0xFFF9A825, 0xFFFFD60A, 0xFFFF8800, 0xFF9EF01A, 0xFFFF5400),
        palette("ember", "Ember", PaletteGroup.DEEP, 0xFFD84315, 0xFF9D0208, 0xFFE85D04, 0xFFFFBA08, 0xFF370617),
        palette("coral", "Coral", PaletteGroup.VIVID, 0xFFFF7F50, 0xFFFF7F50, 0xFFFF4F79, 0xFFFFD1BA, 0xFF00B2CA),
        palette("midnight", "Midnight", PaletteGroup.DEEP, 0xFF3949AB, 0xFF03045E, 0xFF3A0CA3, 0xFF4361EE, 0xFF4CC9F0),
        palette("graphite", "Graphite", PaletteGroup.DEEP, 0xFF607D8B, 0xFF1F2933, 0xFF52606D, 0xFF9AA5B1, 0xFF3E4C59),

        // Vivid
        palette("lagoon", "Lagoon", PaletteGroup.VIVID, 0xFF0096C7, 0xFF023E8A, 0xFF0096C7, 0xFF48CAE4, 0xFF90E0EF),
        palette("flamingo", "Flamingo", PaletteGroup.VIVID, 0xFFFF4D8D, 0xFFFF4D8D, 0xFFFF8FA3, 0xFFFFC2D1, 0xFFC9184A),
        palette("tropical", "Tropical", PaletteGroup.VIVID, 0xFF00B894, 0xFF00B894, 0xFFFDCB6E, 0xFFE17055, 0xFF0984E3),
        palette("berry", "Berry", PaletteGroup.VIVID, 0xFFC71F66, 0xFF7B2CBF, 0xFFC71F66, 0xFFFF5D8F, 0xFF3C096C),
        palette("mango", "Mango", PaletteGroup.VIVID, 0xFFFF9F1C, 0xFFFF9F1C, 0xFFFFBF69, 0xFFFF6B35, 0xFF2EC4B6),

        // Pastel
        palette("cotton", "Cotton Candy", PaletteGroup.PASTEL, 0xFFF06AAE, 0xFFFFC8DD, 0xFFBDE0FE, 0xFFFFAFCC, 0xFFA2D2FF),
        palette("peach", "Peach", PaletteGroup.PASTEL, 0xFFF4845F, 0xFFFFCDB2, 0xFFFFB4A2, 0xFFE5989B, 0xFFFFE5D9),
        palette("lilac", "Lilac", PaletteGroup.PASTEL, 0xFFB197FC, 0xFFE0C3FC, 0xFFB197FC, 0xFF8EC5FC, 0xFFF3D9FA),
        palette("sky", "Sky", PaletteGroup.PASTEL, 0xFF4AA8E0, 0xFFA9DEF9, 0xFF7AC8F5, 0xFFD0F4FF, 0xFFE4C1F9),
        palette("butter", "Butter", PaletteGroup.PASTEL, 0xFFE0B23C, 0xFFFFF3B0, 0xFFFFE066, 0xFFF6BD60, 0xFFA8DADC),
        palette("blush", "Blush", PaletteGroup.PASTEL, 0xFFD97BA5, 0xFFF7D1CD, 0xFFE8A0BF, 0xFFD1B3C4, 0xFFFDE2E4),
        palette("seafoam", "Seafoam", PaletteGroup.PASTEL, 0xFF3FB896, 0xFFB8F2E6, 0xFF7ED7C1, 0xFFAED9E0, 0xFFFFE8D6),

        // Nature
        palette("moss", "Moss", PaletteGroup.NATURE, 0xFF6A994E, 0xFF386641, 0xFF6A994E, 0xFFA7C957, 0xFFF2E8CF),
        palette("desert", "Desert", PaletteGroup.NATURE, 0xFFBC6C25, 0xFFDDA15E, 0xFFBC6C25, 0xFFFEFAE0, 0xFF606C38),
        palette("canyon", "Canyon", PaletteGroup.NATURE, 0xFFB5523B, 0xFF9C3D2A, 0xFFD96C4A, 0xFFF2A65A, 0xFF5E2B1F),
        palette("glacier", "Glacier", PaletteGroup.NATURE, 0xFF3C8DB0, 0xFFCAF0F8, 0xFF90C2D8, 0xFF4F9DBA, 0xFFE0FBFC),
        palette("meadow", "Meadow", PaletteGroup.NATURE, 0xFF55A630, 0xFF80B918, 0xFFAACC00, 0xFFFFD166, 0xFF2B9348),
        palette("sakura", "Sakura", PaletteGroup.NATURE, 0xFFE5739A, 0xFFFFB7C5, 0xFFF4ACB7, 0xFF9D8189, 0xFFFFE5EC),
        palette("reef", "Reef", PaletteGroup.NATURE, 0xFF00A6A6, 0xFF00A6A6, 0xFFFF7F51, 0xFFF4D35E, 0xFF0B3954),

        // Neon
        palette("synthwave", "Synthwave", PaletteGroup.NEON, 0xFFFF2A6D, 0xFFFF2A6D, 0xFF05D9E8, 0xFF7700A6, 0xFF1A1A40),
        palette("cyberpunk", "Cyberpunk", PaletteGroup.NEON, 0xFFE6D800, 0xFFFCEE0A, 0xFF00F0FF, 0xFFFF003C, 0xFF120458),
        palette("electric", "Electric", PaletteGroup.NEON, 0xFF3A86FF, 0xFF3A86FF, 0xFF8338EC, 0xFFFF006E, 0xFF00F5D4),
        palette("acid", "Acid", PaletteGroup.NEON, 0xFF7CCF00, 0xFFB9FF00, 0xFF39FF14, 0xFF00FFC8, 0xFF1B4332),
        palette("laser", "Laser", PaletteGroup.NEON, 0xFFFF1F8E, 0xFFFF1F8E, 0xFFFF7700, 0xFFFFEE00, 0xFF8A00FF),
        palette("vaporwave", "Vaporwave", PaletteGroup.NEON, 0xFFB967FF, 0xFFFF71CE, 0xFF01CDFE, 0xFF05FFA1, 0xFFB967FF),

        // Deep
        palette("abyss", "Abyss", PaletteGroup.DEEP, 0xFF2A6F97, 0xFF0B132B, 0xFF1C2541, 0xFF3A506B, 0xFF5BC0BE),
        palette("nebula", "Nebula", PaletteGroup.DEEP, 0xFF7B2CBF, 0xFF240046, 0xFF5A189A, 0xFF9D4EDD, 0xFFE0AAFF),
        palette("wine", "Wine", PaletteGroup.DEEP, 0xFF8E1F45, 0xFF3C0919, 0xFF7A1F3D, 0xFFB23A48, 0xFFE59500),
        palette("obsidian", "Obsidian", PaletteGroup.DEEP, 0xFF4A4E69, 0xFF0D0D12, 0xFF2B2D42, 0xFF3D405B, 0xFF8D99AE),
        palette("royal", "Royal", PaletteGroup.DEEP, 0xFF3F37C9, 0xFF10002B, 0xFF3F37C9, 0xFF4895EF, 0xFFFFC300),
        palette("evergreen", "Evergreen", PaletteGroup.DEEP, 0xFF2D6A4F, 0xFF081C15, 0xFF1B4332, 0xFF2D6A4F, 0xFF74C69D),

        // Seasonal
        palette("winter", "Winter Frost", PaletteGroup.SEASONAL, 0xFF5E9BD6, 0xFFE3F2FD, 0xFF90CAF9, 0xFF5E9BD6, 0xFFCFD8DC),
        palette("spring", "Spring Bloom", PaletteGroup.SEASONAL, 0xFF7CB342, 0xFFC5E1A5, 0xFFF8BBD0, 0xFFFFF59D, 0xFF81D4FA),
        palette("summer", "Summer", PaletteGroup.SEASONAL, 0xFFFB8500, 0xFFFFB703, 0xFFFB8500, 0xFF219EBC, 0xFF8ECAE6),
        palette("autumn", "Autumn", PaletteGroup.SEASONAL, 0xFFC75B12, 0xFF9A031E, 0xFFE36414, 0xFFFB8B24, 0xFF5F0F40),
        palette("holiday", "Holiday", PaletteGroup.SEASONAL, 0xFFC1121F, 0xFFC1121F, 0xFF1B7F3A, 0xFFF4D35E, 0xFF780000),
        palette("spooky", "Spooky", PaletteGroup.SEASONAL, 0xFFFF6D00, 0xFFFF6D00, 0xFF240046, 0xFF7B2CBF, 0xFF3C096C),
    )

    /** Every choice shown in Settings, in display order. */
    val choiceIds: List<String> = listOf(DYNAMIC) + presets.map { it.id } + CUSTOM

    /** A short, varied set for the welcome tour. */
    val featured: List<String> = listOf(DYNAMIC, "ocean", "aurora", "sunset", "lavender", "forest", "synthwave", "midnight")

    fun preset(id: String): LiquidPalette? = presets.firstOrNull { it.id == id }

    fun inGroup(group: PaletteGroup): List<LiquidPalette> = presets.filter { it.group == group }

    /** The id to use for a stored value: unknown ids fall back to the phone's own colours. */
    fun resolveId(id: String): String = if (id == DYNAMIC || id == CUSTOM || preset(id) != null) id else DYNAMIC

    fun displayName(id: String): String = when (id) {
        DYNAMIC -> "Your phone"
        CUSTOM -> "Custom"
        else -> preset(id)?.name ?: "Your phone"
    }

    /** A palette from a single hue: neighbouring hues for the flow plus one complementary accent. */
    fun custom(hue: Float): LiquidPalette {
        val h = hue.toDouble()
        return LiquidPalette(
            id = CUSTOM,
            name = "Custom",
            seed = SchemeGenerator.vivid(h, 0.62, 0.16),
            liquid = listOf(
                SchemeGenerator.vivid(h - 35, 0.42, 0.16),
                SchemeGenerator.vivid(h, 0.62, 0.20),
                SchemeGenerator.vivid(h + 35, 0.74, 0.16),
                SchemeGenerator.vivid(h + 180, 0.66, 0.14),
            ),
        )
    }

    /** Liquid colours from a dynamic scheme: same hues, made vivid enough to flow nicely. */
    fun liquidFrom(colors: List<Color>): List<Color> {
        val lightness = listOf(0.45, 0.62, 0.72, 0.55)
        return colors.take(4).mapIndexed { i, c ->
            val o = SchemeGenerator.toOklch(c.toArgb())
            SchemeGenerator.vivid(o.h, lightness[i], maxOf(o.c, 0.12))
        }
    }

    private fun palette(id: String, name: String, group: PaletteGroup, seed: Long, vararg liquid: Long) =
        LiquidPalette(id, name, Color(seed), liquid.map { Color(it) }, group)
}
