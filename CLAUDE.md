# CLAUDE.md

## Build & Test

```bash
./gradlew assembleDemoDebug              # Dev build
./gradlew assembleProdRelease            # Release APK
./gradlew bundleProdRelease              # Release AAB
./gradlew test                           # Unit tests
./gradlew :core:domain:test              # Single module test
./gradlew connectedAndroidTest           # Instrumented tests
./gradlew lintDemoDebug                  # Lint (CI variant)
./gradlew lint                           # Lint (all variants)
./scripts/check_i18n_consistency.sh      # 5-locale string check
```

Requires **JDK 25** (`.java-version`, `gradle/gradle-daemon-jvm.properties`, Foojay resolver) and **4GB+ heap** (`gradle.properties`).

## Structure

- Clean Architecture (`UI → Domain → Data`), MVVM + Compose, Hilt (`jakarta.inject`)
- Modules: `app`, `feature/*`, `core/*` (incl. `core/datastore-proto`), `build-logic`
- Tests: JVM unit tests in `core/model`, `core/data`, `core/database`, `feature/statistics`, `app`
- i18n: 5 locales in `core/locales/src/main/res/` (use `/i18n`)
- Pre-commit checks: use `/verify`

## Gotchas

- Variants: `demo`/`prod` × `debug`/`release`. Default dev variant: `demoDebug`.
- Versions: Kotlin `2.5.0`, AGP `9.5.3`, Gradle `9.9.4`, Compile SDK `37.2`, Target SDK `37`, Min SDK `26`.
- Hilt + Kotlin 2.5.0: `HiltConventionPlugin` forces `kotlin-metadata-jvm` to match `kotlin` version in `libs.versions.toml` so Hilt `2.61` can read 2.5.0 metadata.
- Room uses `fallbackToDestructiveMigration(dropAllTables = true)` — add proper `Migration` before prod schema changes.
- Firebase/google-services plugin is commented out.
- Release signing (`app/build.gradle.kts`): reads `keystore.properties` or env vars (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`); supports `-Papp.requireSigning=true`, `-Papp.versionName`, `-Papp.versionCode`; falls back to `debug` signing locally if unconfigured.
- Locale switch uses `configChanges="locale|layoutDirection"` (no recreate) — key `remember` on `LocalConfiguration.current`, not `context`.
- Upgraded APIs: `kotlinx-datetime` 0.9 uses `TimeZoneContext.System.currentTimeZone()`; Vico 3 uses `vico.compose.*` + `columnModel { series(...) }`; M3 1.5 uses `FilledTonalToggleButton`, `rememberBottomSheetState`, trailing-`content` `ListItem`; Adaptive 1.3 uses `currentWindowAdaptiveInfoV2()`; AboutLibraries 15 uses `LibraryBadges(description = true)`.
