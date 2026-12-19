package ir.salehi.payam.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SpamBlocklistDao {
    @Query("SELECT * FROM spam_blocklist ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<SpamBlocklistEntity>>

    @Query("SELECT * FROM spam_blocklist ORDER BY createdAtMillis DESC")
    suspend fun getAllOnce(): List<SpamBlocklistEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: SpamBlocklistEntity): Long

    @Query("DELETE FROM spam_blocklist WHERE id = :id")
    suspend fun deleteById(id: Long)
}