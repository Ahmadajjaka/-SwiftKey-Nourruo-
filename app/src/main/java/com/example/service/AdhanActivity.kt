package com.example.service

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.audio.AudioCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.domain.prayer.PrayerTimeEngine
import com.example.domain.prayer.SyriaGovernorates
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NoorWaRahmaTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdhanActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        val prayerNameExtra = intent.getStringExtra(AlarmReceiver.EXTRA_PRAYER_NAME)
        val cityExtra = intent.getStringExtra(AlarmReceiver.EXTRA_CITY_NAME)
        val muadhinIdExtra = intent.getStringExtra(AlarmReceiver.EXTRA_MUADHIN_ID)

        setContent {
            NoorWaRahmaTheme(darkTheme = true) {
                val activePrayer by AdhanService.activePrayerName.collectAsStateWithLifecycle()
                val activeCity by AdhanService.activeCity.collectAsStateWithLifecycle()
                val activeMuadhin by AdhanService.activeMuadhin.collectAsStateWithLifecycle()
                val isMuted by AdhanService.isMuted.collectAsStateWithLifecycle()

                var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
                LaunchedEffect(Unit) {
                    while (true) {
                        nowMs = System.currentTimeMillis()
                        delay(1000L)
                    }
                }

                val prefsRepo = remember { UserPreferencesRepository(applicationContext) }
                val prefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(
                    initialValue = com.example.data.local.UserPreferences()
                )
                val gov = SyriaGovernorates.findById(prefs.selectedGovernorateId)
                val schedule = remember(prefs, nowMs / 60_000L) {
                    PrayerTimeEngine.computeSchedule(
                        latitude = if (prefs.useGpsLocation) prefs.gpsLat else gov.latitude,
                        longitude = if (prefs.useGpsLocation) prefs.gpsLon else gov.longitude,
                        locationLabel = if (prefs.useGpsLocation) prefs.gpsCityLabel else gov.nameAr,
                        countryLabel = gov.countryAr,
                        methodId = prefs.calculationMethodId,
                        asrMadhhab = prefs.asrMadhhab,
                        configs = emptyMap(),
                        nowMillis = nowMs
                    )
                }

                AdhanFullScreenContent(
                    prayerName = prayerNameExtra ?: activePrayer,
                    cityName = cityExtra ?: activeCity,
                    muadhinName = muadhinIdExtra?.let { AudioCatalog.findMuadhin(it).nameAr } ?: activeMuadhin,
                    currentTime = SimpleDateFormat("hh:mm a", Locale("ar")).format(Date(nowMs)),
                    nextPrayerName = schedule.nextPrayer.prayerKey.titleAr,
                    nextPrayerCountdown = PrayerTimeEngine.formatCountdown(
                        (schedule.nextPrayer.timeMillis - nowMs).coerceAtLeast(0L)
                    ).let { "${it.first}:${it.second}:${it.third}" },
                    isMuted = isMuted,
                    onStop = {
                        startService(Intent(this, AdhanService::class.java).apply {
                            action = AdhanService.ACTION_STOP_ADHAN
                        })
                        finish()
                    },
                    onMute = {
                        startService(Intent(this, AdhanService::class.java).apply {
                            action = AdhanService.ACTION_MUTE_ADHAN
                        })
                    },
                    onSnooze = {
                        startService(Intent(this, AdhanService::class.java).apply {
                            action = AdhanService.ACTION_SNOOZE_ADHAN
                        })
                        finish()
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
fun AdhanFullScreenContent(
    prayerName: String,
    cityName: String,
    muadhinName: String,
    currentTime: String,
    nextPrayerName: String,
    nextPrayerCountdown: String,
    isMuted: Boolean,
    onStop: () -> Unit,
    onMute: () -> Unit,
    onSnooze: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(EmeraldNight, EmeraldDark, EmeraldDeep, EmeraldNight)
                )
            )
            .systemBarsPadding()
    ) {
        // Subtle Islamic geometric rings in background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.28f)
            listOf(120.dp.toPx(), 175.dp.toPx(), 230.dp.toPx()).forEach { r ->
                drawCircle(
                    color = GoldChampagne.copy(alpha = 0.14f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "نور ورحمة",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldChampagne
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldLight.copy(alpha = 0.85f)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .background(GoldChampagne.copy(alpha = 0.16f), CircleShape)
                        .border(1.5.dp, GoldChampagne, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = "الأذان",
                        tint = GoldChampagne,
                        modifier = Modifier.size(46.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "حان الآن موعد صلاة",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldLight
                )
                Text(
                    text = prayerName,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldChampagne
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = muadhinName,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.07f),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "دعاء بعد الأذان",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldChampagne
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "اللهم ربَّ هذه الدعوة التامة، والصلاة القائمة، آتِ محمداً الوسيلة والفضيلة، وابعثه مقاماً محموداً الذي وعدته.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "الصلاة القادمة: $nextPrayerName • متبقي $nextPrayerCountdown",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldLight.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("adhan_stop_button"),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldChampagne,
                        contentColor = EmeraldNight
                    )
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "إيقاف الأذان")
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("إيقاف الأذان", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onMute,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("adhan_mute_button"),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = "كتم", tint = Color.White)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (isMuted) "تم الكتم" else "كتم الصوت", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = onSnooze,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("adhan_snooze_button"),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Snooze, contentDescription = "تأجيل", tint = Color.White)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("تأجيل ٥ دقائق", color = Color.White)
                    }
                }
            }
        }
    }
}
