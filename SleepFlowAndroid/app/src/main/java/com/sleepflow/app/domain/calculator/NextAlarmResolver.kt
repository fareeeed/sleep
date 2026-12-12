package com.sleepflow.app.domain.calculator

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId

object NextAlarmResolver {

    /**
     * Computes the next trigger time in UTC epoch milliseconds.
     * [repeatDays] uses ISO-8601 DayOfWeek values: 1 (Monday) .. 7 (Sunday).
     * Empty [repeatDays] means a one-shot alarm for the next occurrence.
     */
    fun nextTriggerMillis(
        hour: Int,
        minute: Int,
        repeatDays: List<Int>,
        now: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val todayCandidate = now.toLocalDate().atTime(hour, minute)

        if (repeatDays.isEmpty()) {
            val target = if (todayCandidate.isAfter(now)) {
                todayCandidate
            } else {
                todayCandidate.plusDays(1)
            }
            return target.atZone(zoneId).toInstant().toEpochMilli()
        }

        val allowedDays = repeatDays.mapNotNull { dayInt ->
            DayOfWeek.entries.firstOrNull { it.value == dayInt }
        }.toSet()

        for (offset in 0L..7L) {
            val candidate = todayCandidate.plusDays(offset)
            if (candidate.dayOfWeek in allowedDays && candidate.isAfter(now)) {
                return candidate.atZone(zoneId).toInstant().toEpochMilli()
            }
        }

        return todayCandidate.plusDays(1).atZone(zoneId).toInstant().toEpochMilli()
    }
}
