package com.sleepflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val hour: Int,
    val minute: Int,
    val label: String,
    val repeatDays: List<Int> = emptyList(),
    val soundUri: String = "default",
    val vibrationEnabled: Boolean = true,
    val snoozeDuration: Int = 9,
    val isEnabled: Boolean = true
)
