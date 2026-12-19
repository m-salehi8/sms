package ir.salehi.payam.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ThreadDao {
    @Query("SELECT * FROM conversation_threads")
    fun observeAll(): Flow<List<ConversationThreadEntity>>

    @Query("SELECT * FROM conversation_threads WHERE senderAddress = :senderAddress")
    suspend fun getBySender(senderAddress: String): ConversationThreadEntity?

    @Query(
        """
        SELECT CASE WHEN isMuted = 1 THEN 1 ELSE 0 END
        FROM conversation_threads
        WHERE senderAddress = :senderAddress
        LIMIT 1
        """
    )
    suspend fun isMutedOrNull(senderAddress: String): Int?

    @Upsert
    suspend fun upsert(thread: ConversationThreadEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(thread: ConversationThreadEntity)

    @Query("UPDATE conversation_threads SET isPinned = :pinned WHERE senderAddress = :senderAddress")
    suspend fun setPinned(senderAddress: String, pinned: Boolean)

    @Query("UPDATE conversation_threads SET isArchived = :archived WHERE senderAddress = :senderAddress")
    suspend fun setArchived(senderAddress: String, archived: Boolean)

    @Query("UPDATE conversation_threads SET isMuted = :muted WHERE senderAddress = :senderAddress")
    suspend fun setMuted(senderAddress: String, muted: Boolean)

    @Query("UPDATE conversation_threads SET markedUnread = :marked WHERE senderAddress = :senderAddress")
    suspend fun setMarkedUnread(senderAddress: String, marked: Boolean)

    @Query("UPDATE conversation_threads SET draftText = :draft WHERE senderAddress = :senderAddress")
    suspend fun setDraft(senderAddress: String, draft: String)

    @Query("UPDATE conversation_threads SET preferredSubscriptionId = :subId WHERE senderAddress = :senderAddress")
    suspend fun setPreferredSubscription(senderAddress: String, subId: Int)

    @Query("DELETE FROM conversation_threads WHERE senderAddress = :senderAddress")
    suspend fun deleteBySender(senderAddress: String)
}