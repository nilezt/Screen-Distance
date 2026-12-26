package com.screendistance.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppColors {
    val Background = Color(0xFFFFFFFF)
    val Surface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFEEEEF5)
    val HeroLavender = Color(0xFFF3F1FF)
    val SoftLavenderPill = Color(0xFFECE9FF)
    val PrimaryPurple = Color(0xFF6C63FF)
    val MascotPurple = Color(0xFF8781FF)
    val TextPrimary = Color(0xFF1D1D2B)
    val TextSecondary = Color(0xFF8A8A9E)
    val TextTertiary = Color(0xFFB0B0C3)

    val AlertRedBg = Color(0xFFFFF0F2)
    val AlertRed = Color(0xFFF24E63)
    val DistanceBlueBg = Color(0xFFEDF4FF)
    val DistanceBlue = Color(0xFF6C63FF)
    val TimePurpleBg = Color(0xFFF1EEFF)
    val AmberBg = Color(0xFFFFF5E6)
    val AmberAccent = Color(0xFFF59E0B)
    val GreenBg = Color(0xFFEBF9F1)
    val GreenCardBg = Color(0xFFF1FBF6)
    val GreenCardBorder = Color(0xFFD6F2E3)
    val GreenAccent = Color(0xFF2EB872)

    val DarkPopupBg = Color(0xFF252536)
    val DarkPopupBadgeBg = Color(0xFF35354B)

    val HeatmapLevel0 = Color(0xFFEFEFF2)
    val HeatmapLevel1 = Color(0xFFFDE6EA)
    val HeatmapLevel2 = Color(0xFFFBBEC9)
    val HeatmapLevel3 = Color(0xFFF8859A)
    val HeatmapLevel4 = Color(0xFFF24E63)
}

private val LightColors = lightColorScheme(
    primary = AppColors.PrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = AppColors.SoftLavenderPill,
    onPrimaryContainer = AppColors.PrimaryPurple,
    secondary = AppColors.MascotPurple,
    onSecondary = Color.White,
    background = AppColors.Background,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Surface,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.HeroLavender,
    onSurfaceVariant = AppColors.TextSecondary,
    outline = AppColors.CardBorder,
    error = AppColors.AlertRed
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = AppColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        color = AppColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = AppColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = AppColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = AppColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = AppColors.TextSecondary
    )
)

@Composable
fun ScreenDistanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
