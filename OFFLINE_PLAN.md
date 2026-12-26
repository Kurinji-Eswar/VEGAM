# VEGAM | Offline delivery plan

Target a clean installation on one Android device with all runtime resources available before first launch. Development dependencies can be staged on a connected machine once. The demo must never require that connection.

| Milestone | Deliverable | Exit evidence |
|---|---|---|
| M0 | Pin JDK, SDK 34, Gradle 8.9, AGP 8.5.2, Kotlin 1.9.24 and Compose compiler 1.5.14. Build a launcher with persistent demo banner. | Offline build log and successful cold launch |
| M1 | Pure Kotlin reducers, fake clock, fixture validation, synthetic traces, Room journal and local inbox. | Unit tests A01–A08 and A11–A14 including duplicate events, cancellation races and restart |
| M2 | Compose home through trip, SOS, check-in, status, correction, contact view, refusal and settings. | A complete simulated alert and acknowledgement on one phone, plus refusal recording |
| M3 | Bundled road graph, local route rendering, audio interruption and reason log. | A09–A10, A18 in both directions, missing graph and ambiguous-road tests |
| M4 | Localised resources, haptics, offline audio, accessible controls, privacy reset. | A15, A20, A21 and screenshots against reference boards |
| M5 | Optional bundled assistant variant behind an off switch. | A16–A19, same safety outcomes on both builds, measured explanation benefit |
| M6 | Reproduce clean builds and test fresh installs with radios disabled. | Signed-off evidence matrix A01–A21 with failures and gaps identified |

## Offline supply and installation

1. Stage dependency locks, verified wrapper distribution, SDK packages, Maven artifacts and transitive dependencies for all build variants and tests in a controlled cache or local mirror. Include pinned NDK and CMake for native inference. No credentials or user-wide caches in Git. Test on a second machine with a writable Gradle home and network blocked.
2. Whitelist processed vectors, avatars, local fonts or Android system fonts, reviewed English/Tamil strings and clips, fixtures, traces and schema version. Avoid remote font, tile, analytics, speech, login or update dependencies. Never package raw fal metadata, generator scripts, archives or web previews.
3. Produce a small core APK and an arm64 assistant APK with a verified local model. Record hashes, licences, minimum storage, supported ABIs and tool versions. Verify model integrity before loading. Install from local storage or USB. No first-run download or cloud fallback.
4. Inspect merged manifests for network, call and SMS permissions. Exclude live provider code and disable backup of demo data. Test with radios disabled and again with network available under traffic observation. Simulator connectivity must never mirror actual connectivity.
5. Reset app data, launch, replay a trip, cancel offline, expire a second alert, acknowledge a third, force process loss and verify restoration. Repeat after device reboot. Compare incident IDs, deadlines and counts. Check every screen for the demo banner.
6. Compare core, assistant disabled and assistant enabled on low-memory and representative arm64 devices. Record APK size, cold start, peak PSS, model load, p50/p95 explanation latency, timeout rate, battery and thermal observations. Compare explanation relevance against deterministic selection using reviewed English and Tamil cases. Reject any unsupported claim or altered safety outcome. If gains are absent, release core only and retain the experiment separately.

## Beyond the demo

Real distant contact delivery needs a communication path. Keep P1 transport, SMS and P2 nearby relay in separate reviewed builds. Never migrate demo incidents. Nearby relay requires participating devices and cannot guarantee reach. No delivery or rescue promise follows from offline detection.
