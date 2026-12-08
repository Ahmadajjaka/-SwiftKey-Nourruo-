package com.example

import android.app.Application
import com.example.data.audio.AudioDownloadManager
import com.example.data.local.AppDatabase
import com.example.data.local.BackupManager
import com.example.data.local.PrayerConfigEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.network.IslamicAssistantClient
import com.example.data.quran.QuranRepository
import com.example.domain.prayer.PrayerKey
import com.example.service.AlarmScheduler
import com.example.service.NotificationChannels
import com.example.service.QuranPlayerController
import com.example.service.ReminderWorker
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(app: Application) {
    val database: AppDatabase = AppDatabase.getInstance(app)
    val dao = database.noorDao()
    val prefsRepo = UserPreferencesRepository(app)
    val quranRepo = QuranRepository(app)
    val downloadManager = AudioDownloadManager(app, dao)
    val alarmScheduler = AlarmScheduler(app, database, prefsRepo)
    val backupManager = BackupManager(app, dao, prefsRepo)
    val assistantClient = IslamicAssistantClient()
    val playerController = QuranPlayerController(
        context = app,
        downloadManager = downloadManager,
        prefsRepo = prefsRepo,
        surahNameResolver = { surahNum ->
            quranRepo.getSurah(surahNum)?.name ?: "سورة رقم $surahNum"
        }
    )
}

class NoorWaRahmaApp : Application() {
    lateinit var container: AppContainer
        private set

    private val exceptionHandler = CoroutineExceptionHandler { _, _ -> }
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)

    override fun onCreate() {
        super.onCreate()
        runCatching { NotificationChannels.createAll(this) }
        container = AppContainer(this)

        appScope.launch {
            // Seed default prayer configurations on first launch
            runCatching {
                val existing = container.dao.getPrayerConfigsOnce()
                if (existing.isEmpty()) {
                    PrayerKey.entries.forEach { key ->
                        container.dao.upsertPrayerConfig(
                            PrayerConfigEntity(
                                prayerKey = key.key,
                                adhanEnabled = key.isFard,
                                preReminder10Min = key.isFard,
                                preReminder5Min = false,
                                muadhinId = "makkah",
                                offsetMinutes = 0
                            )
                        )
                    }
                }
            }
            runCatching { container.alarmScheduler.scheduleAll() }
            runCatching { ReminderWorker.enqueuePeriodic(this@NoorWaRahmaApp) }
        }
    }
}
