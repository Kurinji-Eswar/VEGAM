# VEGAM device test plan

The offline demo is fictional and does not send external messages. Use a dedicated,
authorised Android phone with USB debugging. Installing with `adb install -r`
preserves its existing app data. Run `--reset-demo-data` only when it is acceptable
to clear the **VEGAM demo app's** local history for a repeatable UI run; the runner
never wipes the phone.

## One command

```sh
export ANDROID_HOME=/path/to/android-sdk
python3 scripts/test_main_pipeline.py --sdk "$ANDROID_HOME" --serial DEVICE_SERIAL
# For a rerun after reviewing the demo history that will be cleared:
python3 scripts/test_main_pipeline.py --sdk "$ANDROID_HOME" --serial DEVICE_SERIAL --reset-demo-data
```

## GitHub-hosted emulator

`.github/workflows/android-emulator.yml` boots a fresh API 35 x86_64 emulator
on an Ubuntu Actions runner and runs the same script with `--online-gradle`.
`-PvegamOfflineOnly` excludes the Mappls pilot from this credential-free build.
The workflow uploads the JSON command report, JVM JUnit XML, emulator logcat,
final screenshot and activity dump as `vegam-emulator-evidence`, even on failure.
The pass/fail gate is deterministic Android instrumentation. ARTEMIS can use
the same booted ADB emulator for exploratory testing once its model credentials
are configured, but it is not part of this gate.
It is ready to execute once this tree is committed to a GitHub repository with
Actions enabled. No GitHub run has occurred from this local uncommitted tree.

The runner performs static package and localisation checks, all `:core:test` JVM
tests, offline APK/test-APK builds, lint, independent APK checks and archive CRC,
then installs both APKs. It executes the Room persistence, reopen, migration,
and corridor instrumentation suites individually. Finally,
`MainPipelineDeviceTest` drives the actual Compose UI and checks Room state for:

1. Explore → recipients → start trip → moving impact → check-in.
2. Help while offline → exactly two unique queued local alerts.
3. Reconnect → two simulated deliveries → Meena acknowledgement.
4. Unauthorised contact view denied → correction preserves originals.
5. Close incident → end trip → save haptic and draft-Tamil settings.

Every command and its result tail is written to `docs/evidence/automation/*.json`.
An exit status of 0 means all steps passed; 2 means build/package failure,
3 means device/installation failure, and 4 means instrumentation failure.
The Android test requires fresh demo data, so an existing incident produces a
clear precondition failure instead of silently deleting data.

## Coverage ceiling

This suite checks the main fictional flow on a real Android runtime. It does not
validate crash-detection accuracy, real emergency delivery, Mappls authentication,
live GPS/map tiles, audio playback, Tamil translation quality, TalkBack, process
kill, or Android permission-revocation behavior. The pilot is a separate app and
must be tested as a distinct device campaign. Keep the emergency-use gate closed.

## Current host status (24 December 2026)

`python3 scripts/check_offline_package.py` and `python3 scripts/check_localisation.py`
passed. The new instrumentation class has **not** compiled or run here: this
copied NixOS workspace has no Java on `PATH`, no Gradle distribution cache, and
no attached USB device. The copied generic Linux ADB binary cannot execute on
this host without a compatible runtime. ARTEMIS was inspected at
`/home/rose/Downloads/agent/artemis`; its copied virtual environment had no
Python executable. An attempted `uv run --offline artemis doctor` replaced that
broken environment with a new incomplete one because `opencv-python` was not
in the offline cache. ARTEMIS also requires an ADB-online device. Do not report
the new phone flow as passing until the runner records an actual device result.
