package com.example.service

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.R
import com.example.data.audio.AudioCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class AdhanService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotificationChannels.createAll(this)
        when (intent?.action) {
            ACTION_STOP_ADHAN -> {
                stopAdhanPlayback()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_MUTE_ADHAN -> {
                mediaPlayer?.setVolume(0f, 0f)
                runCatching { loudnessEnhancer?.enabled = false }
                isMutedFlow.value = true
                return START_STICKY
            }
            ACTION_SNOOZE_ADHAN -> {
                val prayerKey = intent.getStringExtra(AlarmReceiver.EXTRA_PRAYER_KEY) ?: "FAJR"
                val prayerName = intent.getStringExtra(AlarmReceiver.EXTRA_PRAYER_NAME) ?: "الصلاة"
                val cityName = intent.getStringExtra(AlarmReceiver.EXTRA_CITY_NAME) ?: "دمشق"
                val muadhinId = intent.getStringExtra(AlarmReceiver.EXTRA_MUADHIN_ID) ?: "makkah"
                scheduleSnooze(prayerKey, prayerName, cityName, muadhinId)
                stopAdhanPlayback()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val prayerKey = intent?.getStringExtra(AlarmReceiver.EXTRA_PRAYER_KEY) ?: "FAJR"
                val prayerName = intent?.getStringExtra(AlarmReceiver.EXTRA_PRAYER_NAME) ?: "الصلاة"
                val cityName = intent?.getStringExtra(AlarmReceiver.EXTRA_CITY_NAME) ?: "دمشق"
                val muadhinId = intent?.getStringExtra(AlarmReceiver.EXTRA_MUADHIN_ID) ?: "makkah"

                activePrayerNameFlow.value = prayerName
                activeCityFlow.value = cityName
                activeMuadhinFlow.value = AudioCatalog.findMuadhin(muadhinId).nameAr
                isPlayingFlow.value = true
                isMutedFlow.value = false

                val fullScreenIntent = Intent(this, AdhanActivity::class.java).apply {
                    this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, prayerKey)
                    putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, prayerName)
                    putExtra(AlarmReceiver.EXTRA_CITY_NAME, cityName)
                    putExtra(AlarmReceiver.EXTRA_MUADHIN_ID, muadhinId)
                }
                val fullScreenPending = PendingIntent.getActivity(
                    this, 9001, fullScreenIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val stopPending = PendingIntent.getService(
                    this, 9002,
                    Intent(this, AdhanService::class.java).apply { action = ACTION_STOP_ADHAN },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val mutePending = PendingIntent.getService(
                    this, 9003,
                    Intent(this, AdhanService::class.java).apply { action = ACTION_MUTE_ADHAN },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val snoozePending = PendingIntent.getService(
                    this, 9004,
                    Intent(this, AdhanService::class.java).apply {
                        action = ACTION_SNOOZE_ADHAN
                        putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, prayerKey)
                        putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, prayerName)
                        putExtra(AlarmReceiver.EXTRA_CITY_NAME, cityName)
                        putExtra(AlarmReceiver.EXTRA_MUADHIN_ID, muadhinId)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val builder = NotificationCompat.Builder(this, NotificationChannels.CHANNEL_ADHAN)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("حان الآن موعد أذان $prayerName")
                    .setContentText("$cityName — ${AudioCatalog.findMuadhin(muadhinId).nameAr}")
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setOngoing(true)
                    .setAutoCancel(false)
                    .setContentIntent(fullScreenPending)
                    .addAction(0, "إيقاف", stopPending)
                    .addAction(0, "كتم", mutePending)
                    .addAction(0, "تأجيل ٥ د", snoozePending)

                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val canFullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    nm.canUseFullScreenIntent()
                } else {
                    true
                }
                if (canFullScreen) {
                    builder.setFullScreenIntent(fullScreenPending, true)
                }

                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    builder.build(),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    } else {
                        0
                    }
                )
                // Also launch full-screen Adhan UI directly when user is unlocked outside the app
                runCatching { startActivity(fullScreenIntent) }
                startAdhanAudio(muadhinId)
            }
        }
        return START_NOT_STICKY
    }

    private fun startAdhanAudio(muadhinId: String) {
        serviceScope.launch {
            val prefs = UserPreferencesRepository(applicationContext).getOnce()
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Respect Do Not Disturb / silent mode
            val isDndActive = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL &&
                nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
            val isSilent = audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT

            if (prefs.adhanVibrate && !isSilent && !isDndActive) {
                triggerShortVibration()
            }
            if (isSilent || isDndActive) {
                isMutedFlow.value = true
                return@launch
            }

            if (prefs.adhanVolume > 0.05f) {
                runCatching {
                    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                    val curVol = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
                    val desiredMin = (maxVol * (0.85f * prefs.adhanVolume).coerceAtLeast(0.75f)).toInt()
                        .coerceIn(1, maxVol)
                    if (curVol < desiredMin) {
                        audioManager.setStreamVolume(AudioManager.STREAM_ALARM, desiredMin, 0)
                    }
                }
            }

            val dao = AppDatabase.getInstance(applicationContext).noorDao()
            val muadhin = AudioCatalog.findMuadhin(muadhinId)
            val downloaded = dao.getDownloadedAudioById("muadhin_$muadhinId")
            val localFile = downloaded?.takeIf { it.completed }?.localPath?.let { File(it) }
                ?.takeIf { it.exists() && it.length() > 8_192L }
            val fallbackRawRes = muadhin.rawResId ?: R.raw.adhan_makkah

            runCatching {
                mediaPlayer?.release()
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    if (muadhin.rawResId != null) {
                        val rawUri = Uri.parse("android.resource://$packageName/${muadhin.rawResId}")
                        setDataSource(applicationContext, rawUri)
                    } else if (localFile != null) {
                        setDataSource(applicationContext, Uri.fromFile(localFile))
                    } else {
                        val rawUri = Uri.parse("android.resource://$packageName/$fallbackRawRes")
                        setDataSource(applicationContext, rawUri)
                    }
                    setVolume(prefs.adhanVolume, prefs.adhanVolume)
                    setOnCompletionListener {
                        stopAdhanPlayback()
                        stopSelf()
                    }
                    prepare()
                    attachAdhanLoudnessBoost(audioSessionId, prefs.adhanVolume)
                    start()
                }
            }.onFailure {
                // Fallback to bundled raw Adhan if downloaded file failed
                runCatching {
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer.create(applicationContext, fallbackRawRes)?.apply {
                        setVolume(prefs.adhanVolume, prefs.adhanVolume)
                        setOnCompletionListener {
                            stopAdhanPlayback()
                            stopSelf()
                        }
                        attachAdhanLoudnessBoost(audioSessionId, prefs.adhanVolume)
                        start()
                    }
                }
            }
        }
    }

    private fun attachAdhanLoudnessBoost(audioSessionId: Int, volume: Float) {
        runCatching {
            loudnessEnhancer?.release()
            loudnessEnhancer = null
            if (audioSessionId != 0 && volume > 0.05f) {
                val gainMb = (volume.coerceIn(0f, 1f) * 1100f).toInt()
                loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                    setTargetGain(gainMb)
                    enabled = gainMb > 0
                }
            }
        }
    }

    private fun triggerShortVibration() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(600, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(600)
        }
    }

    private fun scheduleSnooze(prayerKey: String, prayerName: String, cityName: String, muadhinId: String) {
        val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val snoozeIntent = Intent(this, AdhanService::class.java).apply {
            action = ACTION_START_ADHAN
            putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, prayerKey)
            putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, "$prayerName (تذكير)")
            putExtra(AlarmReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AlarmReceiver.EXTRA_MUADHIN_ID, muadhinId)
        }
        val pi = PendingIntent.getForegroundService(
            this, 9010, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerMs = System.currentTimeMillis() + 5 * 60_000L
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
    }

    private fun stopAdhanPlayback() {
        isPlayingFlow.value = false
        runCatching {
            loudnessEnhancer?.enabled = false
            loudnessEnhancer?.release()
        }
        loudnessEnhancer = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    override fun onDestroy() {
        stopAdhanPlayback()
        serviceJob.cancel()
        super.onDestroy()
    }

    companion object {
        const val NOTIFICATION_ID = 9001
        const val ACTION_START_ADHAN = "com.example.ACTION_START_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.ACTION_STOP_ADHAN"
        const val ACTION_MUTE_ADHAN = "com.example.ACTION_MUTE_ADHAN"
        const val ACTION_SNOOZE_ADHAN = "com.example.ACTION_SNOOZE_ADHAN"

        private val isPlayingFlow = MutableStateFlow(false)
        val isPlaying = isPlayingFlow.asStateFlow()

        private val isMutedFlow = MutableStateFlow(false)
        val isMuted = isMutedFlow.asStateFlow()

        private val activePrayerNameFlow = MutableStateFlow("الظهر")
        val activePrayerName = activePrayerNameFlow.asStateFlow()

        private val activeCityFlow = MutableStateFlow("دمشق")
        val activeCity = activeCityFlow.asStateFlow()

        private val activeMuadhinFlow = MutableStateFlow("أذان المسجد الحرام (مكة المكرمة)")
        val activeMuadhin = activeMuadhinFlow.asStateFlow()
    }
}
