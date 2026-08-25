package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SleekBlue
import com.example.ui.theme.SleekBlue50
import com.example.ui.theme.SleekBlueGlow
import com.example.ui.theme.SleekBlueLight
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekPurple
import com.example.ui.theme.SleekRed
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AssistantOrb(
    isListening: Boolean,
    isSpeaking: Boolean,
    isProcessing: Boolean,
    audioRms: Float = 0f,
    audioRmsProducer: (() -> Float)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sleek_orb_anim")

    // Rotation angle
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isProcessing) 1600 else 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Pulse scale
    val basePulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 500 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Glow alpha
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .testTag("assistant_orb")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val currentRms = audioRmsProducer?.invoke() ?: audioRms
            val dynamicScale = basePulse + (currentRms * 0.22f)
            val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
            val baseRadius = (size.toPx() / 2f) * 0.52f

            // 1. Sleek Soft Ambient Glow Halo
            val haloColor = when {
                isListening -> SleekRed.copy(alpha = glowAlpha * 0.35f)
                isSpeaking -> SleekPurple.copy(alpha = glowAlpha * 0.35f)
                isProcessing -> SleekIndigo.copy(alpha = glowAlpha * 0.35f)
                else -> SleekBlueLight.copy(alpha = glowAlpha * 0.25f)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(haloColor, Color.Transparent),
                    center = center,
                    radius = baseRadius * 1.85f * dynamicScale
                ),
                radius = baseRadius * 1.85f * dynamicScale,
                center = center
            )

            // 2. Outer Soft Light Ring (ring-8 ring-blue-50)
            drawCircle(
                color = SleekBlue50,
                radius = baseRadius * dynamicScale + 7.dp.toPx(),
                center = center,
                style = Stroke(width = 7.dp.toPx())
            )

            // 3. Audio / Speech dynamic ripples
            if (isListening || isSpeaking) {
                drawCircle(
                    color = (if (isListening) SleekRed else SleekPurple).copy(alpha = 0.4f),
                    radius = baseRadius * 1.35f * dynamicScale,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = SleekBlueGlow.copy(alpha = 0.3f),
                    radius = baseRadius * 1.55f * dynamicScale,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // 4. Subtle Orbital Nodes
            val ringRadius = baseRadius * 1.18f
            for (i in 0 until 3) {
                val rad = Math.toRadians((rotationAngle + i * 120.0)).toFloat()
                val particleOffset = Offset(
                    center.x + ringRadius * cos(rad),
                    center.y + ringRadius * sin(rad)
                )
                drawCircle(
                    color = if (i % 2 == 0) SleekBlueLight else SleekIndigo,
                    radius = 3.dp.toPx() * (if (isProcessing) 1.5f else 1.0f),
                    center = particleOffset
                )
            }

            // 5. Main Sleek Gradient Sphere (Blue -> Indigo -> Purple)
            val coreBrush = Brush.linearGradient(
                colors = when {
                    isListening -> listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFEC4899))
                    isSpeaking -> listOf(Color(0xFF8B5CF6), Color(0xFFA855F7), Color(0xFFEC4899))
                    isProcessing -> listOf(SleekBlueLight, SleekIndigo, SleekGreen)
                    else -> listOf(SleekBlueLight, SleekIndigo, SleekPurple)
                },
                start = Offset(center.x - baseRadius, center.y - baseRadius),
                end = Offset(center.x + baseRadius, center.y + baseRadius)
            )

            drawCircle(
                brush = coreBrush,
                radius = baseRadius * dynamicScale,
                center = center
            )

            // 6. Specular Highlight for depth
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = baseRadius * 0.38f,
                center = Offset(center.x - baseRadius * 0.28f, center.y - baseRadius * 0.28f)
            )
        }

        // Center Equalizer / Graphic EQ Icon
        Icon(
            imageVector = if (isListening) Icons.Default.Mic else Icons.Default.GraphicEq,
            contentDescription = "Graphic EQ",
            tint = Color.White,
            modifier = Modifier.size(if (isListening) 36.dp else 42.dp)
        )
    }
}

