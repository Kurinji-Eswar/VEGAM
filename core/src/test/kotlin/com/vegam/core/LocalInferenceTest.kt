package com.vegam.core

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class LocalInferenceTest {
    @Test fun missingWrongHashAndWrongAbiNeverBecomeReady() {
        val manager = ModelManager(Sha256ModelIntegrityVerifier())
        assertEquals(ModelState.DISABLED, manager.state(null, null))
        assertEquals(ModelState.MISSING, manager.state(LocalModel("q.gguf", "00"), null))
        assertEquals(ModelState.INTEGRITY_FAILED, manager.state(LocalModel("q.gguf", "00"), byteArrayOf(1)))
        assertEquals(ModelState.UNSUPPORTED_ABI, manager.state(LocalModel("q.gguf", "00", "x86_64"), byteArrayOf(1)))
    }
    @Test fun failedLocalEngineAndInvalidOutputKeepSafeSelection() = runBlocking {
        val runtime = LocalSelectionRuntime(object : LocalInferenceEngine {
            override suspend fun select(allowedIds: Set<String>) = throw IllegalStateException("native failure")
            override fun cancelInference() = Unit; override fun onMemoryPressure() = Unit
        })
        assertNull(runtime.select(setOf("STATUS_ONLY")))
        val i = Incident("i", Phase.CANCELLED, "MANUAL", 0, null, emptyList())
        assertEquals(Explanations.default(i), runtime.validated(i, i.revision, "WAITING_NETWORK"))
    }
}
