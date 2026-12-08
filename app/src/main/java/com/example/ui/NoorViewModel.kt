package com.example.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NoorWaRahmaApp
import com.example.data.audio.AudioCatalog
import com.example.data.audio.MuadhinVoice
import com.example.data.audio.QuranReciter
import com.example.data.content.AzkarData
import com.example.data.content.DhikrItem
import com.example.data.content.DuaItem
import com.example.data.content.DuasData
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomDhikrEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PrayerConfigEntity
import com.example.data.local.ReadingLogEntity
import com.example.data.local.TasbihSessionEntity
import com.example.data.local.UserPreferences
import com.example.data.network.ChatMessagePayload
import com.example.data.quran.HizbEntry
import com.example.data.quran.JuzEntry
import com.example.data.quran.QuranAyah
import com.example.data.quran.QuranSearchHit
import com.example.data.quran.QuranSurah
import com.example.domain.calendar.HijriCalendarEngine
import com.example.domain.calendar.HijriDateInfo
import com.example.domain.calendar.IslamicOccasion
import com.example.domain.prayer.DailyPrayerSchedule
import com.example.domain.prayer.PrayerKey
import com.example.domain.prayer.PrayerTimeEngine
import com.example.domain.prayer.SyriaGovernorates
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GlobalSearchResults(
    val surahs: List<QuranSurah> = emptyList(),
    val ayahs: List<QuranSearchHit> = emptyList(),
    val azkar: List<DhikrItem> = emptyList(),
    val duas: List<DuaItem> = emptyList()
)

data class AssistantChatItem(
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val retryPrompt: String? = null
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NoorWaRahmaApp
    private val container = app.container
    private val dao = container.dao
    private val prefsRepo = container.prefsRepo
    val quranRepo = container.quranRepo
    val playerController = container.playerController
    val downloadManager = container.downloadManager

    val prefs: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = dao.observeBookmarks().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val favorites: StateFlow<List<FavoriteEntity>> = dao.observeFavorites().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val tasbihSessions: StateFlow<List<TasbihSessionEntity>> = dao.observeTasbihSessions().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val todayIso: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())

    val dailyTasbihTotal: StateFlow<Int> = dao.observeDailyTasbihTotal(todayIso).stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )

    val customDhikrs: StateFlow<List<CustomDhikrEntity>> = dao.observeCustomDhikrs().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val prayerConfigs: StateFlow<List<PrayerConfigEntity>> = dao.observePrayerConfigs().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val downloadedAudio: StateFlow<List<DownloadedAudioEntity>> = dao.observeDownloadedAudio().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val readingLogs: StateFlow<List<ReadingLogEntity>> = dao.observeReadingLogs().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _surahs = MutableStateFlow<List<QuranSurah>>(emptyList())
    val surahs: StateFlow<List<QuranSurah>> = _surahs.asStateFlow()

    private val _juzList = MutableStateFlow<List<JuzEntry>>(emptyList())
    val juzList: StateFlow<List<JuzEntry>> = _juzList.asStateFlow()

    private val _hizbList = MutableStateFlow<List<HizbEntry>>(emptyList())
    val hizbList: StateFlow<List<HizbEntry>> = _hizbList.asStateFlow()

    private val _ayatAlKursi = MutableStateFlow<QuranAyah?>(null)
    val ayatAlKursi: StateFlow<QuranAyah?> = _ayatAlKursi.asStateFlow()

    private val _searchResults = MutableStateFlow(GlobalSearchResults())
    val searchResults: StateFlow<GlobalSearchResults> = _searchResults.asStateFlow()

    private val _assistantMessages = MutableStateFlow(
        listOf(
            AssistantChatItem(
                isUser = false,
                text = "أهلاً بك في «المساعد الإسلامي» ضمن تطبيق نور ورحمة.\nيمكنني مساعدتك في شرح المصطلحات الإسلامية، وإرشادك للأذكار والأدعية الموثقة، مع بيان الخلاف الفقهي وإحالة المسائل الدقيقة لأهل العلم."
            )
        )
    )
    val assistantMessages: StateFlow<List<AssistantChatItem>> = _assistantMessages.asStateFlow()

    private val _assistantLoading = MutableStateFlow(false)
    val assistantLoading: StateFlow<Boolean> = _assistantLoading.asStateFlow()

    private val _assistantStatusHint = MutableStateFlow<String?>(null)
    val assistantStatusHint: StateFlow<String?> = _assistantStatusHint.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isLocatingGps = MutableStateFlow(false)
    val isLocatingGps: StateFlow<Boolean> = _isLocatingGps.asStateFlow()

    private data class LocationQuad(
        val lat: Double,
        val lon: Double,
        val city: String,
        val country: String
    )

    val prayerSchedule: StateFlow<DailyPrayerSchedule> = combine(
        prefs, prayerConfigs, _nowMillis
    ) { p, cfgs, now ->
        val cfgMap = cfgs.associateBy { it.prayerKey }
        val loc = if (p.useGpsLocation) {
            LocationQuad(p.gpsLat, p.gpsLon, p.gpsCityLabel, "الموقع التلقائي (GPS)")
        } else {
            val gov = SyriaGovernorates.findById(p.selectedGovernorateId)
            LocationQuad(gov.latitude, gov.longitude, gov.nameAr, gov.countryAr)
        }
        PrayerTimeEngine.computeSchedule(
            latitude = loc.lat,
            longitude = loc.lon,
            locationLabel = loc.city,
            countryLabel = loc.country,
            methodId = p.calculationMethodId,
            asrMadhhab = p.asrMadhhab,
            configs = cfgMap,
            nowMillis = now,
            use24HourFormat = p.use24HourFormat
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrayerTimeEngine.computeSchedule(
            33.5138, 36.2765, "دمشق", "الجمهورية العربية السورية",
            "SYRIA_AWQAF", "SHAFI", emptyMap(), use24HourFormat = false
        )
    )

    val hijriDate: StateFlow<HijriDateInfo> = combine(prefs, _nowMillis) { p, now ->
        HijriCalendarEngine.getHijriDate(now, p.hijriDayOffset)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HijriCalendarEngine.getHijriDate())

    val upcomingOccasions: StateFlow<List<IslamicOccasion>> = combine(prefs, _nowMillis) { p, now ->
        HijriCalendarEngine.getUpcomingOccasions(now, p.hijriDayOffset)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            quranRepo.ensureLoaded()
            _surahs.value = quranRepo.getAllSurahs()
            _juzList.value = quranRepo.getJuzList()
            _hizbList.value = quranRepo.getHizbList()
            _ayatAlKursi.value = quranRepo.getAyatAlKursi()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(true)
            container.alarmScheduler.scheduleAll()
        }
    }

    // Quran actions
    fun setMushafPageMode(isPageMode: Boolean) = viewModelScope.launch {
        prefsRepo.setMushafPageMode(isPageMode)
    }

    fun toggleMushafNightMode() = viewModelScope.launch {
        prefsRepo.setMushafNightMode(!prefs.value.mushafNightMode)
    }

    fun adjustFontScale(delta: Float) = viewModelScope.launch {
        prefsRepo.setFontScale(prefs.value.quranFontScale + delta)
    }

    fun saveLastRead(surah: Int, ayah: Int, page: Int) = viewModelScope.launch {
        prefsRepo.updateLastRead(surah, ayah, page)
    }

    fun addBookmark(surah: Int, ayah: Int, page: Int, surahName: String) = viewModelScope.launch {
        dao.insertBookmark(
            BookmarkEntity(
                surahNumber = surah,
                ayahNumber = ayah,
                pageNumber = page,
                surahName = surahName
            )
        )
        _statusMessage.value = "تمت إضافة الإشارة المرجعية ($surahName - آية $ayah)"
    }

    fun deleteBookmark(id: Int) = viewModelScope.launch { dao.deleteBookmark(id) }

    fun logReadingSession(surah: Int, surahName: String, page: Int, dedicated: Boolean) =
        viewModelScope.launch {
            dao.insertReadingLog(
                ReadingLogEntity(
                    surahNumber = surah,
                    surahName = surahName,
                    pageNumber = page,
                    dedicatedToDeceased = dedicated
                )
            )
            if (dedicated) {
                _statusMessage.value = "تم تسجيل قراءتك مع الدعاء بالقبول والرحمة"
            }
        }

    // Favorites
    fun toggleFavorite(id: String, type: String, title: String, content: String, source: String) =
        viewModelScope.launch {
            val exists = favorites.value.any { it.id == id }
            if (exists) {
                dao.deleteFavorite(id)
                _statusMessage.value = "تمت الإزالة من المفضلة"
            } else {
                dao.upsertFavorite(
                    FavoriteEntity(id = id, type = type, title = title, content = content, source = source)
                )
                _statusMessage.value = "تم الحفظ في المفضلة"
            }
        }

    // Tasbih
    fun incrementTasbih() {
        val current = prefs.value
        val nextCount = current.tasbihCurrentCount + 1
        if (current.tasbihHaptic) triggerTasbihHaptic(nextCount == current.tasbihTarget)
        if (current.tasbihSound) playTasbihClick()
        viewModelScope.launch {
            prefsRepo.updateTasbihState(current.tasbihActiveDhikr, nextCount, current.tasbihTarget)
            if (nextCount == current.tasbihTarget) {
                dao.insertTasbihSession(
                    TasbihSessionEntity(
                        dhikrText = current.tasbihActiveDhikr,
                        count = nextCount,
                        target = current.tasbihTarget,
                        dateIso = todayIso
                    )
                )
            }
        }
    }

    fun resetTasbih() = viewModelScope.launch {
        val current = prefs.value
        if (current.tasbihCurrentCount > 0 && current.tasbihCurrentCount != current.tasbihTarget) {
            dao.insertTasbihSession(
                TasbihSessionEntity(
                    dhikrText = current.tasbihActiveDhikr,
                    count = current.tasbihCurrentCount,
                    target = current.tasbihTarget,
                    dateIso = todayIso
                )
            )
        }
        prefsRepo.updateTasbihState(current.tasbihActiveDhikr, 0, current.tasbihTarget)
    }

    fun setTasbihDhikrAndTarget(dhikr: String, target: Int) = viewModelScope.launch {
        prefsRepo.updateTasbihState(dhikr, 0, target)
    }

    fun setTasbihFeedback(haptic: Boolean, sound: Boolean) = viewModelScope.launch {
        prefsRepo.setTasbihFeedback(haptic, sound)
    }

    fun addCustomDhikr(text: String, target: Int) = viewModelScope.launch {
        if (text.isNotBlank()) {
            dao.insertCustomDhikr(CustomDhikrEntity(text = text.trim(), defaultTarget = target))
        }
    }

    fun deleteCustomDhikr(id: Int) = viewModelScope.launch { dao.deleteCustomDhikr(id) }

    private fun triggerTasbihHaptic(isTargetReached: Boolean) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (app.getSystemService(Application.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                app.getSystemService(Application.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ms = if (isTargetReached) 120L else 28L
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    private fun playTasbihClick() {
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_SYSTEM, 35)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP, 25)
        }
    }

    // Prayer & Location settings
    fun selectGovernorate(govId: String) = viewModelScope.launch {
        prefsRepo.setGovernorate(govId)
        container.alarmScheduler.scheduleAll()
    }

    @SuppressLint("MissingPermission")
    fun detectGpsLocation() {
        val hasFine = ContextCompat.checkSelfPermission(
            app, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            app, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) {
            _statusMessage.value = "يرجى السماح بصلاحية الموقع أولاً لتحديد موقعك تلقائياً."
            return
        }

        val lm = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!LocationManagerCompat.isLocationEnabled(lm)) {
            _statusMessage.value = "خدمة الموقع (GPS) متوقفة في جهازك؛ يرجى تفعيلها ثم المحاولة مجدداً."
            return
        }

        if (_isLocatingGps.value) return
        _isLocatingGps.value = true

        viewModelScope.launch {
            try {
                val loc = acquireBestLocation(lm)
                if (loc != null) {
                    val label = resolveCityName(loc.latitude, loc.longitude)
                    prefsRepo.setGpsLocation(loc.latitude, loc.longitude, label)
                    container.alarmScheduler.scheduleAll()
                    _statusMessage.value = "تم تحديد الموقع بنجاح: $label"
                } else {
                    _statusMessage.value = "تعذر التقاط إشارة GPS حالياً في المكان المغلق؛ يمكنك اختيار المحافظة يدوياً."
                }
            } finally {
                _isLocatingGps.value = false
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun acquireBestLocation(lm: LocationManager): Location? {
        // 1. Active FusedLocationProviderClient current fix
        val fused = LocationServices.getFusedLocationProviderClient(app)
        val fusedCurrent = withTimeoutOrNull(6500L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }
                fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }
        if (fusedCurrent != null) return fusedCurrent

        // 2. Native LocationManager active single update (works without Google Play Services)
        val providersToTry = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }

        for (provider in providersToTry) {
            val activeLoc = withTimeoutOrNull(4500L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val cs = CancellationSignal()
                    cont.invokeOnCancellation { cs.cancel() }
                    runCatching {
                        LocationManagerCompat.getCurrentLocation(
                            lm,
                            provider,
                            cs,
                            ContextCompat.getMainExecutor(app)
                        ) { location ->
                            if (cont.isActive) cont.resume(location)
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
            if (activeLoc != null) return activeLoc
        }

        // 3. Cached Fused lastLocation or LocationManager best lastKnownLocation
        val fusedLast = withTimeoutOrNull(1500L) {
            suspendCancellableCoroutine<Location?> { cont ->
                fused.lastLocation
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }
        if (fusedLast != null) return fusedLast

        return lm.getProviders(true)
            .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
    }

    private suspend fun resolveCityName(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        val geocoded = withTimeoutOrNull(3000L) {
            runCatching {
                val geocoder = Geocoder(app, Locale("ar"))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine<String?> { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            val first = addresses.firstOrNull()
                            val name = first?.locality ?: first?.subAdminArea ?: first?.adminArea
                            if (cont.isActive) cont.resume(name)
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val list = geocoder.getFromLocation(lat, lon, 1)
                    val first = list?.firstOrNull()
                    first?.locality ?: first?.subAdminArea ?: first?.adminArea
                }
            }.getOrNull()
        }
        if (!geocoded.isNullOrBlank()) return@withContext geocoded

        // Offline / no-Geocoder fallback: match nearest Syrian governorate within 75 km
        val nearestGov = SyriaGovernorates.all
            .map { gov -> gov to haversineKm(lat, lon, gov.latitude, gov.longitude) }
            .minByOrNull { it.second }
        if (nearestGov != null && nearestGov.second <= 75.0) {
            return@withContext nearestGov.first.nameAr
        }

        String.format(Locale.ENGLISH, "موقعي (%.2f, %.2f)", lat, lon)
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    fun setCalculationMethod(methodId: String) = viewModelScope.launch {
        prefsRepo.setCalculationMethod(methodId)
        container.alarmScheduler.scheduleAll()
    }

    fun setAsrMadhhab(madhhab: String) = viewModelScope.launch {
        prefsRepo.setAsrMadhhab(madhhab)
        container.alarmScheduler.scheduleAll()
    }

    fun setUse24HourFormat(use24Hour: Boolean) = viewModelScope.launch {
        prefsRepo.setUse24HourFormat(use24Hour)
    }

    fun updatePrayerConfig(config: PrayerConfigEntity) = viewModelScope.launch {
        dao.upsertPrayerConfig(config)
        container.alarmScheduler.scheduleAll()
    }

    fun setAdhanGlobal(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAdhanGlobal(enabled)
        container.alarmScheduler.scheduleAll()
    }

    fun setSelectedMuadhin(muadhinId: String) = viewModelScope.launch {
        prefsRepo.setMuadhin(muadhinId)
        PrayerKey.entries.filter { it.isFard }.forEach { key ->
            val current = prayerConfigs.value.firstOrNull { it.prayerKey == key.key }
                ?: PrayerConfigEntity(key.key)
            dao.upsertPrayerConfig(current.copy(muadhinId = muadhinId))
        }
        container.alarmScheduler.scheduleAll()
    }

    fun setAdhanAudioPrefs(volume: Float, vibrate: Boolean) = viewModelScope.launch {
        prefsRepo.setAdhanAudioPrefs(volume, vibrate)
    }

    // Reminders & Appearance
    fun setDarkMode(mode: Int) = viewModelScope.launch { prefsRepo.setDarkMode(mode) }
    fun setHijriOffset(offset: Int) = viewModelScope.launch { prefsRepo.setHijriOffset(offset) }

    fun updateReminders(
        morning: Boolean? = null,
        evening: Boolean? = null,
        salawat: Boolean? = null,
        kahf: Boolean? = null,
        mulk: Boolean? = null,
        kursi: Boolean? = null,
        deceased: Boolean? = null,
        occasions: Boolean? = null,
        occasionAdvanceDays: Int? = null
    ) = viewModelScope.launch {
        prefsRepo.updateReminders(
            morning, evening, salawat, kahf, mulk, kursi, deceased, occasions, occasionAdvanceDays
        )
        container.alarmScheduler.scheduleAll()
    }

    // Audio Downloads
    fun downloadSurah(reciter: QuranReciter, surahNumber: Int, surahName: String) = viewModelScope.launch {
        val res = downloadManager.downloadSurah(reciter, surahNumber, surahName)
        _statusMessage.value = if (res.isSuccess) {
            "تم تنزيل $surahName للاستماع دون إنترنت"
        } else {
            res.exceptionOrNull()?.localizedMessage ?: "فشل تنزيل السورة"
        }
    }

    fun downloadMuadhin(muadhin: MuadhinVoice) = viewModelScope.launch {
        val res = downloadManager.downloadMuadhin(muadhin)
        _statusMessage.value = if (res.isSuccess) {
            "تم تنزيل ${muadhin.nameAr} بنجاح"
        } else {
            res.exceptionOrNull()?.localizedMessage ?: "فشل تنزيل صوت المؤذن"
        }
    }

    fun deleteDownloadedAudio(id: String) = viewModelScope.launch {
        downloadManager.deleteDownload(id)
        _statusMessage.value = "تم حذف الملف الصوتي بنجاح"
    }

    // Search
    fun runGlobalSearch(query: String) = viewModelScope.launch(Dispatchers.Default) {
        if (query.isBlank()) {
            _searchResults.value = GlobalSearchResults()
            return@launch
        }
        val norm = com.example.data.quran.QuranRepository.normalizeArabicForSearch(query)
        val matchedSurahs = _surahs.value.filter {
            it.cleanName.contains(norm) || it.number.toString() == query.trim()
        }
        val matchedAyahs = quranRepo.searchQuran(query, limit = 40)
        val matchedAzkar = AzkarData.items.filter {
            com.example.data.quran.QuranRepository.normalizeArabicForSearch(it.text).contains(norm) ||
                it.source.contains(query, ignoreCase = true)
        }
        val matchedDuas = DuasData.items.filter {
            com.example.data.quran.QuranRepository.normalizeArabicForSearch(it.text).contains(norm) ||
                it.title.contains(query, ignoreCase = true)
        }
        _searchResults.value = GlobalSearchResults(
            surahs = matchedSurahs,
            ayahs = matchedAyahs,
            azkar = matchedAzkar,
            duas = matchedDuas
        )
    }

    // Islamic Assistant
    fun retryAssistantMessage(prompt: String) {
        if (prompt.isBlank() || _assistantLoading.value) return
        sendAssistantMessage(prompt)
    }

    fun sendAssistantMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank() || _assistantLoading.value) return
        _assistantMessages.update { it + AssistantChatItem(isUser = true, text = trimmed) }
        _assistantLoading.value = true
        _assistantStatusHint.value = null

        viewModelScope.launch {
            try {
                val payloadHistory = _assistantMessages.value
                    .drop(1)
                    .filter { !it.isError }
                    .map {
                        ChatMessagePayload(
                            role = if (it.isUser) "user" else "assistant",
                            content = it.text
                        )
                    }
                val result = container.assistantClient.ask(
                    history = payloadHistory,
                    onStatusUpdate = { hint -> _assistantStatusHint.value = hint }
                )
                val err = result.exceptionOrNull()
                if (err == null) {
                    _assistantMessages.update {
                        it + AssistantChatItem(isUser = false, text = result.getOrThrow())
                    }
                } else {
                    val reason = err.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "تعذر الوصول إلى الخادم"
                    _assistantMessages.update {
                        it + AssistantChatItem(
                            isUser = false,
                            text = "$reason\nيمكنك أيضاً استخدام «البحث الإسلامي الشامل» و«مكتبة الأذكار والأدعية» دون إنترنت في أي وقت.",
                            isError = true,
                            retryPrompt = trimmed
                        )
                    }
                }
            } finally {
                _assistantStatusHint.value = null
                _assistantLoading.value = false
            }
        }
    }

    // Backup & Restore
    fun exportBackup(uri: Uri) = viewModelScope.launch {
        val res = container.backupManager.exportToUri(uri)
        _statusMessage.value = if (res.isSuccess) "تم حفظ النسخة الاحتياطية بنجاح" else "تعذر تصدير النسخة الاحتياطية"
    }

    fun importBackup(uri: Uri) = viewModelScope.launch {
        val res = container.backupManager.importFromUri(uri)
        if (res.isSuccess) {
            container.alarmScheduler.scheduleAll()
            _statusMessage.value = "تمت استعادة البيانات بنجاح"
        } else {
            _statusMessage.value = "ملف النسخة الاحتياطية غير صالح"
        }
    }
}
