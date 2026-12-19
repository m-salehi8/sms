package ir.salehi.payam.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ScheduledSmsStatus {
    PENDING,
    SENT,
    CANCELLED,
    FAILED;

    companion object {
        fun fromString(raw: String): ScheduledSmsStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Entity(tableName = "scheduled_sms")
data class ScheduledSmsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipientAddress: String,
    val recipientName: String,
    val body: String,
    val scheduledAtMillis: Long,
    val subscriptionId: Int? = null,
    val status: String = ScheduledSmsStatus.PENDING.name,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val statusEnum: ScheduledSmsStatus
        get() = ScheduledSmsStatus.fromString(status)
}