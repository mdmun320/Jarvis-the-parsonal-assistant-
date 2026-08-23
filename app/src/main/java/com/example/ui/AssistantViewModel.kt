package com.example.ui

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AssistantRepository
import com.example.data.model.ActionType
import com.example.data.model.ChatMessage
import com.example.data.model.QuickNote
import com.example.data.model.RingerMode
import com.example.data.model.Routine
import com.example.data.model.SpeakerVerificationResult
import com.example.data.remote.GeminiAssistantClient
import com.example.system.CommandEngine
import com.example.system.DeviceController
import com.example.system.JarvisWakeService
import com.example.system.VoiceBiometricsEngine
import com.example.system.VoiceSpeechManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AssistantRepository(database.noteDao(), database.routineDao())
    val deviceController = DeviceController(application)
    private val geminiClient = GeminiAssistantClient()
    val biometricsEngine = VoiceBiometricsEngine(application)

    private val _uiState = MutableStateFlow(
        AssistantUiState(
            voiceProfile = biometricsEngine.voiceProfile.value,
            messages = listOf(
                ChatMessage(
                    text = "Greetings, ${biometricsEngine.voiceProfile.value.ownerName}. I am J.A.R.V.I.S., your personal AI assistant powered by Gemini. I monitor your device vitals, automate tasks, enforce biometric voice security, and offer real-time live duplex voice conversation.",
                    isUser = false,
                    suggestedActions = listOf(
                        "⚡ Let's talk live",
                        "Turn on flashlight",
                        "Check battery status",
                        "Set volume to 80%",
                        "Test voice match",
                        "System diagnostic",
                        "Good morning routine"
                    )
                )
            )
        )
    )
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    val voiceManager = VoiceSpeechManager(
        context = application,
        onVoiceResult = { spokenText, rms, pcmFeatures ->
            handleVoiceSpoken(spokenText, rms, pcmFeatures)
        },
        onVoiceError = { errorMsg ->
            _uiState.update { it.copy(isListening = false, activeBannerInfo = errorMsg) }
        },
        biometricsEngine = biometricsEngine,
        onPartialSpeech = { partialText ->
            _uiState.update { it.copy(liveInterimSpeech = partialText) }
        }
    )

    init {
        // Collect notes from Room
        viewModelScope.launch {
            repository.allNotes.collect { notes ->
                _uiState.update { it.copy(allNotes = notes) }
            }
        }

        // Collect routines from Room
        viewModelScope.launch {
            repository.allRoutines.collect { routines ->
                _uiState.update { it.copy(allRoutines = routines) }
            }
        }

        // Collect speech state
        viewModelScope.launch {
            voiceManager.isSpeaking.collect { isSpeaking ->
                _uiState.update {
                    it.copy(
                        isSpeaking = isSpeaking,
                        liveStatusText = if (isSpeaking) "Jarvis is speaking..." else if (it.isListening) "Listening to you..." else if (it.isLiveModeActive) "⚡ JARVIS LIVE ONLINE" else "Ready"
                    )
                }
            }
        }
        viewModelScope.launch {
            voiceManager.isListening.collect { isListening ->
                _uiState.update {
                    it.copy(
                        isListening = isListening,
                        liveStatusText = if (it.isSpeaking) "Jarvis is speaking..." else if (isListening) "Listening to you..." else if (it.isLiveModeActive) "⚡ JARVIS LIVE ONLINE" else "Ready"
                    )
                }
            }
        }
        viewModelScope.launch {
            voiceManager.audioRms.collect { rms ->
                _uiState.update { it.copy(audioRms = rms) }
            }
        }
        viewModelScope.launch {
            voiceManager.liveTranscript.collect { transcript ->
                _uiState.update { it.copy(liveTranscript = transcript) }
            }
        }

        // Collect biometrics state
        viewModelScope.launch {
            biometricsEngine.voiceProfile.collect { profile ->
                _uiState.update { it.copy(voiceProfile = profile) }
                voiceManager.setContinuousWakeMode(profile.isAlwaysListeningActive)
            }
        }
        viewModelScope.launch {
            biometricsEngine.lastVerification.collect { verification ->
                _uiState.update { it.copy(lastSpeakerVerification = verification) }
            }
        }
        viewModelScope.launch {
            biometricsEngine.liveMatchScore.collect { score ->
                _uiState.update { it.copy(liveMatchScore = score) }
            }
        }

        refreshDeviceStatus()
        startBackgroundWakeService()
    }

    private fun startBackgroundWakeService() {
        if (_uiState.value.voiceProfile.isAlwaysListeningActive) {
            try {
                JarvisWakeService.startService(getApplication())
                _uiState.update { it.copy(isWakeServiceActive = true) }
            } catch (e: Exception) {}
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
        refreshDeviceStatus()
    }

    fun toggleAutoTts() {
        _uiState.update { it.copy(autoTtsEnabled = !it.autoTtsEnabled) }
    }

    fun refreshDeviceStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            val status = deviceController.getDeviceStatus()
            _uiState.update { it.copy(deviceStatus = status) }
        }
    }

    // --- Live Mode Controls (Gemini Live Duplex Experience) ---

    fun startLiveConversation() {
        _uiState.update {
            it.copy(
                isLiveModeActive = true,
                liveStatusText = "Connecting Live Duplex...",
                isLiveMicMuted = false
            )
        }
        voiceManager.setLiveConversationMode(true)
        val greeting = "Jarvis Live online. I am listening, ${biometricsEngine.voiceProfile.value.ownerName}. How may I help?"
        voiceManager.speak(greeting)
    }

    fun stopLiveConversation() {
        voiceManager.setLiveConversationMode(false)
        voiceManager.stopSpeaking()
        voiceManager.stopListening()
        _uiState.update {
            it.copy(
                isLiveModeActive = false,
                liveStatusText = "Live Session Ended"
            )
        }
    }

    fun toggleLiveMic() {
        val currentMuted = _uiState.value.isLiveMicMuted
        val newMuted = !currentMuted
        _uiState.update { it.copy(isLiveMicMuted = newMuted) }
        if (newMuted) {
            voiceManager.stopListening()
        } else {
            voiceManager.startListening()
        }
    }

    fun interruptLiveSpeech() {
        voiceManager.stopSpeaking()
        if (_uiState.value.isLiveModeActive && !_uiState.value.isLiveMicMuted) {
            voiceManager.startListening()
        }
    }

    fun startVoiceListening() {
        voiceManager.startListening()
    }

    fun stopVoiceListening() {
        voiceManager.stopListening()
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun speakText(text: String) {
        voiceManager.speak(text)
    }

    private fun handleVoiceSpoken(spokenText: String, rms: Float, features: List<Float>) {
        if (_uiState.value.isEnrollingVoice) {
            // Process voice enrollment step
            advanceVoiceEnrollment(spokenText, features)
            return
        }

        // Speaker verification check
        val profile = _uiState.value.voiceProfile
        val sampleFeatures = if (features.isNotEmpty()) features else biometricsEngine.extractFeaturesFromUtterance(spokenText, rms)
        val verification = biometricsEngine.verifySpeaker(sampleFeatures, spokenText)

        if (profile.isVoiceMatchEnforced && !verification.isAuthorized) {
            // Speaker is unauthorized - reject command
            val userMsg = ChatMessage(text = spokenText, isUser = true)
            val rejectMsg = ChatMessage(
                text = "⛔ Voice Mismatch (${(verification.confidence * 100).toInt()}% match).\nJarvis is locked to ${profile.ownerName}'s voice profile and will not execute unauthorized commands.",
                isUser = false,
                actionSuccess = false,
                suggestedActions = listOf("Test voice match", "Train my voice", "Disable voice lock")
            )
            _uiState.update {
                it.copy(
                    messages = it.messages + userMsg + rejectMsg,
                    isProcessing = false
                )
            }
            if (_uiState.value.autoTtsEnabled || _uiState.value.isLiveModeActive) {
                voiceManager.speak("Voice not recognized. Jarvis is locked to ${profile.ownerName}.")
            }
            return
        }

        // Speaker verified -> execute command
        handleUserCommand(spokenText)
    }

    fun handleUserCommand(command: String) {
        if (command.isBlank()) return

        // 1. Add user message
        val userMsg = ChatMessage(
            text = command,
            isUser = true
        )
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isProcessing = true,
                lastExecutedCommand = command
            )
        }

        // 2. Parse command with Jarvis Command Engine
        val parsed = CommandEngine.parseCommand(command)

        viewModelScope.launch {
            var actionSuccess = true
            var assistantResponseText = ""
            var actionDetails: String? = null

            when (parsed.actionType) {
                ActionType.START_LIVE_MODE -> {
                    startLiveConversation()
                    assistantResponseText = "Live conversational duplex mode initiated. Speak freely, sir."
                    actionDetails = "Jarvis Live Mode"
                }

                ActionType.TRAIN_VOICE_PROFILE -> {
                    startVoiceEnrollment()
                    assistantResponseText = "Opening Voice Biometrics enrollment. Please read the calibration phrase out loud to train Jarvis to your unique voice."
                    actionDetails = "Voice Training Started"
                }

                ActionType.TOGGLE_VOICE_MATCH -> {
                    val turnOn = parsed.primaryParam != "OFF"
                    biometricsEngine.setVoiceMatchEnforced(turnOn)
                    assistantResponseText = if (turnOn) {
                        "Voice Lock ENFORCED. Jarvis will now only listen and respond to ${biometricsEngine.voiceProfile.value.ownerName}."
                    } else {
                        "Voice Lock DISABLED. Jarvis will respond to all voices."
                    }
                    actionDetails = "Voice Lock: ${if (turnOn) "ON (Owner Only)" else "OFF"}"
                }

                ActionType.TEST_VOICE_MATCH -> {
                    val score = biometricsEngine.liveMatchScore.value
                    val percent = (score * 100).toInt()
                    assistantResponseText = "Voice match test: $percent% match with registered profile (${biometricsEngine.voiceProfile.value.ownerName}). Status: ${if (score >= biometricsEngine.voiceProfile.value.similarityThreshold) "VERIFIED ✓" else "MISMATCH ✗"}."
                    actionDetails = "Voice Match: $percent%"
                }

                ActionType.TOGGLE_LOCK_SCREEN_WAKE -> {
                    val turnOn = parsed.primaryParam != "OFF"
                    biometricsEngine.setAlwaysListening(turnOn)
                    if (turnOn) {
                        JarvisWakeService.startService(getApplication())
                    } else {
                        JarvisWakeService.stopService(getApplication())
                    }
                    assistantResponseText = if (turnOn) {
                        "Always-Listening and Lock Screen Wake service is now ACTIVE. Say \"Jarvis\" anytime."
                    } else {
                        "Always-Listening background wake service STOPPED."
                    }
                    actionDetails = "Wake Service: ${if (turnOn) "Active" else "Stopped"}"
                }

                ActionType.TOGGLE_FLASHLIGHT -> {
                    val turnOn = when (parsed.primaryParam) {
                        "ON" -> true
                        "OFF" -> false
                        else -> null
                    }
                    actionSuccess = deviceController.toggleFlashlight(turnOn)
                    val stateStr = if (deviceController.isFlashlightActive()) "ON" else "OFF"
                    assistantResponseText = if (actionSuccess) {
                        "Flashlight has been turned $stateStr."
                    } else {
                        "Unable to toggle flashlight on this device."
                    }
                    actionDetails = "Flashlight: $stateStr"
                }

                ActionType.SOS_FLASHLIGHT -> {
                    actionSuccess = deviceController.startSosStrobe(viewModelScope) { isTorch ->
                        _uiState.update {
                            it.copy(deviceStatus = it.deviceStatus.copy(isFlashlightOn = isTorch, isSosActive = true))
                        }
                    }
                    assistantResponseText = "SOS emergency strobe mode is now pulsing."
                    actionDetails = "SOS Strobe Active"
                }

                ActionType.SET_VOLUME -> {
                    val pct = parsed.numericParam
                    actionSuccess = deviceController.setMediaVolumePercent(pct) &&
                            deviceController.setRingVolumePercent(pct)
                    assistantResponseText = "Volume adjusted to $pct%."
                    actionDetails = "Volume: $pct%"
                }

                ActionType.MUTE_SOUND -> {
                    actionSuccess = deviceController.setRingerMode(RingerMode.SILENT) &&
                            deviceController.setMediaVolumePercent(0)
                    assistantResponseText = "Phone is now muted and in Silent mode."
                    actionDetails = "Ringer: Silent (0% Volume)"
                }

                ActionType.UNMUTE_SOUND -> {
                    actionSuccess = deviceController.setRingerMode(RingerMode.NORMAL) &&
                            deviceController.setMediaVolumePercent(70)
                    assistantResponseText = "Sound unmuted. Ringer set to Normal."
                    actionDetails = "Ringer: Normal"
                }

                ActionType.VIBRATE_MODE -> {
                    actionSuccess = deviceController.setRingerMode(RingerMode.VIBRATE)
                    assistantResponseText = "Ringer set to Vibrate mode."
                    actionDetails = "Ringer: Vibrate"
                }

                ActionType.OPEN_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_SETTINGS)
                    assistantResponseText = "Opening Phone Settings."
                    actionDetails = "System Settings"
                }

                ActionType.OPEN_WIFI_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
                    assistantResponseText = "Opening Wi-Fi configuration."
                    actionDetails = "Wi-Fi Settings"
                }

                ActionType.OPEN_BLUETOOTH_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
                    assistantResponseText = "Opening Bluetooth settings."
                    actionDetails = "Bluetooth Settings"
                }

                ActionType.OPEN_DISPLAY_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)
                    assistantResponseText = "Opening Display and Brightness settings."
                    actionDetails = "Display Settings"
                }

                ActionType.OPEN_SOUND_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_SOUND_SETTINGS)
                    assistantResponseText = "Opening Sound & Vibration settings."
                    actionDetails = "Sound Settings"
                }

                ActionType.OPEN_BATTERY_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                    assistantResponseText = "Opening Battery Saver settings."
                    actionDetails = "Battery Settings"
                }

                ActionType.OPEN_LOCATION_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                    assistantResponseText = "Opening Location settings."
                    actionDetails = "Location Settings"
                }

                ActionType.OPEN_AIRPLANE_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                    assistantResponseText = "Opening Airplane Mode settings."
                    actionDetails = "Airplane Mode"
                }

                ActionType.OPEN_DND_SETTINGS -> {
                    actionSuccess = deviceController.openSystemSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    assistantResponseText = "Opening Do Not Disturb access settings."
                    actionDetails = "DND Access"
                }

                ActionType.DIAL_PHONE -> {
                    actionSuccess = deviceController.dialPhoneNumber(parsed.primaryParam)
                    assistantResponseText = "Opening dialer for ${parsed.primaryParam.ifBlank { "phone call" }}."
                    actionDetails = "Dial: ${parsed.primaryParam}"
                }

                ActionType.SEND_SMS -> {
                    actionSuccess = deviceController.sendSms(parsed.primaryParam, parsed.secondaryParam)
                    assistantResponseText = "Preparing SMS to ${parsed.primaryParam}: \"${parsed.secondaryParam}\"."
                    actionDetails = "SMS: ${parsed.primaryParam}"
                }

                ActionType.SEND_EMAIL -> {
                    actionSuccess = deviceController.sendEmail(parsed.primaryParam, "Jarvis Assistant Note", parsed.secondaryParam)
                    assistantResponseText = "Opening email composer."
                    actionDetails = "Email Composer"
                }

                ActionType.SET_ALARM -> {
                    val hour = parsed.numericParam
                    val minute = parsed.secondaryParam.toIntOrNull() ?: 0
                    actionSuccess = deviceController.setAlarm(hour, minute, "Jarvis Assistant Alarm")
                    assistantResponseText = "Alarm scheduled for ${parsed.primaryParam}."
                    actionDetails = "Alarm: ${parsed.primaryParam}"
                }

                ActionType.SET_TIMER -> {
                    val seconds = parsed.numericParam
                    actionSuccess = deviceController.setTimer(seconds, "Jarvis Assistant Timer")
                    val mins = seconds / 60
                    val secs = seconds % 60
                    assistantResponseText = "Timer set for ${if (mins > 0) "$mins min " else ""}${if (secs > 0) "$secs sec" else ""}."
                    actionDetails = "Timer: ${seconds}s"
                }

                ActionType.OPEN_CAMERA -> {
                    actionSuccess = deviceController.openCamera()
                    assistantResponseText = "Opening device Camera."
                    actionDetails = "Camera"
                }

                ActionType.OPEN_GALLERY -> {
                    actionSuccess = deviceController.openGallery()
                    assistantResponseText = "Opening photo Gallery."
                    actionDetails = "Gallery"
                }

                ActionType.OPEN_MAPS_NAVIGATE -> {
                    actionSuccess = deviceController.openMaps(parsed.primaryParam)
                    assistantResponseText = "Opening navigation for ${parsed.primaryParam.ifBlank { "directions" }}."
                    actionDetails = "Navigation: ${parsed.primaryParam}"
                }

                ActionType.WEB_SEARCH -> {
                    actionSuccess = deviceController.performWebSearch(parsed.primaryParam)
                    assistantResponseText = "Searching web for: \"${parsed.primaryParam}\"."
                    actionDetails = "Search: ${parsed.primaryParam}"
                }

                ActionType.OPEN_APP -> {
                    actionSuccess = deviceController.launchAppByName(parsed.primaryParam)
                    assistantResponseText = if (actionSuccess) {
                        "Opening ${parsed.primaryParam}."
                    } else {
                        "Could not locate app \"${parsed.primaryParam}\". Searching Google Play or web..."
                    }
                    if (!actionSuccess) {
                        deviceController.performWebSearch(parsed.primaryParam)
                    }
                    actionDetails = "App: ${parsed.primaryParam}"
                }

                ActionType.CREATE_NOTE -> {
                    val noteText = parsed.primaryParam.ifBlank { "Quick reminder" }
                    val newNote = QuickNote(
                        title = if (noteText.length > 25) noteText.take(25) + "..." else noteText,
                        content = noteText,
                        category = "Reminder"
                    )
                    repository.insertNote(newNote)
                    assistantResponseText = "Saved reminder: \"$noteText\"."
                    actionDetails = "Saved to Notes & Reminders"
                }

                ActionType.LIST_NOTES -> {
                    val currentNotes = _uiState.value.allNotes
                    assistantResponseText = if (currentNotes.isEmpty()) {
                        "You currently have no saved notes or reminders. Say 'Take note [your text]' to create one!"
                    } else {
                        "You have ${currentNotes.size} saved items:\n" +
                                currentNotes.take(4).joinToString("\n") { "• ${it.title}" }
                    }
                    actionDetails = "${currentNotes.size} Saved Notes"
                }

                ActionType.BATTERY_STATUS -> {
                    val status = deviceController.getDeviceStatus()
                    assistantResponseText = "Battery is at ${status.batteryPercentage}% (${if (status.isCharging) "Charging" else "Discharging"}). Health is ${status.batteryHealth}, Temperature is ${status.batteryTemperature}°C."
                    actionDetails = "Battery: ${status.batteryPercentage}%"
                }

                ActionType.SYSTEM_DIAGNOSTIC -> {
                    val status = deviceController.getDeviceStatus()
                    assistantResponseText = "Jarvis Diagnostic Report:\n" +
                            "• Model: ${status.deviceModel}\n" +
                            "• OS: ${status.androidVersion}\n" +
                            "• Battery: ${status.batteryPercentage}%\n" +
                            "• Free Storage: ${status.freeStorageGB} GB / ${status.totalStorageGB} GB\n" +
                            "• Connectivity: ${if (status.isConnectedToNetwork) "Connected" else "Offline"}\n" +
                            "• Voice Biometric Lock: ${if (_uiState.value.voiceProfile.isVoiceMatchEnforced) "ACTIVE (${_uiState.value.voiceProfile.ownerName})" else "OFF"}\n" +
                            "• Ringer Mode: ${status.ringerMode.name}"
                    actionDetails = "Diagnostic Completed"
                }

                ActionType.EXECUTE_ROUTINE -> {
                    executeRoutineByName(parsed.primaryParam)
                    assistantResponseText = "Executing routine: ${parsed.primaryParam}."
                    actionDetails = "Routine: ${parsed.primaryParam}"
                }

                ActionType.CALL_CONTACT -> {
                    actionSuccess = deviceController.dialPhoneNumber(parsed.primaryParam)
                    assistantResponseText = "Opening phone dialer for ${parsed.primaryParam}."
                    actionDetails = "Call: ${parsed.primaryParam}"
                }

                ActionType.OPEN_CALCULATOR -> {
                    actionSuccess = deviceController.openCalculator()
                    assistantResponseText = "Opening Calculator."
                    actionDetails = "Calculator"
                }

                ActionType.OPEN_CALENDAR -> {
                    actionSuccess = deviceController.openCalendar()
                    assistantResponseText = "Opening Calendar."
                    actionDetails = "Calendar"
                }

                ActionType.OPEN_CLOCK -> {
                    actionSuccess = deviceController.openClock()
                    assistantResponseText = "Opening Clock."
                    actionDetails = "Clock"
                }

                ActionType.CLEAR_COMPLETED_NOTES -> {
                    repository.clearCompletedNotes()
                    assistantResponseText = "Cleared all completed notes and tasks."
                    actionDetails = "Cleared Completed Notes"
                }

                ActionType.GENERAL_QUERY -> {
                    if (parsed.primaryParam.startsWith("I am J.A.R.V.I.S.") || parsed.primaryParam.startsWith("At your service")) {
                        assistantResponseText = parsed.primaryParam
                    } else {
                        val history = _uiState.value.messages.map { it.text to it.isUser }
                        assistantResponseText = geminiClient.queryGemini(command, history)
                    }
                }
            }

            refreshDeviceStatus()

            val assistantMsg = ChatMessage(
                text = assistantResponseText,
                isUser = false,
                actionType = parsed.actionType,
                actionDetails = actionDetails,
                actionSuccess = actionSuccess,
                suggestedActions = parsed.followUps
            )

            _uiState.update {
                it.copy(
                    messages = it.messages + assistantMsg,
                    isProcessing = false
                )
            }

            if ((_uiState.value.autoTtsEnabled || _uiState.value.isLiveModeActive) && assistantResponseText.isNotBlank()) {
                voiceManager.speak(assistantResponseText)
            }
        }
    }

    // --- Voice Biometrics Calibration / Enrollment ---

    fun startVoiceEnrollment() {
        _uiState.update { it.copy(isEnrollingVoice = true, enrollmentStep = 1, selectedTab = 2) }
        voiceManager.speak("Voice calibration sample 1. Please speak the phrase shown on screen.")
    }

    fun advanceVoiceEnrollment(spokenText: String, features: List<Float>) {
        val currentStep = _uiState.value.enrollmentStep
        val extracted = if (features.isNotEmpty()) features else biometricsEngine.extractFeaturesFromUtterance(spokenText, 0.7f)
        val updated = biometricsEngine.addEnrollmentSample(extracted, currentStep)

        if (currentStep >= 3) {
            _uiState.update { it.copy(isEnrollingVoice = false, enrollmentStep = 0, voiceProfile = updated) }
            voiceManager.speak("Voice calibration complete! Jarvis is now locked to your voice.")
        } else {
            val nextStep = currentStep + 1
            _uiState.update { it.copy(enrollmentStep = nextStep, voiceProfile = updated) }
            voiceManager.speak("Sample $currentStep captured. Now speak phrase number $nextStep.")
        }
    }

    fun cancelVoiceEnrollment() {
        _uiState.update { it.copy(isEnrollingVoice = false, enrollmentStep = 0) }
    }

    fun toggleVoiceMatchEnforcement(enabled: Boolean) {
        biometricsEngine.setVoiceMatchEnforced(enabled)
    }

    fun setBiometricSensitivity(threshold: Float) {
        biometricsEngine.setSimilarityThreshold(threshold)
    }

    fun toggleAlwaysListeningService(enabled: Boolean) {
        biometricsEngine.setAlwaysListening(enabled)
        if (enabled) {
            JarvisWakeService.startService(getApplication())
            voiceManager.setContinuousWakeMode(true)
        } else {
            JarvisWakeService.stopService(getApplication())
            voiceManager.setContinuousWakeMode(false)
        }
    }

    fun toggleLockScreenWake(enabled: Boolean) {
        biometricsEngine.setLockScreenWake(enabled)
    }

    fun setOwnerName(name: String) {
        biometricsEngine.setOwnerName(name)
    }

    fun resetVoiceProfile() {
        biometricsEngine.resetVoiceProfile()
    }

    fun testSpeakerVoiceMatch() {
        voiceManager.startListening()
    }

    // --- Routine Execution ---

    fun executeRoutine(routine: Routine) {
        viewModelScope.launch {
            repository.recordRoutineExecution(routine.id, System.currentTimeMillis())
            val actions = routine.actionsJson.split(",")
            val executionSteps = mutableListOf<String>()

            for (action in actions) {
                val trimmedAction = action.trim()
                if (trimmedAction.startsWith("BATTERY_STATUS")) {
                    val status = deviceController.getDeviceStatus()
                    executionSteps.add("Battery: ${status.batteryPercentage}%")
                } else if (trimmedAction.startsWith("LIST_NOTES")) {
                    val count = repository.getPendingNotesCount()
                    executionSteps.add("$count unread tasks")
                } else if (trimmedAction.startsWith("SET_VOLUME")) {
                    val pct = trimmedAction.substringAfter(":", "80").toIntOrNull() ?: 80
                    deviceController.setMediaVolumePercent(pct)
                    deviceController.setRingVolumePercent(pct)
                    executionSteps.add("Volume set to $pct%")
                } else if (trimmedAction.startsWith("MUTE_SOUND")) {
                    deviceController.setRingerMode(RingerMode.SILENT)
                    executionSteps.add("Muted sound")
                } else if (trimmedAction.startsWith("VIBRATE_MODE")) {
                    deviceController.setRingerMode(RingerMode.VIBRATE)
                    executionSteps.add("Vibrate enabled")
                } else if (trimmedAction.startsWith("TOGGLE_FLASHLIGHT")) {
                    val state = trimmedAction.substringAfter(":", "OFF")
                    deviceController.toggleFlashlight(state == "ON")
                    executionSteps.add("Flashlight $state")
                } else if (trimmedAction.startsWith("SOS_FLASHLIGHT")) {
                    deviceController.startSosStrobe(viewModelScope)
                    executionSteps.add("SOS Strobe active")
                } else if (trimmedAction.startsWith("SET_ALARM")) {
                    val timeStr = trimmedAction.substringAfter(":", "07:00")
                    val h = timeStr.substringBefore(":").toIntOrNull() ?: 7
                    val m = timeStr.substringAfter(":").toIntOrNull() ?: 0
                    deviceController.setAlarm(h, m, "Jarvis Routine Alarm")
                    executionSteps.add("Alarm scheduled for $timeStr")
                } else if (trimmedAction.startsWith("OPEN_MAPS_NAVIGATE")) {
                    deviceController.openMaps("")
                    executionSteps.add("Maps launched")
                } else if (trimmedAction.startsWith("OPEN_DND_SETTINGS")) {
                    deviceController.openSystemSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    executionSteps.add("DND opened")
                } else if (trimmedAction.startsWith("DIAL_PHONE")) {
                    val num = trimmedAction.substringAfter(":", "911")
                    deviceController.dialPhoneNumber(num)
                    executionSteps.add("Dialing $num")
                }
                delay(150)
            }

            refreshDeviceStatus()

            val summary = "Completed Routine \"${routine.title}\":\n" + executionSteps.joinToString("\n") { "✓ $it" }
            val assistantMsg = ChatMessage(
                text = summary,
                isUser = false,
                actionType = ActionType.EXECUTE_ROUTINE,
                actionDetails = routine.title,
                actionSuccess = true,
                suggestedActions = listOf("Check battery", "Show notes", "Turn off flashlight")
            )

            _uiState.update {
                it.copy(
                    messages = it.messages + assistantMsg,
                    isProcessing = false
                )
            }

            if (_uiState.value.autoTtsEnabled || _uiState.value.isLiveModeActive) {
                voiceManager.speak("Executed routine: ${routine.title}.")
            }
        }
    }

    private fun executeRoutineByName(name: String) {
        val routine = _uiState.value.allRoutines.find { it.title.contains(name, ignoreCase = true) || it.triggerPhrase.contains(name, ignoreCase = true) }
        if (routine != null) {
            executeRoutine(routine)
        } else {
            deviceController.toggleFlashlight(false)
            refreshDeviceStatus()
        }
    }

    // --- Note CRUD Operations ---

    fun addNote(title: String, content: String, category: String = "Assistant") {
        viewModelScope.launch {
            repository.insertNote(
                QuickNote(
                    title = title.ifBlank { "Quick Note" },
                    content = content.ifBlank { title },
                    category = category
                )
            )
        }
    }

    fun toggleNoteCompletion(note: QuickNote) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isCompleted = !note.isCompleted))
        }
    }

    fun toggleNotePin(note: QuickNote) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(note: QuickNote) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun clearCompletedNotes() {
        viewModelScope.launch {
            repository.clearCompletedNotes()
        }
    }

    // --- Routine CRUD Operations ---

    fun addCustomRoutine(title: String, trigger: String, description: String, actionsJson: String) {
        viewModelScope.launch {
            repository.insertRoutine(
                Routine(
                    title = title,
                    triggerPhrase = trigger,
                    description = description,
                    actionsJson = actionsJson,
                    iconName = "auto_awesome"
                )
            )
        }
    }

    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch {
            repository.deleteRoutine(routine)
        }
    }

    fun clearChat() {
        voiceManager.stopSpeaking()
        _uiState.update {
            it.copy(
                messages = listOf(
                    ChatMessage(
                        text = "Chat history cleared. Jarvis is online and ready for your command.",
                        isUser = false,
                        suggestedActions = listOf("⚡ Let's talk live", "Turn on flashlight", "Battery status", "Good morning", "Test voice match")
                    )
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.destroy()
        deviceController.stopSosStrobe()
    }
}

