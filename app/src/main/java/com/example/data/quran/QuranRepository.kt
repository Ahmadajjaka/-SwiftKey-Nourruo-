package com.example.data.quran

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RawQuranRoot(
    val surahs: List<RawSurah>
)

@Serializable
data class RawSurah(
    @SerialName("n") val number: Int,
    val name: String,
    @SerialName("en") val englishName: String,
    val type: String,
    val ayahs: List<RawAyah>
)

@Serializable
data class RawAyah(
    @SerialName("n") val numberInSurah: Int,
    @SerialName("g") val globalNumber: Int,
    @SerialName("t") val text: String,
    @SerialName("p") val page: Int,
    @SerialName("j") val juz: Int,
    @SerialName("h") val hizbQuarter: Int,
    @SerialName("s") val sajda: Boolean = false
)

data class QuranSurah(
    val number: Int,
    val name: String,
    val cleanName: String,
    val englishName: String,
    val isMeccan: Boolean,
    val ayahCount: Int,
    val startPage: Int,
    val startJuz: Int,
    val ayahs: List<QuranAyah>
)

data class QuranAyah(
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val normalizedText: String,
    val page: Int,
    val juz: Int,
    val hizbQuarter: Int,
    val sajda: Boolean
)

data class JuzEntry(
    val juzNumber: Int,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val startPage: Int
)

data class HizbEntry(
    val hizbNumber: Int,
    val juzNumber: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val startPage: Int
)

data class QuranSearchHit(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val page: Int,
    val text: String
)

class QuranRepository(private val context: Context) {

    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cachedSurahs: List<QuranSurah>? = null

    @Volatile
    private var cachedPages: Map<Int, List<QuranAyah>>? = null

    @Volatile
    private var cachedTafsir: List<List<String>>? = null

    @Volatile
    private var cachedJuzList: List<JuzEntry>? = null

    @Volatile
    private var cachedHizbList: List<HizbEntry>? = null

    suspend fun ensureLoaded() {
        if (cachedSurahs != null) return
        mutex.withLock {
            if (cachedSurahs != null) return@withLock
            withContext(Dispatchers.IO) {
                val rawJson = context.assets.open("quran_uthmani.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = json.decodeFromString<RawQuranRoot>(rawJson)

                val pageMap = HashMap<Int, MutableList<QuranAyah>>(604)
                val juzFirst = HashMap<Int, QuranAyah>(30)
                val hizbFirst = HashMap<Int, QuranAyah>(60)

                val surahs = root.surahs.map { rawSurah ->
                    val ayahs = rawSurah.ayahs.map { rawAyah ->
                        val cleaned = cleanAyahText(
                            surahNumber = rawSurah.number,
                            ayahNumber = rawAyah.numberInSurah,
                            rawText = rawAyah.text
                        )
                        val item = QuranAyah(
                            surahNumber = rawSurah.number,
                            surahName = rawSurah.name,
                            numberInSurah = rawAyah.numberInSurah,
                            globalNumber = rawAyah.globalNumber,
                            text = cleaned,
                            normalizedText = normalizeArabicForSearch(cleaned),
                            page = rawAyah.page,
                            juz = rawAyah.juz,
                            hizbQuarter = rawAyah.hizbQuarter,
                            sajda = rawAyah.sajda
                        )
                        pageMap.getOrPut(item.page) { mutableListOf() }.add(item)
                        if (!juzFirst.containsKey(item.juz)) {
                            juzFirst[item.juz] = item
                        }
                        val hizbNum = ((item.hizbQuarter - 1) / 4) + 1
                        if (!hizbFirst.containsKey(hizbNum)) {
                            hizbFirst[hizbNum] = item
                        }
                        item
                    }
                    QuranSurah(
                        number = rawSurah.number,
                        name = rawSurah.name,
                        cleanName = normalizeArabicForSearch(rawSurah.name),
                        englishName = rawSurah.englishName,
                        isMeccan = rawSurah.type.equals("Meccan", ignoreCase = true),
                        ayahCount = ayahs.size,
                        startPage = ayahs.firstOrNull()?.page ?: 1,
                        startJuz = ayahs.firstOrNull()?.juz ?: 1,
                        ayahs = ayahs
                    )
                }

                cachedJuzList = (1..30).mapNotNull { j ->
                    juzFirst[j]?.let { a ->
                        JuzEntry(
                            juzNumber = j,
                            startSurahNumber = a.surahNumber,
                            startSurahName = a.surahName,
                            startAyahNumber = a.numberInSurah,
                            startPage = a.page
                        )
                    }
                }
                cachedHizbList = (1..60).mapNotNull { h ->
                    hizbFirst[h]?.let { a ->
                        HizbEntry(
                            hizbNumber = h,
                            juzNumber = a.juz,
                            startSurahName = a.surahName,
                            startAyahNumber = a.numberInSurah,
                            startPage = a.page
                        )
                    }
                }
                cachedPages = pageMap
                cachedSurahs = surahs
            }
        }
    }

    private suspend fun ensureTafsirLoaded() {
        if (cachedTafsir != null) return
        withContext(Dispatchers.IO) {
            if (cachedTafsir == null) {
                val raw = context.assets.open("tafsir_muyassar.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                cachedTafsir = json.decodeFromString<List<List<String>>>(raw)
            }
        }
    }

    suspend fun getAllSurahs(): List<QuranSurah> {
        ensureLoaded()
        return cachedSurahs.orEmpty()
    }

    suspend fun getSurah(number: Int): QuranSurah? {
        ensureLoaded()
        return cachedSurahs?.getOrNull(number - 1)
    }

    suspend fun getPageAyahs(page: Int): List<QuranAyah> {
        ensureLoaded()
        return cachedPages?.get(page).orEmpty()
    }

    suspend fun getJuzList(): List<JuzEntry> {
        ensureLoaded()
        return cachedJuzList.orEmpty()
    }

    suspend fun getHizbList(): List<HizbEntry> {
        ensureLoaded()
        return cachedHizbList.orEmpty()
    }

    suspend fun getTafsir(surahNumber: Int, ayahNumber: Int): String {
        ensureTafsirLoaded()
        return cachedTafsir?.getOrNull(surahNumber - 1)?.getOrNull(ayahNumber - 1)
            ?: "التفسير الميسر غير متوفر لهذه الآية."
    }

    suspend fun getAyatAlKursi(): QuranAyah? {
        ensureLoaded()
        return getSurah(2)?.ayahs?.getOrNull(254)
    }

    suspend fun searchQuran(query: String, limit: Int = 50): List<QuranSearchHit> {
        ensureLoaded()
        val norm = normalizeArabicForSearch(query)
        if (norm.isBlank()) return emptyList()
        val results = mutableListOf<QuranSearchHit>()
        val surahs = cachedSurahs.orEmpty()
        for (surah in surahs) {
            for (ayah in surah.ayahs) {
                if (ayah.normalizedText.contains(norm)) {
                    results.add(
                        QuranSearchHit(
                            surahNumber = surah.number,
                            surahName = surah.name,
                            ayahNumber = ayah.numberInSurah,
                            page = ayah.page,
                            text = ayah.text
                        )
                    )
                    if (results.size >= limit) return results
                }
            }
        }
        return results
    }

    companion object {
        const val BASMALA_UTHMANI = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        const val TOTAL_MUSHAF_PAGES = 604

        fun cleanAyahText(surahNumber: Int, ayahNumber: Int, rawText: String): String {
            val noBom = rawText.replace("\uFEFF", "").trim()
            if (surahNumber != 1 && surahNumber != 9 && ayahNumber == 1) {
                if (noBom.startsWith(BASMALA_UTHMANI)) {
                    return noBom.removePrefix(BASMALA_UTHMANI).trim()
                }
            }
            return noBom
        }

        fun toArabicIndicDigits(number: Int): String {
            val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
            return number.toString().map { ch ->
                if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
            }.joinToString("")
        }

        fun normalizeArabicForSearch(input: String): String {
            return input
                .replace("\uFEFF", "")
                .replace(Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ٱ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .replace("سورة ", "")
                .trim()
        }
    }
}
