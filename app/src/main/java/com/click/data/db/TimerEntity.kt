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
 * Timer row. All timekeeping is monotonic (elapsedRealtime):
 * - RUNNING: remaining = endElapsed - nowElapsed (<=0 means expired).
 * - PAUSED:  remaining = remainingMillis.
 * - EXPIRED: finished, awaiting acknowledgement.
 * plus wallEndMillis to rebase across reboots (elapsedRealtime resets).
 */
@Entity(tableName = "timers")
data class TimerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String = "",
    val totalMillis: Long = 0L,
    val remainingMillis: Long = 0L,
    val state: String = "PAUSED",
    val endElapsedRealtime: Long = 0L,
    val wallEndMillis: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val RUNNING = "RUNNING"
        const val PAUSED = "PAUSED"
        const val EXPIRED = "EXPIRED"
    }
}

@Dao
interface TimerDao {
    @Query("SELECT * FROM timers ORDER BY id")
    fun observeAll(): Flow<List<TimerEntity>>

    @Query("SELECT * FROM timers WHERE id = :id")
    suspend fun getById(id: Long): TimerEntity?

    @Insert
    suspend fun insert(timer: TimerEntity): Long

    @Update
    suspend fun update(timer: TimerEntity)

    @Delete
    suspend fun delete(timer: TimerEntity)

    @Query("SELECT * FROM timers WHERE state = 'RUNNING'")
    suspend fun getRunning(): List<TimerEntity>
}
