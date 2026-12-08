package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NoorLogoEmblem(
    modifier: Modifier = Modifier,
    goldColor: Color = GoldChampagne
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.045f

        // Outer pointed mihrab arch
        val archPath = Path().apply {
            moveTo(w * 0.16f, h * 0.78f)
            lineTo(w * 0.16f, h * 0.42f)
            quadraticTo(w * 0.18f, h * 0.22f, w * 0.50f, h * 0.08f)
            quadraticTo(w * 0.82f, h * 0.22f, w * 0.84f, h * 0.42f)
            lineTo(w * 0.84f, h * 0.78f)
        }
        drawPath(archPath, color = goldColor, style = Stroke(width = stroke))

        // Crescent moon inside arch top
        val cCenter = Offset(w * 0.50f, h * 0.28f)
        val cRadius = w * 0.09f
        drawCircle(color = goldColor, radius = cRadius, center = cCenter)
        drawCircle(
            color = EmeraldDark,
            radius = cRadius * 0.82f,
            center = Offset(cCenter.x - cRadius * 0.28f, cCenter.y - cRadius * 0.15f)
        )

        // Inner mosque dome
        val domePath = Path().apply {
            moveTo(w * 0.28f, h * 0.73f)
            lineTo(w * 0.28f, h * 0.58f)
            quadraticTo(w * 0.32f, h * 0.43f, w * 0.50f, h * 0.38f)
            quadraticTo(w * 0.68f, h * 0.43f, w * 0.72f, h * 0.58f)
            lineTo(w * 0.72f, h * 0.73f)
            close()
        }
        drawPath(
            domePath,
            brush = Brush.verticalGradient(listOf(GoldBright, goldColor))
        )

        // Open book / petals at bottom
        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.90f)
            quadraticTo(w * 0.30f, h * 0.88f, w * 0.12f, h * 0.74f)
            quadraticTo(w * 0.30f, h * 0.74f, w * 0.50f, h * 0.83f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.90f)
            quadraticTo(w * 0.70f, h * 0.88f, w * 0.88f, h * 0.74f)
            quadraticTo(w * 0.70f, h * 0.74f, w * 0.50f, h * 0.83f)
            close()
        }
        drawPath(leftPage, color = goldColor)
        drawPath(rightPage, color = goldColor)
    }
}

@Composable
fun EightPointStarRosette(
    modifier: Modifier = Modifier,
    color: Color = GoldChampagne
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.36f
        val rectSize = androidx.compose.ui.geometry.Size(r * 1.4f, r * 1.4f)
        val topLeft = Offset(cx - rectSize.width / 2f, cy - rectSize.height / 2f)
        drawRect(color = color, topLeft = topLeft, size = rectSize, style = Stroke(width = 1.6.dp.toPx()))
        rotate(45f, pivot = Offset(cx, cy)) {
            drawRect(color = color, topLeft = topLeft, size = rectSize, style = Stroke(width = 1.6.dp.toPx()))
        }
        drawCircle(color = color, radius = r * 0.28f, center = Offset(cx, cy))
    }
}

@Composable
fun OctagonNumberBadge(
    numberText: String,
    modifier: Modifier = Modifier,
    fillColor: Color = EmeraldDeep,
    borderColor: Color = GoldChampagne
) {
    Box(modifier = modifier.size(38.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.45f
            val path = Path()
            for (i in 0 until 8) {
                val angle = (i * 45.0 + 22.5) * PI / 180.0
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = fillColor)
            drawPath(path, color = borderColor, style = Stroke(width = 1.5.dp.toPx()))
        }
        Text(
            text = numberText,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SubtleIslamicPatternBg(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
    Canvas(modifier = modifier) {
        val step = 64.dp.toPx()
        var y = 0f
        while (y < size.height + step) {
            var x = 0f
            while (x < size.width + step) {
                drawCircle(
                    color = lineColor,
                    radius = step * 0.36f,
                    center = Offset(x, y),
                    style = Stroke(width = 1.dp.toPx())
                )
                x += step
            }
            y += step
        }
    }
}

@Composable
fun NoorCurvedHeader(
    title: String,
    subtitle: String = "طريقك إلى الطمأنينة",
    onBack: (() -> Unit)? = null,
    trailingAction: @Composable (() -> Unit)? = null,
    extraContent: @Composable (ColumnScope.() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(listOf(EmeraldDark, EmeraldDeep))
            )
    ) {
        // Decorative corner geometric arcs
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = GoldChampagne.copy(alpha = 0.08f),
                radius = 90.dp.toPx(),
                center = Offset(0f, 0f),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = GoldChampagne.copy(alpha = 0.08f),
                radius = 90.dp.toPx(),
                center = Offset(size.width, 0f),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("header_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NoorLogoEmblem(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "نور ورحمة",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                if (trailingAction != null) {
                    trailingAction()
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                EightPointStarRosette(modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                EightPointStarRosette(modifier = Modifier.size(16.dp))
            }

            if (extraContent != null) {
                Spacer(modifier = Modifier.height(10.dp))
                extraContent()
            }
        }
    }
}

enum class MainNavTab(val route: String, val label: String, val testTag: String) {
    HOME("home", "الرئيسية", "nav_home"),
    QURAN("quran_index", "القرآن", "nav_quran"),
    AZKAR("azkar", "الأذكار", "nav_azkar"),
    TASBIH("tasbih", "التسبيح", "nav_tasbih"),
    MORE("more", "المزيد", "nav_more")
}

@Composable
fun NoorBottomBar(
    currentRoute: String,
    onSelectTab: (MainNavTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainNavTab.entries.forEach { tab ->
                    val selected = when (tab) {
                        MainNavTab.QURAN -> currentRoute.startsWith("quran") || currentRoute.startsWith("mushaf")
                        MainNavTab.MORE -> currentRoute in setOf(
                            "more", "prayer_times", "qibla", "duas", "memorial",
                            "occasions", "search", "assistant", "audio_player",
                            "muadhins", "settings", "about", "salawat"
                        )
                        else -> currentRoute == tab.route
                    }
                    val icon = when (tab) {
                        MainNavTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                        MainNavTab.QURAN -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
                        MainNavTab.AZKAR -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                        MainNavTab.TASBIH -> if (selected) Icons.Filled.RadioButtonChecked else Icons.Outlined.RadioButtonChecked
                        MainNavTab.MORE -> if (selected) Icons.Filled.MoreHoriz else Icons.Outlined.MoreHoriz
                    }
                    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 4.dp)
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(23.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(2.5.dp)
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}
