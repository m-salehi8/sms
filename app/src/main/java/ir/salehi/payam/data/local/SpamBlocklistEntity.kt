package ir.salehi.payam.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SpamBlocklistType {
    EXACT_NUMBER,
    NUMBER_PREFIX,
    KEYWORD;

    companion object {
        fun fromString(raw: String): SpamBlocklistType =
            entries.firstOrNull { it.name == raw } ?: EXACT_NUMBER
    }
}

@Entity(
    tableName = "spam_blocklist",
    indices = [Index(value = ["entryType", "value"], unique = true)]
)
data class SpamBlocklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entryType: String,
    val value: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val typeEnum: SpamBlocklistType
        get() = SpamBlocklistType.fromString(entryType)
}