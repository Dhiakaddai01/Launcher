# Feature Traceability Matrix

Status definitions:
- `implemented`: Code, UI, and state wiring written in Kotlin/Compose.
- `tested`: Covered by automated JVM unit tests (`./gradlew test`) in addition to implementation.
- `device_verification_required`: Relies on Android OS system services (`RoleManager`, `AppWidgetHost`, `AccessibilityService`, `NotificationListenerService`, `WallpaperManager`, `ContactsContract`) and must be verified on a real Android device or emulator.

| ID | Spec Section | Feature | Implementation Files | Test / Verification | Status |
|---|---|---|---|---|---|
| `F-01` | §1, §2.1, §4 | Home Screen, multi-page workspace, edit mode, one-handed thumb zone | `ui/home/HomeScreen.kt`, `ui/LauncherViewModel.kt`, `domain/model/AppModels.kt` | `LayoutBackupTest.kt` + device UI check | `implemented` (`device_verification_required`) |
| `F-02` | §2.2, §3 | Auto-categorization (14 categories), manual overrides, category order/visibility, custom categories | `domain/engine/AppCategorizer.kt`, `ui/drawer/AppPageScreen.kt`, `data/InstalledAppsRepository.kt` | `AppCategorizerTest.kt` | `tested` |
| `F-03` | §2.2, §3.5 | App discovery, Work Profile / cloned app handling, install/uninstall broadcast updates, A–Z / أ–ي scrubber | `data/InstalledAppsRepository.kt`, `system/PackageChangeReceiver.kt`, `ui/drawer/AppPageScreen.kt` | Device install/uninstall test | `implemented` (`device_verification_required`) |
| `F-04` | §2.3, §5.2 | Smart Search for apps (EN + AR, fuzzy/substring, ranking) | `domain/engine/SearchEngine.kt`, `ui/search/SearchScreen.kt` | `SearchEngineTest.kt` | `tested` |
| `F-05` | §5.3 | Permission-gated Contacts Search (`READ_CONTACTS` on demand) | `data/ContactsRepository.kt`, `domain/engine/SearchEngine.kt`, `ui/search/SearchScreen.kt` | Grant/deny permission on device | `implemented` (`device_verification_required`) |
| `F-06` | §5.4 | Configurable Web Search (DuckDuckGo, Google, Bing, Startpage) | `domain/engine/SearchEngine.kt`, `ui/search/SearchScreen.kt` | `SearchEngineTest.kt` | `tested` |
| `F-07` | §5.5 | Inline Math Evaluator (brackets, decimals, safe error handling) | `domain/engine/MathEvaluator.kt`, `ui/search/SearchScreen.kt` | `MathEvaluatorTest.kt` | `tested` |
| `F-08` | §5.6–5.8 | Quick actions, search history toggle/clear, search mini-widgets | `domain/engine/SearchEngine.kt`, `ui/search/SearchScreen.kt` | `SearchEngineTest.kt` | `tested` |
| `F-09` | §2.5, §6 | Built-in Smart Widgets (Weather, Clock, Calendar, Battery, Notes, Media, Photos) + System `AppWidgetHost` + Widget Stacks | `data/WidgetsRepository.kt`, `ui/widgets/WidgetsPanel.kt`, `ui/widgets/BuiltInWidgets.kt` | `WidgetsStackTest.kt` + device bind widget | `implemented` (`device_verification_required`) |
| `F-10` | §7.1–7.3 | Theme presets, wallpaper color extraction (`Palette`), WCAG contrast check, font selection | `domain/engine/ThemeEngine.kt`, `ui/theme/VelaTheme.kt`, `ui/settings/PreferencesScreen.kt` | `ThemeEngineTest.kt` | `tested` |
| `F-11` | §7.4–7.5 | Icon Packs (`appfilter.xml` discovery) & Adaptive Icon mask shapes | `data/IconPackRepository.kt`, `ui/components/AppIconView.kt` | Device check with installed icon pack | `implemented` (`device_verification_required`) |
| `F-12` | §7.6, §15 | Wallpaper picker, current wallpaper backup & restore | `data/WallpaperRepository.kt`, `ui/settings/PreferencesScreen.kt` | Device `WallpaperManager` check | `implemented` (`device_verification_required`) |
| `F-13` | §7.7 | Liquid Glass edge glow & ambient Rain visual effects (respecting reduce motion) | `ui/components/AmbientEffects.kt`, `ui/home/HomeScreen.kt` | Visual check on device | `implemented` (`device_verification_required`) |
| `F-14` | §8 | Custom Stickers (text, emoji, badge, image) with move/resize/layering | `domain/model/AppModels.kt`, `ui/home/HomeScreen.kt` | Layout persistence + UI test | `implemented` |
| `F-15` | §2.4, §9 | News Reader with RSS/Atom parser, source management, offline/error states | `domain/engine/RssParser.kt`, `data/NewsRepository.kt`, `ui/news/NewsScreen.kt` | `RssParserTest.kt` | `tested` |
| `F-16` | §10, §11 | Gestures (conflict detection, test mode, Accessibility lock/shade) & Hardware Hotkeys | `domain/engine/GestureEngine.kt`, `system/VelaAccessibilityService.kt`, `ui/settings/PreferencesScreen.kt` | `GestureEngineTest.kt` | `tested` |
| `F-17` | §12 | Notification Dots on icons via `NotificationListenerService` (privacy-preserving count only) | `system/VelaNotificationListenerService.kt`, `ui/components/AppIconView.kt` | Device notification listener test | `implemented` (`device_verification_required`) |
| `F-18` | §13 | Hidden Apps & salted SHA-256 PIN protection with lockout & safe reset | `domain/engine/PinSecurity.kt`, `ui/components/PinDialog.kt`, `ui/drawer/AppPageScreen.kt` | `PinSecurityTest.kt` | `tested` |
| `F-19` | §14 | Immersive Mode (system bar hiding with safe insets) | `MainActivity.kt`, `ui/LauncherViewModel.kt` | Device system bar / cutout check | `implemented` (`device_verification_required`) |
| `F-20` | §16 | Home Screen Layout Sharing (export summary card via `FileProvider`, hiding sensitive data) | `data/ShareLayoutHelper.kt`, `ui/home/HomeScreen.kt` | Device share sheet check | `implemented` (`device_verification_required`) |
| `F-21` | §18 | Onboarding flow & Default Launcher role prompt (`RoleManager`) | `ui/onboarding/OnboardingScreen.kt`, `system/DefaultLauncherHelper.kt` | Device first-run & role prompt check | `implemented` (`device_verification_required`) |
| `F-22` | §21 | Versioned Backup & Restore (JSON schema validation, summary preview, uninstalled app handling) | `domain/engine/BackupManager.kt`, `ui/settings/PreferencesScreen.kt` | `BackupManagerTest.kt` | `tested` |
| `F-23` | §24 | Arabic (RTL) & English (LTR), accessibility descriptions, TalkBack semantics | `res/values-ar/strings.xml`, `ui/i18n/LocalizedStrings.kt` | RTL + TalkBack device check | `implemented` (`device_verification_required`) |
