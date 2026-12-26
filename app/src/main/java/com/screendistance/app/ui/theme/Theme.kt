package com.screendistance.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Original ViewSafe color palette: calming Ocean Teal, Soft Seafoam Mist,
 * Deep Midnight Teal, and Warm Coral-Amber warnings.
 */
object AppColors {
    val Background = Color(0xFFF6FAF9)
    val Surface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE2ECEA)

    val HeroTint = Color(0xFFE7F5F3)
    val HeroTintAlert = Color(0xFFFFF1EC)
    val SoftAccentPill = Color(0xFFD9F0ED)

    val PrimaryTeal = Color(0xFF0F8B8D)
    val DeepTeal = Color(0xFF0B5F66)
    val MintAccent = Color(0xFF2CB5A0)

    val TextPrimary = Color(0xFF132A2E)
    val TextSecondary = Color(0xFF5D7377)
    val TextTertiary = Color(0xFF8FA4A8)

    val AlertCoralBg = Color(0xFFFFEFEA)
    val AlertCoral = Color(0xFFE85D3F)

    val InfoSkyBg = Color(0xFFEAF4FB)
    val InfoSky = Color(0xFF227C9D)

    val TealIconBg = Color(0xFFE6F6F4)

    val AmberBg = Color(0xFFFFF6E5)
    val AmberAccent = Color(0xFFE08E1B)

    val SageBg = Color(0xFFEBF7EE)
    val SageCardBg = Color(0xFFEEF9F2)
    val SageCardBorder = Color(0xFFCDEBD7)
    val SageAccent = Color(0xFF238E5A)

    val DarkPopupBg = Color(0xFF102A30)
    val DarkPopupBadgeBg = Color(0xFF1A3E46)
    val DarkPopupBorder = Color(0xFF24545E)

    // Original Teal -> Gold -> Coral heatmap progression
    val HeatmapLevel0 = Color(0xFFEBF1F0)
    val HeatmapLevel1 = Color(0xFFC3ECE6)
    val HeatmapLevel2 = Color(0xFFFFDEA6)
    val HeatmapLevel3 = Color(0xFFFFA566)
    val HeatmapLevel4 = Color(0xFFE85D3F)
}

private val LightColors = lightColorScheme(
    primary = AppColors.PrimaryTeal,
    onPrimary = Color.White,
    primaryContainer = AppColors.SoftAccentPill,
    onPrimaryContainer = AppColors.DeepTeal,
    secondary = AppColors.MintAccent,
    onSecondary = Color.White,
    background = AppColors.Background,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Surface,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.HeroTint,
    onSurfaceVariant = AppColors.TextSecondary,
    outline = AppColors.CardBorder,
    error = AppColors.AlertCoral
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = AppColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        color = AppColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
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
