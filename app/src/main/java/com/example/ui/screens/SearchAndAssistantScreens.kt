package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.AssistantChatItem
import com.example.ui.GlobalSearchResults
import com.example.ui.components.NoorCurvedHeader
import com.example.ui.components.SubtleIslamicPatternBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldLight

@Composable
fun GlobalSearchScreen(
    results: GlobalSearchResults,
    onQueryChange: (String) -> Unit,
    onOpenPage: (Int) -> Unit,
    onOpenAzkarCategory: (String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "البحث الإسلامي الشامل",
                subtitle = "ابحث في القرآن والأذكار والأدعية دون إنترنت",
                onBack = onBack,
                extraContent = {
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            onQueryChange(it)
                        },
                        placeholder = { Text("اكتب كلمة للبحث...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = EmeraldDeep) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = {
                                    query = ""
                                    onQueryChange("")
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "مسح")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("global_search_input")
                    )
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (query.isBlank()) {
                    item {
                        Text(
                            "أدخل كلمة أو جزءاً من آية أو ذكر للبحث السريع في جميع السور الـ ١١٤ والآيات والأذكار والأدعية.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (results.surahs.isNotEmpty()) {
                    item { Text("السور (${results.surahs.size})", fontWeight = FontWeight.Bold, color = EmeraldDeep) }
                    items(results.surahs) { s ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenPage(s.startPage) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${s.number}. ${s.name}", fontWeight = FontWeight.Bold)
                                Text("صفحة ${s.startPage}", color = EmeraldDeep)
                            }
                        }
                    }
                }
                if (results.ayahs.isNotEmpty()) {
                    item { Text("الآيات الكريمة (${results.ayahs.size})", fontWeight = FontWeight.Bold, color = EmeraldDeep) }
                    items(results.ayahs) { hit ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenPage(hit.page) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("${hit.surahName} • آية ${hit.ayahNumber} • صفحة ${hit.page}", style = MaterialTheme.typography.labelLarge, color = EmeraldDeep)
                                Spacer(Modifier.height(4.dp))
                                Text(hit.text)
                            }
                        }
                    }
                }
                if (results.azkar.isNotEmpty()) {
                    item { Text("الأذكار (${results.azkar.size})", fontWeight = FontWeight.Bold, color = EmeraldDeep) }
                    items(results.azkar) { z ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenAzkarCategory(z.categoryId) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(z.text, maxLines = 3)
                                Spacer(Modifier.height(4.dp))
                                Text("المصدر: ${z.source}", style = MaterialTheme.typography.labelSmall, color = EmeraldDeep)
                            }
                        }
                    }
                }
                if (results.duas.isNotEmpty()) {
                    item { Text("الأدعية (${results.duas.size})", fontWeight = FontWeight.Bold, color = EmeraldDeep) }
                    items(results.duas) { d ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(d.title, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                                Text(d.text)
                                Text(d.source, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IslamicAssistantScreen(
    messages: List<AssistantChatItem>,
    isLoading: Boolean,
    statusHint: String? = null,
    onSendMessage: (String) -> Unit,
    onRetryMessage: (String) -> Unit = onSendMessage,
    onOpenOfflineSearch: () -> Unit = {},
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val quickSuggestions = listOf(
        "ما معنى التوكل على الله؟",
        "اذكر لي أذكاراً مأثورة لتفريج الهم",
        "ما فضل قراءة سورة الكهف يوم الجمعة؟",
        "كيف تُصلّى صلاة الاستخارة؟"
    )

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        SubtleIslamicPatternBg(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            NoorCurvedHeader(
                title = "المساعد الإسلامي",
                subtitle = "خدمة استرشادية اختيارية — لا يُعدّ بديلاً عن أهل العلم",
                onBack = onBack
            )

            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = GoldLight,
                border = BorderStroke(1.dp, GoldChampagne)
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "هذا القسم للإرشاد العام وشرح المصطلحات فقط؛ ولا يُصدر فتاوى، وتُحال المسائل الخاصة لأهل العلم المختصين.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF2B261C)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.Start else Arrangement.End
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(0.86f),
                            shape = RoundedCornerShape(18.dp),
                            color = if (msg.isUser) EmeraldDeep else MaterialTheme.colorScheme.surface,
                            border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (msg.isError && !msg.isUser) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!msg.retryPrompt.isNullOrBlank()) {
                                            TextButton(
                                                onClick = { onRetryMessage(msg.retryPrompt) },
                                                enabled = !isLoading,
                                                modifier = Modifier.testTag("assistant_retry_button")
                                            ) {
                                                Icon(
                                                    Icons.Default.Refresh,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = EmeraldDeep
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("إعادة المحاولة", color = EmeraldDeep)
                                            }
                                        }
                                        TextButton(
                                            onClick = onOpenOfflineSearch,
                                            modifier = Modifier.testTag("assistant_offline_search_button")
                                        ) {
                                            Icon(
                                                Icons.Default.Search,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = EmeraldDeep
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("البحث دون إنترنت", color = EmeraldDeep)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = EmeraldDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = statusHint ?: "جارٍ إعداد الإجابة...",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickSuggestions.forEach { q ->
                    Surface(
                        modifier = Modifier.clickable { onSendMessage(q) },
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldSoft
                    ) {
                        Text(q, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = EmeraldDeep)
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("اكتب سؤالك هنا...") },
                        modifier = Modifier.weight(1f).testTag("assistant_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (input.isNotBlank()) {
                                onSendMessage(input)
                                input = ""
                            }
                        },
                        modifier = Modifier.testTag("assistant_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = EmeraldDeep)
                    }
                }
            }
        }
    }
}
