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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screendistance.app.data.prefs.UserSettings
import com.screendistance.app.domain.ScheduleEvaluator
import com.screendistance.app.service.LiveMonitoringState
import com.screendistance.app.ui.theme.AppColors
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: UserSettings,
    liveState: LiveMonitoringState,
    hasCameraPermission: Boolean,
    hasOverlayPermission: Boolean,
    hasNotificationPermission: Boolean,
    onAlertDistanceChange: (Int) -> Unit,
    onAlertCooldownChange: (Int) -> Unit,
    onPopupDurationChange: (Int) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onScheduleChange: (Boolean, Set<Int>, Int, Int) -> Unit,
    onNightModeChange: (Boolean, Int, Int) -> Unit,
    onCalibrateAt30Cm: () -> Boolean,
    onResetCalibration: () -> Unit,
    onRequestCameraPermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onPreviewAlert: () -> Unit,
    onClearStats: () -> Unit
) {
    var showDistanceDialog by remember { mutableStateOf(false) }
    var showCooldownDialog by remember { mutableStateOf(false) }
    var showDurationDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showNightModeDialog by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var showResetStatsConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Settings",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Section 1: Detection (matching reference screenshot 1)
        SettingsSectionLabel("Detection")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.Straighten,
                iconBg = AppColors.DistanceBlueBg,
                iconTint = AppColors.DistanceBlue,
                title = "Alert Distance",
                value = "${settings.alertDistanceCm}cm",
                onClick = { showDistanceDialog = true }
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Timer,
                iconBg = AppColors.AmberBg,
                iconTint = AppColors.AmberAccent,
                title = "Alert Cooldown",
                value = formatCooldown(settings.alertCooldownSec),
                onClick = { showCooldownDialog = true }
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Tune,
                iconBg = AppColors.TimePurpleBg,
                iconTint = AppColors.PrimaryPurple,
                title = "Camera Calibration",
                subtitle = "Fine-tune distance accuracy at 30cm",
                value = String.format("%.2fx", settings.calibrationFactor),
                onClick = { showCalibrationDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Section 2: Alert Method (matching reference screenshot 1)
        SettingsSectionLabel("Alert Method")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.Timer,
                iconBg = AppColors.TimePurpleBg,
                iconTint = AppColors.PrimaryPurple,
                title = "Popup Duration",
                value = formatPopupDuration(settings.popupDurationSec),
                onClick = { showDurationDialog = true }
            )
            SettingsDivider()
            SettingsToggleRow(
                icon = Icons.Rounded.Vibration,
                iconBg = AppColors.AlertRedBg,
                iconTint = AppColors.AlertRed,
                title = "Vibration Alert",
                checked = settings.vibrationAlertEnabled,
                onCheckedChange = onVibrationChange
            )
            SettingsDivider()
            SettingsToggleRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                iconBg = AppColors.GreenBg,
                iconTint = AppColors.GreenAccent,
                title = "Sound Alert",
                checked = settings.soundAlertEnabled,
                onCheckedChange = onSoundChange
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Section 3: Schedule (matching reference screenshot 1)
        SettingsSectionLabel("Schedule")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.Schedule,
                iconBg = AppColors.TimePurpleBg,
                iconTint = AppColors.PrimaryPurple,
                title = "Monitoring Schedule",
                subtitle = "Automatically activate detection on specific days and times",
                value = ScheduleEvaluator.formatScheduleSummary(
                    enabled = settings.scheduleEnabled,
                    daysOfWeek = settings.scheduleDays,
                    startMinutes = settings.scheduleStartMinutes,
                    endMinutes = settings.scheduleEndMinutes
                ),
                onClick = { showScheduleDialog = true }
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Bedtime,
                iconBg = AppColors.HeroLavender,
                iconTint = AppColors.PrimaryPurple,
                title = "Night Mode",
                subtitle = "Pause popups during sleep hours",
                value = if (settings.nightModeEnabled) {
                    "${ScheduleEvaluator.formatMinutes(settings.nightStartMinutes)}–${ScheduleEvaluator.formatMinutes(settings.nightEndMinutes)}"
                } else {
                    "Off"
                },
                onClick = { showNightModeDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Section 4: Permissions & Tools
        SettingsSectionLabel("Permissions & Tools")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.CameraAlt,
                iconBg = AppColors.DistanceBlueBg,
                iconTint = AppColors.DistanceBlue,
                title = "Front Camera Access",
                subtitle = "Processed 100% on-device, never recorded",
                value = if (hasCameraPermission) "Allowed" else "Grant",
                valueColor = if (hasCameraPermission) AppColors.GreenAccent else AppColors.AlertRed,
                onClick = onRequestCameraPermission
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Layers,
                iconBg = AppColors.TimePurpleBg,
                iconTint = AppColors.PrimaryPurple,
                title = "Display Over Other Apps",
                subtitle = "Shows Too Close popup while using any app",
                value = if (hasOverlayPermission) "Allowed" else "Enable",
                valueColor = if (hasOverlayPermission) AppColors.GreenAccent else AppColors.AlertRed,
                onClick = onRequestOverlayPermission
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.NotificationsActive,
                iconBg = AppColors.AmberBg,
                iconTint = AppColors.AmberAccent,
                title = "Status Bar Notification",
                value = if (hasNotificationPermission) "Allowed" else "Allow",
                valueColor = if (hasNotificationPermission) AppColors.GreenAccent else AppColors.AlertRed,
                onClick = onRequestNotificationPermission
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Visibility,
                iconBg = AppColors.HeroLavender,
                iconTint = AppColors.PrimaryPurple,
                title = "Preview Alert Popup",
                subtitle = "Test the floating Too Close reminder",
                value = "Test",
                valueColor = AppColors.PrimaryPurple,
                onClick = onPreviewAlert
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.DeleteOutline,
                iconBg = AppColors.AlertRedBg,
                iconTint = AppColors.AlertRed,
                title = "Reset Statistics",
                value = "Clear",
                valueColor = AppColors.AlertRed,
                onClick = { showResetStatsConfirm = true }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }

    // Dialog 1: Alert Distance Slider (20cm - 60cm)
    if (showDistanceDialog) {
        var sliderVal by remember { mutableFloatStateOf(settings.alertDistanceCm.toFloat()) }
        AlertDialog(
            onDismissRequest = { showDistanceDialog = false },
            containerColor = Color.White,
            title = { Text("Alert Distance", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${sliderVal.roundToInt()} cm",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.PrimaryPurple
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Recommended by eye care specialists: 30 – 40 cm (12 – 16 in)",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Slider(
                        value = sliderVal,
                        onValueChange = { sliderVal = it },
                        valueRange = 20f..60f,
                        steps = 39,
                        colors = SliderDefaults.colors(
                            thumbColor = AppColors.PrimaryPurple,
                            activeTrackColor = AppColors.PrimaryPurple
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("20cm", fontSize = 12.sp, color = AppColors.TextTertiary)
                        Text("30cm", fontSize = 12.sp, color = AppColors.PrimaryPurple, fontWeight = FontWeight.SemiBold)
                        Text("60cm", fontSize = 12.sp, color = AppColors.TextTertiary)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAlertDistanceChange(sliderVal.roundToInt())
                        showDistanceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDistanceDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 2: Alert Cooldown Picker
    if (showCooldownDialog) {
        val options = listOf(5, 10, 20, 30, 60, 120, 300)
        SingleChoiceDialog(
            title = "Alert Cooldown",
            subtitle = "Minimum wait time before showing the next Too Close reminder",
            options = options.map { it to formatCooldown(it) },
            selectedValue = settings.alertCooldownSec,
            onSelect = {
                onAlertCooldownChange(it)
                showCooldownDialog = false
            },
            onDismiss = { showCooldownDialog = false }
        )
    }

    // Dialog 3: Popup Duration Picker
    if (showDurationDialog) {
        val options = listOf(3, 5, 10, 0)
        SingleChoiceDialog(
            title = "Popup Duration",
            subtitle = "How long the warning popup remains visible before auto-dismissing",
            options = options.map { it to formatPopupDuration(it) },
            selectedValue = settings.popupDurationSec,
            onSelect = {
                onPopupDurationChange(it)
                showDurationDialog = false
            },
            onDismiss = { showDurationDialog = false }
        )
    }

    // Dialog 4: Camera Calibration at 30cm
    if (showCalibrationDialog) {
        var calibrationMessage by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            containerColor = Color.White,
            title = { Text("30cm Distance Calibration", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "Hold your phone at roughly 30cm (12 inches / forearm length) while Monitoring is turned ON, then tap Calibrate to tune readings for your front camera.",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AppColors.HeroLavender
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = liveState.currentDistanceCm?.let { "Live reading: ${it}cm" }
                                    ?: "Start Monitoring on Home tab first",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.PrimaryPurple
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Current factor: ${String.format("%.2fx", settings.calibrationFactor)}",
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                    }
                    if (calibrationMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = calibrationMessage!!,
                            fontSize = 13.sp,
                            color = AppColors.GreenAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = onCalibrateAt30Cm()
                        calibrationMessage = if (ok) {
                            "Calibrated to 30cm!"
                        } else {
                            "No face detected yet — turn on Monitoring and look at the screen."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
                ) { Text("Calibrate at 30cm") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onResetCalibration()
                        calibrationMessage = "Reset to 1.00x default"
                    }) { Text("Reset") }
                    TextButton(onClick = { showCalibrationDialog = false }) { Text("Close") }
                }
            }
        )
    }

    // Dialog 5: Monitoring Schedule
    if (showScheduleDialog) {
        ScheduleConfigDialog(
            initialEnabled = settings.scheduleEnabled,
            initialDays = settings.scheduleDays,
            initialStartMin = settings.scheduleStartMinutes,
            initialEndMin = settings.scheduleEndMinutes,
            onSave = { enabled, days, startMin, endMin ->
                onScheduleChange(enabled, days, startMin, endMin)
                showScheduleDialog = false
            },
            onDismiss = { showScheduleDialog = false }
        )
    }

    // Dialog 6: Night Mode Quiet Hours
    if (showNightModeDialog) {
        NightModeDialog(
            initialEnabled = settings.nightModeEnabled,
            initialStartMin = settings.nightStartMinutes,
            initialEndMin = settings.nightEndMinutes,
            onSave = { enabled, startMin, endMin ->
                onNightModeChange(enabled, startMin, endMin)
                showNightModeDialog = false
            },
            onDismiss = { showNightModeDialog = false }
        )
    }

    // Dialog 7: Confirm Reset Stats
    if (showResetStatsConfirm) {
        AlertDialog(
            onDismissRequest = { showResetStatsConfirm = false },
            containerColor = Color.White,
            title = { Text("Reset Statistics?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This clears today's record and 30-day alert history stored on your device.",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearStats()
                        showResetStatsConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.AlertRed)
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetStatsConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColors.TextSecondary,
        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
    )
}

@Composable
private fun SettingsCardGroup(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = AppColors.Surface,
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.8.dp,
        color = AppColors.CardBorder
    )
}

@Composable
private fun SettingsValueRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    value: String,
    valueColor: Color = AppColors.TextTertiary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = AppColors.TextPrimary
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary,
                    lineHeight = 16.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            color = valueColor,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(2.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = AppColors.TextTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppColors.PrimaryPurple,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFE2E2EC),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun <T> SingleChoiceDialog(
    title: String,
    subtitle: String,
    options: List<Pair<T, String>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(subtitle, fontSize = 13.sp, color = AppColors.TextSecondary)
                Spacer(modifier = Modifier.height(10.dp))
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(value) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = value == selectedValue,
                            onClick = { onSelect(value) },
                            colors = RadioButtonDefaults.colors(selectedColor = AppColors.PrimaryPurple)
                        )
                        Text(label, fontSize = 15.sp, color = AppColors.TextPrimary)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun ScheduleConfigDialog(
    initialEnabled: Boolean,
    initialDays: Set<Int>,
    initialStartMin: Int,
    initialEndMin: Int,
    onSave: (Boolean, Set<Int>, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var enabled by remember { mutableStateOf(initialEnabled) }
    var days by remember { mutableStateOf(initialDays) }
    var startHour by remember { mutableIntStateOf(initialStartMin / 60) }
    var endHour by remember { mutableIntStateOf(initialEndMin / 60) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Monitoring Schedule", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Schedule", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.PrimaryPurple
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Active Days", fontSize = 13.sp, color = AppColors.TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..7).forEach { day ->
                        val selected = day in days
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (selected) AppColors.PrimaryPurple else AppColors.HeroLavender)
                                .clickable {
                                    days = if (selected) days - day else days + day
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ScheduleEvaluator.shortDayLabel(day).take(1),
                                color = if (selected) Color.White else AppColors.PrimaryPurple,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Start Time: ${ScheduleEvaluator.formatMinutes(startHour * 60)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = startHour.toFloat(),
                    onValueChange = { startHour = it.roundToInt() },
                    valueRange = 0f..23f,
                    steps = 22,
                    colors = SliderDefaults.colors(
                        thumbColor = AppColors.PrimaryPurple,
                        activeTrackColor = AppColors.PrimaryPurple
                    )
                )
                Text(
                    text = "End Time: ${ScheduleEvaluator.formatMinutes(endHour * 60)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = endHour.toFloat(),
                    onValueChange = { endHour = it.roundToInt() },
                    valueRange = 0f..23f,
                    steps = 22,
                    colors = SliderDefaults.colors(
                        thumbColor = AppColors.PrimaryPurple,
                        activeTrackColor = AppColors.PrimaryPurple
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(enabled, days, startHour * 60, endHour * 60) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NightModeDialog(
    initialEnabled: Boolean,
    initialStartMin: Int,
    initialEndMin: Int,
    onSave: (Boolean, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var enabled by remember { mutableStateOf(initialEnabled) }
    var startHour by remember { mutableIntStateOf(initialStartMin / 60) }
    var endHour by remember { mutableIntStateOf(initialEndMin / 60) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Night Mode Quiet Hours", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pause alerts at night", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.PrimaryPurple
                        )
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Quiet Starts: ${ScheduleEvaluator.formatMinutes(startHour * 60)}",
                    fontSize = 13.sp
                )
                Slider(
                    value = startHour.toFloat(),
                    onValueChange = { startHour = it.roundToInt() },
                    valueRange = 18f..23f,
                    steps = 4,
                    colors = SliderDefaults.colors(
                        thumbColor = AppColors.PrimaryPurple,
                        activeTrackColor = AppColors.PrimaryPurple
                    )
                )
                Text(
                    text = "Quiet Ends: ${ScheduleEvaluator.formatMinutes(endHour * 60)}",
                    fontSize = 13.sp
                )
                Slider(
                    value = endHour.toFloat(),
                    onValueChange = { endHour = it.roundToInt() },
                    valueRange = 4f..11f,
                    steps = 6,
                    colors = SliderDefaults.colors(
                        thumbColor = AppColors.PrimaryPurple,
                        activeTrackColor = AppColors.PrimaryPurple
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(enabled, startHour * 60, endHour * 60) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatCooldown(sec: Int): String = when {
    sec >= 60 && sec % 60 == 0 -> "${sec / 60} min"
    else -> "$sec sec"
}

private fun formatPopupDuration(sec: Int): String = when (sec) {
    0 -> "Until moved away"
    else -> "$sec sec"
}
