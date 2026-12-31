package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CheckInSlotEntry
import com.example.data.model.DailyLog
import com.example.data.model.DoseLog
import com.example.data.model.EvidenceEntry
import com.example.data.model.Intervention
import com.example.data.model.SymptomEntry
import com.example.data.model.TriggerEntry
import com.example.data.model.UserCondition
import com.example.data.model.WeeklyCheckIn

@Database(
    entities = [
        UserCondition::class,
        DailyLog::class,
        CheckInSlotEntry::class,
        SymptomEntry::class,
        TriggerEntry::class,
        Intervention::class,
        DoseLog::class,
        WeeklyCheckIn::class,
        EvidenceEntry::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SomatrixDatabase : RoomDatabase() {

    abstract fun somatrixDao(): SomatrixDao

    companion object {
        @Volatile
        private var INSTANCE: SomatrixDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN sleepHours REAL")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN sleepBedtimeMinutes INTEGER")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN sleepWakeMinutes INTEGER")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN sleepWakeUps INTEGER")
            }
        }

        fun getInstance(context: Context): SomatrixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SomatrixDatabase::class.java,
                    "somatrix_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
