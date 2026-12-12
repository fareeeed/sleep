package com.sleepflow.app.data.repository

import com.sleepflow.app.data.local.AlarmDao
import com.sleepflow.app.data.local.entity.AlarmEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlarmRepositoryTest {

    private class FakeAlarmDao : AlarmDao {
        private val items = MutableStateFlow<List<AlarmEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAll(): Flow<List<AlarmEntity>> = items

        override fun observeNextEnabled(): Flow<AlarmEntity?> =
            items.map { list -> list.firstOrNull { it.isEnabled } }

        override suspend fun getById(id: Long): AlarmEntity? =
            items.value.firstOrNull { it.id == id }

        override suspend fun upsert(alarm: AlarmEntity): Long {
            val assignedId = if (alarm.id == 0L) nextId++ else alarm.id
            val entity = alarm.copy(id = assignedId)
            items.value = (items.value.filterNot { it.id == assignedId } + entity)
                .sortedWith(compareBy({ it.hour }, { it.minute }))
            return assignedId
        }

        override suspend fun updateEnabled(id: Long, enabled: Boolean) {
            items.value = items.value.map {
                if (it.id == id) it.copy(isEnabled = enabled) else it
            }
        }

        override suspend fun deleteById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
    }

    @Test
    fun `saveAlarm persists and emits via Flow`() = runTest {
        val repo = AlarmRepository(FakeAlarmDao())
        val id = repo.saveAlarm(AlarmEntity(hour = 6, minute = 45, label = "Wake"))

        val list = repo.observeAlarms().first()
        assertEquals(1, list.size)
        assertEquals(id, list[0].id)
        assertEquals("Wake", list[0].label)
    }

    @Test
    fun `setAlarmEnabled and deleteAlarm update reactive state`() = runTest {
        val repo = AlarmRepository(FakeAlarmDao())
        val id = repo.saveAlarm(AlarmEntity(hour = 7, minute = 0, label = "Morning", isEnabled = true))

        repo.setAlarmEnabled(id, false)
        assertNull(repo.observeNextEnabledAlarm().first())

        repo.deleteAlarm(id)
        assertEquals(0, repo.observeAlarms().first().size)
    }
}
