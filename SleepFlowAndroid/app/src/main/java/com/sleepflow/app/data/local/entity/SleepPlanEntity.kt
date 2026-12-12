package com.sleepflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_plans")
data class SleepPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val bedtime: Long,
    val estimatedSleepOnset: Long,
    val wakeUpTime: Long,
    val estimatedCycles: Int,
    val estimatedSleepDuration: Int,
    val creationDate: Long
)
