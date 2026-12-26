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
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screendistance.app.ui.MainUiState
import com.screendistance.app.ui.components.DistanceGaugeOrb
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

    val heroBg = if (live.isServiceRunning && live.isTooClose) {
        AppColors.HeroTintAlert
    } else {
        AppColors.HeroTint
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Brand Header with subtitle + preview bell
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ViewSafe",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = AppColors.TextPrimary
                )
                Text(
                    text = "On-device eye distance guard",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AppColors.SoftAccentPill)
                    .clickable(onClick = onPreviewAlert),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Preview distance alert",
                    tint = AppColors.PrimaryTeal,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Hero Live Distance Gauge Card (centered arc meter + bottom control bar)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = heroBg,
            border = BorderStroke(
                1.dp,
                if (live.isServiceRunning && live.isTooClose) {
                    AppColors.AlertCoral.copy(alpha = 0.25f)
                } else {
                    AppColors.PrimaryTeal.copy(alpha = 0.14f)
                }
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top chips row: Privacy pill & Threshold shortcut
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = AppColors.PrimaryTeal,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "100% Local",
                                color = AppColors.DeepTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.clickable(onClick = onOpenSettings),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = AppColors.PrimaryTeal,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Min ${settings.alertDistanceCm} cm",
                                color = AppColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Original circular optical distance gauge
                DistanceGaugeOrb(
                    distanceCm = live.currentDistanceCm,
                    thresholdCm = settings.alertDistanceCm,
                    isMonitoring = live.isServiceRunning,
                    isTooClose = live.isTooClose,
                    isNightModePaused = live.isPausedByNightMode,
                    size = 196.dp
                )

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(
                    color = AppColors.PrimaryTeal.copy(alpha = 0.12f),
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Guard activation toggle bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (live.isServiceRunning) "Distance Guard Active" else "Start Distance Guard",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Text(
                            text = if (live.isServiceRunning) {
                                "Monitoring front camera on-device"
                            } else {
                                "Toggle on to protect your eyes across apps"
                            },
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary
                        )
                    }

                    Switch(
                        checked = live.isServiceRunning,
                        onCheckedChange = onToggleMonitoring,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.PrimaryTeal,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFCEDAD8),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                if (live.errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = live.errorMessage,
                        color = AppColors.AlertCoral,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Permission prompt strip (only shown when Camera or Overlay permission is missing)
        if (!hasCameraPermission || !hasOverlayPermission) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onRequestPermissions),
                shape = RoundedCornerShape(16.dp),
                color = AppColors.AmberBg,
                border = BorderStroke(1.dp, AppColors.AmberAccent.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = AppColors.AmberAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (!hasCameraPermission) {
                                "Grant camera access to measure distance"
                            } else {
                                "Enable overlay permission for cross-app alerts"
                            },
                            color = AppColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "Allow",
                        color = AppColors.AmberAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Asymmetric Bento Today's Summary section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Summary",
                fontSize = 18.sp,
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
                    text = "Full Report",
                    color = AppColors.PrimaryTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = AppColors.PrimaryTeal,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Top wide bento card: Average Viewing Distance + Safe Zone Progress Bar
        val avgCm = today.averageDistanceCm
        val safeProgress = if (avgCm > 0) {
            (avgCm.toFloat() / (settings.alertDistanceCm + 15).toFloat()).coerceIn(0.1f, 1f)
        } else {
            0f
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Surface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(AppColors.InfoSkyBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Straighten,
                                contentDescription = "Average Distance",
                                tint = AppColors.InfoSky,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Average Distance",
                                color = AppColors.TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (avgCm > 0) {
                                    if (avgCm >= settings.alertDistanceCm) "Healthy range" else "Closer than target"
                                } else {
                                    "No readings recorded yet"
                                },
                                color = if (avgCm > 0 && avgCm < settings.alertDistanceCm) {
                                    AppColors.AlertCoral
                                } else {
                                    AppColors.PrimaryTeal
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = AppColors.TextPrimary,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(if (avgCm > 0) avgCm.toString() else "--")
                            }
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = AppColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            ) {
                                append("cm")
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { safeProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (avgCm in 1 until settings.alertDistanceCm) {
                        AppColors.AlertCoral
                    } else {
                        AppColors.PrimaryTeal
                    },
                    trackColor = AppColors.Background,
                    strokeCap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom 2-column bento row: Alerts Today + Active Time
        val monitoringMinutes = (today.monitoringSeconds / 60L).toInt()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BentoMetricTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Warning,
                iconBg = AppColors.AlertCoralBg,
                iconTint = AppColors.AlertCoral,
                label = "Close Alerts",
                value = today.alertCount.toString(),
                unit = "today"
            )
            BentoMetricTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Timer,
                iconBg = AppColors.TealIconBg,
                iconTint = AppColors.PrimaryTeal,
                label = "Active Guard",
                value = monitoringMinutes.toString(),
                unit = "min"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BentoMetricTile(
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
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
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = label,
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = AppColors.TextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(value)
                        }
                        append(" ")
                        withStyle(
                            SpanStyle(
                                color = AppColors.TextSecondary,
                                fontSize = 12.sp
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
}
