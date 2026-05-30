package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiManager {
    private const val TAG = "GeminiManager"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is not set in Secrets."
        }

        try {
            // Build body using standard json
            val partsArray = JSONArray().put(JSONObject().put("text", prompt))
            val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
            
            val jsonBody = JSONObject().put("contents", contentsArray)
            
            if (!systemInstruction.isNullOrEmpty()) {
                val sysPart = JSONArray().put(JSONObject().put("text", systemInstruction))
                jsonBody.put("systemInstruction", JSONObject().put("parts", sysPart))
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val code = response.code
                    val errorMsg = response.body?.string() ?: ""
                    Log.e(TAG, "API failed $code: $errorMsg")
                    return@withContext "API Error (Code $code): ${parseErrorMessage(errorMsg)}"
                }

                val responseBody = response.body?.string() ?: return@withContext "Error: Received empty response"
                val jsonResponse = JSONObject(responseBody)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val contentObj = candidates.getJSONObject(0).optJSONObject("content")
                    if (contentObj != null) {
                        val parts = contentObj.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "No text generated.")
                        }
                    }
                }
                return@withContext "Error: Unrecognized API response structure."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating content", e)
            return@withContext "Fail: ${e.localizedMessage ?: "Unknown error"}"
        }
    }

    private fun parseErrorMessage(rawError: String): String {
        return try {
            val json = JSONObject(rawError)
            val errorObj = json.optJSONObject("error")
            errorObj?.optString("message", "Request failed.") ?: "Request failed."
        } catch (e: Exception) {
            "An error occurred."
        }
    }
}
