# Android device test plan

The offline demo is fictional and does not send external messages. Use a dedicated Android phone or API 35 emulator. The runner uses `adb install -r`, which preserves existing app data.

## Run the pipeline

With JDK 17, Android SDK Platform 35, and `ANDROID_HOME` set:

```sh
python scripts/test_main_pipeline.py --sdk "$ANDROID_HOME" --serial DEVICE_SERIAL
```

The runner builds the offline app and test APK, runs JVM tests and lint, checks the offline manifest/package, then installs the APKs and executes Room and UI instrumentation suites. A `--unit-only` run stops before device installation.

The pipeline requires fresh demo state for its Compose UI scenario. If existing local demo history should be cleared, explicitly pass `--reset-demo-data`; it clears only package `in.vegam.demo` on the selected device. Do not use that option when the history should be kept.

## GitHub Actions emulator

`.github/workflows/android-emulator.yml` provisions an API 35 x86_64 emulator and runs the same script with online Gradle dependency resolution. It uploads reports, JUnit XML, logcat, and screenshots as `vegam-emulator-evidence` when those files are produced. Review the repository's [Actions runs](https://github.com/Kurinji-Eswar/VEGAM/actions) for the current result; the workflow definition itself is not evidence of a pass.

## Main UI scenario

`MainPipelineDeviceTest` drives the fictional flow and checks local Room state:

1. Explore, review recipients, start a trip, and replay a moving-impact check-in.
2. Choose help while simulated offline and verify two unique local alert rows.
3. Simulate reconnect, delivery, and a contact acknowledgement.
4. Check unauthorised contact access and a correction after partial delivery.
5. Close the incident, end the trip, and save haptic/language settings.

## Coverage limits

This suite does not establish crash-detection accuracy, real alert delivery, Mappls authentication, successful live GPS, rendered map tiles, audio playback, Tamil translation quality, TalkBack acceptance, process-death recovery, or behavior under permission revocation. Test the separate `:pilot` app in a distinct device campaign. Keep emergency-use claims out of the demo.

The current implementation and recorded evidence are summarised in [Acceptance evidence](ACCEPTANCE_EVIDENCE.md).
