package com.sleepflow.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sleepflow.app.data.repository.PreferencesRepository
import com.sleepflow.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkTheme(isDark) }
    }

    fun setSleepLatency(minutes: Int) {
        viewModelScope.launch { preferencesRepository.setSleepLatency(minutes) }
    }

    fun setCycleDuration(minutes: Int) {
        viewModelScope.launch { preferencesRepository.setCycleDuration(minutes) }
    }

    fun setPreferredCycles(cycles: Int) {
        viewModelScope.launch { preferencesRepository.setPreferredCycles(cycles) }
    }

    fun setDefaultAlarmSoundUri(uri: String) {
        viewModelScope.launch { preferencesRepository.setDefaultAlarmSoundUri(uri) }
    }

    fun setSnoozeDuration(minutes: Int) {
        viewModelScope.launch { preferencesRepository.setSnoozeDuration(minutes) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setVibrationEnabled(enabled) }
    }

    fun setUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch { preferencesRepository.setUse24HourFormat(use24Hour) }
    }

    companion object {
        fun factory(preferencesRepository: PreferencesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(preferencesRepository) as T
                }
            }
    }
}
