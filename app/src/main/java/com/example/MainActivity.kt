package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.content.DuasData
import com.example.service.AlarmReceiver
import com.example.ui.NoorViewModel
import com.example.ui.components.MainNavTab
import com.example.ui.components.NoorBottomBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AyatAlKursiScreen
import com.example.ui.screens.AzkarScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicAssistantScreen
import com.example.ui.screens.MemorialScreen
import com.example.ui.screens.MoreMenuScreen
import com.example.ui.screens.MuadhinLibraryScreen
import com.example.ui.screens.OccasionsScreen
import com.example.ui.screens.OnboardingServicesScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranAudioScreen
import com.example.ui.screens.QuranIndexScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.SalawatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.NoorWaRahmaTheme
import kotlinx.serialization.Serializable

@Serializable object SplashRoute
@Serializable object OnboardingRoute
@Serializable object HomeRoute
@Serializable object QuranIndexRoute
@Serializable data class QuranReaderRoute(val page: Int = 1, val surah: Int = 1)
@Serializable object QuranAudioRoute
@Serializable data class AzkarRoute(val categoryId: String = "morning")
@Serializable object DuasRoute
@Serializable object TasbihRoute
@Serializable object PrayerTimesRoute
@Serializable object QiblaRoute
@Serializable object MemorialRoute
@Serializable object OccasionsRoute
@Serializable object SalawatRoute
@Serializable object KursiRoute
@Serializable object SearchRoute
@Serializable object AssistantRoute
@Serializable object MuadhinsRoute
@Serializable object MoreRoute
@Serializable object SettingsRoute
@Serializable object AboutRoute

class MainActivity : ComponentActivity() {

    private val viewModel: NoorViewModel by viewModels()
    private var pendingDeepLinkRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDeepLinkRoute = intent?.getStringExtra(AlarmReceiver.EXTRA_NAVIGATE_ROUTE)

        setContent {
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()
            val themeMode = AppThemeMode.fromCode(prefs.darkMode)

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NoorWaRahmaTheme(themeMode = themeMode) {
                    NoorAppRoot(
                        viewModel = viewModel,
                        pendingDeepLink = pendingDeepLinkRoute,
                        onConsumeDeepLink = { pendingDeepLinkRoute = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra(AlarmReceiver.EXTRA_NAVIGATE_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingDeepLinkRoute = route
        }
    }
}

@Composable
private fun NoorAppRoot(
    viewModel: NoorViewModel,
    pendingDeepLink: String?,
    onConsumeDeepLink: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val juzList by viewModel.juzList.collectAsStateWithLifecycle()
    val hizbList by viewModel.hizbList.collectAsStateWithLifecycle()
    val ayatAlKursi by viewModel.ayatAlKursi.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val tasbihSessions by viewModel.tasbihSessions.collectAsStateWithLifecycle()
    val dailyTasbihTotal by viewModel.dailyTasbihTotal.collectAsStateWithLifecycle()
    val customDhikrs by viewModel.customDhikrs.collectAsStateWithLifecycle()
    val prayerConfigs by viewModel.prayerConfigs.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()
    val schedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val hijriDate by viewModel.hijriDate.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val occasions by viewModel.upcomingOccasions.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val assistantMessages by viewModel.assistantMessages.collectAsStateWithLifecycle()
    val assistantLoading by viewModel.assistantLoading.collectAsStateWithLifecycle()
    val assistantStatusHint by viewModel.assistantStatusHint.collectAsStateWithLifecycle()
    val audioState by viewModel.playerController.state.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadManager.downloadProgress.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isLocatingGps by viewModel.isLocatingGps.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val currentRouteName = when {
        currentDest == null -> "home"
        currentDest.hasRoute<HomeRoute>() -> "home"
        currentDest.hasRoute<QuranIndexRoute>() -> "quran_index"
        currentDest.hasRoute<QuranReaderRoute>() -> "quran_reader"
        currentDest.hasRoute<AzkarRoute>() -> "azkar"
        currentDest.hasRoute<TasbihRoute>() -> "tasbih"
        currentDest.hasRoute<MoreRoute>() -> "more"
        currentDest.hasRoute<PrayerTimesRoute>() -> "prayer_times"
        currentDest.hasRoute<QiblaRoute>() -> "qibla"
        currentDest.hasRoute<DuasRoute>() -> "duas"
        currentDest.hasRoute<MemorialRoute>() -> "memorial"
        currentDest.hasRoute<OccasionsRoute>() -> "occasions"
        currentDest.hasRoute<SalawatRoute>() -> "salawat"
        currentDest.hasRoute<SearchRoute>() -> "search"
        currentDest.hasRoute<AssistantRoute>() -> "assistant"
        currentDest.hasRoute<QuranAudioRoute>() -> "audio_player"
        currentDest.hasRoute<MuadhinsRoute>() -> "muadhins"
        currentDest.hasRoute<SettingsRoute>() -> "settings"
        currentDest.hasRoute<AboutRoute>() -> "about"
        else -> "more"
    }

    val showBottomBar = currentDest != null &&
        !currentDest.hasRoute<SplashRoute>() &&
        !currentDest.hasRoute<OnboardingRoute>() &&
        !currentDest.hasRoute<QuranReaderRoute>()

    LaunchedEffect(pendingDeepLink, currentDest) {
        val dl = pendingDeepLink
        if (!dl.isNullOrBlank() &&
            currentDest != null &&
            !currentDest.hasRoute<SplashRoute>() &&
            !currentDest.hasRoute<OnboardingRoute>()
        ) {
            navigateToDeepLink(navController, dl)
            onConsumeDeepLink()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NoorBottomBar(
                    currentRoute = currentRouteName,
                    onSelectTab = { tab ->
                        val target: Any = when (tab) {
                            MainNavTab.HOME -> HomeRoute
                            MainNavTab.QURAN -> QuranIndexRoute
                            MainNavTab.AZKAR -> AzkarRoute("morning")
                            MainNavTab.TASBIH -> TasbihRoute
                            MainNavTab.MORE -> MoreRoute
                        }
                        navController.navigate(target) {
                            popUpTo<HomeRoute> { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else innerPadding.calculateBottomPadding() * 0f)
        ) {
            NavHost(
                navController = navController,
                startDestination = SplashRoute
            ) {
                composable<SplashRoute> {
                    SplashScreen(
                        onFinished = {
                            val next: Any = if (prefs.onboardingCompleted) HomeRoute else OnboardingRoute
                            navController.navigate(next) {
                                popUpTo<SplashRoute> { inclusive = true }
                            }
                        }
                    )
                }

                composable<OnboardingRoute> {
                    OnboardingServicesScreen(
                        onFinishOnboarding = {
                            viewModel.completeOnboarding()
                            navController.navigate(HomeRoute) {
                                popUpTo<OnboardingRoute> { inclusive = true }
                            }
                        },
                        onRequestGpsUpdate = { viewModel.detectGpsLocation() }
                    )
                }

                composable<HomeRoute> {
                    HomeScreen(
                        hijriDate = hijriDate,
                        nowMillis = nowMillis,
                        schedule = schedule,
                        onOpenQuran = { navController.navigate(QuranIndexRoute) },
                        onOpenAzkar = { navController.navigate(AzkarRoute("morning")) },
                        onOpenTasbih = { navController.navigate(TasbihRoute) },
                        onOpenDuas = { navController.navigate(DuasRoute) },
                        onOpenPrayerTimes = { navController.navigate(PrayerTimesRoute) },
                        onOpenQibla = { navController.navigate(QiblaRoute) },
                        onOpenAudio = { navController.navigate(QuranAudioRoute) },
                        onOpenOccasions = { navController.navigate(OccasionsRoute) },
                        onOpenMemorial = { navController.navigate(MemorialRoute) },
                        onOpenSearch = { navController.navigate(SearchRoute) },
                        onOpenAssistant = { navController.navigate(AssistantRoute) },
                        onRequestGpsUpdate = { viewModel.detectGpsLocation() }
                    )
                }

                composable<QuranIndexRoute> {
                    QuranIndexScreen(
                        surahs = surahs,
                        juzList = juzList,
                        hizbList = hizbList,
                        bookmarks = bookmarks,
                        lastReadSurah = prefs.lastReadSurah,
                        lastReadPage = prefs.lastReadPage,
                        onSearchAyahs = { q -> viewModel.quranRepo.searchQuran(q, limit = 30) },
                        onOpenSurah = { surahNum, pageNum ->
                            navController.navigate(QuranReaderRoute(page = pageNum, surah = surahNum))
                        },
                        onOpenPage = { pageNum ->
                            viewModel.setMushafPageMode(true)
                            navController.navigate(QuranReaderRoute(page = pageNum, surah = 1))
                        },
                        onDeleteBookmark = { viewModel.deleteBookmark(it) },
                        onOpenSettings = { navController.navigate(SettingsRoute) }
                    )
                }

                composable<QuranReaderRoute> { entry ->
                    val args = entry.toRoute<QuranReaderRoute>()
                    QuranReaderScreen(
                        initialPage = args.page,
                        initialSurah = args.surah,
                        isMushafPageMode = prefs.mushafPageMode,
                        isNightMushaf = prefs.mushafNightMode,
                        fontScale = prefs.quranFontScale,
                        surahs = surahs,
                        audioState = audioState,
                        onLoadPageAyahs = { p -> viewModel.quranRepo.getPageAyahs(p) },
                        onLoadTafsir = { s, a -> viewModel.quranRepo.getTafsir(s, a) },
                        onTogglePageMode = { viewModel.setMushafPageMode(it) },
                        onToggleNightMushaf = { viewModel.toggleMushafNightMode() },
                        onAdjustFontScale = { viewModel.adjustFontScale(it) },
                        onSaveLastRead = { s, a, p -> viewModel.saveLastRead(s, a, p) },
                        onAddBookmark = { s, a, p, name -> viewModel.addBookmark(s, a, p, name) },
                        onToggleFavoriteAyah = { ayah ->
                            viewModel.toggleFavorite(
                                id = "ayah_${ayah.surahNumber}_${ayah.numberInSurah}",
                                type = "AYAH",
                                title = "${ayah.surahName} — آية ${ayah.numberInSurah}",
                                content = ayah.text,
                                source = "صفحة ${ayah.page}"
                            )
                        },
                        onPlaySurah = { sNum ->
                            viewModel.playerController.playSurah(sNum, audioState.reciterId)
                        },
                        onPlayAyah = { sNum, aNum, recId ->
                            viewModel.playerController.playAyah(sNum, aNum, recId)
                        },
                        onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                        onOpenAudioFullPlayer = { navController.navigate(QuranAudioRoute) },
                        onOpenSearch = { navController.navigate(SearchRoute) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<QuranAudioRoute> {
                    QuranAudioScreen(
                        surahs = surahs,
                        audioState = audioState,
                        downloadedAudio = downloadedAudio,
                        downloadProgress = downloadProgress,
                        onSelectReciter = { viewModel.playerController.setReciter(it) },
                        onPlaySurah = { sNum ->
                            viewModel.playerController.playSurah(sNum, audioState.reciterId)
                        },
                        onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                        onSeekTo = { viewModel.playerController.seekTo(it) },
                        onSeekBy = { viewModel.playerController.seekBy(it) },
                        onToggleRepeatAyah = { viewModel.playerController.toggleRepeatAyah() },
                        onToggleRepeatSurah = { viewModel.playerController.toggleRepeatSurah() },
                        onToggleContinuous = { viewModel.playerController.toggleContinuousSurahs() },
                        onSetSpeed = { viewModel.playerController.setSpeed(it) },
                        onDownloadSurah = { reciter, surah ->
                            viewModel.downloadSurah(reciter, surah.number, surah.name)
                        },
                        onDeleteDownload = { viewModel.deleteDownloadedAudio(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AzkarRoute> { entry ->
                    val args = entry.toRoute<AzkarRoute>()
                    AzkarScreen(
                        initialCategoryId = args.categoryId,
                        favorites = favorites,
                        onToggleFavorite = { dhikr ->
                            viewModel.toggleFavorite(
                                id = "dhikr_${dhikr.id}",
                                type = "DHIKR",
                                title = dhikr.source,
                                content = dhikr.text,
                                source = dhikr.virtue
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<DuasRoute> {
                    DuasScreen(
                        favorites = favorites,
                        onToggleFavorite = { dua ->
                            viewModel.toggleFavorite(
                                id = "dua_${dua.id}",
                                type = "DUA",
                                title = dua.title,
                                content = dua.text,
                                source = dua.source
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<TasbihRoute> {
                    TasbihScreen(
                        activeDhikr = prefs.tasbihActiveDhikr,
                        currentCount = prefs.tasbihCurrentCount,
                        target = prefs.tasbihTarget,
                        dailyTotal = dailyTasbihTotal,
                        hapticEnabled = prefs.tasbihHaptic,
                        soundEnabled = prefs.tasbihSound,
                        sessions = tasbihSessions,
                        customDhikrs = customDhikrs,
                        onIncrement = { viewModel.incrementTasbih() },
                        onReset = { viewModel.resetTasbih() },
                        onSelectDhikrAndTarget = { d, t -> viewModel.setTasbihDhikrAndTarget(d, t) },
                        onToggleFeedback = { h, s -> viewModel.setTasbihFeedback(h, s) },
                        onAddCustomDhikr = { t, tgt -> viewModel.addCustomDhikr(t, tgt) }
                    )
                }

                composable<PrayerTimesRoute> {
                    PrayerTimesScreen(
                        schedule = schedule,
                        selectedGovernorateId = prefs.selectedGovernorateId,
                        useGpsLocation = prefs.useGpsLocation,
                        isLocatingGps = isLocatingGps,
                        calculationMethodId = prefs.calculationMethodId,
                        asrMadhhab = prefs.asrMadhhab,
                        use24HourFormat = prefs.use24HourFormat,
                        prayerConfigs = prayerConfigs,
                        onSelectGovernorate = { viewModel.selectGovernorate(it) },
                        onRequestGps = { viewModel.detectGpsLocation() },
                        onSelectMethod = { viewModel.setCalculationMethod(it) },
                        onSelectMadhhab = { viewModel.setAsrMadhhab(it) },
                        onToggle24HourFormat = { viewModel.setUse24HourFormat(it) },
                        onUpdatePrayerConfig = { viewModel.updatePrayerConfig(it) },
                        onOpenSettings = { navController.navigate(SettingsRoute) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<QiblaRoute> {
                    QiblaScreen(
                        schedule = schedule,
                        onRequestGps = { viewModel.detectGpsLocation() },
                        onOpenSettings = { navController.navigate(SettingsRoute) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<MemorialRoute> {
                    MemorialScreen(
                        deceasedReminderEnabled = prefs.deceasedReminderEnabled,
                        onToggleDeceasedReminder = { viewModel.updateReminders(deceased = it) },
                        onOpenQuranForDedication = {
                            val surahNum = prefs.lastReadSurah
                            val sName = surahs.getOrNull(surahNum - 1)?.name ?: "سُورَةُ ٱلْفَاتِحَةِ"
                            viewModel.logReadingSession(surahNum, sName, prefs.lastReadPage, dedicated = true)
                            navController.navigate(QuranReaderRoute(page = prefs.lastReadPage, surah = surahNum))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<OccasionsRoute> {
                    OccasionsScreen(
                        hijriDate = hijriDate,
                        hijriOffset = prefs.hijriDayOffset,
                        nowMillis = nowMillis,
                        occasions = occasions,
                        advanceDays = prefs.occasionAdvanceDays,
                        onChangeHijriOffset = { viewModel.setHijriOffset(it) },
                        onChangeAdvanceDays = { viewModel.updateReminders(occasionAdvanceDays = it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<SalawatRoute> {
                    SalawatScreen(onBack = { navController.popBackStack() })
                }

                composable<KursiRoute> {
                    AyatAlKursiScreen(
                        ayatAlKursi = ayatAlKursi,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<SearchRoute> {
                    GlobalSearchScreen(
                        results = searchResults,
                        onQueryChange = { viewModel.runGlobalSearch(it) },
                        onOpenPage = { pageNum ->
                            viewModel.setMushafPageMode(true)
                            navController.navigate(QuranReaderRoute(page = pageNum, surah = 1))
                        },
                        onOpenAzkarCategory = { cat -> navController.navigate(AzkarRoute(cat)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AssistantRoute> {
                    IslamicAssistantScreen(
                        messages = assistantMessages,
                        isLoading = assistantLoading,
                        statusHint = assistantStatusHint,
                        onSendMessage = { viewModel.sendAssistantMessage(it) },
                        onRetryMessage = { viewModel.retryAssistantMessage(it) },
                        onOpenOfflineSearch = { navController.navigate(SearchRoute) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<MuadhinsRoute> {
                    MuadhinLibraryScreen(
                        selectedMuadhinId = prefs.selectedMuadhinId,
                        downloadedAudio = downloadedAudio,
                        downloadProgress = downloadProgress,
                        onSelectMuadhin = { viewModel.setSelectedMuadhin(it) },
                        onPreviewMuadhin = { id ->
                            viewModel.playerController.previewMuadhin(id)
                        },
                        onDownloadMuadhin = { viewModel.downloadMuadhin(it) },
                        onDeleteDownload = { viewModel.deleteDownloadedAudio(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<MoreRoute> {
                    MoreMenuScreen(
                        onNavigate = { route ->
                            when (route) {
                                "prayer_times" -> navController.navigate(PrayerTimesRoute)
                                "qibla" -> navController.navigate(QiblaRoute)
                                "duas" -> navController.navigate(DuasRoute)
                                "audio_player" -> navController.navigate(QuranAudioRoute)
                                "muadhins" -> navController.navigate(MuadhinsRoute)
                                "memorial" -> navController.navigate(MemorialRoute)
                                "occasions" -> navController.navigate(OccasionsRoute)
                                "salawat" -> navController.navigate(SalawatRoute)
                                "search" -> navController.navigate(SearchRoute)
                                "assistant" -> navController.navigate(AssistantRoute)
                                "settings" -> navController.navigate(SettingsRoute)
                                "about" -> navController.navigate(AboutRoute)
                            }
                        }
                    )
                }

                composable<SettingsRoute> {
                    SettingsScreen(
                        prefs = prefs,
                        downloadedAudio = downloadedAudio,
                        onSetDarkMode = { viewModel.setDarkMode(it) },
                        onSetUse24HourFormat = { viewModel.setUse24HourFormat(it) },
                        onSetAdhanGlobal = { viewModel.setAdhanGlobal(it) },
                        onSetAdhanAudioPrefs = { vol, vib -> viewModel.setAdhanAudioPrefs(vol, vib) },
                        onUpdateReminders = { m, e, s, k, mu, ku, d, o ->
                            viewModel.updateReminders(m, e, s, k, mu, ku, d, o)
                        },
                        onDeleteDownload = { viewModel.deleteDownloadedAudio(it) },
                        onExportBackup = { viewModel.exportBackup(it) },
                        onImportBackup = { viewModel.importBackup(it) },
                        onOpenMuadhins = { navController.navigate(MuadhinsRoute) },
                        onOpenPrayerSettings = { navController.navigate(PrayerTimesRoute) },
                        onOpenAbout = { navController.navigate(AboutRoute) },
                        onRequestGpsUpdate = { viewModel.detectGpsLocation() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AboutRoute> {
                    AboutScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

private fun navigateToDeepLink(navController: NavHostController, route: String) {
    val destination: Any = when (route) {
        "home" -> HomeRoute
        "quran", "quran_index" -> QuranIndexRoute
        "tasbih" -> TasbihRoute
        "duas" -> DuasRoute
        "azkar", "morning_azkar" -> AzkarRoute("morning")
        "evening_azkar" -> AzkarRoute("evening")
        "qibla" -> QiblaRoute
        "settings" -> SettingsRoute
        "surah_18" -> QuranReaderRoute(page = 293, surah = 18)
        "surah_67" -> QuranReaderRoute(page = 562, surah = 67)
        "salawat" -> SalawatRoute
        "kursi" -> KursiRoute
        "deceased" -> MemorialRoute
        "occasions" -> OccasionsRoute
        "prayer_times" -> PrayerTimesRoute
        "audio_player" -> QuranAudioRoute
        else -> HomeRoute
    }
    navController.navigate(destination) {
        launchSingleTop = true
    }
}
