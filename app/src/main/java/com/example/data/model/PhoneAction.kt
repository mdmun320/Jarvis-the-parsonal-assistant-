package com.example.data.model

enum class ActionType {
    // Hardware & Device toggles
    TOGGLE_FLASHLIGHT,
    SOS_FLASHLIGHT,
    SET_VOLUME,
    MUTE_SOUND,
    UNMUTE_SOUND,
    VIBRATE_MODE,
    
    // System Settings shortcuts
    OPEN_SETTINGS,
    OPEN_WIFI_SETTINGS,
    OPEN_BLUETOOTH_SETTINGS,
    OPEN_DISPLAY_SETTINGS,
    OPEN_SOUND_SETTINGS,
    OPEN_BATTERY_SETTINGS,
    OPEN_LOCATION_SETTINGS,
    OPEN_AIRPLANE_SETTINGS,
    OPEN_DND_SETTINGS,
    
    // Communication
    DIAL_PHONE,
    CALL_CONTACT,
    SEND_SMS,
    SEND_EMAIL,
    
    // Alarms & Timers
    SET_ALARM,
    SET_TIMER,
    
    // Apps & Utilities
    OPEN_CAMERA,
    OPEN_GALLERY,
    OPEN_CALCULATOR,
    OPEN_CALENDAR,
    OPEN_CLOCK,
    OPEN_MAPS_NAVIGATE,
    WEB_SEARCH,
    OPEN_APP,
    
    // Notes & Automation
    CREATE_NOTE,
    LIST_NOTES,
    CLEAR_COMPLETED_NOTES,
    EXECUTE_ROUTINE,
    BATTERY_STATUS,
    SYSTEM_DIAGNOSTIC,
    
    // Voice Biometrics & Security
    TRAIN_VOICE_PROFILE,
    TOGGLE_VOICE_MATCH,
    TEST_VOICE_MATCH,
    TOGGLE_LOCK_SCREEN_WAKE,
    
    // Live Conversational Voice (Gemini Live)
    START_LIVE_MODE,
    
    // Voice Persona & Multilingual Control
    CHANGE_LANGUAGE,
    CHANGE_VOICE,
    
    // Conversational AI / General
    GENERAL_QUERY
}

data class ParsedCommand(
    val actionType: ActionType,
    val primaryParam: String = "",
    val secondaryParam: String = "",
    val numericParam: Int = 0,
    val explanation: String = "",
    val followUps: List<String> = emptyList()
)
