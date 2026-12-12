package com.sleepflow.app.di

import android.content.Context
import com.sleepflow.app.alarms.AlarmScheduler
import com.sleepflow.app.data.datastore.UserPreferencesDataStore
import com.sleepflow.app.data.local.SleepFlowDatabase
import com.sleepflow.app.data.repository.AlarmRepository
import com.sleepflow.app.data.repository.PreferencesRepository
import com.sleepflow.app.data.repository.SleepPlanRepository

class AppContainer(context: Context) {
    private val database = SleepFlowDatabase.getInstance(context)
    private val preferencesDataStore = UserPreferencesDataStore(context)

    val alarmRepository = AlarmRepository(database.alarmDao())
    val sleepPlanRepository = SleepPlanRepository(database.sleepPlanDao())
    val preferencesRepository = PreferencesRepository(preferencesDataStore)
    val alarmScheduler = AlarmScheduler(context.applicationContext)
}
