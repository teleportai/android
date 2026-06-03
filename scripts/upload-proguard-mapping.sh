#!/usr/bin/env bash
# Upload ProGuard/R8 mapping files alongside crash reports for deobfuscated stack traces.
#
# Environment variables (set one backend):
#   Firebase Crashlytics: FIREBASE_APP_ID, FIREBASE_TOKEN
#   Datadog:              DATADOG_API_KEY, DATADOG_APP_ID
#
# Usage:
#   ./scripts/upload-proguard-mapping.sh \
#     --mapping app/build/outputs/mapping/release/mapping.txt \
#     --version 1.0.0 \
#     --build 42

set -euo pipefail

MAPPING=""
VERSION=""
BUILD=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --mapping) MAPPING="$2"; shift 2 ;;
    --version) VERSION="$2"; shift 2 ;;
    --build)   BUILD="$2";   shift 2 ;;
    *) echo "Unknown argument: $1" >&2; exit 1 ;;
  esac
done

if [[ -z "$MAPPING" || ! -f "$MAPPING" ]]; then
  echo "Error: --mapping must point to an existing mapping.txt file" >&2
  exit 1
fi

VERSION="${VERSION:-unknown}"
BUILD="${BUILD:-0}"

upload_firebase() {
  echo "Uploading mapping to Firebase Crashlytics (app=$FIREBASE_APP_ID, version=$VERSION, build=$BUILD)..."
  curl --silent --show-error --fail \
    -X POST \
    -H "Authorization: Bearer ${FIREBASE_TOKEN}" \
    -F "appId=${FIREBASE_APP_ID}" \
    -F "versionName=${VERSION}" \
    -F "buildVersion=${BUILD}" \
    -F "file=@${MAPPING}" \
    "https://firebasecrashlytics.googleapis.com/v1/projects/-/apps/${FIREBASE_APP_ID}/mappingFiles:upload"
  echo "Firebase mapping upload complete."
}

upload_datadog() {
  echo "Uploading mapping to Datadog (app=$DATADOG_APP_ID, version=$VERSION, build=$BUILD)..."
  curl --silent --show-error --fail \
    -X POST \
    -H "DD-API-KEY: ${DATADOG_API_KEY}" \
    -H "Content-Type: text/plain" \
    --data-binary "@${MAPPING}" \
    "https://api.datadoghq.com/api/v2/proguard/map?service_name=${DATADOG_APP_ID}&version_name=${VERSION}&version_code=${BUILD}"
  echo "Datadog mapping upload complete."
}

if [[ -n "${FIREBASE_APP_ID:-}" && -n "${FIREBASE_TOKEN:-}" ]]; then
  upload_firebase
elif [[ -n "${DATADOG_API_KEY:-}" && -n "${DATADOG_APP_ID:-}" ]]; then
  upload_datadog
else
  echo "Error: configure Firebase (FIREBASE_APP_ID, FIREBASE_TOKEN) or Datadog (DATADOG_API_KEY, DATADOG_APP_ID)" >&2
  exit 1
fi
