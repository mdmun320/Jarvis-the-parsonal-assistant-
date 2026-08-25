package com.example.system

import com.example.data.model.ActionType
import com.example.data.model.ParsedCommand
import java.util.regex.Pattern

object CommandEngine {

    fun cleanWakeWord(input: String): String {
        var cleaned = input.trim()
        val wakePrefixes = listOf(
            "hey jarvis,", "hey jarvis", "ok jarvis,", "ok jarvis",
            "hi jarvis,", "hi jarvis", "jarvis,", "jarvis",
            "hey gemini,", "hey gemini", "ok gemini,", "ok gemini",
            "gemini,", "gemini"
        )
        for (prefix in wakePrefixes) {
            if (cleaned.lowercase().startsWith(prefix)) {
                cleaned = cleaned.substring(prefix.length).trim().removePrefix(",").trim()
                break
            }
        }
        return cleaned
    }

    fun parseCommand(rawInput: String): ParsedCommand {
        val trimmed = cleanWakeWord(rawInput)
        val lower = trimmed.lowercase()

        // Empty after wake word (e.g. user just said "Jarvis" or "Hey Jarvis")
        if (lower.isBlank() || lower == "yes" || lower == "hello" || lower == "hi" || lower == "hey") {
            return ParsedCommand(
                actionType = ActionType.GENERAL_QUERY,
                primaryParam = "At your service, sir. All systems operational. How may I assist you today?",
                explanation = "Jarvis is ready for your command.",
                followUps = listOf("Let's talk live", "Turn on flashlight", "System diagnostic", "Good morning routine")
            )
        }

        // Live Voice / Gemini Live Trigger
        if (lower.contains("talk live") || lower.contains("live mode") || lower.contains("live talk") ||
            lower.contains("gemini live") || lower.contains("live conversation") || lower == "let's talk" || lower.contains("open live")
        ) {
            return ParsedCommand(
                actionType = ActionType.START_LIVE_MODE,
                explanation = "Initializing Jarvis Live continuous duplex voice interface.",
                followUps = listOf("Tell me a quick briefing", "What is the speed of light?", "Check battery status")
            )
        }

        // Identity / About
        if (lower.contains("who are you") || lower.contains("what is your name") || lower.contains("what's your name") || lower == "who made you") {
            return ParsedCommand(
                actionType = ActionType.GENERAL_QUERY,
                primaryParam = "I am J.A.R.V.I.S.—Just A Rather Very Intelligent System. Powered by Gemini AI, I manage your device, execute hardware automation, enforce biometric voice security, and converse in real-time.",
                explanation = "Jarvis AI introduction.",
                followUps = listOf("Let's talk live", "System diagnostic", "Train my voice", "Check battery")
            )
        }

        // Voice Biometrics & Security Commands
        if ((lower.contains("train") && lower.contains("voice")) || (lower.contains("enroll") && lower.contains("voice")) || (lower.contains("calibrate") && lower.contains("voice")) || lower.contains("setup voice") || lower.contains("record voice")) {
            return ParsedCommand(
                actionType = ActionType.TRAIN_VOICE_PROFILE,
                explanation = "Opening Jarvis Voice Biometrics calibration & enrollment setup.",
                followUps = listOf("Test voice match", "Toggle voice lock", "Who are you")
            )
        }
        if (lower.contains("test voice") || lower.contains("check voice") || lower.contains("verify voice") || lower.contains("do you recognize me") || lower.contains("is this my voice")) {
            return ParsedCommand(
                actionType = ActionType.TEST_VOICE_MATCH,
                explanation = "Running live speaker verification against enrolled biometric voice profile.",
                followUps = listOf("Train voice", "Toggle voice lock", "Check battery")
            )
        }

        // Language Switching Commands (Bengali, Hindi, English, Spanish, etc.)
        if (lower.contains("bengali") || lower.contains("bangla") || lower.contains("বাংলা") || lower.contains("বাংলায় কথা") || lower.contains("বাংলা ভাষা")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_LANGUAGE,
                primaryParam = "BENGALI",
                explanation = "Switching Jarvis language to Bengali (বাংলা).",
                followUps = listOf("Speak in English", "Speak in Hindi", "Change voice to Friday")
            )
        }
        if (lower.contains("hindi") || lower.contains("हिंदी") || lower.contains("हिन्दी") || lower.contains("हिंदी में बात") || lower.contains("हिंदी भाषा")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_LANGUAGE,
                primaryParam = "HINDI",
                explanation = "Switching Jarvis language to Hindi (हिंदी).",
                followUps = listOf("Speak in Bengali", "Speak in English", "Change voice to Cyber")
            )
        }
        if (lower.contains("english") || lower.contains("speak english") || lower.contains("talk in english")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_LANGUAGE,
                primaryParam = if (lower.contains("us") || lower.contains("american")) "ENGLISH_US" else "ENGLISH_UK",
                explanation = "Switching Jarvis language to English.",
                followUps = listOf("Speak in Bengali", "Speak in Hindi", "Change voice")
            )
        }
        if (lower.contains("spanish") || lower.contains("español")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_LANGUAGE,
                primaryParam = "SPANISH",
                explanation = "Switching Jarvis language to Spanish (Español).",
                followUps = listOf("Speak in English", "Speak in Bengali")
            )
        }
        if (lower.contains("change language") || lower.contains("switch language") || lower.contains("set language")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_LANGUAGE,
                primaryParam = "TOGGLE",
                explanation = "Opening language selector.",
                followUps = listOf("Speak in Bengali", "Speak in Hindi", "Speak in English")
            )
        }

        // Voice Persona / Voice Changer Commands
        if (lower.contains("friday") || lower.contains("female voice") || lower.contains("voice friday") || lower.contains("switch to friday") || lower.contains("change to friday") || lower.contains("activate friday") || lower.contains("talk to friday")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_VOICE,
                primaryParam = "FRIDAY_FEMALE",
                explanation = "Switching AI voice persona to Friday (Iron Man Tactical Suit AI).",
                followUps = listOf("Switch to Jarvis Classic", "Change voice to Cyber", "Let's talk live")
            )
        }
        if (lower.contains("voice to cyber") || lower.contains("deep voice") || lower.contains("titan voice") || lower.contains("voice to titan") || lower.contains("robotic voice") || lower.contains("hulkbuster")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_VOICE,
                primaryParam = "CYBER_DEEP",
                explanation = "Switching AI voice persona to Hulkbuster (Deep Titan Core).",
                followUps = listOf("Switch to Friday", "Switch to Jarvis Classic", "Speak in Hindi")
            )
        }
        if (lower.contains("voice to swift") || lower.contains("echo voice") || lower.contains("fast voice") || lower.contains("faster voice") || lower.contains("karen")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_VOICE,
                primaryParam = "ECHO_SWIFT",
                explanation = "Switching AI voice persona to Karen (Tactical Fast AI).",
                followUps = listOf("Switch to Friday", "Switch to Jarvis Classic")
            )
        }
        if (lower.contains("voice to classic") || lower.contains("jarvis classic") || lower.contains("original voice") || lower.contains("default voice") || lower.contains("british voice") || lower.contains("switch to jarvis") || lower.contains("activate jarvis") || lower.contains("talk to jarvis")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_VOICE,
                primaryParam = "JARVIS_CLASSIC",
                explanation = "Switching AI voice persona to Jarvis Classic (Paul Bettany British Poise).",
                followUps = listOf("Switch to Friday", "Switch to Cyber Deep")
            )
        }
        if (lower.contains("voice to warm") || lower.contains("friendly voice") || lower.contains("natural voice") || lower.contains("pepper")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_VOICE,
                primaryParam = "WARM_ASSISTANT",
                explanation = "Switching AI voice persona to Pepper (Conversational Assistant).",
                followUps = listOf("Switch to Friday", "Switch to Jarvis Classic")
            )
        }
        if (lower.contains("change voice") || lower.contains("change your voice") || lower.contains("switch voice") || lower.contains("voice settings")) {
            return ParsedCommand(
                actionType = ActionType.CHANGE_VOICE,
                primaryParam = "CYCLE",
                explanation = "Cycling voice persona options.",
                followUps = listOf("Switch to Friday", "Switch to Jarvis Classic", "Voice to Cyber")
            )
        }
        if (lower.contains("voice lock") || lower.contains("voice match") || lower.contains("lock voice") || lower.contains("only my voice") || lower.contains("enforce voice")) {
            val isOff = lower.contains("off") || lower.contains("disable") || lower.contains("unlock")
            return ParsedCommand(
                actionType = ActionType.TOGGLE_VOICE_MATCH,
                primaryParam = if (isOff) "OFF" else "ON",
                explanation = if (isOff) "Disabling Voice Match (Any voice allowed)." else "Enforcing Voice Biometric Lock (Owner voice only).",
                followUps = listOf("Test voice match", "Train voice", "Lock screen wake")
            )
        }
        if (lower.contains("lock screen wake") || lower.contains("always listen") || lower.contains("background listen") || lower.contains("listen when locked")) {
            val isOff = lower.contains("off") || lower.contains("disable") || lower.contains("stop")
            return ParsedCommand(
                actionType = ActionType.TOGGLE_LOCK_SCREEN_WAKE,
                primaryParam = if (isOff) "OFF" else "ON",
                explanation = if (isOff) "Disabling background always-listening wake service." else "Enabling background always-listening & lock screen wake service.",
                followUps = listOf("Test voice match", "Train voice")
            )
        }

        // 1. Flashlight & SOS
        if (lower.contains("sos") || lower.contains("strobe") || lower.contains("emergency light")) {
            return ParsedCommand(
                actionType = ActionType.SOS_FLASHLIGHT,
                explanation = "Activating SOS emergency strobe light pattern.",
                followUps = listOf("Stop SOS", "Dial 911", "Turn off flashlight")
            )
        }
        if (lower.contains("flashlight") || lower.contains("torch")) {
            val isOff = lower.contains("off") || lower.contains("disable") || lower.contains("stop") || lower.contains("kill")
            val isOn = lower.contains("on") || lower.contains("enable") || lower.contains("start")
            return ParsedCommand(
                actionType = ActionType.TOGGLE_FLASHLIGHT,
                primaryParam = if (isOff) "OFF" else if (isOn) "ON" else "TOGGLE",
                explanation = if (isOff) "Turning flashlight OFF" else "Turning flashlight ON",
                followUps = listOf("Flashlight off", "SOS light", "Check battery")
            )
        }

        // 2. Volume & Ringer
        if (lower.contains("mute") || lower.contains("silence phone") || lower.contains("silent mode")) {
            return ParsedCommand(
                actionType = ActionType.MUTE_SOUND,
                explanation = "Setting ringer mode to Silent.",
                followUps = listOf("Unmute", "Vibrate mode", "Volume 80%")
            )
        }
        if (lower.contains("unmute") || lower.contains("normal mode") || lower.contains("sound on")) {
            return ParsedCommand(
                actionType = ActionType.UNMUTE_SOUND,
                explanation = "Setting ringer mode to Normal.",
                followUps = listOf("Mute", "Volume 50%", "Vibrate mode")
            )
        }
        if (lower.contains("vibrate") || lower.contains("vibration mode")) {
            return ParsedCommand(
                actionType = ActionType.VIBRATE_MODE,
                explanation = "Setting ringer mode to Vibrate.",
                followUps = listOf("Normal mode", "Mute", "Volume 70%")
            )
        }
        if (lower.contains("volume")) {
            val volumeRegex = Pattern.compile("(\\d{1,3})").matcher(lower)
            var volumePercent = 70
            if (volumeRegex.find()) {
                volumePercent = volumeRegex.group(1)?.toIntOrNull()?.coerceIn(0, 100) ?: 70
            } else if (lower.contains("max") || lower.contains("full") || lower.contains("high")) {
                volumePercent = 100
            } else if (lower.contains("min") || lower.contains("low")) {
                volumePercent = 20
            } else if (lower.contains("up")) {
                volumePercent = 85
            } else if (lower.contains("down")) {
                volumePercent = 30
            }
            return ParsedCommand(
                actionType = ActionType.SET_VOLUME,
                numericParam = volumePercent,
                explanation = "Setting media volume to $volumePercent%",
                followUps = listOf("Volume 100%", "Mute", "Vibrate mode")
            )
        }

        // 3. System Settings
        if (lower.contains("wifi") && (lower.contains("setting") || lower.contains("open") || lower.contains("turn") || lower.contains("toggle"))) {
            return ParsedCommand(
                actionType = ActionType.OPEN_WIFI_SETTINGS,
                explanation = "Opening Wi-Fi settings for configuration.",
                followUps = listOf("Bluetooth settings", "Airplane mode", "System status")
            )
        }
        if (lower.contains("bluetooth") && (lower.contains("setting") || lower.contains("open") || lower.contains("turn") || lower.contains("toggle"))) {
            return ParsedCommand(
                actionType = ActionType.OPEN_BLUETOOTH_SETTINGS,
                explanation = "Opening Bluetooth settings.",
                followUps = listOf("Wi-Fi settings", "Device settings", "Volume 80%")
            )
        }
        if (lower.contains("display") || lower.contains("brightness")) {
            return ParsedCommand(
                actionType = ActionType.OPEN_DISPLAY_SETTINGS,
                explanation = "Opening Display and Brightness settings.",
                followUps = listOf("Sound settings", "Battery status", "Open settings")
            )
        }
        if (lower.contains("dnd") || lower.contains("do not disturb")) {
            return ParsedCommand(
                actionType = ActionType.OPEN_DND_SETTINGS,
                explanation = "Opening Do Not Disturb settings.",
                followUps = listOf("Silent mode", "Vibrate mode", "Sound settings")
            )
        }
        if (lower.contains("airplane mode") || lower.contains("flight mode")) {
            return ParsedCommand(
                actionType = ActionType.OPEN_AIRPLANE_SETTINGS,
                explanation = "Opening Airplane Mode settings.",
                followUps = listOf("Wi-Fi settings", "Bluetooth settings")
            )
        }
        if (lower.contains("location") && (lower.contains("setting") || lower.contains("gps") || lower.contains("open"))) {
            return ParsedCommand(
                actionType = ActionType.OPEN_LOCATION_SETTINGS,
                explanation = "Opening Location & GPS settings.",
                followUps = listOf("Open maps", "Wi-Fi settings")
            )
        }
        if (lower == "open settings" || lower == "settings" || lower == "phone settings") {
            return ParsedCommand(
                actionType = ActionType.OPEN_SETTINGS,
                explanation = "Opening Phone Settings.",
                followUps = listOf("Display settings", "Sound settings", "Wi-Fi settings")
            )
        }

        // 4. Communication: Phone & SMS & Email
        if (lower.startsWith("call ") || lower.startsWith("dial ") || lower.startsWith("phone ")) {
            val target = trimmed.substringAfter(" ").trim()
            return ParsedCommand(
                actionType = ActionType.DIAL_PHONE,
                primaryParam = target,
                explanation = "Opening dialer for $target.",
                followUps = listOf("Send SMS to $target", "Show notes")
            )
        }
        if (lower.startsWith("send sms") || lower.startsWith("text ") || lower.startsWith("sms ") || lower.startsWith("send message")) {
            var number = ""
            var msg = ""
            if (lower.contains(" to ")) {
                val afterTo = trimmed.substringAfter(" to ")
                number = if (afterTo.contains(" saying ")) afterTo.substringBefore(" saying ") else afterTo.substringBefore(" ")
                msg = if (afterTo.contains(" saying ")) afterTo.substringAfter(" saying ") else afterTo.substringAfter(" ", "")
            } else {
                val words = trimmed.split(" ")
                if (words.size >= 2) number = words[1]
                if (words.size >= 3) msg = words.drop(2).joinToString(" ")
            }
            return ParsedCommand(
                actionType = ActionType.SEND_SMS,
                primaryParam = number,
                secondaryParam = msg,
                explanation = "Drafting SMS to $number: \"$msg\".",
                followUps = listOf("Call $number", "Take note")
            )
        }
        if (lower.startsWith("email ") || lower.startsWith("send email")) {
            val to = if (trimmed.contains(" to ")) trimmed.substringAfter(" to ").substringBefore(" ") else ""
            val body = if (trimmed.contains(" saying ")) trimmed.substringAfter(" saying ") else trimmed.substringAfter("email ", "")
            return ParsedCommand(
                actionType = ActionType.SEND_EMAIL,
                primaryParam = to,
                secondaryParam = body,
                explanation = "Opening email composer.",
                followUps = listOf("Send SMS", "Create note")
            )
        }

        // 5. Alarms & Timers
        if (lower.contains("alarm")) {
            val timeMatcher = Pattern.compile("(\\d{1,2})[:.]?(\\d{2})?\\s*(am|pm)?", Pattern.CASE_INSENSITIVE).matcher(lower)
            var hour = 7
            var minute = 0
            if (timeMatcher.find()) {
                val h = timeMatcher.group(1)?.toIntOrNull() ?: 7
                val m = timeMatcher.group(2)?.toIntOrNull() ?: 0
                val ampm = timeMatcher.group(3)?.lowercase()
                hour = when {
                    ampm == "pm" && h < 12 -> h + 12
                    ampm == "am" && h == 12 -> 0
                    else -> h
                }
                minute = m
            }
            val formattedTime = String.format("%02d:%02d", hour, minute)
            return ParsedCommand(
                actionType = ActionType.SET_ALARM,
                numericParam = hour,
                primaryParam = formattedTime,
                secondaryParam = "$minute",
                explanation = "Setting alarm for $formattedTime.",
                followUps = listOf("Set timer for 15 min", "Good night routine", "Show notes")
            )
        }
        if (lower.contains("timer")) {
            val numberMatcher = Pattern.compile("(\\d+)\\s*(min|minute|sec|second|hour)", Pattern.CASE_INSENSITIVE).matcher(lower)
            var totalSeconds = 300 // default 5 min
            if (numberMatcher.find()) {
                val num = numberMatcher.group(1)?.toIntOrNull() ?: 5
                val unit = numberMatcher.group(2)?.lowercase() ?: "min"
                totalSeconds = when {
                    unit.startsWith("hour") -> num * 3600
                    unit.startsWith("sec") -> num
                    else -> num * 60
                }
            }
            return ParsedCommand(
                actionType = ActionType.SET_TIMER,
                numericParam = totalSeconds,
                explanation = "Starting countdown timer for ${totalSeconds / 60}m ${totalSeconds % 60}s.",
                followUps = listOf("Set alarm for 7:00 AM", "Focus mode", "Check battery")
            )
        }

        // 6. Camera, Gallery & Navigation
        if (lower.contains("camera") || lower.contains("take a picture") || lower.contains("take photo")) {
            return ParsedCommand(
                actionType = ActionType.OPEN_CAMERA,
                explanation = "Launching device camera.",
                followUps = listOf("Open gallery", "Flashlight on", "Take a note")
            )
        }
        if (lower.contains("gallery") || lower.contains("photos") || lower.contains("pictures")) {
            return ParsedCommand(
                actionType = ActionType.OPEN_GALLERY,
                explanation = "Opening photo gallery.",
                followUps = listOf("Open camera", "Web search")
            )
        }
        if (lower.startsWith("navigate") || lower.startsWith("directions to") || lower.contains("open maps") || lower.startsWith("map to")) {
            val destination = trimmed.replace(Regex("(?i)^(navigate to|directions to|open maps to|map to|navigate|directions)\\s*"), "").trim()
            return ParsedCommand(
                actionType = ActionType.OPEN_MAPS_NAVIGATE,
                primaryParam = destination,
                explanation = "Launching Maps navigation for $destination.",
                followUps = listOf("Commute routine", "Search nearby restaurants")
            )
        }
        if (lower.startsWith("search ") || lower.startsWith("google ") || lower.startsWith("look up ")) {
            val query = trimmed.substringAfter(" ").trim()
            return ParsedCommand(
                actionType = ActionType.WEB_SEARCH,
                primaryParam = query,
                explanation = "Searching the web for \"$query\".",
                followUps = listOf("Open maps", "Take note")
            )
        }
        if (lower.startsWith("open ") || lower.startsWith("launch ")) {
            val appName = trimmed.substringAfter(" ").trim()
            return ParsedCommand(
                actionType = ActionType.OPEN_APP,
                primaryParam = appName,
                explanation = "Launching $appName app.",
                followUps = listOf("Check battery", "Volume 80%", "Take note")
            )
        }

        // 7. Notes & Reminders
        if (lower.startsWith("note ") || lower.startsWith("take note") || lower.startsWith("remember that") || lower.startsWith("remind me to") || lower.startsWith("write down")) {
            val content = trimmed.replace(Regex("(?i)^(note|take note|remember that|remind me to|write down)\\s*"), "").trim()
            return ParsedCommand(
                actionType = ActionType.CREATE_NOTE,
                primaryParam = content,
                explanation = "Created reminder note: \"$content\".",
                followUps = listOf("Show my notes", "Set alarm", "Check battery")
            )
        }
        if (lower.contains("my notes") || lower.contains("show notes") || lower.contains("list notes") || lower.contains("read reminders")) {
            return ParsedCommand(
                actionType = ActionType.LIST_NOTES,
                explanation = "Retrieving saved notes and reminders.",
                followUps = listOf("Create note", "Good morning routine")
            )
        }

        // 8. Battery & Diagnostic
        if (lower.contains("battery")) {
            return ParsedCommand(
                actionType = ActionType.BATTERY_STATUS,
                explanation = "Checking battery level, charging telemetry, and health.",
                followUps = listOf("System diagnostic", "Battery settings", "Toggle flashlight")
            )
        }
        if (lower.contains("system status") || lower.contains("diagnostic") || lower.contains("phone status") || lower.contains("device info")) {
            return ParsedCommand(
                actionType = ActionType.SYSTEM_DIAGNOSTIC,
                explanation = "Running full phone hardware and system diagnostic.",
                followUps = listOf("Check battery", "Open settings", "Volume 80%")
            )
        }

        // 9. Built-in Routines
        if (lower.contains("good morning") || lower.contains("morning routine")) {
            return ParsedCommand(
                actionType = ActionType.EXECUTE_ROUTINE,
                primaryParam = "Good Morning Briefing",
                explanation = "Running Good Morning Briefing routine.",
                followUps = listOf("Show notes", "Open maps", "Check battery")
            )
        }
        if (lower.contains("good night") || lower.contains("bedtime") || lower.contains("sleep mode")) {
            return ParsedCommand(
                actionType = ActionType.EXECUTE_ROUTINE,
                primaryParam = "Bedtime & Night Mode",
                explanation = "Running Bedtime routine: enabling silent mode & flashlight off.",
                followUps = listOf("Set alarm for 7:00 AM", "Mute sound")
            )
        }
        if (lower.contains("focus mode") || lower.contains("meeting mode") || lower.contains("study mode")) {
            return ParsedCommand(
                actionType = ActionType.EXECUTE_ROUTINE,
                primaryParam = "Deep Focus / Meeting Mode",
                explanation = "Activating Deep Focus mode: vibrate ringer & muted volume.",
                followUps = listOf("Normal mode", "Set timer for 25 min", "Show notes")
            )
        }

        // Default: General Query -> Gemini AI
        return ParsedCommand(
            actionType = ActionType.GENERAL_QUERY,
            primaryParam = trimmed,
            explanation = "Consulting Gemini intelligence...",
            followUps = listOf("Let's talk live", "Turn on flashlight", "System diagnostic", "Check battery")
        )
    }
}

