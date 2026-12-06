# Battery Manager

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)

A modern Android battery monitoring app built with **Kotlin** and **Jetpack Compose**. Track real-time charging and discharging speeds, battery health metrics, power consumption, and live stats from a custom needle gauge or home screen widget.

---

## Features

- **Real-Time Charging & Discharging Gauge:** Custom Jetpack Compose `Canvas` semi-circular needle meter showing live current (`mA`), power (`W`), and dynamic scale adjustment for fast chargers.
- **Battery Capacity & Health Overview:** Displays current percentage, charging source (AC, USB, Wireless), average current, and battery capacity details.
- **Interactive Metric Grid:** Mini arc gauges for voltage, temperature, and battery level—tap any metric card to inspect full details in a modal bottom sheet.
- **Temperature Unit Toggle:** Switch between Celsius (`°C`) and Fahrenheit (`°F`) on the fly.
- **Live Monitoring Service:** Optional background foreground service (`BatteryService`) for continuous real-time tracking via notification.
- **Home Screen Widget:** View live battery percentage, charging status, current (`+mA`), wattage (`W`), power source, and average current right from your home screen.
- **Session Stats Reset:** Reset tracked statistics anytime from the controls card.

---

## Screenshots

<!-- Upload screenshots to a `screenshots/` folder in your repo and update the filenames below -->
| Dashboard & Gauge | Detailed Metrics | Home Screen Widget |
| :---: | :---: | :---: |
| ![Dashboard](screenshots/dashboard.png) | ![Metrics](screenshots/metrics.png) | ![Widget](screenshots/widget.png) |

---

## Tech Stack & Architecture

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3) & Custom `Canvas` Graphics
- **Architecture:** MVVM (`BatteryViewModel` + `StateFlow` with `collectAsStateWithLifecycle`)
- **System APIs:** Android `BatteryManager`, Foreground Service, App Widgets (XML)

```text
com.example.batterymanager
├── data/
│   ├── BatteryInfo.kt          # Battery telemetry data model
│   └── BatteryMonitor.kt       # Hardware & BatteryManager readings
├── service/
│   └── BatteryService.kt       # Foreground live monitoring service
├── ui/
│   ├── components/             # Custom gauges, capacity card, metric grid & bottom sheets
│   ├── theme/                  # Material 3 colors & typography
│   ├── MainScreen.kt           # Primary dashboard screen
│   └── SettingsScreen.kt       # App preferences
├── viewmodel/
│   └── BatteryViewModel.kt     # UI state & service controls
├── widget/                     # Home screen widget provider
└── MainActivity.kt
```

---

## Download & Install (APK)

1. Go to the [**Releases**](https://github.com/Rohit7654/BatteryManager/releases/tag/v1.0.0) page.
2. Download the latest `app-release.apk` under **Assets**.
3. Open the downloaded APK on your Android device.
4. Enable **Install unknown apps** for your browser or file manager if prompted.
5. If Google Play Protect shows a warning (since this is a direct GitHub release), tap **More details → Install anyway**.

---

## Build from Source

1. Clone the repository:
   ```bash
   git clone [https://github.com/Rohit7654/BatteryManager.git]
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync all dependencies.
4. Connect a physical Android device (emulators report static mock battery values) and click **Run**.

---

## Notes & Permissions

- **Notifications (`POST_NOTIFICATIONS`):** Requested on Android 13+ only when you enable the live monitoring foreground service.
- **Hardware Accuracy:** Battery current (`BATTERY_PROPERTY_CURRENT_NOW`) is reported directly by the device's hardware controller. Readings and sign conventions can vary slightly across manufacturers (Samsung, Xiaomi, OnePlus, etc.).

---

## License

This project is open source and available under the [MIT License](LICENSE).
