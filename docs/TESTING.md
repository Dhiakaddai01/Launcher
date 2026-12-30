# Testing Strategy & Verification Report

## 1. Automated JVM Unit Tests (`app/src/test/java/com/vela/launcher/`)

All pure-Kotlin domain engines are verified with JUnit 4 + `kotlinx-coroutines-test`:

| Test Suite | Coverage |
|---|---|
| `AppCategorizerTest.kt` | Package/keyword/system category classification, manual overrides, auto-categorize exclusion, removed app cleanup |
| `MathEvaluatorTest.kt` | Operator precedence, parentheses, decimals, unary minus, division-by-zero error, ignoring non-math words/phone numbers |
| `UnitConverterTest.kt` | Length, mass, temperature, data size conversions and invalid unit/query rejection |
| `SearchEngineTest.kt` | English & Arabic app/alias matching, folder/setting hits, unit conversion, relevance ranking, hidden app filtering, search history |
| `LayoutInspectorTest.kt` | Broken shortcuts, duplicate page shortcuts, hidden pinned apps, and empty folder audit & repair |
| `LayoutUndoManagerTest.kt` | Bounded LIFO undo history stack for Home layout edits |
| `PinSecurityTest.kt` | Salted SHA-256 hashing (no plaintext storage), PIN validation, lockout after repeated failures, change/reset flow |
| `BackupManagerTest.kt` | Export & restore round-trip (schema v1 & v2), folder counts, unsupported schema version rejection, malformed JSON handling, uninstalled app pruning |
| `RssParserTest.kt` | RSS 2.0 & Atom feed parsing, missing fields, malformed XML error recovery |
| `ThemeEngineTest.kt` | Contrast ratio check (preventing unreadable text), wallpaper accent adaptation, manual theme override |
| `GestureEngineTest.kt` | Gesture trigger/action conflict detection, hotkey uniqueness validation |

### Running Locally or in CI
```bash
./gradlew test
./gradlew lint
./gradlew assembleDebug
```

## 2. Environment Honesty Statement

- This repository was generated in an environment without an attached Android emulator or physical Android device (and initially in a Node.js container without local JDK/Android SDK binaries).
- **CI Verification**: `.github/workflows/build-apk.yml` executes `./gradlew test`, `./gradlew lint`, and `./gradlew assembleDebug` on `ubuntu-latest` with Temurin JDK 17.
- **Manual Device / Emulator Verification Required** (cannot be proven by JVM unit tests or APK build alone):
  1. Setting Vela Launcher as the default Home app via `RoleManager` (`ROLE_HOME`) on Android 10–15.
  2. Querying real installed packages across Personal and Work Profiles (`LauncherApps`).
  3. Installing/uninstalling an external APK and confirming live list updates via `PackageChangeReceiver`.
  4. Binding and resizing real third-party `AppWidgetHost` system widgets.
  5. Enabling `VelaAccessibilityService` to verify double-tap lock screen (API 28+) and notification shade expansion.
  6. Enabling `VelaNotificationListenerService` to verify live notification dots on app icons.
  7. Granting and denying `READ_CONTACTS` and `READ_MEDIA_IMAGES` at runtime to verify permission dialogs and fallback cards.
  8. Backing up and restoring the device wallpaper via `WallpaperManager`.
  9. Testing TalkBack focus order, font scaling, display cutouts, immersive mode, and Arabic RTL layout on physical hardware.
