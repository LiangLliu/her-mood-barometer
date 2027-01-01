---
name: add-feature
description: Scaffold a new feature module with ViewModel, Screen, and Navigation matching existing conventions. Triggers on "new screen", "add feature", "create page", "new module".
---

Mirror an existing simple feature module (e.g., `feature/diary/` or `feature/statistics/`). Don't hardcode templates.

## Required Input (ask if missing)
- `name` (lowercase, e.g., `profile`)
- Display title in 5 locales
- Whether it is a bottom nav tab
- Required UseCases / data

## Steps
1. **Inspect reference**: Check an existing feature's ViewModel, Screen, and Navigation (LSP `documentSymbol`, then Read). Also read `settings.gradle.kts`, `app/build.gradle.kts`, and `app/src/main/kotlin/.../navigation/AppNavHost.kt`.
2. **Register module**: Add `include(":feature:{name}")` to `settings.gradle.kts`.
3. **Gradle file**: Copy reference `feature/{name}/build.gradle.kts`; update `namespace` and deps.
4. **ViewModel**: Sealed interface `{Name}UiState` (`Loading`/`Success`/`Error`), `@HiltViewModel`, `jakarta.inject.Inject`, `StateFlow` via `asStateFlow()`, inject UseCases (not Repositories).
5. **Screen**: `hiltViewModel()`, `collectAsStateWithLifecycle()`, reuse `ScreenContainer.kt` (`core/ui/`), `stringResource()` for all text, `modifier: Modifier = Modifier` as first optional param.
6. **Navigation**: `@Serializable object {Name}BaseRoute` & `{Name}Route`, `NavGraphBuilder.{name}Screen()`, `NavController.navigateTo{Name}()`, nested `navigation<BaseRoute>(startDestination = Route)`.
7. **Wire into app**: Add `implementation(projects.feature.{name})` to `app/build.gradle.kts`; register `{name}Screen()` inside `MoodNavHost` in `AppNavHost.kt`.
8. **Bottom nav tab (if needed)**: Add entry to `TopLevelDestination` (`app/.../navigation/TopLevelDestination.kt`) using `AppIcons`.
9. **Title string**: Add `nav_{name}` across all 5 locales via `/i18n`.
10. **Verify**: Run `/verify`.

Common misses: forgetting `settings.gradle.kts`, wrong `namespace`, missing `@HiltViewModel`, using `javax.inject`.
