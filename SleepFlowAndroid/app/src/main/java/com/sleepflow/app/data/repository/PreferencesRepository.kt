package com.sleepflow.app.data.repository

import com.sleepflow.app.data.datastore.UserPreferencesDataStore
import com.sleepflow.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

class PreferencesRepository(private val dataStore: UserPreferencesDataStore) {
    val userPreferences: Flow<UserPreferences> = dataStore.userPreferences
    val hasCompletedOnboarding: Flow<Boolean> = dataStore.hasCompletedOnboarding

    suspend fun setOnboardingCompleted(completed: Boolean) = dataStore.setOnboardingCompleted(completed)
    suspend fun setDarkTheme(isDark: Boolean) = dataStore.setDarkTheme(isDark)
    suspend fun setSleepLatency(minutes: Int) = dataStore.setSleepLatency(minutes)
    suspend fun setCycleDuration(minutes: Int) = dataStore.setCycleDuration(minutes)
    suspend fun setUse24HourFormat(use24Hour: Boolean) = dataStore.setUse24HourFormat(use24Hour)
    suspend fun setDefaultAlarmSoundUri(uri: String) = dataStore.setDefaultAlarmSoundUri(uri)
    suspend fun setSnoozeDuration(minutes: Int) = dataStore.setSnoozeDuration(minutes)
    suspend fun setPreferredCycles(cycles: Int) = dataStore.setPreferredCycles(cycles)
    suspend fun setVibrationEnabled(enabled: Boolean) = dataStore.setVibrationEnabled(enabled)
}
