package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.audio.AudioCatalog
import com.example.data.audio.MuadhinVoice
import com.example.data.content.DuasData
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.UserPreferences
import com.example.service.AdhanActivity
import com.example.service.AdhanService
import com.example.service.AlarmReceiver
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.NoorLogoEmblem
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.components.rememberSequentialPermissionsController
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.SemanticSuccess

@Composable
fun MoreMenuScreen(
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val itemsList = listOf(
        Triple("مواقيت الصلاة والمحافظات", Icons.Default.Mosque, "prayer_times"),
        Triple("بوصلة القبلة", Icons.Default.Explore, "qibla"),
        Triple("مكتبة الأدعية", Icons.Default.VolunteerActivism, "duas"),
        Triple("الاستماع للقرآن الكريم", Icons.Default.Headphones, "audio_player"),
        Triple("مكتبة أصوات المؤذنين", Icons.Default.NotificationsActive, "muadhins"),
        Triple("دعاء ورحمة للمرحومة", Icons.Default.Favorite, "memorial"),
        Triple("التقويم الهجري والمناسبات", Icons.Default.CalendarMonth, "occasions"),
        Triple("الصلاة على النبي ﷺ", Icons.Default.EightPointStarRosettePlaceholder, "salawat"),
        Triple("البحث الإسلامي الشامل", Icons.Default.Search, "search"),
        Triple("المساعد الإسلامي", Icons.Default.Psychology, "assistant"),
        Triple("الإعدادات والنسخ الاحتياطي", Icons.Default.Settings, "settings"),
        Triple("حول التطبيق والصدقة الجارية", Icons.Default.Info, "about")
    )

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "المزيد",
                subtitle = "جميع خدمات تطبيق نور ورحمة"
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(itemsList) { (title, icon, route) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(route) }
                            .testTag("more_item_$route"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp).background(EmeraldSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = title, tint = EmeraldDeep, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = GoldChampagne)
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = {
                            val shareText = "تطبيق «نور ورحمة» الإسلامي الشامل — صدقة جارية عن روح ${DuasData.DECEASED_FULL_NAME}\nاللهم اجعل هذا العمل نوراً لها وأجراً لا ينقطع."
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    },
                                    "مشاركة التطبيق"
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, EmeraldDeep)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = EmeraldDeep)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("مشاركة التطبيق كصدقة جارية", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    }
                }
            }
        }
    }
}

private val Icons.Filled.EightPointStarRosettePlaceholder: ImageVector
    get() = Icons.Default.Mosque

@Composable
fun MuadhinLibraryScreen(
    selectedMuadhinId: String,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Float>,
    onSelectMuadhin: (String) -> Unit,
    onPreviewMuadhin: (String) -> Unit,
    onDownloadMuadhin: (MuadhinVoice) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val downloadedIds = remember(downloadedAudio) {
        downloadedAudio.filter { it.completed }.map { it.id }.toSet()
    }
    var pendingConsent by remember { mutableStateOf<MuadhinVoice?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "مكتبة أصوات المؤذنين",
                subtitle = "يعمل الأذان دون إنترنت بعد التنزيل",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(AudioCatalog.muadhins, key = { it.id }) { m ->
                    val dlId = "muadhin_${m.id}"
                    val isLocalReady = m.rawResId != null || (dlId in downloadedIds)
                    val isSelected = m.id == selectedMuadhinId
                    val progress = downloadProgress[dlId]

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isLocalReady) onSelectMuadhin(m.id) else pendingConsent = m
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (isSelected) EmeraldDeep else MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onPreviewMuadhin(m.id) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "معاينة", tint = EmeraldDeep)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val statusText = when {
                                    m.rawResId != null -> "مضمّن محلياً — جاهز دون إنترنت (${m.approxSizeKb} كيلوبايت)"
                                    dlId in downloadedIds -> "محمّل محلياً — يعمل دون إنترنت (${m.approxSizeKb} كيلوبايت)"
                                    else -> "تنزيل اختياري (${m.approxSizeKb} كيلوبايت تقريباً)"
                                }
                                Text(
                                    statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLocalReady) SemanticSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (progress != null) {
                                CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else if (m.rawResId != null) {
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "محدد", tint = EmeraldDeep)
                                } else {
                                    TextButton(onClick = { onSelectMuadhin(m.id) }) {
                                        Text("اختيار", fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else if (dlId in downloadedIds) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "محدد", tint = EmeraldDeep)
                                    } else {
                                        TextButton(onClick = { onSelectMuadhin(m.id) }) {
                                            Text("اختيار", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteDownload(dlId) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف الصوت", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            } else {
                                IconButton(onClick = { pendingConsent = m }) {
                                    Icon(Icons.Default.Download, contentDescription = "تنزيل", tint = EmeraldDeep)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val svcIntent = Intent(context, AdhanService::class.java).apply {
                                action = AdhanService.ACTION_START_ADHAN
                                putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, "DHUHR")
                                putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, "تجربة الأذان")
                                putExtra(AlarmReceiver.EXTRA_CITY_NAME, "دمشق")
                                putExtra(AlarmReceiver.EXTRA_MUADHIN_ID, selectedMuadhinId)
                            }
                            ContextCompat.startForegroundService(context, svcIntent)
                            context.startActivity(
                                Intent(context, AdhanActivity::class.java).apply {
                                    putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, "تجربة الأذان")
                                    putExtra(AlarmReceiver.EXTRA_CITY_NAME, "دمشق")
                                    putExtra(AlarmReceiver.EXTRA_MUADHIN_ID, selectedMuadhinId)
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("test_adhan_button"),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                    ) {
                        Text("اختبار صوت وشاشة الأذان الآن", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }

    val target = pendingConsent
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingConsent = null },
            title = { Text("تنزيل صوت المؤذن") },
            text = { Text("هل ترغب بتنزيل ${target.nameAr}؟ الحجم المطلوب حوالي ${target.approxSizeKb} كيلوبايت وسيتم حفظه للعمل دون إنترنت.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDownloadMuadhin(target)
                        pendingConsent = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                ) { Text("تنزيل", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { pendingConsent = null }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    downloadedAudio: List<DownloadedAudioEntity>,
    onSetDarkMode: (Int) -> Unit,
    onSetUse24HourFormat: (Boolean) -> Unit,
    onSetAdhanGlobal: (Boolean) -> Unit,
    onSetAdhanAudioPrefs: (Float, Boolean) -> Unit,
    onUpdateReminders: (
        morning: Boolean?,
        evening: Boolean?,
        salawat: Boolean?,
        kahf: Boolean?,
        mulk: Boolean?,
        kursi: Boolean?,
        deceased: Boolean?,
        occasions: Boolean?
    ) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onExportBackup: (android.net.Uri) -> Unit,
    onImportBackup: (android.net.Uri) -> Unit,
    onOpenMuadhins: () -> Unit,
    onOpenPrayerSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onRequestGpsUpdate: () -> Unit = {},
    onBack: () -> Unit
) {
    val permController = rememberSequentialPermissionsController(onLocationGranted = onRequestGpsUpdate)
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportBackup) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportBackup) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "الإعدادات",
                subtitle = "التخصيص والتنبيهات والنسخ الاحتياطي",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Appearance
                SettingsSectionCard("المظهر والخط") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val row1 = listOf(1 to "عاجي نهاري", 3 to "أخضر وأبيض")
                        val row2 = listOf(0 to "تلقائي", 2 to "ليلي")
                        listOf(row1, row2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { (mode, label) ->
                                    val active = prefs.darkMode == mode
                                    Button(
                                        onClick = { onSetDarkMode(mode) },
                                        modifier = Modifier.weight(1f).testTag("theme_mode_$mode"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (active) EmeraldDeep else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    ) { Text(label) }
                                }
                            }
                        }
                    }
                }

                // Adhan & Prayer
                SettingsSectionCard("الأذان ومواقيت الصلاة") {
                    SettingsSwitchRow("تفعيل نظام الأذان التلقائي", prefs.adhanEnabledGlobal, onSetAdhanGlobal)
                    SettingsSwitchRow("نظام ٢٤ ساعة لمواقيت الصلاة", prefs.use24HourFormat, onSetUse24HourFormat)
                    SettingsSwitchRow("الاهتزاز عند الأذان", prefs.adhanVibrate) { onSetAdhanAudioPrefs(prefs.adhanVolume, it) }
                    Text("مستوى صوت الأذان (${(prefs.adhanVolume * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = prefs.adhanVolume,
                        onValueChange = { onSetAdhanAudioPrefs(it, prefs.adhanVibrate) },
                        valueRange = 0.1f..1.0f
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenMuadhins, modifier = Modifier.weight(1f)) { Text("مكتبة المؤذنين") }
                        OutlinedButton(onClick = onOpenPrayerSettings, modifier = Modifier.weight(1f)) { Text("المحافظة والحساب") }
                    }
                    OutlinedButton(
                        onClick = { permController.requestAllMissing() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_enable_permissions_button"),
                        border = BorderStroke(1.dp, EmeraldDeep)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (permController.status.allGranted) "الأذونات واستمرار الخلفية مفعّلة ✓"
                            else "تفعيل الأذونات واستمرار العمل بالخلفية",
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldDeep
                        )
                    }
                }

                // Spiritual Reminders
                SettingsSectionCard("إعدادات التذكيرات والأذكار") {
                    SettingsSwitchRow("أذكار الصباح", prefs.morningAzkarReminder) { onUpdateReminders(it, null, null, null, null, null, null, null) }
                    SettingsSwitchRow("أذكار المساء", prefs.eveningAzkarReminder) { onUpdateReminders(null, it, null, null, null, null, null, null) }
                    SettingsSwitchRow("الصلاة على النبي ﷺ (٥ مرات يومياً)", prefs.salawatReminderEnabled) { onUpdateReminders(null, null, it, null, null, null, null, null) }
                    SettingsSwitchRow("سورة الكهف كل يوم جمعة", prefs.kahfReminderEnabled) { onUpdateReminders(null, null, null, it, null, null, null, null) }
                    SettingsSwitchRow("سورة الملك كل ليلة", prefs.mulkReminderEnabled) { onUpdateReminders(null, null, null, null, it, null, null, null) }
                    SettingsSwitchRow("آية الكرسي يومياً", prefs.kursiReminderEnabled) { onUpdateReminders(null, null, null, null, null, it, null, null) }
                    SettingsSwitchRow("تذكير بالدعاء للحجة نفّوس النبهان", prefs.deceasedReminderEnabled) { onUpdateReminders(null, null, null, null, null, null, it, null) }
                    SettingsSwitchRow("تنبيهات المناسبات الإسلامية", prefs.occasionsReminderEnabled) { onUpdateReminders(null, null, null, null, null, null, null, it) }
                }

                // Downloads Management
                SettingsSectionCard("إدارة التنزيلات الصوتية (${downloadedAudio.size})") {
                    if (downloadedAudio.isEmpty()) {
                        Text("لا توجد ملفات صوتية محملة إضافية حالياً.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        downloadedAudio.forEach { dl ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(dl.title, style = MaterialTheme.typography.bodyMedium)
                                        Text("${dl.fileSizeBytes / 1024} كيلوبايت", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onDeleteDownload(dl.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                // Backup & Restore + Privacy + About
                SettingsSectionCard("النسخ الاحتياطي والخصوصية") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("noor_wa_rahma_backup.json") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تصدير نسخة", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("استعادة")
                        }
                    }
                    Text(
                        "الخصوصية: يعمل تطبيق نور ورحمة محلياً بالكامل ولا يجمع بيانات شخصية ولا يحتوي على إعلانات.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onOpenAbout, modifier = Modifier.align(Alignment.End)) {
                        Text("حول التطبيق ←", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep)
        )
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "حول التطبيق",
                subtitle = "نور ورحمة",
                onBack = onBack
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NoorLogoEmblem(modifier = Modifier.size(92.dp))
                Text("نور ورحمة", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EightPointStarRosette(modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("صدقة جارية عن روح", style = MaterialTheme.typography.titleMedium, color = GoldChampagne, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    EightPointStarRosette(modifier = Modifier.size(16.dp))
                }
                Text(
                    DuasData.DECEASED_FULL_NAME,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "نسأل الله أن يتقبل هذا العمل، وأن يجعله سبباً للخير والنفع، وأن يرحمها رحمة واسعة، ويجعله نوراً لها وأجراً لا ينقطع، ويرفع درجتها في جنات النعيم.",
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
                Button(
                    onClick = {
                        val msg = "تطبيق «نور ورحمة» — صدقة جارية عن روح ${DuasData.DECEASED_FULL_NAME}\nاللهم اجعل هذا العمل نوراً لها وأجراً لا ينقطع."
                        context.startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, msg)
                                },
                                "مشاركة التطبيق"
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("مشاركة التطبيق", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
