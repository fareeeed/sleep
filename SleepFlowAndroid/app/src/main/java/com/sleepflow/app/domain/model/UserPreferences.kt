package com.sleepflow.app.domain.model

data class UserPreferences(
    val isDarkTheme: Boolean = true,
    val sleepLatencyMinutes: Int = 15,
    val cycleDurationMinutes: Int = 90,
    val preferredCycles: Int = 5,
    val use24HourFormat: Boolean = true,
    val defaultAlarmSoundUri: String = "default",
    val snoozeDurationMinutes: Int = 9,
    val vibrationEnabled: Boolean = true,
    val hasCompletedOnboarding: Boolean = false
)
