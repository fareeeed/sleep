package com.sleepflow.app.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sleepflow.app.SleepFlowApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )
        if (intent.action !in validActions) return

        val pendingResult = goAsync()
        val app = context.applicationContext as SleepFlowApplication
        val scheduler = app.container.alarmScheduler

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val alarms = app.container.alarmRepository.observeAlarms().first()
                alarms.filter { it.isEnabled }.forEach { alarm ->
                    scheduler.scheduleAlarm(alarm)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
