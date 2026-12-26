package com.vegam.core

import kotlinx.coroutines.CancellationException
import java.security.MessageDigest

data class LocalModel(val path: String, val sha256: String, val abi: String = "arm64-v8a")
enum class ModelState { DISABLED, MISSING, INTEGRITY_FAILED, UNSUPPORTED_ABI, READY, FAILED }
interface ModelIntegrityVerifier { fun verify(model: LocalModel, bytes: ByteArray?): Boolean }
class Sha256ModelIntegrityVerifier : ModelIntegrityVerifier {
    override fun verify(model: LocalModel, bytes: ByteArray?): Boolean = bytes != null &&
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }.equals(model.sha256, true)
}
class ModelManager(private val verifier: ModelIntegrityVerifier, private val supportedAbi: String = "arm64-v8a") {
    fun state(model: LocalModel?, bytes: ByteArray?): ModelState = when {
        model == null -> ModelState.DISABLED
        model.abi != supportedAbi -> ModelState.UNSUPPORTED_ABI
        bytes == null -> ModelState.MISSING
        !verifier.verify(model, bytes) -> ModelState.INTEGRITY_FAILED
        else -> ModelState.READY
    }
}
interface InferenceCancellation { fun cancelInference() }
interface MemoryPressureHandler { fun onMemoryPressure() }
/** Validates enum-only model output again against current recorded incident facts. */
class ExplanationValidator { fun validate(incident: Incident, revision: Int, raw: String?): Explanation = Explanations.select(incident, revision, raw) }
interface LocalInferenceEngine : InferenceCancellation, MemoryPressureHandler { suspend fun select(allowedIds: Set<String>): String? }
/** Safe placeholder until verified llama.cpp JNI and licensed GGUF weights are staged. It never loads or downloads a model. */
class DisabledLocalInferenceEngine : LocalInferenceEngine {
    override suspend fun select(allowedIds: Set<String>): String? = null
    override fun cancelInference() = Unit
    override fun onMemoryPressure() = Unit
}
/** Adapts a local-only engine into the existing selector; cancellation or engine faults return the deterministic template. */
class LocalSelectionRuntime(private val engine: LocalInferenceEngine, private val validator: ExplanationValidator = ExplanationValidator()) : SelectionRuntime, InferenceCancellation, MemoryPressureHandler {
    override suspend fun select(allowedIds: Set<String>): String? = try { engine.select(allowedIds)?.takeIf { it in allowedIds } }
    catch (e: CancellationException) { throw e } catch (_: Exception) { null }
    override fun cancelInference() = engine.cancelInference()
    override fun onMemoryPressure() = engine.onMemoryPressure()
    fun validated(incident: Incident, revision: Int, raw: String?) = validator.validate(incident, revision, raw)
}
