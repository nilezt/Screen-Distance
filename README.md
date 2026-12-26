# Screen Distance (Android Native)

A native Android clone of iOS **Screen Distance** and the **Screen Distance** companion app, built with **Kotlin**, **Jetpack Compose (Material 3)**, **CameraX**, **Google ML Kit Face Detection**, **Room**, **DataStore**, and **WorkManager**.

All face and distance calculations run **100% on-device** with zero network permissions or data uploads.

## 1-Tap Android APK Download
Download and install directly on your Android phone (built automatically by GitHub Actions):
- **Latest Debug APK:** https://github.com/nilezt/Screen-Distance/releases/download/latest-debug/ScreenDistance-debug.apk
- **Release Page:** https://github.com/nilezt/Screen-Distance/releases/tag/latest-debug

## Key Features
- **Live Eye-to-Screen Distance Estimation**: Uses front-camera Camera2 optical intrinsics (focal length & sensor physical dimensions) + on-device ML Kit eye landmarks (inter-pupillary distance with face-width fallback) + median/EMA smoothing and 1-tap 30cm calibration.
- **System-Wide "Too close!" Floating Reminder**: Background foreground service (`DistanceMonitorService`) with screen-off auto-pause and a dark floating `SYSTEM_ALERT_WINDOW` popup card featuring the animated purple cloud mascot, configurable threshold (`20–60cm`, default `30cm`), alert cooldown (`20 sec`), popup duration (`3 sec` / `Until moved away`), vibration, and sound alerts.
- **5-Tab Interface**:
  1. **Eye Test (`Self-Check`)**: Unlocked interactive **Amsler Grid**, **Dry Eye Test** (blink stopwatch + symptom check), and **Eye Fatigue** check.
  2. **Stats (`In-Depth Stats`)**: Total monitoring time, Eye Health Score (`0–100 pts`), week-over-week trend comparison, interactive **30-Day Warning Heatmap**, and **30-Day Warning Trend** chart.
  3. **Home (`Screen Distance`)**: Live distance readout (`cm`), monitoring switch, reactive cloud mascot, and Today's Record (Alerts, Avg. Distance, Monitoring time).
  4. **Health (`Eye Health`)**: Interactive **20-20-20 Rule Timer**, guided eye relaxation exercises, and ergonomic viewing distance guide.
  5. **Settings**: Alert Distance, Alert Cooldown, 30cm Camera Calibration, Popup Duration, Vibration & Sound toggles, Monitoring Schedule (days & hours), Night Mode quiet hours, and permission controls.

## Opening in Android Studio
1. Open **Android Studio** (Ladybug 2024.2+ recommended, JDK 17+).
2. Select **File → Open** and choose the cloned `Screen-Distance` folder.
3. Let Gradle sync and run on a physical Android device (API 26+) with a front camera.

## Building & Testing from CLI
```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```
The compiled debug APK is written to:
`app/build/outputs/apk/debug/app-debug.apk`
