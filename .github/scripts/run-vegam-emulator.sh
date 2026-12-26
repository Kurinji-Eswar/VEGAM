#!/usr/bin/env bash
set -uo pipefail

mkdir -p docs/evidence/automation/ci
adb devices -l > docs/evidence/automation/ci/devices.txt 2>&1

serial="${ANDROID_SERIAL:-emulator-5554}"
status=0
python3 scripts/test_main_pipeline.py \
  --sdk "$ANDROID_HOME" \
  --serial "$serial" \
  --reset-demo-data \
  --online-gradle \
  || status=$?

adb -s "$serial" logcat -d -v threadtime > docs/evidence/automation/ci/logcat.txt 2>&1 || true
adb -s "$serial" exec-out screencap -p > docs/evidence/automation/ci/final-screen.png 2>/dev/null || true
adb -s "$serial" shell dumpsys activity activities > docs/evidence/automation/ci/activity.txt 2>&1 || true

exit "$status"
