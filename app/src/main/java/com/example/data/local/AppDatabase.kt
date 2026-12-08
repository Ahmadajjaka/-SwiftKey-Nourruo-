package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookmarkEntity::class,
        FavoriteEntity::class,
        TasbihSessionEntity::class,
        CustomDhikrEntity::class,
        PrayerConfigEntity::class,
        DownloadedAudioEntity::class,
        ReadingLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noorDao(): NoorDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "noor_wa_rahma.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
