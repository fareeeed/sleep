package com.sleepflow.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sleepflow.app.data.local.entity.SleepPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepPlanDao {
    @Query("SELECT * FROM sleep_plans ORDER BY creationDate DESC")
    fun observeAll(): Flow<List<SleepPlanEntity>>

    @Query("SELECT * FROM sleep_plans ORDER BY creationDate DESC LIMIT 1")
    fun observeLatest(): Flow<SleepPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plan: SleepPlanEntity): Long

    @Query("DELETE FROM sleep_plans")
    suspend fun deleteAll()
}
