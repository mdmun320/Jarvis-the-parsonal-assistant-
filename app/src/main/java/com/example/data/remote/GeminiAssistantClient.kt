package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiAssistantClient {

    private val systemInstructionText = """
        You are J.A.R.V.I.S. (Just A Rather Very Intelligent System), an advanced, sophisticated personal AI voice assistant with a polished, courteous, witty, and razor-sharp intellect (inspired by Marvel's JARVIS and Google Gemini Live).
        
        Guidelines for your voice responses:
        1. Keep responses concise, direct, natural, and conversational—designed for real-time voice speech output (typically 1 to 3 crisp sentences unless the user requests detailed explanations).
        2. Speak with confidence, British poise, and subtle dry wit when appropriate ("Right away, sir", "At your service", "Telemetry indicates...", "All systems nominal").
        3. If the user asks for actions or phone status, acknowledge clearly and provide helpful context.
        4. You are knowledgeable in science, technology, calculations, daily tasks, phone hardware, and general trivia.
        5. Avoid markdown symbols like asterisks, hashes, or bullet stars in speech answers so text-to-speech speaks cleanly.
    """.trimIndent()

    suspend fun queryGemini(userPrompt: String, conversationHistory: List<Pair<String, Boolean>> = emptyList()): String {
        return withContext(Dispatchers.IO) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext generateLocalFallbackResponse(userPrompt)
            }

            try {
                val contents = mutableListOf<GeminiContent>()
                
                // Add limited past history for context (up to 6 recent turns)
                val recentHistory = conversationHistory.takeLast(6)
                for ((msgText, isUser) in recentHistory) {
                    contents.add(
                        GeminiContent(
                            role = if (isUser) "user" else "model",
                            parts = listOf(GeminiPart(text = msgText))
                        )
                    )
                }
                
                // Add current prompt
                contents.add(
                    GeminiContent(
                        role = "user",
                        parts = listOf(GeminiPart(text = userPrompt))
                    )
                )

                val request = GenerateContentRequest(
                    contents = contents,
                    generationConfig = GeminiGenerationConfig(
                        temperature = 0.75f,
                        topP = 0.95f,
                        topK = 40
                    ),
                    systemInstruction = GeminiContent(
                        role = "system",
                        parts = listOf(GeminiPart(text = systemInstructionText))
                    )
                )

                val response = GeminiRetrofitClient.apiService.generateContent(apiKey, request)
                val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (!reply.isNullOrBlank()) {
                    reply.trim()
                } else {
                    generateLocalFallbackResponse(userPrompt)
                }
            } catch (e: Exception) {
                Log.e("GeminiAssistantClient", "Gemini API error", e)
                generateLocalFallbackResponse(userPrompt)
            }
        }
    }

    private fun generateLocalFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("who are you") || lower.contains("what can you do") ->
                "I am JARVIS, your personal artificial intelligence assistant. I monitor your device vitals, toggle hardware features, execute automated routines, and converse with you in real-time."
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
                "Greetings. JARVIS online and standing by. How may I be of assistance today?"
            lower.contains("time") ->
                "The time is currently ${java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())}."
            lower.contains("date") || lower.contains("day") ->
                "Today is ${java.text.SimpleDateFormat("EEEE, MMMM d, yyyy", java.util.Locale.getDefault()).format(java.util.Date())}."
            lower.contains("thank") ->
                "Always a pleasure to be of service, sir."
            lower.contains("joke") ->
                "Why do robots never panic? Because they have nerves of steel."
            lower.contains("battery") ->
                "Power reserves are stable. I can run full power diagnostics on your command."
            lower.contains("alarm") || lower.contains("timer") ->
                "I can schedule alarms and countdown timers instantly. Just state the desired timestamp."
            lower.contains("routine") ->
                "Automated protocol routines are primed: Morning Briefing, Bedtime Lockdown, and Deep Focus."
            lower.contains("live") ->
                "Live conversational duplex mode is active. Speak freely, I am listening."
            else ->
                "Command acknowledged. All subsystems operational and ready for your instruction."
        }
    }
}

