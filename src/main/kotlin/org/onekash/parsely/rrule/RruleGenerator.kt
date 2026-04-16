package org.onekash.parsely.rrule

import java.time.DayOfWeek

/**
 * Generates RFC 5545 RRULE strings for recurrence patterns.
 *
 * This is a minimal subset of RRULE generation needed by the parser.
 * It produces RRULE strings but does not parse or expand them.
 */
internal object RruleGenerator {

    private val DAY_ABBREV = mapOf(
        DayOfWeek.SUNDAY to "SU",
        DayOfWeek.MONDAY to "MO",
        DayOfWeek.TUESDAY to "TU",
        DayOfWeek.WEDNESDAY to "WE",
        DayOfWeek.THURSDAY to "TH",
        DayOfWeek.FRIDAY to "FR",
        DayOfWeek.SATURDAY to "SA"
    )

    private val DAY_ORDER = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY
    )

    fun toDayAbbrev(day: DayOfWeek): String = DAY_ABBREV[day] ?: "MO"

    fun daily(interval: Int = 1): String {
        return if (interval == 1) "FREQ=DAILY"
        else "FREQ=DAILY;INTERVAL=$interval"
    }

    fun weekly(interval: Int = 1, days: Set<DayOfWeek> = emptySet()): String {
        val parts = mutableListOf("FREQ=WEEKLY")
        if (interval > 1) parts.add("INTERVAL=$interval")
        if (days.isNotEmpty()) {
            val sortedDays = DAY_ORDER.filter { it in days }
            parts.add("BYDAY=${sortedDays.joinToString(",") { toDayAbbrev(it) }}")
        }
        return parts.joinToString(";")
    }

    fun monthly(interval: Int = 1, dayOfMonth: Int? = null): String {
        val parts = mutableListOf("FREQ=MONTHLY")
        if (interval > 1) parts.add("INTERVAL=$interval")
        if (dayOfMonth != null) parts.add("BYMONTHDAY=$dayOfMonth")
        return parts.joinToString(";")
    }

    fun yearly(interval: Int = 1): String {
        return if (interval == 1) "FREQ=YEARLY"
        else "FREQ=YEARLY;INTERVAL=$interval"
    }
}
