package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.DuasData
import com.example.ui.components.EightPointStarRosette
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldChampagne

@Composable
fun MemorialScreen(
    deceasedReminderEnabled: Boolean,
    onToggleDeceasedReminder: (Boolean) -> Unit,
    onOpenQuranForDedication: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val deceasedDuas = remember {
        listOf(DuasData.DECEASED_OPENING_DUA) +
            DuasData.items.filter { it.categoryId == "deceased" }.map { "${it.text}\n(${it.source})" }
    }
    var currentIndex by remember { mutableIntStateOf(0) }
    val activeDua = deceasedDuas[currentIndex]

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Serene emerald arch trim with hanging lanterns matching reference screenshot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val arch = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.72f)
                        quadraticTo(w * 0.65f, h * 0.55f, w * 0.50f, h * 0.18f)
                        quadraticTo(w * 0.35f, h * 0.55f, 0f, h * 0.72f)
                        close()
                    }
                    drawPath(arch, EmeraldDark)
                    drawPath(arch, GoldChampagne, style = Stroke(width = 2.dp.toPx()))

                    // Hanging golden lanterns
                    listOf(w * 0.11f, w * 0.89f).forEach { lx ->
                        drawLine(GoldChampagne, Offset(lx, h * 0.60f), Offset(lx, h * 0.94f), 1.5.dp.toPx())
                        drawCircle(GoldChampagne, 5.dp.toPx(), Offset(lx, h * 0.95f))
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("memorial_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                    EightPointStarRosette(modifier = Modifier.size(34.dp), color = GoldChampagne)
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            Text(
                text = "دعاء ورحمة",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(GoldChampagne.copy(alpha = 0.6f)))
                EightPointStarRosette(modifier = Modifier.padding(horizontal = 8.dp).size(18.dp))
                Box(modifier = Modifier.weight(1f).height(1.dp).background(GoldChampagne.copy(alpha = 0.6f)))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "هذا العمل لوجه الله ولروح المرحومة",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = DuasData.DECEASED_FULL_NAME,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Ornate framed Dua card matching reference image
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .clickable { currentIndex = (currentIndex + 1) % deceasedDuas.size }
                    .testTag("memorial_dua_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, GoldChampagne.copy(alpha = 0.65f)),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EightPointStarRosette(modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.VolunteerActivism,
                            contentDescription = "دعاء",
                            tint = EmeraldDeep,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        EightPointStarRosette(modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = activeDua,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 32.sp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "اضغط على البطاقة للانتقال إلى الدعاء التالي (${currentIndex + 1}/${deceasedDuas.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3 action pills matching exact reference screenshot
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Share Dua pill
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clickable {
                            val shareText = "صدقة جارية عن روح ${DuasData.DECEASED_FULL_NAME}:\n\n$activeDua\n\n— تطبيق نور ورحمة"
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    },
                                    "مشاركة الدعاء"
                                )
                            )
                        }
                        .testTag("memorial_share_button"),
                    shape = RoundedCornerShape(28.dp),
                    color = EmeraldDeep
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "مشاركة الدعاء", tint = Color.White)
                        Text("مشاركة الدعاء", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = Color.White)
                    }
                }

                // Reminder Toggle pill
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GoldChampagne.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = "تذكير", tint = EmeraldDeep)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("تذكير بالدعاء", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("تذكير يومي في الوقت المحدد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = deceasedReminderEnabled,
                            onCheckedChange = onToggleDeceasedReminder,
                            modifier = Modifier.testTag("memorial_reminder_switch"),
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep)
                        )
                    }
                }

                // Open Quran for Reading pill
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clickable { onOpenQuranForDedication() }
                        .testTag("memorial_quran_button"),
                    shape = RoundedCornerShape(28.dp),
                    color = EmeraldDeep
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = "قراءة القرآن", tint = GoldChampagne)
                        Text("قراءة القرآن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}
