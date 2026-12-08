package com.example

import com.example.data.content.AzkarData
import com.example.data.content.DuasData
import com.example.data.quran.QuranRepository
import com.example.domain.prayer.PrayerKey
import com.example.domain.prayer.PrayerTimeEngine
import com.example.domain.prayer.SyriaGovernorates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class NoorCoreUnitTest {

    @Test
    fun `syria governorates include all 14 with damascus first`() {
        assertEquals(14, SyriaGovernorates.all.size)
        assertEquals("damascus", SyriaGovernorates.all.first().id)
        assertEquals("دمشق", SyriaGovernorates.findById("unknown").nameAr)
    }

    @Test
    fun `prayer times differ across damascus aleppo and deir ez zor`() {
        val fixedNow = 1_767_268_800_000L // 2026-01-01T12:00:00Z
        val damascus = PrayerTimeEngine.computeSchedule(
            latitude = 33.5138,
            longitude = 36.2765,
            locationLabel = "دمشق",
            countryLabel = "سوريا",
            methodId = "MWL",
            asrMadhhab = "SHAFI",
            configs = emptyMap(),
            nowMillis = fixedNow
        )
        val aleppo = PrayerTimeEngine.computeSchedule(
            latitude = 36.2021,
            longitude = 37.1343,
            locationLabel = "حلب",
            countryLabel = "سوريا",
            methodId = "MWL",
            asrMadhhab = "SHAFI",
            configs = emptyMap(),
            nowMillis = fixedNow
        )
        val deir = PrayerTimeEngine.computeSchedule(
            latitude = 35.3359,
            longitude = 40.1408,
            locationLabel = "دير الزور",
            countryLabel = "سوريا",
            methodId = "MWL",
            asrMadhhab = "SHAFI",
            configs = emptyMap(),
            nowMillis = fixedNow
        )

        assertEquals(6, damascus.prayers.size)
        assertTrue(abs(damascus.qiblaBearing - 164.6) < 1.5)
        // Deir ez-Zor is further east so Fajr/Maghrib are earlier than Damascus
        assertTrue(
            deir.prayers.first { it.prayerKey == PrayerKey.MAGHRIB }.timeMillis <
                damascus.prayers.first { it.prayerKey == PrayerKey.MAGHRIB }.timeMillis
        )
        assertTrue(
            aleppo.prayers.first { it.prayerKey == PrayerKey.FAJR }.timeMillis !=
                damascus.prayers.first { it.prayerKey == PrayerKey.FAJR }.timeMillis
        )
    }

    @Test
    fun `cleanAyahText strips bom and non-fatihah leading basmala`() {
        val fatihah1 = QuranRepository.cleanAyahText(1, 1, "\uFEFFبِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", fatihah1)

        val baqarah1 = QuranRepository.cleanAyahText(2, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ")
        assertEquals("الٓمٓ", baqarah1)

        val tawbah1 = QuranRepository.cleanAyahText(9, 1, "بَرَآءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِۦ")
        assertEquals("بَرَآءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِۦ", tawbah1)
    }

    @Test
    fun `azkar and duas catalogs contain rich offline entries and deceased dedication`() {
        assertEquals(11, AzkarData.categories.size)
        assertTrue(AzkarData.items.size >= 30)
        assertEquals(8, DuasData.categories.size)
        assertTrue(DuasData.items.any { it.categoryId == "deceased" })
        assertFalse(DuasData.DECEASED_FULL_NAME.contains("سكينة"))
        assertTrue(DuasData.DECEASED_FULL_NAME.contains("نفّوس"))
    }

    @Test
    fun `ayah audio url honors selected reciter and theme mode supports green white`() {
        val husary = com.example.data.audio.AudioCatalog.findReciter("husary")
        val url = com.example.data.audio.AudioCatalog.ayahUrl(husary, 2, 255)
        assertEquals("https://everyayah.com/data/Husary_128kbps/002255.mp3", url)

        val minshawi = com.example.data.audio.AudioCatalog.findReciter("minshawi")
        assertEquals(
            "https://everyayah.com/data/Minshawy_Murattal_128kbps/001001.mp3",
            com.example.data.audio.AudioCatalog.ayahUrl(minshawi, 1, 1)
        )

        assertEquals(
            com.example.ui.theme.AppThemeMode.GREEN_WHITE,
            com.example.ui.theme.AppThemeMode.fromCode(3)
        )
    }

    @Test
    fun `syria awqaf calculation method is default and supports 12h vs 24h format`() {
        val firstMethod = PrayerTimeEngine.calculationMethods.first()
        assertEquals("SYRIA_AWQAF", firstMethod.id)
        assertTrue(firstMethod.titleAr.contains("الأوقاف السورية"))
        assertEquals(firstMethod.titleAr, PrayerTimeEngine.getMethodTitle("SYRIA_AWQAF"))

        val fixedNow = 1_767_268_800_000L // 2026-01-01T12:00:00Z
        val schedule12 = PrayerTimeEngine.computeSchedule(
            latitude = 33.5138,
            longitude = 36.2765,
            locationLabel = "دمشق",
            countryLabel = "الجمهورية العربية السورية",
            methodId = "SYRIA_AWQAF",
            asrMadhhab = "SHAFI",
            configs = emptyMap(),
            nowMillis = fixedNow,
            use24HourFormat = false
        )
        val schedule24 = PrayerTimeEngine.computeSchedule(
            latitude = 33.5138,
            longitude = 36.2765,
            locationLabel = "دمشق",
            countryLabel = "الجمهورية العربية السورية",
            methodId = "SYRIA_AWQAF",
            asrMadhhab = "SHAFI",
            configs = emptyMap(),
            nowMillis = fixedNow,
            use24HourFormat = true
        )

        val maghrib12 = schedule12.prayers.first { it.prayerKey == PrayerKey.MAGHRIB }.formattedTime
        val maghrib24 = schedule24.prayers.first { it.prayerKey == PrayerKey.MAGHRIB }.formattedTime
        val fajr12 = schedule12.prayers.first { it.prayerKey == PrayerKey.FAJR }.formattedTime
        val fajr24 = schedule24.prayers.first { it.prayerKey == PrayerKey.FAJR }.formattedTime

        assertTrue(fajr12.endsWith("ص"))
        assertTrue(maghrib12.endsWith("م"))
        assertFalse(fajr24.contains("ص") || fajr24.contains("م"))
        assertFalse(maghrib24.contains("ص") || maghrib24.contains("م"))
        assertTrue(Regex("^\\d{2}:\\d{2}$").matches(maghrib24))
    }

    @Test
    fun `islamic assistant client encodes model and parses completion or error responses`() {
        val client = com.example.data.network.IslamicAssistantClient()
        val payloadJson = client.encodeRequestForTest(
            listOf(com.example.data.network.ChatMessagePayload("user", "ما معنى الصدقة الجارية؟"))
        )
        assertTrue(payloadJson.contains("\"model\":\"deepseek/deepseek-v4.1-flash:free\""))
        assertTrue(payloadJson.contains("\"temperature\":0.3"))
        assertTrue(payloadJson.contains("\"max_tokens\":2048"))

        val sampleJson = """{"error":null,"choices":[{"message":{"content":"الصدقة الجارية عمل صالح يستمر نفعه."}}]}"""
        assertEquals("الصدقة الجارية عمل صالح يستمر نفعه.", client.extractAnswerForTest(sampleJson))

        var nullContentCode: Int? = null
        try {
            client.extractAnswerForTest("""{"choices":[{"finish_reason":"length","message":{"content":null,"reasoning":"thinking"}}]}""")
        } catch (e: com.example.data.network.AssistantHttpException) {
            nullContentCode = e.code
        }
        assertEquals(502, nullContentCode)

        var caughtCode: Int? = null
        try {
            client.extractAnswerForTest("""{"error":{"code":429,"message":"provider capacity is exhausted"}}""")
        } catch (e: com.example.data.network.AssistantHttpException) {
            caughtCode = e.code
        }
        assertEquals(429, caughtCode)
    }

    @Test
    fun `muadhin catalog provides 2 offline voices and 7 verified studio downloadable voices`() {
        val voices = com.example.data.audio.AudioCatalog.muadhins
        assertEquals(9, voices.size)
        val bundled = voices.filter { it.rawResId != null }
        assertEquals(2, bundled.size)
        assertEquals(setOf("makkah", "madinah"), bundled.map { it.id }.toSet())

        val downloadableIds = voices.filter { it.rawResId == null }.map { it.id }.toSet()
        assertEquals(
            setOf(
                "afasy_adhan",
                "nufais_adhan",
                "alaqsa",
                "qatami_adhan",
                "numani_madinah",
                "hamathani_adhan",
                "abdulbasit_adhan"
            ),
            downloadableIds
        )
        assertTrue(voices.filter { it.rawResId == null }.all { it.downloadUrl?.startsWith("https://") == true })
    }

    @Test
    fun `audio validator accepts padded mpeg or id3 files and rejects html or truncated files`() {
        val id3File = java.io.File.createTempFile("test_id3", ".mp3").apply { deleteOnExit() }
        val id3Bytes = ByteArray(9000)
        id3Bytes[0] = 'I'.code.toByte()
        id3Bytes[1] = 'D'.code.toByte()
        id3Bytes[2] = '3'.code.toByte()
        id3File.writeBytes(id3Bytes)
        assertTrue(com.example.data.audio.AudioDownloadManager.isValidAudioFile(id3File))

        val paddedMpeg = java.io.File.createTempFile("test_padded", ".mp3").apply { deleteOnExit() }
        val paddedBytes = ByteArray(9000)
        paddedBytes[120] = 0xFF.toByte()
        paddedBytes[121] = 0xFB.toByte()
        paddedBytes[122] = 0x90.toByte()
        paddedBytes[123] = 0x00.toByte()
        paddedMpeg.writeBytes(paddedBytes)
        assertTrue(com.example.data.audio.AudioDownloadManager.isValidAudioFile(paddedMpeg))

        val htmlFile = java.io.File.createTempFile("test_html", ".mp3").apply { deleteOnExit() }
        val htmlContent = "<!DOCTYPE html><html><body>Error 404</body></html>" + " ".repeat(9000)
        htmlFile.writeText(htmlContent)
        assertFalse(com.example.data.audio.AudioDownloadManager.isValidAudioFile(htmlFile))

        val tinyFile = java.io.File.createTempFile("test_tiny", ".mp3").apply { deleteOnExit() }
        tinyFile.writeBytes(byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 0x04))
        assertFalse(com.example.data.audio.AudioDownloadManager.isValidAudioFile(tinyFile))
    }

    @Test
    fun `default primary theme is daytime ivory light`() {
        val defaultPrefs = com.example.data.local.UserPreferences()
        assertEquals(1, defaultPrefs.darkMode)
        assertEquals(
            com.example.ui.theme.AppThemeMode.IVORY_LIGHT,
            com.example.ui.theme.AppThemeMode.fromCode(defaultPrefs.darkMode)
        )
        assertEquals(
            com.example.ui.theme.AppThemeMode.IVORY_LIGHT,
            com.example.ui.theme.AppThemeMode.fromCode(99)
        )
    }
}
