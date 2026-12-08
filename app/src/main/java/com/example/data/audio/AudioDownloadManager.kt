package com.example.data.audio

import android.content.Context
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.NoorDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit

class AudioDownloadManager(
    private val context: Context,
    private val dao: NoorDao
) {
    private val ipv4FirstDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val all = Dns.SYSTEM.lookup(hostname)
            val v4 = all.filterIsInstance<Inet4Address>()
            val others = all.filter { it !is Inet4Address }
            return v4 + others
        }
    }

    private val client = OkHttpClient.Builder()
        .dns(ipv4FirstDns)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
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
                .header("Accept", "audio/mpeg, audio/*;q=0.9, */*;q=0.8")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) NoorWaRahma/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("فشل التنزيل (${resp.code})")
                }
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                if (contentType.contains("text/html")) {
                    error("الرابط أعاد صفحة غير صالحة بدلاً من الملف الصوتي")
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

    suspend fun resolveLocalMuadhinFile(muadhinId: String): File? =
        withContext(Dispatchers.IO) {
            val item = dao.getDownloadedAudioById("muadhin_$muadhinId")
            item?.takeIf { it.completed }?.localPath?.let { File(it) }
                ?.takeIf { isValidAudioFile(it) }
        }

    companion object {
        internal fun isValidAudioFile(file: File): Boolean {
            if (!file.exists() || file.length() < 8_192L) return false
            val scanLen = minOf(8192, file.length().toInt())
            val buffer = ByteArray(scanLen)
            val bytesRead = file.inputStream().use { it.read(buffer) }
            if (bytesRead < 4) return false

            // Reject HTML or XML error payloads early
            val prefix = String(buffer, 0, minOf(128, bytesRead), Charsets.UTF_8).trimStart().lowercase()
            if (prefix.startsWith("<!doctype") || prefix.startsWith("<html") || prefix.startsWith("<?xml")) {
                return false
            }

            // Scan first 8 KB for ID3, Ogg, RIFF, or valid MPEG Audio sync frame (allows leading zero/metadata padding)
            for (i in 0 until bytesRead - 3) {
                val b0 = buffer[i].toInt() and 0xFF
                val b1 = buffer[i + 1].toInt() and 0xFF
                val b2 = buffer[i + 2].toInt() and 0xFF
                val b3 = buffer[i + 3].toInt() and 0xFF

                val isId3 = b0 == 'I'.code && b1 == 'D'.code && b2 == '3'.code
                val isOgg = b0 == 'O'.code && b1 == 'g'.code && b2 == 'g'.code && b3 == 'S'.code
                val isRiff = b0 == 'R'.code && b1 == 'I'.code && b2 == 'F'.code && b3 == 'F'.code
                val isMpegSync = b0 == 0xFF && (b1 and 0xE0) == 0xE0 &&
                    (b1 and 0x18) != 0x08 && // not reserved MPEG version
                    (b1 and 0x06) != 0x00 && // not reserved layer
                    (b2 and 0xF0) != 0xF0    // not invalid bitrate index

                if (isId3 || isOgg || isRiff || isMpegSync) {
                    return true
                }
            }
            return false
        }
    }
}
