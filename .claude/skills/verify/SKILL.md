---
name: verify
description: Run i18n check, lint, debug build, and unit tests before committing.
---

Run in order; stop on first failure and report exact files/lines.

1. `./scripts/check_i18n_consistency.sh` — 5-locale key order check
2. `./gradlew lintDemoDebug assembleDemoDebug` — lint + build (use `./gradlew lint` for all variants)
3. `./gradlew test` — unit tests
4. Report PASS/FAIL (with warning counts / test count)

Single module scope (e.g. `/verify :core:domain`):
```bash
./gradlew :MODULE:lint :MODULE:test
```
