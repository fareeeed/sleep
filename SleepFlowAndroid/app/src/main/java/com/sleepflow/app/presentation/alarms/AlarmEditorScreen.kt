package com.sleepflow.app.presentation.alarms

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepflow.app.data.local.entity.AlarmEntity
import com.sleepflow.app.ui.components.CustomToggle
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.theme.SleepFlowTheme

private val DAYS = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
private val SNOOZE_OPTIONS = listOf(5, 9, 10, 15)
private val SOUND_OPTIONS = listOf("default" to "System Alarm", "gentle" to "Gentle Chime")

@Composable
fun AlarmEditorScreen(
    existingAlarm: AlarmEntity? = null,
    use24Hour: Boolean = true,
    onCancel: () -> Unit,
    onSave: (AlarmEntity) -> Unit
) {
    val colors = SleepFlowTheme.colors

    var hour by remember { mutableIntStateOf(existingAlarm?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(existingAlarm?.minute ?: 0) }
    var label by remember { mutableStateOf(existingAlarm?.label ?: "SleepFlow Alarm") }
    var repeatDays by remember { mutableStateOf(existingAlarm?.repeatDays ?: emptyList()) }
    var soundUri by remember { mutableStateOf(existingAlarm?.soundUri ?: "default") }
    var vibrationEnabled by remember { mutableStateOf(existingAlarm?.vibrationEnabled ?: true) }
    var snoozeDuration by remember { mutableIntStateOf(existingAlarm?.snoozeDuration ?: 9) }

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
                text = "Cancel",
                style = MaterialTheme.typography.titleMedium,
                color = colors.secondaryText,
                modifier = Modifier.clickable(onClick = onCancel)
            )
            Text(
                text = if (existingAlarm == null) "Add Alarm" else "Edit Alarm",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Time Picker Card
        PrimaryCard(elevated = true) {
            val displayHour = if (use24Hour) hour else if (hour % 12 == 0) 12 else hour % 12
            val period = if (hour >= 12) "PM" else "AM"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "▲",
                        color = colors.primaryPurple,
                        modifier = Modifier
                            .clickable { hour = (hour + 1) % 24 }
                            .padding(8.dp)
                    )
                    Text(
                        text = displayHour.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp),
                        color = colors.primaryText
                    )
                    Text(
                        text = "▼",
                        color = colors.primaryPurple,
                        modifier = Modifier
                            .clickable { hour = (hour - 1 + 24) % 24 }
                            .padding(8.dp)
                    )
                }
                Text(
                    text = " : ",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp),
                    color = colors.primaryPurple
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "▲",
                        color = colors.primaryPurple,
                        modifier = Modifier
                            .clickable { minute = (minute + 5) % 60 }
                            .padding(8.dp)
                    )
                    Text(
                        text = minute.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp),
                        color = colors.primaryText
                    )
                    Text(
                        text = "▼",
                        color = colors.primaryPurple,
                        modifier = Modifier
                            .clickable { minute = (minute - 5 + 60) % 60 }
                            .padding(8.dp)
                    )
                }
                if (!use24Hour) {
                    Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                    Text(
                        text = period,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryPurple,
                        modifier = Modifier
                            .clickable { hour = (hour + 12) % 24 }
                            .padding(8.dp)
                    )
                }
            }
        }

        // Label
        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Alarm Label") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Repeat Days
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Repeat Days",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DAYS.forEach { (dayInt, letter) ->
                        val selected = dayInt in repeatDays
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (selected) colors.primaryPurple else colors.elevatedCard)
                                .clickable {
                                    repeatDays = if (selected) {
                                        repeatDays - dayInt
                                    } else {
                                        (repeatDays + dayInt).sorted()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Color.White else colors.secondaryText
                            )
                        }
                    }
                }
            }
        }

        // Sound, Vibration & Snooze
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vibration",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText
                    )
                    CustomToggle(
                        checked = vibrationEnabled,
                        onCheckedChange = { vibrationEnabled = it }
                    )
                }

                Text(
                    text = "Alarm Sound",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SOUND_OPTIONS.forEach { (id, title) ->
                        val selected = soundUri == id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) colors.primaryPurple else colors.elevatedCard)
                                .clickable { soundUri = id }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else colors.secondaryText
                            )
                        }
                    }
                }

                Text(
                    text = "Snooze Duration",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SNOOZE_OPTIONS.forEach { mins ->
                        val selected = snoozeDuration == mins
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) colors.primaryPurple else colors.elevatedCard)
                                .clickable { snoozeDuration = mins }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else colors.secondaryText
                            )
                        }
                    }
                }
            }
        }

        GradientButton(
            text = "Save Alarm",
            onClick = {
                onSave(
                    AlarmEntity(
                        id = existingAlarm?.id ?: 0L,
                        hour = hour,
                        minute = minute,
                        label = label.trim().ifBlank { "SleepFlow Alarm" },
                        repeatDays = repeatDays,
                        soundUri = soundUri,
                        vibrationEnabled = vibrationEnabled,
                        snoozeDuration = snoozeDuration,
                        isEnabled = true
                    )
                )
            }
        )
    }
}
