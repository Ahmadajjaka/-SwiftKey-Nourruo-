package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.content.DuasData
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorLogoEmblem
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val alphaAnim = remember { Animatable(0f) }
    var showContent by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "splash_dots")
    val dotAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "dots"
    )

    LaunchedEffect(Unit) {
        showContent = true
        alphaAnim.animateTo(1f, animationSpec = tween(750))
        delay(1500L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(EmeraldDark, EmeraldNight),
                    radius = 1200f
                )
            )
            .systemBarsPadding()
    ) {
        // Golden mihrab border & Islamic lattice matching reference Splash image
        Canvas(modifier = Modifier.fillMaxSize().alpha(alphaAnim.value)) {
            val w = size.width
            val h = size.height
            val pad = 18.dp.toPx()

            val mihrab = Path().apply {
                moveTo(pad, h - pad)
                lineTo(pad, h * 0.24f)
                quadraticTo(w * 0.16f, h * 0.12f, w * 0.50f, pad * 1.4f)
                quadraticTo(w * 0.84f, h * 0.12f, w - pad, h * 0.24f)
                lineTo(w - pad, h - pad)
                close()
            }
            drawPath(
                mihrab,
                color = GoldChampagne.copy(alpha = 0.72f),
                style = Stroke(width = 1.8.dp.toPx())
            )
            val innerMihrab = Path().apply {
                val p2 = pad + 8.dp.toPx()
                moveTo(p2, h - p2)
                lineTo(p2, h * 0.25f)
                quadraticTo(w * 0.18f, h * 0.14f, w * 0.50f, p2 * 1.45f)
                quadraticTo(w * 0.82f, h * 0.14f, w - p2, h * 0.25f)
                lineTo(w - p2, h - p2)
                close()
            }
            drawPath(
                innerMihrab,
                color = GoldChampagne.copy(alpha = 0.30f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Corner star accents
            listOf(
                Offset(pad * 2.2f, pad * 2.4f),
                Offset(w - pad * 2.2f, pad * 2.4f),
                Offset(pad * 2.2f, h - pad * 2.4f),
                Offset(w - pad * 2.2f, h - pad * 2.4f)
            ).forEach { c ->
                drawCircle(GoldChampagne.copy(alpha = 0.16f), 26.dp.toPx(), c, style = Stroke(1.dp.toPx()))
            }
        }

        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn(tween(700)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 36.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NoorLogoEmblem(modifier = Modifier.size(136.dp), goldColor = GoldBright)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "نور وَرَحْمَة",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                    fontWeight = FontWeight.Bold,
                    color = GoldBright
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(0.75f)
                ) {
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(GoldChampagne.copy(alpha = 0.5f)))
                    Spacer(modifier = Modifier.width(8.dp))
                    EightPointStarRosette(modifier = Modifier.size(22.dp), color = GoldBright)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(GoldChampagne.copy(alpha = 0.5f)))
                }
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "صدقة جارية عن روح المرحومة",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = DuasData.DECEASED_FULL_NAME,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "اللهم اغفر لها وارحمها واجعل هذا العمل نوراً لها وأجراً لا ينقطع",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldLight.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(42.dp))

                // Golden circular dot indicator matching reference Splash
                Canvas(modifier = Modifier.size(34.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension * 0.36f
                    for (i in 0 until 8) {
                        val a = ((i * 45f) + dotAngle) * PI / 180.0
                        val px = cx + (radius * cos(a)).toFloat()
                        val py = cy + (radius * sin(a)).toFloat()
                        val alpha = ((i + 1) / 8f).coerceIn(0.25f, 1f)
                        drawCircle(
                            color = GoldChampagne.copy(alpha = alpha),
                            radius = (2.2f + i * 0.22f).dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingServicesScreen(
    onFinishOnboarding: () -> Unit,
    onRequestGpsUpdate: () -> Unit
) {
    val context = LocalContext.current
    var refreshTick by remember { mutableIntStateOf(0) }
    var runningSequential by remember { mutableStateOf(false) }

    val hasNotifications = remember(refreshTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }
    val hasExactAlarm = remember(refreshTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else true
    }
    val hasFullScreen = remember(refreshTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).canUseFullScreenIntent()
        } else true
    }
    val hasLocation = remember(refreshTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
    val ignoringBattery = remember(refreshTick) {
        (context.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(context.packageName)
    }

    var stepNotice by remember { mutableStateOf<String?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        refreshTick++
        if (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            onRequestGpsUpdate()
        } else {
            stepNotice = "تم ضبط مواقيت الصلاة على دمشق افتراضياً، ويمكنك اختيار أي محافظة سورية من الإعدادات."
        }
        runningSequential = false
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        refreshTick++
        if (!granted) {
            stepNotice = "تم رفض إذن الإشعارات؛ لن تظهر تنبيهات الأذان والأذكار حتى تفعّله من الإعدادات."
        }
        if (runningSequential) {
            locationLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(EmeraldDeep, CircleShape)
                    .border(2.dp, GoldChampagne, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                NoorLogoEmblem(modifier = Modifier.size(46.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "اجعل نور ورحمة رفيقك إلى الصلاة والذكر",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "اسمح لتطبيق نور ورحمة بتذكيرك بمواقيت الصلاة والأذكار والمناسبات الإسلامية، حتى لا تفوتك لحظات الخير.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))

            PermissionStatusRow(
                icon = Icons.Default.NotificationsActive,
                title = "الإشعارات والأذكار",
                subtitle = "لتنبيهات الأذان قبل الصلاة والأذكار والمناسبات",
                granted = hasNotifications,
                onEnable = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            )
            PermissionStatusRow(
                icon = Icons.Default.Alarm,
                title = "التنبيهات الدقيقة لمواعيد الصلاة",
                subtitle = "لتشغيل الأذان في وقته الدقيق حتى عند إغلاق التطبيق",
                granted = hasExactAlarm,
                onEnable = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        context.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                        )
                    }
                    refreshTick++
                }
            )
            PermissionStatusRow(
                icon = Icons.Default.OpenInFull,
                title = "شاشة الأذان بملء الشاشة",
                subtitle = "لعرض شاشة الأذان الهادئة عند دخول وقت الصلاة",
                granted = hasFullScreen,
                onEnable = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                        )
                    }
                    refreshTick++
                }
            )
            PermissionStatusRow(
                icon = Icons.Default.LocationOn,
                title = "الموقع الجغرافي (اختياري)",
                subtitle = if (hasLocation) "مفعّل لحساب مواقيت الصلاة والقبلة" else "الافتراضي: دمشق مع دعم المحافظات السورية يدوياً",
                granted = hasLocation,
                onEnable = {
                    locationLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                    )
                }
            )
            PermissionStatusRow(
                icon = Icons.Default.BatteryChargingFull,
                title = "استمرار العمل في الخلفية",
                subtitle = "استثناء التطبيق من قيود البطارية لضمان عدم تأخر الأذان",
                granted = ignoringBattery,
                onEnable = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        )
                    }
                    refreshTick++
                }
            )

            if (stepNotice != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldChampagne.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, GoldChampagne)
                ) {
                    Text(
                        text = stepNotice.orEmpty(),
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    runningSequential = true
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifications) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else if (!hasLocation) {
                        locationLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        )
                    } else {
                        onFinishOnboarding()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("activate_all_services_button"),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
            ) {
                Text("تفعيل جميع الخدمات", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onFinishOnboarding,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("continue_to_home_button"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, EmeraldDeep)
            ) {
                Text("متابعة إلى الرئيسية", fontWeight = FontWeight.SemiBold)
            }

            TextButton(onClick = onFinishOnboarding) {
                Text("تخطي الآن (دمشق مفعّلة افتراضياً)")
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onEnable: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(EmeraldDeep.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = EmeraldDeep, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (granted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "مفعّل",
                    tint = SemanticSuccess,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                TextButton(onClick = onEnable) {
                    Text("تفعيل", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
