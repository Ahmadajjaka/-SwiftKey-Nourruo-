package com.example.data.audio

import android.content.Context
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.NoorDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class AudioDownloadManager(
    private val context: Context,
    private val dao: NoorDao
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val progressMap = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadProgress = progressMap.asStateFlow()

    private fun audioDir(): File = File(context.filesDir, "noor_audio").apply { mkdirs() }

    suspend fun downloadSurah(reciter: QuranReciter, surahNumber: Int, surahName: String): Result<File> {
        val id = "quran_${reciter.id}_$surahNumber"
        val url = AudioCatalog.surahUrl(reciter, surahNumber)
        val target = File(audioDir(), "${id}.mp3")
        return downloadFile(
            id = id,
            url = url,
            targetFile = target,
            category = "QURAN_SURAH",
            title = "$surahName - ${reciter.nameAr}",
            sourceId = reciter.id,
            surahNumber = surahNumber
        )
    }

    suspend fun downloadMuadhin(muadhin: MuadhinVoice): Result<File> {
        val url = muadhin.downloadUrl ?: return Result.failure(IllegalArgumentException("مضمّن محلياً"))
        val id = "muadhin_${muadhin.id}"
        val target = File(audioDir(), "${id}.mp3")
        return downloadFile(
            id = id,
            url = url,
            targetFile = target,
            category = "MUADHIN",
            title = muadhin.nameAr,
            sourceId = muadhin.id,
            surahNumber = 0
        )
    }

    private suspend fun downloadFile(
        id: String,
        url: String,
        targetFile: File,
        category: String,
        title: String,
        sourceId: String,
        surahNumber: Int
    ): Result<File> = withContext(Dispatchers.IO) {
        val partFile = File(audioDir(), "$id.part")
        try {
            progressMap.update { it + (id to 0.01f) }
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "NoorWaRahmaAndroid/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("فشل التنزيل (${resp.code})")
                }
                val body = resp.body ?: error("ملف فارغ")
                val totalBytes = body.contentLength()
                var downloaded = 0L
                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            output.write(buf, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                val pct = (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0.01f, 0.99f)
                                progressMap.update { it + (id to pct) }
                            }
                        }
                    }
                }
            }

            if (!isValidAudioFile(partFile)) {
                partFile.delete()
                error("الملف الذي تم تنزيله غير مكتمل أو تالف")
            }

            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }

            dao.upsertDownloadedAudio(
                DownloadedAudioEntity(
                    id = id,
                    category = category,
                    title = title,
                    sourceId = sourceId,
                    surahNumber = surahNumber,
                    localPath = targetFile.absolutePath,
                    fileSizeBytes = targetFile.length(),
                    completed = true
                )
            )
            Result.success(targetFile)
        } catch (e: Exception) {
            partFile.delete()
            Result.failure(e)
        } finally {
            progressMap.update { it - id }
        }
    }

    suspend fun deleteDownload(id: String) = withContext(Dispatchers.IO) {
        val existing = dao.getDownloadedAudioById(id)
        if (existing != null) {
            runCatching { File(existing.localPath).delete() }
            dao.deleteDownloadedAudio(id)
        }
    }

    suspend fun resolveLocalSurahFile(reciterId: String, surahNumber: Int): File? =
        withContext(Dispatchers.IO) {
            val item = dao.getDownloadedAudioById("quran_${reciterId}_$surahNumber")
            item?.takeIf { it.completed }?.localPath?.let { File(it) }
                ?.takeIf { isValidAudioFile(it) }
        }

    private fun isValidAudioFile(file: File): Boolean {
        if (!file.exists() || file.length() < 8_192L) return false
        val header = ByteArray(4)
        file.inputStream().use { it.read(header) }
        val isId3 = header[0] == 'I'.code.toByte() && header[1] == 'D'.code.toByte() && header[2] == '3'.code.toByte()
        val isMp3Frame = (header[0].toInt() and 0xFF) == 0xFF && (header[1].toInt() and 0xE0) == 0xE0
        val isOgg = header[0] == 'O'.code.toByte() && header[1] == 'g'.code.toByte()
        val isRiff = header[0] == 'R'.code.toByte() && header[1] == 'I'.code.toByte()
        return isId3 || isMp3Frame || isOgg || isRiff
    }
}
