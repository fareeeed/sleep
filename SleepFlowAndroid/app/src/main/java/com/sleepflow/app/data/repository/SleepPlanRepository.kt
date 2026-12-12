package com.sleepflow.app.data.repository

import com.sleepflow.app.data.local.SleepPlanDao
import com.sleepflow.app.data.local.entity.SleepPlanEntity
import kotlinx.coroutines.flow.Flow

class SleepPlanRepository(private val sleepPlanDao: SleepPlanDao) {
    fun observeSleepPlans(): Flow<List<SleepPlanEntity>> = sleepPlanDao.observeAll()

    fun observeLatestSleepPlan(): Flow<SleepPlanEntity?> = sleepPlanDao.observeLatest()

    suspend fun saveSleepPlan(plan: SleepPlanEntity): Long = sleepPlanDao.insert(plan)

    suspend fun clearAll() = sleepPlanDao.deleteAll()
}
