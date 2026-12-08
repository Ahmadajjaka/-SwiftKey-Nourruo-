package com.example.service

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.audio.AudioCatalog
import com.example.data.audio.AudioDownloadManager
import com.example.data.local.UserPreferencesRepository
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AudioPlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSurahNumber: Int = 1,
    val currentSurahName: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val currentAyahNumber: Int? = null,
    val reciterId: String = "alafasy",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val repeatAyah: Boolean = false,
    val repeatSurah: Boolean = false,
    val continuousSurahs: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null,
    val isPreviewingMuadhin: Boolean = false
)

class QuranPlayerController(
    private val context: Context,
    private val downloadManager: AudioDownloadManager,
    private val prefsRepo: UserPreferencesRepository,
    private val surahNameResolver: suspend (Int) -> String
) {
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlayerUiState())
    val state = _state.asStateFlow()

    init {
        scope.launch {
            val prefs = prefsRepo.getOnce()
            val name = surahNameResolver(prefs.lastAudioSurah)
            _state.update {
                it.copy(
                    currentSurahNumber = prefs.lastAudioSurah,
                    currentSurahName = name,
                    reciterId = prefs.selectedReciterId,
                    positionMs = prefs.lastAudioPositionMs,
                    playbackSpeed = prefs.playbackSpeed
                )
            }
        }
    }

    private fun ensureConnected(onReady: (MediaController) -> Unit) {
        val existing = controller
        if (existing != null && existing.isConnected) {
            onReady(existing)
            return
        }
        val token = SessionToken(context, ComponentName(context, QuranPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val ctrl = future.get()
                controller = ctrl
                attachPlayerListener(ctrl)
                onReady(ctrl)
            }.onFailure { err ->
                _state.update { it.copy(errorMessage = "تعذر تشغيل خدمة الصوت: ${err.localizedMessage ?: ""}") }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun attachPlayerListener(player: Player) {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startProgressLoop() else persistCurrentPosition()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                _state.update {
                    it.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING,
                        durationMs = player.duration.coerceAtLeast(0L)
                    )
                }
                if (playbackState == Player.STATE_ENDED) {
                    handlePlaybackEnded()
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "تعذر تشغيل التلاوة — تأكد من الاتصال بالإنترنت أو حمّل السورة محلياً."
                    )
                }
            }
        })
    }

    private fun handlePlaybackEnded() {
        val st = _state.value
        if (st.isPreviewingMuadhin) {
            _state.update { it.copy(isPreviewingMuadhin = false, isPlaying = false) }
            return
        }
        if (st.repeatAyah && st.currentAyahNumber != null) {
            playAyah(st.currentSurahNumber, st.currentAyahNumber, st.reciterId)
            return
        }
        if (st.repeatSurah && st.currentAyahNumber == null) {
            playSurah(st.currentSurahNumber, startFromMs = 0L)
            return
        }
        if (st.continuousSurahs && st.currentAyahNumber == null && st.currentSurahNumber < 114) {
            playSurah(st.currentSurahNumber + 1, startFromMs = 0L)
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            var tick = 0
            while (true) {
                val ctrl = controller ?: break
                val pos = ctrl.currentPosition.coerceAtLeast(0L)
                val dur = ctrl.duration.coerceAtLeast(0L)
                _state.update { it.copy(positionMs = pos, durationMs = dur) }
                tick++
                if (tick % 5 == 0 && !_state.value.isPreviewingMuadhin) {
                    prefsRepo.updateLastAudio(_state.value.currentSurahNumber, pos)
                }
                delay(500L)
            }
        }
    }

    private fun persistCurrentPosition() {
        val st = _state.value
        if (!st.isPreviewingMuadhin && st.currentAyahNumber == null) {
            scope.launch {
                prefsRepo.updateLastAudio(st.currentSurahNumber, st.positionMs)
            }
        }
    }

    fun playSurah(surahNumber: Int, reciterId: String? = null, startFromMs: Long = 0L) {
        scope.launch {
            val activeReciterId = reciterId ?: _state.value.reciterId
            val reciter = AudioCatalog.findReciter(activeReciterId)
            val surahName = surahNameResolver(surahNumber)
            val localFile = downloadManager.resolveLocalSurahFile(activeReciterId, surahNumber)
            val uri = if (localFile != null) {
                Uri.fromFile(localFile)
            } else {
                Uri.parse(AudioCatalog.surahUrl(reciter, surahNumber))
            }

            _state.update {
                it.copy(
                    currentSurahNumber = surahNumber,
                    currentSurahName = surahName,
                    currentAyahNumber = null,
                    reciterId = activeReciterId,
                    errorMessage = null,
                    isPreviewingMuadhin = false
                )
            }
            prefsRepo.setReciter(activeReciterId)
            prefsRepo.updateLastAudio(surahNumber, startFromMs)

            ensureConnected { ctrl ->
                val item = MediaItem.Builder()
                    .setUri(uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(surahName)
                            .setArtist(reciter.nameAr)
                            .build()
                    )
                    .build()
                ctrl.setMediaItem(item)
                ctrl.setPlaybackSpeed(_state.value.playbackSpeed)
                ctrl.prepare()
                if (startFromMs > 0L) ctrl.seekTo(startFromMs)
                ctrl.play()
            }
        }
    }

    fun playAyah(surahNumber: Int, ayahNumber: Int, reciterId: String? = null) {
        scope.launch {
            val activeReciterId = reciterId ?: _state.value.reciterId
            val reciter = AudioCatalog.findReciter(activeReciterId)
            val surahName = surahNameResolver(surahNumber)
            val url = AudioCatalog.ayahUrl(reciter, surahNumber, ayahNumber)

            _state.update {
                it.copy(
                    currentSurahNumber = surahNumber,
                    currentSurahName = surahName,
                    currentAyahNumber = ayahNumber,
                    reciterId = activeReciterId,
                    errorMessage = null,
                    isPreviewingMuadhin = false
                )
            }
            prefsRepo.setReciter(activeReciterId)
            ensureConnected { ctrl ->
                val item = MediaItem.Builder()
                    .setUri(url)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("$surahName — آية $ayahNumber")
                            .setArtist(reciter.nameAr)
                            .build()
                    )
                    .build()
                ctrl.setMediaItem(item)
                ctrl.setPlaybackSpeed(_state.value.playbackSpeed)
                ctrl.prepare()
                ctrl.play()
            }
        }
    }

    fun previewMuadhin(muadhinId: String) {
        scope.launch {
            val muadhin = AudioCatalog.findMuadhin(muadhinId)
            val localFile = if (muadhin.rawResId == null) {
                downloadManager.resolveLocalMuadhinFile(muadhinId)
            } else null

            val uri = when {
                muadhin.rawResId != null -> Uri.parse("android.resource://${context.packageName}/${muadhin.rawResId}")
                localFile != null -> Uri.fromFile(localFile)
                muadhin.downloadUrl != null -> Uri.parse(muadhin.downloadUrl)
                else -> return@launch
            }
            _state.update { it.copy(isPreviewingMuadhin = true, errorMessage = null) }
            ensureConnected { ctrl ->
                val item = MediaItem.Builder()
                    .setUri(uri)
                    .setMediaMetadata(MediaMetadata.Builder().setTitle(muadhin.nameAr).build())
                    .build()
                ctrl.setMediaItem(item)
                ctrl.setPlaybackSpeed(1.0f)
                ctrl.prepare()
                ctrl.play()
            }
        }
    }

    fun togglePlayPause() {
        val ctrl = controller
        if (ctrl == null || ctrl.playbackState == Player.STATE_IDLE) {
            val st = _state.value
            playSurah(st.currentSurahNumber, st.reciterId, st.positionMs)
            return
        }
        if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
    }

    fun seekBy(deltaMs: Long) {
        val ctrl = controller ?: return
        val next = (ctrl.currentPosition + deltaMs).coerceIn(0L, ctrl.duration.coerceAtLeast(0L))
        ctrl.seekTo(next)
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        controller?.setPlaybackSpeed(speed)
        scope.launch { prefsRepo.setPlaybackSpeed(speed) }
    }

    fun toggleRepeatAyah() {
        _state.update { it.copy(repeatAyah = !it.repeatAyah) }
    }

    fun toggleRepeatSurah() {
        _state.update { it.copy(repeatSurah = !it.repeatSurah) }
    }

    fun toggleContinuousSurahs() {
        _state.update { it.copy(continuousSurahs = !it.continuousSurahs) }
    }

    fun setReciter(reciterId: String) {
        _state.update { it.copy(reciterId = reciterId) }
        scope.launch { prefsRepo.setReciter(reciterId) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
