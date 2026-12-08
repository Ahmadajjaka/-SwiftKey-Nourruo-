package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomDhikrEntity
import com.example.data.local.TasbihSessionEntity
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldChampagne
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    activeDhikr: String,
    currentCount: Int,
    target: Int,
    dailyTotal: Int,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    sessions: List<TasbihSessionEntity>,
    customDhikrs: List<CustomDhikrEntity>,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectDhikrAndTarget: (String, Int) -> Unit,
    onToggleFeedback: (Boolean, Boolean) -> Unit,
    onAddCustomDhikr: (String, Int) -> Unit
) {
    val defaultDhikrs = listOf(
        "سبحان الله" to 33,
        "الحمد لله" to 33,
        "الله أكبر" to 33,
        "لا إله إلا الله" to 100,
        "أستغفر الله العظيم" to 100,
        "اللهم صلِّ على نبينا محمد ﷺ" to 100,
        "سبحان الله وبحمده، سبحان الله العظيم" to 100
    )
    val allDhikrs = remember(customDhikrs) {
        defaultDhikrs + customDhikrs.map { it.text to it.defaultTarget }
    }

    var dhikrMenuExpanded by remember { mutableStateOf(false) }
    var showSessionsSheet by remember { mutableStateOf(false) }
    var showAddDhikrDialog by remember { mutableStateOf(false) }
    var newDhikrText by remember { mutableStateOf("") }
    var newDhikrTarget by remember { mutableStateOf("33") }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "المسبحة الإلكترونية",
                subtitle = "نور ورحمة"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Dhikr & Target Card matching reference Tasbih screenshot
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الذكر الحالي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))

                        Box {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { dhikrMenuExpanded = true }
                                    .testTag("tasbih_dhikr_dropdown"),
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    EightPointStarRosette(modifier = Modifier.size(18.dp))
                                    Text(activeDhikr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "اختيار الذكر")
                                }
                            }
                            DropdownMenu(
                                expanded = dhikrMenuExpanded,
                                onDismissRequest = { dhikrMenuExpanded = false }
                            ) {
                                allDhikrs.forEach { (text, defTarget) ->
                                    DropdownMenuItem(
                                        text = { Text("$text ($defTarget)") },
                                        onClick = {
                                            dhikrMenuExpanded = false
                                            onSelectDhikrAndTarget(text, defTarget)
                                        }
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("+ إضافة ذكر مخصص", fontWeight = FontWeight.Bold, color = EmeraldDeep) },
                                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, tint = EmeraldDeep) },
                                    onClick = {
                                        dhikrMenuExpanded = false
                                        showAddDhikrDialog = true
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("الهدف", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(target.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                            }
                            Box(modifier = Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outline))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("العداد الحالي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(currentCount.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                            }
                            Box(modifier = Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outline))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("إجمالي اليوم", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text((dailyTotal + currentCount).toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = GoldChampagne)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        // Target presets: 33, 100, 1000
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(33, 100, 1000).forEach { preset ->
                                val active = target == preset
                                Surface(
                                    modifier = Modifier
                                        .clickable { onSelectDhikrAndTarget(activeDhikr, preset) }
                                        .testTag("tasbih_target_$preset"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) EmeraldDeep else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, if (active) EmeraldDeep else MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        "هدف $preset",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Authentic 3D-shaded Dark Emerald Digital Ring Tasbih matching reference screenshot
                Box(
                    modifier = Modifier
                        .size(width = 230.dp, height = 276.dp)
                        .testTag("tasbih_device_counter"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        val bodyPath = Path().apply {
                            moveTo(w * 0.16f, h * 0.14f)
                            quadraticTo(w * 0.50f, 0f, w * 0.84f, h * 0.14f)
                            quadraticTo(w * 0.96f, h * 0.36f, w * 0.82f, h * 0.78f)
                            quadraticTo(w * 0.72f, h * 0.98f, w * 0.50f, h * 0.98f)
                            quadraticTo(w * 0.28f, h * 0.98f, w * 0.18f, h * 0.78f)
                            quadraticTo(w * 0.04f, h * 0.36f, w * 0.16f, h * 0.14f)
                            close()
                        }
                        drawPath(
                            bodyPath,
                            brush = Brush.verticalGradient(listOf(EmeraldDeep, EmeraldDark, EmeraldNight))
                        )
                        drawPath(bodyPath, color = GoldChampagne.copy(alpha = 0.45f), style = Stroke(2.dp.toPx()))

                        // LCD Screen bezel
                        drawRoundRect(
                            color = Color(0xFFBAC7B8),
                            topLeft = Offset(w * 0.20f, h * 0.14f),
                            size = Size(w * 0.60f, h * 0.24f),
                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color(0xFF223328),
                            topLeft = Offset(w * 0.20f, h * 0.14f),
                            size = Size(w * 0.60f, h * 0.24f),
                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                            style = Stroke(2.dp.toPx())
                        )

                        // Finger ring cutout at bottom
                        drawOval(
                            color = Color(0xFFF7F2E7),
                            topLeft = Offset(w * 0.33f, h * 0.76f),
                            size = Size(w * 0.34f, h * 0.16f)
                        )
                    }

                    // LCD digital text
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 44.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = activeDhikr.take(18),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF1A2920)
                        )
                        Text(
                            text = String.format(Locale.ENGLISH, "%04d", currentCount),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF142118)
                        )
                    }

                    // Tactile Center Count Button
                    Surface(
                        modifier = Modifier
                            .padding(top = 34.dp)
                            .size(84.dp)
                            .clickable { onIncrement() }
                            .testTag("tasbih_main_button"),
                        shape = CircleShape,
                        color = EmeraldDark,
                        border = BorderStroke(3.dp, Color(0xFF0A4030)),
                        shadowElevation = 8.dp
                    ) {}

                    // Small Reset Button on side
                    Surface(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 30.dp, bottom = 10.dp)
                            .size(28.dp)
                            .clickable { onReset() }
                            .testTag("tasbih_device_reset"),
                        shape = CircleShape,
                        color = EmeraldDeep,
                        border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.6f))
                    ) {}
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom action buttons matching screenshot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onIncrement,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("tasbih_pill_button"),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                    ) {
                        Icon(Icons.Default.RadioButtonChecked, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تسبيح", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("tasbih_reset_button"),
                        shape = RoundedCornerShape(25.dp),
                        border = BorderStroke(1.dp, GoldChampagne)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = EmeraldDeep)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إعادة ضبط", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Feedback toggles & Session History link
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.clickable { onToggleFeedback(!hapticEnabled, soundEnabled) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (hapticEnabled) EmeraldDeep.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Vibration, contentDescription = "اهتزاز", tint = EmeraldDeep, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (hapticEnabled) "اهتزاز ✓" else "بلا اهتزاز", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Surface(
                            modifier = Modifier.clickable { onToggleFeedback(hapticEnabled, !soundEnabled) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (soundEnabled) EmeraldDeep.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "صوت", tint = EmeraldDeep, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (soundEnabled) "صوت ✓" else "صامت", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    TextButton(
                        onClick = { showSessionsSheet = true },
                        modifier = Modifier.testTag("tasbih_history_button")
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("سجل الجلسات")
                    }
                }
            }
        }
    }

    if (showSessionsSheet) {
        ModalBottomSheet(onDismissRequest = { showSessionsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text("سجل جلسات التسبيح (${sessions.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                if (sessions.isEmpty()) {
                    Text("لم تُسجل جلسات بعد. عند إتمام الهدف أو التصفير يتم حفظ جلستك تلقائياً.")
                } else {
                    sessions.take(30).forEach { s ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(s.dhikrText, fontWeight = FontWeight.Bold)
                                Text(s.dateIso, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${s.count} / ${s.target}", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                        }
                        HorizontalDivider()
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showAddDhikrDialog) {
        AlertDialog(
            onDismissRequest = { showAddDhikrDialog = false },
            title = { Text("إضافة ذكر مخصص للتسبيح") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newDhikrText,
                        onValueChange = { newDhikrText = it },
                        label = { Text("نص الذكر") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newDhikrTarget,
                        onValueChange = { newDhikrTarget = it.filter(Char::isDigit) },
                        label = { Text("الهدف الافتراضي") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val t = newDhikrTarget.toIntOrNull()?.coerceAtLeast(1) ?: 33
                        onAddCustomDhikr(newDhikrText, t)
                        if (newDhikrText.isNotBlank()) onSelectDhikrAndTarget(newDhikrText.trim(), t)
                        newDhikrText = ""
                        showAddDhikrDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep)
                ) { Text("إضافة", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDhikrDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
