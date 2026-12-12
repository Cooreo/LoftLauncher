#!/bin/bash
set -euo pipefail
log="$RUNNER_TEMP/device.log"
if ! ./gradlew connectedDebugAndroidTest --console=plain 2>&1 | tee "$log"; then
  adb logcat -b crash -d >> "$log" || true
  grep -E '(^e: |error:|FAILED|Exception|Caused by:|Assertion|FATAL|No .*found|[Ee]xpected|com.cooreo.loftlauncher\..+\(.*kt:)' "$log" | head -35 | while read -r line; do
    echo "::error::$line"
  done
  exit 1
fi
