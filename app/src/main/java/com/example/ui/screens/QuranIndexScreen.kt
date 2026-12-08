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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkEntity
import com.example.data.quran.HizbEntry
import com.example.data.quran.JuzEntry
import com.example.data.quran.QuranRepository
import com.example.data.quran.QuranSearchHit
import com.example.data.quran.QuranSurah
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.OctagonNumberBadge
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranIndexScreen(
    surahs: List<QuranSurah>,
    juzList: List<JuzEntry>,
    hizbList: List<HizbEntry>,
    bookmarks: List<BookmarkEntity>,
    lastReadSurah: Int,
    lastReadPage: Int,
    onSearchAyahs: suspend (String) -> List<QuranSearchHit>,
    onOpenSurah: (surahNumber: Int, pageNumber: Int) -> Unit,
    onOpenPage: (pageNumber: Int) -> Unit,
    onDeleteBookmark: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=السور, 1=الأجزاء, 2=الأحزاب
    var selectedJuzFilter by remember { mutableIntStateOf(0) } // 0 = الكل
    var searchQuery by remember { mutableStateOf("") }
    var ayahHits by remember { mutableStateOf<List<QuranSearchHit>>(emptyList()) }
    var showBookmarksSheet by remember { mutableStateOf(false) }

    LaunchedEffect(searchQuery) {
        ayahHits = if (searchQuery.trim().length >= 2) {
            onSearchAyahs(searchQuery)
        } else {
            emptyList()
        }
    }

    val filteredSurahs = remember(surahs, selectedJuzFilter, searchQuery) {
        val norm = QuranRepository.normalizeArabicForSearch(searchQuery)
        surahs.filter { s ->
            val matchesJuz = selectedJuzFilter == 0 || s.ayahs.any { it.juz == selectedJuzFilter }
            val matchesSearch = norm.isBlank() || s.cleanName.contains(norm) || s.number.toString() == searchQuery.trim()
            matchesJuz && matchesSearch
        }
    }

    val lastSurahName = surahs.getOrNull(lastReadSurah - 1)?.name ?: "سُورَةُ ٱلْفَاتِحَةِ"
    val khatmahPct = ((lastReadPage.toFloat() / 604f) * 100).toInt().coerceIn(1, 100)

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "فهرس القرآن",
                subtitle = "القرآن الكريم .. حياةٌ أجمل",
                trailingAction = {
                    Row {
                        IconButton(onClick = { showBookmarksSheet = true }, modifier = Modifier.testTag("quran_bookmarks_button")) {
                            Icon(Icons.Default.Bookmark, contentDescription = "الإشارات المرجعية", tint = GoldLight)
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("quran_settings_button")) {
                            Icon(Icons.Default.Settings, contentDescription = "الإعدادات", tint = Color.White)
                        }
                    }
                },
                extraContent = {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث عن سورة أو آية...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = EmeraldDeep) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "مسح")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = GoldChampagne,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_search_input")
                    )
                }
            )

            // Segmented tabs: السور | الأجزاء | الأحزاب
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    listOf("السور (١١٤)", "الأجزاء (٣٠)", "الأحزاب (٦٠)").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = idx }
                                .testTag("quran_tab_$idx"),
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) EmeraldDeep else Color.Transparent
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(vertical = 9.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Continue Reading & Khatmah Progress Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenPage(lastReadPage) }
                    .testTag("quran_continue_card"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "متابعة الختمة: $lastSurahName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            "صفحة $lastReadPage / 604 ($khatmahPct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (lastReadPage.toFloat() / 604f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = EmeraldDeep,
                        trackColor = GoldLight
                    )
                }
            }

            if (selectedTab == 0 && searchQuery.isBlank()) {
                // Horizontal Juz filter pills matching reference screenshot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill("الكل", selectedJuzFilter == 0) { selectedJuzFilter = 0 }
                    (1..30).forEach { j ->
                        FilterPill("الجزء $j", selectedJuzFilter == j) { selectedJuzFilter = j }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (searchQuery.isNotBlank() && ayahHits.isNotEmpty()) {
                    item {
                        Text(
                            "نتائج الآيات (${ayahHits.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDeep
                        )
                    }
                    items(ayahHits.take(15)) { hit ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPage(hit.page) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "${hit.surahName} • آية ${hit.ayahNumber} • صفحة ${hit.page}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldDeep,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(hit.text, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                            }
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSurah(surah.number, surah.startPage) }
                                    .testTag("surah_row_${surah.number}"),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OctagonNumberBadge(numberText = surah.number.toString())
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = surah.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "الآيات: ${surah.ayahCount} • الجزء: ${surah.startJuz} • صفحة: ${surah.startPage}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (surah.isMeccan) GoldLight else EmeraldSoft
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Mosque,
                                                contentDescription = null,
                                                tint = EmeraldDeep,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (surah.isMeccan) "مكية" else "مدنية",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldDeep,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = null,
                                        tint = GoldChampagne
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        items(juzList, key = { it.juzNumber }) { juz ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPage(juz.startPage) }
                                    .testTag("juz_row_${juz.juzNumber}"),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OctagonNumberBadge(numberText = juz.juzNumber.toString())
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("الجزء ${juz.juzNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "يبدأ من ${juz.startSurahName} (آية ${juz.startAyahNumber}) — صفحة ${juz.startPage}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = GoldChampagne)
                                }
                            }
                        }
                    }
                    else -> {
                        items(hizbList, key = { it.hizbNumber }) { hizb ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPage(hizb.startPage) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OctagonNumberBadge(numberText = hizb.hizbNumber.toString())
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("الحزب ${hizb.hizbNumber} (الجزء ${hizb.juzNumber})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${hizb.startSurahName} • آية ${hizb.startAyahNumber} • صفحة ${hizb.startPage}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = GoldChampagne)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showBookmarksSheet) {
            ModalBottomSheet(onDismissRequest = { showBookmarksSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("الإشارات المرجعية (${bookmarks.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    if (bookmarks.isEmpty()) {
                        Text("لا توجد إشارات محفوظة بعد. يمكنك حفظ موضعك أثناء القراءة.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        bookmarks.forEach { bm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showBookmarksSheet = false
                                        onOpenPage(bm.pageNumber)
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${bm.surahName} — آية ${bm.ayahNumber}", fontWeight = FontWeight.Bold)
                                    Text("صفحة ${bm.pageNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                    Icon(Icons.Default.Close, contentDescription = "حذف")
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) EmeraldDeep else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) EmeraldDeep else MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}
