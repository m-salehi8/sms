package ir.salehi.payam.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE classified_sms ADD COLUMN utilityBillId TEXT")
        db.execSQL("ALTER TABLE classified_sms ADD COLUMN utilityPaymentId TEXT")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS spam_blocklist (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                entryType TEXT NOT NULL,
                value TEXT NOT NULL,
                createdAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS index_spam_blocklist_entryType_value
            ON spam_blocklist(entryType, value)
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS scheduled_sms (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                recipientAddress TEXT NOT NULL,
                recipientName TEXT NOT NULL,
                body TEXT NOT NULL,
                scheduledAtMillis INTEGER NOT NULL,
                subscriptionId INTEGER,
                status TEXT NOT NULL,
                createdAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}