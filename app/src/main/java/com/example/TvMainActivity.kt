package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val Night = Color(0xFF071526)
private val Panel = Color(0xFF10243A)
private val Gold = Color(0xFFD8B56D)
private val Ivory = Color(0xFFF6F0E4)
private val Muted = Color(0xFFB8C4D2)

class TvMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(7, 21, 38)
        window.navigationBarColor = android.graphics.Color.rgb(7, 21, 38)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    TvHome(
                        onOpen = { route ->
                            startActivity(
                                Intent(this, MainActivity::class.java)
                                    .putExtra(AlarmReceiver.EXTRA_NAVIGATE_ROUTE, route)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TvHome(onOpen: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Night) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 54.dp, vertical = 34.dp),
            horizontalArrangement = Arrangement.spacedBy(34.dp)
        ) {
            Column(
                modifier = Modifier.weight(1.15f).fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "نور ورحمة",
                        color = Ivory,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NOOR WA RAHMA  •  مساحة للسكينة والذكر",
                        color = Gold,
                        fontSize = 15.sp,
                        letterSpacing = 1.2.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "السلام عليكم ورحمة الله",
                        color = Ivory,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "اجعل وقتك عامراً بالقرآن والذكر والصلاة",
                        color = Muted,
                        fontSize = 21.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { onOpen("prayer_times") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = Night
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("مواقيت الصلاة", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onOpen("quran") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Panel,
                                contentColor = Ivory
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("افتح القرآن الكريم", fontSize = 18.sp)
                        }
                    }
                }

                Text(
                    text = "استخدم أسهم الريموت للتنقل واضغط OK للاختيار",
                    color = Muted,
                    fontSize = 14.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TvTile("القرآن الكريم", "تلاوة وقراءة ومتابعة", "quran", Modifier.weight(1f), onOpen)
                    TvTile("مواقيت الصلاة", "الصلاة القادمة والتنبيهات", "prayer_times", Modifier.weight(1f), onOpen)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TvTile("الأذكار", "أذكار الصباح والمساء", "azkar", Modifier.weight(1f), onOpen)
                    TvTile("السبحة", "تسبيح وعداد يومي", "tasbih", Modifier.weight(1f), onOpen)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TvTile("القبلة", "اتجاه القبلة", "qibla", Modifier.weight(1f), onOpen)
                    TvTile("الإعدادات", "الصوت والموقع والتنبيهات", "settings", Modifier.weight(1f), onOpen)
                }
            }
        }
    }
}

@Composable
private fun TvTile(
    title: String,
    subtitle: String,
    route: String,
    modifier: Modifier = Modifier,
    onOpen: (String) -> Unit
) {
    Card(
        onClick = { onOpen(route) },
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(title, color = Ivory, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, color = Muted, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            Text("اضغط OK  ←", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
