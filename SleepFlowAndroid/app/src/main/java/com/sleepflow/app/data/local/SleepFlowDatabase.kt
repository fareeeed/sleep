package com.sleepflow.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sleepflow.app.data.local.entity.AlarmEntity
import com.sleepflow.app.data.local.entity.SleepPlanEntity

@Database(
    entities = [AlarmEntity::class, SleepPlanEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SleepFlowDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun sleepPlanDao(): SleepPlanDao

    companion object {
        @Volatile
        private var INSTANCE: SleepFlowDatabase? = null

        fun getInstance(context: Context): SleepFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SleepFlowDatabase::class.java,
                    "sleepflow_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
