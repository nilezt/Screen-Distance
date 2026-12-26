package com.screendistance.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screendistance.app.ui.MainUiState
import com.screendistance.app.ui.components.CloudMascot
import com.screendistance.app.ui.components.MascotMood
import com.screendistance.app.ui.theme.AppColors

@Composable
fun HomeScreen(
    uiState: MainUiState,
    hasCameraPermission: Boolean,
    hasOverlayPermission: Boolean,
    onToggleMonitoring: (Boolean) -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onPreviewAlert: () -> Unit
) {
    val live = uiState.live
    val settings = uiState.settings
    val today = uiState.todayStats

    val mascotMood = when {
        !live.isServiceRunning || live.isPausedByNightMode -> MascotMood.RESTING
        live.isTooClose -> MascotMood.ALERT
        else -> MascotMood.HAPPY
    }

    val statusPillText = when {
        !live.isServiceRunning -> "Paused"
        live.isPausedByNightMode -> "Night Mode"
        live.isTooClose -> "Too Close"
        else -> "Monitoring"
    }

    val statusPillTextColor = when {
        live.isTooClose -> AppColors.AlertRed
        live.isServiceRunning -> AppColors.PrimaryPurple
        else -> AppColors.TextSecondary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header row matching reference screenshot
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Screen Distance",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = AppColors.TextPrimary
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AppColors.SoftLavenderPill)
                    .clickable(onClick = onPreviewAlert),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Preview Too Close Alert",
                    tint = AppColors.PrimaryPurple,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Top info / permission status pill banner
        val needsPermissions = !hasCameraPermission || !hasOverlayPermission
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (needsPermissions) onRequestPermissions() else onOpenSettings()
                },
            shape = RoundedCornerShape(16.dp),
            color = AppColors.HeroLavender
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (needsPermissions) Icons.Rounded.Shield else Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = AppColors.PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            !hasCameraPermission -> "Camera permission required to measure"
                            !hasOverlayPermission -> "Enable overlay for alerts in other apps"
                            else -> "100% on-device • All features unlocked"
                        },
                        color = AppColors.PrimaryPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (needsPermissions) "Setup" else "Tune",
                        color = AppColors.PrimaryPurple.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = AppColors.PrimaryPurple.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Main Hero Lavender Monitoring Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = AppColors.HeroLavender
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp)
            ) {
                // Top row: status pill + monitoring toggle switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White
                    ) {
                        Text(
                            text = statusPillText,
                            color = statusPillTextColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }

                    Switch(
                        checked = live.isServiceRunning,
                        onCheckedChange = onToggleMonitoring,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.PrimaryPurple,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFD9D8E6),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Middle row: live distance readout on left + animated CloudMascot on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Distance from phone",
                            color = AppColors.TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val distanceDisplay = when {
                            !live.isServiceRunning -> "--cm"
                            live.currentDistanceCm != null -> "${live.currentDistanceCm}cm"
                            else -> "Scanning…"
                        }
                        Text(
                            text = distanceDisplay,
                            color = if (live.isTooClose) AppColors.AlertRed else AppColors.TextPrimary,
                            fontSize = if (distanceDisplay == "Scanning…") 28.sp else 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1).sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenSettings)
                                .padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = AppColors.PrimaryPurple.copy(alpha = 0.8f),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Alert distance: ${settings.alertDistanceCm}cm",
                                color = AppColors.PrimaryPurple.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    CloudMascot(
                        mood = mascotMood,
                        size = 122.dp
                    )
                }

                if (live.errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = live.errorMessage,
                        color = AppColors.AlertRed,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Today's Record section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Record",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenStats)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Basic Stats",
                    color = AppColors.PrimaryPurple,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = AppColors.PrimaryPurple,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3 Metric Cards matching screenshot 2
        val monitoringMinutes = (today.monitoringSeconds / 60L).toInt()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TodayMetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Warning,
                iconBg = AppColors.AlertRedBg,
                iconTint = AppColors.AlertRed,
                label = "Alerts",
                value = today.alertCount.toString(),
                unit = "times"
            )
            TodayMetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Straighten,
                iconBg = AppColors.DistanceBlueBg,
                iconTint = AppColors.DistanceBlue,
                label = "Avg. Distance",
                value = if (today.averageDistanceCm > 0) today.averageDistanceCm.toString() else "--",
                unit = "cm"
            )
            TodayMetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Timer,
                iconBg = AppColors.TimePurpleBg,
                iconTint = AppColors.PrimaryPurple,
                label = "Monitoring",
                value = monitoringMinutes.toString(),
                unit = "min"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun TodayMetricCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    label: String,
    value: String,
    unit: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = AppColors.Surface,
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = label,
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = AppColors.TextPrimary,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(value)
                    }
                    append(" ")
                    withStyle(
                        SpanStyle(
                            color = AppColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        )
                    ) {
                        append(unit)
                    }
                },
                maxLines = 1
            )
        }
    }
}
