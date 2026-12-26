package com.screendistance.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.screendistance.app.ui.ScreenDistanceViewModel
import com.screendistance.app.ui.components.TooClosePopupDialog
import com.screendistance.app.ui.screens.EyeTestScreen
import com.screendistance.app.ui.screens.HealthScreen
import com.screendistance.app.ui.screens.HomeScreen
import com.screendistance.app.ui.screens.SettingsScreen
import com.screendistance.app.ui.screens.StatsScreen
import com.screendistance.app.ui.theme.AppColors
import com.screendistance.app.ui.theme.ScreenDistanceTheme

private data class BottomNavTab(
    val index: Int,
    val label: String,
    val icon: ImageVector
)

// Left-to-right navigation order starting with Guard (Home)
private val NAV_TABS = listOf(
    BottomNavTab(MainActivity.TAB_HOME, "Guard", Icons.Rounded.Shield),
    BottomNavTab(MainActivity.TAB_STATS, "Insights", Icons.Rounded.BarChart),
    BottomNavTab(MainActivity.TAB_EYE_TEST, "Check", Icons.Rounded.RemoveRedEye),
    BottomNavTab(MainActivity.TAB_HEALTH, "Care", Icons.Rounded.FavoriteBorder),
    BottomNavTab(MainActivity.TAB_SETTINGS, "Prefs", Icons.Rounded.Tune)
)

class MainActivity : ComponentActivity() {

    private var requestedTabState = mutableIntStateOf(TAB_HOME)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntentTab(intent)

        setContent {
            ScreenDistanceTheme {
                ScreenDistanceAppRoot(
                    selectedTab = requestedTabState.intValue,
                    onSelectTab = { requestedTabState.intValue = it }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntentTab(intent)
    }

    private fun handleIntentTab(intent: Intent?) {
        val tab = intent?.getIntExtra(EXTRA_OPEN_TAB, -1) ?: -1
        if (tab in 0..4) {
            requestedTabState.intValue = tab
        }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val TAB_HOME = 0
        const val TAB_STATS = 1
        const val TAB_EYE_TEST = 2
        const val TAB_HEALTH = 3
        const val TAB_SETTINGS = 4
    }
}

@Composable
private fun ScreenDistanceAppRoot(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    viewModel: ScreenDistanceViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    fun checkCamera() = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    fun checkNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun checkOverlay() = Settings.canDrawOverlays(context)

    var hasCamera by remember { mutableStateOf(checkCamera()) }
    var hasOverlay by remember { mutableStateOf(checkOverlay()) }
    var hasNotification by remember { mutableStateOf(checkNotifications()) }
    var pendingStartAfterCameraGrant by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCamera = checkCamera()
                hasOverlay = checkOverlay()
                hasNotification = checkNotifications()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotification = granted || checkNotifications()
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCamera = granted
        if (granted && pendingStartAfterCameraGrant) {
            pendingStartAfterCameraGrant = false
            viewModel.setMonitoringActive(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !checkNotifications()) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            pendingStartAfterCameraGrant = false
        }
    }

    fun openOverlaySettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    fun handleToggleMonitoring(enable: Boolean) {
        if (!enable) {
            viewModel.setMonitoringActive(false)
            return
        }
        if (checkCamera()) {
            viewModel.setMonitoringActive(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !checkNotifications()) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            pendingStartAfterCameraGrant = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 0.8.dp, color = AppColors.CardBorder)
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 0.dp
                ) {
                    NAV_TABS.forEach { tab ->
                        val selected = selectedTab == tab.index
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onSelectTab(tab.index) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AppColors.PrimaryTeal,
                                selectedTextColor = AppColors.PrimaryTeal,
                                indicatorColor = AppColors.SoftAccentPill,
                                unselectedIconColor = AppColors.TextTertiary,
                                unselectedTextColor = AppColors.TextTertiary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                MainActivity.TAB_HOME -> HomeScreen(
                    uiState = uiState,
                    hasCameraPermission = hasCamera,
                    hasOverlayPermission = hasOverlay,
                    onToggleMonitoring = ::handleToggleMonitoring,
                    onRequestPermissions = {
                        if (!hasCamera) {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        } else if (!hasOverlay) {
                            openOverlaySettings()
                        }
                    },
                    onOpenStats = { onSelectTab(MainActivity.TAB_STATS) },
                    onOpenSettings = { onSelectTab(MainActivity.TAB_SETTINGS) },
                    onPreviewAlert = viewModel::previewTooCloseAlert
                )
                MainActivity.TAB_STATS -> StatsScreen(
                    overview = uiState.statsOverview,
                    onRefresh = viewModel::refreshStats
                )
                MainActivity.TAB_EYE_TEST -> EyeTestScreen(
                    recentResults = uiState.eyeTestResults,
                    todayAlerts = uiState.todayStats.alertCount,
                    onSaveResult = viewModel::saveEyeTestResult
                )
                MainActivity.TAB_HEALTH -> HealthScreen(
                    alertDistanceCm = uiState.settings.alertDistanceCm
                )
                MainActivity.TAB_SETTINGS -> SettingsScreen(
                    settings = uiState.settings,
                    liveState = uiState.live,
                    hasCameraPermission = hasCamera,
                    hasOverlayPermission = hasOverlay,
                    hasNotificationPermission = hasNotification,
                    onAlertDistanceChange = viewModel::updateAlertDistance,
                    onAlertCooldownChange = viewModel::updateAlertCooldown,
                    onPopupDurationChange = viewModel::updatePopupDuration,
                    onVibrationChange = viewModel::updateVibrationAlert,
                    onSoundChange = viewModel::updateSoundAlert,
                    onScheduleChange = viewModel::updateSchedule,
                    onNightModeChange = viewModel::updateNightMode,
                    onCalibrateAt30Cm = { viewModel.calibrateAtKnownDistance(30f) },
                    onResetCalibration = viewModel::resetCalibration,
                    onRequestCameraPermission = {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onRequestOverlayPermission = ::openOverlaySettings,
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onPreviewAlert = viewModel::previewTooCloseAlert,
                    onClearStats = viewModel::clearAllStats
                )
            }
        }
    }

    val activeAlert = uiState.live.activeAlert
    if (activeAlert != null && (!hasOverlay || !uiState.live.isServiceRunning)) {
        TooClosePopupDialog(
            alert = activeAlert,
            onOpenSettings = {
                viewModel.dismissActiveAlert()
                onSelectTab(MainActivity.TAB_SETTINGS)
            },
            onDismiss = viewModel::dismissActiveAlert
        )
    }
}
