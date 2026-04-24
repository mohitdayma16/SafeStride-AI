package com.example.safestride_ai.ui.ai

import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.safestride_ai.BuildConfig
import com.example.safestride_ai.databinding.ActivityAiAssistantBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject

class AiAssistantActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiAssistantBinding

    private val httpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiAssistantBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackToDashboard.setOnClickListener {
            // Close the activity and return to Dashboard
            finish()
        }

        binding.sendButton.setOnClickListener {
            sendCurrentMessage()
        }

        binding.messageEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendCurrentMessage()
                true
            } else {
                false
            }
        }

        binding.messageEditText.doAfterTextChanged {
            binding.sendButton.isEnabled = !it.isNullOrBlank()
        }

        binding.sendButton.isEnabled = false
    }

    private fun sendCurrentMessage() {
        val message = binding.messageEditText.text.toString().trim()
        if (message.isEmpty()) return

        appendToChat("You: $message\n\n")
        binding.messageEditText.setText("")
        binding.sendButton.isEnabled = false

        lifecycleScope.launch {
            val reply = generateAiReply(message)
            appendToChat("SafeWalk: $reply\n\n")
            binding.sendButton.isEnabled = true
        }
    }

    private fun appendToChat(text: String) {
        binding.chatTextView.append(text)
        binding.chatScrollView.post {
            binding.chatScrollView.fullScroll(android.widget.ScrollView.FOCUS_DOWN)
        }
    }

    private suspend fun generateAiReply(userMessage: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return@withContext "Gemini API key is not configured."
        }

        // Build request JSON payload
        val promptText = "You are SafeWalk, a helpful Android safety assistant. " +
                "Give concise, practical walking-safety advice. User question: $userMessage"

        val partsArray = JSONArray().apply {
            put(JSONObject().apply { put("text", promptText) })
        }

        val contentsArray = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", partsArray)
                }
            )
        }

        val root = JSONObject().apply {
            put("contents", contentsArray)
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = root.toString().toRequestBody(mediaType)

        val modelName = "gemini-2.5-flash"
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string()
                    Log.e("AiAssistant", "HTTP ${response.code}: ${response.message}. Body: $errorBody")
                    return@withContext "Sorry, I couldn't reach the AI service (HTTP ${response.code})."
                }

                val responseBody = response.body?.string()
                if (responseBody.isNullOrEmpty()) {
                    return@withContext "I received an empty response from the AI service."
                }

                try {
                    val json = JSONObject(responseBody)
                    val candidates = json.optJSONArray("candidates")
                    if (candidates == null || candidates.length() == 0) {
                        return@withContext "I couldn't find a reply in the AI response."
                    }

                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts == null || parts.length() == 0) {
                        return@withContext "The AI response didn't contain any text."
                    }

                    val firstPart = parts.getJSONObject(0)
                    val text = firstPart.optString("text")
                    if (text.isNullOrBlank()) {
                        return@withContext "The AI responded with empty text."
                    } else {
                        return@withContext text.trim()
                    }
                } catch (e: Exception) {
                    Log.e("AiAssistant", "Failed to parse Gemini response", e)
                    return@withContext "I had trouble understanding the AI response."
                }
            }
        } catch (e: Exception) {
            Log.e("AiAssistant", "Error calling Gemini API", e)
            return@withContext "There was a network or server error while contacting the AI."
        }
    }
}

