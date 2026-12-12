package com.sleepflow.app.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.sleepflow.app.MainActivity
import com.sleepflow.app.data.local.entity.AlarmEntity
import com.sleepflow.app.domain.calculator.NextAlarmResolver

sealed class ScheduleResult {
    data class ExactScheduled(val triggerAtMillis: Long) : ScheduleResult()
    data class InexactFallback(val triggerAtMillis: Long) : ScheduleResult()
    data object Cancelled : ScheduleResult()
}

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleAlarm(alarm: AlarmEntity): ScheduleResult {
        if (!alarm.isEnabled) {
            cancelAlarm(alarm.id)
            return ScheduleResult.Cancelled
        }

        val triggerAtMillis = NextAlarmResolver.nextTriggerMillis(
            hour = alarm.hour,
            minute = alarm.minute,
            repeatDays = alarm.repeatDays
        )

        val pendingIntent = buildAlarmPendingIntent(
            requestCode = alarm.id.toInt(),
            alarmId = alarm.id,
            label = alarm.label,
            soundUri = alarm.soundUri,
            vibrationEnabled = alarm.vibrationEnabled,
            snoozeDuration = alarm.snoozeDuration
        )

        return if (canScheduleExactAlarms()) {
            val showIntent = PendingIntent.getActivity(
                context,
                alarm.id.toInt(),
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                pendingIntent
            )
            ScheduleResult.ExactScheduled(triggerAtMillis)
        } else {
            // Honest fallback when SCHEDULE_EXACT_ALARM is denied on Android 12+
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            ScheduleResult.InexactFallback(triggerAtMillis)
        }
    }

    fun scheduleSnooze(
        alarmId: Long,
        label: String,
        soundUri: String,
        vibrationEnabled: Boolean,
        snoozeMinutes: Int
    ): ScheduleResult {
        val triggerAtMillis = System.currentTimeMillis() + snoozeMinutes * 60_000L
        val pendingIntent = buildAlarmPendingIntent(
            requestCode = alarmId.toInt() + SNOOZE_REQUEST_OFFSET,
            alarmId = alarmId,
            label = "$label (Snoozed)",
            soundUri = soundUri,
            vibrationEnabled = vibrationEnabled,
            snoozeDuration = snoozeMinutes
        )

        return if (canScheduleExactAlarms()) {
            val showIntent = PendingIntent.getActivity(
                context,
                alarmId.toInt(),
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                pendingIntent
            )
            ScheduleResult.ExactScheduled(triggerAtMillis)
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            ScheduleResult.InexactFallback(triggerAtMillis)
        }
    }

    fun cancelAlarm(alarmId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun buildAlarmPendingIntent(
        requestCode: Int,
        alarmId: Long,
        label: String,
        soundUri: String,
        vibrationEnabled: Boolean,
        snoozeDuration: Int
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM_TRIGGER
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_LABEL, label)
            putExtra(EXTRA_SOUND_URI, soundUri)
            putExtra(EXTRA_VIBRATION, vibrationEnabled)
            putExtra(EXTRA_SNOOZE_MINUTES, snoozeDuration)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_LABEL = "extra_label"
        const val EXTRA_SOUND_URI = "extra_sound_uri"
        const val EXTRA_VIBRATION = "extra_vibration"
        const val EXTRA_SNOOZE_MINUTES = "extra_snooze_minutes"
        private const val SNOOZE_REQUEST_OFFSET = 100_000
    }
}
