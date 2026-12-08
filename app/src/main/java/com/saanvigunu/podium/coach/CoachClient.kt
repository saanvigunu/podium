package com.saanvigunu.podium.coach

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Minimal OpenAI-compatible chat-completions client (no extra dependencies). */
object CoachClient {

    suspend fun requestFeedback(
        config: CoachConfig,
        metricsSummary: String,
        transcript: String
    ): String =
        withContext(Dispatchers.IO) {
            val prompt = buildString {
                append(
                    "You are an encouraging but honest public-speaking coach. " +
                        "A student just finished a practice pitch in a VR app called Podium. " +
                        "Measured session metrics:\n"
                )
                append(metricsSummary).append('\n')
                if (transcript.isNotBlank()) {
                    append("Transcript of their speech:\n\"\"\"\n")
                    append(transcript.take(4000))
                    append("\n\"\"\"\n")
                }
                append(
                    "Give 4-6 bullet points of specific, actionable feedback on delivery"
                )
                if (transcript.isNotBlank()) append(" and on content/structure")
                append(". Under 150 words. Concrete, no filler.")
            }

            val body =
                JSONObject()
                    .put("model", config.model.ifBlank { CoachSettings.DEFAULT_MODEL })
                    .put(
                        "messages",
                        JSONArray().put(JSONObject().put("role", "user").put("content", prompt))
                    )
                    .put("max_tokens", 400)

            val base = config.baseUrl.trim().trimEnd('/')
            val conn =
                (URL("$base/chat/completions").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 30000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer ${config.apiKey.trim()}")
                }
            try {
                OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = BufferedReader(InputStreamReader(stream)).use { it.readText() }
                if (code !in 200..299) {
                    throw RuntimeException("Coach API error $code: ${text.take(200)}")
                }
                JSONObject(text)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
            } finally {
                conn.disconnect()
            }
        }
}
