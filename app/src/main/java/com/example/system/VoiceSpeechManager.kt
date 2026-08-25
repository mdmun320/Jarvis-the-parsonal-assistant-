package com.example.system

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.model.JarvisVoicePersona
import com.example.data.model.SupportedLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceSpeechManager(
    private val context: Context,
    private val onVoiceResult: (text: String, audioRms: Float, pcmFeatures: List<Float>) -> Unit,
    private val onVoiceError: (String) -> Unit = {},
    private val biometricsEngine: VoiceBiometricsEngine? = null,
    private val onPartialSpeech: ((String) -> Unit)? = null
) : TextToSpeech.OnInitListener {

    private var textToSpeech: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isTtsInitialized = false
    private val pendingSpeechQueue = mutableListOf<String>()
    private val mainHandler = Handler(Looper.getMainLooper())

    var currentLanguage: SupportedLanguage = SupportedLanguage.ENGLISH_UK
        private set

    var currentVoicePersona: JarvisVoicePersona = JarvisVoicePersona.JARVIS_CLASSIC
        private set

    var currentPitch: Float = 0.95f
        private set

    var currentSpeechRate: Float = 1.02f
        private set

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _audioRms = MutableStateFlow(0.0f)
    val audioRms: StateFlow<Float> = _audioRms.asStateFlow()

    private val _liveTranscript = MutableStateFlow("")
    val liveTranscript: StateFlow<String> = _liveTranscript.asStateFlow()

    private var isContinuousWakeMode = false
    private var isLiveConversationMode = false
    private var lastRecordedFeatures: List<Float> = emptyList()

    init {
        try {
            textToSpeech = TextToSpeech(context, this)
        } catch (e: Exception) {
            Log.e("VoiceSpeechManager", "Failed to construct TextToSpeech", e)
        }
        initSpeechRecognizer()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS && textToSpeech != null) {
            isTtsInitialized = true
            
            // Set audio attributes for crystal-clear accessibility/speech stream
            try {
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                textToSpeech?.setAudioAttributes(audioAttributes)
            } catch (e: Exception) {
                Log.d("VoiceSpeechManager", "AudioAttributes setup fallback: ${e.message}")
            }

            applyVoiceSettings()

            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    // If in Live Gemini Mode or Continuous Wake, resume listening after speech completes
                    if (isLiveConversationMode || isContinuousWakeMode) {
                        mainHandler.postDelayed({
                            if (!_isSpeaking.value && !_isListening.value && (isLiveConversationMode || isContinuousWakeMode)) {
                                startListeningInternal()
                            }
                        }, 450)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    if (isLiveConversationMode || isContinuousWakeMode) {
                        mainHandler.postDelayed({
                            if (!_isSpeaking.value && !_isListening.value && (isLiveConversationMode || isContinuousWakeMode)) {
                                startListeningInternal()
                            }
                        }, 450)
                    }
                }
            })

            // Flush any pending speeches that were triggered before TTS finished initializing
            synchronized(pendingSpeechQueue) {
                if (pendingSpeechQueue.isNotEmpty()) {
                    val combinedText = pendingSpeechQueue.joinToString(". ")
                    pendingSpeechQueue.clear()
                    speak(combinedText)
                }
            }
        } else {
            Log.e("VoiceSpeechManager", "TextToSpeech init failed with status: $status")
            isTtsInitialized = false
        }
    }

    fun setLanguage(language: SupportedLanguage) {
        currentLanguage = language
        applyVoiceSettings()
    }

    fun setVoicePersona(persona: JarvisVoicePersona) {
        currentVoicePersona = persona
        currentPitch = persona.pitch
        currentSpeechRate = persona.speechRate
        applyVoiceSettings()
    }

    fun setCustomPitchAndRate(pitch: Float, rate: Float) {
        currentPitch = pitch.coerceIn(0.6f, 1.8f)
        currentSpeechRate = rate.coerceIn(0.6f, 1.8f)
        applyVoiceSettings()
    }

    fun applyVoiceSettings() {
        if (!isTtsInitialized || textToSpeech == null) return
        try {
            // 1. Try exact requested locale
            var langResult = textToSpeech?.setLanguage(currentLanguage.locale)

            // 2. If exact locale missing, try language-only code (e.g. "bn", "hi", "es")
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val langOnly = Locale(currentLanguage.locale.language)
                langResult = textToSpeech?.setLanguage(langOnly)
            }

            // 3. Common fallback mappings for specific languages
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val altLocale = when (currentLanguage) {
                    SupportedLanguage.BENGALI -> Locale("bn", "IN")
                    SupportedLanguage.HINDI -> Locale("hi", "IN")
                    SupportedLanguage.ENGLISH_UK -> Locale.UK
                    SupportedLanguage.ENGLISH_US -> Locale.US
                    SupportedLanguage.SPANISH -> Locale("es", "ES")
                    SupportedLanguage.FRENCH -> Locale.FRANCE
                    SupportedLanguage.GERMAN -> Locale.GERMANY
                    SupportedLanguage.ARABIC -> Locale("ar", "SA")
                }
                langResult = textToSpeech?.setLanguage(altLocale)
            }

            // 4. Default fallback if all requested locales fail
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val defResult = textToSpeech?.setLanguage(Locale.getDefault())
                if (defResult == TextToSpeech.LANG_MISSING_DATA || defResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    textToSpeech?.setLanguage(Locale.US)
                }
            }

            textToSpeech?.setPitch(currentPitch)
            textToSpeech?.setSpeechRate(currentSpeechRate)

            // Select gender/style specific voice from engine if available
            try {
                val availableVoices = textToSpeech?.voices
                if (!availableVoices.isNullOrEmpty()) {
                    val isEnglish = currentLanguage.locale.language.equals("en", ignoreCase = true)
                    
                    // Filter candidate voices for current language
                    val candidateVoices = if (isEnglish) {
                        when (currentVoicePersona) {
                            JarvisVoicePersona.FRIDAY_FEMALE -> {
                                // Prefer Irish (en-IE) or British (en-GB) female voices
                                availableVoices.filter { 
                                    it.locale.language.equals("en", ignoreCase = true)
                                }
                            }
                            JarvisVoicePersona.JARVIS_CLASSIC -> {
                                // Prefer British (en-GB) male voices
                                availableVoices.filter { 
                                    it.locale.language.equals("en", ignoreCase = true)
                                }
                            }
                            else -> availableVoices.filter { it.locale.language.equals("en", ignoreCase = true) }
                        }
                    } else {
                        availableVoices.filter {
                            it.locale.language.equals(currentLanguage.locale.language, ignoreCase = true)
                        }
                    }

                    if (candidateVoices.isNotEmpty()) {
                        val bestVoice = when (currentVoicePersona) {
                            JarvisVoicePersona.FRIDAY_FEMALE -> {
                                // Priority 1: Irish female (en-ie), Priority 2: British female (en-gb), Priority 3: any female
                                candidateVoices.find { v ->
                                    val name = v.name.lowercase()
                                    val loc = v.locale.toString().lowercase()
                                    (loc.contains("ie") || loc.contains("gb")) && (name.contains("female") || name.contains("woman") || name.contains("f00") || name.contains("fem") || name.contains("cora") || name.contains("zira"))
                                } ?: candidateVoices.find { v ->
                                    val name = v.name.lowercase()
                                    name.contains("female") || name.contains("woman") || name.contains("f00") || name.contains("fem")
                                } ?: candidateVoices.find { v ->
                                    v.locale.country.equals("IE", ignoreCase = true) || v.locale.country.equals("GB", ignoreCase = true)
                                }
                            }
                            JarvisVoicePersona.JARVIS_CLASSIC -> {
                                // Priority 1: British male (en-gb), Priority 2: any male
                                candidateVoices.find { v ->
                                    val name = v.name.lowercase()
                                    val loc = v.locale.toString().lowercase()
                                    loc.contains("gb") && (name.contains("male") || name.contains("man") || name.contains("m00") || name.contains("masc") || name.contains("george") || name.contains("oliver"))
                                } ?: candidateVoices.find { v ->
                                    val name = v.name.lowercase()
                                    val loc = v.locale.toString().lowercase()
                                    loc.contains("gb") && !name.contains("female")
                                } ?: candidateVoices.find { v ->
                                    val name = v.name.lowercase()
                                    name.contains("male") || name.contains("man") || name.contains("m00") || name.contains("masc")
                                }
                            }
                            else -> {
                                candidateVoices.find { v ->
                                    val name = v.name.lowercase()
                                    if (currentVoicePersona.isFemalePreferred) {
                                        name.contains("female") || name.contains("woman") || name.contains("f00") || name.contains("fem")
                                    } else {
                                        name.contains("male") || name.contains("man") || name.contains("m00") || name.contains("masc")
                                    }
                                }
                            }
                        } ?: candidateVoices.firstOrNull()

                        if (bestVoice != null) {
                            textToSpeech?.voice = bestVoice
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d("VoiceSpeechManager", "Voice selection fallback: ${e.message}")
            }
        } catch (e: Exception) {
            Log.e("VoiceSpeechManager", "Error updating voice settings", e)
        }
    }

    private fun initSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                    }

                    override fun onBeginningOfSpeech() {
                        _isListening.value = true
                        _liveTranscript.value = ""
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.0f, 1.0f)
                        _audioRms.value = normalized
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {
                        if (buffer != null && buffer.isNotEmpty() && biometricsEngine != null) {
                            val shortBuffer = ShortArray(buffer.size / 2)
                            for (i in shortBuffer.indices) {
                                val b1 = buffer[i * 2].toInt() and 0xFF
                                val b2 = buffer[i * 2 + 1].toInt() shl 8
                                shortBuffer[i] = (b1 or b2).toShort()
                            }
                            lastRecordedFeatures = biometricsEngine.extractFeaturesFromPcm(shortBuffer, shortBuffer.size)
                        }
                    }

                    override fun onEndOfSpeech() {
                        _isListening.value = false
                        _audioRms.value = 0.0f
                    }

                    override fun onError(error: Int) {
                        _isListening.value = false
                        _audioRms.value = 0.0f
                        val errorMessage = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                            SpeechRecognizer.ERROR_CLIENT -> "Client error"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission needed"
                            SpeechRecognizer.ERROR_NETWORK -> "Network connection error"
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                            SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected"
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Voice recognizer is busy"
                            SpeechRecognizer.ERROR_SERVER -> "Server error"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected"
                            else -> "Voice recognition failed"
                        }
                        Log.d("VoiceSpeechManager", "Speech error: $errorMessage ($error)")

                        // In Live Mode or Continuous Wake, keep listening gracefully on speech pauses
                        if ((isLiveConversationMode || isContinuousWakeMode) &&
                            (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT || error == SpeechRecognizer.ERROR_CLIENT)
                        ) {
                            mainHandler.postDelayed({
                                if (!_isSpeaking.value && (isLiveConversationMode || isContinuousWakeMode)) {
                                    startListeningInternal()
                                }
                            }, 800)
                        } else if (error != SpeechRecognizer.ERROR_NO_MATCH && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                            onVoiceError(errorMessage)
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        _audioRms.value = 0.0f
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()
                        if (!text.isNullOrBlank()) {
                            _liveTranscript.value = text
                            val features = if (lastRecordedFeatures.isNotEmpty()) {
                                lastRecordedFeatures
                            } else {
                                biometricsEngine?.extractFeaturesFromUtterance(text, 0.6f) ?: emptyList()
                            }
                            onVoiceResult(text, 0.6f, features)
                        }

                        // In continuous wake or live mode, loop back unless we are currently speaking
                        if ((isLiveConversationMode || isContinuousWakeMode) && !_isSpeaking.value) {
                            mainHandler.postDelayed({
                                if ((isLiveConversationMode || isContinuousWakeMode) && !_isSpeaking.value && !_isListening.value) {
                                    startListeningInternal()
                                }
                            }, 1000)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()
                        if (!text.isNullOrBlank()) {
                            _liveTranscript.value = text
                            onPartialSpeech?.invoke(text)
                            if (biometricsEngine != null) {
                                val partialFeatures = biometricsEngine.extractFeaturesFromUtterance(text, _audioRms.value)
                                biometricsEngine.verifySpeaker(partialFeatures, text)
                            }
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
        }
    }

    fun startListening() {
        stopSpeaking()
        startListeningInternal()
    }

    private fun startListeningInternal() {
        if (speechRecognizer == null) {
            initSpeechRecognizer()
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.code)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, currentLanguage.code)
            putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf(currentLanguage.code, "en-US", "bn-BD", "hi-IN", "es-ES", "fr-FR", "de-DE", "ar-SA"))
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Listening for Jarvis (${currentLanguage.displayName})...")
        }
        try {
            speechRecognizer?.startListening(intent)
            _isListening.value = true
        } catch (e: Exception) {
            Log.e("VoiceSpeechManager", "Could not start listening", e)
            _isListening.value = false
            onVoiceError("Could not start voice recognition")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {}
        _isListening.value = false
        _audioRms.value = 0.0f
    }

    fun setLiveConversationMode(enabled: Boolean) {
        isLiveConversationMode = enabled
        if (enabled) {
            stopSpeaking()
            startListeningInternal()
        } else {
            stopListening()
            stopSpeaking()
        }
    }

    fun isLiveActive(): Boolean = isLiveConversationMode

    fun setContinuousWakeMode(enabled: Boolean) {
        isContinuousWakeMode = enabled
        if (enabled && !_isListening.value && !_isSpeaking.value) {
            startListeningInternal()
        }
    }

    /**
     * Speaks the provided text with automatic markdown stripping, emoji cleanup,
     * sentence chunking, and duplex echo suppression.
     */
    fun speak(text: String, utteranceId: String = "jarvis_${System.currentTimeMillis()}") {
        if (text.isBlank()) return

        // Stop microphone listening so Jarvis does not hear his own voice from the speaker
        stopListening()

        if (!isTtsInitialized || textToSpeech == null) {
            // Queue for when TTS finishes initialization
            synchronized(pendingSpeechQueue) {
                pendingSpeechQueue.add(text)
            }
            return
        }

        val speechFriendly = extractSpeechFriendlyText(text)
        if (speechFriendly.isBlank()) return

        try {
            // Split into sentence chunks so long explanations don't overflow or drop
            val sentences = splitIntoSentences(speechFriendly)
            if (sentences.isEmpty()) return

            _isSpeaking.value = true
            for (i in sentences.indices) {
                val chunk = sentences[i].trim()
                if (chunk.isBlank()) continue
                val queueMode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val chunkUtteranceId = "${utteranceId}_chunk_$i"
                textToSpeech?.speak(chunk, queueMode, null, chunkUtteranceId)
            }
        } catch (e: Exception) {
            Log.e("VoiceSpeechManager", "Error invoking speak()", e)
            _isSpeaking.value = false
        }
    }

    private fun splitIntoSentences(text: String): List<String> {
        if (text.length < 200) return listOf(text)
        // Splits on period, question mark, exclamation, Bengali darm (।), or double newlines
        val regex = Regex("(?<=[.?!।\\n])\\s+")
        val list = text.split(regex).map { it.trim() }.filter { it.isNotEmpty() }
        return if (list.isEmpty()) listOf(text) else list
    }

    private fun extractSpeechFriendlyText(text: String): String {
        // 1. Replace multiline code blocks with a clean spoken statement
        val codeBlockRegex = Regex("```[a-zA-Z0-9_-]*\\n?([\\s\\S]*?)```")
        var clean = text.replace(codeBlockRegex, " [The code implementation is ready on screen, sir.] ")

        // 2. Replace markdown links [Title](url) with just Title
        val linkRegex = Regex("\\[([^\\]]+)\\]\\([^)]+\\)")
        clean = clean.replace(linkRegex, "$1")

        // 3. Remove raw URLs
        val urlRegex = Regex("https?://\\S+")
        clean = clean.replace(urlRegex, " the link ")

        // 4. Remove markdown formatting characters like #, *, `, ~, >, _
        clean = clean.replace(Regex("[#`~>*_]"), " ")

        // 5. Remove bullet list indicators at line starts
        clean = clean.replace(Regex("(?m)^\\s*[-+•]\\s+"), "")

        // 6. Clean emojis (so TTS does not pronounce emoji codes or stumble) while preserving Bengali, Hindi, and Unicode text
        clean = clean.replace(Regex("[\\p{So}\\p{Sk}\uD83C-\uDBFF\uDC00-\uDFFF]"), "")

        // 7. Normalize multiple whitespaces
        clean = clean.replace(Regex("\\s+"), " ").trim()

        return if (clean.isBlank()) "Here is the response, sir." else clean
    }

    fun stopSpeaking() {
        if (isTtsInitialized) {
            try {
                textToSpeech?.stop()
            } catch (e: Exception) {}
            _isSpeaking.value = false
        }
        synchronized(pendingSpeechQueue) {
            pendingSpeechQueue.clear()
        }
    }

    fun destroy() {
        stopSpeaking()
        stopListening()
        try {
            textToSpeech?.shutdown()
        } catch (e: Exception) {}
        try {
            speechRecognizer?.destroy()
        } catch (e: Exception) {}
    }
}


