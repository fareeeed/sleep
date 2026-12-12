package com.sleepflow.app.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_ALARM_TRIGGER) return

        val serviceIntent = Intent(context, AlarmForegroundService::class.java).apply {
            action = AlarmForegroundService.ACTION_START
            putExtras(intent)
        }
        context.startForegroundService(serviceIntent)
    }

    companion object {
        const val ACTION_ALARM_TRIGGER = "com.sleepflow.app.ACTION_ALARM_TRIGGER"
    }
}
