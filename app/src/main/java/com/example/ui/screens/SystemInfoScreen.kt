package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsPhone
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceStatus
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekBlue
import com.example.ui.theme.SleekBlueDark
import com.example.ui.theme.SleekBlueLight
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekBorderLight
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekPillBg
import com.example.ui.theme.SleekPillBorder
import com.example.ui.theme.SleekPillText
import com.example.ui.theme.SleekPurple
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceElevated
import com.example.ui.theme.SleekTextBody
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import com.example.ui.theme.SleekTextTertiary

@Composable
fun SystemInfoScreen(
    deviceStatus: DeviceStatus,
    modifier: Modifier = Modifier
) {
    val commandsCheatSheet = listOf(
        "🌍 Multilingual Talk & Live Voice (Bengali, Hindi, English)" to listOf(
            "\"Speak in Bengali\" / \"বাংলায় কথা বলো\"",
            "\"Speak in Hindi\" / \"हिंदी में बात करो\"",
            "\"Speak in English\" / \"Switch to English\"",
            "\"Change voice to Friday\" (Female voice)",
            "\"Change voice to Cyber\" (Deep titan voice)",
            "\"Change voice to Jarvis Classic\""
        ),
        "💻 Software & Hardware Coding (All Languages)" to listOf(
            "\"Write STM32 GPIO toggle code in C using HAL\"",
            "\"Write Python async script with error handling\"",
            "\"Create modern JavaScript fetch module with debounce\"",
            "\"Explain and debug this code snippet\"",
            "\"Write Kotlin Jetpack Compose UI component\"",
            "\"Generate SQL schema and queries for user auth\""
        ),
        "⚡ Gemini Live Mode (Continuous Duplex)" to listOf(
            "\"Jarvis, let's talk live\" or \"Start live mode\"",
            "Continuous real-time conversation just like Gemini Live",
            "Interrupt anytime by speaking over responses",
            "Audio-reactive waveform visualizer & instant replies"
        ),
        "🎙️ Wake Word & Voice Security" to listOf(
            "\"Jarvis\" or \"Hey Jarvis\" (Hotword)",
            "\"Jarvis, turn on flashlight\"",
            "\"Train my voice\" (3-Step acoustic calibration)",
            "\"Test voice match\" (Speaker verification meter)",
            "\"Enforce voice lock\" / \"Disable voice lock\""
        ),
        "📱 Locked & Unlocked Execution" to listOf(
            "Always-Listening Wake Service (Foreground Service)",
            "Auto Turn-On Screen & Dismiss Keyguard",
            "Hardware commands execute directly on lock screen"
        ),
        "🔦 Flashlight & Lighting" to listOf(
            "\"Jarvis, turn on flashlight\" or \"Flashlight on\"",
            "\"Turn off flashlight\" or \"Flashlight off\"",
            "\"SOS\" or \"Emergency strobe light\""
        ),
        "🔊 Audio, Volume & Modes" to listOf(
            "\"Set volume to 80%\" (0% to 100%)",
            "\"Mute\" or \"Silent mode\"",
            "\"Vibrate mode\" or \"Vibration mode\"",
            "\"Unmute\" or \"Normal mode\""
        ),
        "⏰ Alarms, Timers & Scheduling" to listOf(
            "\"Set alarm for 7:30 AM\"",
            "\"Set timer for 10 minutes\"",
            "\"Wake me up at 6:00 AM\""
        ),
        "📞 Calls, Messaging & Apps" to listOf(
            "\"Call 555-1234\" or \"Dial [contact]\"",
            "\"Send SMS to 555-1234 saying Hello\"",
            "\"Open Camera\", \"Open Gallery\"",
            "\"Open [App Name]\" (e.g. YouTube, Maps)"
        ),
        "📝 Notes, Reminders & AI" to listOf(
            "\"Take note Buy almond milk\"",
            "\"Remember that my parking spot is 4B\"",
            "\"Show my notes\" or \"List reminders\"",
            "\"Good morning routine\" / \"Bedtime routine\"",
            "Ask any question (Gemini 2.5 Flash AI)"
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Identity Header
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("system_info_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(Brush.linearGradient(listOf(SleekBlueLight, SleekIndigo, SleekPurple)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Jarvis",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Jarvis Personal AI Assistant",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Biometric Voice Lock & Gemini Live Audio Duplex",
                            fontSize = 12.sp,
                            color = SleekBlueDark
                        )
                        Text(
                            text = "Always-Listening Hotword • Owner Biometric Filter",
                            fontSize = 11.sp,
                            color = SleekTextTertiary
                        )
                    }
                }
            }
        }

        // Voice Command Manual & Cheatsheet
        item {
            Text(
                text = "Voice Commands Manual",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SleekTextPrimary
            )
        }

        items(commandsCheatSheet.size) { index ->
            val (category, commands) = commandsCheatSheet[index]
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = category,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekBlueDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    commands.forEach { cmd ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Text("•", color = SleekBlue, fontSize = 14.sp, modifier = Modifier.padding(end = 8.dp))
                            Text(
                                text = cmd,
                                fontSize = 13.sp,
                                color = SleekTextBody,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // Architecture & Privacy Badges
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurfaceElevated),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Privacy",
                            tint = SleekGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Acoustic Biometric Security",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Voice biometrics run on-device: incoming speech spectral features and pitch fundamental harmonics are matched against your saved voiceprint. Unauthorized voices are rejected so only the owner can trigger Jarvis.",
                        fontSize = 12.sp,
                        color = SleekTextSecondary,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
