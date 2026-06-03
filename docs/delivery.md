# Delivery runbook

This document describes how to build, sign, and promote Android artifacts from local development through Google Play production release.

## Overview

| Stage | Artifact | Destination |
|-------|----------|-------------|
| Local build | Unsigned or debug APK/AAB | Device / emulator |
| Signed release | Signed AAB (preferred) or APK | CI artifact store |
| Internal testing | Signed AAB | Google Play — Internal testing track |
| Beta | Signed AAB | Google Play — Closed or Open testing track |
| Production | Signed AAB | Google Play — Production track |

Google Play requires **Android App Bundles (AAB)** for new apps. Use `bundleRelease` for store uploads; use `assembleRelease` only when a standalone APK is explicitly required.

## Prerequisites

- Android SDK (API level defined in the project `build.gradle`)
- JDK 17+ (or the version pinned in the project)
- A release keystore (`.jks`) stored outside the repository — never commit keystore files
- Access to [Google Play Console](https://play.google.com/console) for the target application

## Local build

### Debug (development)

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

Install on a connected device:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Release (unsigned)

```bash
./gradlew assembleRelease
# or, for Play Store–ready artifact:
./gradlew bundleRelease
```

Outputs:

- APK: `app/build/outputs/apk/release/app-release-unsigned.apk`
- AAB: `app/build/outputs/bundle/release/app-release.aab`

Release builds require signing configuration (see below) before they are suitable for distribution.

## Signing

### Keystore setup

Generate a release keystore once and store it in a secure secrets manager (not in git):

```bash
keytool -genkey -v \
  -keystore release.keystore \
  -alias release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Configure signing in `app/build.gradle` (or `app/build.gradle.kts`) using environment variables or a local `keystore.properties` file that is gitignored:

```properties
# keystore.properties (local only — do not commit)
storeFile=../release.keystore
storePassword=<STORE_PASSWORD>
keyAlias=release
keyPassword=<KEY_PASSWORD>
```

Reference the properties in Gradle:

```groovy
def keystorePropertiesFile = rootProject.file("keystore.properties")
def keystoreProperties = new Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(new FileInputStream(keystorePropertiesFile))
}

android {
    signingConfigs {
        release {
            storeFile file(keystoreProperties['storeFile'])
            storePassword keystoreProperties['storePassword']
            keyAlias keystoreProperties['keyAlias']
            keyPassword keystoreProperties['keyPassword']
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

### CI signing

In CI, inject keystore credentials via secret environment variables (placeholder names — configure in your CI provider):

| Variable | Purpose |
|----------|---------|
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded release keystore |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias |
| `ANDROID_KEY_PASSWORD` | Key password |

Typical CI flow:

1. Decode the keystore to a temporary path.
2. Write a transient `keystore.properties` or pass values as Gradle properties.
3. Run `./gradlew bundleRelease`.
4. Upload the signed AAB as a CI artifact.

## Release channels

| Channel | Audience | Review required | Typical use |
|---------|----------|-----------------|-------------|
| Internal testing | Up to 100 testers (Play Console users) | No | QA smoke tests, daily builds |
| Closed testing | Invited email lists or Google Groups | No (first upload may require review) | Stakeholder beta, pre-release validation |
| Open testing | Public opt-in | Yes | Public beta |
| Production | All users | Yes | Live release |

Version codes must monotonically increase for every upload to any track. Bump `versionCode` (and `versionName` as appropriate) in `app/build.gradle` before each release.

## Production promotion

### 1. Build and verify the signed AAB

```bash
./gradlew bundleRelease
```

Verify the artifact:

```bash
# Confirm signing certificate
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab

# Optional: inspect with bundletool
bundletool validate --bundle=app/build/outputs/bundle/release/app-release.aab
```

Run automated and manual QA against the release build before uploading.

### 2. Upload to Google Play Console

**Manual upload:**

1. Open [Google Play Console](https://play.google.com/console) → select the app.
2. Navigate to **Release** → choose the target track (Internal, Closed, Open, or Production).
3. Click **Create new release** → upload the signed AAB.
4. Add release notes and submit for review (Production and Open testing require Google review).

**Automated upload (CI):**

Use [Gradle Play Publisher](https://github.com/Triple-T/gradle-play-publisher) or the [Google Play Developer API](https://developers.google.com/android-publisher) with a service account JSON key stored as a CI secret (e.g. `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON`).

Example Gradle Play Publisher configuration:

```groovy
play {
    serviceAccountCredentials.set(file("play-service-account.json"))
    track.set("internal")  // internal | alpha | beta | production
}
```

### 3. Promote between tracks

Promotion moves a tested release to a broader audience without rebuilding:

1. In Play Console, open the track containing the validated release (e.g. **Internal testing**).
2. Select the release → **Promote release** → choose the target track (e.g. **Production**).
3. Confirm version code, release notes, and rollout percentage (staged rollout recommended for Production).
4. Submit for review if required.

Recommended promotion path:

```
Local build → Internal testing → Closed testing → Production
                     ↓ (optional)
               Open testing (public beta)
```

### 4. Staged rollout (Production)

For Production releases, use staged rollout to limit blast radius:

1. Start at 5–10% of users.
2. Monitor crash rates (Firebase Crashlytics / Play Console vitals) for 24–48 hours.
3. Increase rollout incrementally (20% → 50% → 100%) or halt and ship a hotfix if regressions appear.

### 5. Rollback

If a critical issue is found post-release:

- **Staged rollout in progress:** Halt the rollout in Play Console before it reaches 100%.
- **Full rollout:** Upload a previous known-good AAB with a higher `versionCode`, or use Play Console **Release management** to deactivate the bad release if no replacement is ready yet.

## Artifact retention

Store signed AAB files and mapping files (`app/build/outputs/mapping/release/mapping.txt`) for every production release. Mapping files are required to deobfuscate crash reports.

## Checklist

- [ ] `versionCode` and `versionName` bumped
- [ ] Release build signed with production keystore
- [ ] QA passed on physical devices (multiple API levels if applicable)
- [ ] ProGuard/R8 mapping file archived
- [ ] AAB uploaded to Internal testing and validated
- [ ] Release promoted through agreed channel path
- [ ] Production rollout staged and monitored
