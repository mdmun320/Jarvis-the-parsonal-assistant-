package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.ui.theme.SleekBlue
import com.example.ui.theme.SleekBlueDark
import com.example.ui.theme.SleekBlueLight
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekPillBg
import com.example.ui.theme.SleekPillBorder
import com.example.ui.theme.SleekPillText
import com.example.ui.theme.SleekRed
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekTextBody
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import com.example.ui.theme.SleekTextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CodeBlockPattern = Regex("```([a-zA-Z0-9_+#.-]*)\\n?([\\s\\S]*?)```")
private val TimeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

sealed class MessageSegment {
    data class Text(val content: String) : MessageSegment()
    data class CodeBlock(val language: String, val code: String) : MessageSegment()
}

fun parseMessageSegments(raw: String): List<MessageSegment> {
    val segments = mutableListOf<MessageSegment>()
    var lastIndex = 0

    CodeBlockPattern.findAll(raw).forEach { match ->
        val range = match.range
        if (range.first > lastIndex) {
            val textBefore = raw.substring(lastIndex, range.first).trim()
            if (textBefore.isNotEmpty()) {
                segments.add(MessageSegment.Text(textBefore))
            }
        }
        val language = match.groupValues[1].trim().ifEmpty { "code" }
        val code = match.groupValues[2].trim()
        segments.add(MessageSegment.CodeBlock(language, code))
        lastIndex = range.last + 1
    }

    if (lastIndex < raw.length) {
        val remaining = raw.substring(lastIndex).trim()
        if (remaining.isNotEmpty()) {
            segments.add(MessageSegment.Text(remaining))
        }
    }

    if (segments.isEmpty()) {
        segments.add(MessageSegment.Text(raw))
    }

    return segments
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onSpeakClick: (String) -> Unit,
    onSuggestedActionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val formattedTime = androidx.compose.runtime.remember(message.timestamp) {
        TimeFormat.format(Date(message.timestamp))
    }
    val segments = androidx.compose.runtime.remember(message.text) {
        parseMessageSegments(message.text)
    }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + slideInVertically(initialOffsetY = { 20 })
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
            horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(0.96f),
                horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.Top
            ) {
                if (!message.isUser) {
                    // Assistant Avatar Icon with Sleek Gradient
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                brush = Brush.linearGradient(listOf(SleekBlueLight, SleekIndigo)),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = "Jarvis Assistant",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
                ) {
                    // Message Bubble Card
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (message.isUser) 18.dp else 4.dp,
                            bottomEnd = if (message.isUser) 4.dp else 18.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.isUser) {
                                SleekBlue
                            } else {
                                SleekSurface
                            }
                        ),
                        border = if (!message.isUser) BorderStroke(1.dp, SleekBorder) else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = if (message.isUser) 2.dp else 1.dp),
                        modifier = Modifier.testTag(if (message.isUser) "user_message_card" else "assistant_message_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                            // Header: Name & Time
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (message.isUser) "You" else "J.A.R.V.I.S.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (message.isUser) Color.White.copy(alpha = 0.9f) else SleekBlueDark
                                )
                                Text(
                                    text = formattedTime,
                                    fontSize = 11.sp,
                                    color = if (message.isUser) Color.White.copy(alpha = 0.7f) else SleekTextTertiary
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Render segments (Text and Code Blocks)
                            segments.forEach { segment ->
                                when (segment) {
                                    is MessageSegment.Text -> {
                                        Text(
                                            text = segment.content,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            color = if (message.isUser) Color.White else SleekTextBody,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                    }
                                    is MessageSegment.CodeBlock -> {
                                        CodeBlockView(
                                            language = segment.language,
                                            code = segment.code,
                                            onCopy = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("${segment.language} Code", segment.code)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Copied ${segment.language.uppercase()} code!", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                            }

                            // Action Tag / Telemetry confirmation badge
                            if (message.actionDetails != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (message.actionSuccess == true) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                                    border = BorderStroke(
                                        1.dp,
                                        if (message.actionSuccess == true) Color(0xFFA7F3D0) else Color(0xFFFECACA)
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (message.actionSuccess == true) Icons.Default.CheckCircle else Icons.Default.Error,
                                            contentDescription = "Action result",
                                            tint = if (message.actionSuccess == true) SleekGreen else SleekRed,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = message.actionDetails,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (message.actionSuccess == true) Color(0xFF065F46) else Color(0xFF991B1B)
                                        )
                                    }
                                }
                            }

                            // Footer actions (Speak TTS, Copy full message) for assistant responses
                            if (!message.isUser) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = { onSpeakClick(message.text) },
                                        modifier = Modifier.size(28.dp).testTag("tts_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Speak message",
                                            tint = SleekBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Jarvis Message", message.text)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp).testTag("copy_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy message",
                                            tint = SleekTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Suggested follow-up chips
                    if (!message.isUser && message.suggestedActions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            message.suggestedActions.forEach { actionLabel ->
                                AssistChip(
                                    onClick = { onSuggestedActionClick(actionLabel) },
                                    label = {
                                        Text(
                                            text = actionLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = SleekPillText
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = SleekPillBg,
                                        labelColor = SleekPillText
                                    ),
                                    border = BorderStroke(1.dp, SleekPillBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(28.dp).testTag("suggestion_chip_$actionLabel")
                                )
                            }
                        }
                    }
                }

                if (message.isUser) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                color = SleekPillBg,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User",
                            tint = SleekBlueDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CodeBlockView(
    language: String,
    code: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayLanguage = when (language.lowercase()) {
        "c" -> "STM32 / C"
        "cpp", "c++" -> "C++ / Embedded"
        "python", "py" -> "PYTHON"
        "js", "javascript" -> "JAVASCRIPT"
        "ts", "typescript" -> "TYPESCRIPT"
        "kt", "kotlin" -> "KOTLIN"
        "java" -> "JAVA"
        "rust", "rs" -> "RUST"
        "go" -> "GO"
        "sql" -> "SQL"
        "bash", "sh", "shell" -> "BASH SHELL"
        "html" -> "HTML5"
        "css" -> "CSS3"
        "json" -> "JSON"
        else -> language.uppercase().ifBlank { "CODE" }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0F172A), // Dark IDE Slate
        border = BorderStroke(1.dp, Color(0xFF334155)),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Terminal Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Terminal mini status dots
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFEF4444), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFF59E0B), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF10B981), CircleShape))

                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(14.dp)
                    )

                    Text(
                        text = displayLanguage,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF334155).copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, Color(0xFF475569)),
                    modifier = Modifier.testTag("copy_code_block_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy code",
                                tint = Color(0xFFE2E8F0),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Copy",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }

            // Scrollable Code Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = code,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 18.sp,
                    color = Color(0xFFF8FAFC)
                )
            }
        }
    }
}

