# Vela Launcher

**Vela Launcher** (`com.vela.launcher`) is an independent, open-architecture native Android Home Screen & App Launcher built with **Kotlin** and **Jetpack Compose**, inspired by ergonomic one-handed launcher workflows and automatic app categorization.

> **Independence & Attribution**: Vela Launcher uses an original name, brand, constellation vector icon, color palettes, and clean-room Kotlin implementation. It does not copy or redistribute proprietary code, assets, or branding from any third-party launcher.

## Key Capabilities

- **One-Handed Ergonomic Home Screen**: Thumb-zone bottom dock/grid, multi-page workspace, edit mode (long-press), custom stickers, immersive mode toggle, and home layout sharing.
- **Automatic & Customizable App Categorization**: Groups installed apps into 14 smart categories (Communication, Internet, Games, Media, Photos, Productivity, Settings, Utilities, Shopping, Finance, Navigation, Lifestyle, Education, Other) with manual overrides, category reordering/hiding, custom categories, and fast A–Z / أ–ي alphabetical scrubbing.
- **Smart Search**: Instant type-ahead search across installed apps (Arabic & English), inline mathematical expression evaluator, permission-gated contacts search, quick system actions, search history controls, and configurable web search engines.
- **Widgets & Widget Stacks**: Built-in Smart Widgets (Clock, Weather, Battery, Calendar, Notes, Media, Photos) + Android `AppWidgetHost` system widgets + swipeable **Widget Stacks**.
- **Themes, Dynamic Colors, Fonts, Icons & Wallpapers**: Material You / dynamic wallpaper color extraction (`androidx.palette`), curated theme presets, Liquid Glass edge glow, ambient rain effect, adaptive icon mask shapes, ADW/Nova-compatible Icon Pack parser, and wallpaper backup/restore.
- **RSS News Reader**: Built-in RSS 2.0 & Atom reader with source management, validation, offline/empty states, and safe external link opening.
- **Gestures, Hotkeys & Notification Dots**: Configurable gesture triggers (double-tap lock, swipe down notifications, swipe up drawer, etc.), hardware keyboard hotkeys, and optional `NotificationListenerService` icon badges.
- **Privacy & Hidden Apps**: Salted SHA-256 PIN-protected Hidden Apps vault with lockout protection and explicit transparency about Android launcher boundaries.
- **Backup & Restore**: Versioned JSON backup export/import with schema validation and preview before applying.
- **Full Arabic (RTL) & English (LTR) Support**: Native RTL mirroring and localized UI across all screens.

## Tech Stack & SDK Targets

| Component | Value | Rationale |
|---|---|---|
| Language | Kotlin `2.0.21` | Modern Android standard with Coroutines & Serialization |
| UI | Jetpack Compose (BOM `2024.12.01`) + Material 3 | Declarative responsive layouts & RTL support |
| `minSdk` | `26` (Android 8.0) | Adaptive icons, `NotificationChannel`, `ShortcutManager`, modern `AppWidgetHost` |
| `compileSdk` / `targetSdk` | `35` (Android 15) | `RoleManager` (`ROLE_HOME`), edge-to-edge, Predictive Back, `READ_MEDIA_IMAGES` |
| Persistence | Jetpack DataStore + Kotlinx Serialization | Lightweight structured preferences & layout/backup persistence |
| Build | Gradle `8.11.1` / AGP `8.7.3` / JDK `17` | Reliable LTS toolchain compatible with GitHub Actions `ubuntu-latest` |

## Building & Testing

### Prerequisites
- JDK 17 (Temurin recommended)
- Android SDK Platform 35 & Build Tools

### Commands
```bash
# Run local JVM unit tests
./gradlew test

# Run Android Lint checks
./gradlew lint

# Build Debug APK (outputs to app/build/outputs/apk/debug/)
./gradlew assembleDebug
```

## GitHub Actions CI

Every push to `main`/`master` or `v*` tag (and manual `workflow_dispatch`) runs `.github/workflows/build-apk.yml`, which:
1. Validates the Gradle Wrapper
2. Executes `./gradlew test`
3. Executes `./gradlew lint`
4. Builds `./gradlew assembleDebug` and uploads the Debug APK + test/lint reports as workflow artifacts

## Documentation

- [`docs/FEATURE_TRACEABILITY.md`](docs/FEATURE_TRACEABILITY.md) — Requirement-by-requirement traceability matrix
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — Clean layered package & state architecture
- [`docs/TESTING.md`](docs/TESTING.md) — Automated unit test suite and manual device verification checklist
- [`docs/ANDROID_COMPATIBILITY.md`](docs/ANDROID_COMPATIBILITY.md) — Android API limits, permissions, and OEM constraints