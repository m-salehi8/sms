package ir.salehi.payam.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE classified_sms ADD COLUMN utilityBillId TEXT")
        db.execSQL("ALTER TABLE classified_sms ADD COLUMN utilityPaymentId TEXT")
    }
}