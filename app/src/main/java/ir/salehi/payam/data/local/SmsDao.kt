package ir.salehi.payam.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsDao {
    @Query("SELECT * FROM classified_sms ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ClassifiedSmsEntity>>

    @Query("SELECT * FROM classified_sms ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<ClassifiedSmsEntity>

    @Query("SELECT id FROM classified_sms")
    suspend fun getAllIds(): List<Long>

    @Query("SELECT * FROM classified_sms WHERE id = :id")
    suspend fun getById(id: Long): ClassifiedSmsEntity?

    @Query(
        """
        SELECT * FROM classified_sms
        WHERE senderAddress = :senderAddress
          AND body = :body
          AND timestamp BETWEEN :fromTimestamp AND :toTimestamp
        LIMIT 1
        """
    )
    suspend fun findRecentDuplicate(
        senderAddress: String,
        body: String,
        fromTimestamp: Long,
        toTimestamp: Long
    ): ClassifiedSmsEntity?

    @Query(
        """
        SELECT * FROM classified_sms
        WHERE isOutgoing = 0
          AND timestamp BETWEEN :fromTimestamp AND :toTimestamp
        """
    )
    suspend fun getRecentIncoming(
        fromTimestamp: Long,
        toTimestamp: Long
    ): List<ClassifiedSmsEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<ClassifiedSmsEntity>)

    @Upsert
    suspend fun upsert(item: ClassifiedSmsEntity)

    @Upsert
    suspend fun upsertAll(items: List<ClassifiedSmsEntity>)

    @Query("UPDATE classified_sms SET isCouponUsed = :used WHERE id = :id")
    suspend fun setCouponUsed(id: Long, used: Boolean)

    @Query("UPDATE classified_sms SET isRead = 1 WHERE senderAddress = :senderAddress AND isRead = 0")
    suspend fun markThreadAsRead(senderAddress: String)

    @Query("SELECT DISTINCT senderAddress FROM classified_sms")
    suspend fun getDistinctSenders(): List<String>

    @Query("UPDATE classified_sms SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllAsRead(): Int

    @Query("UPDATE classified_sms SET category = :category, classificationSource = 'MANUAL', confidence = 1.0 WHERE id = :id")
    suspend fun updateCategoryManual(id: Long, category: String)

    @Query("UPDATE classified_sms SET category = :category, classificationSource = 'MANUAL', confidence = 1.0 WHERE senderAddress = :senderAddress")
    suspend fun updateSenderCategoryManual(senderAddress: String, category: String)

    @Query("DELETE FROM classified_sms WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM classified_sms WHERE senderAddress = :senderAddress")
    suspend fun deleteBySender(senderAddress: String)

    @Query(
        """
        SELECT * FROM classified_sms
        WHERE isOutgoing = 0 AND senderAddress = :senderAddress
        ORDER BY timestamp DESC
        LIMIT 1
        """
    )
    suspend fun getLatestIncomingForSender(senderAddress: String): ClassifiedSmsEntity?

    @Query("UPDATE classified_sms SET isRead = :isRead WHERE id = :id")
    suspend fun setRead(id: Long, isRead: Boolean)

    @Query("UPDATE classified_sms SET senderName = :name WHERE senderAddress = :senderAddress")
    suspend fun updateSenderNameForAddress(senderAddress: String, name: String)

    @Query("DELETE FROM classified_sms WHERE category = :otpCategory AND timestamp < :beforeMillis AND isOutgoing = 0")
    suspend fun deleteOtpsOlderThan(beforeMillis: Long, otpCategory: String)
}
