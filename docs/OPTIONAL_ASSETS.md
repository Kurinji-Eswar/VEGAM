# Optional local assets

The current source does not include audio recordings, a local language model, or a native inference runtime. Missing assets do not trigger network downloads or cloud services.

## Audio

`AssetAudio` expects six reviewed recordings at `audio/{en,ta}/{school_crossing,road_conflict,check_in}.ogg`. They are not present. Missing files produce `MISSING_RECORDING`; the visual warning remains and the UI reports that the recording is unavailable. Fake audio tests cover cancellation, not audible playback or MediaPlayer timing. A spoken Rescue recording is not wired.

Before enabling audio, add licensed and reviewed recordings for both languages, then verify actual playback, audio focus, volume, interruptions, and background behavior on devices. The UI must not imply a prompt was spoken or heard when it was not.

## Local assistant

The Android app constructs `SafetySession` with a null inference runtime. Explain-status uses immediate local templates. Model output cannot mutate the safety reducer. No llama.cpp source/library, GGUF model, provenance record, or device benchmark is included. `DisabledLocalInferenceEngine` does not download a model or contact a cloud service.

Before enabling inference, verify model licensing and provenance, record a checksum, stage a compatible arm64 runtime, and measure cancellation and low-memory behavior on supported devices. Keep the disabled runtime as the default.

## Tamil

English and Tamil resources have matching string keys/placeholders, but Tamil text remains an unreviewed draft and is not approved emergency copy. A draft notice appears when selected. Some diagnostic codes and fixture-derived content remain English. Resource validation does not establish TalkBack or large-font accessibility acceptance.
