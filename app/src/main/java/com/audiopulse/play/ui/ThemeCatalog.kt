package com.audiopulse.play.ui

data class PulseTheme(val name: String, val background: String, val surface: String, val accent: String)

object ThemeCatalog {
    val all = listOf(
        PulseTheme("Broadcast Dark", "#101318", "#1B222B", "#5ED6D1"),
        PulseTheme("Midnight Blue", "#07111F", "#10243A", "#6BA8FF"),
        PulseTheme("Stadium Green", "#0A1712", "#142A20", "#72E09B"),
        PulseTheme("Royal Purple", "#160E20", "#29163B", "#D39BFF")
    )
}
