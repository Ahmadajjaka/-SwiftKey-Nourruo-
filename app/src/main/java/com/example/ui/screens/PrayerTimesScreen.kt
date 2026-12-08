package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.audio.AudioCatalog
import com.example.data.local.PrayerConfigEntity
import com.example.domain.prayer.DailyPrayerSchedule
import com.example.domain.prayer.PrayerKey
import com.example.domain.prayer.PrayerTimeEngine
import com.example.domain.prayer.SyriaGovernorates
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldChampagne

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    schedule: DailyPrayerSchedule,
    selectedGovernorateId: String,
    useGpsLocation: Boolean,
    isLocatingGps: Boolean,
    calculationMethodId: String,
    asrMadhhab: String,
    use24HourFormat: Boolean,
    prayerConfigs: List<PrayerConfigEntity>,
    onSelectGovernorate: (String) -> Unit,
    onRequestGps: () -> Unit,
    onSelectMethod: (String) -> Unit,
    onSelectMadhhab: (String) -> Unit,
    onToggle24HourFormat: (Boolean) -> Unit,
    onUpdatePrayerConfig: (PrayerConfigEntity) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var govDropdown by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var editingPrayer by remember { mutableStateOf<PrayerKey?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        if (res[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            res[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            onRequestGps()
        }
    }

    val (hh, mm, ss) = PrayerTimeEngine.formatCountdown(schedule.remainingMillis)
    val configMap = remember(prayerConfigs) { prayerConfigs.associateBy { it.prayerKey } }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "مواقيت الصلاة",
                subtitle = "معاً إلى طاعة الله",
                onBack = onBack,
                trailingAction = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "الإعدادات", tint = Color.White)
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Governorate Selector + GPS Button matching reference Prayer Times screenshot
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier
                                    .clickable { govDropdown = true }
                                    .testTag("prayer_city_selector"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldDeep)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(schedule.locationLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "تغيير المحافظة")
                                    }
                                    Text(
                                        if (useGpsLocation) "تحديد تلقائي عبر GPS" else schedule.countryLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            DropdownMenu(expanded = govDropdown, onDismissRequest = { govDropdown = false }) {
                                SyriaGovernorates.all.forEach { gov ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                gov.nameAr,
                                                fontWeight = if (!useGpsLocation && gov.id == selectedGovernorateId) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            govDropdown = false
                                            onSelectGovernorate(gov.id)
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasCoarse || hasFine) {
                                    onRequestGps()
                                } else {
                                    locationLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                    )
                                }
                            },
                            modifier = Modifier.testTag("prayer_gps_button")
                        ) {
                            if (isLocatingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = EmeraldDeep
                                )
                            } else {
                                Icon(Icons.Default.MyLocation, contentDescription = "تحديد الموقع تلقائياً", tint = EmeraldDeep)
                            }
                        }
                    }
                }

                // Mosque Sunset Hero Next-Prayer Card matching reference screenshot
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.65f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_next_prayer_mosque_1796717907122),
                            contentDescription = "صورة جامع للصلاة القادمة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to Color(0xFFF6EEDB).copy(alpha = 0.94f),
                                        0.48f to Color(0xFFEDD9AE).copy(alpha = 0.80f),
                                        1.0f to Color(0xFFD5A95D).copy(alpha = 0.14f)
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(shape = RoundedCornerShape(14.dp), color = EmeraldDeep) {
                                    Text(
                                        "الصلاة القادمة",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    schedule.nextPrayer.prayerKey.titleAr,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A2A22)
                                )
                                Text(
                                    "متبقي على الأذان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF3E4B44)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = hh,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 23.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF14241C)
                                    )
                                    Text(
                                        text = ":",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF14241C)
                                    )
                                    Text(
                                        text = mm,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 23.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF14241C)
                                    )
                                    Text(
                                        text = ":",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF14241C)
                                    )
                                    Text(
                                        text = ss,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 23.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF14241C)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(GoldBright.copy(alpha = 0.85f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Mosque, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }

                // 6 Prayer Times Card List matching reference screenshot
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        schedule.prayers.forEachIndexed { idx, entry ->
                            val (tint, icon) = prayerIconAndTint(entry.prayerKey)
                            val cfg = configMap[entry.prayerKey.key]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (entry.isNext) EmeraldSoft.copy(alpha = 0.6f) else Color.Transparent)
                                    .clickable { editingPrayer = entry.prayerKey }
                                    .padding(horizontal = 16.dp, vertical = 13.dp)
                                    .testTag("prayer_row_${entry.prayerKey.key}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(36.dp).background(tint, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = entry.prayerKey.titleAr, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            entry.prayerKey.titleAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold
                                        )
                                        if (entry.prayerKey.isFard && cfg != null) {
                                            Text(
                                                if (cfg.adhanEnabled) "الأذان مفعّل" else "الأذان متوقف",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        entry.formattedTime,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.isNext) EmeraldDeep else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "إعدادات الصلاة", tint = GoldChampagne)
                                }
                            }
                            if (idx < schedule.prayers.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            }
                        }
                    }
                }

                // Bottom 2 Config Cards: Calculation Method & Asr Madhhab
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showMethodSheet = true }
                            .testTag("prayer_method_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("طريقة الحساب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                PrayerTimeEngine.getMethodTitle(calculationMethodId),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDeep
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                onSelectMadhhab(if (asrMadhhab == "SHAFI") "HANAFI" else "SHAFI")
                            }
                            .testTag("prayer_madhhab_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("المذهب الفقهي للعصر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (asrMadhhab == "HANAFI") "الحنفي" else "الجمهور (الشافعي والمالكي والحنبلي)",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDeep
                            )
                        }
                    }
                }

                // 12-hour vs 24-hour Clock Format Toggle Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("نظام التوقيت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (use24HourFormat) "النظام العالمي ٢٤ ساعة (مثال: ١٨:١٤)" else "نظام ١٢ ساعة صباحاً / مساءً (مثال: ٠٦:١٤ م)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(false to "١٢ ساعة", true to "٢٤ ساعة").forEach { (is24, lbl) ->
                                val active = use24HourFormat == is24
                                Surface(
                                    modifier = Modifier
                                        .clickable { onToggle24HourFormat(is24) }
                                        .testTag(if (is24) "clock_24h_button" else "clock_12h_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) EmeraldDeep else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = lbl,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Per-Prayer Independent Settings Sheet
    val targetKey = editingPrayer
    if (targetKey != null) {
        val cfg = configMap[targetKey.key] ?: PrayerConfigEntity(targetKey.key)
        ModalBottomSheet(onDismissRequest = { editingPrayer = null }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("إعدادات صلاة ${targetKey.titleAr}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (targetKey.isFard) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("تشغيل الأذان التلقائي", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = cfg.adhanEnabled,
                            onCheckedChange = { onUpdatePrayerConfig(cfg.copy(adhanEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("تذكير قبل الصلاة بـ ١٠ دقائق", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = cfg.preReminder10Min,
                            onCheckedChange = { onUpdatePrayerConfig(cfg.copy(preReminder10Min = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("تذكير قبل الصلاة بـ ٥ دقائق", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = cfg.preReminder5Min,
                            onCheckedChange = { onUpdatePrayerConfig(cfg.copy(preReminder5Min = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep)
                        )
                    }
                    Text("صوت المؤذن لهذه الصلاة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    AudioCatalog.muadhins.forEach { m ->
                        val selected = cfg.muadhinId == m.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdatePrayerConfig(cfg.copy(muadhinId = m.id)) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) EmeraldSoft else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (selected) EmeraldDeep else MaterialTheme.colorScheme.outline)
                        ) {
                            Text(m.nameAr, modifier = Modifier.padding(12.dp), fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("تعديل فرق الدقائق يدوياً", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { onUpdatePrayerConfig(cfg.copy(offsetMinutes = (cfg.offsetMinutes - 1).coerceIn(-15, 15))) }) { Text("-") }
                        Text("${cfg.offsetMinutes} د", fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = { onUpdatePrayerConfig(cfg.copy(offsetMinutes = (cfg.offsetMinutes + 1).coerceIn(-15, 15))) }) { Text("+") }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(onDismissRequest = { showMethodSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("اختر طريقة الحساب", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                PrayerTimeEngine.calculationMethods.forEach { method ->
                    val selected = method.id == calculationMethodId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectMethod(method.id)
                                showMethodSheet = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) EmeraldSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) EmeraldDeep else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(method.titleAr, modifier = Modifier.padding(14.dp), fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private fun prayerIconAndTint(key: PrayerKey) = when (key) {
    PrayerKey.FAJR -> Color(0xFF5A9BD4) to Icons.Default.WbTwilight
    PrayerKey.SUNRISE -> Color(0xFFE5A93B) to Icons.Default.BrightnessHigh
    PrayerKey.DHUHR -> Color(0xFF1B8A5A) to Icons.Default.WbSunny
    PrayerKey.ASR -> Color(0xFFD88B2B) to Icons.Default.BrightnessLow
    PrayerKey.MAGHRIB -> Color(0xFFCF5B38) to Icons.Default.WbTwilight
    PrayerKey.ISHA -> Color(0xFF193C5A) to Icons.Default.NightsStay
}
