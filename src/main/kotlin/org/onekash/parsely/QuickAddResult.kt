package org.onekash.parsely

import java.time.LocalDate
import java.time.LocalTime

data class QuickAddResult(
    val title: String,
    val startDate: LocalDate,
    val startTime: LocalTime? = null,
    val endTime: LocalTime? = null,
    val location: String? = null,
    val rrule: String? = null,
    val emoji: String? = null,
    val isAllDay: Boolean = startTime == null,
    val confidence: ParseConfidence = ParseConfidence.LOW
)
