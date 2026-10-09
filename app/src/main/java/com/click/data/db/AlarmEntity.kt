package com.click.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Alarm row. v3 adds per-alarm behavior (Phase 5); v1 fields unchanged.
 *
 * - daysBitmask: Monday-fixed bits (Mon=0x01 … Sun=0x40), 0 = one-shot.
 * - snoozeMinutes: <=0 disables snooze. maxSnoozes < 0 = unlimited.
 * - challenge: "none" | "math_easy" | "math_normal" | "math_hard".
 * - vibration: "off" | "short" | "standard" | "long".
 * - themeVariant: "auto" | "amber" | "indigo" | "crimson".
 * - volumeRampSec: 0 = full volume immediately.
 */
@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val hour: Int,
    val minute: Int,
    val daysBitmask: Int = 0,
    val label: String = "",
    val enabled: Boolean = true,
    val ringtoneUri: String? = null,
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 10,
    val createdAt: Long = System.currentTimeMillis(),
    val volumeRampSec: Int = 0,
    val vibration: String = "standard",
    val maxSnoozes: Int = -1,
    val challenge: String = "none",
    val themeVariant: String = "auto",
)

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour, minute, id")
    fun observeAll(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE id = :id")
    suspend fun getById(id: Long): AlarmEntity?

    @Insert
    suspend fun insert(alarm: AlarmEntity): Long

    @Update
    suspend fun update(alarm: AlarmEntity)

    @Delete
    suspend fun delete(alarm: AlarmEntity)

    @Query("SELECT * FROM alarms WHERE enabled = 1")
    suspend fun getEnabled(): List<AlarmEntity>
}
