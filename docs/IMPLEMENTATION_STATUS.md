# VEGAM implementation status

**Status snapshot:** 26 December 2026

VEGAM is an experimental Android project. Its shippable path in this repository is a fictional offline demo; no build here is approved for emergency use.

## Current project shape

- `:app` builds the `offlineDemo` flavor (`in.vegam.demo`). It uses synthetic scenarios, fictional local data, Compose, and Room. Its manifest has no Internet, SMS, or phone-call permission.
- `:core` contains Android-free Kotlin reducers, road matching, advisory rules, provider contracts, local audio/assistant selection boundaries, and sensor heuristics.
- `:pilot` is a separate experimental app (`in.vegam.demo.pilot`) with Mappls SDK integration and user-started foreground GPS/sensor sampling. Its manifest has network and location permissions, but no SMS, call, or message-delivery permission.
- `-PvegamOfflineOnly` excludes `:pilot` and is the recommended property for building or testing the offline demo.

The former `app/src/connectedPilot` source tree was not a configured app flavor. The actual Mappls integration lives in `:pilot`.

## Implemented

- Fictional trip flow, synthetic possible-incident check-in and local SOS scenarios.
- Local simulation of consent, offline/online state, alert delivery, contact acknowledgements, corrections, expiry, and incident history.
- Room schema version 3, snapshot/journal/outbox state, migrations, and bounded local infrastructure cache.
- Bundled corridor parsing, direction/continuity road matching, ambiguity reasons, and fixture-based Prevent advisories.
- Provider-neutral map, location, routing, infrastructure, facility, and connectivity contracts. These are interfaces and core logic; they do not establish live provider behavior.
- Experimental sensor buffer and candidate evaluator in `:core`, plus Android sensor and GPS adapters in `:pilot`.
- English UI and unreviewed Tamil draft strings. Local explanation templates are active; native LLM inference is disabled.

## Recorded validation and its limits

- The pass-6 implementation notes report 60 passing JVM tests. The current source tree contains 60 JVM `@Test` methods; this cleanup pass did not rerun them.
- The current source tree contains 15 Android instrumentation `@Test` methods. The latest Actions run caught a compile error in `MainPipelineDeviceTest` because a Room database was used with Kotlin `use`; the database is now closed explicitly with `try/finally`. CI has not yet rerun this fix, and no instrumentation suite has been reported as executed.
- Earlier pass-6 notes record an Android 15 device session: the pilot registered and removed its foreground GPS request as expected, but received zero location fixes and showed a blank/loading map. This did not validate GPS fixes, Mappls authentication or tiles. The referenced raw pass-6 logs/screenshots are not present in this repository.
- GitHub Pages deployment is configured through `.github/workflows/pages.yml` and has completed successfully. The Android emulator workflow is separately defined in `.github/workflows/android-emulator.yml`; check its Actions run history for current CI results.

## Open gaps

- Crash-detection accuracy and thresholds have not been validated against real incidents or representative sensor data.
- The offline demo does not use real location or sensors and never sends a real alert.
- The Mappls pilot has no recorded successful map render or location fix. Nearby, routing, facility, and reverse-geocoding integrations are not proven.
- Reviewed audio files are absent; cues are visual. No native inference runtime or model weights are included.
- Tamil text is draft copy. TalkBack, large-text, broad device coverage, process-death recovery, and accessibility acceptance remain incomplete.
- No release signing, production backend, authenticated recipient workflow, emergency transport, or emergency-use sign-off exists.

## Useful commands

```sh
# Build the offline demo
./gradlew -PvegamOfflineOnly :app:assembleOfflineDemoDebug

# Run JVM tests
./gradlew -PvegamOfflineOnly :core:test

# Build Android instrumentation APK (does not execute it)
./gradlew -PvegamOfflineOnly :app:assembleOfflineDemoDebugAndroidTest

# Static package and string checks
python scripts/check_offline_package.py
python scripts/check_localisation.py
```

See [Acceptance evidence](ACCEPTANCE_EVIDENCE.md), [Device test plan](DEVICE_TEST_PLAN.md), and [Mappls integration](MAPPLS_INTEGRATION.md) for validation boundaries and next steps.
