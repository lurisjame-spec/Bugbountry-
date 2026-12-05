package com.example.ai

import android.util.Log
import com.example.security.GeminiAuthMode
import com.example.security.GeminiKeyTier
import com.example.security.GeminiModelOption
import com.example.security.SecureApiKeyStore
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val TAG = "GeminiTutorService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modelUsed: String = ""
)

sealed interface ConnectionTestResult {
    data class Success(val details: String) : ConnectionTestResult
    data class Error(val message: String, val isQuotaError: Boolean = false) : ConnectionTestResult
}

class GeminiTutorService(
    private val keyStore: SecureApiKeyStore
) {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val systemPromptText = """
        You are a senior Cybersecurity & Bug Bounty Instructor teaching in Burmese (Myanmar language), strictly grounded in the Nahamsec Stream Interview Notes #22 featuring Cosmin (inhibitor181).
        Language rules:
        - Write explanations primarily in clear, natural Burmese (မြန်မာဘာသာ).
        - Retain standard English technical terminology inside sentences (e.g., Vertical Recon, Horizontal Recon, Subfinder, gau, hakrawler, httprobe, Burp Suite, Reflector, Param Miner, Authorize, IDOR, Information Disclosure, SSRF, Reflected XSS, API Endpoints, Authorization, Authentication).
        Safety & Ethics rules:
        - Teach defensive security, ethical bug bounty methodology, and testing ONLY within authorized bug bounty scopes or local practice labs.
        - Never provide weaponized exploits against unauthorized real-world targets.
        - When asked about Cosmin's workflow, reference the exact flowchart steps (background, vertical/horizontal recon, JS endpoint suffix hunting, Burp plugins, IDOR/Info Disclosure in APIs, ~9h schedule, burnout prevention).
    """.trimIndent()

    private fun thinkingLevelForModel(modelId: String): ThinkingLevel = when (modelId) {
        GeminiModelOption.GEMINI_3_5_FLASH_LITE.id -> ThinkingLevel.MINIMAL
        else -> ThinkingLevel.LOW
    }

    private fun createFirebaseModel(modelId: String): GenerativeModel {
        val resolvedId = GeminiModelOption.entries.firstOrNull {
            it.id == modelId && it.supportsFirebaseAiLogic
        }?.id ?: GeminiModelOption.GEMINI_4_HYDROGEN.id

        return Firebase.ai.generativeModel(
            modelName = resolvedId,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = thinkingLevelForModel(resolvedId)
                }
            },
            systemInstruction = content { text(systemPromptText) }
        )
    }

    private val fallbackFirebaseModel: GenerativeModel by lazy {
        createFirebaseModel(GeminiModelOption.GEMINI_3_5_FLASH_LITE.id)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    fun sendMessageStream(
        history: List<TutorChatMessage>,
        userMessage: String
    ): Flow<Pair<String, String>> = flow {
        val prefs = keyStore.preferencesFlow.first()
        when (prefs.authMode) {
            GeminiAuthMode.FIREBASE_AI_LOGIC -> {
                val primaryId = GeminiModelOption.entries.firstOrNull {
                    it.id == prefs.selectedModelId && it.supportsFirebaseAiLogic
                }?.id ?: GeminiModelOption.GEMINI_4_HYDROGEN.id
                val primaryModel = createFirebaseModel(primaryId)
                val firebaseHistory = history.map { msg ->
                    content(role = if (msg.isUser) "user" else "model") {
                        text(msg.text)
                    }
                }

                var activeModelId = primaryId
                val finalBuffer = StringBuilder()

                try {
                    withTimeout(PRIMARY_TIMEOUT_MS) {
                        val chat = primaryModel.startChat(history = firebaseHistory)
                        chat.sendMessageStream(userMessage).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                finalBuffer.append(delta)
                                emit(finalBuffer.toString() to activeModelId)
                            }
                        }
                    }
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Primary Firebase AI model timed out; falling back to flash-lite", e)
                    activeModelId = GeminiModelOption.GEMINI_3_5_FLASH_LITE.id
                    finalBuffer.clear()
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        val chat = fallbackFirebaseModel.startChat(history = firebaseHistory)
                        chat.sendMessageStream(userMessage).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                finalBuffer.append(delta)
                                emit(finalBuffer.toString() to "$activeModelId (fallback)")
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (!isTransientAiFailure(e) || primaryId == GeminiModelOption.GEMINI_3_5_FLASH_LITE.id) {
                        throw mapFirebaseException(e)
                    }
                    Log.w(TAG, "Primary Firebase AI hit transient error; falling back to flash-lite", e)
                    activeModelId = GeminiModelOption.GEMINI_3_5_FLASH_LITE.id
                    finalBuffer.clear()
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        val chat = fallbackFirebaseModel.startChat(history = firebaseHistory)
                        chat.sendMessageStream(userMessage).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                finalBuffer.append(delta)
                                emit(finalBuffer.toString() to "$activeModelId (fallback)")
                            }
                        }
                    }
                }

                if (finalBuffer.isBlank()) {
                    throw IllegalStateException("Gemini returned an empty response. Please try again.")
                }
            }

            GeminiAuthMode.USER_API_KEY -> {
                val apiKey = keyStore.readDecryptedApiKey()
                    ?: throw IllegalStateException("No personal Gemini API key saved. Please add your Free or Paid Gemini API key in AI Settings.")
                val modelId = prefs.selectedModelId
                val reply = callDirectGeminiRestApi(
                    apiKey = apiKey,
                    modelId = modelId,
                    tier = prefs.keyTier,
                    history = history,
                    userMessage = userMessage
                )
                emit(reply to "$modelId (${prefs.keyTier.label})")
            }
        }
    }

    suspend fun testConnection(): ConnectionTestResult {
        val prefs = keyStore.preferencesFlow.first()
        return when (prefs.authMode) {
            GeminiAuthMode.FIREBASE_AI_LOGIC -> {
                val modelId = GeminiModelOption.entries.firstOrNull {
                    it.id == prefs.selectedModelId && it.supportsFirebaseAiLogic
                }?.id ?: GeminiModelOption.GEMINI_4_HYDROGEN.id
                try {
                    val response = withTimeout(PRIMARY_TIMEOUT_MS) {
                        createFirebaseModel(modelId).generateContent("Reply with OK in Burmese and English.")
                    }
                    val txt = response.text.orEmpty().trim()
                    if (txt.isNotBlank()) {
                        ConnectionTestResult.Success("Firebase AI Logic ($modelId) ချိတ်ဆက်မှု အောင်မြင်ပါသည်: ${txt.take(80)}")
                    } else {
                        ConnectionTestResult.Error("Firebase AI Logic returned an empty response.")
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val mapped = mapFirebaseException(e)
                    val isQuota = e is QuotaExceededException ||
                        mapped.message.orEmpty().contains("quota", ignoreCase = true) ||
                        mapped.message.orEmpty().contains("429")
                    ConnectionTestResult.Error(mapped.message ?: "Connection test failed.", isQuota)
                }
            }

            GeminiAuthMode.USER_API_KEY -> {
                val apiKey = keyStore.readDecryptedApiKey()
                    ?: return ConnectionTestResult.Error("Personal API key မထည့်သွင်းရသေးပါ။ Settings တွင် Free သို့မဟုတ် Paid Gemini API Key ထည့်သွင်းပါ။")
                testDirectRestApiKey(apiKey = apiKey, modelId = prefs.selectedModelId, tier = prefs.keyTier)
            }
        }
    }

    private suspend fun testDirectRestApiKey(
        apiKey: String,
        modelId: String,
        tier: GeminiKeyTier
    ): ConnectionTestResult = withContext(Dispatchers.IO) {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId"
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .get()
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    // Verify live generateContent quota as well
                    val testReply = runCatching {
                        callDirectGeminiRestApi(
                            apiKey = apiKey,
                            modelId = modelId,
                            tier = tier,
                            history = emptyList(),
                            userMessage = "Say 'Ready' in one word."
                        )
                    }
                    testReply.fold(
                        onSuccess = {
                            ConnectionTestResult.Success(
                                "${tier.label} ($modelId) ချိတ်ဆက်မှု နှင့် Quota စစ်ဆေးမှု အောင်မြင်ပါသည်။"
                            )
                        },
                        onFailure = { err ->
                            val msg = err.message.orEmpty()
                            ConnectionTestResult.Error(msg, msg.contains("429") || msg.contains("Quota", ignoreCase = true))
                        }
                    )
                } else {
                    val parsedMsg = parseRestErrorMessage(response.code, bodyStr, tier)
                    ConnectionTestResult.Error(parsedMsg, response.code == 429)
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network error testing Gemini API key", e)
            ConnectionTestResult.Error("အင်တာနက် ချိတ်ဆက်မှု မအောင်မြင်ပါ: ${e.localizedMessage ?: "Network error"}")
        }
    }

    private suspend fun callDirectGeminiRestApi(
        apiKey: String,
        modelId: String,
        tier: GeminiKeyTier,
        history: List<TutorChatMessage>,
        userMessage: String
    ): String = withContext(Dispatchers.IO) {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent"

        val contentsArray = JSONArray()
        history.takeLast(12).forEach { msg ->
            contentsArray.put(
                JSONObject().apply {
                    put("role", if (msg.isUser) "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                }
            )
        }
        contentsArray.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
            }
        )

        val payload = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemPromptText)))
            })
            put("contents", contentsArray)
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.5)
                put("maxOutputTokens", 2048)
            })
        }

        val requestBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .post(requestBody)
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            val rawBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(parseRestErrorMessage(response.code, rawBody, tier))
            }
            val json = JSONObject(rawBody)
            val candidates = json.optJSONArray("candidates")
                ?: throw IllegalStateException("Gemini API returned no candidates.")
            if (candidates.length() == 0) {
                throw IllegalStateException("Response blocked or empty. Please rephrase your cybersecurity question.")
            }
            val contentObj = candidates.getJSONObject(0).optJSONObject("content")
            val parts = contentObj?.optJSONArray("parts")
            val sb = StringBuilder()
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    sb.append(parts.getJSONObject(i).optString("text", ""))
                }
            }
            val text = sb.toString().trim()
            if (text.isEmpty()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }
            text
        }
    }

    private fun parseRestErrorMessage(code: Int, rawBody: String, tier: GeminiKeyTier): String {
        val apiMsg = runCatching {
            JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
        return when (code) {
            400 -> "Invalid Request / Key Format (HTTP 400): ${apiMsg.ifBlank { "API key သို့မဟုတ် Model ID ကို စစ်ဆေးပါ။" }}"
            401, 403 -> "API Key ခွင့်ပြုချက် မရှိပါ (HTTP $code): API Key မှားယွင်းနေခြင်း သို့မဟုတ် Gemini API enable မလုပ်ရသေးခြင်း ဖြစ်နိုင်ပါသည်။ (${apiMsg.take(120)})"
            404 -> "ရွေးချယ်ထားသော Model ကို ဤ API Key တွင် မတွေ့ပါ (HTTP 404): Model selection တွင် `gemini-2.5-flash` သို့မဟုတ် `gemini-3.5-flash-lite` သို့ ပြောင်းစမ်းကြည့်ပါ။"
            429 -> if (tier == GeminiKeyTier.FREE) {
                "Free Tier Quota / Rate Limit ပြည့်သွားပါပြီ (HTTP 429)။ ခဏစောင့်ပြီး ထပ်စမ်းပါ၊ သို့မဟုတ် `gemini-3.5-flash-lite` / Paid Key / Built-in Firebase AI Logic သို့ ပြောင်းသုံးပါ။"
            } else {
                "Rate Limit / Billing Quota ကျော်လွန်နေပါသည် (HTTP 429): Google AI Studio Billing quota ကို စစ်ဆေးပါ။ ($apiMsg)"
            }
            500, 503 -> "Gemini Server ခေတ္တ ဝန်ပိနေပါသည် (HTTP $code)။ စက္ကန့်အနည်းငယ်အကြာတွင် ထပ်မံကြိုးစားပါ။"
            else -> "Gemini API Error (HTTP $code): ${apiMsg.ifBlank { "Unexpected error" }}"
        }
    }

    private fun mapFirebaseException(e: Exception): Exception {
        val msg = e.message.orEmpty()
        return when {
            e is QuotaExceededException || "429" in msg || "quota" in msg.lowercase() ->
                IllegalStateException("Quota ခေတ္တပြည့်နေပါသည် (429)။ ခဏစောင့်ပြီး ထပ်စမ်းပါ သို့မဟုတ် Personal Gemini API Key ထည့်သွင်းအသုံးပြုပါ။", e)
            "403" in msg || "app check" in msg.lowercase() ->
                IllegalStateException("App Check attestation စစ်ဆေးမှု မအောင်မြင်ပါ (403)။ Network သို့မဟုတ် Personal Gemini API Key mode ကို စစ်ဆေးပါ။", e)
            e is TimeoutCancellationException || e is RequestTimeoutException ->
                IllegalStateException("AI တုံ့ပြန်ချိန် ကျော်လွန်သွားပါသည် (Timeout)။ ထပ်မံကြိုးစားပါ။", e)
            else -> IllegalStateException(e.localizedMessage ?: "Firebase AI error occurred.", e)
        }
    }
}
