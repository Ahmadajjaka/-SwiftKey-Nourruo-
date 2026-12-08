package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.quran.QuranRepository
import com.example.domain.prayer.DailyPrayerSchedule
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    schedule: DailyPrayerSchedule,
    onRequestGps: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var hasCompassSensor by remember { mutableStateOf(true) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        if (res[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            res[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            onRequestGps()
        }
    }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            hasCompassSensor = false
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val rotationMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            var smoothed = 0f

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                            smoothed = lowPassDeg(smoothed, deg)
                            azimuthDeg = smoothed
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rotationMatrix, orientation)
                                val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                                smoothed = lowPassDeg(smoothed, deg)
                                azimuthDeg = smoothed
                            }
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    sensorAccuracy = accuracy
                }
            }

            if (rotSensor != null) {
                sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val qiblaBearing = schedule.qiblaBearing.toFloat()
    val relativeAngle by animateFloatAsState(
        targetValue = (qiblaBearing - azimuthDeg),
        label = "qibla_needle"
    )
    val qiblaInt = qiblaBearing.roundToInt()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "القبلة",
                subtitle = "اتجاهك إلى بيت الله الحرام",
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
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!hasCompassSensor) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SemanticWarning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SemanticWarning)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = SemanticWarning)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "جهازك لا يحتوي على مستشعر بوصلة مغناطيسية؛ زاوية القبلة من الشمال الحقيقي هي $qiblaInt° باتجاه الجنوب الشرقي/الجنوب حسب موقعك.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Emerald & Gold Compass Dial matching reference Qibla screenshot
                Box(
                    modifier = Modifier
                        .size(274.dp)
                        .testTag("qibla_compass_dial"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension * 0.48f

                        // Gold outer bezel
                        drawCircle(
                            brush = Brush.linearGradient(listOf(GoldChampagne, Color(0xFFF3DFA6), GoldChampagne)),
                            radius = outerR,
                            center = Offset(cx, cy)
                        )
                        // Deep emerald ring
                        drawCircle(color = EmeraldDark, radius = outerR * 0.93f, center = Offset(cx, cy))
                        // Ivory inner face
                        drawCircle(color = Color(0xFFFCF7EB), radius = outerR * 0.78f, center = Offset(cx, cy))

                        // Tick marks on emerald ring
                        rotate(-azimuthDeg, pivot = Offset(cx, cy)) {
                            for (deg in 0 until 360 step 10) {
                                val rad = deg * PI / 180.0
                                val inner = if (deg % 30 == 0) outerR * 0.79f else outerR * 0.84f
                                val outer = outerR * 0.90f
                                drawLine(
                                    color = if (deg == 0) GoldChampagne else Color.White.copy(alpha = 0.65f),
                                    start = Offset(cx + (inner * sin(rad)).toFloat(), cy - (inner * cos(rad)).toFloat()),
                                    end = Offset(cx + (outer * sin(rad)).toFloat(), cy - (outer * cos(rad)).toFloat()),
                                    strokeWidth = if (deg % 30 == 0) 2.dp.toPx() else 1.dp.toPx()
                                )
                            }
                        }

                        // Subtle rosette inside face
                        drawCircle(
                            color = GoldChampagne.copy(alpha = 0.35f),
                            radius = outerR * 0.38f,
                            center = Offset(cx, cy),
                            style = Stroke(1.2.dp.toPx())
                        )

                        // Rotating Qibla Needle (Emerald tip -> Kaaba, Gold tail)
                        rotate(relativeAngle, pivot = Offset(cx, cy)) {
                            val northTip = Path().apply {
                                moveTo(cx, cy - outerR * 0.70f)
                                lineTo(cx - 11.dp.toPx(), cy)
                                lineTo(cx + 11.dp.toPx(), cy)
                                close()
                            }
                            drawPath(northTip, EmeraldDeep)

                            val southTail = Path().apply {
                                moveTo(cx, cy + outerR * 0.62f)
                                lineTo(cx - 10.dp.toPx(), cy)
                                lineTo(cx + 10.dp.toPx(), cy)
                                close()
                            }
                            drawPath(southTail, GoldChampagne)
                        }

                        // Center Pivot
                        drawCircle(GoldChampagne, radius = 13.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(EmeraldDark, radius = 7.dp.toPx(), center = Offset(cx, cy))
                    }

                    // Cardinal labels around dial
                    Text("شمال N", modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp), style = MaterialTheme.typography.labelSmall, color = GoldChampagne, fontWeight = FontWeight.Bold)
                    Text("جنوب S", modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp), style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }

                // Degree Display matching reference screenshot
                Text(
                    text = "${QuranRepository.toArabicIndicDigits(qiblaInt)}°",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep
                )

                Surface(shape = RoundedCornerShape(22.dp), color = EmeraldDeep) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Mosque, contentDescription = null, tint = GoldChampagne, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("اتجاه القبلة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Text(
                    text = "للحصول على دقة أفضل، ضع الهاتف بشكل مستوٍ وحرّكه على شكل رقم 8 لمعايرة البوصلة بعيداً عن المعادن.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Footer Location & Sensor Accuracy Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val hasCoarse = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasFine = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasCoarse || hasFine) onRequestGps()
                            else locationLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                        .testTag("qibla_location_footer"),
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldSoft.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("موقعك الحالي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${schedule.locationLabel}، ${schedule.countryLabel}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val accText = when (sensorAccuracy) {
                                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة عالية"
                                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة متوسطة"
                                else -> "تحتاج معايرة"
                            }
                            Text(accText, style = MaterialTheme.typography.labelSmall, color = SemanticSuccess, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.MyLocation, contentDescription = "تحديث الموقع", tint = EmeraldDeep)
                        }
                    }
                }
            }
        }
    }
}

private fun lowPassDeg(prev: Float, next: Float): Float {
    var diff = next - prev
    while (diff < -180f) diff += 360f
    while (diff > 180f) diff -= 360f
    return (prev + 0.18f * diff + 360f) % 360f
}
