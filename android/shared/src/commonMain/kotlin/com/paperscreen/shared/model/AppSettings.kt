package com.paperscreen.shared.model

import kotlinx.serialization.Serializable

/** Supported UI and board date-formatting languages. */
@Serializable
enum class AppLanguage(val code: String) {
    EN("en"),
    RU("ru"),
    UK("uk");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

/** Display theme synchronized between the mobile app and the E-Ink board. */
@Serializable
enum class DisplayTheme(val wireValue: String) {
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromWireValue(value: String?): DisplayTheme =
            entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: LIGHT
    }
}

/**
 * Local calendar filtering and safe alias configuration stored exclusively on the phone.
 */
@Serializable
data class CalendarFilterSettings(
    val enabledAccountIds: Set<String> = emptySet(),
    val accountAliases: Map<String, String> = emptyMap(),
)
