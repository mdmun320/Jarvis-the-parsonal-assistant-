package com.example.data.model

data class VoiceProfile(
    val isEnrolled: Boolean = false,
    val isVoiceMatchEnforced: Boolean = true,
    val ownerName: String = "Julian",
    val enrolledSamplesCount: Int = 0,
    val voiceprintFeatures: List<Float> = emptyList(),
    val similarityThreshold: Float = 0.65f, // 65% match threshold
    val lastVerifiedConfidence: Float = 0f,
    val lastVerificationTimestamp: Long = 0L,
    val isAlwaysListeningActive: Boolean = true,
    val lockScreenWakeEnabled: Boolean = true
)

data class SpeakerVerificationResult(
    val isAuthorized: Boolean,
    val confidence: Float,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
