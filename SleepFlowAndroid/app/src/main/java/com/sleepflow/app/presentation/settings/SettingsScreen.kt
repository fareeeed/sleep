package com.sleepflow.app.presentation.settings

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepflow.app.domain.model.UserPreferences
import com.sleepflow.app.ui.components.CustomToggle
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SectionHeader
import com.sleepflow.app.ui.theme.SleepFlowTheme

private val LATENCY_OPTIONS = listOf(10, 15, 20, 30)
private val CYCLE_OPTIONS = listOf(80, 90, 100)
private val PREFERRED_CYCLES = listOf(4, 5, 6)
private val SNOOZE_OPTIONS = listOf(5, 9, 10, 15)
private val SOUND_OPTIONS = listOf("default" to "System Alarm", "gentle" to "Gentle Chime")

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onDarkThemeChange: (Boolean) -> Unit,
    onLatencyChange: (Int) -> Unit,
    onCycleDurationChange: (Int) -> Unit,
    onPreferredCyclesChange: (Int) -> Unit,
    onSoundChange: (String) -> Unit,
    onSnoozeChange: (Int) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    on24HourChange: (Boolean) -> Unit
) {
    val colors = SleepFlowTheme.colors
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SectionHeader(title = "Settings")

        // APPEARANCE
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "APPEARANCE",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
                ToggleRow(
                    title = "Dark Mode",
                    subtitle = if (preferences.isDarkTheme) "Nighttime theme active" else "Light theme active",
                    checked = preferences.isDarkTheme,
                    onCheckedChange = onDarkThemeChange
                )
            }
        }

        // SLEEP PREFERENCES
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "SLEEP PREFERENCES",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )

                Text(
                    text = "Default sleep latency: ${preferences.sleepLatencyMinutes} min",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                ChipRow(
                    options = LATENCY_OPTIONS.map { it to "${it}m" },
                    selectedValue = preferences.sleepLatencyMinutes,
                    onSelect = onLatencyChange
                )

                Text(
                    text = "Sleep cycle duration: ${preferences.cycleDurationMinutes} min",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                ChipRow(
                    options = CYCLE_OPTIONS.map { it to "${it}m" },
                    selectedValue = preferences.cycleDurationMinutes,
                    onSelect = onCycleDurationChange
                )

                Text(
                    text = "Preferred sleep duration: ${preferences.preferredCycles} cycles",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                ChipRow(
                    options = PREFERRED_CYCLES.map { it to "${it} cyc" },
                    selectedValue = preferences.preferredCycles,
                    onSelect = onPreferredCyclesChange
                )
            }
        }

        // ALARM SETTINGS
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ALARM SETTINGS",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )

                Text(
                    text = "Default alarm sound",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SOUND_OPTIONS.forEach { (id, label) ->
                        val selected = preferences.defaultAlarmSoundUri == id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) colors.primaryPurple else colors.elevatedCard)
                                .clickable { onSoundChange(id) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else colors.secondaryText
                            )
                        }
                    }
                }

                Text(
                    text = "Snooze duration: ${preferences.snoozeDurationMinutes} min",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                ChipRow(
                    options = SNOOZE_OPTIONS.map { it to "${it}m" },
                    selectedValue = preferences.snoozeDurationMinutes,
                    onSelect = onSnoozeChange
                )

                ToggleRow(
                    title = "Vibration",
                    subtitle = "Vibrate when alarms ring",
                    checked = preferences.vibrationEnabled,
                    onCheckedChange = onVibrationChange
                )
            }
        }

        // GENERAL
        PrimaryCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "GENERAL",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )

                ToggleRow(
                    title = "24-Hour Format",
                    subtitle = "Use 24h instead of 12h AM/PM",
                    checked = preferences.use24HourFormat,
                    onCheckedChange = on24HourChange
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            context.startActivity(intent)
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notification Permissions",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primaryText
                    )
                    Text(
                        text = "System Settings →",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryPurple
                    )
                }

                Text(
                    text = "About SleepFlow",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                Text(
                    text = "SleepFlow helps you plan sleep schedules using ~90-minute cycle estimates. Sleep cycles vary naturally; calculations are estimates, not medical advice.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )

                Text(
                    text = "Privacy Policy",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryText
                )
                Text(
                    text = "All alarms, sleep plans, and preferences are stored locally on your device. No account or cloud sync is required.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )

                Text(
                    text = "App Version: 1.0.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = SleepFlowTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primaryText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText
            )
        }
        CustomToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ChipRow(
    options: List<Pair<Int, String>>,
    selectedValue: Int,
    onSelect: (Int) -> Unit
) {
    val colors = SleepFlowTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val selected = value == selectedValue
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) colors.primaryPurple else colors.elevatedCard)
                    .clickable { onSelect(value) }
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
    }
}
