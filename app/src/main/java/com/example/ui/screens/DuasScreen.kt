package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.DuaCategory
import com.example.data.content.DuaItem
import com.example.data.content.DuasData
import com.example.data.local.FavoriteEntity
import com.example.data.quran.QuranRepository
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.TintAqua
import com.example.ui.theme.TintBlush
import com.example.ui.theme.TintGold
import com.example.ui.theme.TintGreen
import com.example.ui.theme.TintLavender
import com.example.ui.theme.TintRose
import com.example.ui.theme.TintSky
import com.example.ui.theme.TintSlateBlue

@Composable
fun DuasScreen(
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (DuaItem) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<DuaCategory?>(null) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val displayedDuas = remember(selectedCategory, showFavoritesOnly, query) {
        val norm = QuranRepository.normalizeArabicForSearch(query)
        val favIds = favorites.filter { it.type == "DUA" }.map { it.id.removePrefix("dua_") }.toSet()
        DuasData.items.filter { dua ->
            val matchesCat = when {
                showFavoritesOnly -> dua.id in favIds
                selectedCategory != null -> dua.categoryId == selectedCategory?.id
                else -> norm.isNotBlank()
            }
            val matchesQuery = norm.isBlank() ||
                QuranRepository.normalizeArabicForSearch(dua.text).contains(norm) ||
                dua.title.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = when {
                    showFavoritesOnly -> "أدعيتي المفضلة"
                    selectedCategory != null -> selectedCategory!!.title
                    else -> "الأدعية"
                },
                subtitle = "مكتبة الأدعية والأذكار",
                onBack = {
                    if (selectedCategory != null || showFavoritesOnly) {
                        selectedCategory = null
                        showFavoritesOnly = false
                    } else {
                        onBack()
                    }
                }
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن دعاء أو موضوع...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = EmeraldDeep) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("duas_search_input")
            )

            if (selectedCategory == null && !showFavoritesOnly && query.isBlank()) {
                // 2-column pastel grid matching reference Dua Library screenshot
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val pairs = DuasData.categories.chunked(2)
                    pairs.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowCats.forEach { cat ->
                                val (tint, icon) = duaCategoryStyle(cat.id)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(102.dp)
                                        .clickable { selectedCategory = cat }
                                        .testTag("dua_cat_${cat.id}"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = tint,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(Color.White.copy(alpha = 0.85f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(icon, contentDescription = cat.title, tint = EmeraldDeep, modifier = Modifier.size(24.dp))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1B2D26))
                                            Text(cat.subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF4F5D56), maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom full-width Favorites card matching reference image
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showFavoritesOnly = true }
                            .testTag("duas_favorites_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = TintGold,
                        border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).background(GoldChampagne, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = "مفضلتي", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("مفضلتي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1B2D26))
                                Text("تصفح أدعيتك المفضلة بسرعة", style = MaterialTheme.typography.labelSmall, color = Color(0xFF5A5240))
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = EmeraldDeep)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (displayedDuas.isEmpty()) {
                        item {
                            Text(
                                "لا توجد أدعية مطابقة حالياً.",
                                modifier = Modifier.padding(24.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(displayedDuas, key = { it.id }) { dua ->
                            val isFav = favorites.any { it.id == "dua_${dua.id}" }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(dua.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(dua.text, style = MaterialTheme.typography.bodyLarge)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            dua.source,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row {
                                            IconButton(onClick = { onToggleFavorite(dua) }) {
                                                Icon(
                                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    contentDescription = "مفضلة",
                                                    tint = if (isFav) Color(0xFFD94A5E) else EmeraldDeep
                                                )
                                            }
                                            IconButton(onClick = {
                                                val share = "${dua.title}\n${dua.text}\n(${dua.source})\n— تطبيق نور ورحمة"
                                                context.startActivity(
                                                    Intent.createChooser(
                                                        Intent(Intent.ACTION_SEND).apply {
                                                            type = "text/plain"
                                                            putExtra(Intent.EXTRA_TEXT, share)
                                                        },
                                                        "مشاركة الدعاء"
                                                    )
                                                )
                                            }) {
                                                Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = EmeraldDeep)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun duaCategoryStyle(id: String): Pair<Color, ImageVector> = when (id) {
    "sunnah" -> TintGold to Icons.Default.Mosque
    "quran" -> TintGreen to Icons.Default.MenuBook
    "healing" -> TintRose to Icons.Default.Healing
    "rizq" -> TintSky to Icons.Default.AttachMoney
    "parents" -> TintAqua to Icons.Default.People
    "distress" -> TintLavender to Icons.Default.VolunteerActivism
    "forgiveness" -> TintBlush to Icons.Default.AutoAwesome
    else -> TintSlateBlue to Icons.Default.Favorite
}
