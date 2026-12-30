# Android Compatibility & Platform Constraints

## 1. SDK Selection
- **`minSdk = 26` (Android 8.0 Oreo)**:
  - Required for `AdaptiveIconDrawable`, `ApplicationInfo.category`, `NotificationChannel`, and modern `ShortcutManager` pinning.
- **`compileSdk = 35` / `targetSdk = 35` (Android 15)**:
  - Required for `RoleManager.ROLE_HOME`, edge-to-edge system bar handling, Predictive Back (`enableOnBackInvokedCallback`), and granular `READ_MEDIA_IMAGES`.

## 2. Android Platform Limitations & Honest Alternatives

| Feature | Android Limitation | Vela Launcher Behavior |
|---|---|---|
| **Package Visibility** (Android 11+) | Apps cannot list other apps without `<queries>` or `QUERY_ALL_PACKAGES`. | Manifest declares both `<queries>` for `CATEGORY_LAUNCHER` / icon packs / widget configure and `QUERY_ALL_PACKAGES` (standard for Home Launchers on Google Play). |
| **Default Home App** | Third-party apps cannot silently set themselves as default Home. | Uses `RoleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)` on API 29+ and `Settings.ACTION_HOME_SETTINGS` on API 26–28. |
| **Lock Screen via Double Tap** | Locking screen without disabling biometric unlock requires Accessibility (`GLOBAL_ACTION_LOCK_SCREEN`, API 28+). | Implemented via optional `VelaAccessibilityService` (disabled by default); explains limitation clearly on API 26–27 or when service is disabled. |
| **Notification Badges** | Reading active notifications requires explicit user approval in Notification Access settings. | Implemented via optional `VelaNotificationListenerService`; only tracks active counts per package, never stores notification text. |
| **System Widgets (`AppWidgetHost`)** | Binding third-party widgets requires user consent via `AppWidgetManager.ACTION_APPWIDGET_BIND`. | Requests binding interactively, handles missing/uninstalled widget providers gracefully, and provides built-in Smart Widgets that work with zero extra permissions. |
| **Wallpaper Backup** | On Android 13+ with scoped storage and some OEMs, `WallpaperManager.getDrawable()` may fail if media permission is denied or live wallpaper is active. | Checks permissions first, detects live wallpapers (`wallpaperInfo != null`), and informs the user clearly if backup is unsupported for live wallpapers. |
| **Hidden Apps & PIN** | A launcher cannot uninstall-protect or block apps from Android System Settings or Private Space. | Clearly informs the user that hiding + PIN protects visibility inside Vela Launcher only, and does not replace OS-level Private Space (Android 15) or device lock. |
| **RAM / Background App Killing** | Launchers cannot genuinely boost RAM or force-stop other apps safely without root/system privileges. | Intentionally omitted (no fake "RAM booster" buttons). |
| **OEM Battery & Gesture Differences** | Samsung One UI, Xiaomi HyperOS, OPPO ColorOS, and Pixel Launcher handle third-party launcher recents animations and swipe-up navigation differently. | Respects system window insets (`WindowInsets.Type.systemBars()`) and avoids intercepting system navigation edge zones. |
