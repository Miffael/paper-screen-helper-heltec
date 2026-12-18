package com.paperscreen.shared.domain

import com.paperscreen.shared.model.CalendarFilterSettings
import com.paperscreen.shared.model.DisplayTheme
import com.paperscreen.shared.model.RawCalendarEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalendarFeedBuilderTest {
    @Test
    fun filtersSortsGroupsAndSerializesUtf8BoardPayload() {
        val accounts = listOf("work@corp.example", "personal@gmail.com", "disabled@outlook.com")
        val settings = CalendarFilterSettings(
            enabledAccountIds = setOf("work@corp.example", "personal@gmail.com"),
            accountAliases = mapOf("work@corp.example" to "work email"),
        )

        val rawEvents = listOf(
            RawCalendarEvent(
                eventId = 3L,
                accountId = "personal@gmail.com",
                title = "Зустріч та огляд справ / Spotkanie",
                startEpochMillis = 2000L,
                endEpochMillis = 3000L,
                allDay = false,
                dayKey = "2026-12-22",
                dayLabel = "Tuesday 22.12.2026",
                timeRange = "10:00-11:00",
            ),
            RawCalendarEvent(
                eventId = 1L,
                accountId = "disabled@outlook.com",
                title = "Hidden event",
                startEpochMillis = 500L,
                endEpochMillis = 900L,
                allDay = false,
                dayKey = "2026-12-21",
                dayLabel = "Monday 21.12.2026",
                timeRange = "09:00-10:00",
            ),
            RawCalendarEvent(
                eventId = 2L,
                accountId = "work@corp.example",
                title = "Daily meeting / Планирование",
                startEpochMillis = 1000L,
                endEpochMillis = 1500L,
                allDay = false,
                dayKey = "2026-12-21",
                dayLabel = "Monday 21.12.2026",
                timeRange = "11:00-11:30",
            ),
        )

        val allSections = CalendarFeedBuilder.buildSections(rawEvents, accounts, settings)
        assertEquals(2, allSections.size)
        assertEquals("2026-12-21", allSections[0].dayKey)
        assertEquals("Daily meeting / Планирование", allSections[0].events[0].title)
        assertEquals("work email", allSections[0].events[0].alias)
        assertEquals("2026-12-22", allSections[1].dayKey)
        assertEquals("email 1", allSections[1].events[0].alias)

        val payload = CalendarFeedBuilder.buildCardPayload(
            rawEvents = rawEvents,
            orderedAccountIds = accounts,
            settings = settings,
            theme = DisplayTheme.DARK,
            currentTime = "14:05",
            maxEvents = 2,
        )
        val json = payload.encodeToJson()

        assertTrue(json.contains("\"card_type\":\"calendar\""))
        assertTrue(json.contains("\"theme\":\"dark\""))
        assertTrue(json.contains("\"current_time\":\"14:05\""))
        assertTrue(json.contains("Зустріч та огляд справ / Spotkanie"))
        assertFalse(json.contains("work@corp.example"))
        assertFalse(json.contains("personal@gmail.com"))
        assertFalse(json.contains("Hidden event"))
    }
}
