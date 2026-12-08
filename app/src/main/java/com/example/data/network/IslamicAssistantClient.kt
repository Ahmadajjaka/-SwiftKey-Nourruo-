package com.example.data.network

import androidx.annotation.Keep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit

@Keep
@Serializable
data class ChatMessagePayload(
    val role: String,
    val content: String
)

@Keep
@Serializable
data class WorkerChatRequest(
    val model: String = "deepseek/deepseek-v4.1-flash:free",
    val messages: List<ChatMessagePayload>,
    val temperature: Double = 0.3,
    @SerialName("max_tokens")
    val maxTokens: Int = 2048
)

class AssistantHttpException(val code: Int, override val message: String) : Exception(message)

class IslamicAssistantClient {

    private val endpointUrl = "https://bajaj.ghifaramamo.workers.dev/chat"

    private val ipv4FirstDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> =
            Dns.SYSTEM.lookup(hostname).sortedBy { if (it is Inet4Address) 0 else 1 }
    }

    private val client = OkHttpClient.Builder()
        .dns(ipv4FirstDns)
        .retryOnConnectionFailure(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun ask(
        history: List<ChatMessagePayload>,
        onStatusUpdate: ((String?) -> Unit)? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val fullMessages = listOf(
            ChatMessagePayload(role = "system", content = ISLAMIC_GUARDRAIL_PROMPT)
        ) + history.takeLast(10)

        val payload = json.encodeToString(
            WorkerChatRequest(
                model = MODEL_ID,
                messages = fullMessages,
                temperature = 0.3,
                maxTokens = 2048
            )
        )

        var lastError: Throwable? = null
        var nextRetryAfterMs: Long? = null
        val delaysMs = longArrayOf(0L, 1500L, 3000L, 5000L, 7000L)

        try {
            for (attempt in delaysMs.indices) {
                if (attempt > 0) {
                    val waitMs = nextRetryAfterMs ?: delaysMs[attempt]
                    nextRetryAfterMs = null
                    onStatusUpdate?.invoke(
                        "الخادم مزدحم، جاري إعادة المحاولة (${attempt + 1}/${delaysMs.size})..."
                    )
                    delay(waitMs)
                }

                try {
                    val request = Request.Builder()
                        .url(endpointUrl)
                        .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                        .header("Accept", "application/json")
                        .header("Content-Type", "application/json")
                        .header("User-Agent", "NoorWaRahmaAndroid/1.0")
                        .build()

                    client.newCall(request).execute().use { response ->
                        val rawBody = response.body?.string().orEmpty()
                        if (response.isSuccessful) {
                            val parsed = extractAnswer(rawBody)
                            if (parsed.isNotBlank()) {
                                return@withContext Result.success(parsed)
                            }
                            lastError = AssistantHttpException(
                                502,
                                "لم يكتمل الرد من الخادم، يرجى المحاولة مجدداً."
                            )
                        } else {
                            val shouldRetry = response.code == 429 || response.code >= 500
                            if (response.code == 429) {
                                val retrySec = response.header("Retry-After")?.trim()?.toLongOrNull()
                                if (retrySec != null && retrySec > 0L) {
                                    nextRetryAfterMs = (retrySec * 1000L).coerceIn(1000L, 10_000L)
                                }
                            }
                            val err = AssistantHttpException(
                                response.code,
                                if (response.code == 429) {
                                    "الخادم مشغول حالياً بسبب كثرة الطلبات، جرب مرة أخرى بعد قليل."
                                } else {
                                    "تعذر الاتصال بالمساعد (${response.code})"
                                }
                            )
                            lastError = err
                            if (!shouldRetry) {
                                return@withContext Result.failure(err)
                            }
                        }
                    }
                } catch (e: AssistantHttpException) {
                    lastError = e
                    if (e.code != 429 && e.code < 500) {
                        return@withContext Result.failure(e)
                    }
                } catch (e: IOException) {
                    lastError = e
                } catch (e: Exception) {
                    return@withContext Result.failure(e)
                }
            }

            Result.failure(lastError ?: IOException("تعذر الاتصال بخادم المساعد"))
        } finally {
            onStatusUpdate?.invoke(null)
        }
    }

    internal fun encodeRequestForTest(history: List<ChatMessagePayload>): String =
        json.encodeToString(
            WorkerChatRequest(
                model = MODEL_ID,
                messages = history,
                temperature = 0.3,
                maxTokens = 2048
            )
        )

    internal fun extractAnswerForTest(raw: String): String = extractAnswer(raw)

    private fun extractAnswer(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) {
            throw AssistantHttpException(502, "رد فارغ من الخادم، يرجى المحاولة مجدداً.")
        }
        if (!trimmed.startsWith("{")) return trimmed

        return runCatching {
            val obj = json.parseToJsonElement(trimmed).jsonObject
            val errEl = obj["error"]
            if (errEl != null && errEl !is JsonNull) {
                val errMsg = runCatching {
                    errEl.jsonObject["message"]?.jsonPrimitive?.contentOrNull
                        ?: errEl.toString()
                }.getOrElse { errEl.toString() }
                if (errMsg.isNotBlank() && errMsg != "null") {
                    throw AssistantHttpException(429, "الخادم مشغول حالياً ($errMsg)، يرجى المحاولة بعد قليل.")
                }
            }

            val choiceMessage = obj["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                ?.get("message")?.jsonObject

            val content = choiceMessage?.get("content")?.jsonPrimitive?.contentOrNull
                ?: obj["response"]?.jsonPrimitive?.contentOrNull
                ?: obj["reply"]?.jsonPrimitive?.contentOrNull
                ?: obj["answer"]?.jsonPrimitive?.contentOrNull
                ?: obj["content"]?.jsonPrimitive?.contentOrNull

            val cleaned = content?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
            cleaned ?: throw AssistantHttpException(502, "لم يصل نص الإجابة كاملاً من الخادم، يرجى المحاولة مجدداً.")
        }.getOrElse { ex ->
            if (ex is AssistantHttpException) throw ex
            throw AssistantHttpException(502, "تعذر قراءة رد الخادم، يرجى المحاولة مجدداً.")
        }
    }

    companion object {
        const val MODEL_ID = "deepseek/deepseek-v4.1-flash:free"

        private const val ISLAMIC_GUARDRAIL_PROMPT =
            "أنت المساعد الإسلامي في تطبيق «نور ورحمة». أجب مباشرة باللغة العربية الفصحى بإيجاز ووضوح ودقة: اشرح المصطلحات، واذكر الأذكار والأدعية الثابتة فقط دون إصدار فتاوى قطعية أو اختراع أحاديث، ووضّح الخلاف المعتبر، وأحل المسائل الفقهية المعقدة لأهل العلم."
    }
}
