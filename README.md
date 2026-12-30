# Vela Launcher

**Vela Launcher** (`com.vela.launcher`) is an independent, open-architecture native Android Home Screen & App Launcher built with **Kotlin** and **Jetpack Compose**, inspired by ergonomic one-handed launcher workflows and automatic app categorization.

> **Independence & Attribution**: Vela Launcher uses an original name, brand, constellation vector icon, color palettes, and clean-room Kotlin implementation. It does not copy or redistribute proprietary code, assets, or branding from any third-party launcher.

## Key Capabilities

- **Multi-Mode Home Screen**: Switch seamlessly between **Standard** (configurable Dock, multi-page workspace, circular scroll, real Popup/Fullscreen Folders, stickers, Layout Undo & Health Audit), **Minimal** (distraction-free text list), **Tiles** (sized tile board), and **Dashboard** (clock + analog dial, Gregorian & Hijri dates, tasks, countdowns, read-only device diagnostics).
- **Flexible App Page & Categorization**: Grid, Vertical List, and Text-Only drawer modes, 6 sort orders (A–Z, Z–A, Most Used, Recently Used, Install Date, Package Name), 14 auto-categories with overrides/exclusions, custom app labels, multi-select batch actions, Deep App Shortcuts, and fast A–Z / أ–ي scrubbing.
- **Smart Search & Offline Utilities**: Type-ahead search across apps, aliases, folders, launcher settings, and permission-gated contacts, plus inline math evaluation, **offline unit conversion** (`10 km to mi`), clipboard copy, voice search, and configurable web search engines.
- **Widgets & Widget Stacks**: Built-in Smart Widgets (Clock, Weather, Battery, Calendar, Notes, Media, Photos) + Android `AppWidgetHost` system widgets + swipeable **Widget Stacks**.
- **Themes, Monochrome, Fonts, Icons & Wallpapers**: Material You wallpaper color extraction (`androidx.palette`), curated presets, **Profiles & Modes** (Daily/Work/Focus/Tiles), monochrome icon filter, adaptive shapes, ADW/Nova Icon Packs, Liquid Glass glow, ambient rain, and wallpaper backup/restore.
- **RSS News Reader & Offline-Only Mode**: Built-in RSS 2.0 & Atom reader with optional **Offline-only mode** that blocks network feed fetches.
- **Gestures, Hotkeys & Notification Badges**: Configurable gesture triggers (including Dock toggle & Profile cycling), hardware keyboard hotkeys, and optional `NotificationListenerService` numeric/dot badges.
- **Privacy, PIN Lock & Backup**: Salted SHA-256 PIN-protected Hidden Apps vault and optional PIN lock on Launcher Preferences, plus versioned JSON backup export/import (`v1`/`v2`).
- **Full Arabic (RTL) & English (LTR) Support**: Native RTL mirroring, searchable Preferences, and localized UI across all screens.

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