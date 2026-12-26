# Optional local assets — missing dependencies

No `.gguf`, llama.cpp source/library, or reviewed `.ogg`/`.wav` recordings were found in the working source tree during pass 2. Search output is `evidence/pass2/optional-assets-search.log` (empty). No weights/runtime binaries were downloaded. There is no native inference service or enabled assistant variant.

## Audio

`AssetAudio` only accepts bundled `audio/{en,ta}/{school_crossing,road_conflict,check_in}.ogg` paths. All six reviewed recordings are absent. Missing files produce `MISSING_RECORDING`; the visual warning remains, with an explicit missing-recording message. No network TTS, installed TTS engine, remote URI or microphone is used. Fake audio tests verify cancellation; they do not verify MediaPlayer timing or audible playback. Check-in currently preempts Prevent audio; a spoken Rescue recording is not yet wired or available.

Record and review both languages, document voice/recording licences and hashes, then test actual playback, audio focus, volume, interruptions and background behavior on devices before enabling audible claims. Existing UI does not claim the prompt was spoken or heard.

## Assistant

The Android repository constructs `SafetySession` with a **null runtime**. Explain-status uses immediate local templates. Rescue commands, trip start/end, activity backgrounding and memory callbacks cancel the real selector coordinator; tests inject fake runtimes and verify late-output rejection. Model outputs never mutate the safety reducer.

Native implementation remains gated on verified llama.cpp revision, build toolchain, JNI/process-isolation design, model provenance/redistribution, GGUF checksum and supported-device measurements. No native cancellation, 2-second load latency, thermal performance or Tamil model quality result is claimed.

## Tamil

Both resource files have matching string keys/placeholders; Tamil is **unreviewed draft text**, not approved emergency copy. A persistent draft notice appears when selected. Diagnostic enum/reason codes and some fixture-derived content remain English. Both locales are bundled; language splitting is disabled, so there is no first-use language download. Translation/resource validation does not establish TalkBack or 200% layout acceptance.
