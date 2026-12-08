package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AzkarData
import com.example.data.quran.QuranAyah
import com.example.domain.calendar.HijriCalendarEngine
import com.example.domain.calendar.HijriDateInfo
import com.example.domain.calendar.IslamicOccasion
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.UthmanicHafsFamily

@Composable
fun OccasionsScreen(
    hijriDate: HijriDateInfo,
    hijriOffset: Int,
    nowMillis: Long,
    occasions: List<IslamicOccasion>,
    advanceDays: Int,
    onChangeHijriOffset: (Int) -> Unit,
    onChangeAdvanceDays: (Int) -> Unit,
    onBack: () -> Unit
) {
    val (gregStr, weekday) = HijriCalendarEngine.getGregorianFormatted(nowMillis)

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "التقويم والمناسبات الإسلامية",
                subtitle = hijriDate.formattedFull,
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.7f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("التاريخ الهجري", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(hijriDate.formattedFull, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("التاريخ الميلادي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$weekday • $gregStr", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("تعديل رؤية الهلال (${if (hijriOffset > 0) "+$hijriOffset" else hijriOffset} يوم)", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onChangeHijriOffset(hijriOffset - 1) }, modifier = Modifier.testTag("hijri_offset_minus")) { Text("-") }
                                    OutlinedButton(onClick = { onChangeHijriOffset(hijriOffset + 1) }, modifier = Modifier.testTag("hijri_offset_plus")) { Text("+") }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("التذكير قبل المناسبة", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(2, 3, 4).forEach { days ->
                                        val selected = advanceDays == days
                                        Button(
                                            onClick = { onChangeAdvanceDays(days) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (selected) EmeraldDeep else MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("$days أيام")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(occasions, key = { it.id }) { occasion ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (occasion.isToday) EmeraldDeep else MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = EmeraldDeep)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(occasion.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(occasion.descriptionAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${occasion.hijriLabel}  •  ${occasion.gregorianDateFormatted}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDeep
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (occasion.isToday) EmeraldDeep else EmeraldSoft
                            ) {
                                Text(
                                    text = if (occasion.isToday) "اليوم" else "بعد ${occasion.daysUntil} ي",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (occasion.isToday) Color.White else EmeraldDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalawatScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val salawatItems = AzkarData.items.filter { it.categoryId == "salawat" }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "الصلاة على النبي ﷺ",
                subtitle = "إن الله وملائكته يصلون على النبي",
                onBack = onBack
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                salawatItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.65f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            EightPointStarRosette()
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 34.sp),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.source, style = MaterialTheme.typography.labelSmall, color = EmeraldDeep, modifier = Modifier.weight(1f))
                                IconButton(onClick = {
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${item.text}\n— تطبيق نور ورحمة")
                                            },
                                            "مشاركة"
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

@Composable
fun AyatAlKursiScreen(
    ayatAlKursi: QuranAyah?,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "آية الكرسي",
                subtitle = "سورة البقرة — الآية ٢٥٥",
                onBack = onBack
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, GoldChampagne)
                ) {
                    Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        EightPointStarRosette()
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = ayatAlKursi?.text ?: "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ...",
                            style = TextStyle(
                                fontFamily = UthmanicHafsFamily,
                                fontSize = 24.sp,
                                lineHeight = 46.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            "أعظم آية في كتاب الله — يُستحب قراءتها دبر كل صلاة وفي أذكار الصباح والمساء وعند النوم.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldDeep,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
