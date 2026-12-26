# Local LLM status

The optional assistant remains disabled by default. Deterministic reviewed templates render immediately and remain the only production path in this workspace.

Pass 4 adds provider-independent local-inference contracts: `LocalInferenceEngine`, `ModelManager`, `ModelIntegrityVerifier` (SHA-256), `InferenceCancellation`, `MemoryPressureHandler`, `ExplanationValidator`, and `LocalSelectionRuntime`. Output is still enum-only and checked against the current incident revision and allowed facts. Faults, invalid IDs, cancellation, missing models, wrong hashes, and unsupported ABIs fall back to templates.

No llama.cpp source, JNI library, NDK binding, Qwen2.5-0.5B-Instruct GGUF Q4_K_M weights, licence/provenance record, or arm64 benchmark was available. `DisabledLocalInferenceEngine` never downloads or calls a cloud service. No claim of native inference integration, Tamil quality, memory use, or latency is made.

Before enabling: obtain verified/licensed model bytes and checksum, stage a compatible arm64 llama.cpp JNI build, isolate it from Rescue/audio/timer work, test cancellation and low-memory on a dedicated device, and retain the model-off build as the default safety baseline.
