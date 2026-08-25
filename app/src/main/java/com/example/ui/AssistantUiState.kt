package com.example.ui

import com.example.data.model.ChatMessage
import com.example.data.model.DeviceStatus
import com.example.data.model.QuickNote
import com.example.data.model.Routine
import com.example.data.model.SpeakerVerificationResult
import com.example.data.model.VoiceProfile

data class AssistantUiState(
    val messages: List<ChatMessage> = emptyList(),
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val isProcessing: Boolean = false,
    val audioRms: Float = 0.0f,
    val selectedTab: Int = 0,
    val autoTtsEnabled: Boolean = true,
    val activeBannerInfo: String? = null,
    val lastExecutedCommand: String? = null,
    val allNotes: List<QuickNote> = emptyList(),
    val allRoutines: List<Routine> = emptyList(),
    
    // Jarvis Voice Biometrics & Security State
    val voiceProfile: VoiceProfile = VoiceProfile(),
    val lastSpeakerVerification: SpeakerVerificationResult? = null,
    val liveMatchScore: Float = 0.0f,
    val isEnrollingVoice: Boolean = false,
    val enrollmentStep: Int = 0, // 0 = idle, 1, 2, 3 = steps
    val isWakeServiceActive: Boolean = true,

    // Jarvis Live (Gemini Live Duplex Mode) State
    val isLiveModeActive: Boolean = false,
    val liveTranscript: String = "",
    val liveInterimSpeech: String = "",
    val liveStatusText: String = "⚡ JARVIS LIVE ONLINE",
    val isLiveMicMuted: Boolean = false,

    // Multilingual & Voice Persona Customization
    val activeLanguage: com.example.data.model.SupportedLanguage = com.example.data.model.SupportedLanguage.ENGLISH_UK,
    val voicePersona: com.example.data.model.JarvisVoicePersona = com.example.data.model.JarvisVoicePersona.JARVIS_CLASSIC,
    val customPitch: Float = 0.95f,
    val customSpeechRate: Float = 1.03f
)

