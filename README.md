# ViewSafe — Screen Distance Guard (Android Native)

An original native Android eye-distance protection app inspired by iOS Screen Distance, built with **Kotlin**, **Jetpack Compose (Material 3)**, **CameraX**, **Google ML Kit Face Detection**, **Room**, **DataStore**, and **WorkManager**.

All face and distance calculations run **100% on-device** with zero network permissions or data uploads.

## 1-Tap Android APK Download
Download and install directly on your Android phone (built automatically by GitHub Actions):
- **Latest Debug APK:** https://github.com/nilezt/Screen-Distance/releases/download/latest-debug/ScreenDistance-debug.apk
- **Release Page:** https://github.com/nilezt/Screen-Distance/releases/tag/latest-debug

## Key Features
- **Live Eye-to-Screen Distance Gauge**: Circular optical distance arc meter using front-camera Camera2 intrinsics + on-device ML Kit eye landmarks (with face-width fallback), median/EMA smoothing, and 1-tap 30cm calibration.
- **System-Wide Floating Distance Reminder**: Background foreground service (`DistanceMonitorService`) with screen-off auto-pause and a Midnight-Teal `SYSTEM_ALERT_WINDOW` overlay card featuring a live target-distance bar, configurable threshold (`20–60cm`, default `30cm`), cooldown (`20 sec`), popup duration (`3 sec` / `Until moved away`), haptic vibration, and optional audio chime.
- **5-Tab Ocean Teal Interface**:
  1. **Guard**: Live circular distance gauge (`cm`), guard toggle, and asymmetric bento daily summary.
  2. **Insights**: Midnight-Teal KPI strip (Health Score, Guard Time, 30d Alerts), weekly comparison, interactive **30-Day Alert Calendar** (Teal → Gold → Coral heatmap), and trend curve.
  3. **Check**: Offline **Amsler Grid Check**, **Dry Eye Comfort Test**, and **Digital Strain Index**.
  4. **Care**: Interactive **20-20-20 Rule Timer**, guided eye relaxation exercises, and ergonomic viewing distance reference.
  5. **Prefs**: Safe Distance, Cooldown, 30cm Lens Calibration, Popup Duration, Haptics & Chime, Active Hours Schedule, Night Quiet Hours, and permission diagnostics.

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
