package com.click.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Stopwatch state (single row, id 0) + laps. All deltas derive from
 * elapsedRealtime (monotonic — wall-clock edits never corrupt a run).
 */
@Entity(tableName = "stopwatch_state")
data class StopwatchStateEntity(
    @PrimaryKey val id: Int = 0,
    val accumulatedMillis: Long = 0L,
    val running: Boolean = false,
    val startElapsedRealtime: Long = 0L,
)

@Entity(tableName = "laps")
data class LapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val lapNumber: Int = 0,
    val lapMillis: Long = 0L,
    val totalMillis: Long = 0L,
)

@Dao
interface StopwatchDao {
    @Query("SELECT * FROM stopwatch_state WHERE id = 0")
    suspend fun getState(): StopwatchStateEntity?

    @Query("SELECT * FROM stopwatch_state WHERE id = 0")
    fun observeState(): Flow<StopwatchStateEntity?>

    @Insert
    suspend fun insertState(state: StopwatchStateEntity)

    @Update
    suspend fun updateState(state: StopwatchStateEntity)

    @Query("SELECT * FROM laps ORDER BY lapNumber")
    fun observeLaps(): Flow<List<LapEntity>>

    @Query("SELECT * FROM laps ORDER BY lapNumber")
    suspend fun getLaps(): List<LapEntity>

    @Insert
    suspend fun insertLap(lap: LapEntity)

    @Query("DELETE FROM laps")
    suspend fun clearLaps()

    @Query("SELECT COUNT(*) FROM laps")
    suspend fun lapCount(): Int
}

const val MAX_LAPS = 999
