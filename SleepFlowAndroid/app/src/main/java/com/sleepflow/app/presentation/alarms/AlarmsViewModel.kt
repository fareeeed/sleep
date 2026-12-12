package com.sleepflow.app.presentation.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sleepflow.app.alarms.AlarmScheduler
import com.sleepflow.app.alarms.ScheduleResult
import com.sleepflow.app.data.local.entity.AlarmEntity
import com.sleepflow.app.data.repository.AlarmRepository
import com.sleepflow.app.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AlarmsUiState(
    val alarms: List<AlarmEntity> = emptyList(),
    val use24Hour: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val scheduleNotice: String? = null
)

class AlarmsViewModel(
    private val alarmRepository: AlarmRepository,
    private val preferencesRepository: PreferencesRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _scheduleNotice = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AlarmsUiState> = combine(
        alarmRepository.observeAlarms(),
        preferencesRepository.userPreferences,
        _scheduleNotice
    ) { alarms, prefs, notice ->
        AlarmsUiState(
            alarms = alarms,
            use24Hour = prefs.use24HourFormat,
            canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms(),
            scheduleNotice = notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AlarmsUiState(canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms())
    )

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = alarm.copy(isEnabled = enabled)
            alarmRepository.setAlarmEnabled(alarm.id, enabled)
            if (enabled) {
                val result = alarmScheduler.scheduleAlarm(updated)
                if (result is ScheduleResult.InexactFallback) {
                    _scheduleNotice.value =
                        "Exact alarm permission is denied. Scheduled with an approximate fallback."
                } else {
                    _scheduleNotice.value = null
                }
            } else {
                alarmScheduler.cancelAlarm(alarm.id)
            }
        }
    }

    fun saveAlarm(alarm: AlarmEntity, onSaved: () -> Unit) {
        viewModelScope.launch {
            val id = alarmRepository.saveAlarm(alarm)
            val persisted = alarm.copy(id = id)
            val result = alarmScheduler.scheduleAlarm(persisted)
            if (result is ScheduleResult.InexactFallback) {
                _scheduleNotice.value =
                    "Exact alarm permission is denied. Scheduled with an approximate fallback."
            } else {
                _scheduleNotice.value = null
            }
            onSaved()
        }
    }

    fun deleteAlarm(alarmId: Long) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm(alarmId)
            alarmRepository.deleteAlarm(alarmId)
        }
    }

    companion object {
        fun factory(
            alarmRepository: AlarmRepository,
            preferencesRepository: PreferencesRepository,
            alarmScheduler: AlarmScheduler
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AlarmsViewModel(alarmRepository, preferencesRepository, alarmScheduler) as T
            }
        }
    }
}
