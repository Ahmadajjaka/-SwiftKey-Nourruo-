package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val surahName: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val type: String, // "AYAH", "DHIKR", "DUA"
    val title: String,
    val content: String,
    val source: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "tasbih_sessions")
data class TasbihSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dhikrText: String,
    val count: Int,
    val target: Int,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "custom_dhikrs")
data class CustomDhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val defaultTarget: Int = 33,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "prayer_configs")
data class PrayerConfigEntity(
    @PrimaryKey val prayerKey: String, // FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA
    val adhanEnabled: Boolean = true,
    val preReminder10Min: Boolean = true,
    val preReminder5Min: Boolean = false,
    val muadhinId: String = "makkah",
    val offsetMinutes: Int = 0
)

@Serializable
@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val id: String, // e.g., "quran_alafasy_1" or "muadhin_madinah"
    val category: String, // "QURAN_SURAH", "MUADHIN"
    val title: String,
    val sourceId: String,
    val surahNumber: Int = 0,
    val localPath: String,
    val fileSizeBytes: Long,
    val completed: Boolean = true,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "reading_logs")
data class ReadingLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val surahName: String,
    val pageNumber: Int,
    val dedicatedToDeceased: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
