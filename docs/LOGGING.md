# Logging policy

This project uses [Timber](https://github.com/JakeWharton/timber) with a JSON structured log tree for aggregation and PII-aware release logging.

## Log levels

| Build   | Default level | Trees planted                                      | Notes                                      |
|---------|---------------|----------------------------------------------------|--------------------------------------------|
| Debug   | VERBOSE       | `Timber.DebugTree`, `StructuredJsonTree`           | Full console + JSON lines for local testing |
| Release | INFO          | `ReleaseLogTree`, `StructuredJsonTree` (INFO+)     | DEBUG/VERBOSE suppressed                 |

Set the minimum release log level at build time via the `LOG_LEVEL` environment variable (`VERBOSE`, `DEBUG`, `INFO`, `WARN`, `ERROR`). This is compiled into `BuildConfig.LOG_LEVEL`.

```bash
LOG_LEVEL=WARN ./gradlew assembleRelease
```

## PII redaction

All release logs and JSON structured output pass through `PiiRedactor` before emission. The following patterns are replaced:

- Email addresses → `[REDACTED_EMAIL]`
- Phone numbers → `[REDACTED_PHONE]`
- Bearer tokens → `Bearer [REDACTED_TOKEN]`
- Credit card numbers → `[REDACTED_CARD]`

**Do not log:** passwords, session tokens, government IDs, full payment details, or raw user-generated content without explicit consent.

## Centralized log forwarding

Structured JSON logs are written to stdout (one JSON object per line). Forward them to your centralized sink using the configuration in [`config/log-forwarding.yaml`](config/log-forwarding.yaml):

- **Google Cloud Logging** — Cloud Logging agent or Fluent Bit `google_cloud` output
- **Datadog** — Datadog Android SDK or Fluent Bit `datadog` output
- **ELK** — Filebeat/Fluent Bit shipping stdout to Elasticsearch

In CI/release pipelines, attach the build version and ProGuard mapping ID as log attributes for correlation with crash reports.

## ProGuard / R8 mapping upload

Release builds with `minifyEnabled true` produce a mapping file at:

```
app/build/outputs/mapping/release/mapping.txt
```

Upload mappings alongside crash reports so production stack traces are readable:

```bash
./scripts/upload-proguard-mapping.sh \
  --mapping app/build/outputs/mapping/release/mapping.txt \
  --version "$VERSION_NAME" \
  --build "$BUILD_NUMBER"
```

Supported backends (configure via env vars — see script header):

- Firebase Crashlytics (`FIREBASE_APP_ID`, `FIREBASE_TOKEN`)
- Datadog (`DATADOG_API_KEY`, `DATADOG_APP_ID`)

Mappings must be uploaded for every release build before rollout.

## Initialization

Logging is initialized in `App.onCreate()` via `AppLogger.init()`. Do not call `Timber.plant()` elsewhere.
