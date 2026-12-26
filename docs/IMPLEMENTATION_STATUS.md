# VEGAM implementation and validation

## Outcome, pass 6 — lifecycle and sensing

- Reworked `PilotActivity` with native `MapView` lifecycle forwarding, map-ready/error diagnostics, explicit foreground trip lifecycle, duplicate-listener prevention, location permission denial handling, GPS-disabled/recovery handling, listener cleanup, fix freshness/accuracy/speed/bearing display, camera following and recentering. No device has exercised this code.
- Added `SensorFusionEngine`, `MotionSampleBuffer`, `ImpactEvidenceCollector` alias, `CrashCandidateEvaluator`, and Android `TripSensorManager`. Sensors are active only during a pilot trip and stop on teardown. The experimental evaluator never sends anything; check-in is a local simulation.
- Added `PilotAudio`, a cancellable bundled-only six-cue English/Tamil mapping. All recordings remain absent, so it reports `MISSING_RECORDING`; no TTS/network fallback exists.
- **60 JVM tests passed** (0 failures/errors): 56 preserved plus 4 sensor-engine tests. Offline APK isolation remains intact and both APKs build offline.
- Physical-device evidence is now available on the user-authorised realme RMX3782 (Android 15): both APKs installed with `adb install -r` (no wipe); offline `MainActivity` and pilot `PilotActivity` cold-launched. Runtime location permission was granted. The pilot displayed the GPS-disabled reduced state when system Location was off, then registered its 2 s / 5 m foreground GPS request when Location was enabled, and removed that registration after End trip. The handset delivered **0 fixes** during the 69.9 s active window, and MapView stayed visually blank/`Map loading`; this is not Mappls authentication/tile/GPS success. Evidence: `pass6-device-validation.log` and screenshots `pass6-pilot-{explicit-launch,location-granted,gps-enabled,trip-ended}.png`.
- APK SHA-256: offline `b58c5156a4e293329bc9bf9034687fa1d37818d335db14d409cfafbfe71c7247`; pilot `beb9d6f297919a01b9e54d9329494d6b11b61b4ba818dacc18062a240694df6f`. Evidence: `docs/evidence/pass6-{build,final-build,apk-sha256,junit,emulator}.log`.

## Outcome, pass 5 — staged Mappls pilot runtime

Pass 5 performed a connected dependency-staging build, installed Android Platform 35/Build Tools 35.0.0, and resolved the official supplied Mappls artifacts: services plugin/classpath `com.mappls.services:mappls-services:1.0.0`, BOM `com.mappls.sdk:mappls-bom:2.0.0`, and resolved Maps SDK `com.mappls.sdk:mappls-android-sdk:9.0.0`.

- Added separate `:pilot` application module (`in.vegam.demo.pilot`) to contain the Mappls plugin/runtime. The plugin was proven unsafe for the original flavor module because it wrote a Mappls configuration asset to the offline APK; `:app` is now offline-only and a clean rebuild confirms no Mappls asset/native runtime remains.
- `:pilot` applies `com.mappls.services.android`, processes the supplied configuration files without exposing contents, hosts a real native Mappls `MapView` via Compose, handles map-ready/map-error states, follows/recentres a valid GPS fix, and has an explicit Start/End GPS location lifecycle (2 s / 5 m foreground sampling, accuracy/speed/bearing display). It has no external messaging code or SMS/call permission.
- Actual pilot APK signer SHA-256 matched the supplied debug identity: `F2:2C:74:61:DA:5D:E4:F5:5A:9F:AE:FD:73:3B:6B:16:91:78:7C:52:8A:D1:90:47:36:E4:C6:AC:DE:21:68:37`.
- **56 JVM tests remain passing**. Offline demo debug/test APK and pilot debug APK build. The final offline validation command passed; lint has no errors. The AGP 8.5.2/compileSdk 35 compatibility warning, Mappls native-library strip notice, KAPT test processor-option warning, and Kotlin deprecation warnings remain.
- The available `iTantra_Test` AVD was attempted with software acceleration; it remained `adb offline` for 120 seconds. No physical target was attached. Consequently there is no device installation, screenshot, authentication, map-tile, GPS, or live API evidence.
- No API was authenticated or exercised. Nearby search, POI-along-route, directions, reverse geocoding, and facility data remain behind the existing provider contracts until console entitlement and device validation are available.

Artifacts: offline APK `app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk` SHA-256 `5720b2c88d7485497dd96967b935e18779fafb17d5db90b81f8d09347937a798`; pilot APK `pilot/build/outputs/apk/debug/pilot-debug.apk` SHA-256 `9fbcb5eb789eb6800b71fbc14e1d260912faf6000ab1ab6767fcf44cb4ecbf4e`. Evidence: `docs/evidence/pass5-{sdk-stage,mappls-resolution,mappls-plugin-build,offline-clean-isolation,pilot-final-build,pilot-signing,validation,emulator,offline-apk,pilot-apk,isolation-check}.log` and `pass5-apk-sha256.txt`.

## Outcome, pass 4 — provider/offline architecture

This pass implemented substantial provider-independent functionality while preserving the offline demo: two build variants, typed map/infrastructure/facility/provider contracts, local trace handling, infrastructure cache schema/repository, and guarded local-inference contracts. No commit, publication, cloud LLM, real emergency messaging, or API credential output occurred.

### Implemented

- **Variants:** `offlineDemoDebug` (`in.vegam.demo`, no Internet/call/SMS permission) and `connectedPilotDebug` (`in.vegam.demo.pilot`, Internet/network-state/location permissions only; no call/SMS/external delivery). Both use the fictional local Room/Rescue flow. `verify_debug_apk.py` now validates the correct package and permission boundary for each variant.
- **Provider architecture:** added provider-neutral `MapProvider`, `LocationProvider`, `RoutingProvider`, `InfrastructureProvider`, `EmergencyFacilityProvider`, `RoadMatchingProvider`, and `ConnectivityMonitor`, plus `OfflineMapProvider`, `LocalInfrastructureProvider`, `MapplsMapProvider`, and `MapplsInfrastructureProvider`. Mappls adapters fail closed with typed unavailable/authentication/timeout/failure states; they do not make Rescue conditional on maps.
- **Prevent/facilities:** `TracePreventEngine` processes ordered valid heading+accuracy fixes through the existing matcher and logs local-fallback/invalid/ambiguous reasons. `FacilityDiscovery` exposes hospitals as sourced geographic records and leaves route/accessibility/time null unless an actual routing provider supplies them. It never claims capability, availability, or dispatch.
- **Persistence:** Room v3 adds the opt-in, expiring `infrastructure_cache` table and `RoomInfrastructureRepository`; migration `2→3` preserves prior snapshot data. `MigrationTest` gained a compiled device-side v2→v3 test. The cache only writes when the caller explicitly permits persistence.
- **Local LLM boundary:** added `LocalInferenceEngine`, `ModelManager`, SHA-256 integrity verifier, cancellation/memory-pressure interfaces, validator, and a disabled engine. No llama.cpp/JNI/weights are present or loaded; templates still win immediately.
- **Mappls audit:** both installed configuration files exist, but their contents were not read or printed. No Mappls Android SDK artifact was available in the offline cache and no verified official Maven coordinate/version or console entitlement was supplied. Therefore no Mappls API was authenticated and no real map was rendered. See `MAPPLS_INTEGRATION.md`.

### Verification

- **56 JVM tests passed**, 0 failures/errors/skips (the existing 47 are preserved; 9 provider/trace/local-model tests added).
- Clean offline build passed: `./gradlew --offline :app:clean :core:clean :core:test :app:assembleOfflineDemoDebug :app:assembleConnectedPilotDebug :app:assembleOfflineDemoDebugAndroidTest :app:lintOfflineDemoDebug :app:lintConnectedPilotDebug`.
- Both app APKs and both variant instrumentation APKs passed independent verification. Offline package and localisation checks passed. Each lint variant has 5 warnings and 0 errors (10 warnings across the two reports); the existing KAPT android-test processor-option and Gradle deprecation notices remain.
- No dedicated device was attached and no KVM is available (`docs/evidence/pass4-device-check.log`); no installation, cold launch, instrumentation execution, real GPS, real map, screenshot, TalkBack, or API authentication occurred.

### Pass-4 artifacts

- Offline APK: `app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk` — SHA-256 `a773a8c19129a1af8761a32a9728f79e404832f1a363bf167ad9e74cc95c178e`.
- Connected pilot APK: `app/build/outputs/apk/connectedPilot/debug/app-connectedPilot-debug.apk` — SHA-256 `ba33999b75749d7d55c10c9245853300167cf7743dd497b55ff2564026babb8d`.
- Offline instrumentation APK: `app/build/outputs/apk/androidTest/offlineDemo/debug/app-offlineDemo-debug-androidTest.apk` — SHA-256 `46ddbad5f9dfbe6e15fa377f84c0433d4050b7eb2932280491db8aecf8244929`.
- Connected-pilot instrumentation APK: `app/build/outputs/apk/androidTest/connectedPilot/debug/app-connectedPilot-debug-androidTest.apk` — SHA-256 `30dd689dd8da53799452924d9d29ac04d161abcde3c8539492d43347cc103cd7`.
- Evidence: `docs/evidence/pass4-final-clean-build.log`, `pass4-{offline,pilot,offline-test,pilot-test}-apk.log`, `pass4-offline-package.log`, `pass4-localisation.log`, `pass4-apk-sha256.txt`, and `pass4-junit/`.

Acceptance remains short of device-level sign-off: pass 4 adds JVM evidence for provider switching, provider authentication failure, missing attributes, stale/expired infrastructure, parallel/wrong-heading trace handling, duplicate warning suppression, Rescue priority, local-model failure, and offline startup. It does not turn A15/A20 or the compiled Room instrumentation acceptance into device PASS. `ACCEPTANCE_EVIDENCE.md` records this ceiling.

## Outcome, pass 3 revalidation

This pass made one non-functional Kotlin nullability cleanup in `MainActivity` (removing a compiler warning in the check-in haptic condition); no Rescue, persistence, Prevent, audio, assistant, networking, assets, or schema behavior changed. No commit or publication was made and external messaging remains disabled.

- **47 JVM tests passed** (0 failures/errors/skips), reproducing and exceeding the requested legacy 26-test baseline. The clean offline command was: `./gradlew --offline :core:clean :app:clean :core:test :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug`.
- Debug and debug-androidTest APKs built; `verify_debug_apk.py` passed on each. `check_offline_package.py` and `check_localisation.py` also passed. Lint completed with **5 existing warnings, 0 errors** (`MissingApplicationIcon`, `KaptUsageInsteadOfKsp`, and three `PluralsCandidate`); Gradle also emitted its existing Gradle-9 deprecation notice and a KAPT android-test processor-option notice.
- No dedicated target was attached (`adb devices -l` was empty), and `/dev/kvm` remains unavailable. Therefore no APK installation, instrumentation, cold launch, screenshot, TalkBack, or personal-device action occurred. This does **not** upgrade any device-level acceptance outcome.
- Current APK SHA-256 values: demo `caa47bae80184e00c9dc9f220c19ca595d664e4efc9996a4cd3e818e059c8274`; instrumentation `23d9a5c2aea1dc7824a010aaaf78764a538e04e913ce685bc5474f94fd12f053`.
- Evidence: `docs/evidence/pass3-final-clean-validation.log`, `pass3-final-apk.log`, `pass3-final-test-apk.log`, `pass3-final-package.log`, `pass3-final-localisation.log`, `pass3-device-check.log`, `pass3-apk-sha256.txt`, and `pass3-junit/`.

Acceptance status is unchanged from pass 2: A01–A03/A05/A11/A13/A14 have JVM evidence; A04/A06/A07/A08/A12/A21 have compiled but unexecuted Room-reopen/migration instrumentation coverage; A09/A18, A10/A19, A16/A17 have fake/pure local coverage; A15 and A20 remain blocked or untested on a device. See `ACCEPTANCE_EVIDENCE.md`.

## Outcome, pass 2

Continued the offline demo from the existing slice (pass 1 is preserved below). No commits, publication, real contact messages, model downloads or cloud calls were made. External messaging stays disabled.

- **47 JVM tests passed** (0 failures/errors/skips) in a clean `:core:clean :app:clean` offline rebuild — up from 26. New suites: `GeoMatcherTest` (8), `ClockTest` (5), `AudioTest` (4), `SafetySessionTest` (4); `AssistantTest`/`PreventTest`/`RescueTest` retained and extended.
- Offline lint, debug APK assembly and debug-androidTest APK assembly all succeeded in the same clean run. `scripts/verify_debug_apk.py` (extended with `--instrumentation`) passed independently against **both** APKs, including exported-Room-schema byte comparison inside the test APK.
- Four Android instrumentation suites were **authored and compiled** (`PersistenceTest`, `RoomReopenTest`, `MigrationTest`, `CorridorLoaderTest`) but **not executed**: WSL has no `/dev/kvm` (`emulator-acceleration.log`), two software-emulator attempts left `adb` reporting `emulator-5554 offline` for the full attempt window (`emulator.log`, `emulator-attempt2.log`), and `adb devices` found no physical target (`devices.log`). No personal device was available or touched, per instruction.
- No llama.cpp source, GGUF weights or `.ogg`/`.wav` recordings exist in the tree (`optional-assets-search.log`, empty). The assistant runtime stays `null`/off by default; audio falls back to an explicit "recording missing" state. See `OPTIONAL_ASSETS.md`.
- Tamil is still an **unreviewed draft** with a persistent on-screen notice; static format/key-parity checks pass (`scripts/check_localisation.py`) but no TalkBack, 360 dp/200%-text or screenshot comparison ran (no device).

## Milestone changes this pass

| Area | What changed | Still open |
|---|---|---|
| Persistence (A04/A06/A07/A08/A12/A21) | Room schema exported (v1, v2) with a non-destructive `MIGRATION_1_2` (adds `checkpointUtc`); `MigrationTest` validates row preservation across the upgrade. `RoomReopenTest` closes/reopens real SQLite connections (not process kill) to show expiry-before-send, unique outbox rows, idempotent acknowledgement, interrupted restore and full-table reset survive a reopen. A monotonic-clock guard (`clockQuarantined`) now blocks acceptance/delivery whenever wall-clock time appears to roll back or an unexplained pending job survives a cold restore with no checkpoint; `Command.DiscardQuarantined` lets the user explicitly expire (never "recall") quarantined jobs. `ClockTest` (5) covers rollback, legacy-pending quarantine, blocked cancel-then-reconnect, normal-restore non-quarantine and explicit discard. | Execute all four instrumentation suites on a real device; add a destructive-free path for a future v3 if schema changes again |
| Prevent / geography (A09/A18) | New `GeoMatcher`: projects a heading+accuracy-bounded sample onto bundled directed edges, requires edge continuity and a plausible step size between samples, and explicitly reports `AMBIGUOUS`/`DISCONNECTED`/`DISCONTINUITY`/`MISSING_GRAPH`/`INVALID_SAMPLE`/`NO_MATCH` instead of guessing. `GeoMatcherTest` (8) replays real fixture coordinates (hash-pinned to the bundled GeoJSON) in both directions, across the barrier-separated service road, through an ambiguous midpoint, and rejects non-finite/zero-accuracy/out-of-order samples. `CorridorLoader` now validates every coordinate/length/hazard-edge reference and fails closed to an empty graph (Rescue is unaffected either way); `CorridorLoaderTest` (compiled, unexecuted) checks the real bundled asset and malformed inputs. Reason history is bounded to 100 entries, persisted through Room, and cleared by `deleteCompleted()`. | Device-side CorridorLoaderTest execution; heading-up rendering; richer synthetic multi-fix traces beyond the two-sample continuity case |
| Audio / A10 / A19 | New pure `AudioGate`/`LocalAudio` contract: stops immediately on any Rescue-affecting command (`Restore`, `Manual`, `Help`, `Start`, `End`, impact `Sample`, `Settings`) *before* that command reaches the reducer or disk; drops callbacks whose generation was superseded; catches a throwing backend without crashing the coordinator. `AudioTest` (4, including a backend-failure case) and `SafetySessionTest` (4) cover check-in preemption, interruption, missing recordings and rejection of a stale fake-runtime explanation after Rescue restarts. `AssetAudio` only plays bundled `assets/audio/{en,ta}/*.ogg`; all six files are absent so every call reports `MISSING_RECORDING` today — never TTS, never network. | Record/review six clips; wire a spoken check-in prompt; verify `AudioFocus`/volume/background behaviour on a device |
| Localisation / A20 | Extracted all visible strings to `values/strings.xml` + `values-ta/strings.xml` (draft); added `Command.Settings(language, haptics)` persisted in state/Room; `LocalisedDemo` applies the chosen locale via `createConfigurationContext`; a visible Tamil draft banner (`draft_tamil`) appears whenever Tamil is selected; disabled Play Core language splitting so both locales always ship in the APK. Countdown ring redrawn as a `Canvas` arc that scales with font size rather than a fixed-size composable. `check_localisation.py` statically verifies key/placeholder parity. | TalkBack order/announcements, 360 dp and 200% rendering, dark-mode and PNG comparison — all require a device/emulator |
| Assistant lifecycle (A16/A17/A19, M5) | New `SafetySession` coordinator owns both `AudioGate` and `AssistantSelector` on one dispatcher; `DemoRepository` constructs it with a **null runtime** (assistant stays off by default) and calls `before(command)` ahead of every Rescue-affecting mutation, `observe(state)` after every commit, and `foreground()/lowMemory()` from the Activity's `onStart/onStop/onTrimMemory/onLowMemory`. `SafetySessionTest` (4) proves Rescue commands cancel pending selection/audio before the state changes, backgrounding and low-memory calls stop work, explanations are refused while moving or mid-check-in, and the default-off path still serves the immediate template with zero runtime calls. | Real llama.cpp/JNI runtime, verified weights, private-process isolation, device benchmarking — all explicitly undone, see `OPTIONAL_ASSETS.md` |
| Build/evidence | `scripts/verify_debug_apk.py` gained `--instrumentation` to independently verify the test APK (package, target package, permissions, CRC, exported Room schema bytes) using the same `aapt`/`apksigner` tools as before, separate from any Gradle intermediate. | None for this script |

## Pass-1 milestones (carried forward, see detail above pass-2 table in prior revisions)

| Milestone | Pass 1 | Pass 2 |
|---|---|---|
| M0 | Explicit launcher; original theme; persistent banner | Unchanged; still no cold launch evidence (no device) |
| M1 | Pure reducers; Room snapshot/journal/outbox; scoped views | Schema export + migration; clock-rollback quarantine; Room-reopen evidence for A04/A06/A07/A08/A12/A21 |
| M2 | All core screens; separate scenario controls | Countdown redrawn to scale with text size; settings gained language/haptics controls; quarantine banner/action added |
| M3 | Explicit edge/position/direction input only; reason codes | Real heading/continuity matcher against the bundled fixture; validated corridor loader; bounded persisted recap |
| M4 | Theme only; limited countdown announcements | English+Tamil string resources (draft), language/haptics settings, draft-Tamil banner; still no device TalkBack/stress-board verification |
| M5 | Fake-adapter selector contract only | Selector wired to real lifecycle/Rescue events via `SafetySession`; still no native runtime or weights |
| M6 | 26 tests, debug+test APK, lint, manifest/fixture/signature checks | 47 tests, same checks plus schema-in-APK verification; instrumentation compiled but unexecuted (no device) |

## Important implementation limits (updated)

Room-reopen tests close and reopen real SQLite connections across fresh `DemoDatabase.open()` calls; this is **evidence of durable storage correctness, not of surviving an actual Android process kill**. No `onSaveInstanceState`/process-death harness ran. The clock-rollback guard quarantines by comparing against the last Room-persisted `checkpointUtc`; a first-ever run with pending work and `checkpointUtc == 0` is treated as a legacy/uncertain case and also quarantined — this is conservative, not a modelled reboot-clock defect reproduction.

`GeoMatcher` consumes synthetic `GeoSample`s (point, heading, accuracy, elapsed) supplied by the demo-scenario UI; it does not read real GPS/location APIs. Ambiguity, discontinuity and missing-graph are returned as explicit reasons, never silently resolved. The corridor loader fails closed to an empty graph (no edges/hazards) on any structural problem; by construction this can only suppress Prevent, never block or alter Rescue.

Audio remains silent in practice: `AssetAudio` requires bundled `.ogg` files that are not present, so every attempted cue currently reports `MISSING_RECORDING` and only the on-screen warning text is shown. The audio-cancellation and selector-cancellation logic is exercised exclusively through fake test doubles (`AudioTest`, `SafetySessionTest`); it does not establish real `MediaPlayer` timing, audio focus or JNI behaviour.

Tamil strings are machine/human-drafted for this pass and are explicitly flagged in-app as unreviewed; some diagnostic enum names, fixture-derived prose and the demo banner's underlying data remain English. Both locales are always bundled (no dynamic language download), so this does not depend on network access.

The assistant selector is wired into real Android lifecycle calls but is constructed with `runtime = null`; no native code, model weights or process isolation exists. `SafetySessionTest` fake-runtime results do not generalize to real inference latency, cancellation or memory behavior.

## Reproduce

From the repository root in WSL (adjust SDK path on another machine):

```sh
export ANDROID_HOME=/mnt/d/android-sdk
./gradlew --offline :core:clean :app:clean :core:test :app:assembleOfflineDemoDebug :app:assembleConnectedPilotDebug :app:assembleOfflineDemoDebugAndroidTest :app:assembleConnectedPilotDebugAndroidTest :app:lintOfflineDemoDebug :app:lintConnectedPilotDebug
python3 scripts/verify_debug_apk.py --sdk "$ANDROID_HOME" --apk app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk
python3 scripts/verify_debug_apk.py --sdk "$ANDROID_HOME" --connected-pilot --apk app/build/outputs/apk/connectedPilot/debug/app-connectedPilot-debug.apk
python3 scripts/verify_debug_apk.py --sdk "$ANDROID_HOME" --instrumentation --apk app/build/outputs/apk/androidTest/offlineDemo/debug/app-offlineDemo-debug-androidTest.apk
python3 scripts/verify_debug_apk.py --sdk "$ANDROID_HOME" --instrumentation --connected-pilot --apk app/build/outputs/apk/androidTest/connectedPilot/debug/app-connectedPilot-debug-androidTest.apk
python3 scripts/check_offline_package.py
python3 scripts/check_localisation.py
# Requires a booted dedicated device, not an offline ADB entry:
./gradlew --offline :app:connectedOfflineDemoDebugAndroidTest
adb install -r app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk
adb shell am start -n in.vegam.demo/com.vegam.MainActivity
```

If offline resolution fails, stage the pinned artifacts (including `androidx.room:room-testing:2.6.1`, staged this pass) on an approved connected machine first; this is not an app runtime network dependency. Do not download or enable model binaries without verifying provenance, licences and checksums.

Manual slice (unchanged from pass 1, still unexecuted on a device): Explore → review capabilities/recipients → Start trip → Demo scenarios → Moving impact → wait 20 seconds → Incident → Simulate reconnect → wait 2 seconds → View as Meena → Acknowledge → Back to rider. Repeat with "I'm safe", offline cancellation, Arun failure/retry, correction, unauthorised contact, language toggle, and (new) the clock-quarantine discard action after forcing a simulated rollback.

## Artifacts and evidence

- Demo APK: `app/build/outputs/apk/debug/app-debug.apk` — SHA-256 `86be9c1fbbc64dfa6ea38e74403fae26ed80481fa825a99042eb5a025efdfc84`.
- Instrumentation APK: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk` — SHA-256 `23d9a5c2aea1dc7824a010aaaf78764a538e04e913ce685bc5474f94fd12f053` (compiled, not executed).
- Checksums: `docs/evidence/apk-sha256.txt` contains current pass-4 variant values; `docs/evidence/pass4-apk-sha256.txt` is the command output.
- Clean full-suite offline rebuild log (0 failures): `docs/evidence/pass2/final-clean-validation.log`.
- Both independent `verify_debug_apk.py` runs against the pass-2 APKs: `docs/evidence/pass2/final-apk.log`, `docs/evidence/pass2/final-test-apk.log`.
- Per-area build/test logs from this pass: `docs/evidence/pass2/{schema-v1,persistence,persistence-staging,persistence-retry,geography,geography-retry,geography-final,audio-localisation,audio-localisation-retry,audio-localisation-final,assistant,hardening}.log` plus matching `*-apk.log` verifications.
- JUnit XML for all 47 tests: `docs/evidence/pass2/junit/`.
- Lint findings (10 warnings, 0 errors, after fixing a translated-but-unused-string and plural-candidate review): `docs/evidence/pass2/lint-results-debug.xml`.
- Localisation static check: `docs/evidence/pass2/localisation-check.log`.
- Optional-asset search (empty — no weights/runtime/recordings in tree): `docs/evidence/pass2/optional-assets-search.log`; detail in `docs/OPTIONAL_ASSETS.md`.
- Emulator/device attempts this pass: `docs/evidence/pass2/emulator-acceleration.log` (`/dev/kvm` not found), `docs/evidence/pass2/emulator-attempt2.log` and `devices.log` (booted but `adb` saw it as `offline` for the full attempt window; no instrumentation ran).
- Source inventory: `docs/evidence/pass2/implementation-files.txt`.
- Pass-1 evidence remains under `docs/evidence/` (unprefixed filenames) and is superseded only where pass 2 repeats the same check.
- Acceptance detail: `ACCEPTANCE_EVIDENCE.md`.

Next priority: obtain a KVM-capable host or a physical test device to execute `PersistenceTest`, `RoomReopenTest`, `MigrationTest` and `CorridorLoaderTest`, perform a true cold launch and airplane-mode journey (A15), capture TalkBack/360dp/200%/dark-mode/Tamil screenshots against the design exports (A20), and record the six reviewed audio clips. Only after that should native llama.cpp integration be attempted, and only with verified, licensed weights. This build is still not production-ready and no emergency-use gate has been satisfied.
