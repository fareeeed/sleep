package com.sleepflow.app.presentation.ringing

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepflow.app.alarms.AlarmForegroundService
import com.sleepflow.app.alarms.AlarmScheduler
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.SleepFlowBackground
import com.sleepflow.app.ui.theme.SleepFlowTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class AlarmRingingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockscreenFlags()

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "SleepFlow Alarm"
        val soundUri = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_URI) ?: "default"
        val vibration = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATION, true)
        val snoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 9)

        setContent {
            SleepFlowTheme(darkTheme = true) {
                AlarmRingingScreen(
                    label = label,
                    snoozeMinutes = snoozeMinutes,
                    onStop = {
                        val stopIntent = Intent(this, AlarmForegroundService::class.java).apply {
                            action = AlarmForegroundService.ACTION_STOP
                            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                        }
                        startService(stopIntent)
                        finish()
                    },
                    onSnooze = {
                        val snoozeIntent = Intent(this, AlarmForegroundService::class.java).apply {
                            action = AlarmForegroundService.ACTION_SNOOZE
                            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                            putExtra(AlarmScheduler.EXTRA_LABEL, label)
                            putExtra(AlarmScheduler.EXTRA_SOUND_URI, soundUri)
                            putExtra(AlarmScheduler.EXTRA_VIBRATION, vibration)
                            putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
                        }
                        startService(snoozeIntent)
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockscreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }
}

@Composable
private fun AlarmRingingScreen(
    label: String,
    snoozeMinutes: Int,
    onStop: () -> Unit,
    onSnooze: () -> Unit
) {
    val colors = SleepFlowTheme.colors
    val currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

    SleepFlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SLEEPFLOW ALARM",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accentBlue
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.primaryText
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.secondaryText
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Button(
                    onClick = onSnooze,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.elevatedCard,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Snooze ($snoozeMinutes min)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                GradientButton(
                    text = "Stop Alarm",
                    onClick = onStop
                )
            }
        }
    }
}
