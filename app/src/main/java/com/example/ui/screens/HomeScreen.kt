package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.DuasData
import com.example.domain.calendar.HijriCalendarEngine
import com.example.domain.calendar.HijriDateInfo
import com.example.domain.prayer.DailyPrayerSchedule
import com.example.domain.prayer.PrayerTimeEngine
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorLogoEmblem
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.components.rememberSequentialPermissionsController
import com.example.ui.theme.CardAzkarAmber
import com.example.ui.theme.CardDuaTeal
import com.example.ui.theme.CardPrayerIndigo
import com.example.ui.theme.CardQiblaEmerald
import com.example.ui.theme.CardQuranGreen
import com.example.ui.theme.CardTasbihPlum
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight

@Composable
fun HomeScreen(
    hijriDate: HijriDateInfo,
    nowMillis: Long,
    schedule: DailyPrayerSchedule,
    onOpenQuran: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenOccasions: () -> Unit,
    onOpenMemorial: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAssistant: () -> Unit,
    onRequestGpsUpdate: () -> Unit = {}
) {
    val (gregDateStr, weekdayAr) = HijriCalendarEngine.getGregorianFormatted(nowMillis)
    val (hh, mm, ss) = PrayerTimeEngine.formatCountdown(schedule.remainingMillis)
    val permController = rememberSequentialPermissionsController(onLocationGranted = onRequestGpsUpdate)

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp)
        ) {
            // Hero Banner matching reference Home screenshot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(EmeraldNight, EmeraldDark, Color(0xFF1A6B54))
                        )
                    )
            ) {
                // Mosque silhouette & hanging lantern vector art
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Soft moonlight glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(GoldBright.copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(w * 0.16f, h * 0.42f),
                            radius = 120.dp.toPx()
                        ),
                        radius = 120.dp.toPx(),
                        center = Offset(w * 0.16f, h * 0.42f)
                    )

                    // Mosque dome silhouette on right/left
                    val dome = Path().apply {
                        moveTo(w * 0.62f, h)
                        lineTo(w * 0.62f, h * 0.72f)
                        quadraticTo(w * 0.78f, h * 0.42f, w * 0.94f, h * 0.72f)
                        lineTo(w * 0.94f, h)
                        close()
                    }
                    drawPath(dome, Color.Black.copy(alpha = 0.18f))

                    // Minaret silhouette
                    drawRect(
                        color = Color.Black.copy(alpha = 0.18f),
                        topLeft = Offset(w * 0.90f, h * 0.34f),
                        size = androidx.compose.ui.geometry.Size(12.dp.toPx(), h * 0.66f)
                    )

                    // Hanging lantern on left
                    drawLine(
                        color = GoldChampagne.copy(alpha = 0.7f),
                        start = Offset(w * 0.14f, 0f),
                        end = Offset(w * 0.14f, h * 0.32f),
                        strokeWidth = 1.8.dp.toPx()
                    )
                    drawCircle(
                        color = GoldBright.copy(alpha = 0.85f),
                        radius = 10.dp.toPx(),
                        center = Offset(w * 0.14f, h * 0.37f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("home_search_button")) {
                            Icon(Icons.Default.Search, contentDescription = "البحث الشامل", tint = GoldLight)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NoorLogoEmblem(modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "نور ورحمة",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = onOpenPrayerTimes, modifier = Modifier.testTag("home_alerts_button")) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = "التنبيهات والمواقيت", tint = GoldLight)
                        }
                    }

                    Text(
                        text = "— طريقك إلى الطمأنينة —",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "السلام عليكم",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اللهم اجعل هذا اليوم مليئاً بالخير والبركة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            // Overlapping 3-card row: Hijri Date | Next Prayer Countdown | Gregorian Date
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hijri Card
                Surface(
                    modifier = Modifier
                        .weight(0.94f)
                        .height(106.dp)
                        .clickable { onOpenOccasions() }
                        .testTag("home_hijri_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "التاريخ الهجري",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${hijriDate.year} هـ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            hijriDate.formattedShort,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Center Arched Emerald Countdown Card with Mosque backdrop (strict RTL: ساعة on right -> دقيقة -> ثانية on left)
                Surface(
                    modifier = Modifier
                        .weight(1.44f)
                        .height(124.dp)
                        .clickable { onOpenPrayerTimes() }
                        .testTag("home_countdown_card"),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                    color = EmeraldDeep,
                    border = BorderStroke(1.5.dp, GoldChampagne),
                    shadowElevation = 6.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_next_prayer_mosque_1796717907122),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.28f,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            EmeraldNight.copy(alpha = 0.68f),
                                            EmeraldDeep.copy(alpha = 0.82f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "الوقت المتبقي لصلاة",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                                maxLines = 1
                            )
                            Text(
                                text = "${schedule.nextPrayer.prayerKey.titleAr} • ${schedule.locationLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_countdown_row"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.Top
                            ) {
                                CountdownUnitColumn(
                                    value = hh,
                                    label = "ساعة",
                                    tag = "countdown_hours"
                                )
                                Text(
                                    text = ":",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBright.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                                CountdownUnitColumn(
                                    value = mm,
                                    label = "دقيقة",
                                    tag = "countdown_minutes"
                                )
                                Text(
                                    text = ":",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBright.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                                CountdownUnitColumn(
                                    value = ss,
                                    label = "ثانية",
                                    tag = "countdown_seconds"
                                )
                            }
                        }
                    }
                }

                // Gregorian Card
                Surface(
                    modifier = Modifier
                        .weight(0.94f)
                        .height(106.dp)
                        .clickable { onOpenOccasions() }
                        .testTag("home_gregorian_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "التاريخ الميلادي",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            gregDateStr,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            weekdayAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 6 Feature Cards in 2 rows x 3 columns matching exact screenshot layout & colors
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-10).dp)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!permController.status.allCriticalGranted) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_permissions_banner"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, GoldChampagne),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(EmeraldDeep.copy(alpha = 0.12f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "تفعيل الأذونات",
                                        tint = EmeraldDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تفعيل الأذان التلقائي بملء الشاشة",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDeep
                                    )
                                    Text(
                                        text = "اسمح بالإشعارات والعمل بالخلفية ليظهر الأذان تلقائياً حتى خارج التطبيق",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = { permController.requestAllMissing() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("home_enable_permissions_button"),
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                            ) {
                                Text(
                                    text = "تفعيل الأذونات واستمرار العمل بالخلفية",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeFeatureTile(
                        title = "القرآن الكريم",
                        icon = Icons.Default.MenuBook,
                        bgColor = CardQuranGreen,
                        modifier = Modifier.weight(1f).testTag("home_tile_quran"),
                        onClick = onOpenQuran
                    )
                    HomeFeatureTile(
                        title = "الأذكار",
                        icon = Icons.Default.AutoAwesome,
                        bgColor = CardAzkarAmber,
                        modifier = Modifier.weight(1f).testTag("home_tile_azkar"),
                        onClick = onOpenAzkar
                    )
                    HomeFeatureTile(
                        title = "المسبحة",
                        icon = Icons.Default.RadioButtonChecked,
                        bgColor = CardTasbihPlum,
                        modifier = Modifier.weight(1f).testTag("home_tile_tasbih"),
                        onClick = onOpenTasbih
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeFeatureTile(
                        title = "الأدعية",
                        icon = Icons.Default.VolunteerActivism,
                        bgColor = CardDuaTeal,
                        modifier = Modifier.weight(1f).testTag("home_tile_duas"),
                        onClick = onOpenDuas
                    )
                    HomeFeatureTile(
                        title = "مواقيت الصلاة",
                        icon = Icons.Default.Mosque,
                        bgColor = CardPrayerIndigo,
                        modifier = Modifier.weight(1f).testTag("home_tile_prayer"),
                        onClick = onOpenPrayerTimes
                    )
                    HomeFeatureTile(
                        title = "القبلة",
                        icon = Icons.Default.Explore,
                        bgColor = CardQiblaEmerald,
                        modifier = Modifier.weight(1f).testTag("home_tile_qibla"),
                        onClick = onOpenQibla
                    )
                }

                // Quick access cards for Quran Audio & Islamic Occasions & AI Assistant
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickStripCard(
                        title = "الاستماع للقرآن",
                        subtitle = "تلاوات وتحميل",
                        icon = Icons.Default.Headphones,
                        modifier = Modifier.weight(1f).testTag("home_tile_audio"),
                        onClick = onOpenAudio
                    )
                    HomeQuickStripCard(
                        title = "المناسبات",
                        subtitle = "التقويم الهجري",
                        icon = Icons.Default.CalendarMonth,
                        modifier = Modifier.weight(1f).testTag("home_tile_occasions"),
                        onClick = onOpenOccasions
                    )
                    HomeQuickStripCard(
                        title = "المساعد",
                        subtitle = "استرشاد إسلامي",
                        icon = Icons.Default.Psychology,
                        modifier = Modifier.weight(1f).testTag("home_tile_assistant"),
                        onClick = onOpenAssistant
                    )
                }

                // Deceased Memorial Dedication Banner matching bottom of Home screenshot
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMemorial() }
                        .testTag("home_memorial_banner"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.65f)),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(
                                    Brush.verticalGradient(listOf(EmeraldDeep, EmeraldDark)),
                                    RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
                                )
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "دعاء ورحمة",
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EightPointStarRosette(modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "دعاء ورحمة للمرحومة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = DuasData.DECEASED_FULL_NAME,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "اللهم ارحمها واغفر لها واجعلها من أهل الجنة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "فتح قسم الدعاء",
                            tint = GoldChampagne
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeFeatureTile(
    title: String,
    icon: ImageVector,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(104.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(bgColor.copy(alpha = 0.92f), bgColor)
                    )
                )
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.White.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeQuickStripCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(74.dp)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = EmeraldDeep, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(title, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CountdownUnitColumn(
    value: String,
    label: String,
    tag: String
) {
    Column(
        modifier = Modifier.testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
            fontWeight = FontWeight.Bold,
            color = GoldBright,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = Color.White.copy(alpha = 0.82f),
            maxLines = 1,
            softWrap = false
        )
    }
}
