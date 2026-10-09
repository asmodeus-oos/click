package com.click.data.clock

import com.click.data.db.ZoneDao
import com.click.data.db.ZoneEntity
import kotlinx.coroutines.flow.Flow
import java.time.ZoneId
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pinned zones. Home zone is never stored — it is always the device zone
 * right now (timezone changes apply within one tick, no migration needed).
 */
@Singleton
class ClockRepository @Inject constructor(
    private val dao: ZoneDao,
) {
    val zones: Flow<List<ZoneEntity>> = dao.observeOrdered()

    fun homeZoneId(): String = TimeZone.getDefault().toZoneId().id

    suspend fun addZone(zoneId: String, label: String = "") {
        val id = try {
            ZoneId.of(zoneId).id
        } catch (_: Exception) {
            return // invalid input never reaches the database
        }
        if (dao.getByZoneId(id) != null) return // dedupe: pinning twice is a no-op
        dao.insert(ZoneEntity(zoneId = id, label = label, sortOrder = dao.maxSortOrder() + 1))
    }

    suspend fun removeZone(id: Long) {
        dao.deleteById(id)
    }

    /** Move row from [fromIndex] to [toIndex] in the current order. */
    suspend fun moveZone(fromIndex: Int, toIndex: Int) {
        val ordered = dao.getOrdered().toMutableList()
        if (fromIndex !in ordered.indices || toIndex !in ordered.indices) return
        if (fromIndex == toIndex) return
        val row = ordered.removeAt(fromIndex)
        ordered.add(toIndex, row)
        dao.rewriteOrder(ordered)
    }
}
