package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_prefs")

@Serializable
data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val darkMode: Int = 1, // 0=System, 1=Ivory Light (default), 2=Dark, 3=GreenWhite
    val mushafNightMode: Boolean = false,
    val mushafPageMode: Boolean = true, // true=604 pages Mushaf, false=Surah reading mode
    val quranFontScale: Float = 1.0f,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val lastReadPage: Int = 1,
    val selectedGovernorateId: String = "damascus",
    val useGpsLocation: Boolean = false,
    val gpsLat: Double = 33.5138,
    val gpsLon: Double = 36.2765,
    val gpsCityLabel: String = "دمشق",
    val calculationMethodId: String = "SYRIA_AWQAF",
    val asrMadhhab: String = "SHAFI",
    val use24HourFormat: Boolean = false,
    val hijriDayOffset: Int = 0,
    val selectedReciterId: String = "alafasy",
    val lastAudioSurah: Int = 1,
    val lastAudioPositionMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val selectedMuadhinId: String = "makkah",
    val adhanEnabledGlobal: Boolean = true,
    val adhanVolume: Float = 1.0f,
    val adhanVibrate: Boolean = true,
    val tasbihHaptic: Boolean = true,
    val tasbihSound: Boolean = true,
    val tasbihActiveDhikr: String = "سبحان الله",
    val tasbihCurrentCount: Int = 0,
    val tasbihTarget: Int = 33,
    val morningAzkarReminder: Boolean = true,
    val eveningAzkarReminder: Boolean = true,
    val salawatReminderEnabled: Boolean = true,
    val kahfReminderEnabled: Boolean = true,
    val mulkReminderEnabled: Boolean = true,
    val kursiReminderEnabled: Boolean = true,
    val deceasedReminderEnabled: Boolean = true,
    val occasionsReminderEnabled: Boolean = true,
    val occasionAdvanceDays: Int = 2,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 4
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING = booleanPreferencesKey("onboarding_completed")
        val DARK_MODE = intPreferencesKey("dark_mode")
        val MUSHAF_NIGHT = booleanPreferencesKey("mushaf_night")
        val MUSHAF_PAGE_MODE = booleanPreferencesKey("mushaf_page_mode")
        val FONT_SCALE = floatPreferencesKey("quran_font_scale")
        val LAST_SURAH = intPreferencesKey("last_read_surah")
        val LAST_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_PAGE = intPreferencesKey("last_read_page")
        val GOV_ID = stringPreferencesKey("selected_gov_id")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val GPS_LAT = doublePreferencesKey("gps_lat")
        val GPS_LON = doublePreferencesKey("gps_lon")
        val GPS_CITY = stringPreferencesKey("gps_city")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHHAB = stringPreferencesKey("asr_madhhab")
        val USE_24H = booleanPreferencesKey("use_24h")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val LAST_AUDIO_SURAH = intPreferencesKey("last_audio_surah")
        val LAST_AUDIO_POS = longPreferencesKey("last_audio_pos")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val MUADHIN_ID = stringPreferencesKey("muadhin_id")
        val ADHAN_GLOBAL = booleanPreferencesKey("adhan_global")
        val ADHAN_VOL = floatPreferencesKey("adhan_vol")
        val ADHAN_VIB = booleanPreferencesKey("adhan_vib")
        val TASBIH_HAPTIC = booleanPreferencesKey("tasbih_haptic")
        val TASBIH_SOUND = booleanPreferencesKey("tasbih_sound")
        val TASBIH_DHIKR = stringPreferencesKey("tasbih_dhikr")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val REM_MORNING = booleanPreferencesKey("rem_morning")
        val REM_EVENING = booleanPreferencesKey("rem_evening")
        val REM_SALAWAT = booleanPreferencesKey("rem_salawat")
        val REM_KAHF = booleanPreferencesKey("rem_kahf")
        val REM_MULK = booleanPreferencesKey("rem_mulk")
        val REM_KURSI = booleanPreferencesKey("rem_kursi")
        val REM_DECEASED = booleanPreferencesKey("rem_deceased")
        val REM_OCCASIONS = booleanPreferencesKey("rem_occasions")
        val OCCASION_DAYS = intPreferencesKey("occasion_days")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { p ->
        UserPreferences(
            onboardingCompleted = p[Keys.ONBOARDING] ?: false,
            darkMode = p[Keys.DARK_MODE] ?: 1,
            mushafNightMode = p[Keys.MUSHAF_NIGHT] ?: false,
            mushafPageMode = p[Keys.MUSHAF_PAGE_MODE] ?: true,
            quranFontScale = p[Keys.FONT_SCALE] ?: 1.0f,
            lastReadSurah = p[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = p[Keys.LAST_AYAH] ?: 1,
            lastReadPage = p[Keys.LAST_PAGE] ?: 1,
            selectedGovernorateId = p[Keys.GOV_ID] ?: "damascus",
            useGpsLocation = p[Keys.USE_GPS] ?: false,
            gpsLat = p[Keys.GPS_LAT] ?: 33.5138,
            gpsLon = p[Keys.GPS_LON] ?: 36.2765,
            gpsCityLabel = p[Keys.GPS_CITY] ?: "دمشق",
            calculationMethodId = p[Keys.CALC_METHOD] ?: "SYRIA_AWQAF",
            asrMadhhab = p[Keys.ASR_MADHHAB] ?: "SHAFI",
            use24HourFormat = p[Keys.USE_24H] ?: false,
            hijriDayOffset = p[Keys.HIJRI_OFFSET] ?: 0,
            selectedReciterId = p[Keys.RECITER_ID] ?: "alafasy",
            lastAudioSurah = p[Keys.LAST_AUDIO_SURAH] ?: 1,
            lastAudioPositionMs = p[Keys.LAST_AUDIO_POS] ?: 0L,
            playbackSpeed = p[Keys.PLAYBACK_SPEED] ?: 1.0f,
            selectedMuadhinId = p[Keys.MUADHIN_ID] ?: "makkah",
            adhanEnabledGlobal = p[Keys.ADHAN_GLOBAL] ?: true,
            adhanVolume = p[Keys.ADHAN_VOL] ?: 1.0f,
            adhanVibrate = p[Keys.ADHAN_VIB] ?: true,
            tasbihHaptic = p[Keys.TASBIH_HAPTIC] ?: true,
            tasbihSound = p[Keys.TASBIH_SOUND] ?: true,
            tasbihActiveDhikr = p[Keys.TASBIH_DHIKR] ?: "سبحان الله",
            tasbihCurrentCount = p[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = p[Keys.TASBIH_TARGET] ?: 33,
            morningAzkarReminder = p[Keys.REM_MORNING] ?: true,
            eveningAzkarReminder = p[Keys.REM_EVENING] ?: true,
            salawatReminderEnabled = p[Keys.REM_SALAWAT] ?: true,
            kahfReminderEnabled = p[Keys.REM_KAHF] ?: true,
            mulkReminderEnabled = p[Keys.REM_MULK] ?: true,
            kursiReminderEnabled = p[Keys.REM_KURSI] ?: true,
            deceasedReminderEnabled = p[Keys.REM_DECEASED] ?: true,
            occasionsReminderEnabled = p[Keys.REM_OCCASIONS] ?: true,
            occasionAdvanceDays = p[Keys.OCCASION_DAYS] ?: 2,
            quietStartHour = p[Keys.QUIET_START] ?: 23,
            quietEndHour = p[Keys.QUIET_END] ?: 4
        )
    }

    suspend fun getOnce(): UserPreferences = preferencesFlow.first()

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING] = completed }
    }

    suspend fun setDarkMode(mode: Int) {
        context.dataStore.edit { it[Keys.DARK_MODE] = mode }
    }

    suspend fun setMushafNightMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSHAF_NIGHT] = enabled }
    }

    suspend fun setMushafPageMode(pageMode: Boolean) {
        context.dataStore.edit { it[Keys.MUSHAF_PAGE_MODE] = pageMode }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.75f, 1.85f) }
    }

    suspend fun updateLastRead(surah: Int, ayah: Int, page: Int) {
        context.dataStore.edit {
            it[Keys.LAST_SURAH] = surah
            it[Keys.LAST_AYAH] = ayah
            it[Keys.LAST_PAGE] = page
        }
    }

    suspend fun setGovernorate(id: String) {
        context.dataStore.edit {
            it[Keys.GOV_ID] = id
            it[Keys.USE_GPS] = false
        }
    }

    suspend fun setGpsLocation(lat: Double, lon: Double, cityLabel: String) {
        context.dataStore.edit {
            it[Keys.USE_GPS] = true
            it[Keys.GPS_LAT] = lat
            it[Keys.GPS_LON] = lon
            it[Keys.GPS_CITY] = cityLabel
        }
    }

    suspend fun setCalculationMethod(methodId: String) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = methodId }
    }

    suspend fun setAsrMadhhab(madhhab: String) {
        context.dataStore.edit { it[Keys.ASR_MADHHAB] = madhhab }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.dataStore.edit { it[Keys.USE_24H] = use24Hour }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun updateLastAudio(surah: Int, positionMs: Long) {
        context.dataStore.edit {
            it[Keys.LAST_AUDIO_SURAH] = surah
            it[Keys.LAST_AUDIO_POS] = positionMs
        }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    suspend fun setMuadhin(muadhinId: String) {
        context.dataStore.edit { it[Keys.MUADHIN_ID] = muadhinId }
    }

    suspend fun setAdhanGlobal(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADHAN_GLOBAL] = enabled }
    }

    suspend fun setAdhanAudioPrefs(volume: Float, vibrate: Boolean) {
        context.dataStore.edit {
            it[Keys.ADHAN_VOL] = volume.coerceIn(0.1f, 1.0f)
            it[Keys.ADHAN_VIB] = vibrate
        }
    }

    suspend fun updateTasbihState(dhikr: String, count: Int, target: Int) {
        context.dataStore.edit {
            it[Keys.TASBIH_DHIKR] = dhikr
            it[Keys.TASBIH_COUNT] = count
            it[Keys.TASBIH_TARGET] = target
        }
    }

    suspend fun setTasbihFeedback(haptic: Boolean, sound: Boolean) {
        context.dataStore.edit {
            it[Keys.TASBIH_HAPTIC] = haptic
            it[Keys.TASBIH_SOUND] = sound
        }
    }

    suspend fun updateReminders(
        morning: Boolean? = null,
        evening: Boolean? = null,
        salawat: Boolean? = null,
        kahf: Boolean? = null,
        mulk: Boolean? = null,
        kursi: Boolean? = null,
        deceased: Boolean? = null,
        occasions: Boolean? = null,
        occasionAdvanceDays: Int? = null
    ) {
        context.dataStore.edit { p ->
            morning?.let { p[Keys.REM_MORNING] = it }
            evening?.let { p[Keys.REM_EVENING] = it }
            salawat?.let { p[Keys.REM_SALAWAT] = it }
            kahf?.let { p[Keys.REM_KAHF] = it }
            mulk?.let { p[Keys.REM_MULK] = it }
            kursi?.let { p[Keys.REM_KURSI] = it }
            deceased?.let { p[Keys.REM_DECEASED] = it }
            occasions?.let { p[Keys.REM_OCCASIONS] = it }
            occasionAdvanceDays?.let { p[Keys.OCCASION_DAYS] = it.coerceIn(1, 5) }
        }
    }

    suspend fun restoreFromBackup(prefs: UserPreferences) {
        context.dataStore.edit { p ->
            p[Keys.DARK_MODE] = prefs.darkMode
            p[Keys.MUSHAF_NIGHT] = prefs.mushafNightMode
            p[Keys.MUSHAF_PAGE_MODE] = prefs.mushafPageMode
            p[Keys.FONT_SCALE] = prefs.quranFontScale
            p[Keys.LAST_SURAH] = prefs.lastReadSurah
            p[Keys.LAST_AYAH] = prefs.lastReadAyah
            p[Keys.LAST_PAGE] = prefs.lastReadPage
            p[Keys.GOV_ID] = prefs.selectedGovernorateId
            p[Keys.CALC_METHOD] = prefs.calculationMethodId
            p[Keys.ASR_MADHHAB] = prefs.asrMadhhab
            p[Keys.USE_24H] = prefs.use24HourFormat
            p[Keys.HIJRI_OFFSET] = prefs.hijriDayOffset
            p[Keys.RECITER_ID] = prefs.selectedReciterId
            p[Keys.MUADHIN_ID] = prefs.selectedMuadhinId
            p[Keys.ADHAN_GLOBAL] = prefs.adhanEnabledGlobal
            p[Keys.ADHAN_VOL] = prefs.adhanVolume
            p[Keys.ADHAN_VIB] = prefs.adhanVibrate
            p[Keys.TASBIH_HAPTIC] = prefs.tasbihHaptic
            p[Keys.TASBIH_SOUND] = prefs.tasbihSound
            p[Keys.TASBIH_DHIKR] = prefs.tasbihActiveDhikr
            p[Keys.TASBIH_COUNT] = prefs.tasbihCurrentCount
            p[Keys.TASBIH_TARGET] = prefs.tasbihTarget
            p[Keys.REM_MORNING] = prefs.morningAzkarReminder
            p[Keys.REM_EVENING] = prefs.eveningAzkarReminder
            p[Keys.REM_SALAWAT] = prefs.salawatReminderEnabled
            p[Keys.REM_KAHF] = prefs.kahfReminderEnabled
            p[Keys.REM_MULK] = prefs.mulkReminderEnabled
            p[Keys.REM_KURSI] = prefs.kursiReminderEnabled
            p[Keys.REM_DECEASED] = prefs.deceasedReminderEnabled
            p[Keys.REM_OCCASIONS] = prefs.occasionsReminderEnabled
            p[Keys.OCCASION_DAYS] = prefs.occasionAdvanceDays
        }
    }
}
