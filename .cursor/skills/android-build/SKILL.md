---
name: android-build
description: >-
  Run Android Gradle build and test workflows. Use when building APKs/AABs,
  running unit or instrumented tests, diagnosing Gradle failures, or when the
  user mentions assemble, test, lint, or Android CI.
---

# Android Gradle Build & Test

## Prerequisites

1. Confirm JDK is installed (`java -version`). Android Gradle Plugin typically requires JDK 17+.
2. Ensure `ANDROID_HOME` or `local.properties` points to the Android SDK.
3. Run commands from the project root (directory containing `settings.gradle` or `settings.gradle.kts`).

## Build

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing config)
./gradlew assembleRelease

# Android App Bundle
./gradlew bundleRelease
```

Outputs land under `app/build/outputs/`.

## Test

```bash
# JVM unit tests (all modules)
./gradlew test

# Unit tests for app module only
./gradlew :app:testDebugUnitTest

# Instrumented tests (device or emulator required)
./gradlew connectedAndroidTest
```

## Lint & Clean

```bash
./gradlew lint
./gradlew clean
```

## Troubleshooting

1. **Gradle wrapper missing**: Use `gradle wrapper` or restore `gradlew` from the project template.
2. **SDK not found**: Create or fix `local.properties`:
   ```
   sdk.dir=/path/to/Android/Sdk
   ```
3. **Dependency resolution failures**: Run `./gradlew --refresh-dependencies` and check repository blocks in root `build.gradle`.
4. **Daemon issues**: Retry with `./gradlew --no-daemon <task>`.

## CI Notes

- Prefer `./gradlew` over a system Gradle install for reproducible builds.
- Cache `~/.gradle/caches` and the project `.gradle/` wrapper distribution when possible.
- Run `./gradlew test lint assembleDebug` as a standard verification pipeline.
