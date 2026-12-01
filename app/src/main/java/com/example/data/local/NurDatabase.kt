package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        KazaNamazEntity::class,
        KazaHistoryEntity::class,
        HatimPlanEntity::class,
        HatimDayEntity::class,
        FamilyHatimJuzEntity::class,
        FastingLogEntity::class,
        ZikirHistoryEntity::class,
        NafileLogEntity::class,
        QuranBookmarkEntity::class,
        FavoriteContentEntity::class,
        MemorizedItemEntity::class,
        CachedMosqueEntity::class,
        RamadanJuzDayEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NurDatabase : RoomDatabase() {
    abstract fun nurDao(): NurDao

    companion object {
        @Volatile
        private var INSTANCE: NurDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ramadan_juz_days` (`dayNumber` INTEGER NOT NULL, `isDone` INTEGER NOT NULL, `doneAt` INTEGER, PRIMARY KEY(`dayNumber`))"
                )
            }
        }

        fun getInstance(context: Context): NurDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NurDatabase::class.java,
                    "nur_database.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
