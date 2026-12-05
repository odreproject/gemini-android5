package com.odregemini.app.network

import com.odregemini.app.model.ChatMessage
import com.odregemini.app.model.MessageRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

/**
 * Gemini REST + SSE Streaming client configured with TLS 1.2 specs for Android 5.0+ (API 21).
 */
class GeminiApiClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS))
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var activeCall: Call? = null

    fun cancelActiveStream() {
        activeCall?.cancel()
        activeCall = null
    }

    suspend fun streamChat(
        apiKey: String,
        modelId: String,
        history: List<ChatMessage>,
        systemInstruction: String,
        temperature: Float,
        onDelta: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("API Key Gemini belum diisi. Ketuk ikon profil di kanan atas untuk memasukkan API Key.")
            )
        }

        val payload = buildGenerateContentRequest(history, systemInstruction, temperature)
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:streamGenerateContent?alt=sse&key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .header("Accept", "text/event-stream")
            .build()

        val call = client.newCall(request)
        activeCall = call

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string().orEmpty()
                    val msg = extractApiError(errBody, response.code)
                    return@withContext Result.failure(RuntimeException(msg))
                }

                val bodyStream = response.body?.byteStream()
                    ?: return@withContext Result.failure(RuntimeException("Respons kosong dari server Gemini."))

                val fullBuilder = StringBuilder()
                BufferedReader(InputStreamReader(bodyStream, Charsets.UTF_8)).use { reader ->
                    while (isActive) {
                        val line = reader.readLine() ?: break
                        if (!line.startsWith("data:")) continue
                        val jsonStr = line.removePrefix("data:").trim()
                        if (jsonStr.isEmpty() || jsonStr == "[DONE]") continue

                        val chunkText = parseSseChunkText(jsonStr)
                        if (chunkText.isNotEmpty()) {
                            fullBuilder.append(chunkText)
                            onDelta(fullBuilder.toString())
                        }
                    }
                }
                Result.success(fullBuilder.toString())
            }
        } catch (e: Exception) {
            if (call.isCanceled()) {
                Result.failure(InterruptedException("Streaming dihentikan"))
            } else {
                Result.failure(e)
            }
        } finally {
            if (activeCall === call) {
                activeCall = null
            }
        }
    }

    suspend fun verifyApiKey(apiKey: String, modelId: String): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("API Key tidak boleh kosong"))
        }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId?key=$apiKey"
        val req = Request.Builder().url(url).get().build()
        try {
            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(RuntimeException(extractApiError(raw, resp.code)))
                }
                Result.success("API Key valid dan siap digunakan")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        fun buildGenerateContentRequest(
            history: List<ChatMessage>,
            systemInstruction: String,
            temperature: Float
        ): JSONObject {
            val contentsArray = JSONArray()
            for (msg in history) {
                if (msg.isError || (msg.text.isBlank() && msg.imageBase64 == null)) continue
                val parts = JSONArray()
                if (!msg.imageBase64.isNullOrBlank()) {
                    parts.put(
                        JSONObject().put(
                            "inlineData",
                            JSONObject()
                                .put("mimeType", "image/jpeg")
                                .put("data", msg.imageBase64)
                        )
                    )
                }
                if (msg.text.isNotBlank()) {
                    parts.put(JSONObject().put("text", msg.text))
                }
                contentsArray.put(
                    JSONObject()
                        .put("role", if (msg.role == MessageRole.USER) "user" else "model")
                        .put("parts", parts)
                )
            }

            val root = JSONObject().put("contents", contentsArray)
            if (systemInstruction.isNotBlank()) {
                root.put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemInstruction))
                    )
                )
            }
            root.put(
                "generationConfig",
                JSONObject().put("temperature", temperature.toDouble())
            )
            return root
        }

        fun parseSseChunkText(jsonStr: String): String {
            return try {
                val obj = JSONObject(jsonStr)
                val candidates = obj.optJSONArray("candidates") ?: return ""
                if (candidates.length() == 0) return ""
                val content = candidates.getJSONObject(0).optJSONObject("content") ?: return ""
                val parts = content.optJSONArray("parts") ?: return ""
                val sb = StringBuilder()
                for (i in 0 until parts.length()) {
                    val t = parts.getJSONObject(i).optString("text", "")
                    sb.append(t)
                }
                sb.toString()
            } catch (_: Exception) {
                ""
            }
        }

        private fun extractApiError(body: String, code: Int): String {
            return try {
                val err = JSONObject(body).optJSONObject("error")
                val msg = err?.optString("message").orEmpty()
                if (msg.isNotBlank()) "HTTP $code: $msg" else "HTTP $code dari Gemini API"
            } catch (_: Exception) {
                "HTTP $code dari Gemini API"
            }
        }
    }
}
