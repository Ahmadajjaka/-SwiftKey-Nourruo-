package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PrayerConfigEntity
import com.example.data.local.TasbihSessionEntity
import com.example.data.quran.QuranRepository
import com.example.domain.calendar.HijriCalendarEngine
import com.example.service.AlarmReceiver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches noor wa rahma`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("نور ورحمة", context.getString(R.string.app_name))
    }

    @Test
    fun `bundled quran uthmani and tafsir muyassar load completely and accurately`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = QuranRepository(context)
        val surahs = repo.getAllSurahs()

        assertEquals(114, surahs.size)
        assertEquals(6236, surahs.sumOf { it.ayahCount })
        assertEquals(30, repo.getJuzList().size)
        assertEquals(60, repo.getHizbList().size)

        // Al-Fatihah
        val fatihah = repo.getSurah(1)!!
        assertEquals(7, fatihah.ayahCount)
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", fatihah.ayahs[0].text)
        assertEquals("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", fatihah.ayahs[1].text)

        // Al-Baqarah Ayah 1 (no duplicated Basmala) and Ayat al-Kursi
        val baqarah = repo.getSurah(2)!!
        assertEquals(286, baqarah.ayahCount)
        assertEquals("الٓمٓ", baqarah.ayahs[0].text)
        val kursi = repo.getAyatAlKursi()
        assertNotNull(kursi)
        assertTrue(kursi!!.text.contains("ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ"))

        // Al-Ikhlas
        val ikhlas = repo.getSurah(112)!!
        assertEquals(4, ikhlas.ayahCount)
        assertTrue(ikhlas.ayahs[0].text.contains("قُلْ هُوَ ٱللَّهُ أَحَدٌ"))

        // 604 Madani Mushaf pages
        assertTrue(repo.getPageAyahs(1).isNotEmpty())
        assertTrue(repo.getPageAyahs(604).isNotEmpty())

        // Tafsir Muyassar
        val tafsir = repo.getTafsir(1, 2)
        assertTrue(tafsir.isNotBlank() && !tafsir.contains("غير متوفر"))
    }

    @Test
    fun `hijri calendar engine applies offset and computes islamic occasions`() {
        val base = HijriCalendarEngine.getHijriDate(1_767_268_800_000L, offsetDays = 0)
        val shifted = HijriCalendarEngine.getHijriDate(1_767_268_800_000L, offsetDays = 1)
        assertNotEquals(base.formattedFull, shifted.formattedFull)

        val occasions = HijriCalendarEngine.getUpcomingOccasions(1_767_268_800_000L, offsetDays = 0)
        assertTrue(occasions.isNotEmpty())
    }

    @Test
    fun `room database persists bookmarks favorites tasbih sessions and prayer configs`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.noorDao()

        dao.insertBookmark(BookmarkEntity(surahNumber = 18, ayahNumber = 1, pageNumber = 293, surahName = "سُورَةُ الكَهْفِ"))
        dao.upsertFavorite(FavoriteEntity(id = "dua_1", type = "DUA", title = "دعاء", content = "اللهم اغفر لها", source = "مأثور"))
        dao.insertTasbihSession(TasbihSessionEntity(dhikrText = "سبحان الله", count = 33, target = 33, dateIso = "2026-12-08"))
        dao.upsertPrayerConfig(PrayerConfigEntity(prayerKey = "FAJR", adhanEnabled = true, preReminder10Min = true, offsetMinutes = -2))

        assertEquals(1, dao.observeBookmarks().first().size)
        assertEquals(1, dao.observeFavorites().first().size)
        assertEquals(33, dao.observeDailyTasbihTotal("2026-12-08").first())
        assertEquals(-2, dao.observePrayerConfigs().first().first().offsetMinutes)
        db.close()
    }

    @Test
    fun `alarm receiver guards against duplicate adhan triggers on same day`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val receiver = AlarmReceiver()
        val intent = Intent(AlarmReceiver.ACTION_ADHAN).apply {
            putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, "FAJR")
            putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, "الفجر")
            putExtra(AlarmReceiver.EXTRA_CITY_NAME, "دمشق")
            putExtra(AlarmReceiver.EXTRA_MUADHIN_ID, "makkah")
        }
        receiver.onReceive(context, intent)
        val prefs = context.getSharedPreferences("noor_alarm_guard", Context.MODE_PRIVATE)
        val savedKey = prefs.getString("last_adhan_key", null)
        assertNotNull(savedKey)
        assertTrue(savedKey!!.endsWith("_FAJR"))
    }

    @get:org.junit.Rule
    val composeRule = androidx.compose.ui.test.junit4.createAndroidComposeRule<MainActivity>()

    @Test
    fun `main activity renders splash onboarding home and prayer times without crashes`() {
        // Advance Compose frame clock across SplashScreen fade (750ms) + delay (1500ms)
        repeat(30) {
            composeRule.mainClock.advanceTimeBy(100L)
        }
        composeRule.waitForIdle()

        // Advance from onboarding to home (scroll if needed)
        val continueNodes = composeRule.onAllNodes(
            hasTestTag("continue_to_home_button")
        ).fetchSemanticsNodes()
        if (continueNodes.isNotEmpty()) {
            composeRule.onNode(hasTestTag("continue_to_home_button"))
                .performScrollTo()
                .performClick()
            composeRule.waitForIdle()
        }

        // Verify HomeScreen next prayer countdown flows strictly Right-to-Left (Hours -> Minutes -> Seconds)
        val hoursBounds = composeRule.onNode(hasTestTag("countdown_hours"), useUnmergedTree = true).getUnclippedBoundsInRoot()
        val minutesBounds = composeRule.onNode(hasTestTag("countdown_minutes"), useUnmergedTree = true).getUnclippedBoundsInRoot()
        val secondsBounds = composeRule.onNode(hasTestTag("countdown_seconds"), useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("Expected RTL hours>minutes>seconds, got hours=$hoursBounds, minutes=$minutesBounds, seconds=$secondsBounds", hoursBounds.left > minutesBounds.left)
        assertTrue("Expected RTL minutes>seconds, got minutes=$minutesBounds, seconds=$secondsBounds", minutesBounds.left > secondsBounds.left)

        // Home screen renders mosque backdrop + countdown card; navigate to PrayerTimesScreen
        composeRule.onNode(hasTestTag("home_countdown_card"))
            .assertExists()
            .performClick()
        composeRule.waitForIdle()

        // Verify PrayerTimesScreen renders mosque hero card and clock format toggles cleanly
        composeRule.onNode(hasTestTag("clock_24h_button"))
            .performScrollTo()
            .assertExists()
    }
}
