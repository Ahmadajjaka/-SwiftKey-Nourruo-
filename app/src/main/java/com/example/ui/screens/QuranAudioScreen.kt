package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.audio.AudioCatalog
import com.example.data.audio.QuranReciter
import com.example.data.local.DownloadedAudioEntity
import com.example.data.quran.QuranSurah
import com.example.service.AudioPlayerUiState
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.OctagonNumberBadge
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SemanticSuccess
import java.util.Locale

@Composable
fun QuranAudioScreen(
    surahs: List<QuranSurah>,
    audioState: AudioPlayerUiState,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Float>,
    onSelectReciter: (String) -> Unit,
    onPlaySurah: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onToggleRepeatAyah: () -> Unit,
    onToggleRepeatSurah: () -> Unit,
    onToggleContinuous: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onDownloadSurah: (QuranReciter, QuranSurah) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onBack: () -> Unit
) {
    val activeReciter = AudioCatalog.findReciter(audioState.reciterId)
    val downloadedIds = remember(downloadedAudio) {
        downloadedAudio.filter { it.completed }.map { it.id }.toSet()
    }
    var pendingDownloadSurah by remember { mutableStateOf<QuranSurah?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "الاستماع إلى القرآن",
                subtitle = activeReciter.nameAr,
                onBack = onBack
            )

            // Active Player Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.65f)),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = audioState.currentSurahName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDeep
                    )
                    Text(
                        text = activeReciter.nameAr + (audioState.currentAyahNumber?.let { " • آية $it" } ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (audioState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = audioState.errorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    val dur = audioState.durationMs.coerceAtLeast(1L)
                    Slider(
                        value = audioState.positionMs.coerceIn(0L, dur).toFloat(),
                        onValueChange = { onSeekTo(it.toLong()) },
                        valueRange = 0f..dur.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = EmeraldDeep, activeTrackColor = EmeraldDeep)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatTimeMs(audioState.positionMs), style = MaterialTheme.typography.labelSmall)
                        Text(formatTimeMs(audioState.durationMs), style = MaterialTheme.typography.labelSmall)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleRepeatSurah) {
                            Icon(
                                Icons.Default.Repeat,
                                contentDescription = "تكرار السورة",
                                tint = if (audioState.repeatSurah) EmeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onSeekBy(-10_000L) }) {
                            Icon(Icons.Default.Replay10, contentDescription = "ترجيع ١٠ ثوان")
                        }
                        Surface(
                            modifier = Modifier
                                .size(54.dp)
                                .clickable { onTogglePlayPause() }
                                .testTag("audio_play_pause_button"),
                            shape = CircleShape,
                            color = EmeraldDeep
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (audioState.isBuffering) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "تشغيل أو إيقاف",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onSeekBy(10_000L) }) {
                            Icon(Icons.Default.Forward10, contentDescription = "تقديم ١٠ ثوان")
                        }
                        IconButton(onClick = onToggleRepeatAyah) {
                            Icon(
                                Icons.Default.RepeatOne,
                                contentDescription = "تكرار الآية",
                                tint = if (audioState.repeatAyah) EmeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onToggleContinuous) {
                            Text(
                                if (audioState.continuousSurahs) "التشغيل المتتابع: مفعّل" else "التشغيل المتتابع: متوقف",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDeep
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                                val active = audioState.playbackSpeed == spd
                                Surface(
                                    modifier = Modifier.clickable { onSetSpeed(spd) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) EmeraldDeep else GoldLight
                                ) {
                                    Text(
                                        "${spd}x",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color.White else EmeraldDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reciters Horizontal Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AudioCatalog.reciters.forEach { reciter ->
                    val selected = reciter.id == audioState.reciterId
                    Surface(
                        modifier = Modifier.clickable { onSelectReciter(reciter.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) EmeraldDeep else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) EmeraldDeep else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = reciter.nameAr,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Surahs list with Play & Manual Download
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(surahs, key = { it.number }) { surah ->
                    val dlId = "quran_${activeReciter.id}_${surah.number}"
                    val isDownloaded = dlId in downloadedIds
                    val progress = downloadProgress[dlId]

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaySurah(surah.number) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (audioState.currentSurahNumber == surah.number) EmeraldDeep else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OctagonNumberBadge(numberText = surah.number.toString())
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(surah.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isDownloaded) "محمّلة — تعمل دون إنترنت" else "بث مباشر أو تنزيل للاستماع دون إنترنت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDownloaded) SemanticSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (progress != null) {
                                CircularProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.size(26.dp),
                                    strokeWidth = 2.5.dp,
                                    color = EmeraldDeep
                                )
                            } else if (isDownloaded) {
                                IconButton(onClick = { onDeleteDownload(dlId) }) {
                                    Icon(Icons.Default.CloudDone, contentDescription = "محملة", tint = SemanticSuccess)
                                }
                                IconButton(onClick = { onDeleteDownload(dlId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف الملف", tint = MaterialTheme.colorScheme.error)
                                }
                            } else {
                                IconButton(onClick = { pendingDownloadSurah = surah }) {
                                    Icon(Icons.Default.Download, contentDescription = "تنزيل السورة", tint = EmeraldDeep)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val confirmSurah = pendingDownloadSurah
    if (confirmSurah != null) {
        AlertDialog(
            onDismissRequest = { pendingDownloadSurah = null },
            title = { Text("تنزيل تلاوة ${confirmSurah.name}") },
            text = {
                Text("هل ترغب بتنزيل تلاوة ${confirmSurah.name} بصوت ${activeReciter.nameAr} إلى مساحة التطبيق الداخلية للاستماع إليها دون إنترنت؟")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDownloadSurah(activeReciter, confirmSurah)
                        pendingDownloadSurah = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                ) { Text("تنزيل الآن", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDownloadSurah = null }) { Text("إلغاء") }
            }
        )
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60L
    val s = totalSec % 60L
    return String.format(Locale.ENGLISH, "%02d:%02d", m, s)
}
