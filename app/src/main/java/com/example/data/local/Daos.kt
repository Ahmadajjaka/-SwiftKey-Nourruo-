package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoorDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Int)

    // Favorites
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites")
    suspend fun getAllFavoritesOnce(): List<FavoriteEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    fun observeIsFavorite(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)

    // Tasbih Sessions
    @Query("SELECT * FROM tasbih_sessions ORDER BY timestamp DESC")
    fun observeTasbihSessions(): Flow<List<TasbihSessionEntity>>

    @Query("SELECT COALESCE(SUM(count), 0) FROM tasbih_sessions WHERE dateIso = :dateIso")
    fun observeDailyTasbihTotal(dateIso: String): Flow<Int>

    @Query("SELECT * FROM tasbih_sessions")
    suspend fun getAllTasbihSessionsOnce(): List<TasbihSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbihSession(session: TasbihSessionEntity)

    @Query("DELETE FROM tasbih_sessions")
    suspend fun clearTasbihSessions()

    // Custom Dhikrs
    @Query("SELECT * FROM custom_dhikrs ORDER BY id ASC")
    fun observeCustomDhikrs(): Flow<List<CustomDhikrEntity>>

    @Query("SELECT * FROM custom_dhikrs")
    suspend fun getAllCustomDhikrsOnce(): List<CustomDhikrEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomDhikr(dhikr: CustomDhikrEntity)

    @Query("DELETE FROM custom_dhikrs WHERE id = :id")
    suspend fun deleteCustomDhikr(id: Int)

    // Prayer Configs
    @Query("SELECT * FROM prayer_configs")
    fun observePrayerConfigs(): Flow<List<PrayerConfigEntity>>

    @Query("SELECT * FROM prayer_configs")
    suspend fun getPrayerConfigsOnce(): List<PrayerConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerConfig(config: PrayerConfigEntity)

    // Downloaded Audio
    @Query("SELECT * FROM downloaded_audio ORDER BY downloadedAt DESC")
    fun observeDownloadedAudio(): Flow<List<DownloadedAudioEntity>>

    @Query("SELECT * FROM downloaded_audio WHERE id = :id LIMIT 1")
    suspend fun getDownloadedAudioById(id: String): DownloadedAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedAudio(audio: DownloadedAudioEntity)

    @Query("DELETE FROM downloaded_audio WHERE id = :id")
    suspend fun deleteDownloadedAudio(id: String)

    // Reading Logs
    @Query("SELECT * FROM reading_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeReadingLogs(): Flow<List<ReadingLogEntity>>

    @Query("SELECT * FROM reading_logs")
    suspend fun getAllReadingLogsOnce(): List<ReadingLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingLog(log: ReadingLogEntity)
}
