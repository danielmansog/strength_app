# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

StrengthApp is an offline Android strength-training tracker: one Gradle module `:app`, package `com.strength.app`. There is no backend or network code; all data lives on the device (Room + DataStore). UI text is in Spanish, code identifiers are in English, so keep new user-facing strings in Spanish. Weights are kg (`weightKg`) and timestamps are epoch millis `Long`.

The directory is not a git repository and has no README.

## Commands

Run from the repo root. In PowerShell or cmd use `.\gradlew.bat`; Git Bash accepts `./gradlew`.

- Debug build: `.\gradlew.bat assembleDebug`
- Install on a connected device or emulator: `.\gradlew.bat installDebug`
- All unit tests: `.\gradlew.bat testDebugUnitTest`
- One test class: `.\gradlew.bat testDebugUnitTest --tests "com.strength.app.domain.stats.StatsCalculatorTest"`
- One test method: `.\gradlew.bat testDebugUnitTest --tests "com.strength.app.domain.stats.StatsCalculatorTest.estimate1RM_epleyFormula_verifiesBoundaryCases"`
- Lint: `.\gradlew.bat lint` (AGP default; no ktlint or detekt is configured)

Tests are plain JVM JUnit 4 under `app/src/test/` (`StatsCalculatorTest`, `JsonImportExportTest`, `ExerciseMotionMappingTest`, `FormattersTest`). There are no instrumented tests.

Versions are hardcoded in `app/build.gradle.kts` and the root `build.gradle.kts`. `gradle/libs.versions.toml` is not referenced by any build script: its entries (including Firebase, google-services and a newer Compose BOM) have no effect. Edit the build scripts, not the catalog, when changing a dependency version.

## Architecture

The app uses manual dependency injection, with no Hilt or Koin.

**Composition root.** `StrengthApplication` creates an `AppContainer` (`di/AppContainer.kt`). It lazily provides the Room database, the repositories, `UserPreferencesRepository` and `JsonBackupManager`. Every ViewModel receives its dependencies from there.

**Data layer (`data/`).**
- `AppDatabase` (`data/local/AppDatabase.kt`, file `strength_tracker.db`) has five entities. Read models are the classes in `data/local/relation/`, such as `WorkoutSessionWithSets`. Repositories in `data/repository/` wrap the DAOs, and multi-step writes run inside `database.withTransaction { }`.
- `UserPreferencesRepository` stores settings in DataStore: quick weight increment, default rest seconds, keep-screen-on, and sound/vibration.
- `JsonBackupManager` exports and imports JSON with `schemaVersion = 1` and `type` set to `template` or `full_backup`. Import runs in one transaction. `REPLACE` (full backups only) deletes all sets, sessions and templates, but keeps exercises. `MERGE` renames colliding templates to `"<name> (Importada)"` and skips sessions whose name and `startedAt` already exist.

**Domain (`domain/stats/StatsCalculator.kt`).** A pure Kotlin object with the Epley 1RM (only for 1 to 12 reps), tonnage, PR detection and session trend. An "effective" set is `isCompleted && !isWarmup`. Every stat must go through `isEffective` so warmups and unfinished sets stay out of the numbers.

**UI (`ui/`).** Jetpack Compose with Material3, hosted in `MainActivity`. The theme is always the dark AMOLED scheme (`ui/theme/Theme.kt` ignores the `darkTheme` parameter).
- Navigation uses type-safe routes: `ui/navigation/Screen.kt` is a sealed interface of `@Serializable` routes, and `StrengthNavHost.kt` is the only place that maps routes to screens.
- Each feature lives in `ui/screens/<feature>/` as a `XScreen.kt` and `XViewModel.kt` pair.
- ViewModels are built directly inside `StrengthNavHost` with `remember { ... }`, not through `viewModel()` or a `ViewModelProvider`. They therefore do not survive configuration changes, and `onCleared()` never runs. Use `viewModel { }` with a factory if a ViewModel needs to outlive recomposition or rotation.
- Design system: tokens in `ui/theme/` (`Color.kt`, `Type.kt` with `OverlineStyle`, `Theme.kt` with `Spacing` and `Radius`) and shared components in `ui/components/DesignSystem.kt` (`SectionLabel`, `StatStrip`, `StatTile`, `PrimaryButton`, `SecondaryButton`, `SegmentedControl`, `SelectableChip`, `StrengthTextField`, `Stepper`, `ListRow`, `ConfirmDialog`). Reuse these instead of ad-hoc `Surface`s. Green (`AccentSuccess`) is reserved for actions and progress; navigation and selection are monochrome.
- All number, weight, date and duration formatting goes through `ui/util/Formatters.kt` (`Fmt`, es-ES: decimal comma). Editable weight/reps fields keep local text state and only resync when the stored value differs, so typing is not reformatted mid-entry.
- `MainActivity` calls `enableEdgeToEdge` with dark system bars and consumes the outer Scaffold insets, so screen headers must not add status-bar padding.
- `MainActivity` decides whether the bottom bar shows by matching the route string against the `BottomTab` enum (`StrengthBottomBar.kt`). It also shows `ActiveWorkoutBanner` above the bar whenever an active session exists and the user is not on the ActiveWorkout screen.

**Workout flow (the main cross-file path).**
1. At most one session is active: a `workout_sessions` row with `finishedAt IS NULL`. `startEmptySession` and `startSessionFromTemplate` return the existing active session rather than creating a second one.
2. Starting from a template pre-creates one `workout_sets` row per target set (weight 0, reps 0).
3. `ActiveWorkoutViewModel.toggleSetCompleted` checks for a PR against `historicalSetsCache`, then calls `RestTimerManager.startTimer` with the exercise's custom rest time or the default.
4. `finishSession` deletes uncompleted sets. When `updateTemplate` is set, it rewrites the template's exercises from the completed sets, taking `restSeconds` from the per-exercise rest used in the session, then the old template value, then 120.
5. Template `restSeconds` and target sets/reps are loaded into `ActiveWorkoutViewModel` (`templateTargets`, `customRestTimes`). The rest-end alert respects `soundVibrationEnabled` via `RestTimerManager.startTimer(..., alertEnabled)`.

**Rest timer (split across two objects).** `service/RestTimerManager` is a singleton that exposes a `StateFlow<RestTimerState>` for the UI. `service/RestTimerService` is the foreground service: it runs a 1-second ticker and posts the notification with -15s, +15s and Skip actions, which go to `RestTimerReceiver`. Both hold their own end time based on `elapsedRealtime`, and intents keep them in sync. A change to timer behavior usually has to update both.

**Persistence rule.** `AppDatabase` is at `version = 1` with `exportSchema = false`, no migrations and no destructive-migration fallback. Changing any entity requires bumping the version and adding a `Migration`; otherwise existing installs crash when the database opens. Seed exercises (`data/local/SeedData.kt`) are inserted only in the database `onCreate` callback, so edits to the seed list never reach installs that already exist.

## Known gaps

- `Screen.ExerciseDetail` has no destination in `StrengthNavHost`.
