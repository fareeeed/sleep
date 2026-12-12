package com.sleepflow.app.alarms

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.sleepflow.app.SleepFlowApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmForegroundService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                val label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "SleepFlow Alarm"
                val soundUri = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_URI) ?: "default"
                val vibration = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATION, true)
                val snoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 9)

                val notification = AlarmNotificationHelper.buildRingingNotification(
                    context = this,
                    alarmId = alarmId,
                    label = label,
                    soundUri = soundUri,
                    vibrationEnabled = vibration,
                    snoozeMinutes = snoozeMinutes
                )
                startForeground(AlarmNotificationHelper.NOTIFICATION_ID, notification)
                startPlayback(soundUri)
                if (vibration) startVibration()
            }

            ACTION_STOP -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                handleStopOrReschedule(alarmId)
                stopSelfCleanly()
            }

            ACTION_SNOOZE -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                val label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "SleepFlow Alarm"
                val soundUri = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_URI) ?: "default"
                val vibration = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATION, true)
                val snoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 9)

                val app = applicationContext as SleepFlowApplication
                app.container.alarmScheduler.scheduleSnooze(
                    alarmId = alarmId,
                    label = label,
                    soundUri = soundUri,
                    vibrationEnabled = vibration,
                    snoozeMinutes = snoozeMinutes
                )
                stopSelfCleanly()
            }
        }
        return START_NOT_STICKY
    }

    private fun handleStopOrReschedule(alarmId: Long) {
        if (alarmId <= 0L) return
        val app = applicationContext as SleepFlowApplication
        CoroutineScope(Dispatchers.IO).launch {
            val alarm = app.container.alarmRepository.getAlarmById(alarmId) ?: return@launch
            if (alarm.repeatDays.isEmpty()) {
                app.container.alarmRepository.setAlarmEnabled(alarmId, false)
            } else {
                app.container.alarmScheduler.scheduleAlarm(alarm)
            }
        }
    }

    private fun startPlayback(soundUriString: String) {
        stopPlayback()
        val uri = if (soundUriString == "default" || soundUriString.isBlank()) {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        } else {
            Uri.parse(soundUriString)
        }

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {
            // Fallback silently if URI cannot be opened
        }
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 500, 400, 500)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun stopPlayback() {
        mediaPlayer?.run {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
    }

    private fun stopSelfCleanly() {
        stopPlayback()
        vibrator?.cancel()
        vibrator = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopPlayback()
        vibrator?.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.sleepflow.app.ALARM_START"
        const val ACTION_STOP = "com.sleepflow.app.ALARM_STOP"
        const val ACTION_SNOOZE = "com.sleepflow.app.ALARM_SNOOZE"
    }
}
