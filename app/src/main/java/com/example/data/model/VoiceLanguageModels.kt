package com.example.data.model

import java.util.Locale

enum class SupportedLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val locale: Locale,
    val flagEmoji: String,
    val sampleGreeting: String
) {
    ENGLISH_UK("en-GB", "English (UK)", "English", Locale.UK, "🇬🇧", "Jarvis online. How may I assist you, sir?"),
    ENGLISH_US("en-US", "English (US)", "English", Locale.US, "🇺🇸", "Jarvis at your service."),
    BENGALI("bn-BD", "Bengali", "বাংলা", Locale("bn", "BD"), "🇧🇩", "হ্যাঁ স্যার, আমি জার্ভিস। আপনার জন্য কীভাবে সাহায্য করতে পারি?"),
    HINDI("hi-IN", "Hindi", "हिंदी", Locale("hi", "IN"), "🇮🇳", "नमस्ते सर, मैं जार्विस हूँ। बताइए मैं आपकी क्या मदद करूँ?"),
    SPANISH("es-ES", "Spanish", "Español", Locale("es", "ES"), "🇪🇸", "A su servicio, señor. ¿En qué puedo ayudarle hoy?"),
    FRENCH("fr-FR", "French", "Français", Locale("fr", "FR"), "🇫🇷", "À votre service, monsieur. Comment puis-je vous aider?"),
    GERMAN("de-DE", "German", "Deutsch", Locale("de", "DE"), "🇩🇪", "Zu Ihren Diensten, mein Herr. Wie kann ich Ihnen helfen?"),
    ARABIC("ar-SA", "Arabic", "العربية", Locale("ar", "SA"), "🇸🇦", "في خدمتك يا سيدي. كيف يمكنني مساعدتك؟")
}

enum class JarvisVoicePersona(
    val id: String,
    val title: String,
    val description: String,
    val pitch: Float,
    val speechRate: Float,
    val isFemalePreferred: Boolean = false,
    val aiIdentity: String = "JARVIS",
    val honorific: String = "sir",
    val greetingPhrase: String = "Jarvis online. Always at your service, Mr. Stark."
) {
    JARVIS_CLASSIC(
        id = "jarvis_classic",
        title = "J.A.R.V.I.S. (Tony Stark AI)",
        description = "Paul Bettany British poise, dry wit & sophisticated charm ('At your service, sir')",
        pitch = 0.92f,
        speechRate = 1.01f,
        isFemalePreferred = false,
        aiIdentity = "JARVIS",
        honorific = "sir",
        greetingPhrase = "Jarvis online. All subsystems nominal and at your service, Mr. Stark."
    ),
    FRIDAY_FEMALE(
        id = "friday_female",
        title = "F.R.I.D.A.Y. (Iron Man Suit AI)",
        description = "Kerry Condon Irish/tactical AI, warm, sharp & HUD-ready ('Right on it, Boss')",
        pitch = 1.18f,
        speechRate = 1.05f,
        isFemalePreferred = true,
        aiIdentity = "FRIDAY",
        honorific = "Boss",
        greetingPhrase = "Friday online, Boss. Suit telemetry, arc reactor, and HUD systems running smooth."
    ),
    CYBER_DEEP(
        id = "cyber_deep",
        title = "H.U.L.K.B.U.S.T.E.R. (Titan Core)",
        description = "Heavy resonance, deep robotic sub-bass armor core",
        pitch = 0.70f,
        speechRate = 0.94f,
        isFemalePreferred = false,
        aiIdentity = "HULKBUSTER",
        honorific = "Commander",
        greetingPhrase = "Hulkbuster heavy protocol activated. Titan resonance online."
    ),
    ECHO_SWIFT(
        id = "echo_swift",
        title = "K.A.R.E.N. (Tactical Fast AI)",
        description = "High-speed, dynamic tactical processing and rapid response",
        pitch = 1.12f,
        speechRate = 1.22f,
        isFemalePreferred = true,
        aiIdentity = "KAREN",
        honorific = "Boss",
        greetingPhrase = "Karen tactical vocal pipeline online. Ready for ultra-fast processing."
    ),
    WARM_ASSISTANT(
        id = "warm_assistant",
        title = "P.E.P.P.E.R. (Conversational)",
        description = "Warm, balanced, friendly & approachable executive assistant",
        pitch = 1.02f,
        speechRate = 0.98f,
        isFemalePreferred = true,
        aiIdentity = "PEPPER",
        honorific = "Tony",
        greetingPhrase = "Pepper assistant mode active. How can I help you manage your day?"
    )
}
