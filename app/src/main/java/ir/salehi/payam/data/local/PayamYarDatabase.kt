package ir.salehi.payam.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClassifiedSmsEntity::class,
        ConversationThreadEntity::class,
        SpamBlocklistEntity::class,
        ScheduledSmsEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class PayamYarDatabase : RoomDatabase() {
    abstract fun smsDao(): SmsDao

    abstract fun threadDao(): ThreadDao

    abstract fun spamBlocklistDao(): SpamBlocklistDao

    abstract fun scheduledSmsDao(): ScheduledSmsDao

    companion object {
        @Volatile
        private var INSTANCE: PayamYarDatabase? = null

        @Suppress("DEPRECATION")
        fun getInstance(context: Context): PayamYarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PayamYarDatabase::class.java,
                    "payamyar_sms.db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
