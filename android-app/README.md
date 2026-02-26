# refs-disein — Android App

Pinterest-inspired creative gallery app for Android.

## Quick Start (Android Studio)

1. **Clone the repo** and open `android-app/` as the project root in Android Studio.
2. **Copy** `local.properties.example` → `local.properties` and fill in your SDK path + Pinterest credentials.
3. Click **Run ▶** or run from terminal:

```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

4. **Install on device:**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Requirements

| Requirement          | Version        |
|----------------------|----------------|
| Android Studio       | Ladybug 2024.2+ |
| JDK                  | 17+            |
| Gradle               | 8.9            |
| Android Gradle Plugin| 8.5.2          |
| Min Android SDK      | 26 (Android 8.0)|
| Target SDK           | 35             |

## Phase 0 — What's Running Now

The app currently wraps all **9 HTML mockup screens** in a full-screen WebView, wired to the Compose navigation graph. Tapping links between screens navigates through the real `NavHost` — the routing plumbing is live even before Compose UI screens are built.

This is the deliberate Phase 0 strategy: ship a clickable prototype on real hardware immediately, then replace WebView screens with Compose screens one-by-one in Phases 1–9.

## Project Structure

```
android-app/
├── app/src/main/
│   ├── kotlin/com/refsdesign/
│   │   ├── App.kt                  # @HiltAndroidApp
│   │   ├── MainActivity.kt         # Edge-to-edge Compose host
│   │   └── ui/
│   │       ├── navigation/NavGraph.kt
│   │       ├── screen/GalleryScreen.kt (WebView + MockupViewerScreen)
│   │       └── theme/              # Material 3 dark theme, colors, typography
│   ├── assets/mockups/             # All 9 HTML screens + index
│   └── res/
│       ├── xml/network_security_config.xml
│       ├── xml/backup_rules.xml
│       └── drawable/ic_launcher_*.xml
├── gradle/
│   ├── libs.versions.toml          # Version catalog
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── proguard-rules.pro
└── local.properties.example
```

## Implementation Phases

See [IMPLEMENTATION_PLAN.md](../IMPLEMENTATION_PLAN.md) for the full 9-phase roadmap.

Current state: **Phase 0 complete** — compilable skeleton with working nav graph and interactive mockups bundled as assets.
