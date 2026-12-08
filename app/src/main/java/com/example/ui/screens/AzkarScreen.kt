package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AzkarData
import com.example.data.content.DhikrItem
import com.example.data.local.FavoriteEntity
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight

@Composable
fun AzkarScreen(
    initialCategoryId: String = "morning",
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (DhikrItem) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedCategoryId by remember(initialCategoryId) { mutableStateOf(initialCategoryId) }
    val category = remember(selectedCategoryId) {
        AzkarData.categories.firstOrNull { it.id == selectedCategoryId } ?: AzkarData.categories.first()
    }
    val itemsInCategory = remember(selectedCategoryId) {
        AzkarData.items.filter { it.categoryId == selectedCategoryId }
    }
    var currentIndex by remember(selectedCategoryId) { mutableIntStateOf(0) }
    val remainingCounts = remember { mutableStateMapOf<String, Int>() }

    val activeItem = itemsInCategory.getOrNull(currentIndex) ?: itemsInCategory.first()
    val remaining = remainingCounts[activeItem.id] ?: activeItem.repeatCount
    val isFav = favorites.any { it.id == "dhikr_${activeItem.id}" }

    fun advanceOrDecrement() {
        if (remaining > 1) {
            remainingCounts[activeItem.id] = remaining - 1
        } else {
            remainingCounts[activeItem.id] = activeItem.repeatCount
            currentIndex = (currentIndex + 1) % itemsInCategory.size
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = category.title,
                subtitle = "معاً نحو حياة مطمئنة — بذكر الله تبدأ يومك بنور",
                onBack = onBack
            )

            // Horizontal category switcher for all 11 Azkar categories
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AzkarData.categories.forEach { cat ->
                    val selected = cat.id == selectedCategoryId
                    Surface(
                        modifier = Modifier
                            .clickable {
                                selectedCategoryId = cat.id
                                currentIndex = 0
                            }
                            .testTag("azkar_cat_${cat.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) EmeraldDeep else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) EmeraldDeep else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = cat.title,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Main Azkar Card matching reference Azkar screenshot
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { advanceOrDecrement() }
                        .testTag("azkar_main_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, GoldChampagne.copy(alpha = 0.65f)),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(14.dp), color = GoldLight) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.WbSunny, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("من ${category.title}", style = MaterialTheme.typography.labelSmall, color = EmeraldDeep, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${currentIndex + 1} / ${itemsInCategory.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                EightPointStarRosette(modifier = Modifier.size(20.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = activeItem.text,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 36.sp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (activeItem.virtue.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = activeItem.virtue,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDeep,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Source pill matching screenshot
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = "المصدر", tint = EmeraldDeep, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "المصدر: ${activeItem.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDeep,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Repetition Counter pill
                        Surface(
                            modifier = Modifier
                                .clickable { advanceOrDecrement() }
                                .testTag("azkar_counter_pill"),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("التكرار", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "$remaining / ${activeItem.repeatCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.Refresh, contentDescription = "عد", tint = EmeraldDeep, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Bottom action bar: Favorite | Next | Share matching reference image
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { onToggleFavorite(activeItem) }
                                    .testTag("azkar_favorite_button")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isFav) Color(0xFFFDE8EC) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "مفضلة",
                                            tint = if (isFav) Color(0xFFD94A5E) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text("مفضلة", style = MaterialTheme.typography.labelSmall)
                            }

                            Button(
                                onClick = {
                                    remainingCounts[activeItem.id] = activeItem.repeatCount
                                    currentIndex = (currentIndex + 1) % itemsInCategory.size
                                },
                                modifier = Modifier
                                    .height(50.dp)
                                    .width(156.dp)
                                    .testTag("azkar_next_button"),
                                shape = RoundedCornerShape(25.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                            ) {
                                Text("التالي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = Color.White)
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable {
                                        val share = "${activeItem.text}\n\nالمصدر: ${activeItem.source}\n— تطبيق نور ورحمة"
                                        context.startActivity(
                                            Intent.createChooser(
                                                Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, share)
                                                },
                                                "مشاركة الذكر"
                                            )
                                        )
                                    }
                                    .testTag("azkar_share_button")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = EmeraldDeep)
                                    }
                                }
                                Text("مشاركة", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
