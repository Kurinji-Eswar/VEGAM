# Local language model status

The optional assistant is disabled. The Android app constructs `SafetySession` with a null runtime, so reviewed deterministic templates are the only active explanation path. Model output cannot change Rescue state.

The source includes provider-independent inference contracts and validation/cancellation logic, but no llama.cpp source or JNI library, model weights, model provenance/checksum record, or supported-device benchmark. `DisabledLocalInferenceEngine` does not download models or contact a cloud service.

Before enabling inference, obtain and verify licensed model files, record checksums, stage a compatible arm64 runtime, isolate inference from safety and timer work, and validate cancellation and low-memory behavior on supported devices. No native inference, latency, memory, or Tamil-quality result is currently claimed.
