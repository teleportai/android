# Agent instructions

This repository is an Android application. Run all commands from the repository root.

## Prerequisites

- JDK 17+ (match the version in `gradle.properties` or the Gradle wrapper config once present)
- Android SDK with required platform/build-tools (via Android Studio or `sdkmanager`)
- Gradle wrapper (`./gradlew`) — generated when the Android Gradle project is initialized

## Build

```bash
./gradlew assembleDebug --console=plain --no-daemon
```

Release build:

```bash
./gradlew assembleRelease --console=plain --no-daemon
```

## Test

Unit tests (all modules):

```bash
./gradlew test --console=plain --no-daemon
```

Debug-variant unit tests only:

```bash
./gradlew testDebugUnitTest --console=plain --no-daemon
```

## Lint

```bash
./gradlew lint --console=plain --no-daemon
```

Debug-variant lint only:

```bash
./gradlew lintDebug --console=plain --no-daemon
```

## Conventions for AI-assisted development

- Prefer non-interactive Gradle flags (`--console=plain`, `--no-daemon`) in scripts and agent runs.
- Do not commit secrets: `local.properties`, keystores (`*.jks`), or `google-services.json`.
- Do not edit generated paths under `build/` or `.gradle/`.
- Match existing module layout and naming once source is added; avoid unrelated refactors.
- Only create git commits when explicitly requested.

## Cursor resources

- Project rules: `.cursor/rules/` (add module-specific rules as the codebase grows)
- Shared skills: see [Cursor Agent Skills](https://docs.cursor.com/context/skills) for reusable task workflows
