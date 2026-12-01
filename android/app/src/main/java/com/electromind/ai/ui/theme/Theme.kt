package com.electromind.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ElectroColors {
    val Background = Color(0xFF070B14)
    val Surface = Color(0xFF0F172A)
    val SurfaceElevated = Color(0xFF162038)
    val SurfaceBorder = Color(0xFF233252)

    val ElectricBlue = Color(0xFF38BDF8)
    val DeepBlue = Color(0xFF2563EB)
    val TechViolet = Color(0xFF8B5CF6)
    val BrightViolet = Color(0xFFA855F7)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val Success = Color(0xFF10B981)
    val Warning = Color(0xFFF59E0B)
    val Danger = Color(0xFFEF4444)
}

private val DarkColorScheme = darkColorScheme(
    primary = ElectroColors.ElectricBlue,
    onPrimary = Color(0xFF04111D),
    primaryContainer = Color(0xFF172B4D),
    onPrimaryContainer = ElectroColors.TextPrimary,
    secondary = ElectroColors.TechViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2E1A5B),
    onSecondaryContainer = ElectroColors.TextPrimary,
    tertiary = ElectroColors.BrightViolet,
    background = ElectroColors.Background,
    onBackground = ElectroColors.TextPrimary,
    surface = ElectroColors.Surface,
    onSurface = ElectroColors.TextPrimary,
    surfaceVariant = ElectroColors.SurfaceElevated,
    onSurfaceVariant = ElectroColors.TextSecondary,
    outline = ElectroColors.SurfaceBorder,
    error = ElectroColors.Danger,
    onError = Color.White
)

private val ElectroTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun ElectroMindTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = ElectroTypography,
        content = content
    )
}
