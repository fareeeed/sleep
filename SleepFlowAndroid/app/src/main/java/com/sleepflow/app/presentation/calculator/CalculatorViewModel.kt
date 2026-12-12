package com.sleepflow.app.presentation.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sleepflow.app.alarms.AlarmScheduler
import com.sleepflow.app.data.local.entity.AlarmEntity
import com.sleepflow.app.data.local.entity.SleepPlanEntity
import com.sleepflow.app.data.repository.AlarmRepository
import com.sleepflow.app.data.repository.PreferencesRepository
import com.sleepflow.app.data.repository.SleepPlanRepository
import com.sleepflow.app.domain.calculator.SleepCycleCalculator
import com.sleepflow.app.domain.model.CalculatorMode
import com.sleepflow.app.domain.model.SleepCycleOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

data class CalculatorUiState(
    val mode: CalculatorMode = CalculatorMode.WAKE_UP,
    val selectedHour: Int = LocalTime.now().hour,
    val selectedMinute: Int = (LocalTime.now().minute / 5) * 5,
    val latencyMinutes: Int = SleepCycleCalculator.DEFAULT_LATENCY_MINUTES,
    val cycleDurationMinutes: Int = SleepCycleCalculator.DEFAULT_CYCLE_MINUTES,
    val use24Hour: Boolean = true,
    val results: List<SleepCycleOption> = emptyList(),
    val selectedOption: SleepCycleOption? = null,
    val errorMessage: String? = null
)

class CalculatorViewModel(
    private val preferencesRepository: PreferencesRepository? = null,
    private val alarmRepository: AlarmRepository? = null,
    private val sleepPlanRepository: SleepPlanRepository? = null,
    private val alarmScheduler: AlarmScheduler? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        recalculate()
        viewModelScope.launch {
            preferencesRepository?.userPreferences?.first()?.let { prefs ->
                _uiState.update {
                    it.copy(
                        latencyMinutes = prefs.sleepLatencyMinutes,
                        cycleDurationMinutes = prefs.cycleDurationMinutes,
                        use24Hour = prefs.use24HourFormat
                    )
                }
                recalculate()
            }
        }
    }

    fun saveAlarmAndPlan(option: SleepCycleOption, onSaved: () -> Unit) {
        viewModelScope.launch {
            val zone = ZoneId.systemDefault()
            val prefs = preferencesRepository?.userPreferences?.first()

            sleepPlanRepository?.saveSleepPlan(
                SleepPlanEntity(
                    bedtime = option.bedtime.atZone(zone).toInstant().toEpochMilli(),
                    estimatedSleepOnset = option.sleepOnset.atZone(zone).toInstant().toEpochMilli(),
                    wakeUpTime = option.wakeUpTime.atZone(zone).toInstant().toEpochMilli(),
                    estimatedCycles = option.cycles,
                    estimatedSleepDuration = option.totalSleepMinutes,
                    creationDate = System.currentTimeMillis()
                )
            )

            val newAlarm = AlarmEntity(
                hour = option.wakeUpTime.hour,
                minute = option.wakeUpTime.minute,
                label = "SleepFlow (${option.cycles} cycles)",
                soundUri = prefs?.defaultAlarmSoundUri ?: "default",
                snoozeDuration = prefs?.snoozeDurationMinutes ?: 9,
                isEnabled = true
            )
            val savedId = alarmRepository?.saveAlarm(newAlarm)
            if (savedId != null) {
                alarmScheduler?.scheduleAlarm(newAlarm.copy(id = savedId))
            }
            onSaved()
        }
    }

    companion object {
        fun factory(
            preferencesRepository: PreferencesRepository,
            alarmRepository: AlarmRepository,
            sleepPlanRepository: SleepPlanRepository,
            alarmScheduler: AlarmScheduler
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalculatorViewModel(
                    preferencesRepository,
                    alarmRepository,
                    sleepPlanRepository,
                    alarmScheduler
                ) as T
            }
        }
    }

    fun setMode(mode: CalculatorMode) {
        val defaultHour = if (mode == CalculatorMode.WAKE_UP) LocalTime.now().hour else 7
        val defaultMinute = if (mode == CalculatorMode.WAKE_UP) (LocalTime.now().minute / 5) * 5 else 0
        _uiState.update {
            it.copy(
                mode = mode,
                selectedHour = defaultHour,
                selectedMinute = defaultMinute
            )
        }
        recalculate()
    }

    fun setTime(hour: Int, minute: Int) {
        _uiState.update {
            it.copy(
                selectedHour = ((hour % 24) + 24) % 24,
                selectedMinute = ((minute % 60) + 60) % 60
            )
        }
        recalculate()
    }

    fun setLatency(minutes: Int) {
        _uiState.update { it.copy(latencyMinutes = minutes.coerceIn(0, 180)) }
        recalculate()
    }

    fun setCycleDuration(minutes: Int) {
        _uiState.update { it.copy(cycleDurationMinutes = minutes.coerceIn(30, 180)) }
        recalculate()
    }

    fun toggle24Hour(use24Hour: Boolean) {
        _uiState.update { it.copy(use24Hour = use24Hour) }
    }

    fun selectOption(option: SleepCycleOption) {
        _uiState.update { it.copy(selectedOption = option) }
    }

    private fun recalculate() {
        val state = _uiState.value
        val now = LocalDateTime.now()
        var targetDateTime = LocalDateTime.of(
            LocalDate.now(),
            LocalTime.of(state.selectedHour, state.selectedMinute)
        )
        if (!targetDateTime.isAfter(now)) {
            targetDateTime = targetDateTime.plusDays(1)
        }

        try {
            val options = when (state.mode) {
                CalculatorMode.WAKE_UP -> SleepCycleCalculator.calculateWakeUpOptions(
                    bedtime = targetDateTime,
                    latencyMinutes = state.latencyMinutes,
                    cycleDurationMinutes = state.cycleDurationMinutes
                )
                CalculatorMode.BEDTIME -> SleepCycleCalculator.calculateBedtimeOptions(
                    desiredWakeUpTime = targetDateTime,
                    latencyMinutes = state.latencyMinutes,
                    cycleDurationMinutes = state.cycleDurationMinutes
                )
            }
            val currentCycles = state.selectedOption?.cycles ?: 5
            val matched = options.firstOrNull { it.cycles == currentCycles } ?: options[2]

            _uiState.update {
                it.copy(
                    results = options,
                    selectedOption = matched,
                    errorMessage = null
                )
            }
        } catch (e: IllegalArgumentException) {
            _uiState.update { it.copy(errorMessage = e.message) }
        }
    }
}
