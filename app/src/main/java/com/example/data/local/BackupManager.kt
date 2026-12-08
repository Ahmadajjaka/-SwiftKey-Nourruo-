package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class AppBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val preferences: UserPreferences,
    val bookmarks: List<BookmarkEntity>,
    val favorites: List<FavoriteEntity>,
    val tasbihSessions: List<TasbihSessionEntity>,
    val customDhikrs: List<CustomDhikrEntity>,
    val prayerConfigs: List<PrayerConfigEntity>,
    val readingLogs: List<ReadingLogEntity>
)

class BackupManager(
    private val context: Context,
    private val dao: NoorDao,
    private val prefsRepo: UserPreferencesRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = AppBackupPayload(
                preferences = prefsRepo.getOnce(),
                bookmarks = dao.getAllBookmarksOnce(),
                favorites = dao.getAllFavoritesOnce(),
                tasbihSessions = dao.getAllTasbihSessionsOnce(),
                customDhikrs = dao.getAllCustomDhikrsOnce(),
                prayerConfigs = dao.getPrayerConfigsOnce(),
                readingLogs = dao.getAllReadingLogsOnce()
            )
            val encoded = json.encodeToString(payload)
            context.contentResolver.openOutputStream(uri)?.use { os ->
                os.write(encoded.toByteArray(Charsets.UTF_8))
            } ?: error("تعذر فتح ملف التصدير")
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() } ?: error("تعذر قراءة ملف النسخة الاحتياطية")
            val payload = json.decodeFromString<AppBackupPayload>(text)
            prefsRepo.restoreFromBackup(payload.preferences)
            payload.bookmarks.forEach { dao.insertBookmark(it) }
            payload.favorites.forEach { dao.upsertFavorite(it) }
            payload.tasbihSessions.forEach { dao.insertTasbihSession(it) }
            payload.customDhikrs.forEach { dao.insertCustomDhikr(it) }
            payload.prayerConfigs.forEach { dao.upsertPrayerConfig(it) }
            payload.readingLogs.forEach { dao.insertReadingLog(it) }
        }
    }
}
