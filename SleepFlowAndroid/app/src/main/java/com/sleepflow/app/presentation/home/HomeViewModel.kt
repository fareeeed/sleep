package com.sleepflow.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sleepflow.app.alarms.AlarmScheduler
import com.sleepflow.app.data.repository.AlarmRepository
import com.sleepflow.app.data.repository.PreferencesRepository
import com.sleepflow.app.data.repository.SleepPlanRepository
import com.sleepflow.app.domain.calculator.SleepCycleCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class HomeViewModel(
    private val alarmRepository: AlarmRepository,
    sleepPlanRepository: SleepPlanRepository,
    preferencesRepository: PreferencesRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private var currentNextAlarmId: Long? = null

    val uiState: StateFlow<HomeUiState> = combine(
        alarmRepository.observeNextEnabledAlarm(),
        sleepPlanRepository.observeLatestSleepPlan(),
        preferencesRepository.userPreferences
    ) { nextAlarm, latestPlan, prefs ->
        currentNextAlarmId = nextAlarm?.id
        val timeText = nextAlarm?.let {
            val lt = LocalTime.of(it.hour, it.minute)
            val pattern = if (prefs.use24HourFormat) "HH:mm" else "h:mm"
            lt.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
        }
        val periodText = nextAlarm?.let {
            if (prefs.use24HourFormat) null else if (it.hour >= 12) "PM" else "AM"
        }

        val bedtimeText = latestPlan?.let {
            val dt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(it.bedtime),
                ZoneId.systemDefault()
            )
            SleepCycleCalculator.formatTime(dt, prefs.use24HourFormat)
        }

        HomeUiState(
            nextAlarmTime = timeText,
            nextAlarmPeriod = periodText,
            nextAlarmEnabled = nextAlarm?.isEnabled ?: false,
            plannedSleepDuration = latestPlan?.let {
                SleepCycleCalculator.formatDuration(it.estimatedSleepDuration)
            },
            plannedBedtime = bedtimeText,
            plannedCycles = latestPlan?.estimatedCycles ?: 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun toggleNextAlarm(enabled: Boolean) {
        val alarmId = currentNextAlarmId ?: return
        viewModelScope.launch {
            alarmRepository.setAlarmEnabled(alarmId, enabled)
            if (!enabled) {
                alarmScheduler.cancelAlarm(alarmId)
            }
        }
    }

    companion object {
        fun factory(
            alarmRepository: AlarmRepository,
            sleepPlanRepository: SleepPlanRepository,
            preferencesRepository: PreferencesRepository,
            alarmScheduler: AlarmScheduler
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(
                    alarmRepository,
                    sleepPlanRepository,
                    preferencesRepository,
                    alarmScheduler
                ) as T
            }
        }
    }
}
