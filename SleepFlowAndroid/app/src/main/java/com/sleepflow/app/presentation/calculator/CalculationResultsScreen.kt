package com.sleepflow.app.presentation.calculator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepflow.app.domain.calculator.SleepCycleCalculator
import com.sleepflow.app.domain.model.SleepCycleOption
import com.sleepflow.app.ui.components.CircularSleepProgress
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SectionHeader
import com.sleepflow.app.ui.theme.SleepFlowTheme

@Composable
fun CalculationResultsScreen(
    option: SleepCycleOption,
    use24Hour: Boolean,
    onBack: () -> Unit,
    onSetAlarm: (SleepCycleOption) -> Unit
) {
    val colors = SleepFlowTheme.colors
    val durationText = SleepCycleCalculator.formatDuration(option.totalSleepMinutes)
    val bedtimeText = SleepCycleCalculator.formatTime(option.bedtime, use24Hour)
    val onsetText = SleepCycleCalculator.formatTime(option.sleepOnset, use24Hour)
    val wakeText = SleepCycleCalculator.formatTime(option.wakeUpTime, use24Hour)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Back",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryPurple,
                modifier = Modifier.clickable(onClick = onBack)
            )
            Text(
                text = "Sleep Plan",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Large Circular Sleep Progress
        PrimaryCard(elevated = true) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularSleepProgress(
                    progress = (option.cycles / 6f).coerceIn(0f, 1f),
                    centerTitle = durationText,
                    centerSubtitle = "${option.cycles} est. cycles",
                    size = 185.dp,
                    strokeWidth = 15.dp
                )

                Text(
                    text = "Wake up at $wakeText",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.accentBlue
                )
                Text(
                    text = option.recommendation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            }
        }

        // Horizontal Sleep Timeline
        SectionHeader(title = "Estimated Sleep Timeline")
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HorizontalCycleTimeline(cycles = option.cycles)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TimelineStat(label = "BEDTIME", value = bedtimeText)
                    TimelineStat(label = "EST. ONSET", value = onsetText)
                    TimelineStat(label = "WAKE UP", value = wakeText)
                }
            }
        }

        GradientButton(
            text = "Set Alarm for $wakeText",
            onClick = { onSetAlarm(option) }
        )

        Text(
            text = "Illustrative estimate only: 90-minute cycles vary naturally between individuals and throughout the night. This does not measure actual light or deep sleep.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText
        )
    }
}

@Composable
private fun HorizontalCycleTimeline(cycles: Int) {
    val colors = SleepFlowTheme.colors
    val palette = listOf(
        colors.primaryPurple,
        colors.accentBlue,
        colors.secondaryPurple,
        colors.success
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val gap = 6.dp.toPx()
        val segmentWidth = (size.width - gap * (cycles - 1)) / cycles
        for (i in 0 until cycles) {
            drawRoundRect(
                color = palette[i % palette.size],
                topLeft = Offset(i * (segmentWidth + gap), 0f),
                size = Size(segmentWidth, size.height),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
        }
    }
}

@Composable
private fun TimelineStat(label: String, value: String) {
    val colors = SleepFlowTheme.colors
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.secondaryText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.primaryText
        )
    }
}
