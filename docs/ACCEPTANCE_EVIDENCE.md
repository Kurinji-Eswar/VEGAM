# Acceptance evidence

**No emergency-use or release sign-off has been granted.** The project separates synthetic JVM evidence, Android instrumentation source, and manual device observations because they prove different things.

## Evidence recorded so far

| Area | Recorded result | What it does not establish |
| --- | --- | --- |
| Core behavior | The pass-6 implementation notes report 60 passing JVM tests. The current tree contains 60 JVM test methods. | Real crash detection, real transport, device timing, or production reliability. This cleanup pass did not rerun the tests. |
| Room and app instrumentation | 15 Android instrumentation test methods are present. The latest Actions run failed while compiling `MainPipelineDeviceTest`: `DemoDatabase` was used with Kotlin `use`, which is not available for this Room database type. The resource is now closed explicitly. | Instrumentation compilation and device-level persistence, migration, UI, or process-death acceptance. The fix has not yet been run in CI. |
| Offline demo package | The offline flavor is designed without Internet, SMS, or phone-call permissions and uses synthetic fixtures. | Privacy or safety properties beyond the built manifest and local demo behavior. Run the package checks against a fresh build to confirm the current APK. |
| Pilot device session | Pass-6 notes record an Android 15 phone session. The pilot registered and removed its foreground GPS request. It received zero fixes; the MapView stayed blank/loading. | Successful GPS, map rendering, Mappls authentication, tiles, routing, or sensor-driven incident detection. |
| GitHub Pages | The static project site deployed successfully through GitHub Actions and loaded at the configured Pages URL. | Android CI or app acceptance. |

The pass-6 notes reference raw logs and screenshots that are not included in this repository. Treat the device session as a recorded observation, not independently reproducible evidence from the checked-in artifacts.

## Acceptance boundary

- **Rescue:** scenario controls and pure reducer tests exercise ordering, cancellation, expiry, simulated delivery, and corrections. There is no validated real-world crash detector or external emergency delivery.
- **Prevent:** bundled fictional geometry and synthetic trace tests exercise matching and advisory suppression. The demo does not use live GPS. Road data does not prove current hazards, access, opening hours, or safe speed guidance.
- **Persistence:** instrumentation sources cover Room migrations and reopen behavior. Those tests have not been reported as executed in the current pass. Database reopen is not equivalent to Android process-death testing.
- **Pilot:** the app can request foreground location and host a Mappls MapView, but the latest recorded device session yielded no fixes and no rendered map. Do not treat the SDK dependency resolving or the APK building as provider authentication.
- **Audio and assistant:** reviewed recordings and native model/runtime are absent. The demo uses visible copy and deterministic templates.
- **Accessibility and localisation:** Tamil is draft text. TalkBack, large-text, contrast, and broad device testing are incomplete.

## Reproduce checks

From the repository root, with JDK 17 and Android SDK Platform 35 installed:

```sh
./gradlew -PvegamOfflineOnly :core:test
./gradlew -PvegamOfflineOnly :app:assembleOfflineDemoDebug :app:assembleOfflineDemoDebugAndroidTest
python scripts/check_localisation.py
python scripts/check_offline_package.py
```

The Gradle instrumentation task only builds the test APK. To execute instrumentation, use an online API 35 emulator or a dedicated test device:

```sh
python scripts/test_main_pipeline.py --sdk "$ANDROID_HOME" --serial DEVICE_SERIAL
```

The test runner preserves app data by default. `--reset-demo-data` clears only the demo app's local data and should be used only when that reset is intended.

For current source-level status and open gaps, see [Implementation status](IMPLEMENTATION_STATUS.md). Inspect actual workflow results in [GitHub Actions](https://github.com/Kurinji-Eswar/VEGAM/actions).
