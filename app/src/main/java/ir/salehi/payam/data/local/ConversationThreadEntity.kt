package ir.salehi.payam.data.local

import android.telephony.SubscriptionManager
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversation_threads")
data class ConversationThreadEntity(
    @PrimaryKey val senderAddress: String,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isMuted: Boolean = false,
    val draftText: String = "",
    val markedUnread: Boolean = false,
    val preferredSubscriptionId: Int = SubscriptionManager.INVALID_SUBSCRIPTION_ID
)