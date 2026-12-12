package com.sleepflow.app.presentation.home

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepflow.app.ui.components.CircularSleepProgress
import com.sleepflow.app.ui.components.CustomTimeDisplay
import com.sleepflow.app.ui.components.CustomToggle
import com.sleepflow.app.ui.components.EmptyState
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SectionHeader
import com.sleepflow.app.ui.theme.SleepFlowTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HomeUiState(
    val nextAlarmTime: String? = null,
    val nextAlarmPeriod: String? = null,
    val nextAlarmEnabled: Boolean = false,
    val plannedSleepDuration: String? = null,
    val plannedBedtime: String? = null,
    val plannedCycles: Int = 0
)

@Composable
fun HomeScreen(
    uiState: HomeUiState = HomeUiState(),
    onPlanSleepClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onToggleAlarm: (Boolean) -> Unit = {}
) {
    val colors = SleepFlowTheme.colors
    val greeting = rememberGreeting()
    val dateText = LocalDate.now().format(
        DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header: Greeting + Date + Settings Shortcut
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = dateText.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.primaryText
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.cardBackground)
                    .clickable(onClick = onSettingsClick),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚙️")
            }
        }

        // Next Alarm Card or Empty State
        SectionHeader(title = "Next Alarm")
        if (uiState.nextAlarmTime != null) {
            PrimaryCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomTimeDisplay(
                        timeText = uiState.nextAlarmTime,
                        periodText = uiState.nextAlarmPeriod,
                        caption = if (uiState.nextAlarmEnabled) "SCHEDULED" else "PAUSED"
                    )
                    CustomToggle(
                        checked = uiState.nextAlarmEnabled,
                        onCheckedChange = onToggleAlarm
                    )
                }
            }
        } else {
            EmptyState(
                emoji = "⏰",
                title = "No Scheduled Alarm",
                subtitle = "Plan your sleep or add an alarm to see your next wake-up time here."
            )
        }

        // Primary CTA
        GradientButton(
            text = "Plan My Sleep",
            onClick = onPlanSleepClick
        )

        // Today's Plan Section
        SectionHeader(title = "Today's Plan")
        if (uiState.plannedSleepDuration != null && uiState.plannedBedtime != null) {
            PrimaryCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ESTIMATED DURATION",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.secondaryText
                        )
                        Text(
                            text = uiState.plannedSleepDuration,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.accentBlue
                        )
                        Text(
                            text = "Planned bedtime: ${uiState.plannedBedtime}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }

                    CircularSleepProgress(
                        progress = (uiState.plannedCycles / 6f).coerceIn(0f, 1f),
                        centerTitle = "${uiState.plannedCycles}",
                        centerSubtitle = "cycles",
                        size = 110.dp,
                        strokeWidth = 10.dp
                    )
                }
            }
        } else {
            EmptyState(
                emoji = "🌙",
                title = "No Sleep Plan Yet",
                subtitle = "Use the Sleep Calculator to estimate your bedtime and sleep cycles for tonight.",
                actionText = "Open Calculator",
                onActionClick = onPlanSleepClick
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

private fun rememberGreeting(): String {
    val hour = LocalTime.now().hour
    return when {
        hour < 5 -> "Rest well tonight"
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        hour < 21 -> "Good evening"
        else -> "Wind down for sleep"
    }
}
