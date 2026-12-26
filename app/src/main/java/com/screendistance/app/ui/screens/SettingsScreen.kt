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
            text = "Preferences",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSectionLabel("Distance Sensing")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.Straighten,
                iconBg = AppColors.TealIconBg,
                iconTint = AppColors.PrimaryTeal,
                title = "Minimum Safe Distance",
                value = "${settings.alertDistanceCm} cm",
                onClick = { showDistanceDialog = true }
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Timer,
                iconBg = AppColors.AmberBg,
                iconTint = AppColors.AmberAccent,
                title = "Reminder Cooldown",
                value = formatCooldown(settings.alertCooldownSec),
                onClick = { showCooldownDialog = true }
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Tune,
                iconBg = AppColors.InfoSkyBg,
                iconTint = AppColors.InfoSky,
                title = "30cm Lens Calibration",
                subtitle = "Match distance scale to your front camera",
                value = String.format("%.2fx", settings.calibrationFactor),
                onClick = { showCalibrationDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSectionLabel("Reminder Behavior")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.Timer,
                iconBg = AppColors.TealIconBg,
                iconTint = AppColors.PrimaryTeal,
                title = "Popup Duration",
                value = formatPopupDuration(settings.popupDurationSec),
                onClick = { showDurationDialog = true }
            )
            SettingsDivider()
            SettingsToggleRow(
                icon = Icons.Rounded.Vibration,
                iconBg = AppColors.AlertCoralBg,
                iconTint = AppColors.AlertCoral,
                title = "Haptic Vibration",
                checked = settings.vibrationAlertEnabled,
                onCheckedChange = onVibrationChange
            )
            SettingsDivider()
            SettingsToggleRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                iconBg = AppColors.SageBg,
                iconTint = AppColors.SageAccent,
                title = "Audio Chime",
                checked = settings.soundAlertEnabled,
                onCheckedChange = onSoundChange
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSectionLabel("Auto Schedule")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.Schedule,
                iconBg = AppColors.InfoSkyBg,
                iconTint = AppColors.InfoSky,
                title = "Active Hours Schedule",
                subtitle = "Automatically enable guard on chosen days & times",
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
                iconBg = AppColors.HeroTint,
                iconTint = AppColors.DeepTeal,
                title = "Night Quiet Hours",
                subtitle = "Suppress popups while resting at night",
                value = if (settings.nightModeEnabled) {
                    "${ScheduleEvaluator.formatMinutes(settings.nightStartMinutes)}–${ScheduleEvaluator.formatMinutes(settings.nightEndMinutes)}"
                } else {
                    "Off"
                },
                onClick = { showNightModeDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSectionLabel("Permissions & Diagnostics")
        SettingsCardGroup {
            SettingsValueRow(
                icon = Icons.Rounded.CameraAlt,
                iconBg = AppColors.InfoSkyBg,
                iconTint = AppColors.InfoSky,
                title = "Front Camera Access",
                subtitle = "Processed 100% on-device, never recorded",
                value = if (hasCameraPermission) "Allowed" else "Grant",
                valueColor = if (hasCameraPermission) AppColors.SageAccent else AppColors.AlertCoral,
                onClick = onRequestCameraPermission
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Layers,
                iconBg = AppColors.TealIconBg,
                iconTint = AppColors.PrimaryTeal,
                title = "Display Over Other Apps",
                subtitle = "Shows distance popup while using any app",
                value = if (hasOverlayPermission) "Allowed" else "Enable",
                valueColor = if (hasOverlayPermission) AppColors.SageAccent else AppColors.AlertCoral,
                onClick = onRequestOverlayPermission
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.NotificationsActive,
                iconBg = AppColors.AmberBg,
                iconTint = AppColors.AmberAccent,
                title = "Status Bar Notification",
                value = if (hasNotificationPermission) "Allowed" else "Allow",
                valueColor = if (hasNotificationPermission) AppColors.SageAccent else AppColors.AlertCoral,
                onClick = onRequestNotificationPermission
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.Visibility,
                iconBg = AppColors.HeroTint,
                iconTint = AppColors.PrimaryTeal,
                title = "Test Alert Popup",
                subtitle = "Preview the floating distance warning card",
                value = "Preview",
                valueColor = AppColors.PrimaryTeal,
                onClick = onPreviewAlert
            )
            SettingsDivider()
            SettingsValueRow(
                icon = Icons.Rounded.DeleteOutline,
                iconBg = AppColors.AlertCoralBg,
                iconTint = AppColors.AlertCoral,
                title = "Clear Local History",
                value = "Reset",
                valueColor = AppColors.AlertCoral,
                onClick = { showResetStatsConfirm = true }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }

    if (showDistanceDialog) {
        var sliderVal by remember { mutableFloatStateOf(settings.alertDistanceCm.toFloat()) }
        AlertDialog(
            onDismissRequest = { showDistanceDialog = false },
            containerColor = Color.White,
            title = { Text("Minimum Safe Distance", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${sliderVal.roundToInt()} cm",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.PrimaryTeal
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
                            thumbColor = AppColors.PrimaryTeal,
                            activeTrackColor = AppColors.PrimaryTeal
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("20cm", fontSize = 12.sp, color = AppColors.TextTertiary)
                        Text("30cm", fontSize = 12.sp, color = AppColors.PrimaryTeal, fontWeight = FontWeight.SemiBold)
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
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryTeal)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDistanceDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCooldownDialog) {
        val options = listOf(5, 10, 20, 30, 60, 120, 300)
        SingleChoiceDialog(
            title = "Reminder Cooldown",
            subtitle = "Minimum wait time before showing the next distance reminder",
            options = options.map { it to formatCooldown(it) },
            selectedValue = settings.alertCooldownSec,
            onSelect = {
                onAlertCooldownChange(it)
                showCooldownDialog = false
            },
            onDismiss = { showCooldownDialog = false }
        )
    }

    if (showDurationDialog) {
        val options = listOf(3, 5, 10, 0)
        SingleChoiceDialog(
            title = "Popup Duration",
            subtitle = "How long the warning card remains visible before auto-dismissing",
            options = options.map { it to formatPopupDuration(it) },
            selectedValue = settings.popupDurationSec,
            onSelect = {
                onPopupDurationChange(it)
                showDurationDialog = false
            },
            onDismiss = { showDurationDialog = false }
        )
    }

    if (showCalibrationDialog) {
        var calibrationMessage by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            containerColor = Color.White,
            title = { Text("30cm Lens Calibration", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "Hold your phone at roughly 30cm (12 inches / forearm length) while Distance Guard is ON, then tap Calibrate to tune readings for your front camera.",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AppColors.HeroTint
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = liveState.currentDistanceCm?.let { "Live reading: ${it} cm" }
                                    ?: "Turn on Distance Guard on Home tab first",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.DeepTeal
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Current scale: ${String.format("%.2fx", settings.calibrationFactor)}",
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
                            color = AppColors.SageAccent,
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
                            "No face detected yet — enable guard and look at the screen."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryTeal)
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

    if (showResetStatsConfirm) {
        AlertDialog(
            onDismissRequest = { showResetStatsConfirm = false },
            containerColor = Color.White,
            title = { Text("Clear Local History?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This clears today's summary and 30-day alert history stored on your device.",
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
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.AlertCoral)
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
        color = AppColors.DeepTeal,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCardGroup(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
    valueColor: Color = AppColors.TextSecondary,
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
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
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
            fontSize = 13.sp,
            color = valueColor,
            fontWeight = FontWeight.SemiBold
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
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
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
                checkedTrackColor = AppColors.PrimaryTeal,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCEDAD8),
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
                            colors = RadioButtonDefaults.colors(selectedColor = AppColors.PrimaryTeal)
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
        title = { Text("Active Hours Schedule", fontWeight = FontWeight.Bold) },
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
                            checkedTrackColor = AppColors.PrimaryTeal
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
                                .background(if (selected) AppColors.PrimaryTeal else AppColors.HeroTint)
                                .clickable {
                                    days = if (selected) days - day else days + day
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ScheduleEvaluator.shortDayLabel(day).take(1),
                                color = if (selected) Color.White else AppColors.DeepTeal,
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
                        thumbColor = AppColors.PrimaryTeal,
                        activeTrackColor = AppColors.PrimaryTeal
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
                        thumbColor = AppColors.PrimaryTeal,
                        activeTrackColor = AppColors.PrimaryTeal
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(enabled, days, startHour * 60, endHour * 60) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryTeal)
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
        title = { Text("Night Quiet Hours", fontWeight = FontWeight.Bold) },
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
                            checkedTrackColor = AppColors.PrimaryTeal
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
                        thumbColor = AppColors.PrimaryTeal,
                        activeTrackColor = AppColors.PrimaryTeal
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
                        thumbColor = AppColors.PrimaryTeal,
                        activeTrackColor = AppColors.PrimaryTeal
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(enabled, startHour * 60, endHour * 60) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryTeal)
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
