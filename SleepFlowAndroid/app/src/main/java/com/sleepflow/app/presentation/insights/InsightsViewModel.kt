package com.sleepflow.app.presentation.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sleepflow.app.data.local.entity.SleepPlanEntity
import com.sleepflow.app.data.repository.PreferencesRepository
import com.sleepflow.app.data.repository.SleepPlanRepository
import com.sleepflow.app.domain.calculator.SleepCycleCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

enum class InsightsPeriod(val label: String, val days: Long) {
    WEEK("This Week", 7L),
    MONTH("This Month", 30L),
    YEAR("This Year", 365L)
}

data class ChartBarEntry(
    val label: String,
    val hours: Float
)

data class InsightsUiState(
    val period: InsightsPeriod = InsightsPeriod.WEEK,
    val hasData: Boolean = false,
    val avgDurationText: String = "—",
    val avgBedtimeText: String = "—",
    val avgWakeUpText: String = "—",
    val consistencyPercent: Int = 0,
    val bars: List<ChartBarEntry> = emptyList()
)

class InsightsViewModel(
    sleepPlanRepository: SleepPlanRepository,
    preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _period = MutableStateFlow(InsightsPeriod.WEEK)

    val uiState: StateFlow<InsightsUiState> = combine(
        sleepPlanRepository.observeSleepPlans(),
        preferencesRepository.userPreferences,
        _period
    ) { plans, prefs, period ->
        val cutoffMillis = LocalDate.now()
            .minusDays(period.days)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val filtered = plans.filter { it.creationDate >= cutoffMillis }
        if (filtered.isEmpty()) {
            return@combine InsightsUiState(period = period, hasData = false)
        }

        val avgDurationMins = filtered.map { it.estimatedSleepDuration }.average().toInt()
        val avgBedtimeMins = filtered.map { epochToMinutesOfDay(it.bedtime) }.average().toInt()
        val avgWakeMins = filtered.map { epochToMinutesOfDay(it.wakeUpTime) }.average().toInt()

        val variance = filtered.map { abs(it.estimatedSleepDuration - avgDurationMins) }.average()
        val consistency = (100 - (variance / 120.0 * 100.0)).toInt().coerceIn(0, 100)

        val bars = buildChartBars(filtered)

        InsightsUiState(
            period = period,
            hasData = true,
            avgDurationText = SleepCycleCalculator.formatDuration(avgDurationMins),
            avgBedtimeText = formatMinutesOfDay(avgBedtimeMins, prefs.use24HourFormat),
            avgWakeUpText = formatMinutesOfDay(avgWakeMins, prefs.use24HourFormat),
            consistencyPercent = consistency,
            bars = bars
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InsightsUiState()
    )

    fun setPeriod(period: InsightsPeriod) {
        _period.value = period
    }

    private fun epochToMinutesOfDay(epochMillis: Long): Int {
        val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault())
        return dt.hour * 60 + dt.minute
    }

    private fun formatMinutesOfDay(totalMinutes: Int, use24Hour: Boolean): String {
        val norm = ((totalMinutes % 1440) + 1440) % 1440
        val lt = LocalTime.of(norm / 60, norm % 60)
        val pattern = if (use24Hour) "HH:mm" else "h:mm a"
        return lt.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    private fun buildChartBars(plans: List<SleepPlanEntity>): List<ChartBarEntry> {
        return plans.take(7).reversed().mapIndexed { index, plan ->
            val dt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(plan.creationDate),
                ZoneId.systemDefault()
            )
            val label = dt.dayOfWeek.name.take(3).lowercase()
                .replaceFirstChar { it.uppercase() }
            ChartBarEntry(
                label = label.ifBlank { "D${index + 1}" },
                hours = plan.estimatedSleepDuration / 60f
            )
        }
    }

    companion object {
        fun factory(
            sleepPlanRepository: SleepPlanRepository,
            preferencesRepository: PreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return InsightsViewModel(sleepPlanRepository, preferencesRepository) as T
            }
        }
    }
}
