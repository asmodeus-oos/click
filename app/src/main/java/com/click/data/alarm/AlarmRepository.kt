package com.click.data.alarm

import com.click.data.db.AlarmDao
import com.click.data.db.AlarmEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/** Alarm CRUD. Scheduling lives in AlarmScheduler (platform correctness). */
@Singleton
class AlarmRepository @Inject constructor(
    private val dao: AlarmDao,
) {
    val alarms: Flow<List<AlarmEntity>> = dao.observeAll()

    suspend fun get(id: Long): AlarmEntity? = dao.getById(id)

    suspend fun add(alarm: AlarmEntity): Long = dao.insert(alarm)

    suspend fun update(alarm: AlarmEntity) = dao.update(alarm)

    suspend fun delete(alarm: AlarmEntity) = dao.delete(alarm)

    suspend fun setEnabled(alarm: AlarmEntity, enabled: Boolean) {
        dao.update(alarm.copy(enabled = enabled))
    }

    suspend fun duplicate(alarm: AlarmEntity): Long =
        dao.insert(alarm.copy(id = 0L))

    suspend fun enabled(): List<AlarmEntity> = dao.getEnabled()
}
