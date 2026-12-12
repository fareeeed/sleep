package com.sleepflow.app.domain.calculator

import com.sleepflow.app.domain.model.SleepCycleOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object SleepCycleCalculator {

    val CYCLE_COUNTS = listOf(3, 4, 5, 6)
    const val DEFAULT_LATENCY_MINUTES = 15
    const val DEFAULT_CYCLE_MINUTES = 90

    fun calculateWakeUpOptions(
        bedtime: LocalDateTime,
        latencyMinutes: Int = DEFAULT_LATENCY_MINUTES,
        cycleDurationMinutes: Int = DEFAULT_CYCLE_MINUTES
    ): List<SleepCycleOption> {
        validateInputs(latencyMinutes, cycleDurationMinutes)
        val sleepOnset = bedtime.plusMinutes(latencyMinutes.toLong())

        return CYCLE_COUNTS.map { cycles ->
            val totalSleepMinutes = cycles * cycleDurationMinutes
            val wakeUpTime = sleepOnset.plusMinutes(totalSleepMinutes.toLong())
            SleepCycleOption(
                cycles = cycles,
                bedtime = bedtime,
                sleepOnset = sleepOnset,
                wakeUpTime = wakeUpTime,
                totalSleepMinutes = totalSleepMinutes,
                isRecommended = cycles == 5,
                recommendation = recommendationFor(cycles)
            )
        }
    }

    fun calculateBedtimeOptions(
        desiredWakeUpTime: LocalDateTime,
        latencyMinutes: Int = DEFAULT_LATENCY_MINUTES,
        cycleDurationMinutes: Int = DEFAULT_CYCLE_MINUTES
    ): List<SleepCycleOption> {
        validateInputs(latencyMinutes, cycleDurationMinutes)

        return CYCLE_COUNTS.map { cycles ->
            val totalSleepMinutes = cycles * cycleDurationMinutes
            val sleepOnset = desiredWakeUpTime.minusMinutes(totalSleepMinutes.toLong())
            val bedtime = sleepOnset.minusMinutes(latencyMinutes.toLong())
            SleepCycleOption(
                cycles = cycles,
                bedtime = bedtime,
                sleepOnset = sleepOnset,
                wakeUpTime = desiredWakeUpTime,
                totalSleepMinutes = totalSleepMinutes,
                isRecommended = cycles == 5,
                recommendation = recommendationFor(cycles)
            )
        }
    }

    fun formatTime(dateTime: LocalDateTime, use24Hour: Boolean): String {
        val pattern = if (use24Hour) "HH:mm" else "h:mm a"
        return dateTime.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    fun formatDuration(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (minutes == 0) "${hours}h" else "${hours}h ${minutes}m"
    }

    private fun validateInputs(latencyMinutes: Int, cycleDurationMinutes: Int) {
        require(latencyMinutes in 0..180) {
            "Sleep latency must be between 0 and 180 minutes."
        }
        require(cycleDurationMinutes in 30..180) {
            "Sleep cycle duration must be between 30 and 180 minutes."
        }
    }

    private fun recommendationFor(cycles: Int): String = when (cycles) {
        3 -> "Short rest estimate. Useful for brief recovery, though most adults need more."
        4 -> "Moderate rest estimate. May work for shorter nights."
        5 -> "Balanced estimate for many adults. Individual sleep needs vary."
        6 -> "Extended rest estimate. Helpful when catching up on rest."
        else -> "Estimated sleep duration based on ~90-minute cycles."
    }
}
