---
name: i18n
description: Add or update strings across all 5 locales (en, zh-CN, zh-TW, ja, ko). Use for any user-facing text change.
---

Files live under `core/locales/src/main/res/`:

| Locale | File |
|--------|------|
| English (default) | `values/strings.xml` |
| Simplified Chinese | `values-zh-rCN/strings.xml` |
| Traditional Chinese | `values-zh-rTW/strings.xml` |
| Japanese | `values-ja-rJP/strings.xml` |
| Korean | `values-ko-rKR/strings.xml` |

## Steps
1. Read all 5 files if editing existing keys.
2. Add/update English default in `values/strings.xml`.
3. Add natural translations to the other 4 files in the exact same key order:
   - `zh-CN`: mainland Simplified Chinese
   - `zh-TW`: Taiwan Traditional Chinese (not raw char conversion)
   - `ja`: polite standard UI form (です/ます)
   - `ko`: standard honorific form
4. Run `./scripts/check_i18n_consistency.sh` to verify keys and `string-array` order match across all 5 files.
5. Use `stringResource(R.string.xxx)` in Compose code.
