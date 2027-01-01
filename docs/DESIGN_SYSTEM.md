# Design System

Visual style: warm, low-contrast journal UI. Headings use serif (`Noto Serif SC`), body uses system sans-serif.

## Typography

| Role | HTML Preview | Android App |
|------|--------------|-------------|
| Display / Headline / Title | `Noto Serif SC` (400–700), fallback `Songti SC`, serif | `NotoSerifSCFamily` (Google Fonts downloadable, 400–700) |
| Body / Label | `Noto Sans SC` (300–600), fallback `PingFang SC`, system | `FontFamily.Default` |

## Color Schemes

3 built-in schemes (light + dark each) plus Android 12+ `DYNAMIC` (`supportsDynamicTheming()`).

Each accent token has 3 tiers: **Full** (icons, borders, active state), **Soft** (subtle accents, gradient end), **Background** (tinted surfaces).

### 1. 暖阳 (Warm Sun) — Default

- Light: bg `#FBF8F4`, text `#2C2520`, accent `#C4735B`, shadow tint `rgba(44,37,32,...)`
- Dark: bg `#1A1714`, text `#EDE6DD`, accent `#D8896F`, shadow tint `rgba(0,0,0,...)`

| Token | Full | Soft | Background | Mood |
|-------|------|------|------------|------|
| Accent | `#C4735B` | `#E8B4A2` | `#FFF0EB` | Primary / Anxious / Excited |
| Sage | `#7A9E7E` | `#C5DBC7` | `#EFF5F0` | Calm / Grateful |
| Amber | `#C9A84C` | `#E8D9A0` | `#FDF8EC` | Happy |
| Rose | `#B8687B` | `#E0B4BF` | `#FBF0F3` | Sad / Lonely |
| Lavender | `#8B7BB5` | `#C5BBD9` | `#F3F0F8` | Tired / Confused |

### 2. 碧海 (Azure Sea)

- Light: bg `#F4F8FA`, text `#1C2830`, accent `#3D8FA0`, shadow tint `rgba(28,40,48,...)`
- Dark: bg `#121A1E`, text `#DDE8EE`, accent `#52A8BA`, shadow tint `rgba(0,0,0,...)`

| Token | Full | Soft | Background | Mood |
|-------|------|------|------------|------|
| Accent | `#3D8FA0` | `#8DC4D0` | `#E8F4F7` | Primary |
| Seafoam | `#5BA88E` | `#A8D6C4` | `#EBF5F0` | Calm |
| Coral | `#D4946B` | `#E8C4A8` | `#FDF2EB` | Happy |
| Muted Rose | `#B07080` | `#D8B0B8` | `#F8EEF0` | Sad |
| Slate | `#7B85A8` | `#B4BAD0` | `#EDEEF5` | Tired |

### 3. 花语 (Flower Whisper)

- Light: bg `#FBF6F8`, text `#2C2028`, accent `#C2789A`, shadow tint `rgba(44,32,40,...)`
- Dark: bg `#1C1418`, text `#EEDDE6`, accent `#D88AAE`, shadow tint `rgba(0,0,0,...)`

| Token | Full | Soft | Background | Mood |
|-------|------|------|------------|------|
| Accent | `#C2789A` | `#E0B0C4` | `#FBEEF4` | Primary |
| Mint | `#6EB5A0` | `#B0D8C8` | `#ECF6F2` | Calm |
| Peach | `#D4977B` | `#E8C8B0` | `#FDF2EC` | Happy |
| Mauve | `#A07AB8` | `#CCB0D8` | `#F4EEF8` | Sad |
| Steel Blue | `#8895B0` | `#B8C0D4` | `#EFF1F6` | Tired |

Notes:
- Save button uses solid `accent` (not gradient) to keep white text contrast across all themes.
- Theme preview dots use fixed hex values so they stay recognizable in every theme.
- Dark mode keeps scheme-tinted backgrounds/text and brightens accents for contrast.

## Tokens & Motion

| Token | Value | Usage |
|-------|-------|-------|
| `--radius-sm` | `8px` | Calendar cells, chips |
| `--radius-md` | `14px` | Settings items, inputs |
| `--radius-lg` | `20px` | Cards, diary entries |
| `--radius-xl` | `28px` | App frame, bottom sheet |

Motion (HTML preview): `fadeUp` 500ms `cubic-bezier(0.16, 1, 0.3, 1)` (50ms stagger), `fabBreathe` 3s ease-in-out infinite, bar fill 1200ms ease-out, modal slide 450ms ease-out, hover lift 300ms ease-out.

## Component Rules

- **Diary entry**: 3px left mood-color border, emoji in rounded square, 2-line clamped note, tag chips.
- **Cards**: tinted card background, light border, uppercase small label.
- **Bottom sheet**: 8px backdrop blur (`--modal-overlay`), drag handle, rounded top corners.
- **Calendar**: 7-column `Row` grid (`weight(1f)` per cell), accent border on today, 25% opacity for adjacent-month days.
- **Settings item**: 36×36 tinted icon box (`10px` radius), title + subtitle, toggle or chevron.

## App Icon — 暖心脉动 (Warm Pulse)

Always uses WARM palette as brand identity. Adaptive icon only (minSdk 26, no legacy webp).

- **Background** (`drawable/ic_launcher_background.xml`): diagonal gradient (`#EDCBB8` → `#D08A6E` → `#A8604A`) + soft radial glow.
- **Foreground** (`drawable/ic_launcher_foreground.xml`): cream heart (`#FFF5EC`, 90% scale, shifted +2dp down), `#A8503C` pulse wave (3.5dp stroke, 80% alpha), center dot.
- **Monochrome** (`drawable/ic_launcher_monochrome.xml`): heart silhouette for Android 13+ themed icons.
- **Safe zone**: centered `(54, ~52)` in `108dp` viewport, bbox `x=31..77, y=32..73` (inside `66dp` circle).

## Splash Screen

Uses `Theme.SplashScreen` (AndroidX `core-splashscreen` 1.2.0) — not `IconBackground`.

- `windowSplashScreenBackground`: `@color/splash_background` (`#FBF8F4` light / `#1A1714` dark)
- `windowSplashScreenAnimatedIcon`: `@drawable/ic_splash` — Android 12+ (`drawable-v31/ic_splash.xml`) runs a 1300ms animated vector (heart scale 500ms, wave draw-in 800ms, center dot pop-in 300ms); API 26–30 uses static `drawable/ic_splash.xml`
- `windowSplashScreenAnimationDuration`: `1300`
- `MainActivity`: holds splash via `shouldKeepSplashScreen()` until `UserData` loads, exits with 220ms alpha fade-out
- `Theme.HerMoodBarometer.PostSplash`: sets `android:windowBackground = @color/splash_background` to avoid flashes on theme/locale changes

## Notifications

- Icon: `core/notifications/src/main/res/drawable/ic_notification.xml` (monochrome heart, `?attr/colorControlNormal` tint)
- Content: `notification_titles` / `notification_texts` (8 pairs × 5 locales, rotated by `daysSinceEpoch % 8`)
- Style: `BigTextStyle`, `CATEGORY_REMINDER`, "Record Now" action deep-linking to `/quick-record`

## Theme Switching

- **HTML preview**: `data-color` (`warm`/`ocean`/`petal`) and `data-theme` (`dark`) on `<body>`, stored in `localStorage` (`colorScheme`, `themeMode`).
- **Android**: `ColorSchemeConfig` (`WARM`, `OCEAN`, `PETAL`, `DYNAMIC`) in Proto DataStore (`UserData.colorSchemeConfig`) → `HerMoodBarometerTheme` resolves `ColorScheme` + `ExtendedColorScheme` (22 semantic colors) exposed via `ExtendedTheme.colors`. Picker UI: `ColorSchemeBottomSheet`.

## File Map

- Interactive mockup: `docs/design/preview.html`
- Icon preview: `docs/design/icon_preview.html`
- Compose theme: `core/designsystem/`
- Strings (5 locales): `core/locales/src/main/res/values*/strings.xml`
- Launcher icon: `app/src/main/res/mipmap-anydpi/`, `app/src/main/res/drawable/ic_launcher_*.xml`
- Splash screen: `app/src/main/res/drawable-v31/ic_splash.xml`, `app/src/main/res/drawable/ic_splash.xml`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values/colors.xml`, `app/src/main/res/values-night/colors.xml`
- Notification icon: `core/notifications/src/main/res/drawable/ic_notification.xml`
