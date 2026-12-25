#!/usr/bin/env bash
# Fails unless the APK is a non-debuggable build signed with the release key.
# Needs ANDROID_HOME, BAKUL_KEYSTORE_FILE and BAKUL_KEYSTORE_PASSWORD.
set -euo pipefail

apk="$1"
tools="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"

badging="$("$tools/aapt2" dump badging "$apk")"
if grep -q '^application-debuggable' <<<"$badging"; then
  echo "::error::The APK is debuggable."
  exit 1
fi

normalize() { tr -d ':[:space:]' | tr '[:upper:]' '[:lower:]'; }
expected="$(keytool -list -v -keystore "$BAKUL_KEYSTORE_FILE" -storepass:env BAKUL_KEYSTORE_PASSWORD -alias bakul |
  sed -n 's/^.*SHA256: //p' | head -1 | normalize)"
actual="$("$tools/apksigner" verify --print-certs "$apk" |
  sed -n 's/^.*certificate SHA-256 digest: //p' | head -1 | normalize)"

if [ -z "$expected" ] || [ "$expected" != "$actual" ]; then
  echo "::error::The APK is not signed with the release key."
  exit 1
fi
echo "Release APK verified. Certificate SHA-256: $actual"
