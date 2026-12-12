package com.sleepflow.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sleepflow.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sleepflow_prefs")

class UserPreferencesDataStore(private val context: Context) {
    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val SLEEP_LATENCY_MINUTES = intPreferencesKey("sleep_latency_minutes")
        val CYCLE_DURATION_MINUTES = intPreferencesKey("cycle_duration_minutes")
        val PREFERRED_CYCLES = intPreferencesKey("preferred_cycles")
        val USE_24_HOUR_FORMAT = booleanPreferencesKey("use_24_hour_format")
        val DEFAULT_ALARM_SOUND_URI = stringPreferencesKey("default_alarm_sound_uri")
        val SNOOZE_DURATION_MINUTES = intPreferencesKey("snooze_duration_minutes")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            sleepLatencyMinutes = prefs[Keys.SLEEP_LATENCY_MINUTES] ?: 15,
            cycleDurationMinutes = prefs[Keys.CYCLE_DURATION_MINUTES] ?: 90,
            preferredCycles = prefs[Keys.PREFERRED_CYCLES] ?: 5,
            use24HourFormat = prefs[Keys.USE_24_HOUR_FORMAT] ?: true,
            defaultAlarmSoundUri = prefs[Keys.DEFAULT_ALARM_SOUND_URI] ?: "default",
            snoozeDurationMinutes = prefs[Keys.SNOOZE_DURATION_MINUTES] ?: 9,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false
        )
    }

    val hasCompletedOnboarding: Flow<Boolean> = userPreferences.map { it.hasCompletedOnboarding }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setSleepLatency(minutes: Int) {
        context.dataStore.edit { it[Keys.SLEEP_LATENCY_MINUTES] = minutes }
    }

    suspend fun setCycleDuration(minutes: Int) {
        context.dataStore.edit { it[Keys.CYCLE_DURATION_MINUTES] = minutes }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.dataStore.edit { it[Keys.USE_24_HOUR_FORMAT] = use24Hour }
    }

    suspend fun setDefaultAlarmSoundUri(uri: String) {
        context.dataStore.edit { it[Keys.DEFAULT_ALARM_SOUND_URI] = uri }
    }

    suspend fun setSnoozeDuration(minutes: Int) {
        context.dataStore.edit { it[Keys.SNOOZE_DURATION_MINUTES] = minutes }
    }

    suspend fun setPreferredCycles(cycles: Int) {
        context.dataStore.edit { it[Keys.PREFERRED_CYCLES] = cycles }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }
}
