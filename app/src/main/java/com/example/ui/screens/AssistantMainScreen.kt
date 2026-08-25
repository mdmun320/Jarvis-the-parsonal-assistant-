package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.ui.AssistantUiState
import com.example.ui.components.AssistantOrb
import com.example.ui.components.ChatMessageItem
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
import com.example.ui.theme.SleekRed
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceElevated
import com.example.ui.theme.SleekTextBody
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import com.example.ui.theme.SleekTextTertiary

@Composable
fun AssistantMainScreen(
    uiState: AssistantUiState,
    onSendCommand: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeakText: (String) -> Unit,
    onToggleAutoTts: () -> Unit,
    onClearChat: () -> Unit,
    onNavigateToVoiceLock: () -> Unit = {},
    onStartLive: () -> Unit = {},
    onStopLive: () -> Unit = {},
    onToggleLiveMic: () -> Unit = {},
    onInterruptLiveSpeech: () -> Unit = {},
    onSelectLanguage: (com.example.data.model.SupportedLanguage) -> Unit = {},
    onSelectVoicePersona: (com.example.data.model.JarvisVoicePersona) -> Unit = {},
    audioRmsProducer: (() -> Float)? = null,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Scroll to bottom when new messages arrive
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    val quickCommands = remember {
        listOf(
            "⚡ Let's talk live",
            "🇧🇩 Speak in Bengali (বাংলা)",
            "🇮🇳 Speak in Hindi (हिंदी)",
            "🇬🇧 Speak in English",
            "👩 Voice to Friday",
            "🤖 Voice to Cyber",
            "💻 STM32 Blink in C",
            "🐍 Python Data Script",
            "⚡ JavaScript Async Fetch",
            "☕ Kotlin Android Snippet",
            "🦀 Rust Embedded Example",
            "🛠️ Debug / Optimize Code",
            "Test voice match",
            "Train my voice",
            "Turn on flashlight",
            "Flashlight off",
            "Set volume to 80%",
            "Good morning routine",
            "Bedtime routine",
            "System diagnostic",
            "Set alarm for 7:00 AM",
            "Take note Buy groceries",
            "Check battery status"
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SleekBackground)
                .imePadding()
        ) {
            // --- Sleek Top Header Bar ---
            Surface(
                color = SleekSurface,
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Titles
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "J.A.R.V.I.S.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = SleekBlue
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SleekBlueLight.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "GEMINI AI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SleekBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hello, ${uiState.voiceProfile.ownerName}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextPrimary
                        )
                    }

                    // Top Controls & Voice Biometrics Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Live Talk Gemini Quick Action Button
                        Button(
                            onClick = onStartLive,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SleekBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("start_live_top_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Live",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = onToggleAutoTts,
                            modifier = Modifier
                                .size(36.dp)
                                .background(SleekSurfaceElevated, CircleShape)
                                .testTag("toggle_tts_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.autoTtsEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                                contentDescription = "Voice Speech",
                                tint = if (uiState.autoTtsEnabled) SleekBlue else SleekTextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier
                                .size(36.dp)
                                .background(SleekSurfaceElevated, CircleShape)
                                .testTag("clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ClearAll,
                                contentDescription = "Clear Chat",
                                tint = SleekTextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        // Avatar / Biometric Badge
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(SleekBlueLight, SleekIndigo)
                                    )
                                )
                                .clickable { onNavigateToVoiceLock() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.voiceProfile.isVoiceMatchEnforced) Icons.Default.Lock else Icons.Default.Person,
                                contentDescription = "User Profile & Voice Lock",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // --- Interactive Visualizer & Messages Area ---
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Biometric Voice Lock Status Chip
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (uiState.voiceProfile.isVoiceMatchEnforced) Color(0xFFEFF6FF) else Color(0xFFF3F4F6),
                        border = BorderStroke(1.dp, if (uiState.voiceProfile.isVoiceMatchEnforced) Color(0xFFBFDBFE) else SleekBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToVoiceLock() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.voiceProfile.isVoiceMatchEnforced) Icons.Default.Lock else Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = if (uiState.voiceProfile.isVoiceMatchEnforced) SleekBlue else SleekTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (uiState.voiceProfile.isVoiceMatchEnforced)
                                        "🔒 Voice Lock ACTIVE: Responds only to ${uiState.voiceProfile.ownerName}"
                                    else
                                        "Voice Lock OFF • Open to all voices",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (uiState.voiceProfile.isVoiceMatchEnforced) SleekBlue else SleekTextSecondary
                                )
                            }

                            Text(
                                text = "Security ›",
                                fontSize = 11.sp,
                                color = SleekBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Sleek Orb Hero Center Card
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SleekSurface),
                        border = BorderStroke(1.dp, SleekBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp, horizontal = 16.dp)
                        ) {
                            AssistantOrb(
                                isListening = uiState.isListening,
                                isSpeaking = uiState.isSpeaking,
                                isProcessing = uiState.isProcessing,
                                audioRms = uiState.audioRms,
                                audioRmsProducer = audioRmsProducer,
                                onClick = {
                                    if (uiState.isListening) onStopListening() else onStartListening()
                                },
                                size = 136.dp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Status Headline
                            Text(
                                text = when {
                                    uiState.isListening -> "Listening for \"Jarvis\" & commands..."
                                    uiState.isSpeaking -> "Speaking response..."
                                    uiState.isProcessing -> "Executing command..."
                                    else -> "Ready • Say \"Jarvis\" anytime"
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SleekTextPrimary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Example hint prompt
                            Text(
                                text = when {
                                    uiState.isListening -> "Tap orb or mic to finish speaking"
                                    uiState.isSpeaking -> "Tap orb to pause speech"
                                    else -> "\"Jarvis, let's talk live\" or \"Jarvis, turn on flashlight\""
                                },
                                fontSize = 13.sp,
                                fontStyle = FontStyle.Italic,
                                textAlign = TextAlign.Center,
                                color = SleekTextSecondary,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Quick Suggestions Sleek Pills
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickCommands.forEach { cmd ->
                            AssistChip(
                                onClick = {
                                    if (cmd.contains("live", ignoreCase = true)) {
                                        onStartLive()
                                    } else {
                                        onSendCommand(cmd)
                                    }
                                },
                                label = {
                                    Text(
                                        text = cmd,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (cmd.contains("live", ignoreCase = true)) SleekBlue else SleekPillText
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (cmd.contains("live", ignoreCase = true)) SleekBlueLight.copy(alpha = 0.15f) else SleekPillBg,
                                    labelColor = SleekPillText
                                ),
                                border = BorderStroke(1.dp, if (cmd.contains("live", ignoreCase = true)) SleekBlue.copy(alpha = 0.4f) else SleekPillBorder),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("quick_cmd_$cmd")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Conversation Messages
                items(uiState.messages, key = { it.id }) { msg ->
                    ChatMessageItem(
                        message = msg,
                        onSpeakClick = { onSpeakText(it) },
                        onSuggestedActionClick = {
                            if (it.contains("live", ignoreCase = true)) {
                                onStartLive()
                            } else {
                                onSendCommand(it)
                            }
                        }
                    )
                }

                // Processing Indicator
                if (uiState.isProcessing) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            CircularProgressIndicator(
                                color = SleekBlue,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Jarvis is processing with Gemini...",
                                fontSize = 13.sp,
                                color = SleekTextSecondary
                            )
                        }
                    }
                }

                // Speaking stop control bar
                if (uiState.isSpeaking && !uiState.isLiveModeActive) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF5F3FF),
                            border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "Speaking",
                                        tint = SleekIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Jarvis is speaking...",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SleekIndigo
                                    )
                                }
                                IconButton(
                                    onClick = onStopSpeaking,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .testTag("stop_speaking_button")
                                    ) {
                                    Icon(
                                        imageVector = Icons.Default.Stop,
                                        contentDescription = "Stop",
                                        tint = SleekRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // --- Bottom Sleek Pill Command Input Bar ---
            Surface(
                color = SleekBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekSurface),
                    border = BorderStroke(1.dp, SleekBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Voice Mic Pill Button
                        IconButton(
                            onClick = {
                                if (uiState.isListening) onStopListening() else onStartListening()
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (uiState.isListening) SleekRed else SleekSurfaceElevated,
                                contentColor = if (uiState.isListening) Color.White else SleekBlue
                            ),
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .testTag("voice_mic_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Voice input",
                                tint = if (uiState.isListening) Color.White else SleekBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Text Command Input Field
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = if (uiState.isListening) "Listening for Jarvis..." else "Ask Jarvis or type command...",
                                    fontSize = 14.sp,
                                    color = SleekTextSecondary
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = SleekTextPrimary,
                                unfocusedTextColor = SleekTextPrimary,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("command_input_field")
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        // Send Button
                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    onSendCommand(inputText)
                                    inputText = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = SleekBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .testTag("send_command_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send Command",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- Fullscreen Gemini Live Duplex Overlay ---
        AnimatedVisibility(
            visible = uiState.isLiveModeActive,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            JarvisLiveScreen(
                uiState = uiState,
                onStopLive = onStopLive,
                onToggleMic = onToggleLiveMic,
                onInterruptSpeech = onInterruptLiveSpeech,
                onQuickAction = { onSendCommand(it) },
                onSelectLanguage = onSelectLanguage,
                onSelectVoicePersona = onSelectVoicePersona,
                audioRmsProducer = audioRmsProducer
            )
        }
    }
}

