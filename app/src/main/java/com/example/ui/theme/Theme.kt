package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CyberExtendedColors(
    val isDark: Boolean,
    val terminalBackground: Color,
    val terminalText: Color,
    val glassBackground: Color,
    val glowingBorder: Color,
    val accentBlue: Color,
    val accentGreen: Color,
    val critical: Color,
    val high: Color,
    val medium: Color,
    val low: Color,
    val info: Color
)

private val DarkExtended = CyberExtendedColors(
    isDark = true,
    terminalBackground = Color(0xFF03060B),
    terminalText = NeonGreen,
    glassBackground = Color(0xCC111A2B),
    glowingBorder = Color(0x5500FF9D),
    accentBlue = ElectricBlue,
    accentGreen = NeonGreen,
    critical = SeverityCritical,
    high = SeverityHigh,
    medium = SeverityMedium,
    low = SeverityLow,
    info = SeverityInfo
)

private val LightExtended = CyberExtendedColors(
    isDark = false,
    terminalBackground = Color(0xFF0A1019),
    terminalText = NeonGreen,
    glassBackground = Color(0xEEFFFFFF),
    glowingBorder = Color(0x44007A4B),
    accentBlue = LightSecondary,
    accentGreen = LightPrimary,
    critical = Color(0xFFD32F2F),
    high = Color(0xFFE65100),
    medium = Color(0xFFB28704),
    low = Color(0xFF0277BD),
    info = Color(0xFF007A4B)
)

val LocalCyberColors = staticCompositionLocalOf { DarkExtended }

private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = CyberObsidian,
    primaryContainer = Color(0xFF083D29),
    onPrimaryContainer = NeonGreen,
    secondary = ElectricBlue,
    onSecondary = CyberObsidian,
    secondaryContainer = Color(0xFF0A3248),
    onSecondaryContainer = ElectricBlue,
    tertiary = CyberPurple,
    onTertiary = CyberObsidian,
    background = CyberObsidian,
    onBackground = TextPrimaryDark,
    surface = CyberCharcoal,
    onSurface = TextPrimaryDark,
    surfaceVariant = CyberSurface,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerHigh = CyberSurfaceElevated,
    outline = CyberOutline,
    error = SeverityCritical,
    onError = Color.White
)

private val CyberLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F5E7),
    onPrimaryContainer = Color(0xFF003820),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5EEFC),
    onSecondaryContainer = Color(0xFF003452),
    tertiary = Color(0xFF5D3FD3),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightOutline,
    error = Color(0xFFC62828),
    onError = Color.White
)

private val CyberShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CyberAiProTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CyberDarkColorScheme else CyberLightColorScheme
    val extended = if (darkTheme) DarkExtended else LightExtended

    CompositionLocalProvider(LocalCyberColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CyberTypography,
            shapes = CyberShapes,
            content = content
        )
    }
}
