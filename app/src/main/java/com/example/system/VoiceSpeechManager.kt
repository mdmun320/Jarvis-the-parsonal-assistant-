package com.example.system

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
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
    private val mainHandler = Handler(Looper.getMainLooper())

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
        textToSpeech = TextToSpeech(context, this)
        initSpeechRecognizer()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Prefer UK English for signature Jarvis aesthetic, fallback to default/US
            val ukLocale = Locale.UK
            val result = textToSpeech?.setLanguage(ukLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                val defResult = textToSpeech?.setLanguage(Locale.getDefault())
                if (defResult == TextToSpeech.LANG_MISSING_DATA || defResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    textToSpeech?.setLanguage(Locale.US)
                }
            }
            textToSpeech?.setPitch(0.95f) // Crisp, slightly lower pitch for JARVIS
            textToSpeech?.setSpeechRate(1.03f) // Polished cadence

            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    // If in Live Gemini Mode or Continuous Wake, immediately re-listen
                    if (isLiveConversationMode || isContinuousWakeMode) {
                        mainHandler.postDelayed({
                            if (!_isSpeaking.value && !_isListening.value && (isLiveConversationMode || isContinuousWakeMode)) {
                                startListeningInternal()
                            }
                        }, 400)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    if (isLiveConversationMode || isContinuousWakeMode) {
                        mainHandler.postDelayed({ startListeningInternal() }, 400)
                    }
                }
            })
            isTtsInitialized = true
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
                        // Normalize -2dB to 10dB range to 0.0 .. 1.0
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.0f, 1.0f)
                        _audioRms.value = normalized
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {
                        // Extract PCM audio features if raw buffer is provided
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

                        // In continuous wake or live mode, loop back unless we are speaking
                        if ((isLiveConversationMode || isContinuousWakeMode) && !_isSpeaking.value) {
                            mainHandler.postDelayed({
                                if ((isLiveConversationMode || isContinuousWakeMode) && !_isSpeaking.value && !_isListening.value) {
                                    startListeningInternal()
                                }
                            }, 1200)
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
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Listening for Jarvis...")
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

    fun speak(text: String, utteranceId: String = "jarvis_${System.currentTimeMillis()}") {
        if (text.isBlank()) return
        if (isTtsInitialized && textToSpeech != null) {
            val cleanText = text.replace("*", "").replace("#", "").replace("`", "").trim()
            textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun stopSpeaking() {
        if (isTtsInitialized) {
            textToSpeech?.stop()
            _isSpeaking.value = false
        }
    }

    fun destroy() {
        stopSpeaking()
        stopListening()
        textToSpeech?.shutdown()
        speechRecognizer?.destroy()
    }
}

