# Changelog

All notable changes to this project are documented here. Detailed history is in git log.

## [Unreleased]

### 2027-01-01: Toolchain & Dependency Upgrades, CI/Release & Lint Fixes

**Toolchain & SDK**
- JDK 21 → JDK 25 (`.java-version`, `gradle/gradle-daemon-jvm.properties`, Foojay resolver `1.0.0`)
- Gradle `9.9.4`, AGP `9.5.3`, Kotlin `2.5.0`, KSP `2.3.16`, Compile SDK `37.2`, Target SDK `37`
- Dropped deprecated AGP 9 flags in `gradle.properties`, set `-Xms512m`, enabled `org.gradle.tooling.parallel=true`
- Aligned `kotlin-metadata-jvm` to `kotlin` version in `HiltConventionPlugin` (Hilt `2.61` + Kotlin `2.5.0`)
- Removed redundant `-Xannotation-default-target=param-property` from `KotlinAndroid.kt`
- Scoped `NonObservableLocale` lint disable to Compose modules and guarded `androidTestImplementation` BOM

**Dependencies & API Migrations**
- Upgraded to latest stable: Compose BOM `2026.12.00` (M3 `1.5.0`), Hilt `2.61`, Hilt Ext `1.4.0`, Room `2.8.5`, Ktor `3.6.3`, Vico `3.4.0`, AboutLibraries `15.3.0`, `kotlinx-datetime` `0.9.1`, `kotlinx-coroutines` `1.11.0`, `kotlinx-serialization-json` `1.13.0`, Protobuf `4.37.1` (plugin `0.10.1`), Firebase BOM `35.3.0`, AndroidX Lifecycle `2.11.1` / Navigation `2.10.2` / Work `2.12.0` / DataStore `1.3.0` / Core `1.20.0` / Tracing `2.0.5` / Baseline Profile `1.5.0`, MockK `1.14.13`, Turbine `1.2.1`, zip4j `2.12.0`
- Migrated breaking/deprecated APIs: `FilledTonalToggleButton`, trailing-`content` `ListItem`, `rememberBottomSheetState`, `currentWindowAdaptiveInfoV2`, Vico 3 `vico.compose.*` & `columnModel`, AboutLibraries 15 `LibraryBadges`, `kotlinx-datetime` 0.9 `TimeZoneContext.System.currentTimeZone()`
- Removed unused non-test deps (`accompanist-permissions`, `haze*`, `androidx-glance-*`, `vico-core`, `vico` in `:core:ui`, `androidx-benchmark-macro`, `kotlinx-coroutines-android`)

**Bug & Lint Fixes**
- Fixed Quick Record Snackbar race (`MainActivityViewModel.hideQuickRecordDialog()` no longer clears `Success`), UTC DatePicker offset (`ZoneOffset.UTC`), and `Weather`/`Activity` type mismatch (`REST` silent drop)
- Fixed `SystemTrayNotifier` blocking reminders on API 26–32 and wired `/quick-record` & `/record` deep links in `MainActivity`
- Unified all 21 predefined emotions in `PredefinedEmotions` (suffix `_desc`), `EmotionMappers`, `ExtendedColorScheme.moodColor`, and `EmotionProvider`
- Added `StatisticsUiState.Error` handling, `SettingsScreen` `ON_RESUME` permission refresh, `RecordScreen` `SnackbarHost`, and `SliderState` migration (`EmotionIntensitySelector`)
- Hardened `DatabaseTransferManager` (cursor/stream closing, Zip Slip validation, restart only on success) and switched BroadcastReceivers to `ContextCompat.RECEIVER_NOT_EXPORTED`
- Removed unused template modules `core/network` (Ktor) and `work` (WorkManager `DeleteOutdatedRatesWorker`)
- Fixed silent Flow catch bug in `InAppUpdateManagerImpl.kt`, duplicate `modifier` in `ListItem.kt`, `POST_NOTIFICATIONS` API 33 guard, `font_certs.xml` private override + `Typos`, `mipmap-anydpi/` move, unused colors/`isPreloadComplete`, `ModifierParameter` ordering, and `…` ellipsis across 5 locales

**Tests, CI/CD & Docs**
- Added JVM unit tests for `PredefinedEmotions`, `EmotionMappers`, `DatabaseTransferManager.validateZipEntries`, `MainActivityViewModel`, and `StatisticsViewModel`
- Upgraded `ci.yml` to a 4-stage parallel pipeline (Preflight → parallel Build Logic / Unit Tests / Android Lint → parallel Debug APKs / Release & R8 → `CI Gate`) using shared `.github/actions/setup-gradle-env` (`checkout@v7`, `setup-java@v6`, `setup-gradle@v6` `cache-provider: basic`, `upload-artifact@v7`, `-PwarningsAsErrors=true`, HTML/SARIF reports)
- Added `release.yml` (tag `vMAJOR.MINOR.PATCH` → signed `prodRelease` APK/AAB, R8 `mapping.txt`, SHA-256 checksums, `action-gh-release@v3`)
- Added signing/version flags (`-Papp.requireSigning`, `-Papp.versionName`, `-Papp.versionCode`) in `app/build.gradle.kts`, plus `keystore.properties.example` and `.gitignore` rules
- Trimmed and corrected all project markdown docs (`README.md`, `CLAUDE.md`, `docs/DESIGN_SYSTEM.md`, `.claude/*`)

### 2026-03-25: App Icon Redesign & Bug Fixes

**Icon Redesign — "暖心脉动" (Warm Pulse)**
- Richer warm gradient background (`#EDCBB8` → `#D08A6E` → `#A8604A`) with radial glow
- Warm cream heart (`#FFF5EC`) at 90% scale, shifted down for better centering
- Bold pulse wave (`#A8503C`, 3.5dp stroke, 80% opacity) visible at all icon sizes
- Center pulse dot for design accent
- Updated monochrome layer to match new heart shape
- Redesigned `icon_preview.html` with editorial dark theme and animated hero

**Bug Fixes**
- Fixed daily reminder notification not firing (added `goAsync()` in BroadcastReceiver, switched to `setAndAllowWhileIdle()`)
- Fixed ~0.5s flash when switching app language (added `locale|layoutDirection` to configChanges)

### 2026-03-25: Statistics Page Redesign

- Added time range selector (pill-shaped chips: week/month/3mo/6mo/year)
- Removed fake "Emotion Patterns" card (3/4 values were hardcoded)
- Removed "Custom" time range (non-functional date picker)
- Fixed misleading "Total Records" label → "Records" (scoped to selected range)
- Deleted unused components: `TimeRangeSelector.kt`, `CustomDateRangeSelector.kt`
- Removed `TimeRange.CUSTOM` enum value and all related code
- Cleaned up orphaned i18n strings across 5 locales (248 → 243)
- Updated `docs/design/preview.html` to match

### 2026-03-24: Code Quality + Visual Refresh

**Code Quality (14 optimizations)**
- javax.inject -> jakarta.inject full migration (Hilt 2.59.2+)
- ProGuard rules for Room, Proto DataStore, kotlinx.serialization
- Backup rules: exclude DB/datastore from cloud, allow device transfer
- Room `fallbackToDestructiveMigration(dropAllTables = true)`
- N+1 query fix: EmotionRecordDao GROUP BY replaces 5-loop query
- DiaryUiState: data class -> sealed interface (Loading/Success/Error)
- LazyColumn key optimization (CalendarScreen)
- Dispatchers.IO -> injected `@Dispatcher(AppDispatchers.IO)`
- EmotionManagementViewModel migrated to UseCases
- Hardcoded colors -> MaterialTheme semantic colors
- Hardcoded strings -> stringResource
- android.util.Log -> Timber (11 files, auto-included via convention plugin)

**Permission System**
- Removed `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` (Google Play compliance)
- `AlarmManager.setWindow()` with 15-min window replaces exact alarms
- Notification permission: system dialog first, Settings fallback for permanent denial
- Boot receiver respects user preference (enabled state + custom time)
- Settings UI: error card when notifications blocked

**Notification Optimization**
- Custom heart icon (`ic_notification.xml`)
- Randomized daily content (8 pairs x 5 locales, day-based index)
- BigTextStyle + CATEGORY_REMINDER
- "Record Now" action button (deep link to quick-record)

**App Icon (v1)**
- WARM palette gradient background (#F5D4C4 -> #C4735B)
- White heart foreground with mood wave accent
- Monochrome layer for Android 13+ themed icons
- Removed 10 legacy webp files (minSdk 26 = always adaptive)

**Splash Screen Branding**
- `Theme.SplashScreen.IconBackground` with dusty rose icon circle
- Dark mode support (`values-night/colors.xml`)
- 220ms fade-out exit animation
- Cleaned up template colors (purple/teal)

**Documentation & Project Organization**
- Added `README.md` with project overview, architecture, and build instructions
- Replaced 350+ line `DEVELOPMENT_PLAN.md` with concise `docs/CHANGELOG.md`
- Moved `preview.html` and `icon_preview.html` to `docs/design/`
- Added `.claude/rules/` and `.claude/skills/` (add-emotion, add-feature, i18n, verify)
- Updated `CLAUDE.md` with icon, splash, logging, permissions sections
- Deleted `.cursorrules` (outdated, superseded by `.claude/rules/`)
- Deleted unused `compose_compiler_config.conf`

### 2026-03-23: Design System Refactor

- 3 color schemes (WARM/OCEAN/PETAL) + DYNAMIC, each with light/dark
- `ColorSchemeConfig` enum replaces `useDynamicColor: Boolean` across full data layer
- `ExtendedColorScheme`: 22 semantic colors + MoodColorMapping
- Noto Serif SC (Google Fonts downloadable) for display/headline/title
- `ColorSchemeBottomSheet` picker in Settings
- Deleted 4 old TTF font files (~570KB APK savings)

### 2025-09-12: Unified Page Title System

- `ScreenContainer` / `ScreenContainerWithBack` / `FullScreenContainer` / `SimpleScreenContainer`
- Fixed titles with Material 3 TopAppBar, LazyColumn for content only

### 2025-09-06: Maintenance

- i18n consistency fix (189 strings x 5 locales)
- Material 3 extended color definitions
- Statistics custom date range fix

### 2025-08-27: Data Model Unification

- Merged `Emotion` and `CustomEmotion` into single model
- Emotion trend timeline replaces daily average intensity chart
- Database reset to v1 (dev phase)

### 2025-08-23: Emotion Model Refactor

- Removed `EmotionType` enum, unified `Emotion` data model
- Database migration v2 -> v3

### 2025-08-22: Statistics Redesign

- Dual chart layout (line + bar)
- Overview metrics as vertical list
- Error states and empty states
