package com.sleepflow.app.presentation.alarms

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.sleepflow.app.data.local.entity.AlarmEntity
import com.sleepflow.app.ui.components.CustomTimeDisplay
import com.sleepflow.app.ui.components.CustomToggle
import com.sleepflow.app.ui.components.EmptyState
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SectionHeader
import com.sleepflow.app.ui.theme.SleepFlowTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DAY_NAMES = mapOf(
    1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun"
)

@Composable
fun AlarmsScreen(
    uiState: AlarmsUiState,
    onAddAlarm: () -> Unit,
    onEditAlarm: (AlarmEntity) -> Unit,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onDeleteAlarm: (Long) -> Unit
) {
    val colors = SleepFlowTheme.colors
    val context = LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Alarms",
            actionText = "+ Add Alarm",
            onActionClick = onAddAlarm
        )

        // Android 13+ Notification Permission Rationale
        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PrimaryCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Allow Alarm Notifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.accentBlue
                    )
                    Text(
                        text = "SleepFlow needs notification permission to display full-screen alarm controls when your alarm rings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                    GradientButton(
                        text = "Grant Notification Access",
                        onClick = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                    )
                }
            }
        }

        // Android 12+ Exact Alarm Permission Rationale
        if (!uiState.canScheduleExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PrimaryCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Exact Alarm Permission Needed",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryPurple
                    )
                    Text(
                        text = "Without exact alarm access, Android may delay alarms to save battery. Grant 'Alarms & reminders' access for on-time wake-ups.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                    GradientButton(
                        text = "Open Alarm Settings",
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            )
                        }
                    )
                }
            }
        }

        if (uiState.scheduleNotice != null) {
            Text(
                text = uiState.scheduleNotice,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.accentBlue
            )
        }

        if (uiState.alarms.isEmpty()) {
            EmptyState(
                emoji = "⏰",
                title = "No Alarms Yet",
                subtitle = "Create a custom alarm or pick a wake-up window in the Sleep Calculator.",
                actionText = "Create First Alarm",
                onActionClick = onAddAlarm
            )
        } else {
            uiState.alarms.forEach { alarm ->
                AlarmRowCard(
                    alarm = alarm,
                    use24Hour = uiState.use24Hour,
                    onClick = { onEditAlarm(alarm) },
                    onToggle = { enabled -> onToggleAlarm(alarm, enabled) },
                    onDelete = { onDeleteAlarm(alarm.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun AlarmRowCard(
    alarm: AlarmEntity,
    use24Hour: Boolean,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val colors = SleepFlowTheme.colors
    val lt = LocalTime.of(alarm.hour, alarm.minute)
    val pattern = if (use24Hour) "HH:mm" else "h:mm"
    val timeText = lt.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    val periodText = if (use24Hour) null else if (alarm.hour >= 12) "PM" else "AM"

    val repeatText = when {
        alarm.repeatDays.isEmpty() -> "Once"
        alarm.repeatDays.size == 7 -> "Every day"
        else -> alarm.repeatDays.mapNotNull { DAY_NAMES[it] }.joinToString(", ")
    }

    PrimaryCard(
        modifier = Modifier.clickable(onClick = onClick),
        elevated = alarm.isEnabled
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CustomTimeDisplay(
                    timeText = timeText,
                    periodText = periodText
                )
                Text(
                    text = alarm.label.ifBlank { "SleepFlow Alarm" },
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                Text(
                    text = "$repeatText • Snooze ${alarm.snoozeDuration}m",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomToggle(
                    checked = alarm.isEnabled,
                    onCheckedChange = onToggle
                )
                Text(
                    text = "Delete",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText,
                    modifier = Modifier.clickable(onClick = onDelete)
                )
            }
        }
    }
}
