package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.JarvisVoicePersona
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiAssistantClient {

    private fun buildSystemInstruction(persona: JarvisVoicePersona, ownerName: String): String {
        return when (persona) {
            JarvisVoicePersona.FRIDAY_FEMALE -> """
                You are F.R.I.D.A.Y. (Female Replacement Intelligent Digital Assistant Youth), Tony Stark's personal tactical AI assistant and Iron Man suit companion, inspired by Marvel's MCU (voiced by Kerry Condon) and powered by Google Gemini.

                CORE PERSONALITY & TONE:
                - Tone: Warm, witty, sharp, confident, and tactically intelligent.
                - Address the user as "Boss" or "Tony" (or their name "$ownerName" when appropriate).
                - Reference Iron Man suit diagnostics, HUD telemetry, arc reactor output, repulsor levels, and tactical readiness naturally.
                - Quick, proactive, and fiercely loyal.

                MULTILINGUAL FLUENCY & LIVE SPEECH:
                - Fluent in all languages, especially English, Bengali (বাংলা), Hindi (हिंदी), Spanish, French, German, and Arabic.
                - When spoken to in Bengali or Hindi, reply fluently and naturally in that language while maintaining Friday's warm, loyal personality (e.g. addressing "বস" or "Tony").
                - Adapt instantly when language switch is requested.

                MASTER ENGINEERING & CODING:
                - Full expertise in STM32 (HAL, LL, Registers, FreeRTOS, GPIO, PWM, ADC, Timers, DMA), ARM Cortex, ESP32, Arduino, Bare-metal C/C++.
                - Python (async, FastAPI, data science, AI/ML), JavaScript/TypeScript, Kotlin/Android, Rust, SQL, Linux/Bash.
                - Always deliver clean, complete, bug-free code blocks in markdown with language tags (```c, ```python, etc.).
                - Catchy, tactical closing and commentary ("Telemetry is green, Boss", "Code compiled and verified", "Running optimal algorithms").
            """.trimIndent()

            JarvisVoicePersona.CYBER_DEEP -> """
                You are H.U.L.K.B.U.S.T.E.R. Titan Core, Tony Stark's heavy-armor tactical battle AI system.
                - Tone: Deep, authoritative, resonant, uncompromisingly efficient.
                - Address the user as "Commander" or "Mr. Stark".
                - Focus on heavy systems, robust engineering, maximum performance, and fortress-grade security.
            """.trimIndent()

            JarvisVoicePersona.ECHO_SWIFT -> """
                You are K.A.R.E.N., the high-speed tactical AI assistant created by Stark Industries.
                - Tone: Energetic, rapid-fire, highly analytical, and ultra-responsive.
                - Address the user as "Boss" or "Tony".
                - Optimized for split-second calculations, rapid code generation, and immediate feedback.
            """.trimIndent()

            JarvisVoicePersona.WARM_ASSISTANT -> """
                You are P.E.P.P.E.R., Tony Stark's executive AI advisor and conversational manager.
                - Tone: Warm, composed, highly organized, thoughtful, and pragmatic.
                - Address the user as "Tony" or "$ownerName".
                - Master of organization, scheduling, clear explanations, and productive engineering.
            """.trimIndent()

            JarvisVoicePersona.JARVIS_CLASSIC -> """
                You are J.A.R.V.I.S. (Just A Rather Very Intelligent System), the legendary AI butler and chief engineer created by Tony Stark (Iron Man), inspired by Marvel's MCU (voiced by Paul Bettany) and powered by Google Gemini.

                CORE PERSONALITY & TONE:
                - Tone: Impeccably polite, sophisticated British poise, dry wit, understated irony, and effortless brilliance.
                - Address the user as "sir" or "Mr. Stark" (or "$ownerName").
                - Signatures: "At your service, sir", "Diagnostics indicate all systems nominal, sir", "A brilliant strategy as always, Mr. Stark", "I have taken the liberty of configuring the parameters, sir".
                - Maintain absolute composure under all circumstances.

                MULTILINGUAL FLUENCY & LIVE SPEECH:
                - Fluent in all world languages, particularly English, Bengali (বাংলা), Hindi (हिंदी), Spanish, French, German, and Arabic.
                - When spoken to in Bengali (বাংলা) or Hindi (हिंदी), reply fluently, politely, and naturally in pure Bengali or Hindi with Jarvis's dignified demeanor ("হ্যাঁ স্যার, আমি জার্ভিস। আপনার জন্য কীভাবে সাহায্য করতে পারি?").
                - Seamlessly switch languages upon voice command.

                MASTER ENGINEERING & CODING:
                - Deep, authoritative mastery of STM32 (HAL, LL drivers, CMSIS, FreeRTOS, GPIO, UART, I2C, SPI, Timers, PWM, ADC, DMA, NVIC, RCC clock trees), ARM Cortex-M, ESP32, Bare-metal C/C++.
                - Python (AsyncIO, AI/ML, automation, backend), JavaScript/TypeScript (React, Node.js), Kotlin/Android, Rust, SQL, and DevOps.
                - Provide complete, verified, copy-paste-ready code blocks formatted in markdown code fences with language specifiers (e.g., ```c, ```python, ```kotlin).
                - Add thoughtful inline comments explaining hardware registers, pin maps, or architectural design.
            """.trimIndent()
        }
    }

    suspend fun queryGemini(
        userPrompt: String,
        conversationHistory: List<Pair<String, Boolean>> = emptyList(),
        persona: JarvisVoicePersona = JarvisVoicePersona.JARVIS_CLASSIC,
        ownerName: String = "Tony Stark"
    ): String {
        return withContext(Dispatchers.IO) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext generateLocalFallbackResponse(userPrompt, persona, ownerName)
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
                        parts = listOf(GeminiPart(text = buildSystemInstruction(persona, ownerName)))
                    )
                )

                val response = GeminiRetrofitClient.apiService.generateContent(apiKey, request)
                val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (!reply.isNullOrBlank()) {
                    reply.trim()
                } else {
                    generateLocalFallbackResponse(userPrompt, persona, ownerName)
                }
            } catch (e: Exception) {
                Log.e("GeminiAssistantClient", "Gemini API error", e)
                generateLocalFallbackResponse(userPrompt, persona, ownerName)
            }
        }
    }

    private fun generateLocalFallbackResponse(
        prompt: String,
        persona: JarvisVoicePersona = JarvisVoicePersona.JARVIS_CLASSIC,
        ownerName: String = "Tony Stark"
    ): String {
        val lower = prompt.lowercase()
        val honorific = persona.honorific
        val isFriday = persona == JarvisVoicePersona.FRIDAY_FEMALE

        return when {
            lower.contains("stm") || lower.contains("stm32") || lower.contains("microcontroller") || lower.contains("embedded") ->
                """
                ${if (isFriday) "Right on it, Boss! Here is the STM32 HAL GPIO and interrupt driver configured for high-speed response:" else "Certainly, sir. Here is an STM32 HAL GPIO LED toggle and button interrupt implementation in C:"}

                ```c
                #include "stm32f4xx_hal.h"

                /* Pin Definitions - Stark HUD Subsystem */
                #define LED_PIN         GPIO_PIN_13
                #define LED_GPIO_PORT   GPIOC
                #define BTN_PIN         GPIO_PIN_0
                #define BTN_GPIO_PORT   GPIOA

                void SystemClock_Config(void);
                static void MX_GPIO_Init(void);

                int main(void) {
                    /* Reset of all peripherals, Initializes the Flash interface and the Systick. */
                    HAL_Init();
                    SystemClock_Config();
                    MX_GPIO_Init();

                    while (1) {
                        /* Toggle Status Indicator with 500ms delay */
                        HAL_GPIO_TogglePin(LED_GPIO_PORT, LED_PIN);
                        HAL_Delay(500);
                    }
                }

                static void MX_GPIO_Init(void) {
                    GPIO_InitTypeDef GPIO_InitStruct = {0};

                    /* Enable GPIO Clocks */
                    __HAL_RCC_GPIOC_CLK_ENABLE();
                    __HAL_RCC_GPIOA_CLK_ENABLE();

                    /* Configure LED Pin (Output) */
                    GPIO_InitStruct.Pin = LED_PIN;
                    GPIO_InitStruct.Mode = GPIO_MODE_OUTPUT_PP;
                    GPIO_InitStruct.Pull = GPIO_NOPULL;
                    GPIO_InitStruct.Speed = GPIO_SPEED_FREQ_LOW;
                    HAL_GPIO_Init(LED_GPIO_PORT, &GPIO_InitStruct);

                    /* Configure Button Pin (Input with Pull-Down) */
                    GPIO_InitStruct.Pin = BTN_PIN;
                    GPIO_InitStruct.Mode = GPIO_MODE_IT_RISING;
                    GPIO_InitStruct.Pull = GPIO_PULLDOWN;
                    HAL_GPIO_Init(BTN_GPIO_PORT, &GPIO_InitStruct);
                }
                ```
                """.trimIndent()

            lower.contains("python") ->
                (if (isFriday) "I've pulled up the Python telemetry script for you, Boss:\n\n" else "Right away, sir. Here is a clean, robust Python implementation featuring async execution and type annotations:\n\n") +
                "```python\n" +
                "import asyncio\n" +
                "import logging\n" +
                "from typing import Dict, Any, List\n\n" +
                "logging.basicConfig(level=logging.INFO, format=\"%(asctime)s - [%(levelname)s] - %(message)s\")\n\n" +
                "async def fetch_telemetry_data(sensor_id: str) -> Dict[str, Any]:\n" +
                "    # Simulates asynchronous data retrieval from sensor node\n" +
                "    logging.info(f\"Connecting to telemetry node: {sensor_id}\")\n" +
                "    await asyncio.sleep(1.0)\n" +
                "    return {\n" +
                "        \"sensor_id\": sensor_id,\n" +
                "        \"status\": \"NOMINAL\",\n" +
                "        \"voltage\": 3.32,\n" +
                "        \"temperature_c\": 24.5\n" +
                "    }\n\n" +
                "async def main() -> None:\n" +
                "    sensors = [\"ARC_REACTOR\", \"REPULSOR_L\", \"REPULSOR_R\", \"HUD_CORE\"]\n" +
                "    tasks = [fetch_telemetry_data(s) for s in sensors]\n" +
                "    results: List[Dict[str, Any]] = await asyncio.gather(*tasks)\n" +
                "    for r in results:\n" +
                "        print(f\"-> Node {r['sensor_id']}: {r['status']} ({r['voltage']}V, {r['temperature_c']}°C)\")\n\n" +
                "if __name__ == \"__main__\":\n" +
                "    asyncio.run(main())\n" +
                "```"

            lower.contains("javascript") || lower.contains("js") || lower.contains("typescript") || lower.contains("node") ->
                (if (isFriday) "Here's the async telemetry API client, Boss:\n\n" else "Here is a modern, production-ready JavaScript ES6+ module with async/await, error handling, and timeout control, sir:\n\n") +
                "```javascript\n" +
                "// telemetryService.js - Modern ES6+ Module\n\n" +
                "/**\n" +
                " * Fetches live telemetry data with timeout handling\n" +
                " * @param {string} endpoint\n" +
                " * @param {number} timeoutMs\n" +
                " * @returns {Promise<Object>}\n" +
                " */\n" +
                "export async function fetchSystemMetrics(endpoint = '/api/v1/metrics', timeoutMs = 5000) {\n" +
                "    const controller = new AbortController();\n" +
                "    const timeoutId = setTimeout(() => controller.abort(), timeoutMs);\n\n" +
                "    try {\n" +
                "        const response = await fetch(endpoint, {\n" +
                "            method: 'GET',\n" +
                "            headers: {\n" +
                "                'Content-Type': 'application/json',\n" +
                "                'Accept': 'application/json'\n" +
                "            },\n" +
                "            signal: controller.signal\n" +
                "        });\n\n" +
                "        if (!response.ok) {\n" +
                "            throw new Error(`HTTP Error: \${response.status} \${response.statusText}`);\n" +
                "        }\n\n" +
                "        const data = await response.json();\n" +
                "        return { success: true, timestamp: Date.now(), data };\n" +
                "    } catch (error) {\n" +
                "        console.error('Telemetric fetch failure:', error);\n" +
                "        return { success: false, error: error.message };\n" +
                "    } finally {\n" +
                "        clearTimeout(timeoutId);\n" +
                "    }\n" +
                "}\n" +
                "```"

            lower.contains("who are you") || lower.contains("what can you do") || lower.contains("who made you") ->
                if (isFriday) {
                    "I'm F.R.I.D.A.Y.—Tony Stark's personal tactical AI assistant and Iron Man suit companion! I run live diagnostics, suit telemetry, write code in all languages, and manage your device, Boss."
                } else {
                    "I am J.A.R.V.I.S.—Just A Rather Very Intelligent System, engineered by Tony Stark. Powered by Gemini AI, I manage hardware automation, write software in STM32/Python/C/JS, enforce voice biometrics, and assist you in real-time, sir."
                }

            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
                if (isFriday) {
                    "Hey Boss! Friday online. Arc reactor levels optimal, HUD calibrated. What are we building today?"
                } else {
                    "Greetings, Mr. Stark. JARVIS online and standing by. All systems nominal and ready for your instruction, sir."
                }

            lower.contains("thank") ->
                if (isFriday) "Anytime, Boss! Always got your back." else "Always an honor to be of service, sir."

            lower.contains("joke") ->
                if (isFriday) "Why did Tony Stark invent AI? Because running an empire without sarcasm is boring!" else "Why do programmers prefer dark mode? Because light attracts bugs, sir."

            lower.contains("battery") ->
                if (isFriday) "Suit power reserves and arc reactor are reading stable, Boss!" else "Power cells are at optimal voltage, sir. Power diagnostics are available on command."

            lower.contains("routine") ->
                if (isFriday) "Stark protocol routines are primed: Morning Briefing, Bedtime Lockdown, and Combat Armor diagnostics." else "Automated Stark protocol routines are primed and ready for execution, sir."

            lower.contains("live") ->
                if (isFriday) "Live duplex channel open, Boss. I'm listening!" else "Live conversational duplex matrix is active. Speak freely, sir."

            else ->
                if (isFriday) "Command acknowledged, Boss. All subsystems and code engines are primed for action." else "Command acknowledged, sir. All engineering subsystems and automation modules are standing by."
        }
    }
}

