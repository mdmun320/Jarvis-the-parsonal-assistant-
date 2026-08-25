package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.AssistantViewModel
import com.example.ui.screens.AssistantMainScreen
import com.example.ui.screens.DeviceHubScreen
import com.example.ui.screens.NotesRemindersScreen
import com.example.ui.screens.RoutinesScreen
import com.example.ui.screens.SystemInfoScreen
import com.example.ui.screens.VoiceLockScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekBlueDark
import com.example.ui.theme.SleekNavBackground
import com.example.ui.theme.SleekTextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: AssistantViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permissions
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Enable locked screen waking & display turn-on
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        requestInitialPermissions()
        handleIntent(intent)

        setContent {
            MyApplicationTheme {
                AssistantApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val wakeCommand = intent?.getStringExtra("WAKE_COMMAND")
        if (!wakeCommand.isNullOrBlank()) {
            viewModel.handleUserCommand(wakeCommand)
        }
    }

    private fun requestInitialPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val ungranted = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (ungranted.isNotEmpty()) {
            requestPermissionLauncher.launch(ungranted.toTypedArray())
        }
    }
}

data class NavItem(
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun AssistantApp(viewModel: AssistantViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    val navItems = listOf(
        NavItem("Assistant", Icons.Default.SmartToy, "nav_assistant"),
        NavItem("Controls", Icons.Default.DevicesOther, "nav_controls"),
        NavItem("Voice Lock", Icons.Default.Fingerprint, "nav_voice_lock"),
        NavItem("Routines", Icons.Default.Bolt, "nav_routines"),
        NavItem("Notes", Icons.Default.EditNote, "nav_notes"),
        NavItem("Manual", Icons.Default.Info, "nav_manual")
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SleekBackground,
        bottomBar = {
            NavigationBar(
                containerColor = SleekNavBackground,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("main_navigation_bar")
            ) {
                navItems.forEachIndexed { index, item ->
                    val isSelected = uiState.selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(index) },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                fontSize = 10.sp,
                                maxLines = 1,
                                fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SleekBlueDark,
                            selectedTextColor = SleekBlueDark,
                            indicatorColor = Color(0xFFBFDBFE),
                            unselectedIconColor = SleekTextSecondary,
                            unselectedTextColor = SleekTextSecondary
                        ),
                        modifier = Modifier.testTag(item.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.selectedTab) {
                0 -> AssistantMainScreen(
                    uiState = uiState,
                    onSendCommand = { viewModel.handleUserCommand(it) },
                    onStartListening = { viewModel.startVoiceListening() },
                    onStopListening = { viewModel.stopVoiceListening() },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onSpeakText = { viewModel.speakText(it) },
                    onToggleAutoTts = { viewModel.toggleAutoTts() },
                    onClearChat = { viewModel.clearChat() },
                    onNavigateToVoiceLock = { viewModel.selectTab(2) },
                    onStartLive = { viewModel.startLiveConversation() },
                    onStopLive = { viewModel.stopLiveConversation() },
                    onToggleLiveMic = { viewModel.toggleLiveMic() },
                    onInterruptLiveSpeech = { viewModel.interruptLiveSpeech() },
                    onSelectLanguage = { viewModel.setLanguage(it) },
                    onSelectVoicePersona = { viewModel.setVoicePersona(it) },
                    audioRmsProducer = { viewModel.audioRmsFlow.value }
                )
                1 -> DeviceHubScreen(
                    deviceStatus = uiState.deviceStatus,
                    onToggleFlashlight = { viewModel.deviceController.toggleFlashlight(it); viewModel.refreshDeviceStatus() },
                    onToggleSos = {
                        if (uiState.deviceStatus.isSosActive) {
                            viewModel.deviceController.stopSosStrobe()
                        } else {
                            viewModel.handleUserCommand("SOS")
                        }
                        viewModel.refreshDeviceStatus()
                    },
                    onSetVolume = {
                        viewModel.deviceController.setMediaVolumePercent(it)
                        viewModel.refreshDeviceStatus()
                    },
                    onSetRingerMode = {
                        viewModel.deviceController.setRingerMode(it)
                        viewModel.refreshDeviceStatus()
                    },
                    onOpenSetting = {
                        viewModel.deviceController.openSystemSettings(it)
                    },
                    onExecuteAction = {
                        viewModel.handleUserCommand(it)
                    },
                    onRefresh = { viewModel.refreshDeviceStatus() }
                )
                2 -> VoiceLockScreen(
                    uiState = uiState,
                    onToggleVoiceMatch = { viewModel.toggleVoiceMatchEnforcement(it) },
                    onSetThreshold = { viewModel.setBiometricSensitivity(it) },
                    onToggleAlwaysListen = { viewModel.toggleAlwaysListeningService(it) },
                    onToggleLockScreenWake = { viewModel.toggleLockScreenWake(it) },
                    onStartEnrollment = { viewModel.startVoiceEnrollment() },
                    onCancelEnrollment = { viewModel.cancelVoiceEnrollment() },
                    onTestVoiceMatch = { viewModel.testSpeakerVoiceMatch() },
                    onResetProfile = { viewModel.resetVoiceProfile() },
                    onUpdateOwnerName = { viewModel.setOwnerName(it) },
                    onSelectVoicePersona = { viewModel.setVoicePersona(it) },
                    onSetCustomVoiceParams = { pitch, rate -> viewModel.setCustomVoiceParameters(pitch, rate) }
                )
                3 -> RoutinesScreen(
                    routines = uiState.allRoutines,
                    onExecuteRoutine = { viewModel.executeRoutine(it) },
                    onDeleteRoutine = { viewModel.deleteRoutine(it) },
                    onAddRoutine = { title, trigger, desc, actions ->
                        viewModel.addCustomRoutine(title, trigger, desc, actions)
                    }
                )
                4 -> NotesRemindersScreen(
                    notes = uiState.allNotes,
                    onAddNote = { title, content, cat -> viewModel.addNote(title, content, cat) },
                    onToggleCompletion = { viewModel.toggleNoteCompletion(it) },
                    onTogglePin = { viewModel.toggleNotePin(it) },
                    onDeleteNote = { viewModel.deleteNote(it) },
                    onClearCompleted = { viewModel.clearCompletedNotes() }
                )
                5 -> SystemInfoScreen(
                    deviceStatus = uiState.deviceStatus
                )
            }
        }
    }
}
