---
name: ui-fix-dev-with-preview-html
description: Build or fix Compose UI to match docs/design/preview.html. Triggers on preview.html, design vs implementation comparison, or UI mismatch fixes.
---

`docs/design/preview.html` is the spec — read exact CSS values, don't eyeball screenshots.

## Steps

1. **Identify target**: component/screen name, optional phone screenshot (`./scripts/screenshot.sh ./screencap/<name>.png`).
2. **Capture design screenshot (optional)**:
   - Serve repo if `:8765` isn't listening: `python3 -m http.server 8765 -d /path/to/project &>/dev/null &`
   - Open `http://localhost:8765/docs/design/preview.html` with Playwright, reveal target, save `screencap/design-<name>.png`.
   - If Chrome fails with "Opening in existing browser session": `pkill -f "mcp-chrome"`, `rm -rf ~/Library/Caches/ms-playwright/mcp-chrome-*/SingletonLock`, retry once. If still broken, skip screenshots and read HTML/CSS directly.
3. **Capture phone screenshot**: `./scripts/screenshot.sh ./screencap/<name>.png` (skip if user provided one).
4. **Compare**: List mismatches in a table (`Element | Design | Impl | Status`), covering text, layout, spacing, colors, typography, and data format. For 5+ issues, track them as grouped tasks.
5. **Read CSS spec**: Extract exact `padding`, `margin`, `gap`, `font-size`, `font-weight`, `letter-spacing`, `border-radius`, `background`, `color`, `border`, layout, `opacity`, and CSS vars from `docs/design/preview.html`.
6. **Map CSS → Compose**:

| CSS | Compose |
|-----|---------|
| `padding: 7px 14px` | `Modifier.padding(horizontal = 14.dp, vertical = 7.dp)` |
| `border-radius: 100px` / `14px` / `50%` | `RoundedCornerShape(100.dp)` / `14.dp` / `CircleShape` |
| `border: 1.5px solid X` | `Modifier.border(1.5.dp, color, shape)` |
| `font-size: 12px` / `letter-spacing: 0.5px` | `fontSize = 12.sp` / `letterSpacing = 0.5.sp` |
| `font-weight: 500` / `600` | `FontWeight.Medium` / `FontWeight.SemiBold` |
| `line-height: 1` | `lineHeight = fontSize.sp` |
| `gap: 8px` / `margin-bottom: 22px` | `Arrangement.spacedBy(8.dp)` / `Modifier.padding(bottom = 22.dp)` |
| `grid-template-columns: repeat(7,1fr)` | 7-cell `Row` with `Modifier.weight(1f)` |
| `display: flex; flex-wrap: wrap; gap: 8px` | `FlowRow(horizontalArrangement/verticalArrangement = spacedBy(8.dp))` |
| `width: 100%; height: 48px` / `aspect-ratio: 1` | `fillMaxWidth().height(48.dp)` / `aspectRatio(1f)` |
| `opacity: 0.25` | `color.copy(alpha = 0.25f)` |
| `overflow-x: auto` | `Modifier.horizontalScroll(rememberScrollState())` |

| CSS Var | `ExtendedTheme` / Material |
|---------|---------------------------|
| `--accent` / `--accent-bg` / `--accent-soft` | `colors.accent` / `colors.accentBg` / `colors.accentSoft` |
| `--bg-warm` / `--bg-card` | `colors.warmBackground` / `colors.cardBackground` |
| `--text-primary` | `MaterialTheme.colorScheme.onSurface` |
| `--text-secondary` / `--text-muted` / `--text-hint` | `colors.textSecondary` / `colors.textMuted` / `colors.textHint` |
| `--border` / `--border-light` | `colors.border` / `colors.borderLight` |
| `--font-display` | `MaterialTheme.typography.titleLarge` |

7. **Edit code**:
   - Use exact spec values; add short inline comments (e.g. `// CSS: .cal-day-num 12px`).
   - Batch new strings across all 5 locales via `/i18n`.
   - If you remove a component, grep for its string keys and delete unused entries from all 5 locales.
   - If `preview.html` itself is stale or you're doing design-first work, update `preview.html` first (explain why to user if changing an existing spec).
8. **Verify**:
   ```bash
   ./gradlew assembleDemoDebug
   ./scripts/check_i18n_consistency.sh
   ```
9. **Re-screenshot** on device and compare again; repeat Step 5+ for remaining diffs.

## Pitfalls
- Don't give auto-sized chips `Modifier.weight(1f)` — use `FlowRow`.
- Use bottom sheet (not centered `Dialog`) when spec shows a sheet.
- Section titles (`.card-label`) are `12sp Medium textMuted`, not `titleMedium`.
- Use `stringResource()` for text and date format patterns (e.g., `R.string.calendar_month_format`).
- Adjacent-month calendar days use `color.copy(alpha = 0.25f)`.
