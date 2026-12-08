package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioCatalog
import com.example.data.quran.QuranAyah
import com.example.data.quran.QuranRepository
import com.example.data.quran.QuranSurah
import com.example.service.AudioPlayerUiState
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorLogoEmblem
import com.example.ui.theme.DarkInkPrimary
import com.example.ui.theme.DarkMushafPaper
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.IvoryMushaf
import com.example.ui.theme.UthmanicHafsFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    initialPage: Int,
    initialSurah: Int,
    isMushafPageMode: Boolean,
    isNightMushaf: Boolean,
    fontScale: Float,
    surahs: List<QuranSurah>,
    audioState: AudioPlayerUiState,
    onLoadPageAyahs: suspend (Int) -> List<QuranAyah>,
    onLoadTafsir: suspend (Int, Int) -> String,
    onTogglePageMode: (Boolean) -> Unit,
    onToggleNightMushaf: () -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onSaveLastRead: (surah: Int, ayah: Int, page: Int) -> Unit,
    onAddBookmark: (surah: Int, ayah: Int, page: Int, surahName: String) -> Unit,
    onToggleFavoriteAyah: (QuranAyah) -> Unit,
    onPlaySurah: (Int) -> Unit,
    onPlayAyah: (Int, Int, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenAudioFullPlayer: () -> Unit,
    onOpenSearch: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = (initialPage - 1).coerceIn(0, QuranRepository.TOTAL_MUSHAF_PAGES - 1),
        pageCount = { QuranRepository.TOTAL_MUSHAF_PAGES }
    )
    val surahPagerState = rememberPagerState(
        initialPage = (initialSurah - 1).coerceIn(0, (surahs.size - 1).coerceAtLeast(0)),
        pageCount = { surahs.size.coerceAtLeast(1) }
    )

    var showFontSheet by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var jumpPageInput by remember { mutableStateOf("") }
    var selectedAyah by remember { mutableStateOf<QuranAyah?>(null) }
    var selectedTafsir by remember { mutableStateOf("") }

    val paperBg = if (isNightMushaf) DarkMushafPaper else IvoryMushaf
    val inkColor = if (isNightMushaf) DarkInkPrimary else InkPrimary
    val borderGold = if (isNightMushaf) GoldChampagne.copy(alpha = 0.5f) else GoldDeep.copy(alpha = 0.65f)
    val markerColor = if (isNightMushaf) GoldBright else EmeraldDeep

    // Track current page & surah in preferences
    val currentPageNumber = pagerState.currentPage + 1
    var currentPageAyahs by remember { mutableStateOf<List<QuranAyah>>(emptyList()) }

    LaunchedEffect(currentPageNumber, isMushafPageMode) {
        if (isMushafPageMode) {
            val ayahs = onLoadPageAyahs(currentPageNumber)
            currentPageAyahs = ayahs
            ayahs.firstOrNull()?.let { first ->
                onSaveLastRead(first.surahNumber, first.numberInSurah, currentPageNumber)
            }
        }
    }

    LaunchedEffect(surahPagerState.currentPage, isMushafPageMode, surahs.size) {
        if (!isMushafPageMode && surahs.isNotEmpty()) {
            val s = surahs[surahPagerState.currentPage]
            onSaveLastRead(s.number, 1, s.startPage)
        }
    }

    val activeSurahForControls: QuranSurah? = if (isMushafPageMode) {
        val sNum = currentPageAyahs.firstOrNull()?.surahNumber ?: initialSurah
        surahs.getOrNull(sNum - 1)
    } else {
        surahs.getOrNull(surahPagerState.currentPage)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg)
    ) {
        // Curved deep emerald top bar matching Quran Reader reference image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(EmeraldDark)
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NoorLogoEmblem(modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("نور ورحمة", style = MaterialTheme.typography.titleLarge, color = GoldLight, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (isMushafPageMode) "مصحف المدينة المنورة (٦٠٤ صفحات)" else "وضع السورة المتصل",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Row {
                    IconButton(
                        onClick = { onTogglePageMode(!isMushafPageMode) },
                        modifier = Modifier.testTag("reader_mode_toggle")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "تبديل وضع العرض", tint = GoldBright)
                    }
                    IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("reader_search_button")) {
                        Icon(Icons.Default.Search, contentDescription = "بحث", tint = Color.White)
                    }
                }
            }
        }

        // Khatmah progress indicator
        val displayedPage = if (isMushafPageMode) currentPageNumber else (activeSurahForControls?.startPage ?: 1)
        LinearProgressIndicator(
            progress = { (displayedPage.toFloat() / 604f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = GoldChampagne,
            trackColor = borderGold.copy(alpha = 0.2f)
        )

        // Main Mushaf / Surah Content Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            if (isMushafPageMode) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize().testTag("mushaf_horizontal_pager")
                ) { pageIdx ->
                    val pageNum = pageIdx + 1
                    var pageAyahs by remember(pageNum) { mutableStateOf<List<QuranAyah>>(emptyList()) }
                    LaunchedEffect(pageNum) {
                        pageAyahs = onLoadPageAyahs(pageNum)
                    }
                    MushafPageSurface(
                        pageNumber = pageNum,
                        ayahs = pageAyahs,
                        surahs = surahs,
                        paperBg = paperBg,
                        inkColor = inkColor,
                        borderGold = borderGold,
                        markerColor = markerColor,
                        fontScale = fontScale,
                        onJumpClick = { showJumpDialog = true },
                        onAyahTapped = { ayah ->
                            selectedAyah = ayah
                            scope.launch { selectedTafsir = onLoadTafsir(ayah.surahNumber, ayah.numberInSurah) }
                        }
                    )
                }
            } else if (surahs.isNotEmpty()) {
                HorizontalPager(
                    state = surahPagerState,
                    modifier = Modifier.fillMaxSize().testTag("surah_horizontal_pager")
                ) { surahIdx ->
                    val surah = surahs[surahIdx]
                    MushafPageSurface(
                        pageNumber = surah.startPage,
                        ayahs = surah.ayahs,
                        surahs = surahs,
                        paperBg = paperBg,
                        inkColor = inkColor,
                        borderGold = borderGold,
                        markerColor = markerColor,
                        fontScale = fontScale,
                        isSurahView = true,
                        onJumpClick = { showJumpDialog = true },
                        onAyahTapped = { ayah ->
                            selectedAyah = ayah
                            scope.launch { selectedTafsir = onLoadTafsir(ayah.surahNumber, ayah.numberInSurah) }
                        }
                    )
                }
            }
        }

        // Bottom control strip matching reference Quran Reader image
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = if (isNightMushaf) Color(0xFF0C1713) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, borderGold.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous Surah / Page
                Column(
                    modifier = Modifier
                        .clickable {
                            scope.launch {
                                if (isMushafPageMode) {
                                    if (pagerState.currentPage > 0) pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                } else {
                                    if (surahPagerState.currentPage > 0) surahPagerState.animateScrollToPage(surahPagerState.currentPage - 1)
                                }
                            }
                        }
                        .padding(6.dp)
                        .testTag("reader_prev_button"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "السابق", tint = inkColor)
                    Text(
                        if (isMushafPageMode) "الصفحة السابقة" else "السورة السابقة",
                        style = MaterialTheme.typography.labelSmall,
                        color = inkColor
                    )
                }

                // Play Recitation circular emerald button
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable {
                                val sNum = activeSurahForControls?.number ?: 1
                                if (audioState.currentSurahNumber == sNum && audioState.isPlaying) {
                                    onTogglePlayPause()
                                } else {
                                    onPlaySurah(sNum)
                                }
                            }
                            .testTag("reader_play_button"),
                        shape = CircleShape,
                        color = EmeraldDeep
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (audioState.isPlaying && audioState.currentSurahNumber == activeSurahForControls?.number) {
                                    Icons.Default.Pause
                                } else {
                                    Icons.Default.PlayArrow
                                },
                                contentDescription = "تشغيل التلاوة",
                                tint = Color.White
                            )
                        }
                    }
                    Text(
                        "تشغيل التلاوة",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = inkColor,
                        modifier = Modifier.clickable { onOpenAudioFullPlayer() }
                    )
                }

                // Font Size & Night mode (Aa)
                Column(
                    modifier = Modifier
                        .clickable { showFontSheet = true }
                        .padding(6.dp)
                        .testTag("reader_font_button"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Aa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = inkColor)
                    Text("حجم الخط", style = MaterialTheme.typography.labelSmall, color = inkColor)
                }

                // Add Bookmark
                Column(
                    modifier = Modifier
                        .clickable {
                            val first = currentPageAyahs.firstOrNull() ?: activeSurahForControls?.ayahs?.firstOrNull()
                            if (first != null) {
                                onAddBookmark(first.surahNumber, first.numberInSurah, first.page, first.surahName)
                            }
                        }
                        .padding(6.dp)
                        .testTag("reader_bookmark_button"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = "إضافة إشارة", tint = inkColor)
                    Text("إضافة إشارة", style = MaterialTheme.typography.labelSmall, color = inkColor)
                }

                // Next Surah / Page
                Column(
                    modifier = Modifier
                        .clickable {
                            scope.launch {
                                if (isMushafPageMode) {
                                    if (pagerState.currentPage < 603) pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                } else {
                                    if (surahPagerState.currentPage < surahs.size - 1) surahPagerState.animateScrollToPage(surahPagerState.currentPage + 1)
                                }
                            }
                        }
                        .padding(6.dp)
                        .testTag("reader_next_button"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "التالي", tint = inkColor)
                    Text(
                        if (isMushafPageMode) "الصفحة التالية" else "السورة التالية",
                        style = MaterialTheme.typography.labelSmall,
                        color = inkColor
                    )
                }
            }
        }
    }

    // Font zoom & Night Mushaf bottom sheet
    if (showFontSheet) {
        ModalBottomSheet(onDismissRequest = { showFontSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("إعدادات القراءة والمصحف", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("حجم الخط العثماني", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { onAdjustFontScale(-0.1f) }, modifier = Modifier.testTag("font_zoom_out")) { Text("أ-") }
                        Text("${(fontScale * 100).toInt()}%", fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = { onAdjustFontScale(0.1f) }, modifier = Modifier.testTag("font_zoom_in")) { Text("أ+") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("وضع القراءة الليلية للمصحف", style = MaterialTheme.typography.titleMedium)
                    }
                    androidx.compose.material3.Switch(
                        checked = isNightMushaf,
                        onCheckedChange = { onToggleNightMushaf() },
                        modifier = Modifier.testTag("mushaf_night_switch")
                    )
                }
                Button(
                    onClick = {
                        showFontSheet = false
                        showJumpDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                ) {
                    Text("الانتقال إلى صفحة أو سورة محددة", color = Color.White)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Jump to Page Dialog
    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("الانتقال إلى صفحة بالمصحف (١ - ٦٠٤)") },
            text = {
                OutlinedTextField(
                    value = jumpPageInput,
                    onValueChange = { jumpPageInput = it.filter(Char::isDigit) },
                    label = { Text("رقم الصفحة") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val p = jumpPageInput.toIntOrNull()?.coerceIn(1, 604)
                    if (p != null) {
                        onTogglePageMode(true)
                        scope.launch { pagerState.scrollToPage(p - 1) }
                    }
                    showJumpDialog = false
                }) { Text("انتقال") }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // Selected Ayah Sheet: Tafsir, Choose Reciter, Play Ayah, Bookmark, Favorite, Share
    val tapped = selectedAyah
    if (tapped != null) {
        var sheetReciterId by remember(tapped.surahNumber, tapped.numberInSurah) {
            mutableStateOf(audioState.reciterId)
        }
        ModalBottomSheet(onDismissRequest = { selectedAyah = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${tapped.surahName} — آية ${QuranRepository.toArabicIndicDigits(tapped.numberInSurah)} (صفحة ${tapped.page})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep
                )
                Text(
                    text = tapped.text,
                    style = TextStyle(
                        fontFamily = UthmanicHafsFamily,
                        fontSize = 22.sp,
                        lineHeight = 40.sp
                    )
                )
                HorizontalDivider()
                Text("التفسير الميسر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = selectedTafsir.ifBlank { "جارٍ تحميل التفسير..." },
                    style = MaterialTheme.typography.bodyLarge
                )
                HorizontalDivider()
                Text(
                    text = "اختر القارئ للاستماع للآية:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AudioCatalog.reciters.forEach { reciter ->
                        val isChosen = reciter.id == sheetReciterId
                        Surface(
                            modifier = Modifier
                                .clickable { sheetReciterId = reciter.id }
                                .testTag("ayah_reciter_chip_${reciter.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isChosen) EmeraldDeep else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isChosen) GoldChampagne else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(
                                text = reciter.nameAr,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onPlayAyah(tapped.surahNumber, tapped.numberInSurah, sheetReciterId) },
                        modifier = Modifier.weight(1f).testTag("ayah_play_with_reciter_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("استماع للآية", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = {
                            onToggleFavoriteAyah(tapped)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مفضلة")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onAddBookmark(tapped.surahNumber, tapped.numberInSurah, tapped.page, tapped.surahName)
                            selectedAyah = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إشارة")
                    }
                    OutlinedButton(
                        onClick = {
                            val shareText = "﴿${tapped.text}﴾\n[${tapped.surahName}: آية ${tapped.numberInSurah}]\n— تطبيق نور ورحمة"
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    },
                                    "مشاركة الآية"
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة")
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun MushafPageSurface(
    pageNumber: Int,
    ayahs: List<QuranAyah>,
    surahs: List<QuranSurah>,
    paperBg: Color,
    inkColor: Color,
    borderGold: Color,
    markerColor: Color,
    fontScale: Float,
    isSurahView: Boolean = false,
    onJumpClick: () -> Unit,
    onAyahTapped: (QuranAyah) -> Unit
) {
    val firstAyah = ayahs.firstOrNull()
    val juzNum = firstAyah?.juz ?: 1
    val hizbNum = firstAyah?.let { ((it.hizbQuarter - 1) / 4) + 1 } ?: 1
    val primarySurahName = firstAyah?.surahName ?: ""

    // Double ornate Islamic Mushaf border around the page
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg, RoundedCornerShape(16.dp))
            .border(1.5.dp, borderGold, RoundedCornerShape(16.dp))
            .padding(4.dp)
            .border(0.8.dp, EmeraldDeep.copy(alpha = 0.45f), RoundedCornerShape(13.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Mushaf Top Header (Surah name | Page | Juz & Hizb)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJumpClick() }
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الجزء ${QuranRepository.toArabicIndicDigits(juzNum)} • الحزب ${QuranRepository.toArabicIndicDigits(hizbNum)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = markerColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = primarySurahName,
                    style = MaterialTheme.typography.labelLarge,
                    color = markerColor,
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider(color = borderGold.copy(alpha = 0.45f))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Group consecutive ayahs by Surah so Surah headers & Basmala appear naturally inside Mushaf pages
                val grouped = remember(ayahs) {
                    val groups = mutableListOf<Pair<Int, List<QuranAyah>>>()
                    var currentSurah = -1
                    var currentList = mutableListOf<QuranAyah>()
                    for (a in ayahs) {
                        if (a.surahNumber != currentSurah) {
                            if (currentList.isNotEmpty()) groups.add(currentSurah to currentList)
                            currentSurah = a.surahNumber
                            currentList = mutableListOf(a)
                        } else {
                            currentList.add(a)
                        }
                    }
                    if (currentList.isNotEmpty()) groups.add(currentSurah to currentList)
                    groups
                }

                grouped.forEach { (surahNum, surahAyahs) ->
                    val startsSurah = surahAyahs.firstOrNull()?.numberInSurah == 1
                    val surahMeta = surahs.getOrNull(surahNum - 1)

                    if (startsSurah && surahMeta != null) {
                        // Ornate Surah Header Box matching reference Mushaf screenshot
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = if (paperBg == DarkMushafPaper) Color(0xFF162A22) else Color(0xFFF3EBDA),
                            border = BorderStroke(1.dp, borderGold)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    EightPointStarRosette(modifier = Modifier.size(16.dp), color = borderGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = surahMeta.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = inkColor
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    EightPointStarRosette(modifier = Modifier.size(16.dp), color = borderGold)
                                }
                                Text(
                                    text = "${if (surahMeta.isMeccan) "مكية" else "مدنية"} • ${surahMeta.ayahCount} آية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = markerColor
                                )
                            }
                        }

                        // Basmala for all Surahs except Surah 1 (where Basmala is Ayah 1) and Surah 9 (At-Tawbah)
                        if (surahNum != 1 && surahNum != 9) {
                            Text(
                                text = QuranRepository.BASMALA_UTHMANI,
                                style = TextStyle(
                                    fontFamily = UthmanicHafsFamily,
                                    fontSize = (22f * fontScale).sp,
                                    lineHeight = (38f * fontScale).sp,
                                    color = inkColor,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }

                    // Continuous Mushaf paragraph using KFGQPC Uthmanic Script HAFS font
                    val annotated = remember(surahAyahs, inkColor, markerColor) {
                        buildAnnotatedString {
                            surahAyahs.forEachIndexed { idx, ayah ->
                                pushStringAnnotation(tag = "AYAH", annotation = "${ayah.surahNumber}:${ayah.numberInSurah}")
                                append(ayah.text)
                                withStyle(SpanStyle(color = markerColor)) {
                                    append(" \uFD3F${QuranRepository.toArabicIndicDigits(ayah.numberInSurah)}\uFD3E ")
                                }
                                pop()
                            }
                        }
                    }

                    val ayahLookup = remember(surahAyahs) {
                        surahAyahs.associateBy { "${it.surahNumber}:${it.numberInSurah}" }
                    }

                    ClickableText(
                        text = annotated,
                        style = TextStyle(
                            fontFamily = UthmanicHafsFamily,
                            fontSize = (21.5f * fontScale).sp,
                            lineHeight = (41f * fontScale).sp,
                            color = inkColor,
                            textAlign = TextAlign.Justify
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { offset ->
                            annotated.getStringAnnotations("AYAH", offset, offset)
                                .firstOrNull()?.let { ann ->
                                    ayahLookup[ann.item]?.let(onAyahTapped)
                                }
                        }
                    )
                }
            }

            if (!isSurahView) {
                HorizontalDivider(color = borderGold.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "— ${QuranRepository.toArabicIndicDigits(pageNumber)} —",
                        style = MaterialTheme.typography.labelLarge,
                        color = markerColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
