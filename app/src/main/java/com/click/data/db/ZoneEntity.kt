package com.click.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Pinned zone. zoneId is a java.time ZoneId id ("Europe/Berlin").
 * sortOrder is dense (0..n); repository rewrites it on every move —
 * lists are tiny, one transaction, no partial states.
 */
@Entity(
    tableName = "zones",
    indices = [Index(value = ["zoneId"], unique = true)],
)
data class ZoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val zoneId: String,
    val label: String = "",
    val sortOrder: Int = 0,
)

@Dao
interface ZoneDao {
    @Query("SELECT * FROM zones ORDER BY sortOrder, id")
    fun observeOrdered(): Flow<List<ZoneEntity>>

    @Query("SELECT * FROM zones ORDER BY sortOrder, id")
    suspend fun getOrdered(): List<ZoneEntity>

    @Query("SELECT * FROM zones WHERE zoneId = :zoneId LIMIT 1")
    suspend fun getByZoneId(zoneId: String): ZoneEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM zones")
    suspend fun maxSortOrder(): Int

    @Insert
    suspend fun insert(zone: ZoneEntity): Long

    @Update
    suspend fun update(zone: ZoneEntity)

    @Delete
    suspend fun delete(zone: ZoneEntity)

    @Query("DELETE FROM zones WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun rewriteOrder(ordered: List<ZoneEntity>) {
        ordered.forEachIndexed { index, zone ->
            if (zone.sortOrder != index) update(zone.copy(sortOrder = index))
        }
    }
}
