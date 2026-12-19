package ir.salehi.payam.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ScheduledSmsDao {
    @Query(
        """
        SELECT * FROM scheduled_sms
        WHERE status = 'PENDING' AND scheduledAtMillis <= :nowMillis
        ORDER BY scheduledAtMillis ASC
        """
    )
    suspend fun getDuePending(nowMillis: Long): List<ScheduledSmsEntity>

    @Query("SELECT * FROM scheduled_sms WHERE id = :id")
    suspend fun getById(id: Long): ScheduledSmsEntity?

    @Query(
        """
        SELECT * FROM scheduled_sms
        WHERE status = 'PENDING'
        ORDER BY scheduledAtMillis ASC
        LIMIT 1
        """
    )
    suspend fun getNextPending(): ScheduledSmsEntity?

    @Insert
    suspend fun insert(item: ScheduledSmsEntity): Long

    @Update
    suspend fun update(item: ScheduledSmsEntity)

    @Query("UPDATE scheduled_sms SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: String)
}