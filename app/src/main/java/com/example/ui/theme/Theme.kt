package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SleekLightColorScheme = lightColorScheme(
    primary = SleekBlue,
    onPrimary = Color.White,
    primaryContainer = SleekPillBg,
    onPrimaryContainer = SleekPillText,
    
    secondary = SleekIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = SleekPurple,
    
    tertiary = SleekGreen,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF065F46),
    
    background = SleekBackground,
    onBackground = SleekTextPrimary,
    
    surface = SleekSurface,
    onSurface = SleekTextPrimary,
    surfaceVariant = SleekSurfaceElevated,
    onSurfaceVariant = SleekTextSecondary,
    
    outline = SleekBorder,
    outlineVariant = SleekBorderLight,
    
    error = SleekRed,
    onError = Color.White
)

private val SleekDarkColorScheme = darkColorScheme(
    primary = SleekBlueLight,
    onPrimary = Color(0xFF001D35),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    
    secondary = SleekIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3730A3),
    onSecondaryContainer = Color(0xFFE0E7FF),
    
    tertiary = SleekGreen,
    onTertiary = Color(0xFF00381B),
    
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFF94A3B8),
    
    outline = Color(0xFF475569),
    error = SleekRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Sleek Interface default crisp clean aesthetic
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SleekDarkColorScheme else SleekLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
