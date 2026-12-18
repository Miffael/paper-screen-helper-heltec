package com.paperscreen.shared.protocol

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Wire DTO for a single calendar event inside [CalendarCardPayload].
 */
@Serializable
data class CalendarCardEventDto(
    @SerialName("day_key") val dayKey: String,
    @SerialName("day_label") val dayLabel: String,
    @SerialName("time_range") val timeRange: String,
    val title: String,
    val alias: String,
)

/**
 * JSON envelope sent to the Heltec Wireless Paper V1.1 board for the "calendar" card type.
 */
@Serializable
data class CalendarCardPayload(
    val version: Int = 1,
    @SerialName("card_type") val cardType: String = "calendar",
    val theme: String,
    @SerialName("current_time") val currentTime: String,
    val events: List<CalendarCardEventDto>,
) {
    /** Serializes this payload into compact UTF-8 JSON for BLE transmission. */
    fun encodeToJson(prettyPrint: Boolean = false): String {
        val formatter = if (prettyPrint) prettyJson else compactJson
        return formatter.encodeToString(this)
    }

    companion object {
        private val compactJson = Json { encodeDefaults = true }
        private val prettyJson = Json {
            encodeDefaults = true
            prettyPrint = true
        }
    }
}
