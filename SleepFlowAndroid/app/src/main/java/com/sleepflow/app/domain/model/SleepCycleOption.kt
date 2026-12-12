package com.sleepflow.app.domain.model

import java.time.LocalDateTime

enum class CalculatorMode {
    WAKE_UP, // Given bedtime -> calculate wake-up times
    BEDTIME  // Given wake-up time -> calculate bedtimes
}

data class SleepCycleOption(
    val cycles: Int,
    val bedtime: LocalDateTime,
    val sleepOnset: LocalDateTime,
    val wakeUpTime: LocalDateTime,
    val totalSleepMinutes: Int,
    val isRecommended: Boolean,
    val recommendation: String
)
