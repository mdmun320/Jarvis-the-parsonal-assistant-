package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.system.VoiceBiometricsEngine
import com.example.ui.AssistantUiState
import com.example.ui.components.AssistantOrb
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekBlue
import com.example.ui.theme.SleekBlueLight
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekPurple
import com.example.ui.theme.SleekRed
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceElevated
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary

@Composable
fun VoiceLockScreen(
    uiState: AssistantUiState,
    onToggleVoiceMatch: (Boolean) -> Unit,
    onSetThreshold: (Float) -> Unit,
    onToggleAlwaysListen: (Boolean) -> Unit,
    onToggleLockScreenWake: (Boolean) -> Unit,
    onStartEnrollment: () -> Unit,
    onCancelEnrollment: () -> Unit,
    onTestVoiceMatch: () -> Unit,
    onResetProfile: () -> Unit,
    onUpdateOwnerName: (String) -> Unit,
    onSelectVoicePersona: (com.example.data.model.JarvisVoicePersona) -> Unit = {},
    onSetCustomVoiceParams: (Float, Float) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var tempOwnerName by remember { mutableStateOf(uiState.voiceProfile.ownerName) }
    val profile = uiState.voiceProfile

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(horizontal = 16.dp)
    ) {
        // --- Header ---
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "VOICE BIOMETRICS & AI PERSONA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        color = SleekTextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Iron Man AI & Voice Lock",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (profile.isVoiceMatchEnforced) Color(0xFFEFF6FF) else Color(0xFFF3F4F6),
                    border = BorderStroke(1.dp, if (profile.isVoiceMatchEnforced) Color(0xFFBFDBFE) else SleekBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (profile.isVoiceMatchEnforced) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Lock Status",
                            tint = if (profile.isVoiceMatchEnforced) SleekBlue else SleekTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (profile.isVoiceMatchEnforced) "LOCKED TO OWNER" else "OPEN ACCESS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (profile.isVoiceMatchEnforced) SleekBlue else SleekTextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- Voice Persona Selector Card (Jarvis vs Friday) ---
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = "Voice Persona",
                            tint = SleekBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "AI Voice Persona (Tony Stark AIs)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Choose your active AI companion. Jarvis uses Paul Bettany's British butler tone, while Friday uses Kerry Condon's Irish tactical suit AI voice.",
                        fontSize = 12.sp,
                        color = SleekTextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Persona Options Grid
                    com.example.data.model.JarvisVoicePersona.values().forEach { persona ->
                        val isSelected = uiState.voicePersona == persona
                        Surface(
                            onClick = { onSelectVoicePersona(persona) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) Color(0xFFEFF6FF) else SleekSurfaceElevated,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) SleekBlue else SleekBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("persona_option_${persona.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = persona.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) SleekBlue else SleekTextPrimary
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) SleekBlue else Color(0xFFF3F4F6)
                                        ) {
                                            Text(
                                                text = persona.aiIdentity,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else SleekTextSecondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = persona.description,
                                        fontSize = 11.sp,
                                        color = SleekTextSecondary
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = SleekBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- Active Voice Calibration Modal / Banner ---
        if (uiState.isEnrollingVoice) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    border = BorderStroke(1.5.dp, SleekBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("voice_enrollment_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = "Recording Voice",
                                tint = SleekBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Voice Calibration • Step ${uiState.enrollmentStep} of 3",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekBlue
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Please speak this phrase clearly into the microphone:",
                            fontSize = 13.sp,
                            color = SleekTextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val promptText = VoiceBiometricsEngine.CALIBRATION_PROMPTS.getOrElse(uiState.enrollmentStep - 1) {
                            "\"Hey Jarvis, turn on flashlight\""
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = promptText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontStyle = FontStyle.Italic,
                                color = SleekTextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Orb in listening mode
                        AssistantOrb(
                            isListening = uiState.isListening,
                            isSpeaking = uiState.isSpeaking,
                            isProcessing = false,
                            audioRms = uiState.audioRms,
                            onClick = onTestVoiceMatch,
                            size = 100.dp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onCancelEnrollment) {
                                Text("Cancel", color = SleekRed)
                            }
                            Button(
                                onClick = onTestVoiceMatch,
                                colors = ButtonDefaults.buttonColors(containerColor = SleekBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (uiState.isListening) "Listening..." else "Record Sample")
                            }
                        }
                    }
                }
            }
        }

        // --- Main Biometric Security Card ---
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Owner Profile Info Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(SleekBlueLight, SleekIndigo))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Owner",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = profile.ownerName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SleekTextPrimary
                                )
                                Text(
                                    text = if (profile.isEnrolled) "Voice Profile Calibrated (${profile.enrolledSamplesCount} samples)" else "Voice not yet calibrated",
                                    fontSize = 12.sp,
                                    color = if (profile.isEnrolled) SleekGreen else SleekTextSecondary
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                tempOwnerName = profile.ownerName
                                showNameDialog = true
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .background(SleekSurfaceElevated, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Edit Name",
                                tint = SleekTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Voice Match Enforcement Toggle
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SleekSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Enforce Voice Match (Owner Only)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SleekTextPrimary
                                )
                                Text(
                                    text = "Jarvis ignores other people's voices and only responds to you.",
                                    fontSize = 12.sp,
                                    color = SleekTextSecondary,
                                    lineHeight = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = profile.isVoiceMatchEnforced,
                                onCheckedChange = onToggleVoiceMatch,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = SleekBlue
                                ),
                                modifier = Modifier.testTag("toggle_voice_match_switch")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Calibration Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartEnrollment,
                            colors = ButtonDefaults.buttonColors(containerColor = SleekBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("train_voice_button")
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Calibrate Voice", fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = onResetProfile,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SleekBorder),
                            modifier = Modifier.testTag("reset_voice_button")
                        ) {
                            Text("Reset", color = SleekTextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- Live Voice Verification & Matching Test Card ---
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = "Match Score",
                                tint = SleekIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Live Voice Verification Tester",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekTextPrimary
                            )
                        }

                        Button(
                            onClick = onTestVoiceMatch,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.isListening) SleekRed else SleekIndigo
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("test_voice_meter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (uiState.isListening) "Listening..." else "Test Voice", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val score = (uiState.liveMatchScore * 100).toInt().coerceIn(0, 100)
                    val isVerified = uiState.liveMatchScore >= profile.similarityThreshold

                    // Progress bar matching score
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Acoustic Similarity Match:",
                                fontSize = 13.sp,
                                color = SleekTextSecondary
                            )
                            Text(
                                text = "$score%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isVerified) SleekGreen else SleekRed
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { uiState.liveMatchScore.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isVerified) SleekGreen else SleekRed,
                            trackColor = SleekSurfaceElevated
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Verification outcome badge
                    uiState.lastSpeakerVerification?.let { result ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (result.isAuthorized) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                            border = BorderStroke(1.dp, if (result.isAuthorized) Color(0xFFA7F3D0) else Color(0xFFFECACA)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (result.isAuthorized) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (result.isAuthorized) SleekGreen else SleekRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = result.message,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (result.isAuthorized) Color(0xFF065F46) else Color(0xFF991B1B)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Strictness Threshold Slider
                    Text(
                        text = "Biometric Match Strictness: ${(profile.similarityThreshold * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SleekTextPrimary
                    )
                    Slider(
                        value = profile.similarityThreshold,
                        onValueChange = onSetThreshold,
                        valueRange = 0.45f..0.90f,
                        colors = SliderDefaults.colors(
                            thumbColor = SleekIndigo,
                            activeTrackColor = SleekIndigo,
                            inactiveTrackColor = SleekBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Relaxed (45%)", fontSize = 11.sp, color = SleekTextSecondary)
                        Text("Balanced (65%)", fontSize = 11.sp, color = SleekTextSecondary)
                        Text("High Security (90%)", fontSize = 11.sp, color = SleekTextSecondary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- Always-Listening & Lock Screen Wake Service ---
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenLockPortrait,
                            contentDescription = "Lock Screen Wake",
                            tint = SleekPurple,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Always-Listening & Lock Screen",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Always Listen Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Always-Listening Background Wake",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SleekTextPrimary
                            )
                            Text(
                                text = "Runs continuous hotword detection for \"Jarvis\" in the background.",
                                fontSize = 12.sp,
                                color = SleekTextSecondary
                            )
                        }
                        Switch(
                            checked = profile.isAlwaysListeningActive,
                            onCheckedChange = onToggleAlwaysListen,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SleekPurple
                            ),
                            modifier = Modifier.testTag("toggle_always_listen_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Lock Screen Wake Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Listen & Wake When Locked",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SleekTextPrimary
                            )
                            Text(
                                text = "Turns on display and executes commands even while your phone is locked.",
                                fontSize = 12.sp,
                                color = SleekTextSecondary
                            )
                        }
                        Switch(
                            checked = profile.lockScreenWakeEnabled,
                            onCheckedChange = onToggleLockScreenWake,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SleekPurple
                            ),
                            modifier = Modifier.testTag("toggle_lock_screen_wake_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Notification status indicator
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFAF5FF),
                        border = BorderStroke(1.dp, Color(0xFFE9D5FF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = SleekPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (profile.isAlwaysListeningActive)
                                    "Foreground service active: Monitoring \"Jarvis\" continuously."
                                else
                                    "Foreground service stopped.",
                                fontSize = 12.sp,
                                color = SleekPurple
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Name Edit Dialog
    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Owner Name", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempOwnerName,
                    onValueChange = { tempOwnerName = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateOwnerName(tempOwnerName)
                        showNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SleekBlue)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
