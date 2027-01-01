---
name: add-emotion
description: Add a new predefined emotion across model, locales, mappers, and theme colors. Triggers on "add emotion", "new mood", "add feeling".
---

Missing any file below breaks display at runtime.

## Required Input (ask if missing)
- `resourceKey` (lowercase English, e.g., `hopeful`)
- Single emoji
- Name + description in 5 locales (en, zh-CN, zh-TW, ja, ko)
- Mood color group

## Steps
1. **`PredefinedEmotions.kt`** (`core/model/`): Read existing entries, add a new one with unique incremented `id` and `sortOrder`.
2. **Strings (5 files under `core/locales/src/main/res/values*/strings.xml`)**: Add `emotion_{resourceKey}` and `emotion_{resourceKey}_desc` in the same position/order in every locale (natural translations). Run `./scripts/check_i18n_consistency.sh`.
3. **Mappers** (`EmotionMappers.kt` in `core/data/`): Add `resourceKey` to both `getEmotionNameResourceId` and `getEmotionDescriptionResourceId`.
4. **Color mapping**: Find `moodColor` in `core/designsystem/`; map `resourceKey` to an existing group, a new branch, or leave to `else`.
5. **Verify**: Run `/verify`.

Common misses: duplicate `id`, missing key in one locale, missing mapper case (renders empty name).
