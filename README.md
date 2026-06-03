# android

Android application for Teleport AI.

## Getting started

```bash
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Deployment

Build, signing, release channels, and Google Play promotion are documented in [docs/delivery.md](docs/delivery.md).

**Quick reference:**

1. **Build** — `./gradlew bundleRelease` produces a signed AAB at `app/build/outputs/bundle/release/`.
2. **Artifact** — Upload the signed AAB (Android App Bundle) to Google Play Console; APK is for sideloading only when explicitly needed.
3. **Promotion** — Release through Play tracks: Internal testing → Closed testing → Production, with optional Open testing for public beta. Use staged rollout for production releases.

See the full runbook for keystore setup, CI signing variables, and rollback procedures.
