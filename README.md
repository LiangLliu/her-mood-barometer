# Her Mood Barometer

[![CI](https://github.com/LiangLliu/her-mood-barometer/actions/workflows/ci.yml/badge.svg)](https://github.com/LiangLliu/her-mood-barometer/actions/workflows/ci.yml)

**她的晴雨表** — Android mood tracker built with Jetpack Compose.

## Features

- Log daily emotions with intensity (1–5) and notes
- Calendar view and diary list
- Statistics with mood distribution bar chart (Vico) and daily record counts
- 21 predefined emotions + custom emotions
- Daily reminder notifications
- 5 locales: English, 简体中文, 繁體中文, 日本語, 한국어
- 3 color schemes (Warm Sun / Azure Sea / Flower Whisper) + Dynamic theme, light/dark mode

## Tech Stack

- **Language / JDK**: Kotlin 2.5.0, JDK 25
- **UI**: Jetpack Compose (BOM 2026.12.00), Material 3 1.5.0, Vico 3.4.0
- **Architecture**: Clean Architecture (`UI → Domain → Data`), MVVM
- **DI**: Hilt 2.61 (`jakarta.inject`, KSP 2.3.16)
- **Storage**: Room 2.8.5, Proto DataStore 1.3.0
- **Build**: Gradle 9.9.4, AGP 9.5.3, Convention Plugins (`build-logic/`)
- **SDK**: Min 26 / Compile 37.2 / Target 37

## Modules

```text
app/                  # Entry point, navigation
feature/              # calendar, diary, record, settings, statistics
core/
  analytics/          # Analytics abstraction
  common/             # Dispatchers, utilities
  data/               # Repositories, mappers
  database/           # Room DB, DAOs, entities
  datastore/          # Proto DataStore
  datastore-proto/    # Protobuf schemas
  designsystem/       # Theme, colors, typography, components
  domain/             # UseCases
  locales/            # Strings (5 locales)
  model/              # Domain models
  notifications/      # Reminder alarms & notifications
  permissions/        # Runtime permission UI
  shortcuts/          # App shortcuts
  ui/                 # Shared Compose UI
build-logic/          # Gradle convention plugins
```

## Build, CI & Release

Requires **JDK 25** (`.java-version`, `gradle/gradle-daemon-jvm.properties`) and **4GB+ heap** (`gradle.properties`).

```bash
./gradlew assembleDemoDebug            # Dev build
./gradlew assembleProdRelease          # Release APK
./gradlew bundleProdRelease            # Release AAB
./gradlew test                         # Unit tests
./gradlew lintDemoDebug                # Android lint (CI variant)
./scripts/check_i18n_consistency.sh    # Check 5-locale string keys
```

- **CI**: [ci.yml](.github/workflows/ci.yml) runs a 4-stage parallel pipeline on `master` push/PR (sharing [setup-gradle-env](.github/actions/setup-gradle-env/action.yml) with `-PwarningsAsErrors=true`): Preflight (i18n, scripts, JDK alignment, secret guard) → parallel Build Logic / Unit Tests / Android Lint (`demoDebug` & `prodDebug`) → parallel Debug APKs / Release & R8 (`prodRelease` APK/AAB + signing guard) → `CI Gate`.
- **Release**: [release.yml](.github/workflows/release.yml) runs on `vMAJOR.MINOR.PATCH` tags — derives `versionName` and `versionCode = MAJOR*10000 + MINOR*100 + PATCH`, builds signed `prodRelease` APK/AAB + R8 `mapping.txt` + SHA-256 checksums, and publishes a GitHub Release. Required secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
- **Local signing**: Copy [keystore.properties.example](keystore.properties.example) to `keystore.properties` (gitignored) or set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`. Gradle flags: `-Papp.requireSigning=true`, `-Papp.versionName`, `-Papp.versionCode`.

## Docs & License

- Design spec: [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md)
- Changelog: [docs/CHANGELOG.md](docs/CHANGELOG.md)
- License: [MIT](LICENSE)
