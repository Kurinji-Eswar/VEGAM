# VEGAM

**VEGAM — Every Second Matters** is an Android project exploring local journey safety, possible-incident check-ins, and road-hazard advisories. The repository currently contains an **offline fictional demo** and a separate **experimental Mappls pilot**. It is not an emergency response service and must not be relied on to detect crashes or contact anyone.

**Project site:** [kurinji-eswar.github.io/VEGAM](https://kurinji-eswar.github.io/VEGAM/)

> **Demo safety notice:** The offline app replays synthetic scenarios. It does not monitor real motion or location, send alerts, call emergency services, or notify contacts. Its “delivery” and inbox are local simulations on the device.

## What is in the repository

| Path | Purpose |
| --- | --- |
| `app/` | Offline Android demo UI, Room persistence, bundled fictional corridor and scenario fixtures |
| `core/` | Android-independent Kotlin state machines, road matching, advisory rules, provider contracts, and JVM tests |
| `pilot/` | Separate experimental Android app with Mappls map integration and foreground GPS/sensor sampling |
| `design/` | Brand assets, design tokens, prototype screens, and handoff material |
| `docs/` | Product/technical plans, integration notes, validation evidence, and known limitations |
| `scripts/` | Localisation, package, APK, and device-pipeline checks |
| `.github/workflows/` | GitHub Actions Android emulator workflow |

## Demo capabilities

- Walk through a trip readiness flow and review fictional contacts with simulated consent.
- Replay moving-impact, stationary-impact, braking, missing-GPS, offline/reconnect, and delivery-failure scenarios.
- Exercise a 20-second check-in, local SOS confirmation, cancellation, simulated recipient delivery/acknowledgement, and incident corrections.
- Inspect a bundled fictional corridor. The local road matcher and Prevent rules can show an advisory for a connected approach and record ambiguity/barrier reasons.
- Store demo state locally with Room, including incident history and delivery state. The demo does not use an online backend.
- Switch between English and draft Tamil strings, and toggle haptics.

## Build the offline demo

### Requirements

- JDK 17
- Android SDK with Platform 35 and Build Tools 35.0.0
- Windows PowerShell, macOS/Linux shell, or WSL

The Gradle wrapper downloads Gradle 8.9 and required Android dependencies on the first online build. To keep the build focused on the offline app and avoid configuring the Mappls pilot module, pass `-PvegamOfflineOnly`.

From the repository root:

```sh
./gradlew -PvegamOfflineOnly :app:assembleOfflineDemoDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat -PvegamOfflineOnly :app:assembleOfflineDemoDebug
```

The APK is written to:

```text
app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk
```

Install it on an attached Android device or running emulator:

```sh
adb install -r app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk
adb shell am start -n in.vegam.demo/com.vegam.MainActivity
```

The offline app has no `INTERNET`, SMS, or phone-call permission. The fictional demo banner is shown in the app to make its limits clear.

## Tests and checks

Run the pure Kotlin JVM tests:

```sh
./gradlew -PvegamOfflineOnly :core:test
```

Build the Android instrumentation APK (execution requires a suitable emulator or device):

```sh
./gradlew -PvegamOfflineOnly :app:assembleOfflineDemoDebugAndroidTest
```

The repository also includes static checks:

```sh
python scripts/check_localisation.py
python scripts/check_offline_package.py
```

The GitHub Actions workflow `.github/workflows/android-emulator.yml` runs the device pipeline on an API 35 emulator and uploads logs/screenshots as workflow artifacts. For current evidence and limitations, see [Acceptance evidence](docs/ACCEPTANCE_EVIDENCE.md) and [Implementation status](docs/IMPLEMENTATION_STATUS.md).

## Experimental Mappls pilot

`:pilot` is a separate application (`in.vegam.demo.pilot`), not the offline demo. It contains a Mappls `MapView`, explicit foreground trip controls, and location/sensor sampling code. Its manifest allows network access and location only; it does not implement emergency message delivery, SMS, or calls.

Building the pilot requires the Mappls Gradle artifacts and valid local Mappls configuration/registration files. Provider credentials and `pilot/src/main/assets/mappls-conf.txt` are intentionally ignored by Git. Do not commit credentials. The pilot’s map authentication, tile rendering, and location behavior have not been established as production-ready; consult [Mappls integration](docs/MAPPLS_INTEGRATION.md) before attempting it.

## Current limitations

- Crash/check-in behavior in the offline demo is driven by synthetic scenario controls, not a validated crash detector.
- Offline demo location and road data are fictional fixtures; the overview is not a live position map.
- Recipient consent, network state, delivery, and acknowledgement are simulated locally. No alert leaves the device.
- Pilot GPS/sensor sampling is experimental and does not provide an emergency service. Map provider success depends on valid credentials and runtime conditions.
- Reviewed audio recordings and an enabled local language-model runtime/weights are absent. The assistant remains disabled; reviewed text templates are used. Tamil translations are marked as drafts.
- Device-level acceptance is incomplete. Passing JVM tests, building APKs, or compiling instrumentation does not establish crash accuracy, reliable delivery, accessibility acceptance, or emergency-use readiness.

## Project documents

- [Product requirements](PRD.md)
- [Technical design](TECH.md)
- [Offline plan](OFFLINE_PLAN.md)
- [Device test plan](docs/DEVICE_TEST_PLAN.md)
- [Implementation status](docs/IMPLEMENTATION_STATUS.md)
- [Provider architecture](docs/PROVIDER_ARCHITECTURE.md)
- [Optional assets and missing dependencies](docs/OPTIONAL_ASSETS.md)
- [Acceptance evidence](docs/ACCEPTANCE_EVIDENCE.md)

## License

No repository-wide license file is currently present. Unless a license is added, reuse and redistribution rights are not granted by this README.
