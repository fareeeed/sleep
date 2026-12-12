package com.sleepflow.app.presentation.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepflow.app.domain.calculator.SleepCycleCalculator
import com.sleepflow.app.domain.model.CalculatorMode
import com.sleepflow.app.domain.model.SleepCycleOption
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SectionHeader
import com.sleepflow.app.ui.components.SleepCycleCard
import com.sleepflow.app.ui.theme.SleepFlowTheme

private val LATENCY_PRESETS = listOf(10, 15, 20, 30)
private val CYCLE_PRESETS = listOf(80, 90, 100)

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    onModeChange: (CalculatorMode) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onLatencyChange: (Int) -> Unit,
    onCycleDurationChange: (Int) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onSelectOption: (SleepCycleOption) -> Unit,
    onOpenResults: () -> Unit
) {
    val colors = SleepFlowTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SectionHeader(
            title = "Sleep Calculator",
            actionText = if (uiState.use24Hour) "24h" else "12h",
            onActionClick = { onToggle24Hour(!uiState.use24Hour) }
        )

        // Mode Switcher
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardBackground,
            border = BorderStroke(1.dp, colors.borderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModeTab(
                    label = "When to wake up?",
                    selected = uiState.mode == CalculatorMode.WAKE_UP,
                    onClick = { onModeChange(CalculatorMode.WAKE_UP) },
                    modifier = Modifier.weight(1f)
                )
                ModeTab(
                    label = "When to sleep?",
                    selected = uiState.mode == CalculatorMode.BEDTIME,
                    onClick = { onModeChange(CalculatorMode.BEDTIME) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Time Picker Card
        PrimaryCard(elevated = true) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (uiState.mode == CalculatorMode.WAKE_UP) {
                        "PLANNED BEDTIME"
                    } else {
                        "DESIRED WAKE-UP TIME"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )

                TimeStepperRow(
                    hour = uiState.selectedHour,
                    minute = uiState.selectedMinute,
                    use24Hour = uiState.use24Hour,
                    onTimeChange = onTimeChange
                )
            }
        }

        // Sleep Latency & Cycle Duration
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Time to fall asleep: ${uiState.latencyMinutes} min",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LATENCY_PRESETS.forEach { mins ->
                        PresetChip(
                            label = "${mins}m",
                            selected = uiState.latencyMinutes == mins,
                            onClick = { onLatencyChange(mins) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "Estimated cycle length: ${uiState.cycleDurationMinutes} min",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CYCLE_PRESETS.forEach { mins ->
                        PresetChip(
                            label = "${mins}m",
                            selected = uiState.cycleDurationMinutes == mins,
                            onClick = { onCycleDurationChange(mins) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Results List
        SectionHeader(
            title = if (uiState.mode == CalculatorMode.WAKE_UP) {
                "Recommended Wake-Up Times"
            } else {
                "Recommended Bedtimes"
            }
        )

        uiState.results.forEach { option ->
            val targetTime = if (uiState.mode == CalculatorMode.WAKE_UP) {
                option.wakeUpTime
            } else {
                option.bedtime
            }
            SleepCycleCard(
                timeText = SleepCycleCalculator.formatTime(targetTime, uiState.use24Hour),
                cyclesText = "${option.cycles} cycles",
                durationText = SleepCycleCalculator.formatDuration(option.totalSleepMinutes),
                description = option.recommendation,
                isRecommended = option.isRecommended,
                isSelected = uiState.selectedOption?.cycles == option.cycles,
                onClick = {
                    onSelectOption(option)
                    onOpenResults()
                }
            )
        }

        if (uiState.selectedOption != null) {
            GradientButton(
                text = "View Timeline & Set Alarm",
                onClick = onOpenResults
            )
        }

        Text(
            text = "Note: 90-minute sleep cycles are estimates and vary naturally between individuals. SleepFlow does not detect actual light or deep sleep.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SleepFlowTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primaryPurple else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else colors.secondaryText
        )
    }
}

@Composable
private fun TimeStepperRow(
    hour: Int,
    minute: Int,
    use24Hour: Boolean,
    onTimeChange: (Int, Int) -> Unit
) {
    val colors = SleepFlowTheme.colors
    val displayHour = if (use24Hour) hour else if (hour % 12 == 0) 12 else hour % 12
    val period = if (hour >= 12) "PM" else "AM"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hour Column
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "▲",
                color = colors.primaryPurple,
                modifier = Modifier
                    .clickable { onTimeChange((hour + 1) % 24, minute) }
                    .padding(8.dp)
            )
            Text(
                text = displayHour.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 42.sp),
                color = colors.primaryText
            )
            Text(
                text = "▼",
                color = colors.primaryPurple,
                modifier = Modifier
                    .clickable { onTimeChange((hour - 1 + 24) % 24, minute) }
                    .padding(8.dp)
            )
        }

        Text(
            text = ":",
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 38.sp),
            color = colors.primaryPurple
        )

        // Minute Column
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "▲",
                color = colors.primaryPurple,
                modifier = Modifier
                    .clickable {
                        val nextMin = minute + 5
                        if (nextMin >= 60) onTimeChange((hour + 1) % 24, nextMin - 60)
                        else onTimeChange(hour, nextMin)
                    }
                    .padding(8.dp)
            )
            Text(
                text = minute.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 42.sp),
                color = colors.primaryText
            )
            Text(
                text = "▼",
                color = colors.primaryPurple,
                modifier = Modifier
                    .clickable {
                        val prevMin = minute - 5
                        if (prevMin < 0) onTimeChange((hour - 1 + 24) % 24, prevMin + 60)
                        else onTimeChange(hour, prevMin)
                    }
                    .padding(8.dp)
            )
        }

        if (!use24Hour) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.cardBackground)
                    .clickable { onTimeChange((hour + 12) % 24, minute) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = period,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryPurple
                )
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SleepFlowTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primaryPurple else colors.elevatedCard)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else colors.secondaryText
        )
    }
}
