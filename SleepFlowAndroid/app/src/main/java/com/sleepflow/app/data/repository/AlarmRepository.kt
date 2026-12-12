package com.sleepflow.app.data.repository

import com.sleepflow.app.data.local.AlarmDao
import com.sleepflow.app.data.local.entity.AlarmEntity
import kotlinx.coroutines.flow.Flow

class AlarmRepository(private val alarmDao: AlarmDao) {
    fun observeAlarms(): Flow<List<AlarmEntity>> = alarmDao.observeAll()

    fun observeNextEnabledAlarm(): Flow<AlarmEntity?> = alarmDao.observeNextEnabled()

    suspend fun getAlarmById(id: Long): AlarmEntity? = alarmDao.getById(id)

    suspend fun saveAlarm(alarm: AlarmEntity): Long = alarmDao.upsert(alarm)

    suspend fun setAlarmEnabled(id: Long, enabled: Boolean) = alarmDao.updateEnabled(id, enabled)

    suspend fun deleteAlarm(id: Long) = alarmDao.deleteById(id)
}
