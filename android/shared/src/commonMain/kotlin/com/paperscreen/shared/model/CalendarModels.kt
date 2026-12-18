package com.paperscreen.shared.model

/**
 * Calendar account discovered on the mobile device.
 *
 * [accountName] is shown only in the mobile app UI for selection and must never
 * be serialized into board payloads.
 */
data class CalendarAccountInfo(
    val accountId: String,
    val accountName: String,
    val accountType: String,
    val calendarCount: Int,
)

/**
 * Raw calendar event instance read from the platform calendar provider.
 */
data class RawCalendarEvent(
    val eventId: Long,
    val accountId: String,
    val title: String,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val allDay: Boolean,
    val dayKey: String,
    val dayLabel: String,
    val timeRange: String,
)

/**
 * Privacy-safe calendar event carrying only an alias instead of raw account PII.
 */
data class SafeCalendarEvent(
    val dayKey: String,
    val dayLabel: String,
    val timeRange: String,
    val title: String,
    val alias: String,
)

/**
 * Events grouped by day for both the mobile preview list and the E-Ink board layout.
 */
data class CalendarDaySection(
    val dayKey: String,
    val dayLabel: String,
    val events: List<SafeCalendarEvent>,
)
