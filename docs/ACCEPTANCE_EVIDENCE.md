# Acceptance evidence — no full release sign-off

Evidence refers to the current source and debug builds (pass 6). **Unit/instrumentation-compiled PASS is not end-to-end acceptance PASS.** All 56 JVM tests are synthetic and run on the JVM, not Android. Android instrumentation suites compile but have not executed — no KVM-capable host or physical device was available. No screenshot, TalkBack, network-observation, real GPS/provider, API-authentication, or native-model result exists.

**Pass 6:** added Android pilot lifecycle/location/sensor adapters and 4 JVM sensor tests (60 total). A user-authorised realme RMX3782 (Android 15) was connected through USB/IP: both APKs were installed with `adb install -r` and explicit activities cold-launched. The pilot permission dialog was shown and fine/coarse location granted; system Location-off showed the expected reduced state; after enabling Location, `dumpsys location` recorded the pilot's 2 s/5 m GPS registration and its removal on End trip. The 69.9-second request received 0 fixes and the MapView remained blank/`Map loading`, so there is still no successful GPS, sensor, Mappls authentication/tile/provider/audio result. **Pass 5:** staged Mappls plugin/services/BOM/Maps SDK dependencies and added a separate `:pilot` native-MapView/GPS shell so the offline APK remains free of Mappls assets/native libraries. The pilot APK signing SHA-256 matches the supplied debug identity. This only proves compilation/package wiring: the available AVD remained `adb offline` and no physical target existed, so no Mappls authentication, tile, live GPS, route, nearby, reverse-geocode, or screenshot result exists. **Pass 4:** provider-independent map/infrastructure/facility contracts, offline/connected variants, Room v3 infrastructure cache, trace handling, and guarded local-inference interfaces were added. The 47 prior JVM tests remain and 9 new tests passed (56 total; 0 failures/errors/skips): offline startup/provider switching, authentication failure, missing/expired attributes, facility non-capability behavior, wrong heading/parallel suppression, duplicate warning suppression, Rescue priority, and local model failure/integrity states. This is JVM evidence only. Neither Mappls API nor SDK was authenticated/installed, and no real map claim is made. Offline APK SHA-256: `a773a8c19129a1af8761a32a9728f79e404832f1a363bf167ad9e74cc95c178e`; connected-pilot APK SHA-256: `ba33999b75749d7d55c10c9245853300167cf7743dd497b55ff2564026babb8d`; offline instrumentation APK SHA-256: `46ddbad5f9dfbe6e15fa377f84c0433d4050b7eb2932280491db8aecf8244929`; connected-pilot instrumentation APK SHA-256: `30dd689dd8da53799452924d9d29ac04d161abcde3c8539492d43347cc103cd7`. See `docs/evidence/pass4-final-clean-build.log`, `pass4-{offline,pilot,offline-test,pilot-test}-apk.log`, `pass4-offline-package.log`, `pass4-localisation.log`, `pass4-apk-sha256.txt`, and `pass4-junit/`.

The acceptance outcomes below are not promoted to device PASS. A04/A06/A07/A08/A12/A21 still require execution of Room instrumentation (now including a compiled v2→v3 migration test); A15/A20 remain device-blocked. A09/A18/A10/A16/A17/A19 gain only the additional synthetic/provider boundary coverage described above.

| ID | Evidence and outcome | Acceptance gap |
|---|---|---|
| A01 | PASS unit: `RescueTest.A01_brakingIsNotImpact` | Device replay untested |
| A02 | PASS unit: `A02_missingGpsIsNotZero` | Rendered unknown-speed UI untested |
| A03 | PASS unit: `A03_safeWinsTimeoutRace` | Actual gesture/timer races untested |
| A04 | PASS unit: `RescueTest.A04_timeoutHasExactlyTwoLogicalRows` **and** PASS Room-reopen: `RoomReopenTest.A04_timeoutRetryIsUniqueAcrossReopen` (compiled, unexecuted — closes/reopens real SQLite across two Gradle-driven reopen cycles, verifies outbox row count via raw SQL) | Execution on a device/emulator; true process-death (not just DB reopen) |
| A05 | PASS unit: `A05_manualWithoutFix` | Hold/accessible-confirm gesture untested |
| A06 | PASS unit: `A06_cancelCannotSendLater` **and** PASS Room-reopen: `RoomReopenTest.A06_cancelBeforeReconnectAcrossReopen` (compiled, unexecuted) | Execution on device; real restart/reconnect sequence |
| A07 | PASS unit: `A07_duplicateAckAddsOneEvent` **and** PASS Room-reopen: `RoomReopenTest.A07_duplicateAcknowledgementAcrossReopen` (compiled, unexecuted) | Inbox UI and persistence execution untested |
| A08 | PASS unit: `A08_restoreInterruptsAndRejectsOldTimer` **and** PASS Room-reopen: `RoomReopenTest.A08_reopenThenRestoreInterruptsSameIncident` (compiled, unexecuted) | Actual process kill/reboot untested; DB reopen is not process-death |
| A09 | PASS unit: `PreventTest.A09_onlyConnectedGate` **and** PASS geographic matcher: `GeoMatcherTest.A09_forwardConnectedGateAndBarrier` (replays real fixture coordinates, both edges, checks barrier reason code) | Device-side `CorridorLoaderTest` execution; real GPS matching |
| A10 | PASS fake-runtime: `SafetySessionTest.A10_rescueCommandPreemptsBeforePersistenceAndRejectsCallback`; PASS pure gate: `AudioTest.A10_checkInStopsPlaybackAndIgnoresLateCallback` | No audible playback exists — all 6 reviewed recordings are missing (`MISSING_RECORDING`); real `MediaPlayer`/device audio-focus behavior untested |
| A11 | PASS unit: `A11_correctionPreservesOriginals` and partial-submission test | Actual correction UI/history through Room untested |
| A12 | PASS unit: `A12_exactExpiryPrecedesReconnect` **and** PASS Room-reopen + rollback: `RoomReopenTest.A12_expiryAndRollbackAcrossReopen` (compiled, unexecuted); PASS clock-rollback unit: `ClockTest` (5 tests) including explicit non-recall discard | Persisted expiry and reboot clock rollback execution on device |
| A13 | PASS unit: `A13_endStopsReplay` | Replay only; no real sensor adapters are installed |
| A14 | PASS unit: `A14_repositoryScopeAndRevocation` | Android refusal screenshot and deep-link tests untested; no incident deep links exposed |
| A15 | BLOCKED end-to-end: merged-manifest/asset checks PASS (`scripts/check_offline_package.py`, `verify_debug_apk.py` on both APKs) | No KVM/device this pass either; emulator booted but `adb` reported it `offline` for the full attempt window on both tries (`emulator.log`, `emulator-attempt2.log`) |
| A16 | PARTIAL: missing/invalid output and throwing/slow fake runtime tests PASS (`AssistantTest`); PASS lifecycle-level: `SafetySessionTest.defaultOffPublishesImmediateTemplateWithoutRuntime` | No real weights, native runtime, process kill or low-memory comparison exists |
| A17 | PASS unit: `AssistantTest` stale/contradictory ID and late revision tests; PASS lifecycle: `SafetySessionTest.A19_rescueCancelsRealSelectorWithFakeRuntime` (also covers A19) | Native/UI integration absent |
| A18 | PASS geographic matcher: `GeoMatcherTest.A18_reverseApproach`, `parallelUncertaintySuppressesRatherThanSnaps`, `continuityRejectsDisconnectedServiceRoadAndTeleport`, `orderedSamplesAndRepeatedApproaches`, `invalidMissingAndWrongHeadingAreSilent`, `reasonBufferIsBoundedAndRescueRemainsSilent`; recap reasons now persist through Room and clear on deletion (`RoomReopenTest.A21_resetClearsAllTablesAndRecapAcrossReopen`, compiled/unexecuted) | Device execution; real multi-minute GPS traces beyond the two/three-sample synthetic cases tested |
| A19 | PASS: `SafetySessionTest.A10_...` (same coordinator test covers audio) and `A19_rescueCancelsRealSelectorWithFakeRuntime` (fake runtime ignores cancellation internally; coordinator still discards the late result); PASS `AudioTest.A19_interruptionStopsAndReplacementRejectsOldCallbacks` | Selector/audio are connected to real Activity lifecycle calls (`onStart/onStop/onTrimMemory/onLowMemory`) but never exercised on a device; no native process/audio work exists to actually preempt |
| A20 | UNTESTED/incomplete: static-only PASS `scripts/check_localisation.py` (key/placeholder parity, draft notice present) | No device screenshots/TalkBack run; Tamil strings are unreviewed drafts; countdown ring now scales with text size (visual claim only, unverified at 200%) |
| A21 | PASS Room-reopen: `RoomReopenTest.A21_resetClearsAllTablesAndRecapAcrossReopen` (compiled, unexecuted — verifies `snapshot`/`outbox`/`journal` all empty after `reset()` and reopen) and `settingsAndBoundedRecapSurviveReopen` (language/haptics/bounded-recap persistence) | Execute on device; UI-triggered deletion after a real process restart |

## Test inventory (pass 2)

- `RescueTest`: 17 tests, 0 failures/errors/skips (unchanged from pass 1).
- `PreventTest`: 5 tests, 0 failures/errors/skips (unchanged).
- `AssistantTest`: 4 tests, 0 failures/errors/skips (unchanged). All runtime adapters here are **fakes**.
- `GeoMatcherTest`: 8 tests, 0 failures/errors/skips. **New.** Uses real coordinates extracted from `design/fixtures/demo_corridor.geojson`, with a SHA-256 provenance check against that exact file.
- `ClockTest`: 5 tests, 0 failures/errors/skips. **New.**
- `AudioTest`: 4 tests, 0 failures/errors/skips. **New.** All backends are fakes; no real `MediaPlayer` exercised.
- `SafetySessionTest`: 4 tests, 0 failures/errors/skips. **New.** Exercises the real `SafetySession` coordinator class with fake audio/runtime backends.
- **Total: 47 JVM tests, 0 failures/errors/skips**, from a clean `:core:clean :app:clean` rebuild (`docs/evidence/pass2/final-clean-validation.log`).
- `PersistenceTest` (3), `RoomReopenTest` (7, including the new settings/recap test), `MigrationTest` (1) and `CorridorLoaderTest` (2): **13 Android instrumentation tests authored and compiled, not executed.** `verify_debug_apk.py --instrumentation` independently confirmed the test APK's package, target package, lack of Internet/SMS/call permissions, archive integrity, and byte-for-byte exported Room schema (v1 and v2) match.

## Device attempts this pass

1. `emulator -accel-check` → `/dev/kvm is not found: VT disabled in BIOS or KVM kernel module not loaded` (`docs/evidence/pass2/emulator-acceleration.log`).
2. First software-emulator launch (`-accel off`, headless): booted QEMU, but `adb devices` reported `emulator-5554 offline` for the entire session; no instrumentation was attempted against it (`docs/evidence/pass2/emulator.log`, carried from the earlier attempt).
3. Second software-emulator launch this pass (`-accel off -gpu off`, 90 s timeout, polled every 5 s for 90 s): same `emulator-5554 offline` result throughout (`docs/evidence/pass2/emulator-attempt2.log`, `devices.log`).
4. `adb devices -l` with no emulator running also found no physical device attached to this host.

No personal/production device was wiped or used, per instruction. If a dedicated test device or KVM-capable host becomes available, run:

```sh
./gradlew --offline :app:connectedDebugAndroidTest
```

JUnit XML for all 47 passing JVM tests was copied to `docs/evidence/pass2/junit/`. Other evidence and reproducible commands are in `IMPLEMENTATION_STATUS.md`.
