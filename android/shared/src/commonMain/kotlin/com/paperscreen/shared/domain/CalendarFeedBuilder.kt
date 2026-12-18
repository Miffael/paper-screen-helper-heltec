package com.paperscreen.shared.domain

import com.paperscreen.shared.model.CalendarDaySection
import com.paperscreen.shared.model.CalendarFilterSettings
import com.paperscreen.shared.model.DisplayTheme
import com.paperscreen.shared.model.RawCalendarEvent
import com.paperscreen.shared.model.SafeCalendarEvent
import com.paperscreen.shared.protocol.CalendarCardEventDto
import com.paperscreen.shared.protocol.CalendarCardPayload

/**
 * Filters, sorts, anonymizes, and groups calendar events for both the mobile UI and board payload.
 */
object CalendarFeedBuilder {
    const val DEFAULT_BOARD_EVENT_LIMIT = 2

    fun buildSafeEvents(
        rawEvents: List<RawCalendarEvent>,
        orderedAccountIds: List<String>,
        settings: CalendarFilterSettings,
        limit: Int? = null,
    ): List<SafeCalendarEvent> {
        val aliasMap = AliasResolver.resolveAliases(
            orderedAccountIds = (orderedAccountIds + rawEvents.map { it.accountId }).distinct(),
            customAliases = settings.accountAliases,
        )

        val sorted = rawEvents
            .asSequence()
            .filter { it.accountId in settings.enabledAccountIds }
            .sortedWith(
                compareBy<RawCalendarEvent>(
                    { it.startEpochMillis },
                    { it.endEpochMillis },
                    { it.title },
                ),
            )
            .let { seq -> if (limit != null && limit >= 0) seq.take(limit) else seq }

        return sorted.map { event ->
            SafeCalendarEvent(
                dayKey = event.dayKey,
                dayLabel = event.dayLabel,
                timeRange = event.timeRange,
                title = event.title.ifBlank { "(No title)" },
                alias = aliasMap[event.accountId] ?: "profile 1",
            )
        }.toList()
    }

    fun groupByDay(events: List<SafeCalendarEvent>): List<CalendarDaySection> {
        if (events.isEmpty()) return emptyList()

        val sections = mutableListOf<CalendarDaySection>()
        var currentKey = events.first().dayKey
        var currentLabel = events.first().dayLabel
        var bucket = mutableListOf<SafeCalendarEvent>()

        for (event in events) {
            if (event.dayKey != currentKey) {
                sections += CalendarDaySection(currentKey, currentLabel, bucket)
                currentKey = event.dayKey
                currentLabel = event.dayLabel
                bucket = mutableListOf()
            }
            bucket += event
        }
        sections += CalendarDaySection(currentKey, currentLabel, bucket)
        return sections
    }

    fun buildSections(
        rawEvents: List<RawCalendarEvent>,
        orderedAccountIds: List<String>,
        settings: CalendarFilterSettings,
        limit: Int? = null,
    ): List<CalendarDaySection> =
        groupByDay(buildSafeEvents(rawEvents, orderedAccountIds, settings, limit))

    fun buildCardPayload(
        rawEvents: List<RawCalendarEvent>,
        orderedAccountIds: List<String>,
        settings: CalendarFilterSettings,
        theme: DisplayTheme,
        currentTime: String,
        maxEvents: Int = DEFAULT_BOARD_EVENT_LIMIT,
    ): CalendarCardPayload {
        val safeEvents = buildSafeEvents(
            rawEvents = rawEvents,
            orderedAccountIds = orderedAccountIds,
            settings = settings,
            limit = maxEvents,
        )
        return CalendarCardPayload(
            theme = theme.wireValue,
            currentTime = currentTime,
            events = safeEvents.map {
                CalendarCardEventDto(
                    dayKey = it.dayKey,
                    dayLabel = it.dayLabel,
                    timeRange = it.timeRange,
                    title = it.title,
                    alias = it.alias,
                )
            },
        )
    }
}
