package com.paperscreen.android.data

import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.Context
import android.provider.CalendarContract
import com.paperscreen.shared.model.AppLanguage
import com.paperscreen.shared.model.CalendarAccountInfo
import com.paperscreen.shared.model.RawCalendarEvent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Reads synchronized calendar accounts and upcoming expanded event instances
 * from Android's [CalendarContract] without storing any cloud OAuth tokens.
 */
class AndroidCalendarReader(private val context: Context) {

    @SuppressLint("MissingPermission")
    fun loadAccounts(): List<CalendarAccountInfo> {
        val projection = arrayOf(
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE,
            CalendarContract.Calendars.VISIBLE,
        )
        val counts = linkedMapOf<Pair<String, String>, Int>()

        context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            "${CalendarContract.Calendars.VISIBLE} = ?",
            arrayOf("1"),
            "${CalendarContract.Calendars.ACCOUNT_NAME} ASC",
        )?.use { cursor ->
            val nameIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.ACCOUNT_NAME)
            val typeIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.ACCOUNT_TYPE)
            while (cursor.moveToNext()) {
                val accountName = cursor.getString(nameIdx)?.trim().orEmpty()
                val accountType = cursor.getString(typeIdx)?.trim().orEmpty()
                if (accountName.isNotEmpty()) {
                    val key = accountName to accountType
                    counts[key] = (counts[key] ?: 0) + 1
                }
            }
        }

        return counts.entries.map { (key, count) ->
            CalendarAccountInfo(
                accountId = key.first,
                accountName = key.first,
                accountType = key.second,
                calendarCount = count,
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun loadUpcomingEvents(
        language: AppLanguage,
        allDayLabel: String,
        daysAhead: Long = DEFAULT_DAYS_AHEAD,
    ): List<RawCalendarEvent> {
        val startMillis = System.currentTimeMillis()
        val endMillis = startMillis + daysAhead * MILLIS_PER_DAY

        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, startMillis)
        ContentUris.appendId(uriBuilder, endMillis)

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.VISIBLE,
        )

        val locale = Locale.forLanguageTag(language.code)
        val dayKeyFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        val dayLabelFormatter = DateTimeFormatter.ofPattern("EEEE dd.MM.yyyy", locale)
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale)
        val localZone = ZoneId.systemDefault()
        val utcZone = ZoneId.of("UTC")

        val events = mutableListOf<RawCalendarEvent>()
        context.contentResolver.query(
            uriBuilder.build(),
            projection,
            "${CalendarContract.Instances.VISIBLE} = ?",
            arrayOf("1"),
            "${CalendarContract.Instances.BEGIN} ASC",
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
            val accountIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.ACCOUNT_NAME)
            val titleIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
            val beginIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
            val endIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
            val allDayIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)

            while (cursor.moveToNext()) {
                val eventId = cursor.getLong(idIdx)
                val accountId = cursor.getString(accountIdx)?.trim().orEmpty()
                if (accountId.isEmpty()) continue

                val title = cursor.getString(titleIdx)?.trim().orEmpty()
                val begin = cursor.getLong(beginIdx)
                val end = cursor.getLong(endIdx)
                val allDay = cursor.getInt(allDayIdx) == 1

                if (end <= startMillis) continue

                val zone = if (allDay) utcZone else localZone
                val startDateTime = Instant.ofEpochMilli(begin).atZone(zone)
                val endDateTime = Instant.ofEpochMilli(end).atZone(zone)

                val dayKey = dayKeyFormatter.format(startDateTime.toLocalDate())
                val rawDayLabel = dayLabelFormatter.format(startDateTime.toLocalDate())
                val dayLabel = rawDayLabel.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(locale) else it.toString()
                }
                val timeRange = if (allDay) {
                    allDayLabel
                } else {
                    "${timeFormatter.format(startDateTime)}-${timeFormatter.format(endDateTime)}"
                }

                events += RawCalendarEvent(
                    eventId = eventId,
                    accountId = accountId,
                    title = title,
                    startEpochMillis = begin,
                    endEpochMillis = end,
                    allDay = allDay,
                    dayKey = dayKey,
                    dayLabel = dayLabel,
                    timeRange = timeRange,
                )
            }
        }

        return events
    }

    private companion object {
        const val DEFAULT_DAYS_AHEAD = 14L
        const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
    }
}
