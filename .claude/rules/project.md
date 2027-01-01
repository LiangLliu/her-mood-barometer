# Project Rules

## Constraints
- Use `jakarta.inject`, not `javax.inject`
- Use `Timber`, never `android.util.Log`
- Use `stringResource(R.string.xxx)`, no hardcoded UI text
- Use sealed interface for `UiState` (`Loading`/`Success`/`Error`)
- Never log personal data or diary notes (not even with Timber)
- Prefer Keystore / `EncryptedFile` for sensitive local storage
- Cloud backup requires explicit user consent + E2E encryption
- ViewModels inject UseCases, not Repositories

## Git
- Only commit when the user asks ("提交" / "commit")
- No `Co-Authored-By:` lines
- Conventional Commits in English (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`)
- Exclude `docs/superpowers/`
- Stage files by name, never `git add -A` or `git add .`

## Code Navigation
Prefer LSP for Kotlin/Java (`documentSymbol`, `workspaceSymbol`, `goToDefinition`, `goToImplementation`, `hover`, `incomingCalls`/`outgoingCalls`, `findReferences`). Fall back to Grep/Read if unavailable.

## Docs (read on demand)
| Topic | File |
|-------|------|
| Colors, theme, typography, icon, splash | `docs/DESIGN_SYSTEM.md` |
| UI mockup | `docs/design/preview.html` |
| Icon mockup | `docs/design/icon_preview.html` |
| History | `docs/CHANGELOG.md` |
