# Architecture Overview — Vela Launcher

Vela Launcher follows a unidirectional data-flow (UDF) layered architecture separating pure Kotlin domain logic from Android framework bindings and Jetpack Compose UI.

```
com.vela.launcher
├── MainActivity.kt                  # Single-task Home Activity, insets, immersive mode, hotkeys
├── VelaApplication.kt               # Application container & repository graph
├── domain/
│   ├── model/
│   │   └── AppModels.kt             # Immutable state models, categories, widgets, stickers, settings, backup schema
│   └── engine/
│       ├── AppCategorizer.kt        # Deterministic + Android category classification & custom category rules
│       ├── MathEvaluator.kt         # Safe recursive-descent arithmetic evaluator
│       ├── UnitConverter.kt         # Offline unit converter (length, mass, temp, data, time)
│       ├── SearchEngine.kt          # Unified local app/alias/folder/settings/contact/math/unit/web ranking
│       ├── LayoutInspector.kt       # Home layout health audit & repair for broken/duplicate/empty items
│       ├── LayoutUndoManager.kt     # Bounded 20-step undo history for Home shortcuts and folders
│       ├── RssParser.kt             # Pure JDK DOM RSS 2.0 & Atom feed parser
│       ├── PinSecurity.kt           # Salted SHA-256 PIN hashing & brute-force lockout policy
│       ├── BackupManager.kt         # Versioned JSON backup (v1/v2) validation & merge/restore
│       ├── ThemeEngine.kt           # Dynamic color adaptation, contrast guard & palette definitions
│       └── GestureEngine.kt         # Gesture & hotkey conflict detection and action dispatch
├── data/
│   ├── LauncherPreferencesRepository.kt # DataStore persistence for layout, folders, tiles, tasks, profiles, PIN, history
│   ├── InstalledAppsRepository.kt   # LauncherApps + Deep App Shortcuts + Play Store link + LRU icon cache + Work Profile
│   ├── IconPackRepository.kt        # ADW/Nova appfilter.xml icon pack discovery & icon resolution
│   ├── ContactsRepository.kt        # Permission-gated ContactsContract query
│   ├── WallpaperRepository.kt       # Wallpaper backup/restore & Palette extraction
│   ├── WidgetsRepository.kt         # AppWidgetHost/AppWidgetManager & Widget Stack state
│   ├── NewsRepository.kt            # Network RSS fetching with offline-only mode & error states
│   └── ShareLayoutHelper.kt         # Privacy-safe layout snapshot rendering & FileProvider intent
├── system/
│   ├── DefaultLauncherHelper.kt     # RoleManager (API 29+) & Settings fallback
│   ├── PackageChangeReceiver.kt     # Dynamic package add/remove/update receiver
│   ├── VelaAccessibilityService.kt  # Optional global actions (Lock Screen, Notification Shade)
│   └── VelaNotificationListenerService.kt # Optional notification count badge flow
└── ui/
    ├── LauncherViewModel.kt         # Central StateFlow coordinator, diagnostics, undo, profiles & folders
    ├── i18n/LocalizedStrings.kt     # Runtime EN/AR strings & RTL helpers
    ├── theme/VelaTheme.kt           # Material 3 dynamic theme & typography
    ├── components/                  # AppIconView (monochrome/badges/labels), AmbientEffects, PinDialog
    ├── onboarding/OnboardingScreen.kt
    ├── home/HomeScreen.kt           # Standard / Minimal / Tiles / Dashboard modes, Dock, Folders, Hijri Clock, Tasks, Undo/Audit
    ├── drawer/AppPageScreen.kt      # Grid / Vertical List / Text-Only drawer, 6 sort modes, multi-select, deep shortcuts
    ├── search/SearchScreen.kt       # Smart Search with math, unit converter, folders, settings hits, voice search
    ├── news/NewsScreen.kt           # RSS News Reader & feed management
    ├── widgets/WidgetsPanel.kt      # Smart Widgets, System AppWidgets, & swipeable Widget Stacks
    └── settings/PreferencesScreen.kt# Searchable Preferences, Profiles, Dock, Dashboard, Privacy & Backup hub
```

## Design Principles

1. **Testability**: All business logic (`AppCategorizer`, `MathEvaluator`, `SearchEngine`, `RssParser`, `PinSecurity`, `BackupManager`, `ThemeEngine`, `GestureEngine`) lives in pure Kotlin classes without hard Android UI coupling, enabling fast JVM unit testing in CI.
2. **Permission Minimization**: Sensitive permissions (`READ_CONTACTS`, `READ_MEDIA_IMAGES`, Accessibility, Notification Listener) are never requested on cold boot; each screen checks permission state and displays an inline explanation + graceful fallback if denied.
3. **One-Handed Ergonomics**: Primary dock icons, category tabs, search bar access, and drawer navigation sit in the lower 45% thumb zone, and mirror naturally in RTL (`ar`).
4. **No Fake Success**: Actions requiring system binding (`AppWidgetHost`, `RoleManager`, `AccessibilityService`) report actual system availability and guide the user to the official Android settings screen.
