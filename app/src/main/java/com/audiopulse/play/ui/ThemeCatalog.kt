package com.audiopulse.play.ui

data class PulseTheme(val name: String, val assetName: String, val surface: String, val accentName: String, val accent: String)

object ThemeCatalog {
    val all = listOf(
        PulseTheme("Charcoal Plain / Green", "charcoal_plain", "#272A2E", "green", "#62DE62"),
        PulseTheme("Charcoal Grid / Cyan", "charcoal", "#292D31", "cyan", "#00E5FF"),
        PulseTheme("Obsidian / Pink", "obsidian", "#242329", "pink", "#FF4F9A"),
        PulseTheme("Midnight / Blue", "midnight", "#182334", "blue", "#4A9BFF"),
        PulseTheme("Emerald / Green", "emerald", "#172D28", "green", "#62DE62"),
        PulseTheme("Burgundy / Orange", "burgundy", "#352328", "orange", "#FF9D38"),
        PulseTheme("Royal / Violet", "royal", "#2B2035", "violet", "#C17BFF"),
        PulseTheme("Carbon / Cyan", "carbon", "#242729", "cyan", "#00E5FF"),
        PulseTheme("Noir Gold / Pink", "noir_gold", "#292622", "pink", "#FF4F9A")
    )
}
